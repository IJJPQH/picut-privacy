package com.custom.adapter.gdt;

import android.content.Context;
import android.text.TextUtils;
import android.view.ViewGroup;

import com.bytedance.sdk.openadsdk.AdSlot;
import com.bytedance.sdk.openadsdk.mediation.MediationConstant;
import com.bytedance.sdk.openadsdk.mediation.bridge.custom.splash.MediationCustomSplashLoader;
import com.bytedance.sdk.openadsdk.mediation.custom.MediationCustomServiceConfig;
import com.fenghuajueli.lib_ad.CsjSDKExtensionKt;
import com.qq.e.ads.splash.SplashAD;
import com.qq.e.ads.splash.SplashADListener;
import com.qq.e.comm.util.AdError;

import java.util.Objects;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class GdtCustomSplashAdapter extends MediationCustomSplashLoader {
    private static final String TAG = GdtCustomSplashAdapter.class.getSimpleName();
    private SplashAD mSplashAd;

    @Override
    public void load(Context context, AdSlot adSlot, MediationCustomServiceConfig serviceConfig) {
        ThreadUtils.runOnThreadPool(() -> {
            String slotId = serviceConfig.getADNNetworkSlotId();
            if (TextUtils.isEmpty(slotId)) {
                callLoadFail(-1, "代码位ID不合法");
                return;
            }

            mSplashAd = new SplashAD(context, slotId, new SplashADListener() {
                @Override
                public void onADDismissed() {
                    CsjSDKExtensionKt.log(TAG, "GdtCustomSplashAdapter onADDismissed");
                    callSplashAdDismiss();
                }

                @Override
                public void onNoAD(AdError adError) {
                    CsjSDKExtensionKt.log(TAG, "GdtCustomSplashAdapter onError:" + adError.getErrorCode() + "  s:" + adError.getErrorMsg());
                    callLoadFail(adError.getErrorCode(), adError.getErrorMsg());
                }

                @Override
                public void onADPresent() {
                    CsjSDKExtensionKt.log(TAG, "GdtCustomSplashAdapter onADPresent");
                    callSplashAdShow();
                }

                @Override
                public void onADClicked() {
                    CsjSDKExtensionKt.log(TAG, "GdtCustomSplashAdapter onADClicked");
                    callSplashAdClicked();
                }

                @Override
                public void onADTick(long l) {

                }

                @Override
                public void onADExposure() {

                }

                @Override
                public void onADLoaded(long l) {
                    CsjSDKExtensionKt.log(TAG, "GdtCustomSplashAdapter onADLoaded");
                    if (isClientBidding()) {
                        double ecpm = mSplashAd.getECPM();
                        if (ecpm < 0) {
                            ecpm = 0;
                        }
                        CsjSDKExtensionKt.log(TAG, "ecpm:" + ecpm);
                        callLoadSuccess(ecpm);
                    } else {
                        callLoadSuccess();
                    }

                }
            });
            CsjSDKExtensionKt.log(TAG, "GdtCustomSplashAdapter loadSplashScreenAd id:" + slotId);
            mSplashAd.fetchAdOnly();
        });
    }

    @Override
    public void showAd(ViewGroup container) {
        CsjSDKExtensionKt.log(TAG, "GdtCustomSplashAdapter showAd");
        ThreadUtils.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                if (mSplashAd != null) {
                    mSplashAd.showAd(container);
                }
            }
        });
    }

    @Override
    public MediationConstant.AdIsReadyStatus isReadyCondition() {
        Future<MediationConstant.AdIsReadyStatus> future = ThreadUtils.runOnThreadPool(() -> {
            if (mSplashAd != null && mSplashAd.isValid()) {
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


    /**
     * 是否clientBidding广告
     *
     * @return
     */
    public boolean isClientBidding() {
        return getBiddingType() == MediationConstant.AD_TYPE_CLIENT_BIDING;
    }

    /**
     * 是否serverBidding广告
     *
     * @return
     */
    public boolean isServerBidding() {
        return getBiddingType() == MediationConstant.AD_TYPE_SERVER_BIDING;
    }
}