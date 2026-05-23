package com.shineyie.android.oss.entity;

import com.shineyie.android.base.sign.BaseSignParam;

public class GetAllFirstResParam extends BaseSignParam {

    private String app_id;
    private String access_key;

    public String getApp_id() {
        return app_id;
    }

    public void setApp_id(String app_id) {
        this.app_id = app_id;
    }

    public String getAccess_key() {
        return access_key;
    }

    public void setAccess_key(String access_key) {
        this.access_key = access_key;
    }
}
