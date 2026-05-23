package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

/**
 * 卡点资源分类实类
 */
public class CategoryItem extends BaseEntity {

    //返回数据示例
    /*"create_time":"2020-06-09 18:56:23",
            "status":1,
            "id":1,
            "level":1,
            "has_son":1,
            "parent_type":0,
            "category_type":1,
            "deleted":false,
            "res_type_name":"hahah",
            "is_online":1*/

    private int id;
    private int level;
    //表示该分类下是否还有子分类(1:表示有 其它表示无)
    private int has_son;
    private int parent_type;
    private int category_type;
    private String res_type_name;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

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

    public int getCategory_type() {
        return category_type;
    }

    public void setCategory_type(int category_type) {
        this.category_type = category_type;
    }

    public String getRes_type_name() {
        return res_type_name;
    }

    public void setRes_type_name(String res_type_name) {
        this.res_type_name = res_type_name;
    }

    public boolean hasSon() {
        return this.has_son == 1;
    }
}
