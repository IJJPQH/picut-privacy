package com.fenghuajueli.module_user.model;

import android.content.Context;
import android.os.Build;
import android.text.TextUtils;

import androidx.lifecycle.LifecycleOwner;

import com.blankj.utilcode.util.AppUtils;
import com.blankj.utilcode.util.DeviceUtils;
import com.blankj.utilcode.util.GsonUtils;
import com.blankj.utilcode.util.LogUtils;
import com.blankj.utilcode.util.ToastUtils;
import com.fenghuajueli.libbasecoreui.constants.AppConfigInfo;
import com.fenghuajueli.libbasecoreui.constants.SwitchConfig;
import com.fenghuajueli.libbasecoreui.data.entity.goods.GoodsData;
import com.fenghuajueli.libbasecoreui.data.entity.goods.SignStatusEntity;
import com.fenghuajueli.libbasecoreui.data.entity.goods.WeChatPayInfoEntity;
import com.fenghuajueli.libbasecoreui.data.entity.goods.ZfbPayInfoEntity;
import com.fenghuajueli.libbasecoreui.data.entity.goods.ZfbSubscribeVipEntity;
import com.fenghuajueli.libbasecoreui.listener.BaseCallBackListener;
import com.fenghuajueli.libbasecoreui.listener.TokenErrorBackListener;
import com.fenghuajueli.libbasecoreui.user.UserInfoUtils;
import com.fenghuajueli.libbasecoreui.data.entity.user.UserInfoEntity;
import com.fenghuajueli.lib_net.common.DefaultObserver;
import com.fenghuajueli.lib_net.common.RetrofitUtils;
import com.fenghuajueli.lib_net.common.TokenObserver;
import com.fenghuajueli.libbasecoreui.utils.MmkvUtils;
import com.fenghuajueli.module_user.constants.H5PayInfoEntity;
import com.fenghuajueli.module_user.net.ApiService;
import com.umeng.commonsdk.UMConfigure;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Headers;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import okio.Buffer;
import retrofit2.Retrofit;

/**
 * 将所有的接口请求做成工具类 直接调用,每个接口都需要传入当前界面的生面周期监听管理类
 */
public class RequestInfoModel {

    /**
     * 1.0.1版本后删除此变量  后台改为全部支持https  无需再手动加密隐私参数
     */
    @Deprecated
    public static String APP_ID = "";

    //获取商品接口传递的是否包含订阅类商品的值
    private static final int NO_CONTAIN_SUBSCRIBE = 0;
    private static final int CONTAIN_SUBSCRIBE = 1;

    private static final int PAGE = 1;
    private static final int PAGE_SIZE = 30;

    //获取商品的上架参数状态值，默认获取上架的商品
    private static final int PUT_ON_STATUS = 1;

    public static ApiService apiService;
    /**
     * 游客token
     */
    public static String visitorToken = "";
    /**
     * 用户token
     */
    public static String bindUserToken = "";

    /**
     * 游客ShareID
     */
    public static String visitorShareId = "";

    /**
     * 游客状态下值为false
     */
    public static final String LOGIN_OUT = "LOGIN_OUT";

    private static String oaid = "";

    public static Retrofit.Builder getDefault() {
        return AppUtils.isAppDebug() ?
                RetrofitUtils.getRetrofitBuilder(AppConfigInfo.BASE_DEBUG_URL)
                : RetrofitUtils.getRetrofitBuilder(AppConfigInfo.BASE_RELEASE_URL);
    }

    /**
     * 游客预下单拦截器
     */
    public static Interceptor visitorPreOrderInterceptor() {
        return chain -> {
            Request request = chain.request();

            if (UserInfoUtils.getInstance().isLogin()) {
                return chain.proceed(request.newBuilder().build());
            }

            String encodedPath = request.url().encodedPath();
            if ((encodedPath.contains("pay/preOrder") || encodedPath.contains("pay/preSubscribe")) && TextUtils.equals("POST", request.method().toUpperCase())) {
                if (TextUtils.isEmpty(bindUserToken)) {
                    //走到这说明当前是游客账号在预下单
                    String token = request.header("token");
                    RequestBody body = request.body();
                    if (!TextUtils.isEmpty(token) && null != body) {
                        Headers newHeader = request
                                .headers()
                                .newBuilder()
                                .removeAll("token")
                                .add("x-token", token)
                                .build();

                        RequestBody newRequestBody = RequestBody.create(body.contentType(), bodyToString(body));
                        Request newRequest = request.newBuilder()
                                .headers(newHeader)
                                .post(newRequestBody)
                                .build();

//                        Log.e("TAG", "intercept: newHeader" + newHeader );
//                        Log.e("TAG", "intercept: newRequestBody" + bodyToString(newRequestBody));
//                        Log.e("TAG", "intercept: newRequest" + newRequest);
                        return chain.proceed(newRequest);
                    }
                }
            }
            return chain.proceed(request.newBuilder().build());
        };
    }

