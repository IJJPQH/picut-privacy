package com.sy.lib_topon_ad

import android.app.Application
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import com.sy.lib_base_ad.AdConfig
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_base_ad.RewardAdListener
import com.sy.lib_base_ad.SplashAdListener
import com.sy.lib_base_ad.TopOnNetworkPlatform
import com.sy.lib_topon_ad.banner.loadBannerAd
import com.sy.lib_topon_ad.flow.loadFlowAd
import com.sy.lib_topon_ad.flow.preLoadFlowAd
import com.sy.lib_topon_ad.full.loadFullAd
import com.sy.lib_topon_ad.interstitial.loadInterstitialAd
import com.sy.lib_topon_ad.interstitial.preLoadInsertAd
import com.sy.lib_topon_ad.reward.loadRewardAd
import com.sy.lib_topon_ad.reward.preLoadRewardAd
import com.sy.lib_topon_ad.splash.loadSplashAd

object AdShowUtils {

    /**
     * TopOnSDK的初始化方法
     * @param adConfig 广告参数
     * @param buildDebug debug模式
     * @param channelName 渠道名称，用于TopOn后台区分广告数据
     */
    @JvmStatic
    fun initTopOnSdk(application: Application, adConfig: AdConfig, buildDebug: Boolean, testToast: Boolean, initSdkState: ((Boolean) -> Unit)? = null) {
        application.initTopOnSdk(adConfig, buildDebug, testToast, initSdkState)
    }

    /**
     * 检查SDK是否初始化
     */
    @JvmStatic
    fun checkATSdkInit() = atSdkInit

    /**
     * 设置广告测试模式平台
     * @param platform
     */
    @JvmStatic
    fun setDebuggerPlatform(platform: TopOnNetworkPlatform) {
        topOnNetworkPlatform = platform
    }

    /**
     * 广告参数
     */
    @JvmStatic
    fun getAdConfig() = adConfig


///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//                                            加载开屏广告                                                                                                                         //
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * 加载开屏广告
     * @param activity
     * @param adContainer
     * @param splashAdListener
     */
    @JvmStatic
    fun loadSplashAd(activity: ComponentActivity, adContainer: FrameLayout, splashAdListener: SplashAdListener?) {
        activity.loadSplashAd(adContainer, splashAdListener)
    }


///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//                                            加载插屏广告                                                                                                                         //
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     *
     * @param tag 标识当前插屏广告的tag 重要！！！
     * @param adListener 插屏广告回调
     */
    @JvmStatic
    fun loadInterstitialAd(activity: ComponentActivity, tag: String?, adListener: IAdListener?) {
        activity.loadInterstitialAd(false, false, false, null, tag, adListener)
    }

    /**
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus 广告开关的状态
     * @param isVip 是否是vip
     * @param tag 标识当前插屏广告的tag 重要！！！
     * @param adListener 插屏广告回调
     */
    @JvmStatic
    fun loadInterstitialAd(
        activity: ComponentActivity,
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        tag: String?,
        adListener: IAdListener?,
    ) {
        activity.loadInterstitialAd(isUseInsideJudge, adSwitchStatus, isVip, null, tag, adListener)
    }

    /**
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus 广告开关的状态
     * @param isVip 是否是vip
     * @param interactionId 插屏广告的id
     * @param tag 标识当前插屏广告的tag 重要！！！
     * @param adListener 插屏广告回调
     */
    @JvmStatic
    fun loadInterstitialAd(
        activity: ComponentActivity,
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        interactionId: String?,
        tag: String?,
        adListener: IAdListener?,
    ) {
        activity.loadInterstitialAd(isUseInsideJudge, adSwitchStatus, isVip, interactionId, tag, adListener)
    }

    /**
     * 预加载广告
     * @param activity
     */
    @JvmStatic
    fun preLoadInsertAd(activity: ComponentActivity) {
        activity.preLoadInsertAd(adConfig?.interactionId ?: "")
    }

///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//                                            加载全屏广告                                                                                                                         //
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     *
     * @param tag 标识当前全屏广告的tag 重要！！！
     * @param adListener 全屏广告回调
     */
    @JvmStatic
    fun loadFullAd(activity: ComponentActivity, tag: String?, adListener: IAdListener?) {
        activity.loadFullAd(false, false, false, null, tag, adListener)
    }

