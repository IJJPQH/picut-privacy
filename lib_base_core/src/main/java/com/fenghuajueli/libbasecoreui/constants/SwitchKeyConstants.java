package com.fenghuajueli.libbasecoreui.constants;

/**
 * ===========================================================
 * author：songpeng on 12/17/20 11:12
 * email：fenghuajueli@gmail.com
 * ===========================================================
 */
public interface SwitchKeyConstants {

    String KEY_V3_TOPON_APPKEY = "KEY_TOPON_APPKEY";//topon appkey缓存key
    String KEY_AD_FLOW_ID_V3 = "KEY_AD_FLOW_ID_V3";//信息流
    String KEY_AD_REWARD_VIDEO_ID_V3 = "KEY_AD_REWARD_VIDEO_ID_V3";//激励
    String KEY_AD_APP_ID_V3 = "KEY_AD_APP_ID_V3";//穿山甲广告的appid
    String KEY_AD_SPLASH_ID_V3 = "KEY_AD_SPLASH_ID_v3";//开屏
    String KEY_AD_BANNER_ID_V3 = "KEY_AD_BANNER_ID_V3";//banner
    String KEY_AD_INSERT_FULL_ID_V3 = "KEY_AD_INSERT_FULL_ID_V3";//插屏全屏
    String KEY_AD_INSERT_HALF_ID_V3 = "KEY_AD_INSERT_HALF_ID_V3";//插屏-半屏
    String KEY_AD_DRAW_ID_V3 = "KEY_AD_DRAW_ID_V3";//?
    String KEY_AD_FULLSCREEN_VIDEO_ID_V3 = "KEY_AD_FULLSCREEN_VIDEO_ID_V3";//全屏视频。好像没用到？
    String KEY_AD_SWITCH_V3 = "KEY_AD_SWITCH_V3";


    /**
     *付费开关
     */
    String KEY_PAY = "KEY_HUAWEI_PAY";
    /**
     * 美洽客服配置开关
     */
    String KEY_MQ_SERVER_URL = "KEY_MQ_SERVER_URL";
    /**
     * 新增多功能免费试用次数开关值
     */
    String KEY_MULTI_FUN_DATA = "KEY_MULTI_FUN_DATA";
    /**
     * 广告控制开关,根据版本号控制
     */
    String KEY_NO_AD_VERSION = "KEY_NO_AD_VERSION";
    /**
     * 穿山甲广告的appid
     */
    String KEY_AD_APP_ID = "KEY_AD_APP_ID";
    /**
     * 穿山甲开屏广告位id
     */
    String KEY_AD_SPLASH_ID = "KEY_AD_SPLASH_ID";
    /**
     * 穿山甲Banner广告位的id
     */
    String KEY_AD_BANNER_ID = "KEY_AD_BANNER_ID";
    /**
     * 穿山甲插屏广告的id
     *
     */
    String KEY_AD_INTERACTION_ID = "KEY_AD_INTERACTION_ID";
    /**
     * 穿山甲激励视频广告位的id
     */
    String KEY_AD_REWARD_VIDEO_ID = "KEY_AD_REWARD_VIDEO_ID";
    /**
     * 穿山甲全屏视频广告位id
     */
    String KEY_AD_FULLSCREEN_VIDEO_ID = "KEY_AD_FULLSCREEN_VIDEO_ID";

    /**
     * 穿山甲新插屏广告位id
     */
    String KEY_AD_NEW_INTERACTION_ID = "KEY_AD_NEW_INTERACTION_ID";

    /**
     * 穿山甲新插屏广告位id 全屏
     */
    String KEY_AD_NEW_INTERACTION_FULL_ID = "KEY_AD_NEW_INTERACTION_FULL_ID";

    /**
     * 穿山甲信息流广告位id
     */
    String KEY_AD_FLOW_ID = "KEY_AD_FLOW_ID";

    /**
     * 穿山甲Draw信息流广告位id
     */
    String KEY_AD_DRAW_ID = "KEY_AD_DRAW_ID";
    /**
     * 自定义参数，由研发自行解析
     */
    String KEY_CUSTOM_VALUE = "KEY_CUSTOM_VALUE";

    /**
     * 高级广告配置
     */
    String KEY_ADVANCED_LIST = "KEY_ADVANCED_LIST";


    /**
     * 微信支付类型的值
     */
    String KEY_PAYSTYLE = "KEY_PAYSTYLE";

    /**
     * 联系邮箱
     */
    String KEY_COMPANY_EMAIL = "KEY_COMPANY_EMAIL";

    /**
     * 显示个性化广告管理
     */
    String KEY_PERSONAL_SWITCH = "KEY_PERSONAL_SWITCH";

    /**
     * 归因上传开关
     */
    String KEY_CHANNEL_UPLOAD = "KEY_CHANNEL_UPLOAD";

    /**
     * vip模板开关
     */
    String KEY_VIP_TEMPLATE = "KEY_VIP_TEMPLATE";
    /**
     * 激励模式
     */
    String KEY_INCENTIVE_MODE = "KEY_INCENTIVE_MODE";

    /**
     * 支付按钮的显示
     * 支付展示：
     * 1. 正常（微信、支付宝都显示）
     * 2. 微信（只显示微信支付）
     * 3. 支付宝（只显示支付宝）
     *
     */
    String KEY_PAYCHANNEL = "KEY_PAYCHANNEL";


    /**
     * 微信支付的方式 1表示正常使用微信支付  0表示微信收钱吧支付,2表示用H5支付,3表示微信小程序支付
     */
    int WECHAT_PAY_TYPE_SQB = 0;
    int WECHAT_PAY_TYPE_H5 = 2;
    int WECHAT_PAY_TYPE_NORMAL = 1;
    int WECHAT_PAY_TYPE_MINI_APP = 3;

    String KEY_FEEDBACK = "KEY_FEEDBACK";


}
