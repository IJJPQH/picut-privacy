package com.shineyie.android.oss;

import android.content.Context;

import com.google.gson.Gson;
import com.shineyie.android.base.ReqResult;
import com.shineyie.android.base.ServerResult;
import com.shineyie.android.base.http.BaseHttpHelper;
import com.shineyie.android.base.http.BaseReqCallback;
import com.shineyie.android.base.http.StatusCode;
import com.shineyie.android.oss.entity.GetAllCategoryParam;
import com.shineyie.android.oss.entity.GetAllFirstResParam;
import com.shineyie.android.oss.entity.GetAppInfoParam;
import com.shineyie.android.oss.entity.GetFileUrlParam;
import com.shineyie.android.oss.entity.GetFilesParam;
import com.shineyie.android.oss.entity.GetOssKindsParam;
import com.shineyie.android.oss.entity.GetOssVideoListParam;
import com.shineyie.android.oss.entity.KdResourceParam;
import com.shineyie.android.oss.entity.MsAttachRecommendParam;
import com.shineyie.android.oss.entity.MsAttachResParam;
import com.shineyie.android.oss.entity.MsAttachResShowParam;
import com.shineyie.android.oss.entity.MsResourceParam;

class OssInternalHttpHelper extends BaseHttpHelper {

    public OssInternalHttpHelper(Context context, String baseUrl) {
        super(context, baseUrl);
    }

    private void handleResult(boolean success, String response, final BaseReqCallback<ReqResult> callback) {
        ReqResult reqResult = new ReqResult();
        if (!success) {
            if (isNetOk()) {
                reqResult.setStatusCode(StatusCode.NET_SERVER_ERROR);
            } else {
                reqResult.setStatusCode(StatusCode.NET_ERROR);
            }
        } else {
            reqResult.setStatusCode(StatusCode.REQ_SUCCESS);
            try {
                ServerResult serverResult = new Gson().fromJson(response, ServerResult.class);
                reqResult.setServerResult(serverResult);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (callback != null) {
            callback.onResult(success, reqResult);
        }
    }

    /**
     * 获取App信息接口
     * @param url
     * @param param
     * @param callback
     */
    public void getAppInfo(String url, GetAppInfoParam param, final BaseReqCallback<ReqResult> callback) {
        //params
        String jsonParams = param.toJson();
        get(url, null, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 获取文件地址
     * @param param
     * @param callback
     */
    public void getFileUrl(GetFileUrlParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateGetFileUrl(mBaseUrl);
        //param
        String jsonParams = param.toJson();

        get(url, null, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * oss资源类型获取接口
     * @param param
     * @param callback
     */
    public void getOssKinds(GetOssKindsParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateGetOssKinds(mBaseUrl);
        //param
        String jsonParams = param.toJson();

        post(url, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 获取oss指定kinds视频接口
     * @param param
     * @param callback
     */
    public void getOssVideoList(GetOssVideoListParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateGetOssVideoList(mBaseUrl);
        //param
        String jsonParams = param.toJson();

        get(url, null, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 获取卡点所有分类接口
     * @param param
     * @param callback
     */
    @Deprecated
    public void getKdAllCategory(GetAllCategoryParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateGetKdAllCategory(mBaseUrl);
        //param
        String jsonParams = param.toJson();

        get(url, null, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 获取美摄所有分类接口
     * @param param
     * @param callback
     */
    public void getMsAllCategory(GetAllCategoryParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateGetMsAllCategory(mBaseUrl);
        //param
        String jsonParams = param.toJson();

        get(url, null, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 获取某一分类下的卡点模板资源列表
     * @param param
     * @param callback
     */
    public void getKdResource(KdResourceParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateGetKdResource(mBaseUrl);
        //param
        String jsonParams = param.toJson();

        get(url, null, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 获取美摄某一分类下的资源列表
     * @param param
     * @param callback
     */
    public void getMsResource(MsResourceParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateGetMsResource(mBaseUrl);
        //param
        String jsonParams = param.toJson();

        get(url, null, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 获取卡点、美摄指定资源地址接口
     * @param param
     * @param callback
     */
    public void getFiles(GetFilesParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateGetFiles(mBaseUrl);
        //param
        String jsonParams = param.toJson();

        get(url, null, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 获取美摄附加资源
     * @param param
     * @param callback
     */
    public void getMsAttachRes(MsAttachResParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateAttachRes(mBaseUrl);
        //param
        String jsonParams = param.toJson();

        get(url, null, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 获取推荐资源列表
     * @param param
     * @param callback
     */
    public void getMsAttachRecommendRes(MsAttachRecommendParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateAttachRecommend(mBaseUrl);
        //param
        String jsonParams = param.toJson();

        get(url, null, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 获取推荐资源列表
     * @param param
     * @param callback
     */
    public void getMsAttachResShow(MsAttachResShowParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateAttachResShow(mBaseUrl);
        //param
        String jsonParams = param.toJson();

        get(url, null, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 获取每种类型资源中的首个资源
     * @param param
     * @param callback
     */
    public void getAllFirstRes(GetAllFirstResParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateGetAllFristRes(mBaseUrl);
        //param
        String jsonParams = param.toJson();

        get(url, null, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }
}
