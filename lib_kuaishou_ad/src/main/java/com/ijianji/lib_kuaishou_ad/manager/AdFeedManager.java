package com.ijianji.lib_kuaishou_ad.manager;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.IntRange;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;

import com.ijianji.lib_kuaishou_ad.AdConfig;
import com.ijianji.lib_kuaishou_ad.AdShowUtils;
import com.ijianji.lib_kuaishou_ad.ISplashLifecycleImpl;
import com.kwad.sdk.api.KsAdSDK;
import com.kwad.sdk.api.KsAdVideoPlayConfig;
import com.kwad.sdk.api.KsFeedAd;
import com.kwad.sdk.api.KsLoadManager;
import com.kwad.sdk.api.KsScene;

import java.util.ArrayList;
import java.util.List;

/**
 * 信息流广告管理类,
 * 已实现生命周期监听，activity销毁时会自动销毁全屏广告
 */
public class AdFeedManager implements ISplashLifecycleImpl {
    private static final String TAG = "AdFeedManager";
    private final AdConfig adConfig;
    private final AdShowUtils.AdCloseListener listener;
    private KsScene scene;

    private FragmentActivity mActivity;

    /**
     * @param activity
     */
    public AdFeedManager(FragmentActivity activity, AdConfig adConfig, AdShowUtils.AdCloseListener listener) {
        mActivity = activity;
        this.adConfig = adConfig;
        this.listener = listener;
        scene = new KsScene.Builder(Long.parseLong(adConfig.getInformationFlowId()))
                // 支持返回多条广告，默认1条，最多5条，参数范围1-5
                .adNum(1)
                .build();

    }

    public void requestFeedAd(FrameLayout feedAdContainer) {
        if (null != KsAdSDK.getLoadManager()) {
            scene.setAdNum(1);
            KsAdSDK.getLoadManager().loadConfigFeedAd(scene, new KsLoadManager.FeedAdListener() {
                @Override
                public void onError(int code, String msg) {
                    Log.d(TAG, "onError: " + "广告数据请求失败" + code + msg);
                    if (null != listener){
                        listener.onAdError();
                    }
                }

                @Override
                public void onFeedAdLoad(@Nullable List<KsFeedAd> adList) {
                    if (adList == null || adList.isEmpty()) {
                        Log.d(TAG, "onFeedAdLoad: " + "广告数据为空");
                    } else {
                        KsAdVideoPlayConfig videoPlayConfig = new KsAdVideoPlayConfig.Builder()
                                .videoSoundEnable(true)
                                .videoAutoPlayType(KsAdVideoPlayConfig.VideoAutoPlayType.AUTO_PLAY_WIFI) // 设置有网时自动播放，当与dataFlowAutoStart()同时设置时，以最后一个传入的值为准
                                .build();
                        KsFeedAd ksFeedAd = adList.get(0);
                        ksFeedAd.setVideoPlayConfig(videoPlayConfig);

                        showFeedAd(ksFeedAd, feedAdContainer);
                    }
                }
            });
        }
    }

    public static void getFeedAdList(@IntRange(from = 1, to = 5) int dataSize,String informationFlowId,KsLoadManager.FeedAdListener feedAdListener) {
        if (null != KsAdSDK.getLoadManager()) {
            KsScene scene = new KsScene.Builder(Long.parseLong(informationFlowId))
                    // 支持返回多条广告，默认1条，最多5条，参数范围1-5
                    .adNum(dataSize)
                    .build();
            KsAdSDK.getLoadManager().loadConfigFeedAd(scene, feedAdListener);
        }
    }

    public static void initFeedAdConfig(List<KsFeedAd> adList) {
        for (KsFeedAd ksFeedAd : adList) {
            KsAdVideoPlayConfig videoPlayConfig = new KsAdVideoPlayConfig.Builder()
                    .videoSoundEnable(false)
                    .videoAutoPlayType(KsAdVideoPlayConfig.VideoAutoPlayType.AUTO_PLAY_WIFI) // 设置有网时自动播放，当与dataFlowAutoStart()同时设置时，以最后一个传入的值为准
                    .build();
            ksFeedAd.setVideoPlayConfig(videoPlayConfig);
        }
    }

    public static void showFeedAd(Context context,KsFeedAd ksFeedAd, FrameLayout feedAdContainer, KsFeedAd.AdInteractionListener adInteractionListener) {
        ksFeedAd.setAdInteractionListener(adInteractionListener);

        View videoView = ksFeedAd.getFeedView(context);
        if (videoView != null && videoView.getParent() == null) {
            feedAdContainer.removeAllViews();
            feedAdContainer.addView(videoView);
        }
    }



    private void showFeedAd(KsFeedAd ksFeedAd, FrameLayout feedAdContainer) {
        ksFeedAd.setAdInteractionListener(new KsFeedAd.AdInteractionListener() {
            @Override
            public void onAdClicked() {
                Log.d(TAG, "onAdClicked: " + "广告点击回调");
            }

            @Override
            public void onAdShow() {
                Log.d(TAG, "onAdShow: " + "广告曝光回调");
            }

            @Override
            public void onDislikeClicked() {
                Log.d(TAG, "onDislikeClicked: " + "广告不喜欢回调");
                if (null != listener){
                    listener.onAdClose();
                }
            }

            @Override
            public void onDownloadTipsDialogShow() {
                Log.d(TAG, "onDownloadTipsDialogShow: " + "广告展示下载合规弹窗");
            }

            @Override
            public void onDownloadTipsDialogDismiss() {
                Log.d(TAG, "onDownloadTipsDialogDismiss: " + "广告关闭下载合规弹窗");
            }
        });

        View videoView = ksFeedAd.getFeedView(mActivity);
        if (videoView != null && videoView.getParent() == null) {
            feedAdContainer.removeAllViews();
            feedAdContainer.addView(videoView);
        }
    }


    public void destroy() {
        Log.d(TAG, "destroy: 销毁信息流广告");

        if (null != mActivity) {
            mActivity.getLifecycle().removeObserver(this);
            mActivity = null;
        }

        scene = null;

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
