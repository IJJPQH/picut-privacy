package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

public class MsAttachResItem extends BaseEntity {

    /*"img":"http://ijj-static.ijianji.cn/ijianji-static/01_img_background_01.png?auth_key=1595985246-Tmk9BuB5Js5tXaAaCU9Db8PzeG5VtuL8-0-5d5714d998d3797dafbd9d9a268618e4",
        "name":"01_img_background",
        "resource_type_for":0,
        "create_time":"2020-07-27 18:53:00",
        "res_badge":"上新",
        "intro":"",
        "is_online":1,
        "deleted":false,
        "weight":1,
        "resource_type_thd":0,
        "resource_type_scd":0,
        "is_free":1,
        "tag":0,
        "id":1,
        "status":1,
        "resource_type_fst":74,
        "attach":"http://ijj-static.ijianji.cn/ijianji-static/01_img_background_02.png?auth_key=1595985246-dS7QTs2WYqpNPUneMVBbzF5vEqxpNY8T-0-0af0de975b44f2638783e7696a0554e3"*/

    private String img;
    private String name;
    private String res_badge;
    private String attach;
    private int id;
    private int resource_type_fst;
    private int resource_type_scd;
    private int resource_type_thd;
    private int resource_type_for;
    private int weight;
    private int is_free;
    private String intro;
    private int share_num;
    private int collect_num;
    private int play_num;

    /**---------------下述为非接口返回的数据---------------*/
    //下载进度
    private int downloadProgress;
    //是否正在下载的标志
    private boolean isDownload;

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRes_badge() {
        return res_badge;
    }

    public void setRes_badge(String res_badge) {
        this.res_badge = res_badge;
    }

    public String getAttach() {
        return attach;
    }

    public void setAttach(String attach) {
        this.attach = attach;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public int getIs_free() {
        return is_free;
    }

    public void setIs_free(int is_free) {
        this.is_free = is_free;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }

    public int getShare_num() {
        return share_num;
    }

    public void setShare_num(int share_num) {
        this.share_num = share_num;
    }

    public int getCollect_num() {
        return collect_num;
    }

    public void setCollect_num(int collect_num) {
        this.collect_num = collect_num;
    }

    public int getPlay_num() {
        return play_num;
    }

    public void setPlay_num(int play_num) {
        this.play_num = play_num;
    }

    public int getDownloadProgress() {
        return downloadProgress;
    }

    public void setDownloadProgress(int downloadProgress) {
        this.downloadProgress = downloadProgress;
    }

    public boolean isDownload() {
        return isDownload;
    }

    public void setDownload(boolean download) {
        isDownload = download;
    }

}
