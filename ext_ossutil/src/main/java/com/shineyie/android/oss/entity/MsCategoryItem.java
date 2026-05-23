package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

/**
 * 美摄资源分类实类
 */
public class MsCategoryItem extends BaseEntity {
    //示例
    /*"status":1,
            "level":1,
            "has_son":1,
            "resource_type_scd":0,
            "resource_type_fst":0,
            "resource_type_thd":0,
            "is_online":1,
            "create_time":"2020-06-22 10:30:36",
            "deleted":false,
            "res_type_name":"\u8f6c\u573a",
            "parent_type":0,
            "category_type":2,
            "weight":5,
            "is_free":1,
            "resource_type_for":0,
            "id":49,
            "backgroudUrl":"",
            "bannerUrl":"",
            "videoUrl":""*/

    private int id;
    //表示该分类下是否还有子分类(1:表示有 其它表示无)
    private int has_son;
    private int resource_type_fst;
    private int resource_type_scd;
    private int resource_type_thd;
    private int resource_type_for;
    private String res_type_name;
    private String backgroudUrl;
    private String bannerUrl;
    private String videoUrl;
    //1:默认  2：表示精选贴纸 3：动态贴纸 4：精选滤镜 5：动态滤镜
    private int res_tag;
    //徽章：上新、热门等
    private String res_badge;


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getHas_son() {
        return has_son;
    }

    public void setHas_son(int has_son) {
        this.has_son = has_son;
    }

    public int getResource_type_fst() {
        return resource_type_fst;
    }

    public void setResource_type_fst(int resource_type_fst) {
        this.resource_type_fst = resource_type_fst;
    }

    public int getResource_type_scd() {
        return resource_type_scd;
    }

    public void setResource_type_scd(int resource_type_scd) {
        this.resource_type_scd = resource_type_scd;
    }

    public int getResource_type_thd() {
        return resource_type_thd;
    }

    public void setResource_type_thd(int resource_type_thd) {
        this.resource_type_thd = resource_type_thd;
    }

    public int getResource_type_for() {
        return resource_type_for;
    }

    public void setResource_type_for(int resource_type_for) {
        this.resource_type_for = resource_type_for;
    }

    public String getRes_type_name() {
        return res_type_name;
    }

    public void setRes_type_name(String res_type_name) {
        this.res_type_name = res_type_name;
    }

    public String getBackgroudUrl() {
        return backgroudUrl;
    }

    public void setBackgroudUrl(String backgroudUrl) {
        this.backgroudUrl = backgroudUrl;
    }

    public String getBannerUrl() {
        return bannerUrl;
    }

    public void setBannerUrl(String bannerUrl) {
        this.bannerUrl = bannerUrl;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public int getRes_tag() {
        return res_tag;
    }

    public void setRes_tag(int res_tag) {
        this.res_tag = res_tag;
    }

    public String getRes_badge() {
        return res_badge;
    }

    public void setRes_badge(String res_badge) {
        this.res_badge = res_badge;
    }
}
