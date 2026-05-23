package com.ijianji.lib_onekeylogin;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import com.mobile.auth.gatewayauth.AuthRegisterXmlConfig;
import com.mobile.auth.gatewayauth.AuthUIConfig;
import com.mobile.auth.gatewayauth.PhoneNumberAuthHelper;
import com.mobile.auth.gatewayauth.TokenResultListener;
import com.mobile.auth.gatewayauth.model.TokenRet;
import com.mobile.auth.gatewayauth.ui.AbstractPnsViewDelegate;

/**
 * @Author: sz_ijj
 * @Date: 2024-01-19 14:23
 **/
public class OneKeyLoginUtils {
    private Context context;
    private PhoneNumberAuthHelper mPhoneNumberAuthHelper;
    private TokenResultListener mTokenResultListener;
    LoadingListener loadingListener;
    AuthTokenListener authTokenListener;
    private String authKey = "";
    private boolean isHidePrivacyCheckBox = false;

    public void setLoadingListener(LoadingListener loadingListener) {
        this.loadingListener = loadingListener;
    }

    public void setAuthTokenListener(AuthTokenListener authTokenListener) {
        this.authTokenListener = authTokenListener;
    }

    public OneKeyLoginUtils(Context context, String authKey, boolean isHidePrivacyCheckBox) {
        this.context = context;
        this.authKey = authKey;
        this.isHidePrivacyCheckBox = isHidePrivacyCheckBox;
        this.initOneKeyLogin(authKey);
    }

