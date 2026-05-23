package com.ijianji.lib_kuaishou_ad.manager;

import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;

import com.ijianji.lib_kuaishou_ad.AdConfig;
import com.ijianji.lib_kuaishou_ad.AdShowUtils;
import com.ijianji.lib_kuaishou_ad.ISplashLifecycleImpl;
import com.kwad.sdk.api.KsAdSDK;
import com.kwad.sdk.api.KsLoadManager;
import com.kwad.sdk.api.KsScene;
import com.kwad.sdk.api.KsSplashScreenAd;
import com.kwad.sdk.api.model.SplashAdExtraData;
import com.sy.lib_base_ad.SplashAdListener;

/**
 * 开屏广告管理类,
 * 已实现生命周期监听，activity销毁时会自动销毁开屏广告
 */
public class AdSplashManager implements ISplashLifecycleImpl {
    private static final String TAG = "AdSplashManager";
    private final AdConfig adConfig;
    private final FrameLayout splashAdContainer;
    private KsScene scene;
    private SplashAdListener splashAdListener;
    private KsLoadManager.SplashScreenAdListener splashScreenAdListener;


    private FragmentActivity mActivity;
    private KsSplashScreenAd splashScreenAd;


    public AdSplashManager(FragmentActivity activity, AdConfig adConfig, FrameLayout splashAdContainer, SplashAdListener splashAdListener) {
        mActivity = activity;
        this.adConfig = adConfig;
        mActivity.getLifecycle().addObserver(this);
        this.splashAdContainer = splashAdContainer;
        this.splashAdListener = splashAdListener;

        SplashAdExtraData extraData = new SplashAdExtraData();
        extraData.setDisableShakeStatus(false);

        scene = new KsScene.Builder(Long.parseLong(adConfig.getSplashId()))
                .setSplashExtraData(extraData)
                .build();

        splashScreenAdListener = new KsLoadManager.SplashScreenAdListener() {
            @Override
            public void onError(int code, String msg) {
                Log.e(TAG, "开屏广告请求失败" + code + "  " + msg);
                if (null != splashAdListener) {
                    splashAdListener.jumpToMain();
                }
            }

            @Override
            public void onRequestResult(int adNumber) {
                Log.e(TAG, "开屏广告广告填充" + adNumber);
            }

            @Override
            public void onSplashScreenAdLoad(@NonNull KsSplashScreenAd splashScreenAd) {
                Log.d(TAG, "开屏广告数据返回成功");
                AdSplashManager.this.splashScreenAd = splashScreenAd;
                if (splashAdContainer != null && !mActivity.isFinishing()) {
                    View view = getScreenAdView(splashScreenAd, splashAdListener);
                    splashAdContainer.removeAllViews();
                    splashAdContainer.addView(view);

                } else {
                    if (splashAdListener != null) {
                        splashAdListener.jumpToMain();
                    }
                }
            }
        };

    }

    private View getScreenAdView(@NonNull KsSplashScreenAd splashScreenAd, SplashAdListener splashAdListener) {
        return splashScreenAd.getView(mActivity, new KsSplashScreenAd.SplashScreenAdInteractionListener() {
            @Override
            public void onAdClicked() {
                Log.d(TAG, "onAdClicked: 开屏广告点击");
            }

            @Override
            public void onAdShowError(int i, String s) {
                Log.d(TAG, "onAdShowError: 开屏广告展示失败");
                if (splashAdListener != null) {
                    splashAdListener.jumpToMain();
                }
            }

            @Override
            public void onAdShowEnd() {
                Log.d(TAG, "onAdShowEnd: 开屏广告展示结束");
                if (splashAdListener != null) {
                    splashAdListener.jumpToMain();
                }
            }

            @Override
            public void onAdShowStart() {
                Log.d(TAG, "onAdShowStart: 开屏广告展示开始");
                if (splashAdListener != null) {
                    splashAdListener.onAdShow();
                }
            }

            @Override
            public void onSkippedAd() {
                Log.d(TAG, "onSkippedAd: 开屏广告跳过");
                if (splashAdListener != null) {
                    splashAdListener.jumpToMain();
                }
            }

            @Override
            public void onDownloadTipsDialogShow() {
                Log.d(TAG, "onDownloadTipsDialogShow: 开屏广告下载提示框显示");
            }

            @Override
            public void onDownloadTipsDialogDismiss() {
                Log.d(TAG, "onDownloadTipsDialogDismiss: 开屏广告下载提示框关闭");
            }

            @Override
            public void onDownloadTipsDialogCancel() {
                Log.d(TAG, "onDownloadTipsDialogDismiss: 开屏广告下载提示框关闭");
            }
        });
    }

    /**
     * 加载开屏广告
     */
    public void loadSplashAd() {
        if (null != KsAdSDK.getLoadManager()) {
            KsAdSDK.getLoadManager().loadSplashScreenAd(scene, splashScreenAdListener);
        } else {
            if (null != splashAdListener) {
                splashAdListener.jumpToMain();
            }
        }
    }

    /**
     * 加载开屏广告
     */
    public void loadSplashAd(String splashId) {
        if (null != KsAdSDK.getLoadManager()) {
            scene.setPosId(Long.parseLong(splashId));

            KsAdSDK.getLoadManager().loadSplashScreenAd(scene, splashScreenAdListener);
        } else {
            if (null != splashAdListener) {
                splashAdListener.jumpToMain();
            }
        }
    }


    private void destroy() {
        Log.d(TAG, "destroy: 开屏广告销毁");
        splashScreenAd = null;
        if (null != mActivity) {
            mActivity.getLifecycle().removeObserver(this);
            mActivity = null;
        }
        splashAdContainer.removeAllViews();
        splashAdListener = null;
        splashScreenAdListener = null;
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
