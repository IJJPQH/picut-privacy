package com.custom.adapter.gdt;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import com.bytedance.sdk.openadsdk.AdSlot;
import com.bytedance.sdk.openadsdk.mediation.MediationConstant;
import com.bytedance.sdk.openadsdk.mediation.bridge.custom.native_ad.MediationCustomNativeLoader;
import com.bytedance.sdk.openadsdk.mediation.custom.MediationCustomServiceConfig;
import com.fenghuajueli.lib_ad.CsjSDKExtensionKt;
import com.qq.e.ads.cfg.VideoOption;
import com.qq.e.ads.nativ.ADSize;
import com.qq.e.ads.nativ.NativeExpressAD;
import com.qq.e.ads.nativ.NativeExpressADView;
import com.qq.e.comm.util.AdError;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GdtCustomFeedAdapter extends MediationCustomNativeLoader {
    private static final String TAG = GdtCustomFeedAdapter.class.getSimpleName();
    private GdtFeedExpressAd ksNativeExpressAdLoader;

    @Override
    public void load(Context context, AdSlot adSlot, MediationCustomServiceConfig serviceConfig) {
        getAdm();
        getExtraDataNoParse();
        ThreadUtils.runOnThreadPool(() -> {
            String slotId = serviceConfig.getADNNetworkSlotId();
            if (TextUtils.isEmpty(slotId)) {
                callLoadFail(-1, "代码位ID不合法");
                return;
            }
            if (isNativeAd()) {
                CsjSDKExtensionKt.log(TAG, "自渲染");
                callLoadFail(-1, "未实现自渲染信息流广告");
            } else {
                NativeExpressAD.NativeExpressADListener nativeExpressADListener = new NativeExpressAD.NativeExpressADListener() {
                    @Override
                    public void onADLoaded(List<NativeExpressADView> list) {
                        if (list == null) {
                            CsjSDKExtensionKt.log(TAG, " feed模板广告广告成功，但没有返回数据");
                        } else {
                            CsjSDKExtensionKt.log(TAG, " feed模板广告广告成功，数量:" + list.size());
                        }
                        if (list == null || list.isEmpty()) {
                            callLoadFail(9999, "没有返回数据");
                            return;
                        }
                        List<GdtFeedExpressAd> adList = new ArrayList<>();
                        ksNativeExpressAdLoader = new GdtFeedExpressAd(context, list.get(0));
                        adList.add(ksNativeExpressAdLoader);
                        callLoadSuccess(adList);
                    }

                    @Override
                    public void onRenderFail(NativeExpressADView nativeExpressADView) {
                        CsjSDKExtensionKt.log(TAG, "信息流广告渲染失败");
                        ksNativeExpressAdLoader.callRenderFail(null, 111, "信息流广告渲染失败");
                    }

                    @Override
                    public void onRenderSuccess(NativeExpressADView nativeExpressADView) {
                        CsjSDKExtensionKt.log(TAG, "信息流广告渲染成功");
                        ksNativeExpressAdLoader.callRenderSuccess(MediationConstant.FULL_WIDTH, MediationConstant.AUTO_HEIGHT);
                    }

                    @Override
                    public void onADExposure(NativeExpressADView nativeExpressADView) {
                        CsjSDKExtensionKt.log(TAG, "信息流广告得到曝光");
                    }

                    @Override
                    public void onADClicked(NativeExpressADView nativeExpressADView) {
                        Log.d(TAG, "onADClicked");
                        ksNativeExpressAdLoader.callAdClick();
                    }

                    @Override
                    public void onADClosed(NativeExpressADView nativeExpressADView) {
                        CsjSDKExtensionKt.log(TAG, "信息流广告关闭");

                    }

                    @Override
                    public void onADLeftApplication(NativeExpressADView nativeExpressADView) {
                    }

                    @Override
                    public void onNoAD(AdError adError) {
                        CsjSDKExtensionKt.log(TAG, "onNoAD errorCode = " + adError.getErrorCode() + " errorMessage = " + adError.getErrorMsg());
                        callLoadFail(adError.getErrorCode(), adError.getErrorMsg());
                    }
                };
                NativeExpressAD nativeExpressAD = new NativeExpressAD(context, new ADSize(ADSize.FULL_WIDTH, ADSize.AUTO_HEIGHT), slotId, nativeExpressADListener);
                // 注意：如果您在平台上新建平台模板广告位时，选择了支持视频，那么可以进行个性化设置（可选）
                nativeExpressAD.setVideoOption(new VideoOption.Builder()
                        .setAutoPlayPolicy(VideoOption.AutoPlayPolicy.WIFI) // WIFI 环境下可以自动播放视频
                        .setAutoPlayMuted(true) // 自动播放时为静音
                        .build());
                nativeExpressAD.loadAD(1);
            }
        });
    }

    @Override
    public void receiveBidResult(boolean win, double winnerPrice, int loseReason, Map<String, Object> extra) {

    }

}