    private void initOneKeyLogin(String authKey) {
        this.mTokenResultListener = new TokenResultListener() {
            public void onTokenSuccess(String s) {
                OneKeyLoginUtils.this.hideLoading();
                TokenRet tokenRet = TokenRet.fromJson(s);
                if ("600024".equals(tokenRet.getCode())) {
                    OneKeyLoginUtils.this.getOneKeyLoginToken();
                } else if ("600000".equals(tokenRet.getCode())) {
                    OneKeyLoginUtils.this.mPhoneNumberAuthHelper.hideLoginLoading();
                    OneKeyLoginUtils.this.mPhoneNumberAuthHelper.quitLoginPage();
                    OneKeyLoginUtils.this.authTokenListener.authTokenSuccess(tokenRet.getToken());
                } else if (!"600001".equals(tokenRet.getCode())) {
                    OneKeyLoginUtils.this.showToast(tokenRet.getMsg());
                }

            }

            public void onTokenFailed(String s) {
                OneKeyLoginUtils.this.hideLoading();
                TokenRet tokenRet = TokenRet.fromJson(s);
                if ("600008".equals(tokenRet.getCode())) {
                    OneKeyLoginUtils.this.showToast("一键登录当前不可用，未开启移动网络或其他问题");
                } else {
                    OneKeyLoginUtils.this.showToast(tokenRet.getMsg());
                }

                if ("600008".equals(tokenRet.getCode()) || "600008".equals(tokenRet.getCode()) || "600015".equals(tokenRet.getCode())) {
                    OneKeyLoginUtils.this.mPhoneNumberAuthHelper.quitLoginPage();
                }

            }
        };
        this.mPhoneNumberAuthHelper = PhoneNumberAuthHelper.getInstance(this.context, this.mTokenResultListener);
        this.mPhoneNumberAuthHelper.removeAuthRegisterXmlConfig();
        this.mPhoneNumberAuthHelper.removeAuthRegisterViewConfig();
        this.mPhoneNumberAuthHelper.setAuthSDKInfo(authKey);
        int dialogWidth = 310;
        int dialogHeight = 380;
        int logBtnHeight = 50;
        this.mPhoneNumberAuthHelper.addAuthRegisterXmlConfig((new AuthRegisterXmlConfig.Builder()).setLayout(R.layout.one_key_login_dialog_top_title_layout, new AbstractPnsViewDelegate() {
            public void onViewCreated(View view) {
                this.findViewById(R.id.ivQuitLogin).setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        OneKeyLoginUtils.this.mPhoneNumberAuthHelper.quitLoginPage();
                    }
                });
                this.findViewById(R.id.tvOtherLogin).setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        OneKeyLoginUtils.this.mPhoneNumberAuthHelper.quitLoginPage();
                        OneKeyLoginUtils.this.authTokenListener.clickOtherLogin();
                    }
                });
            }
        }).build());
        this.mPhoneNumberAuthHelper.setAuthUIConfig((new AuthUIConfig.Builder()).setAppPrivacyColor(-7829368, Color.parseColor("#279DFF")).setPrivacyState(false).setCheckboxHidden(this.isHidePrivacyCheckBox).setNavHidden(true).setSloganHidden(false).setSloganOffsetY(27).setSwitchAccHidden(true).setNavReturnHidden(true).setLogBtnOffsetY(127).setDialogBottom(false).setLightColor(false).setStatusBarColor(-16777216).setNavColor(-16777216).setWebNavColor(-16777216).setWebViewStatusBarColor(-16777216).setWebNavTextColor(-1).setLogoOffsetY(0).setLogoWidth(42).setLogoHeight(42).setLogoImgPath("mytel_app_launcher").setNumFieldOffsetY(69).setNumberSize(22).setLogBtnWidth(dialogWidth - 26).setLogBtnMarginLeftAndRight(15).setLogBtnHeight(logBtnHeight).setLogBtnTextSize(16).setLogBtnOffsetY(127).setLogBtnText("本机号一键登录").setLogBtnBackgroundPath("one_key_login_bg").setPageBackgroundPath("dialog_page_background").setAuthPageActIn("in_activity", "out_activity").setAuthPageActOut("in_activity", "out_activity").setVendorPrivacyPrefix("《").setVendorPrivacySuffix("》").setPrivacyBefore("登录即表明已阅读同意\n").setProtocolLayoutGravity(1).setDialogWidth(dialogWidth).setDialogHeight(dialogHeight).setScreenOrientation(7).create());
    }

    public void destroyOneKeyLogin() {
        if (this.mPhoneNumberAuthHelper != null) {
            this.mTokenResultListener = null;
            this.mPhoneNumberAuthHelper.removeAuthRegisterViewConfig();
            this.mPhoneNumberAuthHelper.removeAuthRegisterXmlConfig();
            this.mPhoneNumberAuthHelper.setAuthListener((TokenResultListener) null);
            this.mPhoneNumberAuthHelper.addAuthRegisterXmlConfig((AuthRegisterXmlConfig) null);
            this.mPhoneNumberAuthHelper = null;
        }

    }

    public void checkOneKeyLoginEnv() {
        if (TextUtils.isEmpty(this.authKey)) {
            this.showToast("你还没有配置必要参数，请配置后重新打包运行!");
        } else {
            this.showLoading("登录环境检测中...");
            if (this.mPhoneNumberAuthHelper != null) {
                this.mPhoneNumberAuthHelper.checkEnvAvailable(2);
            }

        }
    }

    private void getOneKeyLoginToken() {
        if (this.mPhoneNumberAuthHelper != null) {
            this.showLoading("请等待");
            this.mPhoneNumberAuthHelper.getLoginToken(this.context, 8000);
        }

    }

    private void showToast(String content) {
        Toast.makeText(this.context, content, Toast.LENGTH_LONG).show();
    }

    private void hideLoading() {
        if (this.loadingListener != null) {
            this.loadingListener.hideLoadingView();
        }

    }

    private void showLoading(String content) {
        if (this.loadingListener != null) {
            this.loadingListener.showLoadingView(content);
        }

    }

    public interface AuthTokenListener {
        void authTokenSuccess(String var1);

        void clickOtherLogin();
    }

    public interface LoadingListener {
        void hideLoadingView();

        void showLoadingView(String var1);
    }
}
