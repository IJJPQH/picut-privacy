package com.shineyie.android.statistic;

import android.content.Context;

import com.google.gson.Gson;
import com.shineyie.android.base.ReqResult;
import com.shineyie.android.base.ServerResult;
import com.shineyie.android.base.http.BaseHttpHelper;
import com.shineyie.android.base.http.BaseReqCallback;
import com.shineyie.android.base.http.StatusCode;
import com.shineyie.android.statistic.entity.ComParam;
import com.shineyie.android.statistic.entity.EnterPayPageParam;
import com.shineyie.android.statistic.entity.EnterSignUpParam;
import com.shineyie.android.statistic.entity.GetAppDetailParam;
import com.shineyie.android.statistic.entity.PayParam;
import com.shineyie.android.statistic.entity.SignUpSuccessParam;

import java.util.HashMap;
import java.util.Map;

class StatisticHttpHelper extends BaseHttpHelper {

    private static StatisticHttpHelper instance;

    private StatisticHttpHelper(Context context, String baseUrl) {
        super(context, baseUrl);
    }

    public synchronized static void init(Context context, String baseUrl) {
        if (instance == null) {
            instance = new StatisticHttpHelper(context, baseUrl);
        }
    }

    public static StatisticHttpHelper getInstance() {
        if (instance == null) {
            throw new RuntimeException("StatisticHttpHelper : you have to call init method first.");
        }
        return instance;
    }

    private Map<String, String> getCommonHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        return headers;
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
     * 获取app详情
     * @param url
     * @param param
     * @param callback
     */
    public void getAppDetail(String url, GetAppDetailParam param, final BaseReqCallback<ReqResult> callback) {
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
     * 统计下载量接口（第一次打开app即视为新下载，这样统计存在缺陷）
     * @param param
     * @param callback
     */
    public void firstOpenApp(ComParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateFirstOpenApp(mBaseUrl);
        //headers
        Map<String, String> headers = getCommonHeaders();
        //params
        String jsonParams = param.toJson();
        //excute request
        post(url, headers, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 统计APP打开量接口
     * @param param
     * @param callback
     */
    public void openApp(ComParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateOpenApp(mBaseUrl);
        //headers
        Map<String, String> headers = getCommonHeaders();
        //params
        String jsonParams = param.toJson();
        //excute request
        post(url, headers, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 进入支付页统计接口
     * @param param
     * @param callback
     */
    public void enterPayPage(EnterPayPageParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateEnterPayPage(mBaseUrl);
        //headers
        Map<String, String> headers = getCommonHeaders();
        //params
        String jsonParams = param.toJson();
        //excute request
        post(url, headers, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 支付按钮点击量统计接口
     * @param param
     * @param callback
     */
    public void payClick(PayParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generatePayClick(mBaseUrl);
        //headers
        Map<String, String> headers = getCommonHeaders();
        //params
        String jsonParams = param.toJson();
        //excute request
        post(url, headers, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 支付成功统计接口
     * @param param
     * @param callback
     */
    public void paySuccess(PayParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generatePaySuccess(mBaseUrl);
        //headers
        Map<String, String> headers = getCommonHeaders();
        //params
        String jsonParams = param.toJson();
        //excute request
        post(url, headers, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 取消支付统计接口
     * @param param
     * @param callback
     */
    public void payCancel(PayParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generatePayCancel(mBaseUrl);
        //headers
        Map<String, String> headers = getCommonHeaders();
        //params
        String jsonParams = param.toJson();
        //excute request
        post(url, headers, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 进入注册页统计接口
     * @param param
     * @param callback
     */
    public void enterSignup(EnterSignUpParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateEnterSignUp(mBaseUrl);
        //headers
        Map<String, String> headers = getCommonHeaders();
        //params
        String jsonParams = param.toJson();
        //excute request
        post(url, headers, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

    /**
     * 注册成功统计接口
     * @param param
     * @param callback
     */
    public void signUpSuccess(SignUpSuccessParam param, final BaseReqCallback<ReqResult> callback) {
        //url
        String url = HttpInterfaceName.generateSignUpSuccess(mBaseUrl);
        //headers
        Map<String, String> headers = getCommonHeaders();
        //params
        String jsonParams = param.toJson();
        //excute request
        post(url, headers, jsonParams, new BaseReqCallback<String>() {
            @Override
            public void onResult(boolean success, String response) {
                handleResult(success, response, callback);
            }
        });
    }

}
