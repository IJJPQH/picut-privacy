package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

import java.util.List;

public class VideoTutorialCategoryList extends BaseEntity {

    private int counts;
    private List<VideoTutorialItemList> list;

    public int getCounts() {
        return counts;
    }

    public void setCounts(int counts) {
        this.counts = counts;
    }

    public List<VideoTutorialItemList> getList() {
        return list;
    }

    public void setList(List<VideoTutorialItemList> list) {
        this.list = list;
    }
}
