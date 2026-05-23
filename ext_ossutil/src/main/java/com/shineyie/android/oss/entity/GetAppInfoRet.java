package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

public class GetAppInfoRet extends BaseEntity {

    private AppInfo app_info;
    private OssInfo oss_info;

    public AppInfo getApp_info() {
        return app_info;
    }

    public void setApp_info(AppInfo app_info) {
        this.app_info = app_info;
    }

    public OssInfo getOss_info() {
        return oss_info;
    }

    public void setOss_info(OssInfo oss_info) {
        this.oss_info = oss_info;
    }
}
