package com.ijianji.libgdtad;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;

import com.qq.e.ads.banner2.UnifiedBannerADListener;
import com.qq.e.ads.banner2.UnifiedBannerView;
import com.qq.e.ads.interstitial2.UnifiedInterstitialAD;
import com.qq.e.ads.interstitial2.UnifiedInterstitialADListener;
import com.qq.e.ads.rewardvideo.RewardVideoAD;
import com.qq.e.ads.rewardvideo.RewardVideoADListener;
import com.qq.e.ads.rewardvideo.ServerSideVerificationOptions;
import com.qq.e.ads.splash.SplashAD;
import com.qq.e.ads.splash.SplashADListener;
import com.qq.e.comm.managers.GDTAdSdk;
import com.qq.e.comm.managers.setting.GlobalSetting;
import com.qq.e.comm.managers.status.SDKStatus;
import com.qq.e.comm.util.AdError;
import com.sy.lib_base_ad.SplashAdListener;

import java.util.HashMap;
import java.util.Map;

/**
 * 广告显示工具
 */
public class AdShowUtils implements ISplashLifecycleImpl {


    private static final String LOAD_CHAPIN = "LOAD_CHAPIN";
    private static final String LOAD_BANNER = "LOAD_BANNER";
    private static final String LOAD_FEED = "LOAD_FEED";
    private static final String TAG = "AdShowUtils";

    private static volatile AdShowUtils instance;
    private static SharedPreferences sharedPreferences;
    private Context context;
    private boolean adInitSuccess = false;
    private AdConfig adConfig;

    //每次重新启动时 插屏广告不受显示逻辑的控制，必然弹出
    public boolean isLauncherLoadChaPinAd = true;
    public boolean isLauncherLoadBannerAd = true;
    public boolean isLauncherLoadFeedAd = true;
    /**
     * 存放各个页面展示的banner广告，在界面销毁时 广告需要销毁
     * key为当前广告页的tag 一定不能相同 ，不然TTNativeExpressAd对象被替换
     * 然后没有销毁，防止activity内存泄漏
     */
    private final Map<String, UnifiedBannerView> bannerMap = new HashMap<>();
    /**
     * 存放各个页面展示的插屏广告，在界面销毁时 广告需要销毁
     * key为当前广告页的tag 一定不能相同 ，不然TTNativeExpressAd对象被替换
     * 然后没有销毁，防止activity内存泄漏
     */
    private final Map<String, UnifiedInterstitialAD> interactionAdMap = new HashMap<>();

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

    public boolean canJump = false;
    //保存这次请求的启动页
    private FragmentActivity splashActivity;
    private SplashAdListener splashAdListener;
    private SplashAD splashAD;
    private RewardVideoAD rewardVideoAD;


    private AdShowUtils() {

    }


    /**
     * 初始化本地存储
     */
    private void initSharedPreferences() {
        sharedPreferences = context.getSharedPreferences("AD_CONFIG_INFO", Context.MODE_PRIVATE);
    }


    /**
     * 获取当前的广告配置
     *
     * @return
     */
    public AdConfig getAdConfig() {
        return adConfig;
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
            adInitSuccess = false;
            if (null != initCallback) {
                initCallback.initState(false);
            }
            return;
        }
        this.adConfig = adConfig;
        initSharedPreferences();
        GDTAdSdk.initWithoutStart(context, adConfig.getAdAppId()); // 该接口不会采集用户信息

        GlobalSetting.setPersonalizedState(0);
        HashMap<String, Boolean> params = new HashMap<>();
        params.put("ssid", false);
        params.put("bssid", false);
        params.put("mac_address", false);
        params.put("android_id", false);
        params.put("device_id", false);
        params.put("wipaddr", false);
        GlobalSetting.setAgreeReadPrivacyInfo(params);
        GlobalSetting.setEnableCollectAppInstallStatus(false);
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
//            String processName = getProcessName(context);
//            String packageName = context.getPackageName();
//            if (!packageName.equals(processName)) {
//                WebView.setDataDirectorySuffix(processName);
//            }
//        }

