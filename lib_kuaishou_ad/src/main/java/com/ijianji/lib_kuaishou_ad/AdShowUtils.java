package com.ijianji.lib_kuaishou_ad;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.text.TextUtils;
import android.util.Log;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;

import com.ijianji.lib_kuaishou_ad.manager.AdFullVideoManager;
import com.ijianji.lib_kuaishou_ad.manager.AdFeedManager;
import com.ijianji.lib_kuaishou_ad.manager.AdInterstitialManager;
import com.ijianji.lib_kuaishou_ad.manager.AdRewardManager;
import com.ijianji.lib_kuaishou_ad.manager.AdSplashManager;
import com.kwad.sdk.api.KsAdSDK;
import com.kwad.sdk.api.KsCustomController;
import com.kwad.sdk.api.KsInitCallback;
import com.kwad.sdk.api.SdkConfig;
import com.sy.lib_base_ad.SplashAdListener;

import java.util.List;

/**
 * 广告显示工具
 */
public class AdShowUtils {


    private static final String LOAD_CHAPIN = "LOAD_CHAPIN";
    private static final String LOAD_FEED = "LOAD_FEED";
    private static final String TAG = "AdShowUtils";

    private static volatile AdShowUtils instance;
    private static SharedPreferences sharedPreferences;
    private Context context;
    public AdConfig adConfig;

    //每次重新启动时 插屏广告不受显示逻辑的控制，必然弹出
    public boolean isLauncherLoadChaPinAd = true;
    public boolean isLauncherLoadFeedAd = true;
    private static boolean sInit;

    public static AdShowUtils getInstance() {
        if (instance == null) {
            synchronized (AdShowUtils.class) {
                if (instance == null) {
                    instance = new AdShowUtils();
                }
            }
        }
        return instance;
    }


    private AdShowUtils() {

    }


    /**
     * 判断广告是否初始化成功
     *
     * @return
     */
    public boolean isInitSuccess() {
        return sInit;
    }

    /**
     * 初始化本地存储
     */
    private void initSharedPreferences() {
        sharedPreferences = context.getSharedPreferences("AD_CONFIG_INFO", Context.MODE_PRIVATE);
    }

    /**
     * 初始化穿山甲广告sdk
     *
     * @param context
     * @param isDebug  是否是debug环境
     * @param adConfig 广告位相关信息
     */
    public void initAdConfig(Application context, Boolean isDebug, AdConfig adConfig, InitCallback initCallback) {
        this.context = context;
        if (adConfig == null) {
            throw new NullPointerException("adConfig Cannot be empty，please init adConfig");
        }
        this.adConfig = adConfig;
        initSharedPreferences();
        String appName = context.getApplicationInfo().name;

        if (!sInit) {
            KsAdSDK.init(context, new SdkConfig.Builder()
                    .appId(adConfig.getAdAppId())
                    .appName(appName)
                    .showNotification(true) // 是否展示下载通知栏
                    .debug(isDebug)
                    .customController(new KsCustomController() {
                        @Override
                        public boolean canReadLocation() {
                            return false;
                        }

                        @Override
                        public boolean canUsePhoneState() {
                            return false;
                        }

                        @Override
                        public boolean canUseMacAddress() {
                            return false;
                        }

                        @Override
                        public boolean canReadInstalledPackages() {
                            return false;
                        }
                    })
                    .setInitCallback(new KsInitCallback() {
                        @Override
                        public void onSuccess() {
                            sInit = true;
                            if (null != initCallback) {
                                initCallback.initState(true);
                            }
                            Log.e(TAG, "广告sdk初始化成功");
                        }

                        @Override
                        public void onFail(int code, String msg) {
                            Log.e(TAG, "广告sdk初始化失败：code" + code + "   msg" + msg);
                            if (null != initCallback) {
                                initCallback.initState(false);
                            }
                            sInit = true;
                        }
                    }).setStartCallback(new KsInitCallback() {
                        @Override
                        public void onSuccess() {
                            Log.i(TAG, "广告sdk启动成功");
                        }

                        @Override
                        public void onFail(int code, String msg) {
                            Log.i(TAG, "广告sdk启动失败" + msg);
                        }
                    })
                    .build());
            KsAdSDK.start();
            sInit = true;
        } else {
            if (null != initCallback) {
                initCallback.initState(KsAdSDK.sHasInit.get());
            }
        }
    }


