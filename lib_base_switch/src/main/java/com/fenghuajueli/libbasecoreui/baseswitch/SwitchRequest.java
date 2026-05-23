package com.fenghuajueli.libbasecoreui.baseswitch;

import android.os.Build;
import android.text.TextUtils;

import com.fenghuajueli.lib_net.common.RetrofitUtils;
import com.fenghuajueli.libbasecoreui.constants.AppConfigInfo;
import com.fenghuajueli.libbasecoreui.constants.SwitchNetConstants;
import com.fenghuajueli.libbasecoreui.listener.BaseCallBackListener;

import org.apache.commons.codec.binary.Base64;

import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;

import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;

/**
 * 将所有的接口请求做成工具类 直接调用,每个接口都需要传入当前界面的生面周期监听管理类
 */
public class SwitchRequest {


    /**
     * 获取开关值
     *
     * @param baseCallBackListener
     */
    public static void getSwitchKey(long timestamp, String nonce, String appId, String channel, final BaseCallBackListener<String> baseCallBackListener) {
        baseCallBackListener.onHandlerStart();
        Observer observer = new Observer<String>() {
            @Override
            public void onSubscribe(Disposable d) {

            }

            @Override
            public void onNext(String data) {
                baseCallBackListener.onSuccess(data);
            }

            @Override
            public void onError(Throwable e) {
                baseCallBackListener.onFailed(e.toString());
            }

            @Override
            public void onComplete() {

            }
        };
        if (AppConfigInfo.APP_DEBUG) {
            RetrofitUtils.getRetrofitStringBuilder(SwitchNetConstants.BASE_SWITCH_KEY_URL).build()
                    .create(KeyService.class)
                    .getChanneltestKeys(appId, channel, timestamp, nonce, 0, AppConfigInfo.VERSION_CODE)
                    .subscribe(observer);
        } else {
            RetrofitUtils.getRetrofitStringBuilder(SwitchNetConstants.BASE_SWITCH_KEY_URL).build()
                    .create(KeyService.class)
                    .getChannelreleaseKeys(appId, channel, timestamp, nonce, AppConfigInfo.VERSION_CODE)
                    .subscribe(observer);
        }
    }

    /**
     * 获取登录相关值
     *
     * @param baseCallBackListener
     */
    public static void getLoginSwitchKey(long timestamp, String nonce, String appId, final BaseCallBackListener<String> baseCallBackListener) {
        baseCallBackListener.onHandlerStart();
        Observer observer = new Observer<String>() {
            @Override
            public void onSubscribe(Disposable d) {

            }

            @Override
            public void onNext(String data) {
                baseCallBackListener.onSuccess(data);
            }

            @Override
            public void onError(Throwable e) {
                baseCallBackListener.onFailed(e.toString());
            }

            @Override
            public void onComplete() {

            }
        };
        if (AppConfigInfo.APP_DEBUG) {
            RetrofitUtils.getRetrofitStringBuilder(SwitchNetConstants.BASE_SWITCH_KEY_URL).build()
                    .create(KeyService.class)
                    .getTestLoginKeys(appId, timestamp, nonce, AppConfigInfo.AliLoginSdkVersion)
                    .subscribe(observer);
        } else {
            RetrofitUtils.getRetrofitStringBuilder(SwitchNetConstants.BASE_SWITCH_KEY_URL).build()
                    .create(KeyService.class)
                    .getReleaseLoginKeys(appId, timestamp, nonce, AppConfigInfo.AliLoginSdkVersion)
                    .subscribe(observer);
        }
    }

    private static final String AES_ECB_KEY = "jLmYYBrjopPARADZ";

    public static String decryptECB(String encode) {
        String decoded = "";
        if (TextUtils.isEmpty(encode)) {
            return decoded;
        }
        byte[] decodeBase64 = Base64.decodeBase64(encode.getBytes());
        int length = decodeBase64.length;
        int add = 16 - length % 16;
        if (add == 16) {
            add = 0;
        }
        byte[] decodeContentNew = new byte[length + add];
        //填充'\0'
        for (int i = 0; i < length + add; i++) {
            if (i < length) {
                decodeContentNew[i] = decodeBase64[i];
            } else {
                decodeContentNew[i] = '\0';
            }
        }
        try {
            Key keys = new SecretKeySpec(AES_ECB_KEY.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, keys);
            byte[] ret = cipher.doFinal(decodeContentNew);
            decoded = new String(ret);
            return decoded.trim();
        } catch (NoSuchAlgorithmException | InvalidKeyException | NoSuchPaddingException | IllegalBlockSizeException | BadPaddingException e) {
            e.printStackTrace();
        }
        return decoded;
    }


