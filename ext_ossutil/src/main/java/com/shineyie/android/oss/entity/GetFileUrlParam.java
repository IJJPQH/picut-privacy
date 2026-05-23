package com.shineyie.android.oss.entity;

import com.shineyie.android.base.sign.BaseSignParam;

/**
 * OSS获取文件地址请求参数实体类
 */
public class GetFileUrlParam extends BaseSignParam {

    private String app_id;
    private String file_id;
    private String access_key;

    public String getApp_id() {
        return app_id;
    }

    public void setApp_id(String app_id) {
        this.app_id = app_id;
    }

    public String getFile_id() {
        return file_id;
    }

    public void setFile_id(String file_id) {
        this.file_id = file_id;
    }

    public String getAccess_key() {
        return access_key;
    }

    public void setAccess_key(String access_key) {
        this.access_key = access_key;
    }
}
