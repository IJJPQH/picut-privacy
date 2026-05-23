package com.fenghuajueli.libbasecoreui.listener;

/**
 * ===========================================================
 * author：songpeng on 1/6/21 16:52
 * email：fenghuajueli@gmail.com
 * ===========================================================
 */
public interface CheckCanExportCallback {

    /**
     * 跳转开通vip页面
     */
    void goOpenVip();

    /**
     * 跳转登录页面的回调
     */
    void goLogin();

    /**
     * 可以继续执行
     */
    void goNext();
}
