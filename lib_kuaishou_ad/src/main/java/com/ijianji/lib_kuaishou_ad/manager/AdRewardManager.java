package com.ijianji.lib_kuaishou_ad.manager;

import android.content.pm.ActivityInfo;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;

import com.ijianji.lib_kuaishou_ad.AdConfig;
import com.ijianji.lib_kuaishou_ad.AdShowUtils;
import com.ijianji.lib_kuaishou_ad.ISplashLifecycleImpl;
import com.kwad.sdk.api.KsAdSDK;
import com.kwad.sdk.api.KsInnerAd;
import com.kwad.sdk.api.KsLoadManager;
import com.kwad.sdk.api.KsRewardVideoAd;
import com.kwad.sdk.api.KsScene;
import com.kwad.sdk.api.KsVideoPlayConfig;
import com.kwad.sdk.api.SdkConfig;
import com.kwad.sdk.api.model.KsExtraRewardType;
import com.kwad.sdk.api.model.RewardTaskType;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 激励视频广告管理类,
 * 已实现生命周期监听，activity销毁时会自动销毁激励视频广告
 */
public class AdRewardManager implements ISplashLifecycleImpl {
    private static final String TAG = "AdRewardManager";
    private KsScene scene;
    private KsRewardVideoAd.RewardAdInteractionListener rewardAdInteractionListener;
    private AdShowUtils.RewardAdInteractionListener rewardAdListener;
    private FragmentActivity mActivity;


