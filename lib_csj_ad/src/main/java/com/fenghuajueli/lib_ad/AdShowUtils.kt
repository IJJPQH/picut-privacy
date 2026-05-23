package com.fenghuajueli.lib_ad

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.util.Log
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.annotation.IntRange
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.mediation.IMediationPreloadRequestInfo
import com.bytedance.sdk.openadsdk.mediation.MediationConstant
import com.bytedance.sdk.openadsdk.mediation.MediationPreloadRequestInfo
import com.fenghuajueli.lib_ad.banner.loadBannerAd
import com.fenghuajueli.lib_ad.flow.loadFlowAd
import com.fenghuajueli.lib_ad.full.loadFullAd
import com.fenghuajueli.lib_ad.interstitial.loadInterstitialAd
import com.fenghuajueli.lib_ad.reward.loadRewardAd
import com.fenghuajueli.lib_ad.splash.loadSplashAd
import com.sy.lib_base_ad.AdConfig
import com.sy.lib_base_ad.CsjRewardInfo
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_base_ad.RewardAdListener
import com.sy.lib_base_ad.SplashAdListener

/**
 * 广告显示工具
 */
object AdShowUtils {

    /**
     * 初始化穿山甲广告sdk
     *
     * @param isDebug  是否是debug环境
     * @param adConfig 广告位相关信息
     */
    @JvmStatic
    fun initCsjSdk(
        application: Application,
        isDebug: Boolean,
        testToast: Boolean,
        adConfig: AdConfig,
        initSdkState: ((Boolean) -> Unit)? = null,
    ) {
        application.initCsjSdk(adConfig, isDebug, testToast, initSdkState)
    }

    /**
     * 广告预加载
     *
     * parallelNum:并行加载的广告位数，默认值为2，合法值为[1,20]
     * requestIntervalS:时间间隔，默认值为2s，合法值为[1,10]
     */
    @JvmStatic
    fun preloadAds(
        activity: Activity,
        @IntRange(from = 1, to = 20)
        parallelNum: Int = 2,
        @IntRange(from = 1, to = 10)
        requestIntervalS: Int = 2,
        requestInfoList: List<IMediationPreloadRequestInfo>,
    ) {
        if (requestInfoList.isEmpty()) return
        TTAdSdk.getMediationManager().preload(activity, requestInfoList, requestInfoList.size, 2)
    }

    /**
     * 创建预加载信息
     */
    private fun preloadRequestInfo(adType: Int, adIds: List<String>): IMediationPreloadRequestInfo = MediationPreloadRequestInfo(adType, AdSlot.Builder().build(), adIds)

    @JvmStatic
    fun preloadInterstitialAdsRequestInfo(interstitialAdIds: List<String> = emptyList()): IMediationPreloadRequestInfo? {
        return if (interstitialAdIds.isNotEmpty()) preloadRequestInfo(AdSlot.TYPE_INTERACTION_AD, interstitialAdIds) else null
    }

    @JvmStatic
    fun preloadRewardAdIdsRequestInfo(rewardAdIds: List<String> = emptyList()): IMediationPreloadRequestInfo? {
        return if (rewardAdIds.isNotEmpty()) preloadRequestInfo(AdSlot.TYPE_REWARD_VIDEO, rewardAdIds) else null
    }

    @JvmStatic
    fun preloadFeedAdIdsRequestInfo(feedAdIds: List<String> = emptyList()): IMediationPreloadRequestInfo? {
        return if (feedAdIds.isNotEmpty()) preloadRequestInfo(AdSlot.TYPE_FEED, feedAdIds) else null
    }

    @JvmStatic
    fun preloadBannerAdIdsRequestInfo(bannerAdIds: List<String> = emptyList()): IMediationPreloadRequestInfo? {
        return if (bannerAdIds.isNotEmpty()) preloadRequestInfo(AdSlot.TYPE_BANNER, bannerAdIds) else null
    }

    @JvmStatic
    fun preloadFullAdIdsRequestInfo(fullAdIds: List<String> = emptyList()): IMediationPreloadRequestInfo? {
        return if (fullAdIds.isNotEmpty()) preloadRequestInfo(AdSlot.TYPE_FULL_SCREEN_VIDEO, fullAdIds) else null
    }

    /**
     * 加载开屏广告
     *
     * @param adContainer 开屏广告view的展示容器
     * @param splashAdId       广告位的id
     * @param splashAdListener 回调监听
     */
    @JvmStatic
    fun loadSplashAd(
        activity: ComponentActivity,
        adContainer: FrameLayout,
        splashAdId: String?,
        splashAdListener: SplashAdListener?,
    ) {
        activity.loadSplashAd(adContainer, splashAdId, splashAdListener)
    }


