package com.custom.adapter.gdt;

import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;

import com.bytedance.sdk.openadsdk.AdSlot;
import com.bytedance.sdk.openadsdk.mediation.MediationConstant;
import com.bytedance.sdk.openadsdk.mediation.bridge.custom.reward.MediationCustomRewardVideoLoader;
import com.bytedance.sdk.openadsdk.mediation.custom.MediationCustomServiceConfig;
import com.bytedance.sdk.openadsdk.mediation.custom.MediationRewardItem;
import com.fenghuajueli.lib_ad.CsjSDKExtensionKt;
import com.qq.e.ads.rewardvideo.RewardVideoAD;
import com.qq.e.ads.rewardvideo.RewardVideoADListener;
import com.qq.e.comm.util.AdError;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class GdtCustomRewardAdapter extends MediationCustomRewardVideoLoader {

    private static final String TAG = GdtCustomRewardAdapter.class.getSimpleName();

    private RewardVideoAD rewardVideoAD;

    @Override
    public void load(Context context, AdSlot adSlot, MediationCustomServiceConfig mediationCustomServiceConfig) {
        ThreadUtils.runOnUIThread(() -> {
            String slotId = mediationCustomServiceConfig.getADNNetworkSlotId();
            if (TextUtils.isEmpty(slotId)) {
                callLoadFail(-1, "代码位ID不合法");
                return;
            }

            rewardVideoAD = new RewardVideoAD(context, slotId, new RewardVideoADListener() {
                @Override
                public void onADLoad() {
                    if (isClientBidding()) {
                        double ecpm = rewardVideoAD.getECPM();
                        if (ecpm < 0) {
                            ecpm = 0;
                        }
                        CsjSDKExtensionKt.log(TAG, "ecpm:" + ecpm);
                        callLoadSuccess(ecpm);
                    } else {
                        callLoadSuccess();
                    }
                }

                @Override
                public void onVideoCached() {
                    if (rewardVideoAD != null) {
                        rewardVideoAD.showAD();
                    }
                }

                @Override
                public void onADShow() {
                    callRewardVideoAdShow();
                }

                @Override
                public void onADExpose() {

                }

                @Override
                public void onReward(Map<String, Object> map) {
                    float amount = 0f;
                    String name = "";
                    if (adSlot != null && adSlot.getMediationAdSlot() != null) {
                        amount = adSlot.getMediationAdSlot().getRewardAmount();
                    }
                    if (adSlot != null && adSlot.getMediationAdSlot() != null) {
                        name = adSlot.getMediationAdSlot().getRewardName();
                    }
                    float finalAmount = amount;
                    String finalName = name;
                    callRewardVideoRewardVerify(new MediationRewardItem() {
                        @Override
                        public boolean rewardVerify() {
                            return true;
                        }

                        @Override
                        public float getAmount() {
                            return finalAmount;
                        }

                        @Override
                        public String getRewardName() {
                            return finalName;
                        }

                        @Override
                        public Map<String, Object> getCustomData() {
                            return null;
                        }
                    });
                }

                @Override
                public void onADClick() {
                    callRewardVideoAdClick();
                }

                @Override
                public void onVideoComplete() {
                    callRewardVideoComplete();
                }

                @Override
                public void onADClose() {
                    callRewardVideoAdClosed();
                }

                @Override
                public void onError(AdError adError) {
                    callLoadFail(adError.getErrorCode(), adError.getErrorMsg());
                }
            }, true);
            rewardVideoAD.loadAD();
        });
    }

    @Override
    public MediationConstant.AdIsReadyStatus isReadyCondition() {
        Future<MediationConstant.AdIsReadyStatus> future = ThreadUtils.runOnThreadPool(() -> {
            if (rewardVideoAD != null && rewardVideoAD.isValid()) {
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

    @Override
    public void onPause() {
    }

    @Override
    public void onResume() {
    }

    @Override
    public void onDestroy() {
    }

    @Override
    public void receiveBidResult(boolean win, double winnerPrice, int loseReason, Map<String, Object> extra) {
        super.receiveBidResult(win, winnerPrice, loseReason, extra);
    }

    @Override
    public void showAd(Activity activity) {
        if (rewardVideoAD != null) {
            rewardVideoAD.showAD(activity);
        }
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