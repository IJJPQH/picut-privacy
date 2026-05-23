package com.custom.adapter.gdt;

import android.content.Context;
import android.util.Log;
import android.view.View;

import com.bytedance.sdk.openadsdk.mediation.bridge.custom.native_ad.MediationCustomNativeAd;
import com.fenghuajueli.lib_ad.CsjSDKExtensionKt;
import com.qq.e.ads.nativ.NativeExpressADView;

public class GdtFeedExpressAd extends MediationCustomNativeAd {
    private static final String TAG = GdtFeedExpressAd.class.getSimpleName();

    private final NativeExpressADView expressADView;


    public GdtFeedExpressAd(Context context, NativeExpressADView feedAd) {
        this.expressADView = feedAd;

        if (isClientBidding()) {//bidding广告类型
            double ecpm = feedAd.getECPM();//当无权限调用该接口时，SDK会返回错误码-1
            if (ecpm < 0) {
                ecpm = 0;
            }
            CsjSDKExtensionKt.log(TAG, "ecpm:" + ecpm);
            setBiddingPrice(ecpm);
        }

        setExpressAd(true);
    }

    @Override
    public void render() {
        super.render();
        Log.d(TAG, "render");
        if (expressADView != null) {
            expressADView.render();
        }
    }

    @Override
    public View getExpressView() {
        return expressADView;
    }
}