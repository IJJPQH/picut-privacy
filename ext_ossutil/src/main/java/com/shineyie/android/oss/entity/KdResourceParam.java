package com.shineyie.android.oss.entity;

/**
 * 获取卡点资源列表接口参数实类
 */
public class KdResourceParam extends BaseResParam {

    //目录id
    private int category_id;

    //默认为空，有值则按tag筛选
    private String tag;

    public int getCategory_id() {
        return category_id;
    }

    public void setCategory_id(int category_id) {
        this.category_id = category_id;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }
}
