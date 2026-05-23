package com.shineyie.android.oss.entity;

import com.shineyie.android.base.sign.BaseSignParam;

/**
 * 获取APP信息（包含STS授权信息）请求参数实体类
 */
public class GetAppInfoParam extends BaseSignParam {

    private String app_id;

    public String getApp_id() {
        return app_id;
    }

    public void setApp_id(String app_id) {
        this.app_id = app_id;
    }
}
