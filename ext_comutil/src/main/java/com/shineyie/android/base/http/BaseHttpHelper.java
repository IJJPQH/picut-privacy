package com.shineyie.android.base.http;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.text.TextUtils;

import com.shineyie.android.base.util.AppUtil;
import com.shineyie.android.base.util.LogUtil;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;

public abstract class BaseHttpHelper {

    private static final String TAG = BaseHttpHelper.class.getSimpleName();
    protected Context mContext;
    protected String mBaseUrl;
    protected static String sUserAgentContent;

    public BaseHttpHelper(Context context, String baseUrl) {
        mContext = context;
        mBaseUrl = baseUrl;
        initUserAgentContent();
    }

    private void initUserAgentContent() {
        if (!TextUtils.isEmpty(sUserAgentContent)) {
            return;
        }
        sUserAgentContent = mContext.getPackageName() + "/" + AppUtil.getAppVersionName(mContext);
    }

    protected boolean isNetOk() {
        ConnectivityManager cm = (ConnectivityManager)mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        @SuppressLint("MissingPermission") NetworkInfo networkInfo = cm.getActiveNetworkInfo();
        return networkInfo != null && networkInfo.isAvailable();
    }

    protected void request(String method, final String url, Map<String, String> headerMap, String jsonParams, Map<String, String> paramMap, final BaseReqCallback<String> callback) {
        if (headerMap == null) {
            headerMap = new HashMap<>();
        }
        final String USER_AGENT = "User-Agent";
        if (!headerMap.containsKey(USER_AGENT)) {
            headerMap.put(USER_AGENT, sUserAgentContent);
        }
        HttpClient.excuteRequest(method, false, url, headerMap, jsonParams, paramMap, new HttpCallback.HttpStringResponse() {
            @Override
            protected void onFailure(Call call, IOException e) {
                if (call != null) {
                    try {
                        String finalUrl = call.request().url().toString();
                        LogUtil.e(TAG, "onFailure: request "+finalUrl+" failure.");
                    } catch (Exception e1) {
                        e1.printStackTrace();
                    }
                }
                if (callback != null) {
                    callback.onResult(false, null);
                }
            }

            @Override
            protected void onResponse(Call call, String ret) {
                LogUtil.i(TAG, "onResponse: onResponse: ret = "+ret);
                if (callback != null) {
                    callback.onResult(true, ret);
                }
            }
        });
    }

    protected void request(String method, final String url, Map<String, String> headerMap, String jsonParams, final BaseReqCallback<String> callback) {
        request(method, url, headerMap, jsonParams, null, callback);
    }

    protected void get(String url, Map<String, String> headerMap, String jsonParams, final BaseReqCallback<String> callback) {
        request(HttpClient.METHOD_GET, url, headerMap, jsonParams, callback);
    }

    protected void get(String url, Map<String, String> headerMap, String jsonParams, Map<String, String> paramMap, final BaseReqCallback<String> callback) {
        request(HttpClient.METHOD_GET, url, headerMap, jsonParams, paramMap, callback);
    }

    protected void post(String url, String jsonParams, final BaseReqCallback<String> callback) {
        post(url, null, jsonParams, callback);
    }

    protected void post(String url, Map<String, String> headerMap, String jsonParams, final BaseReqCallback<String> callback) {
        request(HttpClient.METHOD_POST, url, headerMap, jsonParams, callback);
    }

    protected void patch(String url, Map<String, String> headerMap, String jsonParams, final BaseReqCallback<String> callback) {
        request(HttpClient.METHOD_PATCH, url, headerMap, jsonParams, callback);
    }

    protected void delete(String url, Map<String, String> headerMap, String jsonParams, final BaseReqCallback<String> callback) {
        request(HttpClient.METHOD_DEL, url, headerMap, jsonParams, callback);
    }

}