    /**
     * 加载开屏广告
     *
     * @param activity
     * @param splashAdContainer 广告容器
     * @param splashAdId        广告位的id
     * @param splashAdListener  回调监听
     */
    public void loadSplashAd(FragmentActivity activity, FrameLayout splashAdContainer, String splashAdId, SplashAdListener splashAdListener) {
        if (!isInitSuccess()) {
            Log.e(TAG, "广告sdk未初始化成功");
            if (splashAdListener != null) {
                splashAdListener.jumpToMain();
            }
            return;
        }
        if (activity == null) {
            if (splashAdListener != null) {
                splashAdListener.jumpToMain();
            }
            return;
        }

        AdSplashManager adSplashManager = new AdSplashManager(activity, adConfig, splashAdContainer, splashAdListener);
        if (TextUtils.isEmpty(splashAdId)) {
            adSplashManager.loadSplashAd();
        } else {
            adSplashManager.loadSplashAd(splashAdId);
        }
    }

    /**
     * 加载开屏广告，使用默认配置AdConfig里配置的开屏广告位的id
     *
     * @param activity
     * @param splashAdListener
     */
    public void loadSplashAd(FragmentActivity activity, FrameLayout splashAdContainer, SplashAdListener splashAdListener) {
        loadSplashAd(activity, splashAdContainer, adConfig.getSplashId(), splashAdListener);
    }


    private void logD(String content) {
        Log.d("AdShowUtils", content);
    }

    private void logE(String content) {
        Log.d("AdShowUtils", content);
    }


