package com.fenghuajueli.module_route;

/**
 * 跳转一些通用的界面，主界面、启动页等
 */
public class CommonRoute {

    private static final String PREFIX = "/route/common/";//定义父路径

    public static final String COMMON_LAUNCHER = PREFIX + "LauncherActivity";

    public static final String COMMON_MAIN = PREFIX + "MainActivity";

    /**
     * 反馈页面1
     */
    public static final String USER_FEEDBACK_ACTIVITY_ONE = PREFIX + "USER_FEEDBACK_ACTIVITY_ONE";

    /**
     * 反馈页面2
     */
    public static final String USER_FEEDBACK_ACTIVITY_TWO = PREFIX + "USER_FEEDBACK_ACTIVITY_TWO";


}
