package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

import java.util.List;

public class VideoTutorialItemList extends BaseEntity {

    private int category_id;
    private String category_name;
    private List<MsAttachResItem> list;

    public int getCategory_id() {
        return category_id;
    }

    public void setCategory_id(int category_id) {
        this.category_id = category_id;
    }

    public String getCategory_name() {
        return category_name;
    }

    public void setCategory_name(String category_name) {
        this.category_name = category_name;
    }

    public List<MsAttachResItem> getList() {
        return list;
    }

    public void setList(List<MsAttachResItem> list) {
        this.list = list;
    }
}
