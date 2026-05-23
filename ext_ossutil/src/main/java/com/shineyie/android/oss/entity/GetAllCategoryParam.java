package com.shineyie.android.oss.entity;

import com.shineyie.android.base.sign.BaseSignParam;

/**
 * 获取所有分类接口参数实类
 */
public class GetAllCategoryParam extends BaseSignParam {

    //分类级别（获取一级分类时，传1，其他分类可传可不传）
    private int level;

    //parent_type为0时获取一级分类，为其他值时代表获取指定父分类下的子分类
    private int parent_type;

    private String app_id;

    private String access_key;

    //1 为卡点， 2为美摄 3为字体，4为背景图
    private int category_type;
    //是否显示测试分类 1：表示返回测试分类 0：不返回测试分类
    private int is_test;

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getParent_type() {
        return parent_type;
    }

    public void setParent_type(int parent_type) {
        this.parent_type = parent_type;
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

    public int getCategory_type() {
        return category_type;
    }

    public void setCategory_type(int category_type) {
        this.category_type = category_type;
    }

    public int getIs_test() {
        return is_test;
    }

    public void setIs_test(int is_test) {
        this.is_test = is_test;
    }
}
