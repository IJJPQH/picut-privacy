package com.shineyie.android.statistic;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;

import com.google.gson.Gson;
import com.shineyie.android.base.ReqResult;
import com.shineyie.android.base.ServerResult;
import com.shineyie.android.base.constant.MarcketChannel;
import com.shineyie.android.base.constant.ServerErrCode;
import com.shineyie.android.base.http.BaseReqCallback;
import com.shineyie.android.base.sign.SignUtil;
import com.shineyie.android.base.util.AppUtil;
import com.shineyie.android.base.util.BuildConfig;
import com.shineyie.android.base.util.LogUtil;
import com.shineyie.android.base.util.Md5Util;
import com.shineyie.android.base.util.StringUtil;
import com.shineyie.android.buchang.Bean;
import com.shineyie.android.buchang.BeanDao;
import com.shineyie.android.buchang.DBHelper;
import com.shineyie.android.statistic.entity.ComParam;
import com.shineyie.android.statistic.entity.EnterPayPageParam;
import com.shineyie.android.statistic.entity.EnterSignUpParam;
import com.shineyie.android.statistic.entity.GetAppDetailParam;
import com.shineyie.android.statistic.entity.GetAppDetailRet;
import com.shineyie.android.statistic.entity.PayParam;
import com.shineyie.android.statistic.entity.SignUpSuccessParam;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.util.List;


public class StatisticManager {

    private static final String TAG = StatisticManager.class.getSimpleName();

    //测试环境地址
    private static final String DEBUG_BASE_URL = "http://test-app-statistics.54yks.cn";
    //生产环境地址
    private static final String RELEASE_BASE_URL = "http://android-app-statistics.54yks.cn";

    private static StatisticManager instance;
    private Context mContext;
    private String mBaseStatisticUrl;
    private String mGetAppDetailUrl;
    private StatisticHttpHelper mHttpHelper;
    private StatisticPrefHelper mPrefHelper;
    private String mAppId;
    private String mAccessKey;
    private String mSecretKey;
    private int mMarcketChannel;

