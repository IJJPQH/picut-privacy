package com.shineyie.android.statistic;

import com.shineyie.android.base.http.BaseHttpInterfaceName;

public class HttpInterfaceName extends BaseHttpInterfaceName {

    //下载量（即第一次打开app）
    public static final String FIRST_OPEN_APP = "firstOpenApp";

    //APP打开量
    public static final String OPEN_APP = "openApp";

    //进入支付页
    public static final String ENTER_PAY_PAGE = "enterPayPage";

    //支付按钮点击量
    public static final String PAY_CLICK = "payClick";

    //支付成功
    public static final String PAY_SUCCESS = "paySuccess";

    //取消支付
    public static final String PAY_CANCEL = "payCancel";

    //进入注册页
    public static final String ENTER_SIGN_UP = "enterSignup";

    //注册成功
    public static final String SIGN_UP_SUCCESS = "signupSuccess";


    public static String generateFirstOpenApp(String baseUrl) {
        return generateUrl(baseUrl, FIRST_OPEN_APP);
    }

    public static String generateOpenApp(String baseUrl) {
        return generateUrl(baseUrl, OPEN_APP);
    }

    public static String generateEnterPayPage(String baseUrl) {
        return generateUrl(baseUrl, ENTER_PAY_PAGE);
    }

    public static String generatePayClick(String baseUrl) {
        return generateUrl(baseUrl, PAY_CLICK);
    }

    public static String generatePaySuccess(String baseUrl) {
        return generateUrl(baseUrl, PAY_SUCCESS);
    }

    public static String generatePayCancel(String baseUrl) {
        return generateUrl(baseUrl, PAY_CANCEL);
    }

    public static String generateEnterSignUp(String baseUrl) {
        return generateUrl(baseUrl, ENTER_SIGN_UP);
    }

    public static String generateSignUpSuccess(String baseUrl) {
        return generateUrl(baseUrl, SIGN_UP_SUCCESS);
    }

}
