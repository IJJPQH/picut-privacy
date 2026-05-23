package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

/**
 * 由getOssVideoList接口返回的数据列表的元素
 */
public class DirSubItemInfo extends BaseEntity {

    /*示例：
    "id": 38,
    "create_time": "2020-04-25 19:16:54",
    "bucket": "ijj-static",
    "rule_id": "ijj-kadian",
    "deleted": false,
    "kinds": 32,
    "status": 1,
    "file_id_dir": "ijj-kadian/\u6296\u97f3\u70ed\u95e8/0083"*/

    private int id;
    private String bucket;
    private String rule_id;
    private int kinds;
    private String file_id_dir;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    public String getRule_id() {
        return rule_id;
    }

    public void setRule_id(String rule_id) {
        this.rule_id = rule_id;
    }

    public int getKinds() {
        return kinds;
    }

    public void setKinds(int kinds) {
        this.kinds = kinds;
    }

    public String getFile_id_dir() {
        return file_id_dir;
    }

    public void setFile_id_dir(String file_id_dir) {
        this.file_id_dir = file_id_dir;
    }
}
