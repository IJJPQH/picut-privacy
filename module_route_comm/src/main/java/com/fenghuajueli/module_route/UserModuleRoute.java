package com.fenghuajueli.module_route;

/**
 * 跳转一些通用的界面，比如隐私政策 启动页等
 */
public class UserModuleRoute {

    private static final String PREFIX = "/usermodule/route/";//定义父路径

    public static final String USER_REGISTER = PREFIX + "USER_REGISTER";

    public static final String USER_FORGET_PASSWORD = PREFIX + "USER_FORGET_PASSWORD";

    public static final String USER_LOGIN = PREFIX + "USER_LOGIN";

    public static final String USER_SETTING_ACTIVITY = PREFIX + "USER_SETTING_ACTIVITY";

    public static final String USER_INFO_ACTIVITY = PREFIX + "USER_INFO_ACTIVITY";

    public static final String USER_OPEN_VIP_ACTIVITY = PREFIX + "USER_OPEN_VIP_ACTIVITY";

    /**
     * 验证手机号,手机号登录 或微信登录绑定手机使用  需要传递分类参数
     */
    public static final String USER_BIND_PHONE_ACTIVITY = PREFIX + "USER_BIND_PHONE_ACTIVITY";

    /**
     * 我的界面
     */
    public static final String FRAGMENT_USER_MINE_SEANCE = PREFIX + "FRAGMENT_USER_MINE_SEANCE";

    public static final String USER_DELETE_ACCOUNT = PREFIX + "USER_DELETE_ACCOUNT";

    public static final String FRAGMENT_USER_MINE_DRAFTS = PREFIX + "FRAGMENT_USER_MINE_DRAFTS";

    /**
     * 和其他模块通信的接口
     */
    public static final String USER_EXPORT_PROVIDER = PREFIX + "USER_EXPORT_PROVIDER";


    public static final String USER_TEMPLATE_VIP_ACTIVITY = PREFIX + "USER_TEMPLATE_VIP_ACTIVITY";
}
