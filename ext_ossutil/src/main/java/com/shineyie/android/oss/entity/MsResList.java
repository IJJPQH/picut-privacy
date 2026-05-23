package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

import java.util.List;

/**
 * 获取美摄资源列表接口返回的data字段对应的数据实类
 */
public class MsResList extends BaseEntity {

    private List<MsResItem> list;
    private int counts;

    public List<MsResItem> getList() {
        return list;
    }

    public void setList(List<MsResItem> list) {
        this.list = list;
    }

    public int getCount() {
        return counts;
    }

    public void setCount(int count) {
        this.counts = count;
    }
}
