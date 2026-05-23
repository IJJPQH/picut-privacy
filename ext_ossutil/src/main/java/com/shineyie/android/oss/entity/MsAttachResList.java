package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

import java.util.List;

/**
 * 获取美摄附加资源列表接口返回的data字段对应的数据实类
 */
public class MsAttachResList extends BaseEntity {

    private List<MsAttachResItem> list;
    private int counts;

    public List<MsAttachResItem> getList() {
        return list;
    }

    public void setList(List<MsAttachResItem> list) {
        this.list = list;
    }

    public int getCount() {
        return counts;
    }

    public void setCount(int count) {
        this.counts = count;
    }
}