        // 调用initWithoutStart后请尽快调用start，否则可能影响广告填充，造成收入下降
        GDTAdSdk.start(new GDTAdSdk.OnStartListener() {
            @Override
            public void onStartSuccess() {
                // 推荐开发者在onStartSuccess回调后开始拉广告
                adInitSuccess = true;
                Log.d(TAG, "------------------------广点通广告sdk初始化成功 版本号：" + SDKStatus.getIntegrationSDKVersion() + "-------------------------");
                if (null != initCallback) {
                    initCallback.initState(true);
                }
            }

            @Override
            public void onStartFailed(Exception e) {
                adInitSuccess = false;
                Log.d(TAG, "------------------------广点通广告sdk初始化失败 版本号：" + SDKStatus.getIntegrationSDKVersion() + "-------------------------");
                if (null != initCallback) {
                    initCallback.initState(false);
                }
            }
        });
    }

    private String getProcessName(Context context) {
        if (context == null) return null;
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningAppProcessInfo processInfo : manager.getRunningAppProcesses()) {
            if (processInfo.pid == android.os.Process.myPid()) {
                return processInfo.processName;
            }
        }
        return null;
    }

    /**
     * 加载开屏广告
     *
     * @param activity
     * @param mSplashContainer 开屏广告view的展示容器
     * @param splashAdId       广告位的id
     * @param splashAdListener 回调监听
     */
    public void loadSplashAd(FragmentActivity activity, FrameLayout mSplashContainer, String splashAdId, SplashAdListener splashAdListener) {
        if (splashActivity != null) {
            //防止多次启动造成多次加载被覆盖的问题
            if (splashAdListener != null) {
                splashAdListener.jumpToMain();
            }
            return;
        }
        if (!isInitSuccess()) {
            Log.e(TAG, "广告sdk未初始化成功");
            if (splashAdListener != null) {
                splashAdListener.jumpToMain();
            }
            return;
        }
        splashActivity = activity;
        this.splashAdListener = splashAdListener;
        canJump = false;
        //将当前的activity添加到
        activity.getLifecycle().addObserver(this);
        SplashADListener adListener = new SplashADListener() {
            @Override
            public void onADDismissed() {
                next(splashAdListener);
                Log.d(TAG, "广告加载-----onADDismissed--------》");
            }

            @Override
            public void onNoAD(AdError adError) {
                if (splashAdListener != null) {
                    splashAdListener.jumpToMain();
                }
                Log.d(TAG, "广告加载----onNoAD---------》" + adError.getErrorMsg() + "---" + adError.getErrorCode());
            }

            @Override
            public void onADPresent() {
                Log.d(TAG, "广告加载-----onADPresent--------》");
            }

            @Override
            public void onADClicked() {
                Log.d(TAG, "广告加载-----onADClicked--------》");
            }

            @Override
            public void onADTick(long millisUntilFinished) {
                Log.d(TAG, "广告加载-----onADTick--------》" + millisUntilFinished);
            }

            @Override
            public void onADExposure() {
                Log.d(TAG, "广告加载-----onADExposure--------》");
            }

            @Override
            public void onADLoaded(long l) {
                Log.d(TAG, "广告加载-----onADLoaded--------》" + l);
                if (null != splashAD){
                    splashAD.showAd(mSplashContainer);
                }
                if (splashAdListener != null) {
                    splashAdListener.onAdShow();
                }
            }

        };
        splashAD = new SplashAD(activity, splashAdId, adListener);
        splashAD.fetchAdOnly();
//        splashAD.fetchAndShowIn(mSplashContainer);
    }

    /**
     * 加载开屏广告，使用默认配置AdConfig里配置的开屏广告位的id
     *
     * @param activity
     * @param mSplashContainer
     * @param splashAdListener
     */
    public void loadSplashAd(FragmentActivity activity, FrameLayout mSplashContainer, SplashAdListener splashAdListener) {
        loadSplashAd(activity, mSplashContainer, adConfig.getSplashId(), splashAdListener);
    }


    /**
     * 加载默认参数的banner广告
     *
     * @param isUseInsideJudge  是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus    广告开关的状态
     * @param isVip             是否是vip
     * @param activity
     * @param bannerTag         当前广告为的tag，可以自己随意设置，但是在界面销毁时需要传入对应的tag去销毁广告对象，不然会内存泄漏
     * @param mExpressContainer banner广告的容器
     */
    public void loadBannerAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, Activity activity, String bannerTag, FrameLayout mExpressContainer) {
        loadBannerAd(isUseInsideJudge, adSwitchStatus, isVip, activity, bannerTag, adConfig.getBannerId(), mExpressContainer);
    }


    /**
     * 加载banner广告，不受内部任何逻辑控制，加载一次展示一次，显示逻辑需要外部进行控制
     *
     * @param activity
     * @param bannerTag
     * @param mExpressContainer
     */
    public void loadBannerAd(Activity activity, String bannerTag, FrameLayout mExpressContainer) {
        loadBannerAd(false, false, false, activity, bannerTag, adConfig.getBannerId(), mExpressContainer);
    }


    /**
     * 多广告位加载banner广告时 需要传入广告位id，请求款高等数据
     *
     * @param isUseInsideJudge  是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus    广告开关的状态
     * @param isVip             是否是vip
     * @param activity
     * @param bannerTag         当前广告为的tag，可以自己随意设置，但是在界面销毁时需要传入对应的tag去销毁广告对象，不然会内存泄漏
     * @param bannerAdId        广告位id
     * @param mExpressContainer banner广告的容器
     */
    public void loadBannerAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, Activity activity, String bannerTag,
                             String bannerAdId, FrameLayout mExpressContainer) {
        if (activity == null) {
            return;
        }
        if (!isInitSuccess()) {
            return;
        }
        //如果设置使用内部判断，则判断广告开关是否打开，以及是否是vip等
        if (isUseInsideJudge) {
            if (!adSwitchStatus) {
                Log.d(TAG, "广告开关没有打开------------>不加载Banner广告");
                return;
            }
            if (isVip) {
                Log.d(TAG, "用户是Vip------------>不加载Banner广告");
                if (mExpressContainer != null) {
                    mExpressContainer.removeAllViews();
                }
                return;
            }
            if (isLauncherLoadBannerAd) {
                isLauncherLoadBannerAd = false;
            } else {
                if (!canLoadBanner(bannerTag)) {
                    Log.d(TAG, "没有达到广告间隔时间------------>不加载Banner广告");
                    return;
                }
            }
        }
        if (TextUtils.isEmpty(bannerAdId)) {
            return;
        }
        if (activity == null || mExpressContainer == null) {
            return;
        }
        mExpressContainer.removeAllViews();
        try {
            UnifiedBannerADListener listener = new UnifiedBannerADListener() {
                @Override
                public void onNoAD(AdError adError) {
                    Log.d(TAG, "banner加载失败：" + adError.getErrorCode() + "---" + adError.getErrorMsg());
                    if (mExpressContainer != null) {
                        mExpressContainer.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onADReceive() {
                    saveShowBannerTime(bannerTag);
                }

                @Override
                public void onADExposure() {

                }

                @Override
                public void onADClosed() {
                    mExpressContainer.removeAllViews();
                    destroyBanner(bannerTag);
                }

                @Override
                public void onADClicked() {

                }

                @Override
                public void onADLeftApplication() {

                }


            };
            UnifiedBannerView bannerView = new UnifiedBannerView(activity, bannerAdId, listener);
            mExpressContainer.addView(bannerView, getUnifiedBannerLayoutParams(activity));
            bannerMap.put(bannerTag, bannerView);
            bannerView.loadAD();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private FrameLayout.LayoutParams getUnifiedBannerLayoutParams(Activity activity) {
        Point screenSize = new Point();
        activity.getWindowManager().getDefaultDisplay().getSize(screenSize);
        return new FrameLayout.LayoutParams(screenSize.x, Math.round(screenSize.x / 6.4F));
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

        AdFeedManager adFeedManager = new AdFeedManager(activity, feedAdId, listener);
        adFeedManager.refreshAd(mExpressContainer);
        saveShowFeedTime(feedTag);
    }

    /**
     * 加载开屏广告
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus   广告开关的状态
     * @param isVip            是否是vip
     * @param activity
     * @param tag
     */
    public void loadInteractionAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, Activity activity, String tag) {
        loadInteractionAd(isUseInsideJudge, adSwitchStatus, isVip, activity, adConfig.getInteractionExpressId(), tag, null);
    }

    /**
     * 加载插屏广告，不受任何控制，调用一次显示一次
     *
     * @param activity
     * @param tag      广告的tag，销毁时要传入一样的tag进行销毁
     */
    public void loadInteractionAd(Activity activity, String tag) {
        loadInteractionAd(false, false, false, activity, adConfig.getInteractionExpressId(), tag, null);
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
     */
    public void loadInteractionAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip,
                                  Activity activity, String interactionAdId, String tag, FullScreenVideoAdInteractionListener listener) {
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
        UnifiedInterstitialADListener aDListener = new UnifiedInterstitialADListener() {
            @Override
            public void onADReceive() {
                Log.d(TAG, "插屏广告加载：-----------onADReceive---------------》");
            }

            @Override
            public void onVideoCached() {
                Log.d(TAG, "插屏广告加载：-----------onVideoCached---------------》");
            }

            @Override
            public void onNoAD(AdError adError) {
                if (null != listener) {
                    listener.onAdLoadError();
                }
                Log.d(TAG, "插屏广告加载：-------onNoAD-------------------》" + adError.getErrorMsg() + "----" + adError.getErrorCode());
            }

            @Override
            public void onADOpened() {
                Log.d(TAG, "插屏广告加载：----------onADOpened----------------》");
                if (null != listener) {
                    listener.onAdShow();
                }
            }

            @Override
            public void onADExposure() {
                Log.d(TAG, "插屏广告加载：------------------onADExposure--------》");
            }

            @Override
            public void onADClicked() {
                Log.d(TAG, "插屏广告加载：-----------onADClicked---------------》");
                if (null != listener) {
                    listener.onAdVideoClick();
                }
            }

            @Override
            public void onADLeftApplication() {
                Log.d(TAG, "插屏广告加载：-------------onADLeftApplication-------------》");
            }

            @Override
            public void onADClosed() {
                Log.d(TAG, "插屏广告加载：----------onADClosed----------------》");
                if (null != listener) {
                    listener.onAdClose();
                }
                destroyInteractionAd(tag);
            }

            @Override
            public void onRenderSuccess() {
                //demo建议在这以后才调用显示方法
                Log.d(TAG, "插屏广告加载：----------渲染完成----------------》");
                loadUnifiedInterstitialAdByTag(tag);
            }

            @Override
            public void onRenderFail() {
                if (null != listener) {
                    listener.onVideoError();
                }
            }
        };
        UnifiedInterstitialAD unifiedInterstitialAD = new UnifiedInterstitialAD(activity, interactionAdId, aDListener);
        interactionAdMap.put(tag, unifiedInterstitialAD);
        unifiedInterstitialAD.loadAD();
    }

    private boolean isInitSuccess() {
        return adInitSuccess;
    }


    private void loadUnifiedInterstitialAdByTag(String tag) {
        UnifiedInterstitialAD interstitialAD = interactionAdMap.get(tag);
        if (interstitialAD != null) {
            interstitialAD.show();
        }
        saveShowCpTime(tag);
    }


    /**
     * 加载激励视频广告 部分参数传递默认的
     *
     * @param activity
     * @param listener
     */
    public void loadRewardVideoAd(Activity activity, RewardAdInteractionListener listener) {
        loadRewardVideoAd(false, false, false, activity, adConfig.getRewardVideoId(), "", "", true, listener);
    }

    public void loadRewardVideoAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, Activity activity, RewardAdInteractionListener listener) {
        loadRewardVideoAd(isUseInsideJudge, adSwitchStatus, isVip, activity, adConfig.getRewardVideoId(), "", "", true, listener);
    }


    public void loadRewardVideoAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, Activity activity, String rewardId, RewardAdInteractionListener listener) {
        loadRewardVideoAd(isUseInsideJudge, adSwitchStatus, isVip, activity, rewardId, "", "", true, listener);
    }


    /**
     * 加载激励视频广告  需要传递一些详细参数，
     *
     * @param activity
     * @param rewardAdId 广告位id
     * @param userId     如果需要验证奖励 则需要设置
     * @param rewardName 奖励或奖品的名称 验证奖励使用，不验证可以传空
     * @param listener   回调
     */
    public void loadRewardVideoAd(boolean isUseInsideJudge, boolean adSwitchStatus, boolean isVip, Activity activity, String rewardAdId, String userId,
                                  String rewardName, boolean isOpenVolume, RewardAdInteractionListener listener) {
        if (activity == null) {
            if (listener != null) {
                listener.onError(-1000, "本地条件判断不加载激励视频");
            }
            return;
        }
        if (!isInitSuccess()) {
            if (listener != null) {
                listener.onError(-1000, "本地条件判断不加载激励视频");
            }
            return;
        }

        if (isUseInsideJudge) {
            if (!adSwitchStatus) {
                Log.d(TAG, "广告开关没有打开------------>不加载激励视频广告");
                if (listener != null) {
                    listener.onError(-1000, "本地条件判断不加载激励视频");
                }
                return;
            }
            if (isVip) {
                Log.d(TAG, "用户是Vip------------>不加载激励视频广告");
                if (listener != null) {
                    listener.onError(-1000, "本地条件判断不加载激励视频");
                }
                return;
            }
        }

        if (rewardVideoAD != null) {
            if (listener != null) {
                listener.onError(-1000, "本地条件判断不加载激励视频");
            }
            return;
        }
        RewardVideoADListener rewardVideoADListener = new RewardVideoADListener() {
            @Override
            public void onADLoad() {
                if (listener != null) {
                    listener.onADLoad();
                }
            }

            @Override
            public void onVideoCached() {
                if (listener != null) {
                    listener.onVideoCached();
                }
                if (rewardVideoAD != null) {
                    rewardVideoAD.showAD();
                }
            }

            @Override
            public void onADShow() {
                if (listener != null) {
                    listener.onADShow();
                }
            }

            @Override
            public void onADExpose() {
                if (listener != null) {
                    listener.onADExpose();
                }
            }

            @Override
            public void onReward(Map<String, Object> map) {
                if (listener != null) {
                    listener.onReward(map);
                }
            }

            @Override
            public void onADClick() {
                if (listener != null) {
                    listener.onADClick();
                }
            }

            @Override
            public void onVideoComplete() {
                if (listener != null) {
                    listener.onVideoComplete();
                }
            }

            @Override
            public void onADClose() {
                if (listener != null) {
                    listener.onADClose();
                }
                rewardVideoAD = null;
            }

            @Override
            public void onError(AdError adError) {
                if (listener != null) {
                    listener.onError(adError.getErrorCode(), adError.getErrorMsg());
                }
                rewardVideoAD = null;
            }
        };
        rewardVideoAD = new RewardVideoAD(activity, rewardAdId, rewardVideoADListener, isOpenVolume);
        ServerSideVerificationOptions options = new ServerSideVerificationOptions.Builder()
                .setCustomData(rewardName) // 设置激励视频服务端验证的自定义信息
                .setUserId(userId) // 设置服务端验证的用户信息
                .build();
        rewardVideoAD.setServerSideVerificationOptions(options);
        rewardVideoAD.loadAD();
    }


    /**
     * 销毁对应的banner广告对象
     * 在ondestroy中调用
     *
     * @param tag
     */
    public void destroyBanner(String tag) {
        try {
            if (TextUtils.isEmpty(tag)) {
                return;
            }
            if (bannerMap.containsKey(tag)) {
                UnifiedBannerView ad = bannerMap.get(tag);
                if (ad != null) {
                    ad.destroy();
                }
                bannerMap.remove(tag);
                Log.d(TAG, "--------------------移除TAG为" + tag + "的banner广告了--------------------");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 销毁对应的插屏广告对象
     * 在ondestroy中调用
     *
     * @param tag
     */
    public void destroyInteractionAd(String tag) {
        try {
            if (TextUtils.isEmpty(tag)) {
                return;
            }
            if (interactionAdMap.containsKey(tag)) {
                UnifiedInterstitialAD ad = interactionAdMap.get(tag);
                if (ad != null) {
                    ad.destroy();
                }
                interactionAdMap.remove(tag);
                Log.d(TAG, "--------------------移除TAG为" + tag + "的插屏广告了--------------------");
            }
        } catch (Exception e) {
            e.printStackTrace();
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
         * banner广告的广告位id
         */
        private String bannerId = "";
        /**
         * 信息流广告ID
         */
        private String flowrId = "";
        /**
         * 激励视频的广告位id
         */
        private String rewardVideoId = "";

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

        public AdConfigBuilder setRewardVideoId(String rewardVideoId) {
            this.rewardVideoId = rewardVideoId;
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

        public AdConfigBuilder setFlowrId(String flowrId) {
            this.flowrId = flowrId;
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

        protected String getRewardVideoId() {
            return rewardVideoId;
        }

        protected int getInteractionIntervalTime() {
            return interactionIntervalTime;
        }

        protected int getBannerIntervalTime() {
            return bannerIntervalTime;
        }

        protected String getFlowrId() {
            return flowrId;
        }

        protected int getSplashAdTimeOut() {
            return splashAdTimeOut;
        }


        /**
         * 测试广告位
         *
         * @return
         */
        public AdConfigBuilder builderTestConfig() {
            adAppId = "1101152570";
            splashId = "9093517612222759";
            interactionExpressId = "2091645780016154";
            rewardVideoId = "9011264358826997";
            bannerId = "4080052898050840";
            return this;
        }
    }


    public boolean canLoadChaPing(String tag) {
        if (sharedPreferences == null) {
            return true;
        }
        String keyTag = LOAD_CHAPIN + tag;
        long saveTime = sharedPreferences.getLong(keyTag, 0);
        long currentTime = System.currentTimeMillis();
        long chazhi = (currentTime - saveTime) / 1000;//秒数
        if (chazhi >= adConfig.getInteractionIntervalTime()) {
            Log.d(TAG, "当前tag为：" + keyTag + "的时间差值大于" + adConfig.getInteractionIntervalTime() + "秒钟显示广告------》" + chazhi);
            return true;
        } else {
            Log.d(TAG, "当前tag为：" + keyTag + "的时间差值小于" + adConfig.getInteractionIntervalTime() + "秒钟不显示广告------》" + chazhi);
            return false;
        }
    }

    public boolean canLoadBanner(String tag) {
        if (sharedPreferences == null) {
            return true;
        }
        String keyTag = LOAD_BANNER + tag;
        long saveTime = sharedPreferences.getLong(keyTag, 0);
        long currentTime = System.currentTimeMillis();
        long chazhi = (currentTime - saveTime) / 1000;//秒数
        if (chazhi >= adConfig.getBannerIntervalTime()) {
            Log.d(TAG, "当前tag为：" + keyTag + "的时间差值大于" + adConfig.getBannerIntervalTime() + "秒钟显示Banner广告------》" + chazhi);
            return true;
        } else {
            Log.d(TAG, "当前tag为：" + keyTag + "的时间差值小于" + adConfig.getBannerIntervalTime() + "秒钟不显示Banner广告------》" + chazhi);
            return false;
        }
    }


    /**
     * 更新插屏加载时间
     *
     * @return
     */
    public void saveShowBannerTime(String tag) {
        if (sharedPreferences != null) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putLong(LOAD_BANNER + tag, System.currentTimeMillis());
            editor.commit();
        }
    }

    public boolean canLoadFeed(String tag) {
        if (sharedPreferences == null) {
            return true;
        }
        String keyTag = LOAD_FEED + tag;
        long saveTime = sharedPreferences.getLong(keyTag, 0);
        long currentTime = System.currentTimeMillis();
        long chazhi = (currentTime - saveTime) / 1000;//秒数
        if (chazhi >= adConfig.getBannerIntervalTime()) {
            Log.d(TAG, "当前tag为：" + keyTag + "的时间差值大于" + adConfig.getBannerIntervalTime() + "秒钟显示信息流广告------》" + chazhi);
            return true;
        } else {
            Log.d(TAG, "当前tag为：" + keyTag + "的时间差值小于" + adConfig.getBannerIntervalTime() + "秒钟不显示信息流广告------》" + chazhi);
            return false;
        }
    }


    /**
     * 更新插屏加载时间
     *
     * @return
     */
    public void saveShowFeedTime(String tag) {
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
    public void saveShowCpTime(String tag) {
        if (sharedPreferences != null) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putLong(LOAD_CHAPIN + tag, System.currentTimeMillis());
            editor.commit();
        }
    }


    public interface FullScreenVideoAdInteractionListener {

        void onAdLoadError();

        void onAdShow();

        void onAdVideoClick();

        void onAdClose();

        void onVideoComplete();

        void onSkippedVideo();

        void onVideoError();
    }

    public interface AdCloseListener {
        void onAdClose();

        void onAdError();
    }

    /**
     * 激励视频广告相关的回调
     */
    public interface RewardAdInteractionListener {

        void onADLoad();

        void onVideoCached();

        void onADShow();

        void onADExpose();

        void onReward(Map<String, Object> var1);

        void onADClick();

        void onVideoComplete();

        void onADClose();

        void onError(int code, String message);
    }

    private void showShort(String content) {
        Toast.makeText(context, content, Toast.LENGTH_SHORT).show();
    }


    private void next(SplashAdListener splashAdListener) {
        if (canJump) {
            //跳转到主页
            if (splashAdListener != null) {
                splashAdListener.jumpToMain();
            }
        } else {
            canJump = true;
        }
    }

    private void logD(String content) {
        Log.d("AdShowUtils", content);
    }

    @Override
    public void onCreate(@NonNull LifecycleOwner owner) {
        Log.d(TAG, "启动页onCreate----------》");
    }

    @Override
    public void onResume(@NonNull LifecycleOwner owner) {
        Log.d(TAG, "启动页onResume----------》");
        if (canJump) {
            next(splashAdListener);
        }
        canJump = true;
    }

    @Override
    public void onPause(@NonNull LifecycleOwner owner) {
        Log.d(TAG, "启动页onPause----------》");
        canJump = false;
    }

    @Override
    public void onStart(@NonNull LifecycleOwner owner) {
        Log.d(TAG, "启动页onStart----------》");
    }

    @Override
    public void onStop(@NonNull LifecycleOwner owner) {
        Log.d(TAG, "启动页onStop----------》");
    }

    @Override
    public void onDestroy(@NonNull LifecycleOwner owner) {
        Log.d(TAG, "启动页onDestroy----------》");
        splashActivity.getLifecycle().removeObserver(this);
        splashAdListener = null;
        splashAD = null;
    }

}
