package com.ijianji.libgdtad;

import android.text.TextUtils;
import android.util.Log;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;

import com.qq.e.ads.cfg.VideoOption;
import com.qq.e.ads.nativ.ADSize;
import com.qq.e.ads.nativ.NativeExpressAD;
import com.qq.e.ads.nativ.NativeExpressADView;
import com.qq.e.ads.nativ.NativeExpressMediaListener;
import com.qq.e.comm.constants.AdPatternType;
import com.qq.e.comm.util.AdError;

import java.util.List;

/**
 * 信息流广告管理类,
 * 已实现生命周期监听，activity销毁时会自动销毁全屏广告
 */
public class AdFeedManager implements ISplashLifecycleImpl {
    private static final String TAG = "AdFeedManager";
    private  String feedAdId;
    private final AdShowUtils.AdCloseListener listener;

    private FragmentActivity mActivity;

    private NativeExpressAD nativeExpressAD;
    private NativeExpressADView nativeExpressADView;
    private NativeExpressAD.NativeExpressADListener nativeExpressADListener;

    private final NativeExpressMediaListener expressMediaListener = new NativeExpressMediaListener() {
        @Override
        public void onVideoInit(NativeExpressADView nativeExpressADView) {

        }

        @Override
        public void onVideoLoading(NativeExpressADView nativeExpressADView) {

        }

        @Override
        public void onVideoCached(NativeExpressADView nativeExpressADView) {

        }

        @Override
        public void onVideoReady(NativeExpressADView nativeExpressADView, long l) {

        }

        @Override
        public void onVideoStart(NativeExpressADView nativeExpressADView) {

        }

        @Override
        public void onVideoPause(NativeExpressADView nativeExpressADView) {

        }

        @Override
        public void onVideoComplete(NativeExpressADView nativeExpressADView) {

        }

        @Override
        public void onVideoError(NativeExpressADView nativeExpressADView, AdError adError) {

        }

        @Override
        public void onVideoPageOpen(NativeExpressADView nativeExpressADView) {

        }

        @Override
        public void onVideoPageClose(NativeExpressADView nativeExpressADView) {

        }
    };

    /**
     * @param activity
     */
    public AdFeedManager(FragmentActivity activity, String feedAdId, AdShowUtils.AdCloseListener listener) {
        mActivity = activity;
        this.feedAdId = feedAdId;
        this.listener = listener;
    }

    // 1.加载广告，先设置加载上下文环境和条件
    public void refreshAd(FrameLayout container) {
        if ( TextUtils.isEmpty(feedAdId)) {
            Log.i(TAG, "信息流广告ID不存在");
            if (null != listener) {
                listener.onAdError();
            }
            return;
        }
        // 2.设置监听器，监听广告状态
        nativeExpressADListener = new NativeExpressAD.NativeExpressADListener() {
            @Override
            public void onADLoaded(List<NativeExpressADView> adList) {
                Log.i(TAG, "信息流广告加载数量: " + adList.size());
                // 释放前一个 NativeExpressADView 的资源
                if (nativeExpressADView != null) {
                    nativeExpressADView.destroy();
                }
                // 3.返回数据后，SDK 会返回可以用于展示 NativeExpressADView 列表
                nativeExpressADView = adList.get(0);
                if (nativeExpressADView.getBoundData().getAdPatternType() == AdPatternType.NATIVE_VIDEO) {
                    nativeExpressADView.setMediaListener(expressMediaListener);
                }
                nativeExpressADView.render();
                if (container.getChildCount() > 0) {
                    container.removeAllViews();
                }

                // 需要保证 View 被绘制的时候是可见的，否则将无法产生曝光和收益。
                container.addView(nativeExpressADView);
            }

            @Override
            public void onRenderFail(NativeExpressADView nativeExpressADView) {
                Log.i(TAG, "信息流广告渲染失败");
            }

            @Override
            public void onRenderSuccess(NativeExpressADView nativeExpressADView) {
                Log.i(TAG, "信息流广告渲染成功");
            }

            @Override
            public void onADExposure(NativeExpressADView nativeExpressADView) {
                Log.i(TAG, "信息流广告得到曝光");
            }

            @Override
            public void onADClicked(NativeExpressADView nativeExpressADView) {
                Log.i(TAG, "信息流广告点击");
            }

            @Override
            public void onADClosed(NativeExpressADView nativeExpressADView) {
                Log.i(TAG, "信息流广告关闭");
                if (null != listener) {
                    listener.onAdClose();
                }
            }

            @Override
            public void onADLeftApplication(NativeExpressADView nativeExpressADView) {
            }

            @Override
            public void onNoAD(AdError adError) {
                Log.i(TAG, "没有信息流广告  " + adError.getErrorCode() + "," + adError.getErrorMsg());
                if (null != listener) {
                    listener.onAdError();
                }
            }
        };
        nativeExpressAD = new NativeExpressAD(mActivity, new ADSize(ADSize.FULL_WIDTH, ADSize.AUTO_HEIGHT), feedAdId, nativeExpressADListener); // 传入Activity
        // 注意：如果您在平台上新建平台模板广告位时，选择了支持视频，那么可以进行个性化设置（可选）
        nativeExpressAD.setVideoOption(new VideoOption.Builder()
                .setAutoPlayPolicy(VideoOption.AutoPlayPolicy.WIFI) // WIFI 环境下可以自动播放视频
                .setAutoPlayMuted(true) // 自动播放时为静音
                .build()); //
        nativeExpressAD.loadAD(1);
    }


    public void destroy() {
        Log.d(TAG, "destroy: 销毁信息流广告");

        // 4.使用完了每一个 NativeExpressADView 之后都要释放掉资源
        if (nativeExpressADView != null) {
            nativeExpressADView.destroy();
        }

        if (null != mActivity) {
            mActivity.getLifecycle().removeObserver(this);
            mActivity = null;
        }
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
