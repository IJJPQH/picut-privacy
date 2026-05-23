package com.shineyie.android.statistic.entity;

import com.shineyie.android.base.sign.BaseSignParam;

public class GetAppDetailParam extends BaseSignParam {

    private String app_id;

    private String app_name;

    public String getApp_id() {
        return app_id;
    }

    public void setApp_id(String app_id) {
        this.app_id = app_id;
    }

    public String getApp_name() {
        return app_name;
    }

    public void setApp_name(String app_name) {
        this.app_name = app_name;
    }
}