    /**
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus 广告开关的状态
     * @param isVip 是否是vip
     * @param tag 标识当前全屏广告的tag 重要！！！
     * @param adListener 全屏广告回调
     */
    @JvmStatic
    fun loadFullAd(
        activity: ComponentActivity,
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        tag: String?,
        adListener: IAdListener?,
    ) {
        activity.loadFullAd(isUseInsideJudge, adSwitchStatus, isVip, null, tag, adListener)
    }

    /**
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus 广告开关的状态
     * @param isVip 是否是vip
     * @param fullId 全屏广告的id
     * @param tag 标识当前全屏广告的tag 重要！！！
     * @param adListener 全屏广告回调
     */
    @JvmStatic
    fun loadFullAd(
        activity: ComponentActivity,
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        fullId: String?,
        tag: String?,
        adListener: IAdListener?,
    ) {
        activity.loadFullAd(isUseInsideJudge, adSwitchStatus, isVip, fullId, tag, adListener)
    }


///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//                                          加载激励视频广告                                                                                                                        //
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /**
     *
     * @param tag 标识当前激励视频广告的tag 重要！！！
     * @param adListener 激励视频广告回调
     */
    @JvmStatic
    fun loadRewardAd(activity: ComponentActivity, tag: String?, adListener: RewardAdListener?) {
        activity.loadRewardAd(false, false, false, null, tag, null, null, adListener)
    }

    /**
     *
     * @param tag 标识当前激励视频广告的tag 重要！！！
     * @param userId 用于服务器激励，用户唯一ID
     * @param userData 用于服务器激励，用户自定义数据
     * @param adListener 激励视频广告回调
     */
    @JvmStatic
    fun loadRewardAd(activity: ComponentActivity, tag: String?, userId: String, userData: String?, adListener: RewardAdListener?) {
        activity.loadRewardAd(false, false, false, null, tag, userId, userData, adListener)
    }

    /**
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus 广告开关的状态
     * @param isVip 是否是vip
     * @param tag 标识当前激励视频广告的tag 重要！！！
     * @param adListener 激励视频广告回调
     */
    @JvmStatic
    fun loadRewardAd(
        activity: ComponentActivity,
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        tag: String?,
        adListener: RewardAdListener?,
    ) {
        activity.loadRewardAd(isUseInsideJudge, adSwitchStatus, isVip, null, null, null, tag, adListener)
    }

    /**
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus 广告开关的状态
     * @param isVip 是否是vip
     * @param rewardId 激励视频广告的id
     * @param tag 标识当前激励视频广告的tag 重要！！！
     * @param userId 用于服务器激励，用户唯一ID
     * @param userData 用于服务器激励，用户自定义数据
     * @param adListener 激励视频广告回调
     */
    @JvmStatic
    fun loadRewardAd(
        activity: ComponentActivity,
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        rewardId: String?,
        tag: String?,
        userId: String?,
        userData: String?,
        adListener: RewardAdListener?,
    ) {
        activity.loadRewardAd(isUseInsideJudge, adSwitchStatus, isVip, rewardId, tag, userId, userData, adListener)
    }

    @JvmStatic
    fun loadRewardAd(
        activity: ComponentActivity,
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        rewardId: String?,
        tag: String?,
        userId: String?,
        userData: String?,
        adListener: RewardAdListener?,
        ignoreIntervalTime: Boolean,
    ) {
        activity.loadRewardAd(isUseInsideJudge = isUseInsideJudge, adSwitchStatus = adSwitchStatus, isVip = isVip, rewardId = rewardId, tag = tag, userId = userId, userData = userData, adListener = adListener, ignoreIntervalTime = ignoreIntervalTime)
    }

