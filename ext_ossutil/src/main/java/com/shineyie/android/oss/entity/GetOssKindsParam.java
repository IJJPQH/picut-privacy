package com.shineyie.android.oss.entity;

import com.shineyie.android.base.sign.BaseSignParam;

/**
 * oss资源类型获取接口请求参数实体类
 */
public class GetOssKindsParam extends BaseSignParam {

    private String rule_id;
    private String app_id;
    private String access_key;
    //是否返回“测试”这个分类目录的标志 0：表示不返回 1：表示返回
    private int show_all = 0;

    public String getRule_id() {
        return rule_id;
    }

    public void setRule_id(String rule_id) {
        this.rule_id = rule_id;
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

    public int getShow_all() {
        return show_all;
    }

    public void setShow_all(int show_all) {
        this.show_all = show_all;
    }
}
