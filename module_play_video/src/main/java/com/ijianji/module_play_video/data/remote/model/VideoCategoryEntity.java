package com.ijianji.module_play_video.data.remote.model;

import java.io.Serializable;
import java.util.List;


public class VideoCategoryEntity implements Serializable {
    /**
     * status : 1
     * keyword : 初中
     * url :
     * desc : 2
     * img :
     * id : 4
     * weight : null
     * create_time : 2022-03-11 11:24:45
     * pid : bilibili_BV1Gq4y1M716
     * title : 初二语文八年级语文上册 人教版 2021新版 部编版 统编版 初中语文8年级语文上册八年级上册8年级上册语文八年级上册
     * img_oss_id : bilibili_BV11K411K7fK/fnxgbpwXFHbQGcVJWpe4KOpV6_eIpJD7.png
     */

    private int status;
    private String keyword;
    private String url;
    private String desc;
    private String img;
    private int id;
    private Object weight;
    private String create_time;
    private String pid;
    private String title;
    private String img_oss_id;
    private List<VideoInfoEntity> videos;

    public String getCreate_time() {
        return create_time;
    }

    public void setCreate_time(String create_time) {
        this.create_time = create_time;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getImg_oss_id() {
        return img_oss_id;
    }

    public void setImg_oss_id(String img_oss_id) {
        this.img_oss_id = img_oss_id;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Object getWeight() {
        return weight;
    }

    public void setWeight(Object weight) {
        this.weight = weight;
    }

    public List<VideoInfoEntity> getVideos() {
        return videos;
    }

    public void setVideos(List<VideoInfoEntity> videos) {
        this.videos = videos;
    }

    @Override
    public String toString() {
        return "VideoCategoryEntity{" +
                "create_time='" + create_time + '\'' +
                ", status=" + status +
                ", keyword='" + keyword + '\'' +
                ", url='" + url + '\'' +
                ", desc='" + desc + '\'' +
                ", img='" + img + '\'' +
                ", id=" + id +
                ", weight=" + weight +
                ", pid='" + pid + '\'' +
                ", title='" + title + '\'' +
                ", img_oss_id='" + img_oss_id + '\'' +
                ", videos=" + videos +
                '}';
    }
}