    /**
     * 获取v3广告模式配置
     *
     * @param versionCode
     * @param timestamp
     * @param nonce
     * @param appId
     * @param channel
     * @param onBaseClick
     */
    public static void getV3AdSwitch(
            int versionCode,
            Long timestamp,
            String nonce,
            String appId,
            String channel,
            BaseCallBackListener<String> onBaseClick
    ) {
        onBaseClick.onHandlerStart();
        Observer observer = new Observer<String>() {
            @Override
            public void onSubscribe(Disposable d) {

            }

            @Override
            public void onNext(String data) {
                onBaseClick.onSuccess(data);
            }

            @Override
            public void onError(Throwable e) {
                onBaseClick.onFailed(e.toString());
            }

            @Override
            public void onComplete() {

            }
        };
        if (AppConfigInfo.APP_DEBUG) {
            RetrofitUtils.getRetrofitStringBuilder(SwitchNetConstants.BASE_SWITCH_KEY_URL).build()
                    .create(KeyService.class)
                    .getV3SwitchKeyDebug(appId, channel, timestamp, nonce, versionCode)
                    .subscribe(observer);
        } else {
            RetrofitUtils.getRetrofitStringBuilder(SwitchNetConstants.BASE_SWITCH_KEY_URL).build()
                    .create(KeyService.class)
                    .getV3SwitchKey(appId, channel, timestamp, nonce, versionCode)
                    .subscribe(observer);
        }
    }

    /**
     * 获取v4广告模式配置
     *
     * @param versionCode
     * @param timestamp
     * @param nonce
     * @param appId
     * @param channel
     * @param onBaseClick
     */
    public static void getV4AdSwitch(
            int versionCode,
            Long timestamp,
            String nonce,
            String appId,
            String channel,
            String oaid,
            String userDeviceInfoBase64,
            BaseCallBackListener<String> onBaseClick
    ) {
        onBaseClick.onHandlerStart();
        Observer observer = new Observer<String>() {
            @Override
            public void onSubscribe(Disposable d) {

            }

            @Override
            public void onNext(String data) {
                onBaseClick.onSuccess(data);
            }

            @Override
            public void onError(Throwable e) {
                onBaseClick.onFailed(e.toString());
            }

            @Override
            public void onComplete() {

            }
        };
        RetrofitUtils.getRetrofitStringBuilder(SwitchNetConstants.BASE_SWITCH_KEY_URL).build()
                .create(KeyService.class)
                .getV4SwitchKey(
                        AppConfigInfo.APP_DEBUG ? "api-test" : "api",
                        appId,
                        channel,
                        timestamp,
                        nonce,
                        versionCode,
                        oaid,
                        Build.BRAND,
                        userDeviceInfoBase64)
                .subscribe(observer);

    }

    /**
     * 获取TopOn的key
     *
     * @param timestamp
     * @param nonce
     * @param appId
     * @param onBaseClick
     */
    public static void getTopOnAdSwitch(
            Long timestamp,
            String nonce,
            String appId,
            BaseCallBackListener<String> onBaseClick
    ) {
        onBaseClick.onHandlerStart();
        Observer observer = new Observer<String>() {
            @Override
            public void onSubscribe(Disposable d) {

            }

            @Override
            public void onNext(String data) {
                onBaseClick.onSuccess(data);
            }

            @Override
            public void onError(Throwable e) {
                onBaseClick.onFailed(e.toString());
            }

            @Override
            public void onComplete() {

            }
        };
        RetrofitUtils.getRetrofitStringBuilder(SwitchNetConstants.BASE_SWITCH_KEY_URL).build()
                .create(KeyService.class)
                .getTopOnKey(
                        appId,
                        timestamp,
                        nonce,
                        "topon")
                .subscribe(observer);

    }
}
