package com.shineyie.android.oss;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.shineyie.android.base.ReqResult;
import com.shineyie.android.base.ServerResult;
import com.shineyie.android.base.constant.ServerErrCode;
import com.shineyie.android.base.http.BaseReqCallback;
import com.shineyie.android.base.util.LogUtil;
import com.shineyie.android.oss.entity.CategoryList;
import com.shineyie.android.oss.entity.DirInfo;
import com.shineyie.android.oss.entity.DirSubItemInfo;
import com.shineyie.android.oss.entity.GetAllCategoryParam;
import com.shineyie.android.oss.entity.GetAllFirstResParam;
import com.shineyie.android.oss.entity.GetAllFirstResRet;
import com.shineyie.android.oss.entity.GetAppInfoParam;
import com.shineyie.android.oss.entity.GetAppInfoRet;
import com.shineyie.android.oss.entity.GetFileUrlParam;
import com.shineyie.android.oss.entity.GetFilesParam;
import com.shineyie.android.oss.entity.GetOssKindsParam;
import com.shineyie.android.oss.entity.GetOssVideoListParam;
import com.shineyie.android.oss.entity.KdFilesInfo;
import com.shineyie.android.oss.entity.KdResList;
import com.shineyie.android.oss.entity.KdResourceParam;
import com.shineyie.android.oss.entity.MsAttachRecommendParam;
import com.shineyie.android.oss.entity.MsAttachResList;
import com.shineyie.android.oss.entity.MsAttachResParam;
import com.shineyie.android.oss.entity.MsAttachResShowParam;
import com.shineyie.android.oss.entity.MsCategoryList;
import com.shineyie.android.oss.entity.MsResList;
import com.shineyie.android.oss.entity.MsResourceParam;
import com.shineyie.android.oss.entity.VideoTutorialCategoryList;

import java.lang.reflect.Type;
import java.util.List;

public class OssHttpHelper {

    private static final String TAG = OssHttpHelper.class.getSimpleName();

    private static OssHttpHelper instance;
    private OssInternalHttpHelper mHttpHelper;
    /**正式环境地址*/
    private static final String BASE_RELEASE_URL = "http://ijj-static-api.ijianji.cn/api/v1/";
    /**测试环境地址*/
    private static final String BASE_DEBUG_URL = "http://test-ijj-static-api.ijianji.cn/api/v1/";
    private static String base_url = BASE_RELEASE_URL;
    private static String base_app_info_url = base_url + "appInfo/appId/";

    private String mAppInfoUrl;

    // 固定了包名，蓝松key被固定了包名
    private String mAppId = "com.hotsx.stuck";
    private static Context sContext;

    private OssHttpHelper() {
        checkInit();
        mAppInfoUrl = base_app_info_url + mAppId;
        mHttpHelper = new OssInternalHttpHelper(sContext, base_url);
        ParamHelper.init(mAppId);
    }

    private void checkInit() {
        if (sContext == null) {
            throw new RuntimeException("OssHttpHelper: checkInit: you have to call the init(Context context, boolean debug) method first.");
        }
    }

    /**
     * @deprecated
     * @param context
     * @param debug
     */
    public synchronized static void init(Context context, boolean debug) {
        String baseUrl = null;
        if (debug) {
            baseUrl = BASE_DEBUG_URL;
        } else {
            baseUrl = BASE_RELEASE_URL;
        }
        init(context, baseUrl);
    }

    /**
     * 初始化
     * @param context
     * @param baseUrl 后台链接
     */
    public synchronized static void init(Context context, String baseUrl) {
        sContext = context;
        if (context == null) {
            throw new IllegalArgumentException("OssHttpHelper: init：the param context can not be null.");
        }
        base_url = baseUrl;
        base_app_info_url = base_url + "appInfo/appId/";
    }

    /**
     * @deprecated
     * @param context
     * @return
     */
    public synchronized static OssHttpHelper getInstance(Context context) {
        init(context, false);
        if (instance == null) {
            instance = new OssHttpHelper();
        }
        return instance;
    }

    public synchronized static OssHttpHelper getInstance() {
        if (instance == null) {
            instance = new OssHttpHelper();
        }
        return instance;
    }

    public String getAppId() {
        return mAppId;
    }

    public void setAppId(String appId) {
        mAppId = appId;
        mAppInfoUrl = base_app_info_url + mAppId;
    }

