package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

/**
 * 某个卡点模板下的文件信息实类
 */
public class KdFilesInfo extends BaseEntity {

    /*"id":51,
            "data_json":"",
            "mvColor":"",
            "mvMask":"",
            "preview":"",
            "thumbnail":"",
            "mp3":""*/

    /**--------------------以下为接口返回字段-------------------------*/
    private int id;

    //data_json文件链接地址(必需)
    private String data_json;

    //mvColor文件链接地址(非必需)
    private String mvColor;

    //mvMask文件链接地址(非必需)
    private String mvMask;

    //preview文件链接地址(必需)
    private String preview;

    //音频文件链接地址(非必需)
    private String mp3;

    /**--------------------以下为非接口返回字段-------------------------*/


    public int getId() {
        return id;
    }

    public String getData_json() {
        return data_json;
    }

    public String getMvColor() {
        return mvColor;
    }

    public String getMvMask() {
        return mvMask;
    }

    public String getPreview() {
        return preview;
    }

    public String getMp3() {
        return mp3;
    }


}