    private static String bodyToString(RequestBody requestBody) {
        try {
            Buffer buffer = new Buffer();
            requestBody.writeTo(buffer);

            JSONObject jsonObject = new JSONObject(buffer.readUtf8());
            jsonObject.put("is_visitor", "1");
            return jsonObject.toString();
        } catch (IOException | JSONException e) {
            throw new RuntimeException(e);
        }
    }

    private static void createApiServices() {
        if (apiService == null) {
            apiService = getDefault()
                    .client(
                            RetrofitUtils.getOkHttpClient()
                                    .newBuilder()
                                    .addInterceptor(visitorPreOrderInterceptor())
                                    .build()
                    )
                    .build()
                    .create(ApiService.class);
        }
    }

    public static void initOaid(Context context) {
        try {
            UMConfigure.getOaid(context, s -> oaid = TextUtils.isEmpty(s) ? "" : s);
        } catch (Exception e) {
            oaid = "";
            e.printStackTrace();
        }
    }

    /**
     * 获取游客token
     */
    public static void getVisitorToken(BaseCallBackListener<String> baseCallBackListener) {
        if (!TextUtils.isEmpty(visitorToken)) {
            LogUtils.d("获取游客token成功(缓存)------>" + visitorToken);
            baseCallBackListener.onSuccess(visitorToken);
            return;
        }
        createApiServices();
        //执行登录
        Map<String, String> par = new HashMap<>();
        par.put("channel", "1");
        par.put("uniquedeviceid", DeviceUtils.getUniqueDeviceId());
        par.put("androidid", DeviceUtils.getAndroidID());
        par.put("oaid", oaid);
        par.put("display", Build.DISPLAY);
        par.put("device", Build.DEVICE);
        par.put("manufacturer", Build.MANUFACTURER);
        par.put("brand", Build.BRAND);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.visitorLogin(requestBody)
                .subscribe(new DefaultObserver<ResponseBody>() {
                    @Override
                    public void onError(String errorMsg) {
                        LogUtils.d("获取游客token失败------>" + errorMsg);
                        visitorToken = "";
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onSuccess(ResponseBody body) {
                        try {
                            JSONObject jsonObject = new JSONObject(body.string());
                            JSONObject data = jsonObject.getJSONObject("data");
                            visitorToken = data.getString("token");

                            if (TextUtils.isEmpty(visitorToken) || TextUtils.equals("null", visitorToken)) {
                                LogUtils.d("获取游客token失败------>" + "游客token为空");
                                visitorToken = "";
                                baseCallBackListener.onFailed("游客token为空");
                            } else {
                                LogUtils.d("获取游客token成功------>" + visitorToken);
                                baseCallBackListener.onSuccess(visitorToken);
                            }
                        } catch (JSONException | IOException e) {
                            LogUtils.d("获取游客token失败------>" + e.getMessage());
                            visitorToken = "";
                            baseCallBackListener.onFailed(e.getMessage());
                            e.printStackTrace();
                        }
                    }
                });
    }

    /**
     * 根据游客token查询绑定的用户token
     */
    public static void getVisitorBindUserToken(BaseCallBackListener<String> baseCallBackListener) {
        getVisitorToken(new BaseCallBackListener<String>() {
            @Override
            public void onSuccess(String data) {
                createApiServices();
                Map<String, String> par = new HashMap<>();
                par.put("token", visitorToken);
                apiService.getVisitorBindUserToken(par)
                        .subscribe(new DefaultObserver<ResponseBody>() {
                            @Override
                            public void onError(String errorMsg) {
                                bindUserToken = "";
                                LogUtils.d("根据游客token查询绑定的用户token失败------>" + errorMsg);
                                baseCallBackListener.onFailed(errorMsg);
                            }

                            @Override
                            public void onSuccess(ResponseBody body) {
                                try {
                                    JSONObject jsonObject = new JSONObject(body.string());
                                    JSONObject data = jsonObject.getJSONObject("data");
                                    visitorShareId = data.getString("share_id");
                                    String userToken = data.getString("user_token");
                                    if (TextUtils.isEmpty(userToken) || TextUtils.equals("null", userToken)) {
                                        bindUserToken = "";
                                        LogUtils.d("根据游客token查询绑定的用户token失败------>user_token为空");
                                        baseCallBackListener.onFailed("user_token为空");
                                    } else {
                                        bindUserToken = userToken;
                                        LogUtils.d("根据游客token查询绑定的用户token成功------>" + userToken);
                                        baseCallBackListener.onSuccess(userToken);
                                    }
                                } catch (JSONException | IOException e) {
                                    bindUserToken = "";
                                    LogUtils.d("根据游客token查询绑定的用户token失败------>" + e.getMessage());
                                    baseCallBackListener.onFailed(e.getMessage());
                                    e.printStackTrace();
                                }
                            }
                        });
            }

            @Override
            public void onFailed(String error) {
                bindUserToken = "";
                baseCallBackListener.onFailed(error);
            }

            @Override
            public void onHandlerStart() {
                baseCallBackListener.onHandlerStart();
            }
        });
    }


    public static void login(LifecycleOwner owner, String phone, String passWord, final BaseCallBackListener<UserInfoEntity> baseCallBackListener) {
        if (TextUtils.isEmpty(phone)) {
            ToastUtils.showShort("请输入手机号");
            return;
        }
        if (!phone.startsWith("1") || phone.length() != 11) {
            ToastUtils.showShort("请输入正确的手机号");
            return;
        }
        if (TextUtils.isEmpty(passWord)) {
            ToastUtils.showShort("请输入密码");
            return;
        }
        //执行登录
        baseCallBackListener.onHandlerStart();
        createApiServices();
        //执行登录
        Map<String, String> par = new HashMap<>();
        par.put("account", phone);
        par.put("password", passWord);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.login(requestBody)
                .with(owner)
                .subscribe(new DefaultObserver<UserInfoEntity>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onSuccess(UserInfoEntity data) {
                        UserInfoUtils.getInstance().setUserInfoEntity(data);
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }


    public static void register(LifecycleOwner owner, String phone, String passWord,
                                String confirmPhone, String confirmPwd,
                                final BaseCallBackListener<UserInfoEntity> baseCallBackListener) {
        if (TextUtils.isEmpty(phone)) {
            ToastUtils.showShort("请输入手机号");
            return;
        }
        if (!phone.startsWith("1") || phone.length() != 11) {
            ToastUtils.showShort("请输入正确的手机号");
            return;
        }
        if (TextUtils.isEmpty(passWord)) {
            ToastUtils.showShort("请输入密码");
            return;
        }
        if (TextUtils.isEmpty(confirmPhone)) {
            ToastUtils.showShort("请输入手机号");
            return;
        }
        if (!confirmPhone.startsWith("1") || confirmPhone.length() != 11) {
            ToastUtils.showShort("请输入正确的手机号");
            return;
        }
        if (TextUtils.isEmpty(confirmPwd)) {
            ToastUtils.showShort("请输入密码");
            return;
        }
        if (passWord.length() < 6) {
            ToastUtils.showShort("密码必须大于6位");
            return;
        }
        if (confirmPwd.length() < 6) {
            ToastUtils.showShort("密码必须大于6位");
            return;
        }
        if (!passWord.equals(confirmPwd)) {
            ToastUtils.showShort("两次输入的密码不一致");
            return;
        }
        if (!phone.equals(confirmPhone)) {
            ToastUtils.showShort("两次输入的手机号不一致");
            return;
        }
        createApiServices();
        baseCallBackListener.onHandlerStart();
        Map<String, String> par = new HashMap<>();
        par.put("type", "2");
        par.put("phone", phone);
        par.put("user_name", phone);
        par.put("confirm_phone", phone);
        par.put("confirm_password", passWord);
        par.put("password", passWord);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.register(requestBody)
                .with(owner)
                .subscribe(new DefaultObserver<UserInfoEntity>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onSuccess(UserInfoEntity data) {
                        UserInfoUtils.getInstance().setUserInfoEntity(data);
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }


    public static void editPassword(LifecycleOwner owner, String phone,
                                    String passWord, String confirmPwd, String code,
                                    final BaseCallBackListener<UserInfoEntity> baseCallBackListener) {
        if (TextUtils.isEmpty(phone)) {
            ToastUtils.showShort("请输入手机号");
            return;
        }
        if (!phone.startsWith("1") || phone.length() != 11) {
            ToastUtils.showShort("请输入正确的手机号");
            return;
        }
        if (TextUtils.isEmpty(passWord)) {
            ToastUtils.showShort("请输入密码");
            return;
        }
        if (TextUtils.isEmpty(code)) {
            ToastUtils.showShort("请输入验证码");
            return;
        }
        if (TextUtils.isEmpty(confirmPwd)) {
            ToastUtils.showShort("请输入密码");
            return;
        }
        if (!passWord.equals(confirmPwd)) {
            ToastUtils.showShort("两次输入的密码不一样！");
            return;
        }
        if (passWord.length() < 6) {
            ToastUtils.showShort("密码必须大于6位");
            return;
        }
        //执行注册
        baseCallBackListener.onHandlerStart();
        createApiServices();
        Map<String, String> par = new HashMap<>();
        par.put("phone", phone);
        par.put("code", code);
        par.put("password", passWord);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.resetPassword(requestBody)
                .with(owner)
                .subscribe(new DefaultObserver<UserInfoEntity>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onSuccess(UserInfoEntity data) {
                        UserInfoUtils.getInstance().setUserInfoEntity(data);
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }

    public static void getVerificationCode(LifecycleOwner owner, String phone, final BaseCallBackListener<String> baseCallBackListener) {
        if (TextUtils.isEmpty(phone)) {
            ToastUtils.showShort("请输入手机号");
            return;
        }
        if (!phone.startsWith("1") || phone.length() != 11) {
            ToastUtils.showShort("请输入正确的手机号");
            return;
        }
        //执行注册
        baseCallBackListener.onHandlerStart();
        createApiServices();
        Map<String, String> par = new HashMap<>();
        par.put("phone", phone);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.getVerificationCode(requestBody)
                .with(owner)
                .subscribe(new DefaultObserver<String>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onSuccess(String data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }

    /**
     * 根据渠道号获取商品信息，并且根据isGetSubscribe参数来决定是否获取订阅类商品
     *
     * @param owner
     * @param token
     * @param isGetSubscribe       是否获取订阅类商品
     * @param baseCallBackListener
     */
    public static void getGoodsList(LifecycleOwner owner, String token, boolean isGetSubscribe, boolean isGetHidden, final TokenErrorBackListener<GoodsData> baseCallBackListener) {
        if (TextUtils.isEmpty(token)) {
            ToastUtils.showShort("token为空！");
            return;
        }
        baseCallBackListener.onHandlerStart();
        createApiServices();
        Map<String, String> par = new HashMap<>();
        par.put("token", token);
        apiService.getGoodsList(par, getMarketChannel() + "", isGetSubscribe ? CONTAIN_SUBSCRIBE : NO_CONTAIN_SUBSCRIBE, PAGE, PAGE_SIZE, PUT_ON_STATUS, isGetHidden ? 1 : 0)
                .with(owner)
                .subscribe(new TokenObserver<GoodsData>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(GoodsData data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }

    /**
     * 获取次数商品
     * @param owner
     * @param token
     * @param channel
     * @param baseCallBackListener
     */
    public static void getTimesGoodsList(LifecycleOwner owner, String token, String channel, boolean isGetSubscribe, final TokenErrorBackListener<GoodsData> baseCallBackListener) {
        if (TextUtils.isEmpty(token)) {
            ToastUtils.showShort("token为空！");
            return;
        }
        baseCallBackListener.onHandlerStart();
        createApiServices();
        Map<String, String> par = new HashMap<>();
        par.put("token", token);
        apiService.getTimesGoodsList(par, channel, PUT_ON_STATUS)
                .with(owner)
                .subscribe(new TokenObserver<GoodsData>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(GoodsData data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }

    /**
     * 获取特惠商品
     *
     * @param owner
     * @param baseCallBackListener
     */
    public static void getSpecialGoodsList(LifecycleOwner owner, final TokenErrorBackListener<GoodsData> baseCallBackListener) {
        baseCallBackListener.onHandlerStart();
        createApiServices();
        apiService.getSpecialGoodsList(PAGE, PAGE_SIZE)
                .with(owner)
                .subscribe(new TokenObserver<GoodsData>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(GoodsData data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }


    public static void getWechatOrder(LifecycleOwner owner, String token, String channel, String goodId, final TokenErrorBackListener<WeChatPayInfoEntity> baseCallBackListener) {
        getWechatOrder(owner, token, channel, goodId, "1", baseCallBackListener);
    }

    public static void getWechatOrder(LifecycleOwner owner, String token, String channel, String goodId, String goodsType, final TokenErrorBackListener<WeChatPayInfoEntity> baseCallBackListener) {
        baseCallBackListener.onHandlerStart();
        createApiServices();
        Map<String, String> header = new HashMap<>();
        header.put("token", token);
        Map<String, String> par = new HashMap<>();
        par.put("channel", channel);
        par.put("market_channel", String.valueOf(getMarketChannel()));
        par.put("goods_id", goodId);
        par.put("goods_type", goodsType);//1普通订单（默认） 2次数订单
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.getWechatOrder(header, requestBody)
                .with(owner)
                .subscribe(new TokenObserver<WeChatPayInfoEntity>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(WeChatPayInfoEntity data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }

    public static void getH5Order(LifecycleOwner owner, String token, String channel, String goodId, final TokenErrorBackListener<H5PayInfoEntity> baseCallBackListener) {
        getH5Order(owner, token, channel, goodId, "1", baseCallBackListener);
    }

    public static void getH5Order(LifecycleOwner owner, String token, String channel, String goodId, String goodsType, final TokenErrorBackListener<H5PayInfoEntity> baseCallBackListener) {
        baseCallBackListener.onHandlerStart();
        createApiServices();
        Map<String, String> header = new HashMap<>();
        header.put("token", token);
        Map<String, String> par = new HashMap<>();
        par.put("channel", channel);
        par.put("market_channel", String.valueOf(getMarketChannel()));
        par.put("goods_id", goodId);
        par.put("goods_type", goodsType);//1普通订单（默认） 2次数订单
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.getH5Order(header, requestBody)
                .with(owner)
                .subscribe(new TokenObserver<H5PayInfoEntity>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(H5PayInfoEntity data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }

    public static int getMarketChannel() {
        if (SwitchConfig.isHuaWeiChannel()) {
            return 8;
        }
        if (SwitchConfig.isXiaoMiChannel()) {
            return 9;
        }
        if (SwitchConfig.isOppoChannel()) {
            return 10;
        }
        if (SwitchConfig.isVivoChannel()) {
            return 11;
        }
        if (SwitchConfig.isHonorChannel()) {
            return 16;
        }
        return 14;//默认传递应用宝的渠道值
    }

    //纠正订阅传递联运内容
    private static int getSubscribeMarketChannel() {
        if (SwitchConfig.isHuaWeiChannel()) {
            return 4;
        }
        if (SwitchConfig.isXiaoMiChannel()) {
            return 3;
        }
        if (SwitchConfig.isOppoChannel()) {
            return 5;
        }
        if (SwitchConfig.isVivoChannel()) {
            return 6;
        }
        return 2;//默认传递支付宝的渠道值
    }

    public static void getZfbOrder(LifecycleOwner owner, String token, String channel, String goodId, final TokenErrorBackListener<ZfbPayInfoEntity> baseCallBackListener) {
        getZfbOrder(owner, token, channel, goodId, "1", baseCallBackListener);
    }

    public static void getZfbOrder(LifecycleOwner owner, String token, String channel, String goodId, String goodsType, final TokenErrorBackListener<ZfbPayInfoEntity> baseCallBackListener) {
        baseCallBackListener.onHandlerStart();
        createApiServices();
        Map<String, String> header = new HashMap<>();
        header.put("token", token);
        Map<String, String> par = new HashMap<>();
        par.put("channel", channel);
        par.put("market_channel", String.valueOf(getMarketChannel()));
        par.put("goods_id", goodId);
        par.put("goods_type", goodsType);//1普通订单（默认） 2次数订单
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.getZfbOrder(header, requestBody)
                .with(owner)
                .subscribe(new TokenObserver<ZfbPayInfoEntity>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(ZfbPayInfoEntity data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }


    public static void getUserInfo(LifecycleOwner owner, String token, final TokenErrorBackListener<UserInfoEntity.UserInfoBean> baseCallBackListener) {
        baseCallBackListener.onHandlerStart();
        createApiServices();

        if (!TextUtils.isEmpty(token)) {
            Map<String, String> header = new HashMap<>();
            header.put("token", token);
            apiService.getUserInfo(header)
                    .with(owner)
                    .subscribe(new TokenObserver<UserInfoEntity.UserInfoBean>() {
                        @Override
                        public void onError(String errorMsg) {
                            baseCallBackListener.onFailed(errorMsg);
                        }

                        @Override
                        public void onTokenError(int code, String message) {
                            baseCallBackListener.tokenError(code, message);
                        }

                        @Override
                        public void onSuccess(UserInfoEntity.UserInfoBean data) {
                            baseCallBackListener.onSuccess(data);
                        }
                    });
            return;
        }

        if (UserInfoUtils.getInstance().isLogin()) {
            Map<String, String> header = new HashMap<>();
            header.put("token", UserInfoUtils.getInstance().getUserInfoEntity().getToken());
            apiService.getUserInfo(header)
                    .with(owner)
                    .subscribe(new TokenObserver<UserInfoEntity.UserInfoBean>() {
                        @Override
                        public void onError(String errorMsg) {
                            baseCallBackListener.onFailed(errorMsg);
                        }

                        @Override
                        public void onTokenError(int code, String message) {
                            baseCallBackListener.tokenError(code, message);
                        }

                        @Override
                        public void onSuccess(UserInfoEntity.UserInfoBean data) {
                            baseCallBackListener.onSuccess(data);
                        }
                    });
        } else {
            if (MmkvUtils.get(LOGIN_OUT, false)) {
                baseCallBackListener.onFailed("未登录");
                return;
            }
            RequestInfoModel.getVisitorBindUserToken(new BaseCallBackListener<String>() {
                @Override
                public void onSuccess(String data) {
                    if (TextUtils.isEmpty(data)) {
                        baseCallBackListener.onFailed("token为空");
                    } else {
                        Map<String, String> header = new HashMap<>();
                        header.put("token", data);
                        apiService.getUserInfo(header)
                                .subscribe(new TokenObserver<UserInfoEntity.UserInfoBean>() {
                                    @Override
                                    public void onError(String errorMsg) {
                                        baseCallBackListener.onFailed(errorMsg);
                                    }

                                    @Override
                                    public void onTokenError(int code, String message) {
                                        baseCallBackListener.tokenError(code, message);
                                    }

                                    @Override
                                    public void onSuccess(UserInfoEntity.UserInfoBean data) {
                                        baseCallBackListener.onSuccess(data);
                                    }
                                });
                    }
                }

                @Override
                public void onFailed(String error) {
                    baseCallBackListener.onFailed("token获取失败");
                }

                @Override
                public void onHandlerStart() {

                }
            });
        }
    }


    public static void getUserInfoNoLifecycle(TokenErrorBackListener<UserInfoEntity.UserInfoBean> baseCallBackListener) {
        baseCallBackListener.onHandlerStart();
        createApiServices();

        if (UserInfoUtils.getInstance().isLogin()) {
            Map<String, String> header = new HashMap<>();
            header.put("token", UserInfoUtils.getInstance().getUserInfoEntity().getToken());
            apiService.getUserInfo(header)
                    .subscribe(new TokenObserver<UserInfoEntity.UserInfoBean>() {
                        @Override
                        public void onError(String errorMsg) {
                            baseCallBackListener.onFailed(errorMsg);
                        }

                        @Override
                        public void onTokenError(int code, String message) {
                            baseCallBackListener.tokenError(code, message);
                        }

                        @Override
                        public void onSuccess(UserInfoEntity.UserInfoBean data) {
                            baseCallBackListener.onSuccess(data);
                        }
                    });
        } else {
            if (MmkvUtils.get(LOGIN_OUT, false)) {
                return;
            }
            RequestInfoModel.getVisitorBindUserToken(new BaseCallBackListener<String>() {
                @Override
                public void onSuccess(String data) {
                    if (TextUtils.isEmpty(data)) {
                        baseCallBackListener.onFailed("token为空");
                    } else {
                        Map<String, String> header = new HashMap<>();
                        header.put("token", data);
                        apiService.getUserInfo(header)
                                .subscribe(new TokenObserver<UserInfoEntity.UserInfoBean>() {
                                    @Override
                                    public void onError(String errorMsg) {
                                        baseCallBackListener.onFailed(errorMsg);
                                    }

                                    @Override
                                    public void onTokenError(int code, String message) {
                                        baseCallBackListener.tokenError(code, message);
                                    }

                                    @Override
                                    public void onSuccess(UserInfoEntity.UserInfoBean data) {
                                        baseCallBackListener.onSuccess(data);
                                    }
                                });
                    }
                }

                @Override
                public void onFailed(String error) {
                    baseCallBackListener.onFailed("token获取失败");
                }

                @Override
                public void onHandlerStart() {

                }
            });
        }
    }


    public static void activePhone(LifecycleOwner owner, String token, String phone, String code, final TokenErrorBackListener<UserInfoEntity.UserInfoBean> baseCallBackListener) {
        if (TextUtils.isEmpty(phone)) {
            ToastUtils.showShort("手机号不能为空！");
            return;
        }
        baseCallBackListener.onHandlerStart();
        createApiServices();
        Map<String, String> header = new HashMap<>();
        header.put("token", token);
        Map<String, String> par = new HashMap<>();
        par.put("phone", phone);
        par.put("code", code);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.activePhone(header, requestBody)
                .with(owner)
                .subscribe(new TokenObserver<UserInfoEntity.UserInfoBean>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(UserInfoEntity.UserInfoBean data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }

    public static void deleteUser(LifecycleOwner owner, String token, int userId, String phone, String code, final BaseCallBackListener<String> baseCallBackListener) {
        if (TextUtils.isEmpty(token)) {
            ToastUtils.showShort("token为空！");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            ToastUtils.showShort("请输入手机号");
            return;
        }
        if (!phone.startsWith("1") || phone.length() != 11) {
            ToastUtils.showShort("请输入正确的手机号");
            return;
        }
        if (TextUtils.isEmpty(code)) {
            ToastUtils.showShort("请输入验证码");
            return;
        }
        baseCallBackListener.onHandlerStart();
        createApiServices();
        apiService.deleteRegisterUser(userId, token, phone, "", code)
                .with(owner)
                .subscribe(new DefaultObserver<String>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onSuccess(String data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }


    /**
     * 第三方微信登录
     *
     * @param unionId
     * @param accessToken
     * @param baseCallBackListener
     */
    public static void thirdWechatLogin(LifecycleOwner owner, String unionId, String accessToken, final BaseCallBackListener<UserInfoEntity> baseCallBackListener) {
        //执行登录
        baseCallBackListener.onHandlerStart();
        createApiServices();
        //执行登录
        Map<String, String> par = new HashMap<>();
        par.put("type", "4");
        par.put("third_type", "1");
        par.put("account", unionId);
        par.put("third_token", accessToken);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.thirdLogin(requestBody)
                .with(owner)
                .subscribe(new DefaultObserver<UserInfoEntity>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onSuccess(UserInfoEntity data) {
                        UserInfoUtils.getInstance().setUserInfoEntity(data);
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }

    /**
     * 检测账号是否存在
     *
     * @param baseCallBackListener
     */
    public static void checkAccount(LifecycleOwner owner, String account, final BaseCallBackListener<Boolean> baseCallBackListener) {
        if (TextUtils.isEmpty(account)) {
            ToastUtils.showShort("请输入手机号");
            return;
        }
        if (!account.startsWith("1") || account.length() != 11) {
            ToastUtils.showShort("请输入正确的手机号");
            return;
        }
        //执行登录
        baseCallBackListener.onHandlerStart();
        createApiServices();
        //执行登录
        Map<String, String> par = new HashMap<>();
        par.put("account", account);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.checkAccount(requestBody)
                .with(owner)
                .subscribe(new DefaultObserver<Boolean>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onSuccess(Boolean data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }

    /**
     * 获取支付宝订阅掉起相关参数
     *
     * @param owner
     * @param token                用户登录后的 token
     * @param goodsId              商品的id
     * @param baseCallBackListener
     */
    public static void getZfbSubscribeVipParams(LifecycleOwner owner, String token, String goodsId, final TokenErrorBackListener<ZfbSubscribeVipEntity> baseCallBackListener) {
        if (TextUtils.isEmpty(token)) {
            ToastUtils.showShort("Token无效！");
            return;
        }
        if (TextUtils.isEmpty(goodsId)) {
            ToastUtils.showShort("商品id不能为空！");
            return;
        }
        //执行登录
        baseCallBackListener.onHandlerStart();
        createApiServices();
        //执行登录
        Map<String, String> par = new HashMap<>();
        par.put("channel", "2");
        par.put("market_channel", String.valueOf(getMarketChannel()));
        par.put("goods_id", goodsId);
        par.put("app_version", AppUtils.getAppVersionName() + "");
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.preSubscribeOrder(token, requestBody)
                .with(owner)
                .subscribe(new TokenObserver<ZfbSubscribeVipEntity>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(ZfbSubscribeVipEntity data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }


    /**
     * 获取支付宝订阅的状态
     *
     * @param owner
     * @param baseCallBackListener
     */
    public static void checkZfbSubscribeSignStatus(LifecycleOwner owner, String token, final TokenErrorBackListener<SignStatusEntity> baseCallBackListener) {
        if (TextUtils.isEmpty(token)) {
            ToastUtils.showShort("Token无效！");
            return;
        }
        //执行登录
        baseCallBackListener.onHandlerStart();
        createApiServices();
        apiService.checkSubscribeSignStatus(token, "2")
                .with(owner)
                .subscribe(new TokenObserver<SignStatusEntity>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(SignStatusEntity data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }


    public static void oneKeyLogin(LifecycleOwner owner, String accessToken, final BaseCallBackListener<UserInfoEntity> baseCallBackListener) {
        if (TextUtils.isEmpty(accessToken)) {
            ToastUtils.showShort("accessToken为空，登录失败！");
            return;
        }
        //执行登录
        baseCallBackListener.onHandlerStart();
        createApiServices();
        //执行登录
        Map<String, String> par = new HashMap<>();
        par.put("type", "5");
        par.put("access_token", accessToken);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.login(requestBody)
                .with(owner)
                .subscribe(new DefaultObserver<UserInfoEntity>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onSuccess(UserInfoEntity data) {
                        UserInfoUtils.getInstance().setUserInfoEntity(data);
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }


    /**
     * 解绑第三方账户  必须得是第三方账户绑定了手机后才能解绑 ，ui界面上处理如果第三方登录的账号没有绑定手机，
     * 则就不显示解绑的按钮
     *
     * @param owner
     * @param token
     * @param baseCallBackListener
     */
    public static void unbindThirdAccount(LifecycleOwner owner, String token, final TokenErrorBackListener<String> baseCallBackListener) {
        if (TextUtils.isEmpty(token)) {
            ToastUtils.showShort("Token无效！");
            return;
        }
        //执行登录
        baseCallBackListener.onHandlerStart();
        createApiServices();
        apiService.unbindThirdAccount(token)
                .with(owner)
                .subscribe(new TokenObserver<String>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(String data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }


    /**
     * 第三方账号注销账号 主要是微信
     *
     * @param owner
     * @param token
     * @param baseCallBackListener
     */
    public static void logoutWxAccount(LifecycleOwner owner, String wxUid, String wxToken, String token, final TokenErrorBackListener<String> baseCallBackListener) {
        if (TextUtils.isEmpty(token)) {
            ToastUtils.showShort("Token无效！");
            return;
        }
        baseCallBackListener.onHandlerStart();
        createApiServices();
        apiService.logoutThirdAccount(token, "1", wxUid, wxToken)
                .with(owner)
                .subscribe(new TokenObserver<String>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(String data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }


    /**
     * 第三方账号绑定手机的处理
     *
     * @param owner
     * @param token
     * @param phone
     * @param code
     * @param baseCallBackListener
     */
    public static void bindPhone(LifecycleOwner owner, String token, String phone, String code, String password, final TokenErrorBackListener<UserInfoEntity.UserInfoBean.VipInfoBean> baseCallBackListener) {
        if (TextUtils.isEmpty(phone)) {
            ToastUtils.showShort("手机号不能为空！");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            ToastUtils.showShort("请输入密码");
            return;
        }
        if (password.length() < 6) {
            ToastUtils.showShort("密码必须大于6位");
            return;
        }
        baseCallBackListener.onHandlerStart();
        createApiServices();
        Map<String, String> header = new HashMap<>();
        header.put("token", token);
        Map<String, String> par = new HashMap<>();
        par.put("phone", phone);
        par.put("code", code);
        par.put("password", password);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), GsonUtils.toJson(par));
        apiService.thirdBindPhone(header, requestBody)
                .with(owner)
                .subscribe(new TokenObserver<UserInfoEntity.UserInfoBean.VipInfoBean>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(UserInfoEntity.UserInfoBean.VipInfoBean data) {
                        LogUtils.d("当前手机号绑定成功-------》");
                        LogUtils.json(data);
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }

    /**
     * 获取订单支付的状态
     *
     * @param owner
     * @param baseCallBackListener
     */
    public static void checkOrderPayStatus(LifecycleOwner owner, String token, String orderId, final TokenErrorBackListener<SignStatusEntity> baseCallBackListener) {
        if (TextUtils.isEmpty(token)) {
            ToastUtils.showShort("Token无效！");
            return;
        }
        //执行登录
        createApiServices();
        apiService.checkOrderPayStatus(token, orderId)
                .with(owner)
                .subscribe(new TokenObserver<SignStatusEntity>() {
                    @Override
                    public void onError(String errorMsg) {
                        baseCallBackListener.onFailed(errorMsg);
                    }

                    @Override
                    public void onTokenError(int code, String message) {
                        baseCallBackListener.tokenError(code, message);
                    }

                    @Override
                    public void onSuccess(SignStatusEntity data) {
                        baseCallBackListener.onSuccess(data);
                    }
                });
    }
}