    public void loadFeedAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, FragmentActivity activity,
                           String bannerTag, FrameLayout mExpressContainer) {
        loadFeedAd(isUseInsideJudge, adSwitchStatus, isVip, activity, bannerTag, adConfig.getInformationFlowId(), mExpressContainer, null);
    }


    /**
     * 加载banner广告，不受内部任何逻辑控制，加载一次展示一次，显示逻辑需要外部进行控制
     *
     * @param activity
     * @param feedTag
     * @param mExpressContainer
     */
    public void loadFeedAd(FragmentActivity activity, String feedTag, FrameLayout mExpressContainer) {
        loadFeedAd(false, false, false, activity, feedTag, adConfig.getInformationFlowId(), mExpressContainer, null);
    }


    public void loadFeedAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, FragmentActivity activity, String feedTag,
                           String feedAdId, FrameLayout mExpressContainer, AdCloseListener listener) {
        if (activity == null) {
            if (null != listener) {
                listener.onAdError();
            }
            return;
        }
        if (!isInitSuccess()) {
            if (null != listener) {
                listener.onAdError();
            }
            return;
        }
        if (TextUtils.isEmpty(feedTag)) {
            logD("-----------------必须设置广告的tag且不能为空字符串-------------------");
            if (null != listener) {
                listener.onAdError();
            }
            return;
        }
        //如果设置使用内部判断，则判断广告开关是否打开，以及是否是vip等
        if (isUseInsideJudge) {
            if (!adSwitchStatus) {
                logD("广告开关没有打开------------>不加载信息流广告");
                if (null != listener) {
                    listener.onAdError();
                }
                return;
            }
            if (isVip) {
                logD("用户是Vip------------>不加载信息流广告");
                if (null != listener) {
                    listener.onAdError();
                }
                if (mExpressContainer != null) {
                    mExpressContainer.removeAllViews();
                }
                return;
            }
            if (isLauncherLoadFeedAd) {
                isLauncherLoadFeedAd = false;
            } else {
                if (!canLoadFeed(feedTag)) {
                    Log.d(TAG, "没有达到广告间隔时间------------>不加载信息流广告");
                    if (null != listener) {
                        listener.onAdError();
                    }
                    return;
                }
            }
        }
        if (TextUtils.isEmpty(feedAdId)) {
            if (null != listener) {
                listener.onAdError();
            }
            return;
        }
        if (mExpressContainer == null) {
            if (null != listener) {
                listener.onAdError();
            }
            return;
        }

        AdFeedManager adFeedManager = new AdFeedManager(activity, adConfig, listener);
        adFeedManager.requestFeedAd(mExpressContainer);
        saveShowFeedTime(feedTag);
    }


    /**
     * 加载插屏广告
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus   广告开关的状态
     * @param isVip            是否是vip
     * @param activity
     * @param tag
     */
    public void loadInteractionAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, FragmentActivity activity, String tag) {
        loadInteractionAd(isUseInsideJudge, adSwitchStatus, isVip, activity, adConfig.getInteractionExpressId(),
                tag, adConfig.getInteractionAdWidth(), adConfig.getInteractionAdHeight(), null);
    }

    public void loadInteractionAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, FragmentActivity activity, String interactionId, String tag) {
        loadInteractionAd(isUseInsideJudge, adSwitchStatus, isVip, activity, interactionId,
                tag, adConfig.getInteractionAdWidth(), adConfig.getInteractionAdHeight(), null);
    }

    public void loadInteractionAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, FragmentActivity activity, String interactionId, String tag, AdShowUtils.FullScreenVideoAdInteractionListener listener) {
        loadInteractionAd(isUseInsideJudge, adSwitchStatus, isVip, activity, interactionId,
                tag, adConfig.getInteractionAdWidth(), adConfig.getInteractionAdHeight(), listener);
    }

    /**
     * 加载插屏广告，不受任何控制，调用一次显示一次
     *
     * @param activity
     * @param tag      广告的tag，销毁时要传入一样的tag进行销毁
     */
    public void loadInteractionAd(FragmentActivity activity, String tag) {
        loadInteractionAd(false, false, false, activity, adConfig.getInteractionExpressId(),
                tag, adConfig.getInteractionAdWidth(), adConfig.getInteractionAdHeight(), null);
    }

    /**
     * 加载插屏广告，需要加载多个插屏广告的场景使用
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus   广告开关的状态
     * @param isVip            是否是vip
     * @param activity         需要显示界面的activity
     * @param interactionAdId  插屏广告的id
     * @param tag              标识当前插屏广告的tag 重要！！！
     * @param width            插屏广告的宽度
     * @param height           插屏广告的高度
     */
    public void loadInteractionAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip,
                                  FragmentActivity activity, String interactionAdId, String tag, float width, float height, AdShowUtils.FullScreenVideoAdInteractionListener listener) {
        if (activity == null) {
            if (null != listener) {
                listener.onAdLoadError();
            }
            return;
        }
        if (!isInitSuccess()) {
            if (null != listener) {
                listener.onAdLoadError();
            }
            return;
        }
        if (isUseInsideJudge) {
            if (!adSwitchStatus) {
                Log.d(TAG, "广告开关没有打开------------>不加载插屏广告");
                if (null != listener) {
                    listener.onAdLoadError();
                }
                return;
            }
            if (isVip) {
                Log.d(TAG, "用户是Vip------------>不加载插屏广告");
                if (null != listener) {
                    listener.onAdLoadError();
                }
                return;
            }
            if (isLauncherLoadChaPinAd) {
                isLauncherLoadChaPinAd = false;
            } else {
                if (!canLoadChaPing(tag)) {
                    Log.d(TAG, "没有达到广告间隔时间------------>不加载插屏广告");
                    if (null != listener) {
                        listener.onAdLoadError();
                    }
                    return;
                }
            }
        }

        AdInterstitialManager adInterstitialManager = new AdInterstitialManager(activity, adConfig, listener);
        if (TextUtils.isEmpty(interactionAdId)) {
            adInterstitialManager.requestInterstitialAd();
        } else {
            adInterstitialManager.requestInterstitialAd(interactionAdId);
        }
        saveShowCpTime(tag);
    }


    /**
     * 加载默认的广告位id的全屏视频，默认竖屏,默认不需要回调
     * 默认不需要内部控制展示逻辑 比如vip不展示之类的逻辑
     *
     * @param activity
     */
    public void loadFullScreenVideoAd(FragmentActivity activity) {
        loadFullScreenVideoAd(false, false, false,
                activity, adConfig.getFullScreenVideoId(), null);
    }

    /**
     * 加载默认广告id的全屏视频广告，默认竖屏需要回调
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus   广告开关的状态
     * @param isVip            是否是vip
     * @param activity
     * @param listener
     */
    public void loadFullScreenVideoAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip,
                                      FragmentActivity activity, FullScreenVideoAdInteractionListener listener) {
        loadFullScreenVideoAd(isUseInsideJudge, adSwitchStatus, isVip, activity,
                adConfig.getFullScreenVideoId(), listener);
    }

    /**
     * 加载全屏视频广告
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus   广告开关的状态
     * @param isVip            是否是vip
     * @param activity         activity
     * @param fullAdId         广告位id
     * @param listener         视频广告展示操作相关回调
     */
    public void loadFullScreenVideoAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip,
                                      FragmentActivity activity, String fullAdId,
                                      FullScreenVideoAdInteractionListener listener) {
        if (activity == null) {
            return;
        }
        if (!isInitSuccess()) {
            return;
        }
        if (isUseInsideJudge) {
            if (!adSwitchStatus) {
                Log.d(TAG, "广告开关没有打开------------>不加载全屏视频广告");
                return;
            }
            if (isVip) {
                Log.d(TAG, "用户是Vip------------>不加载全屏视频广告");
                return;
            }
        }

        AdFullVideoManager adFullVideoManager = new AdFullVideoManager(activity, adConfig, listener);
        if (TextUtils.isEmpty(fullAdId)) {
            adFullVideoManager.requestFullScreenAd();
        } else {
            adFullVideoManager.requestFullScreenAd(fullAdId);
        }
    }


    /**
     * 加载激励视频广告 部分参数传递默认的
     *
     * @param activity
     * @param listener
     */
    public void loadRewardVideoAd(FragmentActivity activity, RewardAdInteractionListener listener) {
        loadRewardVideoAd(false, false, false, activity, adConfig.getRewardVideoId(), listener);
    }

    public void loadRewardVideoAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, FragmentActivity activity, RewardAdInteractionListener listener) {
        loadRewardVideoAd(isUseInsideJudge, adSwitchStatus, isVip, activity, adConfig.getRewardVideoId(), listener);
    }

    /**
     * 加载激励视频广告
     */
    public void loadRewardVideoAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, FragmentActivity activity, String rewardVideoId, AdShowUtils.RewardAdInteractionListener listener) {
        if (activity == null) {
            if (listener != null) {
                listener.onAdLoadError();
            }
            return;
        }
        if (!isInitSuccess()) {
            if (listener != null) {
                listener.onAdLoadError();
            }
            return;
        }

        if (isUseInsideJudge) {
            if (!adSwitchStatus) {
                Log.d(TAG, "广告开关没有打开------------>不加载激励视频广告");
                if (listener != null) {
                    listener.onAdLoadError();
                }
                return;
            }
            if (isVip) {
                Log.d(TAG, "用户是Vip------------>不加载激励视频广告");
                if (listener != null) {
                    listener.onAdLoadError();
                }
                return;
            }
        }

        AdRewardManager adRewardManager = new AdRewardManager(activity, adConfig, listener);
        if (TextUtils.isEmpty(rewardVideoId)) {
            adRewardManager.requestRewardAd();
        } else {
            adRewardManager.requestRewardAd(rewardVideoId);
        }
    }


    /**
     * 广告位参数构造器
     */
    public static class AdConfigBuilder {
        /**
         * 广告媒体的id
         */
        private String adAppId = "";
        /**
         * 开屏广告位id
         */
        private String splashId = "";
        /**
         * 插屏广告位id
         */
        private String interactionExpressId = "";
        /**
         * 信息流广告位id
         */
        private String informationFlowId = "";
        /**
         * banner广告的广告位id
         */
        private String bannerId = "";
        /**
         * 全屏视频的广告位id
         */
        private String fullScreenVideoId = "";
        /**
         * 激励视频的广告位id
         */
        private String rewardVideoId = "";

        /**
         * banner广告的的宽度 单位dp，根据后台广告位选择的尺寸来进行配置，
         * 不配置则默认为600，但可能会显示有问题
         */
        private float bannerWidth = 600;
        /**
         * banner广告的的高度 单位dp，根据后台广告位选择的尺寸来进行配置，
         * 不配置则默认为90，但可能会显示有问题
         */
        private float bannerHeight = 90;

        /**
         * 插屏广告的的宽度 单位dp，根据后台广告位选择的尺寸来进行配置，
         * 不配置则默认为300，但可能会显示有问题
         */
        private float interactionAdWidth = 300;
        /**
         * 插屏广告的的高度 单位dp，根据后台广告位选择的尺寸来进行配置，
         * 不配置则默认为450，但可能会显示有问题
         */
        private float interactionAdHeight = 450;


        /**
         * 插屏广告的间隔时间默认为180s 也就是主页重现后，单位秒
         * 需要判断和上一次展示广告的时间是否大于了设置的值 是则重新请求广告
         */
        private int interactionIntervalTime = 150;

        /**
         * 在banner被用户手动关闭后，间隔三分钟重新触发banner广告进行展示
         */
        private int bannerIntervalTime = 180;

        /**
         * 开屏广告加载的超时时间 默认为3秒钟，单位为毫秒
         */
        private int splashAdTimeOut = 3000;


        public AdConfigBuilder setAdAppId(String adAppId) {
            this.adAppId = adAppId;
            return this;
        }

        public AdConfigBuilder setSplashId(String splashId) {
            this.splashId = splashId;
            return this;
        }

        public AdConfigBuilder setInteractionExpressId(String interactionExpressId) {
            this.interactionExpressId = interactionExpressId;
            return this;
        }

        public AdConfigBuilder setBannerId(String bannerId) {
            this.bannerId = bannerId;
            return this;
        }

        public AdConfigBuilder setFullScreenVideoId(String fullScreenVideoId) {
            this.fullScreenVideoId = fullScreenVideoId;
            return this;
        }

        public AdConfigBuilder setRewardVideoId(String rewardVideoId) {
            this.rewardVideoId = rewardVideoId;
            return this;
        }

        public AdConfigBuilder setBannerHeight(float bannerHeight) {
            this.bannerHeight = bannerHeight;
            return this;
        }

        public AdConfigBuilder setBannerWidth(float bannerWidth) {
            this.bannerWidth = bannerWidth;
            return this;
        }

        public AdConfigBuilder setInteractionAdWidth(float interactionAdWidth) {
            this.interactionAdWidth = interactionAdWidth;
            return this;
        }

        public AdConfigBuilder setInteractionAdHeight(float interactionAdHeight) {
            this.interactionAdHeight = interactionAdHeight;
            return this;
        }


        /**
         * 设置插屏广告显示的间隔时间
         *
         * @param interactionIntervalTime
         * @return
         */
        public AdConfigBuilder setInteractionIntervalTime(int interactionIntervalTime) {
            this.interactionIntervalTime = interactionIntervalTime;
            return this;
        }

        /**
         * 设置banner广告被关闭后重新展示的间隔时间
         *
         * @param bannerIntervalTime
         * @return
         */
        public AdConfigBuilder setBannerIntervalTime(int bannerIntervalTime) {
            this.bannerIntervalTime = bannerIntervalTime;
            return this;
        }

        /**
         * 设置开屏广告的超时时间
         *
         * @param splashAdTimeOut
         * @return
         */
        public AdConfigBuilder setSplashAdTimeOut(int splashAdTimeOut) {
            this.splashAdTimeOut = splashAdTimeOut;
            return this;
        }

        public AdConfig builder() {
            return new AdConfig(this);
        }

        protected String getAdAppId() {
            return adAppId;
        }

        protected String getSplashId() {
            return splashId;
        }

        protected String getInteractionExpressId() {
            return interactionExpressId;
        }

        protected String getBannerId() {
            return bannerId;
        }

        protected String getFullScreenVideoId() {
            return fullScreenVideoId;
        }

        protected String getRewardVideoId() {
            return rewardVideoId;
        }

        protected float getBannerWidth() {
            return bannerWidth;
        }

        protected float getBannerHeight() {
            return bannerHeight;
        }

        protected float getInteractionAdWidth() {
            return interactionAdWidth;
        }

        protected float getInteractionAdHeight() {
            return interactionAdHeight;
        }

        protected int getInteractionIntervalTime() {
            return interactionIntervalTime;
        }

        protected int getBannerIntervalTime() {
            return bannerIntervalTime;
        }

        protected int getSplashAdTimeOut() {
            return splashAdTimeOut;
        }

        public AdConfigBuilder setInformationFlowId(String informationFlowId) {
            this.informationFlowId = informationFlowId;
            return this;
        }

        public String getInformationFlowId() {
            return informationFlowId;
        }

        /**
         * 测试广告位
         *
         * @return
         */
        public AdConfigBuilder builderTestConfig() {
            adAppId = "997300002";
            splashId = "9973000007";
            interactionExpressId = "9973000009";
            rewardVideoId = "9973000001";
            fullScreenVideoId = "9973000008";
            //信息流上图下文-精简
            informationFlowId = "9973000006";
            //信息流上文下图 - 精简
            informationFlowId = "9973000005";
            //信息流上图下文
            informationFlowId = "9973000004";
            //信息流-上文下图
            informationFlowId = "9973000003";
            bannerId = "";
            return this;
        }
    }


    private boolean canLoadChaPing(String tag) {
        if (sharedPreferences == null) {
            return true;
        }
        long saveTime = sharedPreferences.getLong(LOAD_CHAPIN + tag, 0);
        long currentTime = System.currentTimeMillis();
        long chazhi = (currentTime - saveTime) / 1000;//秒数
        if (chazhi >= adConfig.getInteractionIntervalTime()) {
            logD("当前的时间差值大于" + adConfig.getInteractionIntervalTime() + "秒钟显示tag为：" + tag + "插屏广告------》" + chazhi);
            return true;
        } else {
            logD("当前的时间差值小于" + adConfig.getInteractionIntervalTime() + "秒钟不显示tag为：" + tag + "插屏广告------》" + chazhi);
            return false;
        }
    }

    private boolean canLoadFeed(String tag) {
        if (sharedPreferences == null) {
            return true;
        }
        long saveTime = sharedPreferences.getLong(LOAD_FEED + tag, 0);
        long currentTime = System.currentTimeMillis();
        long chazhi = (currentTime - saveTime) / 1000;//秒数
        if (chazhi >= adConfig.getBannerIntervalTime()) {
            logD("当前的时间差值大于" + adConfig.getBannerIntervalTime() + "秒钟显示tag为：" + tag + "信息流广告------》" + chazhi);
            return true;
        } else {
            logD("当前的时间差值小于" + adConfig.getBannerIntervalTime() + "秒钟不显示tag为：" + tag + "信息流广告------》" + chazhi);
            return false;
        }
    }


    /**
     * 更新插屏加载时间
     *
     * @return
     */
    private void saveShowFeedTime(String tag) {
        if (sharedPreferences != null) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putLong(LOAD_FEED + tag, System.currentTimeMillis());
            editor.commit();
        }
    }


    /**
     * 更新插屏加载时间
     *
     * @return
     */
    private void saveShowCpTime(String tag) {
        if (sharedPreferences != null) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putLong(LOAD_CHAPIN + tag, System.currentTimeMillis());
            editor.commit();
        }
    }

    public interface AdCloseListener {
        void onAdClose();

        void onAdError();
    }

    /**
     * 全屏视频广告相关的回调
     */
    public interface FullScreenVideoAdInteractionListener {

        void onAdLoadError();

        void onAdShow();

        void onAdVideoClick();

        void onAdClose();

        void onVideoComplete();

        void onSkippedVideo();

        void onVideoError();
    }

    /**
     * 激励视频广告相关的回调
     */
    public interface RewardAdInteractionListener {

        void onAdLoadError();

        void onAdShow();

        void onAdVideoClick();

        void onAdClose();

        /**
         * 视频播放完毕时回调 点击跳过是不回调的
         */
        void onVideoComplete();

        void onVideoError();

        /**
         * 这里可以判断是否让用户使用功能等 视频如果看了3/4以上，不用看完也是可以发放奖励的
         */
        void onRewardVerify();

        void onSkippedVideo();
    }

    private void showShort(String content) {
        Toast.makeText(context, content, Toast.LENGTH_SHORT).show();
    }


}
