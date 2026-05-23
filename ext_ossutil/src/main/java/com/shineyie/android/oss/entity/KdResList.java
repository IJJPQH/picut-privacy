package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

import java.util.List;

/**
 * 获取卡点资源列表接口返回的data字段对应的数据实类
 */
public class KdResList extends BaseEntity {

    private List<KdResItem> list;
    private int counts;

    public List<KdResItem> getList() {
        return list;
    }

    public void setList(List<KdResItem> list) {
        this.list = list;
    }

    public int getCount() {
        return counts;
    }

    public void setCount(int count) {
        this.counts = count;
    }
}
