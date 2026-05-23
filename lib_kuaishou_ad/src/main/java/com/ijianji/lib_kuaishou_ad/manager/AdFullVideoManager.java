package com.ijianji.lib_kuaishou_ad.manager;

import android.content.pm.ActivityInfo;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;

import com.ijianji.lib_kuaishou_ad.AdConfig;
import com.ijianji.lib_kuaishou_ad.AdShowUtils;
import com.ijianji.lib_kuaishou_ad.ISplashLifecycleImpl;
import com.kwad.sdk.api.KsAdSDK;
import com.kwad.sdk.api.KsFullScreenVideoAd;
import com.kwad.sdk.api.KsLoadManager;
import com.kwad.sdk.api.KsScene;
import com.kwad.sdk.api.KsVideoPlayConfig;
import com.kwad.sdk.api.SdkConfig;

import java.util.List;

/**
 * 全屏广告管理类,
 * 已实现生命周期监听，activity销毁时会自动销毁全屏广告
 */
public class AdFullVideoManager implements ISplashLifecycleImpl {
    private static final String TAG = "AdFullVideoManager";
    private final AdConfig adConfig;
    private KsScene scene;
    private KsFullScreenVideoAd.FullScreenVideoAdInteractionListener fullScreenVideoAdInteractionListener;
    private AdShowUtils.FullScreenVideoAdInteractionListener fullScreenVideoAdListener;
    private FragmentActivity mActivity;

    /**
     * @param activity
     * @param listener
     */
    public AdFullVideoManager(FragmentActivity activity, AdConfig adConfig, AdShowUtils.FullScreenVideoAdInteractionListener listener) {
        mActivity = activity;
        this.adConfig = adConfig;
        fullScreenVideoAdListener = listener;

        scene = new KsScene.Builder(Long.parseLong(adConfig.getFullScreenVideoId()))
                .screenOrientation(getScreenOrientation()).build();


        fullScreenVideoAdInteractionListener = new KsFullScreenVideoAd.FullScreenVideoAdInteractionListener() {
            @Override
            public void onAdClicked() {
                Log.d(TAG, "onAdClicked: 全屏视频广告点击");
                if (null != fullScreenVideoAdListener) {
                    fullScreenVideoAdListener.onAdVideoClick();
                }
            }

            @Override
            public void onPageDismiss() {
                Log.d(TAG, "onPageDismiss: 全屏视频广告关闭");
                if (null != fullScreenVideoAdListener) {
                    fullScreenVideoAdListener.onAdClose();
                }
            }

            @Override
            public void onVideoPlayError(int code, int extra) {
                Log.d(TAG, "onVideoPlayError: 全屏视频广告播放出错");
                if (null != fullScreenVideoAdListener) {
                    fullScreenVideoAdListener.onVideoError();
                }
            }

            @Override
            public void onVideoPlayEnd() {
                Log.d(TAG, "onVideoPlayEnd: 全屏视频广告播放完成");
                if (null != fullScreenVideoAdListener) {
                    fullScreenVideoAdListener.onVideoComplete();
                }
            }

            @Override
            public void onVideoPlayStart() {
                Log.d(TAG, "onVideoPlayStart: 全屏视频广告播放开始");
                if (null != fullScreenVideoAdListener) {
                    fullScreenVideoAdListener.onAdShow();
                }
            }

            @Override
            public void onSkippedVideo() {
                Log.d(TAG, "onSkippedVideo: 全屏视频广告播放跳过");
                if (null != fullScreenVideoAdListener) {
                    fullScreenVideoAdListener.onSkippedVideo();
                }

            }
        };
    }

    private int getScreenOrientation() {
        return mActivity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT ?
                SdkConfig.SCREEN_ORIENTATION_PORTRAIT : SdkConfig.SCREEN_ORIENTATION_LANDSCAPE;
    }

    private boolean isLandscape() {
        return mActivity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
    }


    /**
     * 请求全屏视频广告，获取广告对象
     */
    public void requestFullScreenAd() {
        if (null != KsAdSDK.getLoadManager()) {
            KsAdSDK.getLoadManager().loadFullScreenVideoAd(scene, new KsLoadManager.FullScreenVideoAdListener() {
                @Override
                public void onError(int code, String msg) {
                    Log.d(TAG, "全屏视频广告请求失败" + code + msg);
                    if (null != fullScreenVideoAdListener) {
                        fullScreenVideoAdListener.onAdLoadError();
                    }
                }

                public void onFullScreenVideoResult(@Nullable List<KsFullScreenVideoAd> adList) {
                    //视频广告的数据加载完毕，在此回调后，可以播放在线视频，网络不好可能出现加载缓冲，影响体验。
                    showFullScreenVideoAd(adList);
                }

                @Override
                public void onFullScreenVideoAdLoad(@Nullable List<KsFullScreenVideoAd> adList) {
                    //视频广告的数据加载和资源缓存完毕，在此回调后，播放本地视频，流畅不阻塞。
//                        showFullScreenVideoAd(adList);
                }
            });
        } else {
            if (null != fullScreenVideoAdListener) {
                fullScreenVideoAdListener.onAdLoadError();
            }
        }
    }

    /**
     * 请求全屏视频广告，获取广告对象
     */
    public void requestFullScreenAd(String fullScreenVideoId) {
        scene.setPosId(Long.parseLong(fullScreenVideoId));
        requestFullScreenAd();
    }

    /**
     * 展示全屏视频，可以竖屏展示也可以横屏展示，建议与当前屏幕方向一致
     *
     * @param adList
     */
    private void showFullScreenVideoAd(@Nullable List<KsFullScreenVideoAd> adList) {
        if (mActivity.isFinishing() || adList == null || adList.isEmpty()) {
            if (null != fullScreenVideoAdListener) {
                fullScreenVideoAdListener.onAdLoadError();
            }
            return;
        }
        Log.d(TAG, "showFullScreenVideoAd: 全屏视频广告请求成功");

        KsFullScreenVideoAd fullScreenVideoAd = adList.get(0);
        //1.设置监听
        fullScreenVideoAd.setFullScreenVideoAdInteractionListener(fullScreenVideoAdInteractionListener);

        //2.设置展示配置
        KsVideoPlayConfig videoPlayConfig = new KsVideoPlayConfig.Builder()
                .showLandscape(isLandscape())
                .build();

        //3.展示激励视频广告
        fullScreenVideoAd.showFullScreenVideoAd(mActivity, videoPlayConfig);
    }


    public void destroy() {
        Log.d(TAG, "destroy: 销毁全屏视频广告");

        if (null != mActivity) {
            mActivity.getLifecycle().removeObserver(this);
            mActivity = null;
        }
        scene = null;
        fullScreenVideoAdListener = null;
        fullScreenVideoAdInteractionListener = null;
    }


    @Override
    public void onCreate(@NonNull LifecycleOwner owner) {

    }

    @Override
    public void onResume(@NonNull LifecycleOwner owner) {

    }

    @Override
    public void onPause(@NonNull LifecycleOwner owner) {

    }

    @Override
    public void onStart(@NonNull LifecycleOwner owner) {

    }

    @Override
    public void onStop(@NonNull LifecycleOwner owner) {

    }

    @Override
    public void onDestroy(@NonNull LifecycleOwner owner) {
        destroy();
    }

}
