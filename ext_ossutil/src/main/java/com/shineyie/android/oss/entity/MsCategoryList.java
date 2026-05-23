package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

import java.util.List;

/**
 * 获取美摄所有分类接口返回数据data字段所对应的数据实类
 */
public class MsCategoryList extends BaseEntity {

    private List<MsCategoryItem> list;
    private int counts;

    public List<MsCategoryItem> getList() {
        return list;
    }

    public void setList(List<MsCategoryItem> list) {
        this.list = list;
    }

    public int getCounts() {
        return counts;
    }

    public void setCounts(int counts) {
        this.counts = counts;
    }
}
