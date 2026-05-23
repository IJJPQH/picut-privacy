package com.shineyie.android.oss;

import android.content.Context;

import com.shineyie.android.base.PrefHelper;

class OssPrefHelper extends PrefHelper {

    private static final String PREF_NAME = "oss";
    private static OssPrefHelper instance;

    private OssPrefHelper(Context context) {
        super(context, PREF_NAME);
    }

    public synchronized static OssPrefHelper getInstance(Context context) {
        if (instance == null) {
            instance = new OssPrefHelper(context);
        }
        return instance;
    }

    public void saveAppInfo(String appInfo) {
        saveString(Key.APP_INFO, appInfo, true);
    }

    public String getAppInfo() {
        return getString(Key.APP_INFO, true);
    }

    public void saveOssInfo(String ossInfo) {
        saveString(Key.OSS_INFO, ossInfo, true);
    }

    public String getOssInfo() {
        return getString(Key.OSS_INFO, true);
    }

    public interface Key {

        String APP_INFO = "app_info";
        String OSS_INFO = "oss_info";

    }

}
