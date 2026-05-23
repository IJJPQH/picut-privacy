package com.shineyie.android.base.http;

import android.text.TextUtils;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeoutException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.CookieJar;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Created by dave on 2019/1/11.
 */

public class HttpClient {

    private static final String TAG = HttpClient.class.getSimpleName();

    public static final String METHOD_GET = "get";
    public static final String METHOD_POST = "post";
    public static final String METHOD_DEL = "delete";
    public static final String METHOD_PUT = "put";
    public static final String METHOD_PATCH = "patch";

    private static OkHttpClient mOkHttpClientWithCookie;
    private static CookieJar mCookieJar;

    private static OkHttpClient mOkHttpClient;

    /**
     * 初始化，可以在Application的子类中去调用该方法来设置相关配置
     * @param cookieJar
     */
    public static void init(CookieJar cookieJar) {
        mCookieJar = cookieJar;
    }

    public static CookieJar getCookieJar() {
        return mCookieJar;
    }

    private synchronized static void createHttpClient() {
        if (mOkHttpClient != null) {
            return;
        }
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        mOkHttpClient = builder.build();
    }

    private synchronized static void createHttpClientWithCookie() {
        if (mOkHttpClientWithCookie != null) {
            return;
        }
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        builder.cookieJar(mCookieJar);
        mOkHttpClientWithCookie = builder.build();
    }

    /**
     * GET请求
     * @param url
     * @param callback
     */
    public static void get(String url, final HttpCallback callback) {
        get(url, null, callback);
    }

    /**
     * GET请求
     * @param url
     * @param callback
     */
    public static void getWithCookie(String url, final HttpCallback callback) {
        getWithCookie(url, null, callback);
    }

    /**
     * GET请求
     * @param url
     * @param paramsMap 请求参数
     * @param callback
     */
    public static void get(String url, Map<String, String> paramsMap, final HttpCallback callback) {
        get(false, url, null, paramsMap, callback);
    }

    /**
     * GET请求
     * @param url
     * @param headerMap 请求头
     * @param paramsMap 请求参数
     * @param callback
     */
    public static void get(String url, Map<String, String> headerMap, Map<String, String> paramsMap, final HttpCallback callback) {
        get(false, url, headerMap, paramsMap, callback);
    }

    /**
     * GET请求
     * @param url
     * @param paramsMap 请求参数
     * @param callback
     */
    public static void getWithCookie(String url, Map<String, String> paramsMap, final HttpCallback callback) {
        get(true, url, null, paramsMap, callback);
    }

    /**
     * GET请求
     * @param withCookie
     * @param url
     * @param headerMap
     * @param paramsMap
     * @param callback
     */
    public static void get(boolean withCookie, String url, Map<String, String> headerMap, Map<String, String> paramsMap, final HttpCallback callback) {
        excuteRequest(METHOD_GET, withCookie, url, headerMap, null, paramsMap, callback);
    }

    /**
     * POST请求
     * @param url
     * @param paramsMap
     * @param callback
     */
    public static void post(String url, Map<String, String> paramsMap, final HttpCallback callback) {
        post(false, url, null, paramsMap, callback);
    }

    /**
     * POST请求
     * @param url
     * @param jsonParams
     * @param callback
     */
    public static void post(String url, String jsonParams, final HttpCallback callback) {
        post(false, url, null, jsonParams, null, callback);
    }

    /**
     * POST请求
     * @param url
     * @param paramsMap
     * @param callback
     */
    public static void postWithCookie(String url, Map<String, String> paramsMap, final HttpCallback callback) {
        post(true, url, null, paramsMap, callback);
    }

    /**
     * POST请求
     * @param withCookie
     * @param url
     * @param headerMap
     * @param paramsMap
     * @param callback
     */
    public static void post(boolean withCookie, String url, Map<String, String> headerMap, Map<String, String> paramsMap, final HttpCallback callback) {
        post(withCookie, url, headerMap, null, paramsMap, callback);
    }