    /**
     * 多广告位加载banner广告时 需要传入广告位id，请求宽高等数据
     *
     * @param isUseInsideJudge  是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus    广告开关的状态
     * @param isVip             是否是vip
     * @param activity
     * @param bannerTag         当前广告为的tag，可以自己随意设置，但是在界面销毁时需要传入对应的tag去销毁广告对象，不然会内存泄漏
     * @param bannerAdId        广告位id
     * @param bannerContainer banner广告的容器
     */
    @JvmStatic
    fun loadBannerAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        bannerContainer: FrameLayout,
        bannerAdId: String?,
        bannerTag: String?,
        adListener: IAdListener?,
    ) {
        activity.loadBannerAd(isUseInsideJudge, adSwitchStatus, isVip, bannerAdId, bannerContainer, bannerTag, adListener)
    }

    /**
     * 信息流广告 需要传入广告位id，请求宽高等数据
     *
     * @param isUseInsideJudge  是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus    广告开关的状态
     * @param isVip             是否是vip
     * @param activity
     * @param informationTag    当前广告为的tag，可以自己随意设置，但是在界面销毁时需要传入对应的tag去销毁广告对象，不然会内存泄漏
     * @param informationAdId   广告位id
     * @param adContainer 信息流广告的容器
     */
    @JvmStatic
    fun loadInformationFlowAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        informationTag: String?,
        informationAdId: String?,
        adContainer: FrameLayout,
        listener: IAdListener?,
    ) {
        activity.loadFlowAd(isUseInsideJudge = isUseInsideJudge, adSwitchStatus = adSwitchStatus, isVip = isVip, flowId = informationAdId, tag = informationTag, flowContainer = adContainer, adListener = listener)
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
    @JvmStatic
    fun loadFullScreenVideoAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        fullAdId: String?,
        tag: String?,
        listener: IAdListener?,
    ) {
        activity.loadFullAd(isUseInsideJudge = isUseInsideJudge, adSwitchStatus = adSwitchStatus, isVip = isVip, fullId = fullAdId, tag = tag, adListener = listener)
    }


    /**
     * 加载激励视频广告  需要传递一些详细参数，
     *
     * @param activity
     * @param rewardAdId  广告位id
     * @param listener    回调
     */
    @JvmStatic
    fun loadRewardVideoAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        rewardAdId: String?,
        tag: String?,
        csjRewardInfo: CsjRewardInfo?,
        listener: RewardAdListener?,
    ) {
        activity.loadRewardAd(isUseInsideJudge = isUseInsideJudge, adSwitchStatus = adSwitchStatus, isVip = isVip, rewardId = rewardAdId, tag = tag, rewardInfo = csjRewardInfo, adListener = listener)
    }
    @JvmStatic
    fun loadRewardVideoAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        rewardAdId: String?,
        tag: String?,
        csjRewardInfo: CsjRewardInfo?,
        listener: RewardAdListener?,
        ignoreIntervalTime: Boolean = false,
    ) {
        activity.loadRewardAd(isUseInsideJudge = isUseInsideJudge, adSwitchStatus = adSwitchStatus, isVip = isVip, rewardId = rewardAdId, tag = tag, rewardInfo = csjRewardInfo, adListener = listener, ignoreIntervalTime = ignoreIntervalTime)
    }


    /**
     * 加载新模板渲染插屏
     *
     * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
     * @param adSwitchStatus   广告开关的状态
     * @param isVip            是否是vip
     * @param activity         activity
     * @param fullAdId         广告位id
     * @param listener         视频广告展示操作相关回调
     */
    @JvmStatic
    fun loadInteractionAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        interactionId: String?,
        tag: String?,
        listener: IAdListener?,
    ) {
        activity.loadInterstitialAd(isUseInsideJudge = isUseInsideJudge, adSwitchStatus = adSwitchStatus, isVip = isVip, interactionId = interactionId, tag = tag, adListener = listener)
    }


    /**
     * Gromore服务端激励验证处理逻辑示例
     *
     * @param isRewardValid
     * @param rewardType
     * @param extraInfo
     */
    fun handleGromoreServerVerify(isRewardValid: Boolean, rewardType: Int, extraInfo: Bundle) {
        val isGromoreServerSideVerify = extraInfo.getBoolean(MediationConstant.KEY_IS_GROMORE_SERVER_SIDE_VERIFY)
        if (isGromoreServerSideVerify) {
            // 开启了GroMore的服务端激励验证，这里可以获取GroMore的服务端激励验证信息
            val isVerify = isRewardValid
            // 如果isVerify=false，则可以根据下面的错误码来判断为什么是false，
            //  1、如果errorCode为40001/40002/50001/50002，则是因为请求异常导致，媒体可以根据自己的判断决定是否发放奖励。
            //  2、否则，就是媒体服务端回传的验证结果是false，此时应该不发放奖励。
            val reason = extraInfo.getInt(MediationConstant.KEY_REASON)
            Log.d("Demo", "onRewardArrived，开发者服务器回传的reason，开发者不传时为空, reason: $reason")
            val errorCode = extraInfo.getInt(MediationConstant.KEY_ERROR_CODE)
            val errorMsg = extraInfo.getString(MediationConstant.KEY_ERROR_MSG)
            Log.d("Demo", "onRewardArrived, gromore服务端验证异常时的错误信息，未发生异常时为0或20000：errorCode:$errorCode, errMsg: $errorMsg")
            val gromoreExtra = extraInfo.getString(MediationConstant.KEY_GROMORE_EXTRA)
            Log.d("Demo", "rewardItem, 开发者通过AdSlot传入的extra信息，会透传给媒体的服务器。开发者不传时为空，extra:$gromoreExtra")
            val transId = extraInfo.getString(MediationConstant.KEY_TRANS_ID)
            Log.d("Demo", "rewardItem, gromore服务端验证产生的transId，一次广告播放会产生的唯一的transid: $transId")
        }
    }
}