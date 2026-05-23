package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

import java.util.List;

/**
 * 获取卡点所有分类接口返回数据data字段所对应的数据实类
 */
public class CategoryList extends BaseEntity {

    private List<CategoryItem> list;
    private int counts;

    public List<CategoryItem> getList() {
        return list;
    }

    public void setList(List<CategoryItem> list) {
        this.list = list;
    }

    public int getCounts() {
        return counts;
    }

    public void setCounts(int counts) {
        this.counts = counts;
    }
}