    /**
     * POST请求
     * @param withCookie
     * @param url
     * @param headerMap
     * @param jsonParams
     * @param paramsMap
     * @param callback
     */
    public static void post(boolean withCookie, String url, Map<String, String> headerMap, String jsonParams, Map<String, String> paramsMap, final HttpCallback callback) {
        excuteRequest(METHOD_POST, withCookie, url, headerMap, jsonParams, paramsMap, callback);
    }

    /**
     * PATCH请求
     * @param url
     * @param callback
     */
    public static void patch(String url, String jsonParams, final HttpCallback callback) {
        patch(url, null, jsonParams, callback);
    }

    /**
     * PATCH请求
     * @param url
     * @param headerMap
     * @param callback
     */
    public static void patch(String url, Map<String, String> headerMap, String jsonParams, final HttpCallback callback) {
        excuteRequest(METHOD_PATCH, false, url, headerMap, jsonParams, null, callback);
    }

    /**
     * PATCH请求
     * @param url
     * @param headerMap
     * @param paramsMap
     * @param callback
     */
    public static void patch(String url, Map<String, String> headerMap, Map<String, String> paramsMap, final HttpCallback callback) {
        excuteRequest(METHOD_PATCH, false, url, headerMap, null, paramsMap, callback);
    }

    /**
     * PATCH请求
     * @param url
     * @param headerMap
     * @param jsonParams
     * @param paramsMap
     * @param callback
     */
    public static void patch(String url, Map<String, String> headerMap, String jsonParams, Map<String, String> paramsMap, final HttpCallback callback) {
        excuteRequest(METHOD_PATCH, false, url, headerMap, jsonParams, paramsMap, callback);
    }

    /**
     * PATCH请求
     * @param withCookie
     * @param url
     * @param headerMap
     * @param jsonParams
     * @param paramsMap
     * @param callback
     */
    public static void patch(boolean withCookie, String url, Map<String, String> headerMap, String jsonParams, Map<String, String> paramsMap, final HttpCallback callback) {
        excuteRequest(METHOD_PATCH, withCookie, url, headerMap, jsonParams, paramsMap, callback);
    }


    /**
     * 执行请求
     * @param method
     * @param withCookie
     * @param url
     * @param headerMap
     * @param jsonParams
     * @param paramsMap
     * @param callback
     */
    public static void excuteRequest(String method, boolean withCookie, String url, Map<String, String> headerMap, String jsonParams, Map<String, String> paramsMap, final HttpCallback callback) {
        OkHttpClient httpClient = null;
        if (withCookie) {
            createHttpClientWithCookie();
            httpClient = mOkHttpClientWithCookie;
        }else {
            createHttpClient();
            httpClient = mOkHttpClient;
        }
        Request request = createRequest(method, url, jsonParams, paramsMap, headerMap);
        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (callback != null) {
                    callback.onError(call, e);
                }
            }

