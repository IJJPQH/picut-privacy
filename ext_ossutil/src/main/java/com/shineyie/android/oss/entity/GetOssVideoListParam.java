package com.shineyie.android.oss.entity;

import com.shineyie.android.base.sign.BaseSignParam;

/**
 * 获取oss指定kinds视频接口请求参数实体类
 */
public class GetOssVideoListParam extends BaseSignParam {

    //对应DirInfo实体类中的id
    private int kinds_id;
    private String rule_id;
    private int page;
    private int page_num;
    private String access_key;
    private String app_id;
    //不传默认1（旧爱剪辑获取），2，新app(获取）
    private int is_new = 2;

    public int getKinds_id() {
        return kinds_id;
    }

    public void setKinds_id(int kinds_id) {
        this.kinds_id = kinds_id;
    }

    public String getRule_id() {
        return rule_id;
    }

    public void setRule_id(String rule_id) {
        this.rule_id = rule_id;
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

    public String getAccess_key() {
        return access_key;
    }

    public void setAccess_key(String access_key) {
        this.access_key = access_key;
    }

    public String getApp_id() {
        return app_id;
    }

    public void setApp_id(String app_id) {
        this.app_id = app_id;
    }

    public int getIs_new() {
        return is_new;
    }

    public void setIs_new(int is_new) {
        this.is_new = is_new;
    }
}
