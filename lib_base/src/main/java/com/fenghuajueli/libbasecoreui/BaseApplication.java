package com.fenghuajueli.libbasecoreui;

import android.app.Application;

import com.alibaba.android.arouter.launcher.ARouter;
import com.blankj.utilcode.util.LogUtils;
import com.blankj.utilcode.util.MetaDataUtils;
import com.fenghuajueli.libbasecoreui.utils.MmkvUtils;

public abstract class BaseApplication extends Application {

    private static BaseApplication application;

    public static BaseApplication getApplication() {
        return application;
    }

    public abstract boolean appIsDebug();
    public abstract int getDayNightMode();
    public abstract String getChannel();
    public abstract String getHttpHost();

    public String getUmAppKey() {
        return MetaDataUtils.getMetaDataInApp("UMENG_APPKEY");
    }

    public void initThirdSdk() {
        // Google Play version - no Chinese SDK initialization
    }

    protected void initNormalSdk() {
        if (appIsDebug()) {
            ARouter.openLog();
            ARouter.openDebug();
        }
        LogUtils.getConfig().setLogSwitch(appIsDebug());
        MmkvUtils.init(this);
        ARouter.init(this);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        application = this;
        initNormalSdk();
    }
}