            @Override
            public void onResponse(Call call, Response response) {
                if (callback != null) {
                    callback.onSuccess(call, response);
                }
            }
        });
    }

    private static Request createRequest(String method, String url, Map<String, String> paramsMap) {
        return createRequest(method, url, paramsMap, null);
    }

    private static Request createRequest(String method, String url, Map<String, String> paramsMap, Map<String, String> headerMap) {
        return createRequest(method, url, null, paramsMap, headerMap);
    }

    private static Request createRequest(String method, String url, String jsonParams, Map<String, String> paramsMap, Map<String, String> headerMap) {
        Request.Builder builder = new Request.Builder();
        //设置url
        if (METHOD_GET.equals(method)) {
            if (paramsMap != null) {
                url = setUrlParams(url, paramsMap);
            } else {
                url = setUrlParams(url, jsonParams);
            }
        }
        builder.url(url);

        //设置请求头
        setHeaders(builder, headerMap);

        //设置请求体
        if (METHOD_POST.equals(method) ||
                METHOD_PUT.equals(method) ||
                METHOD_PATCH.equals(method)) {
            setRequestBody(method, builder, jsonParams, paramsMap);
        }

        return builder.build();
    }

    /**
     * 给url添加参数
     * @param url
     * @param paramsMap
     * @return
     */
    private static String setUrlParams(String url, Map<String, String> paramsMap) {
        if (paramsMap == null) {
            return url;
        }
        Set<String> keys = paramsMap.keySet();
        if (keys.size() > 0) {
            StringBuilder sb = new StringBuilder(url);
            sb.append("?");
            for (String key : keys) {
                sb.append(key);
                sb.append("=");
                sb.append(paramsMap.get(key));
                sb.append("&");
            }
            url = sb.toString();
            //去掉最后一个&
            url = url.substring(0, url.length() - 1);
            Log.i(TAG, "setUrlParams: the final url="+url);
        }
        return url;
    }

    /**
     * 给url添加参数
     * @param url
     * @param jsonParams
     * @return
     */
    private static String setUrlParams(String url, String jsonParams) {
        if (TextUtils.isEmpty(jsonParams)) {
            return url;
        }
        StringBuffer sb = new StringBuffer();
        sb.append(url);
        try {
            JSONObject jsonObject = new JSONObject(jsonParams);
            Iterator<String> keys = jsonObject.keys();
            boolean hasAdd = false;
            String key = null;
            while (keys.hasNext()) {
                if (!hasAdd) {
                    sb.append("?");
                    hasAdd = true;
                }
                key = keys.next();
                sb.append(key);
                sb.append("=");
                sb.append(jsonObject.get(key).toString());
                sb.append("&");
            }
            url = sb.toString();
            //去掉最后一个&
            url = url.substring(0, url.length() - 1);
            Log.i(TAG, "setUrlParams: the final url="+url);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return url;
    }

    /**
     * 添加请求头
     * @param builder
     * @param headersMap
     */
    private static void setHeaders(Request.Builder builder, Map<String, String> headersMap) {
        if (headersMap == null) {
            return;
        }
        for (String key : headersMap.keySet()) {
            builder.addHeader(key, headersMap.get(key));
        }
    }

    /**
     * 设置请求体
     * @param method
     * @param builder
     * @param paramsMap
     */
    private static void setRequestBody(String method, Request.Builder builder, Map<String, String> paramsMap) {
        setRequestBody(method, builder, null, paramsMap);
    }

    /**
     * 设置请求体
     * @param method
     * @param builder
     * @param jsonParams
     */
    private static void setRequestBody(String method, Request.Builder builder, String jsonParams) {
        setRequestBody(method, builder, jsonParams, null);
    }

    /**
     * 设置请求体
     * @param method
     * @param builder
     * @param jsonParams
     * @param paramsMap
     */
    private static void setRequestBody(String method, Request.Builder builder, String jsonParams, Map<String, String> paramsMap) {
        RequestBody requestBody = null;
        //首先判断jsonParams是否为空，因为jsonParams和paramsMap不可能同时设值的
        if (!TextUtils.isEmpty(jsonParams)) {
            MediaType mediaType = MediaType.parse("application/json; charset=utf-8");
            requestBody = RequestBody.create(jsonParams, mediaType);
        } else {
            //添加表单
            FormBody.Builder formBodyBuilder = new FormBody.Builder();
            if (paramsMap != null) {
                for (String key : paramsMap.keySet()) {
                    formBodyBuilder.add(key, paramsMap.get(key));
                }
            }
            requestBody = formBodyBuilder.build();
        }

        if (METHOD_DEL.equals(method)) {
            builder.delete(requestBody);
        } else if (METHOD_PUT.equals(method)) {
            builder.put(requestBody);
        } else if (METHOD_PATCH.equals(method)) {
            builder.patch(requestBody);
        } else {
            builder.post(requestBody);
        }
    }

}
