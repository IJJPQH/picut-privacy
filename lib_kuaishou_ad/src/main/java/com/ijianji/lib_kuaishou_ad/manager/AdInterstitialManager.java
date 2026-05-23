package com.ijianji.lib_kuaishou_ad.manager;

import android.util.Log;
import android.view.View;
import android.widget.Switch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;

import com.ijianji.lib_kuaishou_ad.AdConfig;
import com.ijianji.lib_kuaishou_ad.AdShowUtils;
import com.ijianji.lib_kuaishou_ad.ISplashLifecycleImpl;
import com.kwad.sdk.api.KsAdSDK;
import com.kwad.sdk.api.KsInterstitialAd;
import com.kwad.sdk.api.KsLoadManager;
import com.kwad.sdk.api.KsScene;
import com.kwad.sdk.api.KsVideoPlayConfig;

import java.util.List;


/**
 * 插屏广告管理类,
 * 已实现生命周期监听，activity销毁时会自动销毁插屏广告
 */
public class AdInterstitialManager implements ISplashLifecycleImpl {
    private static final String TAG = "AdInterstitialManager";
    private final AdConfig adConfig;
    private KsScene scene;
    private KsLoadManager.InterstitialAdListener interstitialAdListener;
    private FragmentActivity mActivity;
    private KsInterstitialAd mKsInterstitialAd;
    private boolean isAdRequesting = false;
    private KsInterstitialAd.AdInteractionListener adInteractionListener;

    public AdInterstitialManager(FragmentActivity activity, AdConfig adConfig, AdShowUtils.FullScreenVideoAdInteractionListener listener) {
        mActivity = activity;
        mActivity.getLifecycle().addObserver(this);
        this.adConfig = adConfig;

        scene = new KsScene.Builder(Long.parseLong(adConfig.getInteractionExpressId())).build();

        interstitialAdListener = new KsLoadManager.InterstitialAdListener() {
            @Override
            public void onError(int code, String msg) {
                isAdRequesting = false;
                Log.d(TAG, "插屏广告请求失败" + code + msg);
                if (null != listener) {
                    listener.onAdLoadError();
                }
            }

            @Override
            public void onRequestResult(int adNumber) {
                Log.d(TAG, "插屏广告请求填充个数 " + adNumber);
            }


            @Override
            public void onInterstitialAdLoad(@Nullable List<KsInterstitialAd> adList) {
                isAdRequesting = false;
                if (adList != null && adList.size() > 0) {
                    mKsInterstitialAd = adList.get(0);
                    Log.d(TAG, "插屏广告请求成功");
                    KsVideoPlayConfig videoPlayConfig = new KsVideoPlayConfig.Builder()
                            .videoSoundEnable(true)
                            .build();
                    showInterstitialAd(videoPlayConfig);
                }
            }
        };

        adInteractionListener = new KsInterstitialAd.AdInteractionListener() {
            @Override
            public void onAdClicked() {
                Log.d(TAG, "onAdClicked: 插屏广告点击");
                if (null != listener) {
                    listener.onAdVideoClick();
                }
            }

            @Override
            public void onAdShow() {
                Log.d(TAG, "onAdShow: 插屏广告曝光");
                if (null != listener) {
                    listener.onAdShow();
                }
            }

            @Override
            public void onAdClosed() {
                Log.d(TAG, "onAdClosed: 用户点击插屏关闭按钮");
                if (null != listener) {
                    listener.onAdClose();
                }
            }

            @Override
            public void onPageDismiss() {
                Log.d(TAG, "onPageDismiss: 插屏广告关闭");
            }

            @Override
            public void onVideoPlayError(int code, int extra) {
                Log.d(TAG, "onVideoPlayError: 插屏广告播放出错");
                if (null != listener) {
                    listener.onVideoError();
                }
            }

            @Override
            public void onVideoPlayEnd() {
                Log.d(TAG, "onVideoPlayEnd: 插屏广告播放完成");
                if (null != listener) {
                    listener.onVideoComplete();
                }
            }

            @Override
            public void onVideoPlayStart() {
                Log.d(TAG, "onVideoPlayStart: 插屏广告播放开始");
            }

            @Override
            public void onSkippedAd() {
                Log.d(TAG, "onSkippedAd: 插屏广告播放跳过");
                if (null != listener) {
                    listener.onSkippedVideo();
                }
            }

        };
    }

    /**
     * 请求插屏广告，获取广告对象
     */
    public void requestInterstitialAd() {
        if (isAdRequesting) {
            return;
        }
        isAdRequesting = true;
        mKsInterstitialAd = null;

        if (null != KsAdSDK.getLoadManager()) {
            KsAdSDK.getLoadManager().loadInterstitialAd(scene, interstitialAdListener);
        }
    }

    /**
     * 请求插屏广告，获取广告对象
     */
    public void requestInterstitialAd(String interactionExpressId) {
        scene.setPosId(Long.parseLong(interactionExpressId));
        requestInterstitialAd();
    }

    private void showInterstitialAd(KsVideoPlayConfig videoPlayConfig) {
        if (mKsInterstitialAd != null) {
            mKsInterstitialAd.setAdInteractionListener(adInteractionListener);
            mKsInterstitialAd.showInterstitialAd(mActivity, videoPlayConfig);
        } else {
            Log.d(TAG, "showInterstitialAd: 暂无可用插屏广告，请等待缓存加载或者重新刷新");
        }
    }

    private void destroy() {
        Log.d(TAG, "destroy: 插屏广告销毁");

        if (null != mActivity) {
            mActivity.getLifecycle().removeObserver(this);
            mActivity = null;
        }

        scene = null;
        interstitialAdListener = null;
        mKsInterstitialAd = null;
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
