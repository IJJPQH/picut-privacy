package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

public class AppInfo extends BaseEntity {

    /*"secret_key": "SK3FFCpAw43t427XHJhGZBHnVipM2zzZ",
            "access_key": "AK3qQMyFJSbGMUyB",
            "create_time": "2020-04-25 10:35:06",
            "cdn_channel": 1,
            "app_id": "com.shineyie.app",
            "deleted": false,
            "status": 1,
            "id": 4*/

    private String access_key;
    private String secret_key;

    public String getAccess_key() {
        return access_key;
    }

    public void setAccess_key(String access_key) {
        this.access_key = access_key;
    }

    public String getSecret_key() {
        return secret_key;
    }

    public void setSecret_key(String secret_key) {
        this.secret_key = secret_key;
    }
}
