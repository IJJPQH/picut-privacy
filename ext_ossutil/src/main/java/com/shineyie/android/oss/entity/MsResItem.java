package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

/**
 * 美摄资源实类
 */
public class MsResItem extends BaseEntity {

    //示例
    /*"minAppVersion":"0.5.0",
    "is_online":1,
    "res_tag":1,
    "desc":"",
    "resource_type_scd":0,
    "tags":"",
    "resource_type_fst":53,
    "supportedAspectRatio":31,
    "packageUrl":"http://ijj-static.oss-cn-shanghai.aliyuncs.com/ijianji-static%2F75F9024F-6DFA-4167-BF4D-F18D04891F3C.2.theme?OSSAccessKeyId=LTAI4FukBBEZrdfviVTBPtzo&Expires=1592902366&Signature=VIR9jOUDObI2WY2qVa%2FKPTvrAXc%3D",
    "name":"\u4e3b\u9898",
    "is_free":1,
    "version":"2323",
    "iconUrl":"",
    "lic":"",
    "resource_type_thd":0,
    "coverUrl":"http://ijj-static.oss-cn-shanghai.aliyuncs.com/ijianji-static%2F75F9024F-6DFA-4167-BF4D-F18D04891F3C_02.jpg?OSSAccessKeyId=LTAI4FukBBEZrdfviVTBPtzo&Expires=1592902366&Signature=7jnsMTmW2L%2BNMAEqmsMKvg0flX0%3D",
    "category":2,
    "showPicUrl":"",
    "showVideoUrl":"http://ijj-static.oss-cn-shanghai.aliyuncs.com/ijianji-static%2F75F9024F-6DFA-4167-BF4D-F18D04891F3C.mp4?OSSAccessKeyId=LTAI4FukBBEZrdfviVTBPtzo&Expires=1592902366&Signature=cEwPa4Ne0H1Mouupl%2Fw0OUw14z0%3D",
    "deleted":false,
    "id":1,
    "status":1,
    "res_badge":"",
    "resource_type_for":0,
    "weight":1,
    "oss_id":"75F9024F-6DFA-4167-BF4D-F18D04891F3C",
    "packageSize":"6361163",
    "create_time":"2020-06-22 16:43:01"*/

    //1:默认  2：表示精选贴纸 3：动态贴纸 4：精选滤镜 5：动态滤镜
    private int res_tag;
    private int supportedAspectRatio;
    //资源名称
    private String name;
    //是否免费
    private int is_free;
    private String version;
    //授权文件链接地址
    private String lic;
    private int category;
    private int id;
    private String res_badge;
    private String oss_id;
    private String packageSize;
    private String desc;
    private String minAppVersion;

    //该资源包所在的链接地址
    private String packageUrl;
    private String iconUrl;
    private String coverUrl;
    //主题、转场、字幕等素材视频封面地址
    private String showPicUrl;
    //该资源视频播放链接地址
    private String showVideoUrl;
    //所属二级分类ID
    private int resource_type_scd;

    /**---------------下述为非接口返回的数据---------------*/
    //下载进度
    private int downloadProgress;
    //是否正在下载的标志
    private boolean isDownload;

    public int getRes_tag() {
        return res_tag;
    }

    public void setRes_tag(int res_tag) {
        this.res_tag = res_tag;
    }

    public int getSupportedAspectRatio() {
        return supportedAspectRatio;
    }

    public void setSupportedAspectRatio(int supportedAspectRatio) {
        this.supportedAspectRatio = supportedAspectRatio;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getIs_free() {
        return is_free;
    }

    public void setIs_free(int is_free) {
        this.is_free = is_free;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getLic() {
        return lic;
    }

    public void setLic(String lic) {
        this.lic = lic;
    }

    public int getCategory() {
        return category;
    }

    public void setCategory(int category) {
        this.category = category;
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

    public String getOss_id() {
        return oss_id;
    }

    public void setOss_id(String oss_id) {
        this.oss_id = oss_id;
    }

    public String getPackageSize() {
        return packageSize;
    }

    public void setPackageSize(String packageSize) {
        this.packageSize = packageSize;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getMinAppVersion() {
        return minAppVersion;
    }

    public void setMinAppVersion(String minAppVersion) {
        this.minAppVersion = minAppVersion;
    }

    public String getPackageUrl() {
        return packageUrl;
    }

    public void setPackageUrl(String packageUrl) {
        this.packageUrl = packageUrl;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public String getShowPicUrl() {
        return showPicUrl;
    }

    public void setShowPicUrl(String showPicUrl) {
        this.showPicUrl = showPicUrl;
    }

    public String getShowVideoUrl() {
        return showVideoUrl;
    }

    public void setShowVideoUrl(String showVideoUrl) {
        this.showVideoUrl = showVideoUrl;
    }

    public int getResource_type_scd() {
        return resource_type_scd;
    }

    public void setResource_type_scd(int resource_type_scd) {
        this.resource_type_scd = resource_type_scd;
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