    /**
     * 预加载广告
     *
     * @param activity
     */
    @JvmStatic
    fun preLoadRewardAd(activity: ComponentActivity) {
        activity.preLoadRewardAd(adConfig?.rewardVideoId ?: "", userId = null, userData = null)
    }

///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//                                         加载Banner广告                                                                                                                         //
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     *
     * @param bannerContainer 容器宽高决定banner广告宽高，必须跟TopOn后台配置的Banner广告源宽高比例一致或接近，假设尺寸为320x50
     * @param tag 标识当前banner广告的tag 重要！！！
     * @param adListener banner广告回调
     */
    @JvmStatic
    fun loadBannerAd(activity: ComponentActivity, bannerContainer: FrameLayout, tag: String?, adListener: IAdListener?) {
        activity.loadBannerAd(false, false, false, null, bannerContainer, tag, adListener)
    }

    /**
     *
     * @param bannerContainer 容器宽高决定banner广告宽高，必须跟TopOn后台配置的Banner广告源宽高比例一致或接近，假设尺寸为320x50
     * @param tag 标识当前banner广告的tag 重要！！！
     * @param adListener banner广告回调
     */
    @JvmStatic
    fun loadBannerAd(
        activity: ComponentActivity,
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        bannerContainer: FrameLayout,
        tag: String?,
        adListener: IAdListener?,
    ) {
        activity.loadBannerAd(isUseInsideJudge, adSwitchStatus, isVip, null, bannerContainer, tag, adListener)
    }

    /**
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus 广告开关的状态
     * @param isVip 是否是vip
     * @param bannerId banner广告的id
     * @param bannerContainer 容器宽高决定banner广告宽高，必须跟TopOn后台配置的Banner广告源宽高比例一致或接近，假设尺寸为320x50
     * @param tag 标识当前banner广告的tag 重要！！！
     * @param adListener banner广告回调
     */
    @JvmStatic
    fun loadBannerAd(
        activity: ComponentActivity,
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        bannerId: String?,
        bannerContainer: FrameLayout,
        tag: String?,
        adListener: IAdListener?,
    ) {
        activity.loadBannerAd(isUseInsideJudge, adSwitchStatus, isVip, bannerId, bannerContainer, tag, adListener)
    }

///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//                                         加载信息流广告                                                                                                                          //
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * @param flowContainer 容器宽高决定信息流广告宽高，必须跟TopOn后台配置的信息流广告源宽高比例一致或接近，假设尺寸为320x50
     * @param tag 标识当前信息流广告的tag 重要！！！
     * @param adListener 信息流广告回调
     */
    @JvmStatic
    fun loadFlowAd(activity: ComponentActivity, flowContainer: FrameLayout, tag: String?, adListener: IAdListener?) {
        activity.loadFlowAd(false, false, false, null, flowContainer, tag, adListener)
    }

    /**
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus 广告开关的状态
     * @param isVip 是否是vip
     * @param flowContainer 容器宽高决定信息流广告宽高，必须跟TopOn后台配置的信息流广告源宽高比例一致或接近，假设尺寸为320x50
     * @param tag 标识当前信息流广告的tag 重要！！！
     * @param adListener 信息流广告回调
     */
    @JvmStatic
    fun loadFlowAd(
        activity: ComponentActivity,
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        flowContainer: FrameLayout,
        tag: String?,
        adListener: IAdListener?,
    ) {
        activity.loadFlowAd(isUseInsideJudge, adSwitchStatus, isVip, null, flowContainer, tag, adListener)
    }

    /**
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus 广告开关的状态
     * @param isVip 是否是vip
     * @param flowId banner广告的id
     * @param flowContainer 容器宽高决定信息流广告宽高，必须跟TopOn后台配置的信息流广告源宽高比例一致或接近，假设尺寸为320x50
     * @param tag 标识当前信息流广告的tag 重要！！！
     * @param adListener 信息流广告回调
     */
    @JvmStatic
    fun loadFlowAd(
        activity: ComponentActivity,
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        flowId: String?,
        flowContainer: FrameLayout,
        tag: String?,
        adListener: IAdListener?,
    ) {
        activity.loadFlowAd(isUseInsideJudge, adSwitchStatus, isVip, flowId, flowContainer, tag, adListener)
    }


    /**
     * 预加载广告
     * @param activity
     */
    @JvmStatic
    fun preLoadFlowAd(activity: ComponentActivity, flowContainer: FrameLayout, tag: String? = null) {
        activity.preLoadFlowAd(flowContainer, adConfig?.informationFlowId ?: "", tag)
    }
}