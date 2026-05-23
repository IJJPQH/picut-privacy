package com.shineyie.android.base.util;

import android.util.Log;

public class LogUtil {

    private static boolean logEnable = false;

    /**
     * 打开日志开关
     * @param enable
     */
    public static void enableLog(boolean enable) {
        logEnable = enable;
    }

    public static void i(String tag, String msg) {
        if (logEnable) {
            Log.i(tag, msg);
        }
    }

    public static void e(String tag, String msg) {
        if (logEnable) {
            Log.e(tag, msg);
        }
    }

}
