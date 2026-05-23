package com.shineyie.android.oss.entity;

import com.shineyie.android.base.sign.BaseSignParam;

/**
 * 获取卡点、美摄资源列表接口参数基类
 */
public class BaseResParam extends BaseSignParam {

    //是否上线（0为全部，1为上架，2下架）
    private int is_online;

    //是否免费，(0为全部，1为免费，2付费)
    private int is_free;

    private String app_id;
    private String access_key;
    private int page;
    private int page_num;

    public int getIs_online() {
        return is_online;
    }

    public void setIs_online(int is_online) {
        this.is_online = is_online;
    }

    public int getIs_free() {
        return is_free;
    }

    public void setIs_free(int is_free) {
        this.is_free = is_free;
    }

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

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPage_num() {
        return page_num;
    }

    public void setPage_num(int page_num) {
        this.page_num = page_num;
    }
}
