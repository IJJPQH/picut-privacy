package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

import java.io.Serializable;

/**
 * 由getOssKinds接口返回的数据列表的元素
 */
public class DirInfo extends BaseEntity {

    /*
    示例：
    "status":1,
    "id":56,
    "kinds":"vlog\u5236\u4f5c",
    "create_time":"2020-04-25 19:17:07",
    "deleted":false,
    "rule_id":"ijj-kadian"*/

    private int id;

    //该目录的目录名
    private String kinds;

    //表示该目录的父目录名
    private String rule_id;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKinds() {
        return kinds;
    }

    public void setKinds(String kinds) {
        this.kinds = kinds;
    }

    public String getRule_id() {
        return rule_id;
    }

    public void setRule_id(String rule_id) {
        this.rule_id = rule_id;
    }
}
