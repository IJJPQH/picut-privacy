package com.custom.adapter.gdt;

import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import com.bytedance.sdk.openadsdk.AdSlot;
import com.bytedance.sdk.openadsdk.mediation.MediationConstant;
import com.bytedance.sdk.openadsdk.mediation.bridge.custom.banner.MediationCustomBannerLoader;
import com.bytedance.sdk.openadsdk.mediation.custom.MediationCustomServiceConfig;
import com.fenghuajueli.lib_ad.CsjSDKExtensionKt;
import com.qq.e.ads.banner2.UnifiedBannerADListener;
import com.qq.e.ads.banner2.UnifiedBannerView;
import com.qq.e.comm.util.AdError;

import java.util.Map;

public class GdtCustomerBannerAdapter extends MediationCustomBannerLoader {

    private static final String TAG = GdtCustomerBannerAdapter.class.getSimpleName();

    private UnifiedBannerView bannerView;

    @Override
    public void load(Context context, AdSlot adSlot, MediationCustomServiceConfig mediationCustomServiceConfig) {
        ThreadUtils.runOnThreadPool(() -> {
            int subAdType = mediationCustomServiceConfig.getSubAdtype();
            if (subAdType == MediationConstant.SUB_ADTYPE_BANNER) {
                callLoadFail(-1, "不存在banner类型");
                return;
            }
            if (subAdType == MediationConstant.SUB_ADTYPE_FEED) {
                int adStyleType = mediationCustomServiceConfig.getAdStyleType();
                String slotId = mediationCustomServiceConfig.getADNNetworkSlotId();
                if (TextUtils.isEmpty(slotId)) {
                    callLoadFail(-1, "代码位ID不合法");
                    return;
                }

                if (adStyleType == MediationConstant.TYPE_NATIVE_AD) {
                    callLoadFail(-1, "未实现自渲染banner广告");
                    return;
                }

                UnifiedBannerADListener listener = new UnifiedBannerADListener() {
                    @Override
                    public void onNoAD(AdError adError) {
                        CsjSDKExtensionKt.log(TAG, "onNoAD errorCode = " + adError.getErrorCode() + " errorMessage = " + adError.getErrorMsg());
                        callLoadFail(adError.getErrorCode(), adError.getErrorMsg());
                    }

                    @Override
                    public void onADReceive() {
                        if (isClientBidding()) {
                            double ecpm = bannerView.getECPM();
                            if (ecpm < 0) {
                                ecpm = 0;
                            }
                            Log.e(TAG, "ecpm:" + ecpm);
                            callLoadSuccess(ecpm);
                        } else {
                            callLoadSuccess();
                        }
                    }

                    @Override
                    public void onADExposure() {
                        callBannerAdShow();
                    }

                    @Override
                    public void onADClosed() {
                        callBannerAdClosed();
                    }

                    @Override
                    public void onADClicked() {
                        callBannerAdClick();
                    }

                    @Override
                    public void onADLeftApplication() {

                    }
                };
                if (context instanceof Activity) {
                    bannerView = new UnifiedBannerView((Activity) context, slotId, listener);
                    bannerView.setRefresh(0);
                    bannerView.loadAD();
                } else {
                    callLoadFail(-1, "context必须为Activity");
                }
            }
        });
    }

    @Override
    public View getAdView() {
        return bannerView;
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void receiveBidResult(boolean win, double winnerPrice, int loseReason, Map<String, Object> extra) {
        super.receiveBidResult(win, winnerPrice, loseReason, extra);
        CsjSDKExtensionKt.log(TAG, "receiveBidResult: win: " + win + ", winnerPrice: " + winnerPrice + ", loseReason: " + loseReason + ", extra: " + extra);
    }

    /**
     * 是否clientBidding广告
     *
     * @return
     */
    public boolean isClientBidding() {
        return getBiddingType() == MediationConstant.AD_TYPE_CLIENT_BIDING;
    }
}