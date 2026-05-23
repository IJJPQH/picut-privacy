package com.shineyie.android.oss.entity;

/**
 * 获取美摄资源列表接口参数实类
 */
public class MsResourceParam extends BaseResParam {

    //目录id
    private int category_id;

    //默认1：不获取测试文件， 2、获取所有的（包含测试文件）
    private int is_pre = 1;

    public int getCategory_id() {
        return category_id;
    }

    public void setCategory_id(int category_id) {
        this.category_id = category_id;
    }

    public int getIs_pre() {
        return is_pre;
    }

    public void setIs_pre(int is_pre) {
        this.is_pre = is_pre;
    }
}
