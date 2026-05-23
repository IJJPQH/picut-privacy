package com.fenghuajueli.libbasecoreui.constants;

/**
 * 存储一些常量 比如用于sharedPreferences，mmkv。本框架主要采用mmkv来存储一些变量到本地，抛弃安卓自带的sharedPreferences
 */
public class KVConstants {

    /**
     * 是否显示过第一次启动的引导页
     */
    public static final String KV_IS_SHOW_LAUNCHER_GUIDE = "KV_IS_SHOW_LAUNCHER_GUIDE";

    public static String LAST_USE_COUNT = "LAST_USE_COUNT";
    public static String CURRENT_USE_COUNT = "CURRENT_USE_COUNT";

    /**
     * 已经使用的次数
     */
    public static String ALREADY_USE_COUNT = "ALREADY_USE_COUNT";

    /**
     * 是否已经评论过
     */
    public static String ALREADY_COMMENT = "ALREADY_COMMENT";
}