    /**
     * 获取APP信息
     * @param callback
     */
    public void getAppInfo(final ICallback<GetAppInfoRet> callback) {
        GetAppInfoParam param = ParamHelper.createGetAppInfoParam();
        mHttpHelper.getAppInfo(mAppInfoUrl, param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                handleResult("getAppInfo", success, result, callback, GetAppInfoRet.class);
            }
        });
    }

    /**
     * 获取文件地址
     * @param accessKey
     * @param secretKey
     * @param fileId
     * @param callback
     */
    public void getFileUrl(String accessKey, String secretKey,
                           String fileId, final ICallback<String> callback) {
        GetFileUrlParam param = ParamHelper.createGetFileUrlParam(accessKey, secretKey, fileId);
        mHttpHelper.getFileUrl(param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                handleResult("getFileUrl", success, result, callback, String.class);
            }
        });
    }

    /**
     * oss资源类型获取接口
     * @param accessKey
     * @param secretKey
     * @param ruleId 该id即表示某一个Bucket名为ijj-static下的某一个目录名
     * @param showAllFlag 1：表示显示所有分类 0：不显示“测试”这个分类
     * @param callback
     */
    public void getOssKinds(String accessKey, String secretKey,
                            String ruleId, int showAllFlag, final ICallback<List<DirInfo>> callback) {
        GetOssKindsParam param = ParamHelper.createGetOssKindsParam(accessKey, secretKey, ruleId, showAllFlag);
        mHttpHelper.getOssKinds(param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                Type type = new TypeToken<List<DirInfo>>(){}.getType();
                handleResult("getOssKinds", success, result, callback, type);
            }
        });
    }

    /**
     * 获取oss指定kindId视频接口
     * @param accessKey
     * @param secretKey
     * @param ruleId
     * @param kindId
     * @param page
     * @param pageNum
     * @param callback
     */
    public void getOssVideoList(String accessKey, String secretKey, String ruleId, int kindId,
                                int page, int pageNum, final ICallback<List<DirSubItemInfo>> callback) {
        GetOssVideoListParam param = ParamHelper.createGetOssVideoListParam(accessKey, secretKey, ruleId, kindId, page, pageNum);
        mHttpHelper.getOssVideoList(param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                Type type = new TypeToken<List<DirSubItemInfo>>(){}.getType();
                handleResult("getOssVideoList", success, result, callback, type);
            }
        });
    }

    /**
     * 获取卡点资源所有分类接口
     * @param accessKey
     * @param secretKey
     * @param level 分类级别（获取一级分类时，传1，其他分类可传可不传）
     * @param parent_type 为0时获取一级分类，为其他值时代表获取指定父分类下的子分类
     * @param is_test 1：表示返回测试分类 0：不返回测试分类
     * @param callback
     */
    @Deprecated
    public void getKdAllCategory(String accessKey, String secretKey, int level, int parent_type,
                                 int is_test, final ICallback<CategoryList> callback) {
        int category_type = 1;
        GetAllCategoryParam param = ParamHelper.createGetAllCategoryParam(accessKey, secretKey,
                level, parent_type, category_type, is_test);
        mHttpHelper.getKdAllCategory(param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                handleResult("getKdAllCategory", success, result, callback, CategoryList.class);
            }
        });
    }

    /**
     * 获取美摄资源所有分类接口
     * @param accessKey
     * @param secretKey
     * @param level 分类级别（获取一级分类时，传1，其他分类可传可不传）
     * @param parent_type 为0时获取一级分类，为其他值时代表获取指定父分类下的子分类
     * @param is_test 1：表示返回测试分类 0：不返回测试分类
     * @param category_type 2为美摄，3为字体，4为背景图
     * @param callback
     */
    public void getMsAllCategory(String accessKey, String secretKey, int level, int parent_type,
                                 int is_test, int category_type, final ICallback<MsCategoryList> callback) {
        GetAllCategoryParam param = ParamHelper.createGetAllCategoryParam(accessKey, secretKey,
                level, parent_type, category_type, is_test);
        mHttpHelper.getMsAllCategory(param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                handleResult("getMsAllCategory", success, result, callback, MsCategoryList.class);
            }
        });
    }

    /**
     * 获取卡点模板的某一个分类下的模板资源
     * @param accessKey
     * @param secretKey
     * @param is_online
     * @param is_free
     * @param page
     * @param page_num
     * @param category_id
     * @param tag
     * @param callback
     */
    public void getKdResList(String accessKey, String secretKey, int is_online, int is_free, int page, int page_num,
                             int category_id, String tag, final ICallback<KdResList> callback) {
        KdResourceParam param = ParamHelper.createKdResourceParam(accessKey, secretKey, is_online, is_free, page, page_num,
                category_id, tag);
        mHttpHelper.getKdResource(param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                handleResult("getKdResList", success, result, callback, KdResList.class);
            }
        });
    }

    /**
     * 获取美摄资源的某一个分类下的资源
     * @param accessKey
     * @param secretKey
     * @param is_online
     * @param is_free
     * @param page
     * @param page_num
     * @param category_id
     * @param is_pre
     * @param callback
     */
    public void getMsResList(String accessKey, String secretKey, int is_online, int is_free, int page, int page_num,
                             int category_id, int is_pre, final ICallback<MsResList> callback) {
        MsResourceParam param = ParamHelper.createMsResourceParam(accessKey, secretKey, is_online, is_free, page,
                page_num, category_id, is_pre);
        mHttpHelper.getMsResource(param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                handleResult("getMsResList", success, result, callback, MsResList.class);
            }
        });
    }

    /**
     * 获取res_id对应的某一卡点模板下的所有文件信息
     * @param accessKey
     * @param secretKey
     * @param res_id
     * @param callback
     */
    public void getKdFiles(String accessKey, String secretKey, int res_id, final ICallback<KdFilesInfo> callback) {
        //1为卡点资源，2位美摄资源
        int fileType = 1;
        GetFilesParam param = ParamHelper.createGetFilesParam(accessKey, secretKey, fileType, res_id);
        mHttpHelper.getFiles(param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                handleResult("getKdFiles", success, result, callback, KdFilesInfo.class);
            }
        });
    }

    /**
     * 获取美摄附加资源某一个分类下的资源
     * @param accessKey
     * @param secretKey
     * @param is_online
     * @param is_free
     * @param page
     * @param page_num
     * @param category_id
     * @param category_type  3 字体 4 背景图 5 音效 6 教程
     * @param getTest
     * @param callback
     */
    public void getMsAttachResList(String accessKey, String secretKey, int is_online, int is_free, int page, int page_num,
                             int category_id, int category_type, boolean getTest, final ICallback<MsAttachResList> callback) {
        int is_pre = 1;
        if (getTest) {
            is_pre = 2;
        }
        MsAttachResParam param = ParamHelper.createMsAttachResParam(accessKey, secretKey, is_online, is_free, page,
                page_num, category_id, category_type, is_pre);
        mHttpHelper.getMsAttachRes(param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                handleResult("getMsAttachResList", success, result, callback, MsAttachResList.class);
            }
        });
    }

    /**
     * 获取某一类型资源下的推荐资源列表
     * @param accessKey
     * @param secretKey
     * @param is_online
     * @param is_free
     * @param page
     * @param page_num
     * @param category_type 3 字体 4 背景图 5音效 6 教程
     * @param getTest
     * @param callback
     */
    public void getMsAttachRecommendResList(String accessKey, String secretKey, int is_online, int is_free, int page, int page_num,
                                   int category_type, boolean getTest, final ICallback<MsAttachResList> callback) {
        int is_pre = 1;
        if (getTest) {
            is_pre = 2;
        }
        MsAttachRecommendParam param = ParamHelper.createMsAttachRecommendParam(accessKey, secretKey, is_online, is_free, page,
                page_num, category_type, is_pre);
        mHttpHelper.getMsAttachRecommendRes(param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                handleResult("getMsAttachRecommendResList", success, result, callback, MsAttachResList.class);
            }
        });
    }

    /**
     * 获取某一附件类型资源的分类及对应分类下某一页数据的列表
     * @param accessKey
     * @param secretKey
     * @param is_online
     * @param is_free
     * @param page
     * @param page_num
     * @param category_type
     * @param getTest
     * @param callback
     */
    public void getMsAttachResShowList(String accessKey, String secretKey, int is_online, int is_free, int page, int page_num,
                                       int category_type, boolean getTest, final ICallback<VideoTutorialCategoryList> callback) {
        int is_pre = 1;
        if (getTest) {
            is_pre = 2;
        }
        MsAttachResShowParam param = ParamHelper.createMsAttachResShowParam(accessKey, secretKey, is_online, is_free, page,
                page_num, category_type, is_pre);
        mHttpHelper.getMsAttachResShow(param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                handleResult("getMsAttachResShowList", success, result, callback, VideoTutorialCategoryList.class);
            }
        });
    }

    /**
     * 获取所有类型资源下的第一个资源（包含具体的资源及资源分类）
     * @param accessKey
     * @param secretKey
     * @param callback
     */
    public void getAllFirstRes(String accessKey, String secretKey, final ICallback<GetAllFirstResRet> callback) {
        GetAllFirstResParam param = ParamHelper.createGetAllFirstResParam(accessKey, secretKey);
        mHttpHelper.getAllFirstRes(param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult result) {
                handleResult("getAllFirstRes", success, result, callback, GetAllFirstResRet.class);
            }
        });
    }

    private <T> void handleResult(String methodName, boolean success, ReqResult result, ICallback<T> callback, Type typeOfT) {
        if (!success) {
            if (callback != null) {
                callback.onResult(false, null);
            }
            return;
        }
        ServerResult serverResult = result.getServerResult();
        if (serverResult == null) {
            LogUtil.e(TAG, methodName+" : onResult : 服务器返回结果出错");
            if (callback != null) {
                callback.onResult(false, null);
            }
            return;
        }
        int code = serverResult.getCode();
        boolean respOk = false;
        T target = null;
        if (code == ServerErrCode.SUCCESS) {
            respOk = true;
            try {
                Gson gson = new Gson();
                target = gson.fromJson(gson.toJson(serverResult.getData()), typeOfT);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        LogUtil.i(TAG, methodName+" : onResult : "+serverResult.getMsg());
        if (callback != null) {
            callback.onResult(respOk, target);
        }
    }

    public interface ICallback<T> {

        /**
         * 请求结果回调
         * @param success true：表示请求服务器成功并响应正常 false：请求失败（网络错误或服务器响应失败）
         * @param ret
         */
        void onResult(boolean success, T ret);

    }

}
