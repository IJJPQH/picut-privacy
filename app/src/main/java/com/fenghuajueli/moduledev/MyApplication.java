package com.fenghuajueli.moduledev;

import com.fenghuajueli.libbasecoreui.BaseApplication;

public class MyApplication extends BaseApplication {
    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public boolean appIsDebug() {
        return false;
    }

    @Override
    public int getDayNightMode() {
        return -1; // MODE_NIGHT_FOLLOW_SYSTEM
    }

    @Override
    public String getChannel() {
        return "google_play";
    }

    @Override
    public String getHttpHost() {
        return "https://api.example.com";
    }
}