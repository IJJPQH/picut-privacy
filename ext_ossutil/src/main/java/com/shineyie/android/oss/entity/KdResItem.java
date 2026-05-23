package com.shineyie.android.oss.entity;

import android.text.TextUtils;

import com.shineyie.android.base.entity.BaseEntity;

/**
 * 卡点资源实类
 */
public class KdResItem extends BaseEntity {


    //示例：
    /*"title":"\u300a\u58a9\u58a9\u58a9\u54d2\u54d2\u54d2\u300b\u65cb\u5f8b\u7248",
            "weight":1,
            "is_free":1,
            "status":1,
            "imageCount":11,
            "category":8,
            "create_time":"2020-06-11 14:25:04",
            "is_online":1,
            "res_type":11,
            "thumbnail":"http://ijj-static.oss-cn-shanghai.aliyuncs.com/ijianji-static%2Fxd4KMhFXWwy9_thumbnail.png?OSSAccessKeyId=LTAI4FukBBEZrdfviVTBPtzo&Expires=1591946853&Signature=dxoILcydDMBHUsGIlZAqrGwY27k%3D",
            "deleted":false,
            "textCount":0,
            "name":"\u300a\u58a9\u58a9\u58a9\u54d2\u54d2\u54d2\u300b",
            "intro":"\u300a\u58a9\u58a9\u58a9\u54d2\u54d2\u54d2\u300b\u65cb\u5f8b\u7248 \u9009\u53d611\u5f20\u56fe\u7247\u5236\u4f5c",
            "share":"",
            "preview":"http://ijj-static.oss-cn-shanghai.aliyuncs.com/ijianji-static%2F7GhxjaHY8fRP_preview.mp4?OSSAccessKeyId=LTAI4FukBBEZrdfviVTBPtzo&Expires=1592276308&Signature=TNS1P3rn7H8FUBqzlzFjrFSFy2o%3D",
            "res_badge":"",
            "id":17*/

    /**---------------以下为接口返回的字段--------------*/
    private String title;
    //1表示免费 2表示不免费
    private int is_free;
    private int imageCount;
    //封面图片链接
    private String thumbnail;
    //预览视频链接
    private String preview;
    private int textCount;
    private String intro;
    private int id;
    //徽章标签
    private String res_badge;
    //播放量
    private String play_num;
    //资源拥有者姓名
    private String owner_name;
    //资源拥有者头像
    private String owner_img;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getIs_free() {
        return is_free;
    }

    public void setIs_free(int is_free) {
        this.is_free = is_free;
    }

    public int getImageCount() {
        return imageCount;
    }

    public void setImageCount(int imageCount) {
        this.imageCount = imageCount;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public String getPreview() {
        return preview;
    }

    public void setPreview(String preview) {
        this.preview = preview;
    }

    public int getTextCount() {
        return textCount;
    }

    public void setTextCount(int textCount) {
        this.textCount = textCount;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRes_badge() {
        return res_badge;
    }

    public void setRes_badge(String res_badge) {
        this.res_badge = res_badge;
    }

    public String getPlay_num() {
        return play_num;
    }

    public void setPlay_num(String play_num) {
        this.play_num = play_num;
    }

    public String getOwner_name() {
        return owner_name;
    }

    public void setOwner_name(String owner_name) {
        this.owner_name = owner_name;
    }

    public String getOwner_img() {
        return owner_img;
    }

    public void setOwner_img(String owner_img) {
        this.owner_img = owner_img;
    }

    public boolean isFree() {
        return this.is_free != 2;
    }

    public String getDataJsonFilePath(String rootPath) {
        return generatePath(rootPath, "data.json");
    }

    public String getMvColorFilePath(String rootPath) {
        return generatePath(rootPath, "mvColor.mp4");
    }

    public String getMvMaskFilePath(String rootPath) {
        return generatePath(rootPath, "mvMask.mp4");
    }

    public String getAudioFilePath(String rootPath) {
        return generatePath(rootPath, "audio.mp3");
    }

    private String generatePath(String rootPath, String fileName) {
        if (rootPath == null || TextUtils.isEmpty(fileName)) {
            return null;
        }
        if (!rootPath.endsWith("/")) {
            rootPath += "/";
        }
        String path = rootPath + id + "/"+fileName;
        return path;
    }
}