    public AdRewardManager(FragmentActivity activity, AdConfig adConfig, AdShowUtils.RewardAdInteractionListener listener) {
        mActivity = activity;
        mActivity.getLifecycle().addObserver(this);
        rewardAdListener = listener;

        scene = new KsScene.Builder(Long.parseLong(adConfig.getRewardVideoId()))
                .screenOrientation(getScreenOrientation()).build();

        rewardAdInteractionListener = new KsRewardVideoAd.RewardAdInteractionListener() {
            @Override
            public void onAdClicked() {
                Log.d(TAG, "onAdClicked: " + "激励视频广告点击");
                if (null != rewardAdListener) {
                    rewardAdListener.onAdVideoClick();
                }
            }

            @Override
            public void onPageDismiss() {
                Log.d(TAG, "onPageDismiss: " + "激励视频广告关闭");
                if (null != rewardAdListener) {
                    rewardAdListener.onAdClose();
                }
            }

            @Override
            public void onVideoPlayError(int code, int extra) {
                Log.d(TAG, "onVideoPlayError: " + "激励视频广告播放出错");
                if (null != rewardAdListener) {
                    rewardAdListener.onVideoError();
                }
            }

            @Override
            public void onVideoPlayEnd() {
                Log.d(TAG, "onVideoPlayEnd: " + "激励视频广告播放完成");
                if (null != rewardAdListener) {
                    rewardAdListener.onVideoComplete();
                }
            }

            @Override
            public void onVideoSkipToEnd(long playDuration) {
                Log.d(TAG, "onVideoSkipToEnd: " + "激励视频广告跳过播放完成");
                if (null != rewardAdListener) {
                    rewardAdListener.onSkippedVideo();
                }
            }

            @Override
            public void onVideoPlayStart() {
                Log.d(TAG, "onVideoPlayStart: " + "激励视频广告播放开始");
                if (null != rewardAdListener) {
                    rewardAdListener.onAdShow();
                }
            }

            /**
             * 激励视频广告激励回调，只会回调一次
             */
            @Override
            public void onRewardVerify() {
                Log.d(TAG, "onRewardVerify: " + "激励视频广告获取激励");
                if (null != rewardAdListener) {
                    rewardAdListener.onRewardVerify();
                }
            }

            @Override
            public void onRewardVerify(Map<String, Object> map) {
                Log.d(TAG, "onRewardVerify: " + "激励视频广告获取激励" + map);
                if (null != rewardAdListener) {
                    rewardAdListener.onRewardVerify();
                }
            }

            /**
             *  视频激励分阶段回调
             * @param taskType 当前激励视频所属任务类型
             *                 RewardTaskType.LOOK_VIDEO 观看视频类型             属于浅度奖励类型
             *                 RewardTaskType.LOOK_LANDING_PAGE 浏览落地页N秒类型  属于深度奖励类型
             *                 RewardTaskType.USE_APP 下载使用App N秒类型          属于深度奖励类型
             * @param currentTaskStatus  当前所完成任务类型，@RewardTaskType中之一
             */
            @Override
            public void onRewardStepVerify(int taskType, int currentTaskStatus) {
                Log.d(TAG, "onRewardStepVerify: " + "激励视频广告分阶段获取激励，当前任务类型为：" + getTaskStatusStr(taskType) +
                        "，当前完成任务类型为：" + getTaskStatusStr(currentTaskStatus));
            }

            /**
             * 额外奖励的回调，在触发激励视频的额外奖励的时候进⾏通知
             * AD_3.3.25 新增
             * @param extraRewardType 额外奖励的类型，定义在 KsExtraRewardType 中
             */
            @Override
            public void onExtraRewardVerify(@KsExtraRewardType int extraRewardType) {
                Log.d(TAG, "onExtraRewardVerify: " + "额外奖励的类型:" + extraRewardType);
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
     * 请求激励视频广告，获取广告对象
     */
    public void requestRewardAd() {
        if (null != KsAdSDK.getLoadManager()) {
            KsAdSDK.getLoadManager().loadRewardVideoAd(scene, new KsLoadManager.RewardVideoAdListener() {
                @Override
                public void onError(int code, String msg) {
                    Log.d(TAG, "激励视频广告请求失败" + code + msg);
                    if (null != rewardAdListener) {
                        rewardAdListener.onAdLoadError();
                    }
                }

                @Override
                public void onRewardVideoResult(@Nullable List<KsRewardVideoAd> adList) {
                    //视频广告的数据加载完毕，在此回调后，可以播放在线视频，网络不好可能出现加载缓冲，影响体验。
                    showRewardVideoAd(adList);
                }

                @Override
                public void onRewardVideoAdLoad(@Nullable List<KsRewardVideoAd> adList) {
                    //视频广告的数据加载和资源缓存完毕，在此回调后，播放本地视频，流畅不阻塞。
//                    showRewardVideoAd(adList);
                }
            });
        } else {
            if (null != rewardAdListener) {
                rewardAdListener.onAdLoadError();
            }
        }
    }

    public void requestRewardAd(String rewardVideoId) {
        scene.setPosId(Long.parseLong(rewardVideoId));
        requestRewardAd();
    }

    /**
     * 展示激励视频，可以竖屏展示也可以横屏展示，建议与当前屏幕方向一致
     *
     * @param adList
     */
    private void showRewardVideoAd(@Nullable List<KsRewardVideoAd> adList) {
        if (mActivity.isFinishing() || adList == null || adList.isEmpty()) {
            if (null != rewardAdListener) {
                rewardAdListener.onAdLoadError();
            }
            return;
        }

        Log.d(TAG, "激励视频广告请求成功: ");

        KsRewardVideoAd rewardVideoAd = adList.get(0);

        //1.设置监听
        setRewardListener(rewardVideoAd);

        //2.设置展示配置
        KsVideoPlayConfig videoPlayConfig = new KsVideoPlayConfig.Builder()
                .showLandscape(isLandscape())
                .build();

        //3.展示激励视频广告
        rewardVideoAd.showRewardVideoAd(mActivity, videoPlayConfig);
    }

    private void setRewardListener(@NonNull KsRewardVideoAd rewardVideoAd) {
        rewardVideoAd.setInnerAdInteractionListener(
                new KsInnerAd.KsInnerAdInteractionListener() {
                    @Override
                    public void onAdClicked(KsInnerAd ksInnerAd) {
                        Log.d(TAG, "onAdClicked: " + "激励视频内部广告点击：" + ksInnerAd.getType());
                    }

                    @Override
                    public void onAdShow(KsInnerAd ksInnerAd) {
                        Log.d(TAG, "onAdShow: " + "激励视频内部广告曝光：" + ksInnerAd.getType());
                    }
                });


        rewardVideoAd.setRewardAdInteractionListener(rewardAdInteractionListener);
    }

    private String getTaskStatusStr(int taskType) {
        String taskStatusStr = "";
        switch (taskType) {
            case RewardTaskType.LOOK_VIDEO:
                taskStatusStr = "观看视频";
                break;
            case RewardTaskType.LOOK_LANDING_PAGE:
                taskStatusStr = "浏览落地页";
                break;
            case RewardTaskType.USE_APP:
                taskStatusStr = "使用APP";
                break;
        }
        return taskStatusStr;
    }


    public void destroy() {
        Log.d(TAG, "destroy: 激励视频广告销毁");

        if (null != mActivity) {
            mActivity.getLifecycle().removeObserver(this);
            mActivity = null;
        }

        scene = null;
        rewardAdListener = null;
        rewardAdInteractionListener = null;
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