    private StatisticManager(Context context, MarcketChannel channel, Boolean isDebug) {
        DBHelper dbHelper = DBHelper.create(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.close();
        mContext = context;
        mAppId = context.getPackageName();
        mMarcketChannel = channel.getValue();
        boolean debug = true;
        if (isDebug != null) {
            debug = isDebug;
        } else {
            debug = isDebug(context);
        }
        if (debug) {
            mBaseStatisticUrl = DEBUG_BASE_URL;
            mGetAppDetailUrl = DEBUG_BASE_URL;
        } else {
            mBaseStatisticUrl = RELEASE_BASE_URL;
            mGetAppDetailUrl = RELEASE_BASE_URL;
        }
        mBaseStatisticUrl += "/api/v1/appStatistics/";
        mGetAppDetailUrl += "/api/v1/appInfo/appId/" + mAppId;
        StatisticHttpHelper.init(context, mBaseStatisticUrl);
        mHttpHelper = StatisticHttpHelper.getInstance();
        mPrefHelper = StatisticPrefHelper.getInstance(context);

        init();
    }

    public synchronized static void init(Context context, @NotNull MarcketChannel channel, Boolean isDebug) {
        if (channel == null) {
            throw new IllegalArgumentException("StatisticManager: the MarcketChannel param cannot be null.");
        }
        if (instance == null) {
            instance = new StatisticManager(context, channel, isDebug);
        }
    }

    public static StatisticManager getInstance() {
        if (instance == null) {
            throw new RuntimeException("StatisticManager : you have to call init method first.");
        }
        return instance;
    }

    private void init() {
        mAccessKey = mPrefHelper.getAccessKey();
        mSecretKey = mPrefHelper.getSecretKey();
        LogUtil.i(TAG, "init : mAccessKey = " + mAccessKey + ", mSecretKey = " + mSecretKey);
        if (!checkAccessSecretKey()) {
            getAppDetail(new IGetAppDetailCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        firstOpenApp();
                        openApp();
                    }
                }
            });
        } else {
            firstOpenApp();
            openApp();
        }

        doBuchang();
    }

    private void doBuchang() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                DBHelper dbHelper = DBHelper.create(mContext);
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                BeanDao dao = new BeanDao(db);
                List<Bean> beans = dao.queryAll();
                for (int i = 0; i < beans.size(); i++) {
                    Bean bean = beans.get(i);
                    dao.delete(bean);
                    if (BuildConfig.DEBUG) {
                        Log.d("统计模块", "删除了 = " + bean.toString());
                    }
                }
                db.close();
                for (int i = 0; i < beans.size(); i++) {
                    Bean bean = beans.get(i);
                    switch (bean.type) {
                        case DBHelper.TYPE_ENTER_PAY_PAGE:
                            enterPayPage(bean.msg_1);
                            break;
                        case DBHelper.TYPE_ENTER_SIGNUP:
                            enterSignup(bean.msg_1);
                            break;
                        case DBHelper.TYPE_FIRST_OPEN_APP:
                            doFirstOpenApp();
                            break;
                        case DBHelper.TYPE_OPEN_APP:
                            openApp();
                            break;
                        case DBHelper.TYPE_PAY_CANCEL:
                            payCancel(bean.msg_1, bean.msg_2);
                            break;
                        case DBHelper.TYPE_PAY_CLICK:
                            payClick(bean.msg_1, bean.msg_2);
                            break;
                        case DBHelper.TYPE_PAY_SUCCESS:
                            paySuccess(bean.msg_1, bean.msg_2);
                            break;
                        case DBHelper.TYPE_SIGNUP_SUCCESS:
                            signUpSuccess();
                            break;
                    }
                }
            }
        }).start();
    }

    private boolean isDebug(Context context) {
        String appBuildConfigName = context.getPackageName() + ".BuildConfig";
        //LogUtil.i(TAG, "isDebug：appBuildConfigName= " + appBuildConfigName);
        try {
            Class<?> classObj = Class.forName(appBuildConfigName);
            Field fieldDebug = classObj.getDeclaredField("DEBUG");
            if (fieldDebug != null) {
                fieldDebug.setAccessible(true);
                boolean isDebug = fieldDebug.getBoolean(classObj);
                LogUtil.i(TAG, "isDebug : isDebug = " + isDebug);
                return isDebug;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    private boolean checkAccessSecretKey() {
        if (TextUtils.isEmpty(mAccessKey) || TextUtils.isEmpty(mSecretKey)) {
            return false;
        }
        return true;
    }

    private void setComParamValue(ComParam comParam, String accessKey) {
        if (comParam == null) {
            return;
        }
        //app_id
        comParam.setApp_id(mAppId);
        //app_version
        comParam.setApp_version(AppUtil.getAppVersionName(mContext));
        //device_id
        comParam.setDevice_id(AppUtil.getDeviceId(mContext));
        //system_version
        comParam.setSystem_version(Build.VERSION.RELEASE);
        //phone_model
        comParam.setPhone_model(Build.MODEL);
        //producer
        comParam.setProducer(Build.MANUFACTURER);
        //access_key
        comParam.setAccess_key(accessKey);
        //marcket channel
        comParam.setMarket_channel(mMarcketChannel);
        //timestamp
        comParam.setTimestamp(System.currentTimeMillis());
        //nonce
        comParam.setNonce(StringUtil.getRandomString(16));
    }

    private ComParam createComParam(String accessKey, String secretKey) {
        ComParam comParam = new ComParam();
        setComParamValue(comParam, accessKey);
        //sign
        String sign = SignUtil.sign(comParam, secretKey);
        comParam.setSign(sign);
        return comParam;
    }

    private GetAppDetailParam createGetAppDetailParam() {
        GetAppDetailParam param = new GetAppDetailParam();
        param.setApp_id(mAppId);
        param.setApp_name(AppUtil.getAppName(mContext));
        param.setTimestamp(System.currentTimeMillis());
        String nonce = StringUtil.getRandomString(16);
        param.setNonce(nonce);
        String secretKey = mAppId + nonce;
        try {
            secretKey = Md5Util.getMd5OfBytes(secretKey.getBytes("utf-8")).toUpperCase();
        } catch (Exception e) {
            e.printStackTrace();
        }
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

    private EnterPayPageParam createEnterPayPageParam(String source) {
        EnterPayPageParam param = new EnterPayPageParam();
        setComParamValue(param, mAccessKey);
        param.setSource(source);
        String sign = SignUtil.sign(param, mSecretKey);
        param.setSign(sign);
        return param;
    }

    private PayParam createPayParam(String goodName, String goodPrice) {
        PayParam param = new PayParam();
        setComParamValue(param, mAccessKey);
        param.setGoods_name(goodName);
        param.setGoods_price(goodPrice);
        String sign = SignUtil.sign(param, mSecretKey);
        param.setSign(sign);
        return param;
    }

    private EnterSignUpParam createEnterSignUpParam(String source) {
        EnterSignUpParam param = new EnterSignUpParam();
        setComParamValue(param, mAccessKey);
        param.setSource(source);
        String sign = SignUtil.sign(param, mSecretKey);
        param.setSign(sign);
        return param;
    }

    private SignUpSuccessParam createSignUpSuccessParam() {
        SignUpSuccessParam param = new SignUpSuccessParam();
        setComParamValue(param, mAccessKey);
        String sign = SignUtil.sign(param, mSecretKey);
        param.setSign(sign);
        return param;
    }

    /**
     * 获取app detail
     */
    private void getAppDetail(final IGetAppDetailCallback callback) {
        GetAppDetailParam param = createGetAppDetailParam();
        mHttpHelper.getAppDetail(mGetAppDetailUrl, param, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult reqResult) {
                if (!success) {
                    if (callback != null) {
                        callback.onResult(false);
                    }
                    return;
                }
                ServerResult serverResult = reqResult.getServerResult();
                if (serverResult == null) {
                    if (callback != null) {
                        callback.onResult(false);
                    }
                    LogUtil.i(TAG, "getAppDetail : 服务器返回结果出错");
                    return;
                }
                boolean getKey = false;
                int code = serverResult.getCode();
                if (code == ServerErrCode.SUCCESS) {
                    try {
                        Gson gson = new Gson();
                        GetAppDetailRet appDetailRet = gson.fromJson(gson.toJson(serverResult.getData()), GetAppDetailRet.class);
                        if (appDetailRet != null) {
                            mAccessKey = appDetailRet.getAccess_key();
                            mSecretKey = appDetailRet.getSecret_key();
                            mPrefHelper.saveAccessKey(mAccessKey);
                            mPrefHelper.saveSecretKey(mSecretKey);
                            getKey = true;
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                LogUtil.i(TAG, "getAppDetail : " + serverResult.getMsg());
                if (callback != null) {
                    callback.onResult(getKey);
                }
            }
        });
    }

    /**
     * 统计下载量接口(将第一次打开app视为新下载app用户有缺陷)
     */
    private void firstOpenApp() {
        boolean isFirstOpenApp = mPrefHelper.firstOpenApp();
        if (isFirstOpenApp) {
            mPrefHelper.setFirstOpenApp(false);
            doFirstOpenApp();
        }
    }

    private void doFirstOpenApp() {
        ComParam comParam = createComParam(mAccessKey, mSecretKey);
        mHttpHelper.firstOpenApp(comParam, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult reqResult) {
                if (!success || reqResult.getServerResult() == null || reqResult.getServerResult().getCode() != ServerErrCode.SUCCESS) {
                    Bean bean = new Bean();
                    bean.type = DBHelper.TYPE_FIRST_OPEN_APP;
                    DBHelper dbHelper = DBHelper.create(mContext);
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    BeanDao dao = new BeanDao(db);
                    dao.insert(bean);
                    db.close();
                }
                if (!success) {
                    return;
                }
                ServerResult serverResult = reqResult.getServerResult();
                if (serverResult != null) {
//                    int code = serverResult.getCode();
//                    if (code == ServerErrCode.SUCCESS) {
//                        mPrefHelper.setFirstOpenApp(false);
//                    }
                    LogUtil.i(TAG, "firstOpenApp : " + serverResult.getMsg());
                } else {
                    LogUtil.i(TAG, "firstOpenApp : 服务器返回结果出错");
                }


            }
        });
    }

    /**
     * 统计APP打开量接口
     */
    private void openApp() {
        ComParam comParam = createComParam(mAccessKey, mSecretKey);
        mHttpHelper.openApp(comParam, new BaseReqCallback<ReqResult>() {
            @Override
            public void onResult(boolean success, ReqResult reqResult) {
                handleResult("openApp", success, reqResult);
                if (!success || reqResult.getServerResult() == null || reqResult.getServerResult().getCode() != ServerErrCode.SUCCESS) {
                    Bean bean = new Bean();
                    bean.type = DBHelper.TYPE_OPEN_APP;
                    DBHelper dbHelper = DBHelper.create(mContext);
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    BeanDao dao = new BeanDao(db);
                    dao.insert(bean);
                    db.close();
                }
            }
        });
    }

    /**
     * 进入支付页统计接口
     *
     * @param source
     */
    public void enterPayPage(final String source) {
        if (checkAccessSecretKey()) {
            EnterPayPageParam param = createEnterPayPageParam(source);
            mHttpHelper.enterPayPage(param, new BaseReqCallback<ReqResult>() {
                @Override
                public void onResult(boolean success, ReqResult reqResult) {
                    handleResult("enterPayPage", success, reqResult);
                    if (!success || reqResult.getServerResult() == null || reqResult.getServerResult().getCode() != ServerErrCode.SUCCESS) {
                        Bean bean = new Bean();
                        bean.type = DBHelper.TYPE_ENTER_PAY_PAGE;
                        bean.msg_1 = source;
                        DBHelper dbHelper = DBHelper.create(mContext);
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        BeanDao dao = new BeanDao(db);
                        dao.insert(bean);
                        db.close();
                        if (BuildConfig.DEBUG) {
                            Log.d("统计模块", "插入了 = " + bean.toString());
                        }
                    }
                }
            });
        } else {
            getAppDetail(new IGetAppDetailCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        enterPayPage(source);
                    }
                }
            });
        }
    }

    /**
     * 支付按钮点击量统计接口
     *
     * @param goodName
     * @param goodPrice
     */
    public void payClick(final String goodName, final String goodPrice) {
        if (checkAccessSecretKey()) {
            PayParam param = createPayParam(goodName, goodPrice);
            mHttpHelper.payClick(param, new BaseReqCallback<ReqResult>() {
                @Override
                public void onResult(boolean success, ReqResult reqResult) {
                    handleResult("payClick", success, reqResult);
                    if (!success || reqResult.getServerResult() == null || reqResult.getServerResult().getCode() != ServerErrCode.SUCCESS) {
                        Bean bean = new Bean();
                        bean.type = DBHelper.TYPE_PAY_CLICK;
                        bean.msg_1 = goodName;
                        bean.msg_2 = goodPrice;
                        DBHelper dbHelper = DBHelper.create(mContext);
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        BeanDao dao = new BeanDao(db);
                        dao.insert(bean);
                        db.close();
                    }
                }
            });
        } else {
            getAppDetail(new IGetAppDetailCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        payClick(goodName, goodPrice);
                    }
                }
            });
        }
    }

    /**
     * 支付成功统计接口
     *
     * @param goodName
     * @param goodPrice
     */
    public void paySuccess(final String goodName, final String goodPrice) {
        if (checkAccessSecretKey()) {
            PayParam param = createPayParam(goodName, goodPrice);
            mHttpHelper.paySuccess(param, new BaseReqCallback<ReqResult>() {
                @Override
                public void onResult(boolean success, ReqResult reqResult) {
                    handleResult("paySuccess", success, reqResult);
                    if (!success || reqResult.getServerResult() == null || reqResult.getServerResult().getCode() != ServerErrCode.SUCCESS) {
                        Bean bean = new Bean();
                        bean.type = DBHelper.TYPE_PAY_SUCCESS;
                        bean.msg_1 = goodName;
                        bean.msg_2 = goodPrice;
                        DBHelper dbHelper = DBHelper.create(mContext);
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        BeanDao dao = new BeanDao(db);
                        dao.insert(bean);
                        db.close();
                    }
                }
            });
        } else {
            getAppDetail(new IGetAppDetailCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        paySuccess(goodName, goodPrice);
                    }
                }
            });
        }
    }

    /**
     * 取消支付统计接口
     *
     * @param goodName
     * @param goodPrice
     */
    public void payCancel(final String goodName, final String goodPrice) {
        if (checkAccessSecretKey()) {
            PayParam param = createPayParam(goodName, goodPrice);
            mHttpHelper.payCancel(param, new BaseReqCallback<ReqResult>() {
                @Override
                public void onResult(boolean success, ReqResult reqResult) {
                    handleResult("payCancel", success, reqResult);
                    if (!success || reqResult.getServerResult() == null || reqResult.getServerResult().getCode() != ServerErrCode.SUCCESS) {
                        Bean bean = new Bean();
                        bean.type = DBHelper.TYPE_PAY_CANCEL;
                        bean.msg_1 = goodName;
                        bean.msg_2 = goodPrice;
                        DBHelper dbHelper = DBHelper.create(mContext);
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        BeanDao dao = new BeanDao(db);
                        dao.insert(bean);
                        db.close();
                    }
                }
            });
        } else {
            getAppDetail(new IGetAppDetailCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        payCancel(goodName, goodPrice);
                    }
                }
            });
        }
    }

    /**
     * 进入注册页统计接口
     *
     * @param source 进入注册页来源
     */
    public void enterSignup(final String source) {
        if (checkAccessSecretKey()) {
            EnterSignUpParam param = createEnterSignUpParam(source);
            mHttpHelper.enterSignup(param, new BaseReqCallback<ReqResult>() {
                @Override
                public void onResult(boolean success, ReqResult reqResult) {
                    handleResult("enterSignup", success, reqResult);
                    if (!success || reqResult.getServerResult() == null || reqResult.getServerResult().getCode() != ServerErrCode.SUCCESS) {
                        Bean bean = new Bean();
                        bean.type = DBHelper.TYPE_ENTER_SIGNUP;
                        bean.msg_1 = source;
                        DBHelper dbHelper = DBHelper.create(mContext);
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        BeanDao dao = new BeanDao(db);
                        dao.insert(bean);
                        db.close();
                    }
                }
            });
        } else {
            getAppDetail(new IGetAppDetailCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        enterSignup(source);
                    }
                }
            });
        }
    }

    /**
     * 注册成功统计接口
     */
    public void signUpSuccess() {
        if (checkAccessSecretKey()) {
            SignUpSuccessParam param = createSignUpSuccessParam();
            mHttpHelper.signUpSuccess(param, new BaseReqCallback<ReqResult>() {
                @Override
                public void onResult(boolean success, ReqResult reqResult) {
                    handleResult("signUpSuccess", success, reqResult);
                    if (!success || reqResult.getServerResult() == null || reqResult.getServerResult().getCode() != ServerErrCode.SUCCESS) {
                        Bean bean = new Bean();
                        bean.type = DBHelper.TYPE_SIGNUP_SUCCESS;
                        DBHelper dbHelper = DBHelper.create(mContext);
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        BeanDao dao = new BeanDao(db);
                        dao.insert(bean);
                        db.close();
                    }
                }
            });
        } else {
            getAppDetail(new IGetAppDetailCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        signUpSuccess();
                    }
                }
            });
        }
    }

    private void handleResult(String methodName, boolean success, ReqResult reqResult) {
        if (!success) {
            return;
        }
        ServerResult serverResult = reqResult.getServerResult();
        if (serverResult != null) {
            LogUtil.i(TAG, methodName + " : " + serverResult.getMsg());
        } else {
            LogUtil.i(TAG, methodName + " : 服务器返回结果出错");
        }
    }

    /**
     * 获取APP详情回调接口
     */
    private interface IGetAppDetailCallback {

        void onResult(boolean success);

    }

}
