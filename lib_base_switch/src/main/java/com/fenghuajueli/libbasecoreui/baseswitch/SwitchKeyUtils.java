package com.fenghuajueli.libbasecoreui.baseswitch;

import android.text.TextUtils;

import androidx.annotation.IntRange;
import androidx.annotation.NonNull;

import com.blankj.utilcode.util.GsonUtils;
import com.blankj.utilcode.util.LogUtils;
import com.fenghuajueli.libbasecoreui.baseswitch.data.AdConfigEntity;
import com.fenghuajueli.libbasecoreui.baseswitch.data.ChannelUploadEntity;
import com.fenghuajueli.libbasecoreui.baseswitch.data.CustomDataEntity;
import com.fenghuajueli.libbasecoreui.baseswitch.data.IncentiveModeConfigEntity;
import com.fenghuajueli.libbasecoreui.baseswitch.data.OtherConfigEntity;
import com.fenghuajueli.libbasecoreui.baseswitch.data.PayAndMultiFunEntity;
import com.fenghuajueli.libbasecoreui.baseswitch.data.SwitchKeyEntity;
import com.fenghuajueli.libbasecoreui.baseswitch.data.VipTemplateEntity;
import com.fenghuajueli.libbasecoreui.baseswitch.datav4.SwitchKeyV4Ad;
import com.fenghuajueli.libbasecoreui.baseswitch.datav4.SwitchKeyV4Entity;
import com.fenghuajueli.libbasecoreui.baseswitch.datav4.SwitchKeyV4Mode;
import com.fenghuajueli.libbasecoreui.baseswitch.datav4.TopOnV4Entity;
import com.fenghuajueli.libbasecoreui.baseswitch.datav4.TopOnV4Key;
import com.fenghuajueli.libbasecoreui.constants.AppConfigInfo;
import com.fenghuajueli.libbasecoreui.constants.PrivacyConstantsUtils;
import com.fenghuajueli.libbasecoreui.constants.SwitchConfig;
import com.fenghuajueli.libbasecoreui.constants.SwitchKeyConstants;
import com.fenghuajueli.libbasecoreui.data.entity.ad.AdModeConfig;
import com.fenghuajueli.libbasecoreui.data.entity.ad.AdSwitchConfigs;
import com.fenghuajueli.libbasecoreui.data.entity.ad.AdTypeConfig;
import com.fenghuajueli.libbasecoreui.data.entity.ad.AdvancedAdListEntity;
import com.fenghuajueli.libbasecoreui.listener.BaseCallBackListener;
import com.fenghuajueli.libbasecoreui.utils.MmkvUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SwitchKeyUtils {

    private static String TAG = "SwitchKeyUtils-Ex";

    /**
     * 当前app是否需要强制升级使用，true标识需要，弹窗提醒升级 不可取消对话框，因为这个开关是实时性的，不要做存储，未获取到就不提醒升级
     */
    private static boolean isAppUpdate = false;

    /**
     * 显示隐藏功能开关，由运营决定哪些功能需要做隐藏判断
     * true:显示
     * false:隐藏
     */
    private static boolean showFunction = true;
    /**
     * 高级广告配置
     */
    private static AdvancedAdListEntity.AdvancedAd advancedAd;

    /**
     * 广告显示控制信息
     */
    private static AdvancedAdListEntity.ShowModeConfig showModeConfig;


    private static final String KEY_V3_SWITCH_CONFIG = "key_v3_switch_config";
    /**
     * 停止运营
     */
    private static boolean ceaseOperations = false;

    /**
     * 获取v3广告模式参数
     *
     * @param versionCode
     * @param timestamp
     * @param nonce
     * @param appId
     * @param channel
     * @param onBaseClick
     */
    public static void getV3SwitchKey(int versionCode,
                                      Long timestamp,
                                      String nonce,
                                      String appId,
                                      String channel,
                                      BaseCallBackListener<String> onBaseClick) {
        SwitchRequest.getV3AdSwitch(versionCode, timestamp, nonce, appId, channel, new BaseCallBackListener<String>() {
            @Override
            public void onSuccess(String data) {
                try {
                    JsonParser jsonParser = new JsonParser();
                    JsonObject jsonObject = jsonParser.parse(data).getAsJsonObject();
                    JsonArray jsonArray = jsonObject.get("data").getAsJsonArray();
                    LogUtils.json("获取到的开关值》》" + jsonArray.toString());
                    List<SwitchKeyEntity> switchKeyEntityList = GsonUtils.getGson().fromJson(jsonArray, GsonUtils.getListType(SwitchKeyEntity.class));
                    SwitchKeyEntity switchKeyEntity = null;
                    if (switchKeyEntityList != null && switchKeyEntityList.size() > 0) {
                        for (SwitchKeyEntity entity : switchKeyEntityList) {
                            if (entity.getKey().equals("ADLISTSWITCH")) {
                                switchKeyEntity = entity;
                            } else if (entity.getKey().equals("topon")) {
                                String topOnAppKey = SwitchRequest.decryptECB(entity.getVal());
                                SwitchKeyV3Helper.saveToponAppkey(topOnAppKey);
                            }
                        }
                    }
                    SwitchKeyV3Helper.saveAdSwitch(false);//设置广告开关。如果打包后台中外部或者模式中都没有配置则为关
                    if (switchKeyEntity == null) {
                        if (onBaseClick != null) {
                            onBaseClick.onFailed("v3广告模式参数 switchKeyEntity is null");
                        }
                        return;
                    }

                    String dataVal = switchKeyEntity.getVal();

                    //缓存参数
                    MmkvUtils.save(KEY_V3_SWITCH_CONFIG, dataVal);

                    //解析参数
                    AdSwitchConfigs bigConfig = GsonUtils.getGson().fromJson(dataVal, AdSwitchConfigs.class);

                    //获取模式参数和广告id参数
                    List<AdTypeConfig> adTypeConfigs = bigConfig.getList();
                    if (adTypeConfigs != null && adTypeConfigs.size() > 0) {
                        for (AdTypeConfig config : adTypeConfigs) {
                            if (config.getType() == bigConfig.getType()) {
                                SwitchKeyV3Helper.adTypeConfig = config;
                                break;
                            }
                        }
                        SwitchKeyV3Helper.saveAdSwitch(true);//设置广告开关
                    }
                    List<AdModeConfig> adModeConfigs = bigConfig.getMode();
                    if (adModeConfigs != null && adModeConfigs.size() > 0) {
                        for (AdModeConfig config : adModeConfigs) {
                            if (config.getType() == bigConfig.getMode_type()) {
                                SwitchKeyV3Helper.adModeConfig = config;
                                break;
                            }
                        }
                        SwitchKeyV3Helper.saveAdSwitch(true);//设置广告开关
                    }
                    if (onBaseClick != null) {
                        onBaseClick.onSuccess(data);
                    }
                    //以下是日志信息打印
                    LogUtils.i(TAG, "打印v3广告配置参数信息=======》》》》》》》");
                    LogUtils.i(TAG, "广告开关：" + SwitchKeyV3Helper.getAdSwitch());
                    String adtypeStr = "undefine";
                    String admodeStr = "undefine";
                    if (SwitchKeyV3Helper.adTypeConfig == null) {
                        LogUtils.i(TAG, "广告类型为空");
                    } else {
                        int adtype = SwitchKeyV3Helper.adTypeConfig.getType();
                        if (adtype == 0) {
                            adtypeStr = "穿山甲";
                        } else if (adtype == 1) {
                            adtypeStr = "Gromore";
                        } else if (adtype == 2) {
                            adtypeStr = "快手";
                        } else if (adtype == 3) {
                            adtypeStr = "广点通";
                        } else if (adtype == 4) {
                            adtypeStr = "极光";
                        } else if (adtype == 5) {
                            adtypeStr = "TopOn";
                        } else {
                            adtypeStr = "未定义广告类型";
                        }
                    }
                    if (SwitchKeyV3Helper.adModeConfig == null) {
                        LogUtils.i(TAG, "广告模式为空");
                    } else {
                        int admode = SwitchKeyV3Helper.adModeConfig.getType();
                        if (admode == 0) {
                            admodeStr = "安全模式";
                        } else if (admode == 1) {
                            admodeStr = "常规模式";
                        } else if (admode == 2) {
                            admodeStr = "暴击模式";
                        } else {
                            admodeStr = "未定义广告模式";
                        }
                    }
                    LogUtils.i(TAG, "广告类型=" + adtypeStr + ", 广告模式=" + admodeStr);
                    LogUtils.i(TAG, "打印v3广告配置参数信息=======》》》》》》》结束");
                } catch (RuntimeException e) {
                    if (onBaseClick != null) {
                        onBaseClick.onFailed(e.toString());
                    }
                    SwitchKeyV3Helper.initDefaultSwitchKey();
                }
            }

            @Override
            public void onFailed(String error) {
                SwitchKeyV3Helper.initDefaultSwitchKey();
                if (onBaseClick != null) {
                    onBaseClick.onFailed(error);
                }
            }

            @Override
            public void onHandlerStart() {

            }
        });
    }

    public static void getV4TopOnKey(Long timestamp,
                                     String nonce,
                                     String appId,
                                     BaseCallBackListener<String> onBaseClick) {

        //初始化topon key
        SwitchRequest.getTopOnAdSwitch(timestamp, nonce, appId, new BaseCallBackListener<String>() {
            @Override
            public void onSuccess(String data) {
                try {
                    JsonParser jsonParser = new JsonParser();
                    JsonObject topOnKey = jsonParser.parse(data).getAsJsonObject();

                    TopOnV4Entity topOnV4Entity = GsonUtils.getGson().fromJson(topOnKey, GsonUtils.getType(TopOnV4Entity.class));
                    if (topOnV4Entity == null || topOnV4Entity.getData() == null || topOnV4Entity.getData().getList() == null) {
                        LogUtils.e("topOn V4 ad is empty, maybe not config.");
                        if (onBaseClick != null) {
                            onBaseClick.onFailed(data);
                        }
                        return;
                    }
                    for (TopOnV4Key v4Key : topOnV4Entity.getData().getList()) {
                        if (v4Key.getKey().equals("topon")) {
                            String key = SwitchRequest.decryptECB(v4Key.getVal());
                            SwitchKeyV4Helper.saveToponAppkey(key);
                            if (onBaseClick != null) {
                                onBaseClick.onSuccess(key);
                            }
                        }
                    }
                } catch (RuntimeException e) {
                    if (onBaseClick != null) {
                        onBaseClick.onFailed(e.getMessage());
                    }
                }
            }

            @Override
            public void onFailed(String error) {
                if (onBaseClick != null) {
                    onBaseClick.onFailed(error);
                }
            }

            @Override
            public void onHandlerStart() {

            }
        });
    }


    /**
     * 获取v3广告模式参数
     *
     * @param versionCode
     * @param timestamp
     * @param nonce
     * @param appId
     * @param channel
     * @param onBaseClick
     */
    public static void getV4SwitchKey(int versionCode,
                                      Long timestamp,
                                      String nonce,
                                      String appId,
                                      String channel,
                                      String oaid,
                                      BaseCallBackListener<String> onBaseClick) {
        getV4SwitchKey(versionCode, timestamp, nonce, appId, channel, oaid, null, onBaseClick);
    }

    public static void getV4SwitchKey(int versionCode,
                                      Long timestamp,
                                      String nonce,
                                      String appId,
                                      String channel,
                                      String oaid,
                                      String userDeviceInfoBase64,
                                      BaseCallBackListener<String> onBaseClick) {
        SwitchRequest.getV4AdSwitch(versionCode, timestamp, nonce, appId, channel, oaid, userDeviceInfoBase64, new BaseCallBackListener<String>() {
            @Override
            public void onSuccess(String data) {
                try {
                    JsonParser jsonParser = new JsonParser();
                    JsonObject jsonObject = jsonParser.parse(data).getAsJsonObject();

                    SwitchKeyV4Entity v4 = GsonUtils.getGson().fromJson(jsonObject, GsonUtils.getType(SwitchKeyV4Entity.class));
                    if (v4 == null || v4.getData() == null || v4.getData().getList() == null) {
                        LogUtils.e("v4 ad info is empty, maybe not config.");
                        if (onBaseClick != null) {
                            onBaseClick.onFailed(data);
                        }
                        return;
                    }

                    List<SwitchKeyV4Ad> v4List = v4.getData().getList();
                    SwitchKeyV4Mode v4Mode = v4.getData().getMode();

                    if (v4List.isEmpty()) {
                        LogUtils.d("V4广告ID为空,走V3广告通道");
                    } else {
                        for (SwitchKeyV4Ad switchKeyV4Ad : v4List) {
                            SwitchKeyV4Helper.saveAdSwitch(true);

                            for (String ad : SwitchKeyV4Helper.getAds()) {
                                if (ad.equals(switchKeyV4Ad.getName())) {
                                    AdTypeConfig toponAd = new AdTypeConfig();
                                    SwitchKeyV4Helper.getAdTypeConfigs().add(
                                            SwitchKeyV4Helper.map(
                                                    toponAd,
                                                    switchKeyV4Ad.getName(),
                                                    switchKeyV4Ad.getVal(),
                                                    switchKeyV4Ad.getApp_id(),
                                                    switchKeyV4Ad.getPlatform()
                                            )
                                    );
                                }
                            }
                        }

                        SwitchKeyV4Helper.calculateAll();
                    }

                    if (v4Mode.getType() == null) {
                        LogUtils.d("V4广告模式为空");
                    } else {
                        AdModeConfig.SubConfig subConfigBanner = new AdModeConfig.SubConfig();
                        AdModeConfig.SubConfig subExcitation = new AdModeConfig.SubConfig();
                        AdModeConfig.SubConfig subInformation = new AdModeConfig.SubConfig();
                        AdModeConfig.SubConfig subOpenScreen = new AdModeConfig.SubConfig();
                        AdModeConfig.SubConfig subInsertScreenFull = new AdModeConfig.SubConfig();
                        AdModeConfig.SubConfig subInsertScreenHalf = new AdModeConfig.SubConfig();
                        AdModeConfig.SubConfig subModelFunction1 = new AdModeConfig.SubConfig();
                        AdModeConfig.SubConfig subModelFunction2 = new AdModeConfig.SubConfig();
                        AdModeConfig.SubConfig subModelFunction3 = new AdModeConfig.SubConfig();
                        AdModeConfig.SubConfig subModelFunction4 = new AdModeConfig.SubConfig();
                        AdModeConfig.SubConfig subModelFunction5 = new AdModeConfig.SubConfig();
                        AdModeConfig.SubConfig subPayModel = new AdModeConfig.SubConfig();

                        subConfigBanner.set_switch(v4Mode.getBanner().getSwitch());
                        subConfigBanner.setTime_interval(v4Mode.getBanner().getTime_interval());
                        SwitchKeyV4Helper.getAdModeConfig()
                                .setBanner(subConfigBanner);

                        subExcitation.set_switch(v4Mode.getExcitation().getSwitch());
                        subExcitation.setTime_interval(v4Mode.getExcitation().getTime_interval());
                        SwitchKeyV4Helper.getAdModeConfig()
                                .setExcitation(subExcitation);

                        subInformation.set_switch(v4Mode.getInformation().getSwitch());
                        subInformation.setTime_interval(v4Mode.getInformation().getTime_interval());
                        SwitchKeyV4Helper.getAdModeConfig()
                                .setInformation(subInformation);

                        subOpenScreen.set_switch(v4Mode.getOpen_screen().getSwitch());
                        subOpenScreen.setTime_interval(v4Mode.getOpen_screen().getTime_interval());
                        SwitchKeyV4Helper.getAdModeConfig()
                                .setOpen_screen(subOpenScreen);

                        subInsertScreenFull.set_switch(v4Mode.getInsert_screen_full().getSwitch());
                        subInsertScreenFull.setTime_interval(v4Mode.getInsert_screen_full().getTime_interval());
                        SwitchKeyV4Helper.getAdModeConfig()
                                .setInsert_screen_full(subInsertScreenFull);

                        subInsertScreenHalf.set_switch(v4Mode.getInsert_screen_half().getSwitch());
                        subInsertScreenHalf.setTime_interval(v4Mode.getInsert_screen_half().getTime_interval());
                        SwitchKeyV4Helper.getAdModeConfig()
                                .setInsert_screen_half(subInsertScreenHalf);

                        subModelFunction1.set_switch(v4Mode.getClick_model_function1().getSwitch());
                        subModelFunction1.setClick_times(v4Mode.getClick_model_function1().getClick_times());
                        subModelFunction1.setFirst_click(v4Mode.getClick_model_function1().getFirst_click());
                        subModelFunction1.setAd_type(v4Mode.getClick_model_function1().getAd_type());
                        SwitchKeyV4Helper.getAdModeConfig()
                                .setClick_model_function1(subModelFunction1);

                        subModelFunction2.set_switch(v4Mode.getClick_model_function2().getSwitch());
                        subModelFunction2.setClick_times(v4Mode.getClick_model_function2().getClick_times());
                        subModelFunction2.setFirst_click(v4Mode.getClick_model_function2().getFirst_click());
                        subModelFunction2.setAd_type(v4Mode.getClick_model_function2().getAd_type());
                        SwitchKeyV4Helper.getAdModeConfig()
                                .setClick_model_function2(subModelFunction2);

                        subModelFunction3.set_switch(v4Mode.getClick_model_function3().getSwitch());
                        subModelFunction3.setClick_times(v4Mode.getClick_model_function3().getClick_times());
                        subModelFunction3.setFirst_click(v4Mode.getClick_model_function3().getFirst_click());
                        subModelFunction3.setAd_type(v4Mode.getClick_model_function3().getAd_type());
                        SwitchKeyV4Helper.getAdModeConfig()
                                .setClick_model_function3(subModelFunction3);


                        subModelFunction4.set_switch(v4Mode.getClick_model_function4().getSwitch());
                        subModelFunction4.setClick_times(v4Mode.getClick_model_function4().getClick_times());
                        subModelFunction4.setFirst_click(v4Mode.getClick_model_function4().getFirst_click());
                        subModelFunction4.setAd_type(v4Mode.getClick_model_function4().getAd_type());
                        SwitchKeyV4Helper.getAdModeConfig()
                                .setClick_model_function4(subModelFunction4);

                        subModelFunction5.set_switch(v4Mode.getClick_model_function5().getSwitch());
                        subModelFunction5.setClick_times(v4Mode.getClick_model_function5().getClick_times());
                        subModelFunction5.setFirst_click(v4Mode.getClick_model_function5().getFirst_click());
                        subModelFunction5.setAd_type(v4Mode.getClick_model_function5().getAd_type());
                        SwitchKeyV4Helper.getAdModeConfig()
                                .setClick_model_function5(subModelFunction5);

                        subPayModel.setPay_switch(v4Mode.getPay_model().getPay_switch());
                        subPayModel.setDialog_paper(v4Mode.getPay_model().getDialog_paper());
                        subPayModel.setDialog_switch(v4Mode.getPay_model().getDialog_switch());

                        SwitchKeyV4Helper.getAdModeConfig()
                                .setPay_model(subPayModel);

                        SwitchKeyV4Helper.getAdModeConfig()
                                .setType(v4Mode.getType());
                    }

                    if (onBaseClick != null) {
                        onBaseClick.onSuccess(data);
                    }
                } catch (RuntimeException e) {
                    LogUtils.e("v4接口解析失败", e);
                    if (onBaseClick != null) {
                        onBaseClick.onFailed(e.toString());
                    }
                }
            }

            @Override
            public void onFailed(String error) {
                if (onBaseClick != null) {
                    onBaseClick.onFailed(error);
                }
            }

            @Override
            public void onHandlerStart() {

            }
        });
    }

    /**
     * 添加回调，需要在启动页做处理的，就用这个方法，然后注释掉用户模块的初始化
     * 用对应的应用的appid在测试时需要注意
     * 会有请求限制 好像是10分钟6次  同一个ip，所以在公司测试需要注意这个问题
     *
     * @param onBaseClick
     */
    public static void getSwitchKey(long timestamp, String nonce, String appId, String channel, BaseCallBackListener<String> onBaseClick) {
        SwitchRequest.getSwitchKey(timestamp, nonce, appId, channel, new BaseCallBackListener<String>() {
            @Override
            public void onSuccess(String data) {
                try {
                    JsonParser jsonParser = new JsonParser();
                    JsonObject jsonObject = jsonParser.parse(data).getAsJsonObject();
                    JsonArray jsonArray = jsonObject.get("data").getAsJsonArray();
                    List<SwitchKeyEntity> switchKeyEntityList = GsonUtils.getGson().fromJson(jsonArray, GsonUtils.getListType(SwitchKeyEntity.class));

                    for (SwitchKeyEntity switchKeyEntity : switchKeyEntityList) {
                        if (("PAYSWITCH").equals(switchKeyEntity.getKey())) {
                            //分渠道付费开关和免费试用多功能点次数
                            handlerPayAndMultiFun(switchKeyEntity.getVal());
                        } else if (("KF").equals(switchKeyEntity.getKey())) {
                            //美洽客服链接
                            handlerMqServerUrl(switchKeyEntity.getVal());
                        } else if (("OTHER").equals(switchKeyEntity.getKey())) {
                            // 强制更新
                            // 功能隐藏
                            //自定义参数开关
                            handlerOtherConfig(switchKeyEntity.getVal());
                        } else if (("ADLISTSWITCH").equals(switchKeyEntity.getKey())) {
                            // 高级广告配置，优先级比ADSWITCH高，只有这里没配置才会使用ADSWITCH里的穿山甲广告位
                            handlerAdSwitchListConfig(switchKeyEntity.getVal());
                        } else if (("COMPANY_EMAIL").equals(switchKeyEntity.getKey())) {
                            // 联系邮箱
                            handlerCompanyEmail(switchKeyEntity.getVal());
                        } else if (("PERSONAL_SWITCH").equals(switchKeyEntity.getKey())) {
                            // 个性化开关
                            handlerPersonalSwitch(switchKeyEntity.getVal());
                        } else if (("PAYSTYLE").equals(switchKeyEntity.getKey())) {
                            // 支付开关
                            handlerPaystyleSwitch(switchKeyEntity.getVal());
                        } else if (("PAYCHANNEL").equals(switchKeyEntity.getKey())) {
                            // 微信支付开关
                            handlerPaychannelSwitch(switchKeyEntity.getVal());
                        } else if (("FEEDBACK").equals(switchKeyEntity.getKey())) {
                            // 意见反馈模板开关
                            handlerFeedbackSwitch(switchKeyEntity.getVal());
                        } else if ("FUNCTION_CHECK".equals(switchKeyEntity.getKey())) {
                            // 归因上传开关
                            handlerChannelUploadSwitch(switchKeyEntity.getVal());
                        } else if ("PAY_TEMPLATE".equals(switchKeyEntity.getKey())) {
                            // 付费模板开关
                            handlerVipTemplateSwitch(switchKeyEntity.getVal());
                        } else if ("INCENTIVE".equals(switchKeyEntity.getKey())) {
                            // 激励模式
                            handlerIncentiveMode(switchKeyEntity.getVal());
                        }
                    }
                    if (onBaseClick != null) {
                        onBaseClick.onSuccess("开关获取成功");
                    }
                } catch (RuntimeException e) {
                    initDefaultSwitchKey();
                    LogUtils.d("开关解析异常：" + e.toString());
                    if (onBaseClick != null) {
                        onBaseClick.onFailed("开关获取失败");
                    }

                }
            }

            @Override
            public void onFailed(String error) {
                initDefaultSwitchKey();
                LogUtils.d("获取key失败:" + error);
                if (onBaseClick != null) {
                    onBaseClick.onFailed("开关获取失败");
                }
            }

            @Override
            public void onHandlerStart() {
                if (onBaseClick != null) {
                    onBaseClick.onHandlerStart();
                }
            }
        });
        // 获取登录按钮开关
        getLoginKey(timestamp, nonce, appId);
    }

    private static void handlerIncentiveMode(String data) {
        LogUtils.d("激励模式开关: " + data);
        try {
            IncentiveModeConfigEntity incentiveModeConfigEntity;
            if (TextUtils.isEmpty(data)) {
                incentiveModeConfigEntity = new IncentiveModeConfigEntity();
                LogUtils.d("激励模式后台配置的参数: 未配置");
            } else {
                JsonParser jsonParser = new JsonParser();
                JsonObject jsonObject = jsonParser.parse(data).getAsJsonObject();
                int incentiveTimes = jsonObject.get("incentive_times").getAsInt();
                int incentiveSwitch = jsonObject.get("incentive_switch").getAsInt();
                int incentiveStartSwitch = jsonObject.get("incentive_start_switch").getAsInt();
                incentiveModeConfigEntity = new IncentiveModeConfigEntity(incentiveSwitch, incentiveTimes, incentiveStartSwitch);
                LogUtils.d("激励模式后台配置的参数: " + incentiveModeConfigEntity);
            }
            MmkvUtils.save(SwitchKeyConstants.KEY_INCENTIVE_MODE, incentiveModeConfigEntity);
        } catch (RuntimeException e) {
            LogUtils.d("激励模式解析异常：" + e);
            MmkvUtils.save(SwitchKeyConstants.KEY_INCENTIVE_MODE, new IncentiveModeConfigEntity());
        }
    }

    @NonNull
    public static IncentiveModeConfigEntity getIncentiveModeConfig() {
        IncentiveModeConfigEntity config = MmkvUtils.get(SwitchKeyConstants.KEY_INCENTIVE_MODE, IncentiveModeConfigEntity.class);
        if (config == null) {
            LogUtils.d("获取的激励模式参数为空: 造成原因可能是：其它开关解析抛异常导致handlerIncentiveMode()没执行到");
            config = new IncentiveModeConfigEntity();
        }
        return config;
    }

    private static void getLoginKey(long timestamp, String nonce, String appId) {
        SwitchRequest.getLoginSwitchKey(timestamp, nonce, appId, new BaseCallBackListener<String>() {
            @Override
            public void onSuccess(String data) {
                try {
                    if (TextUtils.isEmpty(data)) {
                        LogUtils.e("get login key error.");
                        return;
                    }
                    JSONObject json = new JSONObject(data);
                    int code = json.getInt("code");
                    if (code == 10006) {
                        ceaseOperations = true;
                        String msg = json.getString("msg");
                        LogUtils.e(msg);
                        return;
                    }
                    if (code != 10000) {
                        LogUtils.e("login key not exists or not config.");
                        return;
                    }
                    JSONObject dataJson = json.getJSONObject("data");
                    AppConfigInfo.ALI_LOGIN_KEY = SwitchRequest.decryptECB(dataJson.getString("aliKey"));
                    AppConfigInfo.WECHAT_APP_ID = SwitchRequest.decryptECB(dataJson.getString("wxAppId"));
                    AppConfigInfo.WECHAT_APP_SECRET = SwitchRequest.decryptECB(dataJson.getString("wxAppSecret"));
                    PrivacyConstantsUtils.vipDesc = SwitchRequest.decryptECB(dataJson.getString("vipDesc"));
                    AppConfigInfo.ICP = dataJson.getString("icp");
                } catch (RuntimeException | JSONException e) {
                    LogUtils.e("登录开关解析异常：" + e);
                }
            }

            @Override
            public void onFailed(String error) {
                LogUtils.d("获取key失败:" + error);
            }

            @Override
            public void onHandlerStart() {
            }
        });
    }


    /**
     * 解析高级广告配置
     *
     * @param adList
     */
    private static void handlerAdSwitchListConfig(String adList) {

        MmkvUtils.save(SwitchKeyConstants.KEY_ADVANCED_LIST, adList);
        try {
            getAdvancedAd(adList);
        } catch (RuntimeException e) {
            e.printStackTrace();

        }
    }

    /**
     * 高级广告配置的广告类型，
     * 没配置则默认穿山甲
     * 0：穿山甲
     * 1：Gromore
     * 2:快手
     * 3：广点通
     * 4：极光
     *
     * @return
     */
    public static int getAdType() {
        if (null == advancedAd) {
            return 0;
        }
        return advancedAd.getType();
    }

    /**
     * 获取高级广告配置
     *
     * @param adList
     * @return
     */
    private static void getAdvancedAd(String adList) {
        if (adList == null || adList.isEmpty()) {
            //广告ID默认为空
            saveAppId("");
            saveSplashId("");
            saveBannerId("");
            saveInteractionId("");
            saveRewardVideoId("");
            saveFullScreenVideoId("");
            saveInteractionNewId("");
            saveInteractionNewFullId("");
            saveFlowId("");
            saveDrawId("");
            SwitchKeyUtils.saveAdValue(false);
            LogUtils.d("广告关闭");
            return;
        }

        SwitchKeyUtils.saveAdValue(true);

        AdvancedAdListEntity adConfigEntity = GsonUtils.fromJson(adList, AdvancedAdListEntity.class);
        if (null == adConfigEntity.getList() || adConfigEntity.getList().isEmpty()) {
            LogUtils.d("v2: 广告ID参数为空");
            SwitchKeyUtils.saveAdValue(false);
            return;
        }


        for (int i = 0; i < adConfigEntity.getList().size(); i++) {
            AdvancedAdListEntity.AdvancedAd ad = adConfigEntity.getList().get(i);
            if (ad.getType() == adConfigEntity.getType()) {
                advancedAd = ad;
                saveAppId(advancedAd.getAppId());
                saveSplashId(advancedAd.getOpenScreenId());
                saveBannerId(advancedAd.getBannerId());
                saveRewardVideoId(advancedAd.getIncentiveVideoId());
                saveInteractionNewId(advancedAd.getNewInsertHalfScreenId());
                saveInteractionNewFullId(advancedAd.getNewInsertFullScreenId());
                saveFlowId(advancedAd.getImformationID());
                break;
            }
        }

        if (null == adConfigEntity.getMode() || adConfigEntity.getList().isEmpty()) {
            LogUtils.d("v2: 广告模式参数为空;" + (null == adConfigEntity.getMode()) + adConfigEntity.getList().isEmpty());
        } else {
            for (int i = 0; i < adConfigEntity.getMode().size(); i++) {
                AdvancedAdListEntity.ShowModeConfig modeConfig = adConfigEntity.getMode().get(i);
                if (modeConfig.getType() == adConfigEntity.getMode_type()) {
                    showModeConfig = modeConfig;
                    break;
                }
            }
        }


        String adtype = "";
        if (adConfigEntity.getType() == 0) {
            adtype = "穿山甲";
        } else if (adConfigEntity.getType() == 1) {
            adtype = "Gromore";
        } else if (adConfigEntity.getType() == 2) {
            adtype = "快手";
        } else if (adConfigEntity.getType() == 3) {
            adtype = "广点通";
        } else if (adConfigEntity.getType() == 4) {
            adtype = "极光";
        } else if (adConfigEntity.getType() == 5) {
            adtype = "Topon";
        }

        String adMode = "";
        if (adConfigEntity.getMode_type() == 0) {
            adMode = "安全模式";
        } else if (adConfigEntity.getMode_type() == 1) {
            adMode = "常规模式";
        } else if (adConfigEntity.getMode_type() == 2) {
            adMode = "暴击模式";
        }

        LogUtils.json("高级广告配置:" + "模式>>" + adMode + "\n广告类型>>" + adtype + "\n广告位>>" + advancedAd + "\nV2广告模式参数>>" + showModeConfig);
    }


    /**
     * 设置默认开关值
     */
    private static void initDefaultSwitchKey() {
        //默认开启付费
        savePayValue(true);
        //多功能免费次数默认为空，获取次数时会返回0
        handlerMultiFunFreeTime(null);
        //美洽客服链接为空，客服Activity会有默认链接
        handlerMqServerUrl("");
        //默认关闭广告
        saveAdValue(false);
        //广告ID默认为空
        saveAppId("");
        saveSplashId("");
        saveBannerId("");
        saveInteractionId("");
        saveRewardVideoId("");
        saveFullScreenVideoId("");
        saveInteractionNewId("");
        saveInteractionNewFullId("");
        saveFlowId("");
        saveDrawId("");
        //显示功能开关
        showFunction = true;
        //强制更新
        isAppUpdate = false;
        //自定义参数
        saveCustomValue(new ArrayList<CustomDataEntity>());
        //联系邮箱
        handlerCompanyEmail("");
        savePaysChannelType(1);
        saveFeedbackType(1);
    }

    /**
     * 处理分渠道付费开关和免费试用多功能点次数
     *
     * @param data
     */
    private static void handlerPayAndMultiFun(String data) {
        try {
            int versionCode = AppConfigInfo.VERSION_CODE;
            int onlineCode = 0;

            PayAndMultiFunEntity payAndMultiFunEntity = GsonUtils.fromJson(data, PayAndMultiFunEntity.class);
            if (SwitchConfig.isHuaWeiChannel()) {
                onlineCode = payAndMultiFunEntity.getHUAWEIPAY();
            } else if (SwitchConfig.isXiaoMiChannel()) {
                onlineCode = payAndMultiFunEntity.getXIAOMIPAY();
            } else if (SwitchConfig.isVivoChannel()) {
                onlineCode = payAndMultiFunEntity.getVIVOPAY();
            } else if (SwitchConfig.isOppoChannel()) {
                onlineCode = payAndMultiFunEntity.getOPPOPAY();
            } else if (SwitchConfig.isYybChannel()) {
                onlineCode = payAndMultiFunEntity.getYYBPAY();
            } else if (SwitchConfig.isHonorChannel()) {
                onlineCode = payAndMultiFunEntity.getHONORPAY();
            } else {
                onlineCode = payAndMultiFunEntity.getOTHERPAY();
            }
            //后台配置的版本号==本地版本号就关闭付费
            savePayValue(versionCode != onlineCode);

            //处理多功能点免费试用次数控制开关
            handlerMultiFunFreeTime(payAndMultiFunEntity);

        } catch (RuntimeException e) {
            savePayValue(true);
            LogUtils.d("支付开关异常：" + e.getMessage());
        }

        LogUtils.d("当前渠道：" + SwitchConfig.currentChannel + "---->付费开关：" + getPayStatus());
    }


    /**
     * 获取付费的开关
     *
     * @return
     */
    public static boolean getPayStatus() {
        //先判断总开关是不是打开
        boolean mainPayStatus = MmkvUtils.get(SwitchKeyConstants.KEY_PAY, true);
        if (AppConfigInfo.HTTP_HOST.isBlank()) {
            return false;
        }
        if (mainPayStatus) {
            //总开关打开，就去看下广告模式里的付费开关是不是打开
            AdModeConfig v4ModeConfig = SwitchKeyV4Helper.getAdModeConfig();
            if (null != v4ModeConfig.getPay_model()) {
                AdModeConfig.SubConfig payModel = v4ModeConfig.getPay_model();
                if (null != payModel) {
                    return payModel.getPay_switch() == 1;
                }
            }
        }
        return mainPayStatus;
    }

    /**
     * 设置付费开关的值
     *
     * @param status
     */
    private static void savePayValue(boolean status) {
        MmkvUtils.save(SwitchKeyConstants.KEY_PAY, status);
    }


    /**
     * 处理多功能点免费试用次数控制开关
     *
     * @param data
     */
    private static void handlerMultiFunFreeTime(PayAndMultiFunEntity data) {
        try {
            MmkvUtils.save(SwitchKeyConstants.KEY_MULTI_FUN_DATA, data);
            LogUtils.d("多功能点免费次数配置：" + data);
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }


    /**
     * 根据功能点的位置 来获取当前功能点能试用的免费次数
     *
     * @param funPosition 1-5 目前只能五个功能点
     * @return
     */
    public static int getFunFreeTime(@IntRange(from = 1, to = 5) int funPosition) {
        try {
            PayAndMultiFunEntity multiFunEntity = MmkvUtils.get(SwitchKeyConstants.KEY_MULTI_FUN_DATA, PayAndMultiFunEntity.class);
            LogUtils.d("本地多功能点免费次数配置：" + multiFunEntity);
            if (funPosition == 1) {
                return multiFunEntity.getFunction1Times();
            } else if (funPosition == 2) {
                return multiFunEntity.getFunction2Times();
            } else if (funPosition == 3) {
                return multiFunEntity.getFunction3Times();
            } else if (funPosition == 4) {
                return multiFunEntity.getFunction4Times();
            } else if (funPosition == 5) {
                return multiFunEntity.getFunction5Times();
            } else {
                return 0;
            }
        } catch (RuntimeException e) {
            return 0;
        }
    }

    /**
     * 美洽客服链接
     *
     * @param app_func_val
     */
    private static void handlerMqServerUrl(String app_func_val) {
        try {
            JSONObject jsonObject = new JSONObject(app_func_val);
            String mq = jsonObject.getString("MQ");
            LogUtils.d("当前配置的客服链接：" + mq);
            MmkvUtils.save(SwitchKeyConstants.KEY_MQ_SERVER_URL, mq);
        } catch (RuntimeException | JSONException e) {
            e.printStackTrace();
            LogUtils.d("当前配置的客服链接为空");
        }
    }

    /**
     * 获取美洽客服配置的链接
     *
     * @return
     */
    public static String getMQServerUrl() {
        return MmkvUtils.get(SwitchKeyConstants.KEY_MQ_SERVER_URL, "");
    }


    /**
     * 联系邮箱
     *
     * @param app_func_val
     */
    private static void handlerCompanyEmail(String app_func_val) {
        LogUtils.d("当前配置的联系邮箱: " + app_func_val);
        MmkvUtils.save(SwitchKeyConstants.KEY_COMPANY_EMAIL, app_func_val);
    }

    /**
     * 获取联系邮箱
     *
     * @return
     */
    public static String getCompanyEmail() {
        return MmkvUtils.get(SwitchKeyConstants.KEY_COMPANY_EMAIL, "");
    }

    /**
     * 支付方式管理
     *
     * @param app_func_val
     */
    private static void handlerPersonalSwitch(String app_func_val) {
        LogUtils.d("显示支付方式管理: " + (Integer.parseInt(app_func_val) == 1));
        MmkvUtils.save(SwitchKeyConstants.KEY_PERSONAL_SWITCH, (Integer.parseInt(app_func_val) == 1));
    }

    private static void handlerPaystyleSwitch(String paysStyle) {
        LogUtils.d("支付方式: " + paysStyle);
        try {
            JSONObject jsonObject = new JSONObject(paysStyle);
            int payStyle = jsonObject.getInt("type");
            LogUtils.d("当前配置的支付方式：" + payStyle);
            savePaysStyleType(payStyle);
        } catch (RuntimeException | JSONException e) {
            LogUtils.e("支付方式获取失败：" + e.getMessage());
            savePaysStyleType(SwitchKeyConstants.WECHAT_PAY_TYPE_H5);
        }

    }

    private static void savePaysStyleType(int payStyle) {
        MmkvUtils.save(SwitchKeyConstants.KEY_PAYSTYLE, payStyle);
    }

    private static void handlerPaychannelSwitch(String paysStyle) {
        LogUtils.d("支付开关: " + paysStyle);
        try {
            JSONObject jsonObject = new JSONObject(paysStyle);
            int payStyle = jsonObject.getInt("type");
            LogUtils.d("当前配置的支付渠道：" + payStyle);
            savePaysChannelType(payStyle);
        } catch (RuntimeException | JSONException e) {
            LogUtils.e("支付方式获取失败：" + e.getMessage());
            savePaysChannelType(1);
        }

    }

    private static void handlerFeedbackSwitch(String paysStyle) {
        LogUtils.d("意见反馈开关: " + paysStyle);
        try {
            JSONObject jsonObject = new JSONObject(paysStyle);
            int payStyle = jsonObject.getInt("type");
            LogUtils.d("当前配置的反馈模板：" + payStyle);
            saveFeedbackType(payStyle);
        } catch (RuntimeException | JSONException e) {
            LogUtils.e("反馈模板获取失败：" + e.getMessage());
            saveFeedbackType(1);
        }

    }


    private static void savePaysChannelType(int payStyle) {
        MmkvUtils.save(SwitchKeyConstants.KEY_PAYCHANNEL, payStyle);
    }

    public static int getPayChannelType() {
        return MmkvUtils.get(SwitchKeyConstants.KEY_PAYCHANNEL, 1);
    }

    private static void saveFeedbackType(int payStyle) {
        MmkvUtils.save(SwitchKeyConstants.KEY_FEEDBACK, payStyle);
    }

    public static int getFeedbackType() {
        return MmkvUtils.get(SwitchKeyConstants.KEY_FEEDBACK, 1);
    }

    private static void handlerChannelUploadSwitch(String uploadSwitch) {
        LogUtils.d("归因开关: " + uploadSwitch);
        try {
            ChannelUploadEntity channelUploadEntity = GsonUtils.fromJson(uploadSwitch, ChannelUploadEntity.class);
            MmkvUtils.save(SwitchKeyConstants.KEY_CHANNEL_UPLOAD, channelUploadEntity);
        } catch (RuntimeException e) {
            LogUtils.e("归因开关获取失败：" + e.getMessage());
        }
    }

    public static boolean getChannelUploadSwitch(String channel) {
        ChannelUploadEntity channelUploadEntity = MmkvUtils.get(SwitchKeyConstants.KEY_CHANNEL_UPLOAD, ChannelUploadEntity.class);
        if ("OPPO".equals(channel)) {
            return channelUploadEntity.isNeedOppoOperation();
        } else if ("VIVO".equals(channel)) {
            return channelUploadEntity.isNeedVivoOperation();
        } else if ("XIAOMI".equals(channel)) {
            return channelUploadEntity.isNeedXiaomiOperation();
        }
        return false;
    }

    private static void handlerVipTemplateSwitch(String templateSwitch) {
        LogUtils.d("付费模板开关: " + templateSwitch);
        try {
            VipTemplateEntity vipTemplateEntity = GsonUtils.fromJson(templateSwitch, VipTemplateEntity.class);
            MmkvUtils.save(SwitchKeyConstants.KEY_VIP_TEMPLATE, vipTemplateEntity);
        } catch (RuntimeException e) {
            LogUtils.e("付费模板开关获取失败：" + e.getMessage());
        }
    }

    public static VipTemplateEntity getVipTemplateSwitch() {
        VipTemplateEntity vipTemplateEntity = MmkvUtils.get(SwitchKeyConstants.KEY_VIP_TEMPLATE, VipTemplateEntity.class);
        return vipTemplateEntity;
    }

    /**
     * 获取联系邮箱
     *
     * @return
     */
    public static boolean getPersonalSwitch() {
        return MmkvUtils.get(SwitchKeyConstants.KEY_PERSONAL_SWITCH, false);
    }

    /**
     * 处理广告开关和穿山甲广告位id配置
     *
     * @param data
     */
    private static void handlerAdConfig(String data) {
        try {
            int versionCode = AppConfigInfo.VERSION_CODE;
            int onlineCode = 0;

            AdConfigEntity adConfigEntity = GsonUtils.fromJson(data, AdConfigEntity.class);
            if (SwitchConfig.isHuaWeiChannel()) {
                onlineCode = adConfigEntity.getHUAWEIAD();
            } else if (SwitchConfig.isXiaoMiChannel()) {
                onlineCode = adConfigEntity.getXIAOMIAD();
            } else if (SwitchConfig.isVivoChannel()) {
                onlineCode = adConfigEntity.getVIVOAD();
            } else if (SwitchConfig.isOppoChannel()) {
                onlineCode = adConfigEntity.getOPPOAD();
            } else if (SwitchConfig.isYybChannel()) {
                onlineCode = adConfigEntity.getYYBAD();
            }
            //后台配置的版本号==本地版本号就关闭广告
            saveAdValue(onlineCode != versionCode);
            LogUtils.d("是否显示广告：" + getAdStatus()
                    + "服务端版本：" + onlineCode + "当前APP版本：" + versionCode + "渠道："
                    + SwitchConfig.currentChannel);


            saveAppId(adConfigEntity.getAPPID());
            saveSplashId(adConfigEntity.getOpenScreenId());
            saveBannerId(adConfigEntity.getBannerId());
            saveInteractionId(adConfigEntity.getOldInsertScreenId());
            saveRewardVideoId(adConfigEntity.getIncentiveVideoId());
            saveFullScreenVideoId(adConfigEntity.getFullScreenVideoId());
            saveInteractionNewId(adConfigEntity.getIncentiveVideoId());
            saveInteractionNewFullId(adConfigEntity.getNewInsertFullScreenId());
            saveFlowId(adConfigEntity.getImformationID());
            saveDrawId(adConfigEntity.getDrawImformationID());
        } catch (RuntimeException e) {
            e.printStackTrace();
            saveAdValue(false);
            saveAppId("");
            saveSplashId("");
            saveBannerId("");
            saveInteractionId("");
            saveRewardVideoId("");
            saveFullScreenVideoId("");
            saveInteractionNewId("");
            saveInteractionNewFullId("");
            saveFlowId("");
            saveDrawId("");
        }
    }


    /**
     * 获取广告开关
     * V2的广告开关
     * V3广告开关请使用SwitchKeyV3Helper.getAdSwitch()
     *
     * @return
     */
    @Deprecated()
    public static boolean getAdStatus() {
        return MmkvUtils.get(SwitchKeyConstants.KEY_NO_AD_VERSION, true);
    }

    /**
     * 设置广告开关的值
     *
     * @param status
     */
    private static void saveAdValue(boolean status) {
        MmkvUtils.save(SwitchKeyConstants.KEY_NO_AD_VERSION, status);
    }

    /**
     * 获取广告的appid
     *
     * @return
     */
    public static String getAdAppId() {
        if (null != advancedAd) {
            return advancedAd.getAppId();
        }
        return MmkvUtils.get(SwitchKeyConstants.KEY_AD_APP_ID, "");
    }

    private static void saveAppId(String appId) {
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_APP_ID, appId);
    }

    /**
     * 获取开屏广告位的id
     *
     * @return
     */
    public static String getSplashId() {
        if (null != advancedAd) {
            return advancedAd.getOpenScreenId();
        }
        return MmkvUtils.get(SwitchKeyConstants.KEY_AD_SPLASH_ID, "");
    }

    private static void saveSplashId(String splashId) {
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_SPLASH_ID, splashId);
    }

    /**
     * 获取开屏广告位的id
     *
     * @return
     */
    public static List<String> getAllBannerId() {
        return getAllAdIdByKey(SwitchKeyConstants.KEY_AD_BANNER_ID);
    }

    /**
     * 根据传入的position获取广告位id，
     * 当前的position大于了list的长度 则默认返回第一个
     *
     * @param position
     * @return
     */
    public static String getBannerId(int position) {
        if (null != advancedAd) {
            return getSplitIdByPosition(advancedAd.getBannerId(), position);
        }
        return getAdIdByPosition(SwitchKeyConstants.KEY_AD_BANNER_ID, position);
    }

    private static void saveBannerId(String ids) {
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_BANNER_ID, ids);
    }

    /**
     * 获取插屏广告位的id
     *
     * @return
     */
    public static List<String> getAllInteractionId() {
        return getAllAdIdByKey(SwitchKeyConstants.KEY_AD_INTERACTION_ID);
    }

    /**
     * 根据传入的position获取广告位id，
     * 当前的position大于了list的长度 则默认返回第一个
     *
     * @param position
     * @return
     */
    public static String getInteractionId(int position) {
        if (null != advancedAd) {
            return getSplitIdByPosition(advancedAd.getNewInsertHalfScreenId(), position);
        }

        String interactionNewId = getAdIdByPosition(SwitchKeyConstants.KEY_AD_NEW_INTERACTION_ID, position);
        if (TextUtils.isEmpty(interactionNewId)) {
            return getAdIdByPosition(SwitchKeyConstants.KEY_AD_INTERACTION_ID, position);
        }

        return interactionNewId;
    }

    private static void saveInteractionId(String ids) {
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_INTERACTION_ID, ids);
    }


    /**
     * 获取激励视频所有的广告位的id
     *
     * @return
     */
    public static List<String> getAllRewardVideoId() {
        return getAllAdIdByKey(SwitchKeyConstants.KEY_AD_REWARD_VIDEO_ID);
    }

    /**
     * 根据传入的position获取广告位id，
     * 当前的position大于了list的长度 则默认返回第一个
     *
     * @param position
     * @return
     */
    public static String getRewardVideoId(int position) {
        if (null != advancedAd) {
            return getSplitIdByPosition(advancedAd.getIncentiveVideoId(), position);
        }
        return getAdIdByPosition(SwitchKeyConstants.KEY_AD_REWARD_VIDEO_ID, position);
    }

    private static void saveRewardVideoId(String ids) {
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_REWARD_VIDEO_ID, ids);
    }


    public static String getFullScreenVideoId(int position) {
        if (null != advancedAd) {
            return getSplitIdByPosition(advancedAd.getNewInsertFullScreenId(), position);
        }

        String interactionNewFullId = getAdIdByPosition(SwitchKeyConstants.KEY_AD_NEW_INTERACTION_FULL_ID, position);
        if (TextUtils.isEmpty(interactionNewFullId)) {
            return getAdIdByPosition(SwitchKeyConstants.KEY_AD_FULLSCREEN_VIDEO_ID, position);
        }

        return interactionNewFullId;
    }

    private static void saveFullScreenVideoId(String ids) {
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_FULLSCREEN_VIDEO_ID, ids);
    }


    private static void saveInteractionNewId(String ids) {
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_NEW_INTERACTION_ID, ids);
    }


    private static void saveInteractionNewFullId(String ids) {
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_NEW_INTERACTION_FULL_ID, ids);
    }

    public static String getInteractionNewFullId() {
        return MmkvUtils.get(SwitchKeyConstants.KEY_AD_NEW_INTERACTION_FULL_ID, "");
    }

    /**
     * 根据传入的position获取广告位id，
     * 当前的position大于了list的长度 则默认返回第一个
     *
     * @param position
     * @return
     */
    public static String getFlowId(int position) {
        if (null != advancedAd) {
            return getSplitIdByPosition(advancedAd.getImformationID(), position);
        }
        return getAdIdByPosition(SwitchKeyConstants.KEY_AD_FLOW_ID, position);
    }

    private static void saveFlowId(String ids) {
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_FLOW_ID, ids);
    }

    /**
     * 根据传入的position获取广告位id，
     * 当前的position大于了list的长度 则默认返回第一个
     *
     * @param position
     * @return
     */
    public static String getDrawId(int position) {
        return getAdIdByPosition(SwitchKeyConstants.KEY_AD_DRAW_ID, position);
    }

    private static void saveDrawId(String ids) {
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_DRAW_ID, ids);
    }


    /**
     * 根据key获取广告位id，如果position超过广告位id列表的长度 则默认返回第一个
     *
     * @param key
     * @param position
     * @return
     */
    private static String getAdIdByPosition(String key, int position) {
        try {
            if (position < 0) {
                return "";
            }
            String data = MmkvUtils.get(key, "");
            if (TextUtils.isEmpty(data)) {
                return "";
            }
            List<String> ids = Arrays.asList(data.split("[,，]"));
            if (ids.size() > 0) {
                if (position < ids.size()) {
                    LogUtils.d("当前需要获取的id类型为：" + key + "  获取到的id：" + ids.get(position) + " position=" + position);
                    return ids.get(position).trim();
                } else {
                    return ids.get(0).trim();
                }
            } else {
                return "";
            }
        } catch (RuntimeException e) {
            return "";
        }
    }

    private static String getSplitIdByPosition(String data, int position) {
        try {
            if (position < 0) {
                return "";
            }
            if (TextUtils.isEmpty(data)) {
                return "";
            }
            List<String> ids = Arrays.asList(data.split("[,，]"));
            if (ids.size() > 0) {
                if (position < ids.size()) {
                    LogUtils.d(" 获取到的id：" + ids.get(position) + " position=" + position);
                    return ids.get(position).trim();
                } else {
                    return ids.get(0).trim();
                }
            } else {
                return "";
            }
        } catch (RuntimeException e) {
            return "";
        }
    }


    private static List<String> getAllAdIdByKey(String keyName) {
        try {
            String data = MmkvUtils.get(keyName, "");
            if (TextUtils.isEmpty(data)) {
                return new ArrayList<>();
            }
            return Arrays.asList(data.split("[,，]"));
        } catch (RuntimeException e) {
            return new ArrayList<>();
        }
    }


    /**
     * 第一个是 强制更新
     * 第二个是 功能隐藏
     * 第三个是 自定义参数开关
     *
     * @param data
     */
    private static void handlerOtherConfig(String data) {
        try {
            int versionCode = AppConfigInfo.VERSION_CODE;
            int appUpdateCode = 0;
            int funHideCode = 0;

            OtherConfigEntity otherConfigEntity = GsonUtils.fromJson(data, OtherConfigEntity.class);
            if (SwitchConfig.isHuaWeiChannel()) {
                appUpdateCode = otherConfigEntity.getHW();
                funHideCode = otherConfigEntity.getHWSwitch();
            } else if (SwitchConfig.isXiaoMiChannel()) {
                appUpdateCode = otherConfigEntity.getXIAOMI();
                funHideCode = otherConfigEntity.getXIAOMISwitch();
            } else if (SwitchConfig.isVivoChannel()) {
                appUpdateCode = otherConfigEntity.getVIVO();
                funHideCode = otherConfigEntity.getVIVOSwitch();
            } else if (SwitchConfig.isOppoChannel()) {
                appUpdateCode = otherConfigEntity.getOPPO();
                funHideCode = otherConfigEntity.getOPPOSwitch();
            } else if (SwitchConfig.isYybChannel()) {
                appUpdateCode = otherConfigEntity.getYYB();
                funHideCode = otherConfigEntity.getYYBSwitch();
            } else if (SwitchConfig.isHonorChannel()) {
                appUpdateCode = otherConfigEntity.getHONOR();
                funHideCode = otherConfigEntity.getHONORSwitch();
            } else {
                appUpdateCode = otherConfigEntity.getOTHER();
                funHideCode = otherConfigEntity.getOTHERSwitch();
            }

            isAppUpdate = (versionCode < appUpdateCode);
            LogUtils.d("是否提示升级：" + isAppUpdate
                    + "服务端版本：" + appUpdateCode + "当前APP版本：" + versionCode);


            showFunction = (versionCode != funHideCode);
            LogUtils.d("是否提示显示指定功能：" + showFunction
                    + "服务端版本：" + funHideCode + "当前APP版本：" + versionCode);


            saveCustomValue(otherConfigEntity.getCustomDataList());

        } catch (RuntimeException e) {
            isAppUpdate = false;
            showFunction = true;
            e.printStackTrace();
        }
    }

    /**
     * 获取是否显示版本升级对话框的配置
     *
     * @return
     */
    public static boolean getAppUpdateStatus() {
        return isAppUpdate;
    }

    /**
     * 获取运营状态，true：停止运营  false：正常运营
     */
    public static boolean getAppOperationStatus() {
        return ceaseOperations;
    }

    /**
     * 获取显示指定功能的配置
     * true:显示
     * false:隐藏
     *
     * @return
     */
    public static boolean getShowFunctionStatus() {
        return showFunction;
    }

    /**
     * 获取隐藏指定功能的配置
     * true:隐藏
     * false:显示
     *
     * @return
     */
    public static boolean getHideFunctionStatus() {
        return !showFunction;
    }

    /**
     * 保存自定义参数
     *
     * @param customDataEntityList
     */
    private static void saveCustomValue(List<CustomDataEntity> customDataEntityList) {
        MmkvUtils.saveList(SwitchKeyConstants.KEY_CUSTOM_VALUE, customDataEntityList);
    }

    /**
     * 获取自定义参数
     *
     * @return
     */
    public static List<CustomDataEntity> getCustomList() {
        List<CustomDataEntity> customDataEntityList = new ArrayList<>();
        try {
            customDataEntityList = MmkvUtils.getList(SwitchKeyConstants.KEY_CUSTOM_VALUE, CustomDataEntity.class);
        } catch (RuntimeException e) {
            e.printStackTrace();
        }

        return customDataEntityList;
    }


    /**
     * 获取后台配置的微信支付类型 默认为正常的支付 非小程序和h5支付
     *
     * @return
     */
    public static int getWechatPayType() {
        return MmkvUtils.get(SwitchKeyConstants.KEY_PAYSTYLE, SwitchKeyConstants.WECHAT_PAY_TYPE_H5);

    }

    /**
     * 当前组件使用的是V3模式
     * 请使用 SwitchKeyV3Helper.getV3ModeConfig()
     */
    @Deprecated
    public static AdvancedAdListEntity.ShowModeConfig getShowModeConfig() {
        return showModeConfig;
    }


}
