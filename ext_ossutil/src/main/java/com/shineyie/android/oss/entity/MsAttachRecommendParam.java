package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

public class MsAttachRecommendParam extends BaseResParam {

    //默认1：不获取测试文件， 2，获取测试文件
    private int is_pre = 1;

    //3 字体 4 背景图 5音效 6 教程
    private int category_type;

    public int getIs_pre() {
        return is_pre;
    }

    public void setIs_pre(int is_pre) {
        this.is_pre = is_pre;
    }

    public int getCategory_type() {
        return category_type;
    }

    public void setCategory_type(int category_type) {
        this.category_type = category_type;
    }
}
