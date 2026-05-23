package com.custom.adapter.gdt;

import android.content.Context;

import com.bytedance.sdk.openadsdk.mediation.bridge.custom.MediationCustomInitLoader;
import com.bytedance.sdk.openadsdk.mediation.custom.MediationCustomInitConfig;
import com.fenghuajueli.lib_ad.CsjSDKExtensionKt;
import com.qq.e.comm.managers.GDTAdSdk;
import com.qq.e.comm.managers.setting.GlobalSetting;
import com.qq.e.comm.managers.status.SDKStatus;

import java.util.HashMap;
import java.util.Map;

public class GdtCustomInit extends MediationCustomInitLoader {
    private static final String TAG = "GdtCustomInit";

    @Override
    public void initializeADN(Context context, MediationCustomInitConfig customInitConfig, Map<String, Object> localExtra) {
        if (!isInit()) {
            new Thread(() -> {
                CsjSDKExtensionKt.log(TAG, "GDTAdSdk.initWithoutStart");
                GDTAdSdk.initWithoutStart(context, customInitConfig.getAppId());

                GlobalSetting.setPersonalizedState(0);
                HashMap<String, Boolean> params = new HashMap<>();
                params.put("ssid", false);
                params.put("bssid", false);
                params.put("mac_address", false);
                params.put("android_id", false);
                params.put("device_id", false);
                params.put("wipaddr", false);
                GlobalSetting.setAgreeReadPrivacyInfo(params);
                GlobalSetting.setEnableCollectAppInstallStatus(false);

                CsjSDKExtensionKt.log(TAG, "GDTAdSdk.start");
                GDTAdSdk.start(new GDTAdSdk.OnStartListener() {
                    @Override
                    public void onStartSuccess() {
                        CsjSDKExtensionKt.log(TAG, "GDTAdSdk初始化成功 版本号：" + SDKStatus.getIntegrationSDKVersion());
                        callInitSuccess();
                    }

                    @Override
                    public void onStartFailed(Exception e) {
                        CsjSDKExtensionKt.log(TAG, "GDTAdSdk初始化失败 版本号：" + SDKStatus.getIntegrationSDKVersion());
                    }
                });
            }).start();
        }
    }

    @Override
    public String getNetworkSdkVersion() {
        return SDKStatus.getIntegrationSDKVersion();
    }
}