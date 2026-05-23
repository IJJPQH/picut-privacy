package com.custom.adapter.gdt;

import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import com.bytedance.sdk.openadsdk.AdSlot;
import com.bytedance.sdk.openadsdk.mediation.MediationConstant;
import com.bytedance.sdk.openadsdk.mediation.bridge.custom.interstitial.MediationCustomInterstitialLoader;
import com.bytedance.sdk.openadsdk.mediation.custom.MediationCustomServiceConfig;
import com.fenghuajueli.lib_ad.CsjSDKExtensionKt;
import com.qq.e.ads.interstitial2.UnifiedInterstitialAD;
import com.qq.e.ads.interstitial2.UnifiedInterstitialADListener;
import com.qq.e.comm.util.AdError;

import java.util.Objects;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class GdtCustomInterstitialAdapter extends MediationCustomInterstitialLoader {
    private static final String TAG = "GdtCustomInterstitialAdapter";
    private UnifiedInterstitialAD unifiedInterstitialAD;

    @Override
    public void load(Context context, AdSlot adSlot, MediationCustomServiceConfig serviceConfig) {
        ThreadUtils.runOnThreadPool(() -> {
            String slotId = serviceConfig.getADNNetworkSlotId();
            if (TextUtils.isEmpty(slotId)) {
                callLoadFail(-1, "代码位ID不合法");
                return;
            }

            UnifiedInterstitialADListener listener = new UnifiedInterstitialADListener() {
                @Override
                public void onADReceive() {
                    if (isClientBidding()) {
                        double ecpm = unifiedInterstitialAD.getECPM();
                        if (ecpm < 0) {
                            ecpm = 0;
                        }
                        CsjSDKExtensionKt.log(TAG, "ecpm:" + ecpm);
                        CsjSDKExtensionKt.log(TAG, " onInterstitialAdLoad  ecpm:" + ecpm);
                        callLoadSuccess(ecpm);
                    } else {
                        CsjSDKExtensionKt.log(TAG, " onInterstitialAdLoad ");
                        callLoadSuccess();
                    }
                }

                @Override
                public void onVideoCached() {

                }

                @Override
                public void onNoAD(AdError adError) {
                    CsjSDKExtensionKt.log(TAG, " onError   errCode:" + adError.getErrorCode() + "  errMsg:" + adError.getErrorCode());
                    callLoadFail(adError.getErrorCode(), adError.getErrorMsg());
                }

                @Override
                public void onADOpened() {
                    CsjSDKExtensionKt.log(TAG, " onAdShow");
                    callInterstitialShow();
                }

                @Override
                public void onADExposure() {

                }

                @Override
                public void onADClicked() {
                    CsjSDKExtensionKt.log(TAG, "  onAdClicked");
                    callInterstitialAdClick();
                }

                @Override
                public void onADLeftApplication() {

                }

                @Override
                public void onADClosed() {
                    CsjSDKExtensionKt.log(TAG, " onAdClosed");
                    callInterstitialClosed();
                }

                @Override
                public void onRenderSuccess() {

                }

                @Override
                public void onRenderFail() {

                }
            };

            if (context instanceof Activity) {
                unifiedInterstitialAD = new UnifiedInterstitialAD((Activity) context, slotId, listener);
                unifiedInterstitialAD.loadAD();
            } else {
                callLoadFail(-1, "context必须为Activity");
            }
        });

    }

    @Override
    public void showAd(Activity activity) {
        Log.i(TAG, " 自定义的showAd");
        ThreadUtils.runOnUIThread(() -> unifiedInterstitialAD.show(activity));
    }


    /**
     * 是否clientBidding广告
     */
    public boolean isClientBidding() {
        return getBiddingType() == MediationConstant.AD_TYPE_CLIENT_BIDING;
    }

    @Override
    public MediationConstant.AdIsReadyStatus isReadyCondition() {
        Future<MediationConstant.AdIsReadyStatus> future = ThreadUtils.runOnThreadPool(() -> {
            if (unifiedInterstitialAD != null && unifiedInterstitialAD.isValid()) {
                return MediationConstant.AdIsReadyStatus.AD_IS_READY;
            } else {
                return MediationConstant.AdIsReadyStatus.AD_IS_NOT_READY;
            }
        });
        try {
            MediationConstant.AdIsReadyStatus result = future.get(500, TimeUnit.MILLISECONDS);//设置500毫秒的总超时，避免线程阻塞
            return Objects.requireNonNullElse(result, MediationConstant.AdIsReadyStatus.AD_IS_NOT_READY);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MediationConstant.AdIsReadyStatus.AD_IS_NOT_READY;
    }
}