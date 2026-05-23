package com.shineyie.android.oss;

import com.shineyie.android.base.http.BaseHttpInterfaceName;

class HttpInterfaceName extends BaseHttpInterfaceName {

    //获取文件地址
    public static final String GET_FILE_URL = "ossManage/getFileUrl";

    //oss资源类型获取
    public static final String GET_OSS_KINDS = "ossManage/getOssKinds";

    //oss指定kinds视频
    public static final String GET_OSS_VIDEO_LIST = "ossManage/getOssVideoList";

    @Deprecated
    //获取所有分类(用于获取卡点的所有分类)
    public static final String GET_KD_ALL_CATEGORY = "category/all_category";

    //获取所有分类(用于获取美摄的所有分类以及卡点的分类,之前是只获取美摄的，现在已经包含了卡点的了)
    public static final String GET_MS_ALL_CATEGORY = "category/all_categories";

    //获取卡点资源列表
    public static final String GET_KD_RESOURCE = "res/kd_res";

    //获取美摄资源列表
    public static final String GET_MS_RESOURCE = "ms/ms_resource";

    //获取指定资源地址
    public static final String GET_FILES = "res/get_files";

    //附加资源：获取资源列表
    public static final String ATTACH_RES = "attach/attach_res";

    //附加资源：获取推荐资源列表
    public static final String ATTACH_RECOMMEND = "attach/recommend";

    //附加资源：获取多个分类及分类下的某一页的资源列表
    public static final String ATTACH_RES_SHOW = "attach/attach_res_show";

    //首页获首个类型资源
    public static final String GET_ALL_FIRST_RES = "public";

    public static String generateGetFileUrl(String baseUrl) {
        return generateUrl(baseUrl, GET_FILE_URL);
    }

    public static String generateGetOssKinds(String baseUrl) {
        return generateUrl(baseUrl, GET_OSS_KINDS);
    }

    public static String generateGetOssVideoList(String baseUrl) {
        return generateUrl(baseUrl, GET_OSS_VIDEO_LIST);
    }

    @Deprecated
    public static String generateGetKdAllCategory(String baseUrl) {
        return generateUrl(baseUrl, GET_KD_ALL_CATEGORY);
    }

    public static String generateGetMsAllCategory(String baseUrl) {
        return generateUrl(baseUrl, GET_MS_ALL_CATEGORY);
    }

    public static String generateGetKdResource(String baseUrl) {
        return generateUrl(baseUrl, GET_KD_RESOURCE);
    }

    public static String generateGetMsResource(String baseUrl) {
        return generateUrl(baseUrl, GET_MS_RESOURCE);
    }

    public static String generateGetFiles(String baseUrl) {
        return generateUrl(baseUrl, GET_FILES);
    }

    public static String generateAttachRes(String baseUrl) {
        return generateUrl(baseUrl, ATTACH_RES);
    }

    public static String generateAttachRecommend(String baseUrl) {
        return generateUrl(baseUrl, ATTACH_RECOMMEND);
    }

    public static String generateAttachResShow(String baseUrl) {
        return generateUrl(baseUrl, ATTACH_RES_SHOW);
    }

    public static String generateGetAllFristRes(String baseUrl) {
        return generateUrl(baseUrl, GET_ALL_FIRST_RES);
    }

}
