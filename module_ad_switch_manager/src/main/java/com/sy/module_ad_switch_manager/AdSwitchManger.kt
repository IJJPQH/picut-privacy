package com.sy.module_ad_switch_manager

import android.app.Activity
import android.app.Application
import android.graphics.Color
import android.os.Bundle
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.fragment.app.FragmentActivity
import com.blankj.utilcode.util.LogUtils
import com.blankj.utilcode.util.SizeUtils
import com.blankj.utilcode.util.ToastUtils
import com.bytedance.sdk.openadsdk.mediation.IMediationPreloadRequestInfo
import com.fenghuajueli.libbasecoreui.constants.AppConfigInfo
import com.fenghuajueli.libbasecoreui.data.adv4.AdV4Config
import com.fenghuajueli.libbasecoreui.data.adv4.AdV4Type.adBannerIdType
import com.fenghuajueli.libbasecoreui.data.adv4.AdV4Type.adImformationIDType
import com.fenghuajueli.libbasecoreui.data.adv4.AdV4Type.adIncentiveVideoIdType
import com.fenghuajueli.libbasecoreui.data.adv4.AdV4Type.adNewInsertFullScreenIdType
import com.fenghuajueli.libbasecoreui.data.adv4.AdV4Type.adNewInsertHalfScreenIdType
import com.fenghuajueli.libbasecoreui.data.adv4.AdV4Type.adOpenScreenIdType
import com.fenghuajueli.libbasecoreui.data.entity.ad.AdModeConfig
import com.sy.lib_base_ad.AdConfig
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.GravityEngineAdConfig
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_base_ad.IncentiveMode
import com.sy.lib_base_ad.RewardAdListener
import com.sy.lib_base_ad.SplashAdListener
import com.sy.lib_base_ad.TopOnNetworkPlatform
import com.sy.module_ad_switch_manager.AdShowHelper.setModeConfig
import com.sy.module_ad_switch_manager.AdSwitchManger.testToast

/**
 * 广告管理类
 */
object AdSwitchManger {
    @AdType
    private var adType = -1

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //                                                                                                                                                                               //
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    var adConfig: AdConfig? = null
        private set
    private var mode = ""

    @JvmField
    var testToast = false

    /**
     * debug测试
     * 由于穿山甲平台测试规范变动，组件化代码增加
     * 穿山甲平台测试最新规范：历史可在【正式】状态代码位上直接刷广告测试，后续不支持直接使用【正式】状态代码位测试，如需测试必须进行设备加白或者将代码位状态改成测试。
     * [...](https://www.csjplatform.com/supportcenter/26570)
     */
    @JvmField
    var debugTest = false

    /**
     * 激励模式
     */
    @JvmField
    var incentiveMode: IncentiveMode = IncentiveMode()

    /**
     * 引力引擎监听回调
     */
    var gravityEngineListener:((GravityEngineAdConfig?) -> Unit)? = null

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //                                       初始化广告SDK                                                                                                                            //
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @JvmStatic
    fun initAdSdkV3(
        context: Application,
        isDebug: Boolean,
        @AdType adType: Int,
        adConfig: AdConfig,
        adModeConfig: AdModeConfig?,
        initSdkState: ((Boolean) -> Unit)? = null,
    ) {
        mode = "v3"
        context.iniAdSdk(
            adConfig = adConfig,
            adType = adType,
            adModeConfig = adModeConfig,
            isDebug = isDebug,
            initSdkState = initSdkState
        )
    }

    @JvmStatic
    fun initAdSdkV4Ad(
        context: Application,
        isDebug: Boolean,
        @AdType adType: Int,
        adConfig: AdConfig,
        adModeConfig: AdModeConfig,
        initSdkState: ((Boolean) -> Unit)? = null,
    ) {
        mode = "v4"
        context.iniAdSdk(
            adConfig = adConfig,
            adType = adType,
            adModeConfig = adModeConfig,
            isDebug = isDebug,
            initSdkState = initSdkState
        )
    }

    private fun Application.iniAdSdk(
        adConfig: AdConfig,
        adType: Int,
        adModeConfig: AdModeConfig?,
        isDebug: Boolean,
        initSdkState: ((Boolean) -> Unit)?,
    ) {
        AdSwitchManger.adConfig = adConfig
        AdSwitchManger.adType = adType
        setModeConfig(adModeConfig)

        //应用处于release或者广告测试模式debugTest，则需要初始化广告SDK
        val buildRelease = !isDebug
        //广告日志开关，应用处于release需要关闭
        var logDebug = debugTest
        if (buildRelease) logDebug = false

        if (buildRelease || debugTest) {
            when (adType) {
                AdType.ADTYPE_CSJ, AdType.ADTYPE_GM -> {
                    com.fenghuajueli.lib_ad.AdShowUtils.initCsjSdk(
                        application = this,
                        isDebug = logDebug,
                        testToast = testToast,
                        adConfig = adConfig,
                        initSdkState = initSdkState
                    )
                }

                AdType.ADTYPE_TP -> {
                    com.sy.lib_topon_ad.AdShowUtils.initTopOnSdk(
                        application = this,
                        adConfig = adConfig,
                        buildDebug = logDebug,
                        testToast = testToast,
                        initSdkState = initSdkState
                    )
                }

                AdType.ADTYPE_KS -> {
                    val ksAdConfig = com.ijianji.lib_kuaishou_ad.AdShowUtils.AdConfigBuilder()
                        .setAdAppId(adConfig.adAppId)
                        .setSplashId(adConfig.splashId)
                        .setInteractionExpressId(adConfig.interactionId)
                        .setBannerId(adConfig.bannerId)
                        .setFullScreenVideoId(adConfig.fullScreenVideoId)
                        .setRewardVideoId(adConfig.rewardVideoId)
                        .setInformationFlowId(adConfig.informationFlowId)
                        .builder()
                    com.ijianji.lib_kuaishou_ad.AdShowUtils.getInstance().initAdConfig(this, isDebug, ksAdConfig) {
                        initSdkState?.invoke(it)
                    }
                }

                AdType.ADTYPE_GDT -> {
                    val gdtAddConfig = com.ijianji.libgdtad.AdShowUtils.AdConfigBuilder()
                        .setAdAppId(adConfig.adAppId)
                        .setSplashId(adConfig.splashId)
                        .setInteractionExpressId(adConfig.interactionId)
                        .setBannerId(adConfig.bannerId)
                        .setFlowrId(adConfig.informationFlowId)
                        .setRewardVideoId(adConfig.rewardVideoId)
                        .builder()
                    com.ijianji.libgdtad.AdShowUtils.getInstance().initAdConfig(this, logDebug, gdtAddConfig) {
                        initSdkState?.invoke(it)
                    }
                }

                else -> {
                    initSdkState?.invoke(false)
                }
            }
        } else {
            initSdkState?.invoke(false)
        }
    }

    /**
     * 使用topon的广告测试平台，需要在广告初始化前调用
     * 指定topon广告显示的平台
     */
    @JvmStatic
    fun setTopOnDebuggerPlatform(platform: TopOnNetworkPlatform) {
        com.sy.lib_topon_ad.AdShowUtils.setDebuggerPlatform(platform)
    }


    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //                                            加载开屏广告                                                                                                                        //
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /**
     * 加载开屏广告，使用默认配置AdConfig里配置的开屏广告位的id
     */
    @JvmStatic
    fun loadSplashAd(
        activity: ComponentActivity,
        mSplashContainer: FrameLayout,
        listener: SplashAdListener,
    ) {
        if (null == adConfig) {
            LogUtils.e("加载开屏广告失败:adConfig未初始化")
            listener.jumpToMain()
            return
        }
        loadSplashAd(
            activity = activity,
            mSplashContainer = mSplashContainer,
            splashId = adConfig!!.splashId,
            listener = listener
        )
    }

    @JvmStatic
    fun loadSplashAd(
        activity: ComponentActivity,
        mSplashContainer: FrameLayout,
        splashId: String,
        listener: SplashAdListener,
        isProxy:Boolean = false,
    ) {

        if (!isProxy && gravityEngineListener != null){
            val proxyListener = object : SplashAdListener by listener {
                override fun onAdShow(gravityEngineAdConfig: GravityEngineAdConfig?) {
                    // 拦截并添加额外逻辑
                    gravityEngineListener?.invoke(gravityEngineAdConfig)
                    listener.onAdShow(gravityEngineAdConfig)
                }
            }
            loadSplashAd(activity,mSplashContainer,splashId,proxyListener,true)
            return
        }

        if (null == adConfig) {
            LogUtils.e("加载开屏广告失败:adConfig未初始化")
            listener.jumpToMain()
            return
        }
        if (mode == "v4") {
            adType = adOpenScreenIdType
        }
        when (adType) {
            AdType.ADTYPE_CSJ, AdType.ADTYPE_GM -> {
                com.fenghuajueli.lib_ad.AdShowUtils.loadSplashAd(
                    activity = activity,
                    adContainer = mSplashContainer,
                    splashAdId = splashId,
                    splashAdListener = listener
                )
            }

            AdType.ADTYPE_TP -> {
                com.sy.lib_topon_ad.AdShowUtils.loadSplashAd(
                    activity = activity,
                    adContainer = mSplashContainer,
                    splashAdListener = listener
                )
            }

            AdType.ADTYPE_KS -> {
                if (activity !is FragmentActivity) {
                    ToastUtils.showShort("快手广告请传入FragmentActivity")
                    return
                }
                com.ijianji.lib_kuaishou_ad.AdShowUtils.getInstance().loadSplashAd(activity, mSplashContainer, splashId,listener)
            }

            AdType.ADTYPE_GDT -> {
                if (activity !is FragmentActivity) {
                    ToastUtils.showShort("广点通广告请传入FragmentActivity")
                    return
                }
                com.ijianji.libgdtad.AdShowUtils.getInstance().loadSplashAd(activity, mSplashContainer, splashId,listener)
            }

            else -> {
                listener.jumpToMain()
                LogUtils.e("加载开屏广告失败: 广告平台不匹配$adType  请核对AdType")
            }
        }
    }

    /**
     * 开屏点睛，需要在MainActivity调用才能接收开屏点睛
     */
    @JvmStatic
    fun showSplashEye(activity: Activity) {
       //6.9.1.5 版本穿山甲SDK已移除开屏点睛
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //                                            加载插屏广告                                                                                                                        //
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    @JvmStatic
    fun loadInteractionAd(
        activity: ComponentActivity,
        tag: String?,
    ) {
        loadInteractionAd(
            isUseInsideJudge = false,
            adSwitchStatus = false,
            isVip = false,
            activity = activity,
            tag = tag
        )
    }

    @JvmStatic
    fun loadInteractionAd(
        activity: ComponentActivity,
        tag: String?,
        adListener: IAdListener?,
    ) {
        loadInteractionAd(
            isUseInsideJudge = false,
            adSwitchStatus = false,
            isVip = false,
            interactionId = adConfig?.interactionId,
            activity = activity,
            tag = tag,
            adListener = adListener
        )
    }

    @JvmStatic
    fun loadInteractionAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        tag: String?,
    ) {
        loadInteractionAd(
            isUseInsideJudge = isUseInsideJudge,
            adSwitchStatus = adSwitchStatus,
            isVip = isVip,
            interactionId = adConfig?.interactionId,
            activity = activity,
            tag = tag,
            adListener = null
        )
    }

    @JvmStatic
    fun loadInteractionAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        tag: String?,
        adListener: IAdListener?,
    ) {
        loadInteractionAd(
            isUseInsideJudge = isUseInsideJudge,
            adSwitchStatus = adSwitchStatus,
            isVip = isVip,
            interactionId = adConfig?.interactionId,
            activity = activity,
            tag = tag,
            adListener = adListener
        )
    }

    @JvmStatic
    fun loadInteractionAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        interactionId: String?,
        activity: ComponentActivity,
        tag: String?,
        adListener: IAdListener?,
        isProxy:Boolean = false
    ) {

        if (!isProxy && gravityEngineListener != null){
            loadInteractionAd(isUseInsideJudge,adSwitchStatus, isVip, interactionId, activity, tag, proxyListener(adListener), true)
            return
        }
        if (null == adConfig) {
            LogUtils.e("加载插屏广告 失败:adConfig未初始化")
            adListener?.onAdLoadError()
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
            return
        }
        if (mode == "v4") {
            adType = adNewInsertHalfScreenIdType
        }
        when (adType) {
            AdType.ADTYPE_CSJ, AdType.ADTYPE_GM -> {
                com.fenghuajueli.lib_ad.AdShowUtils.loadInteractionAd(
                    isUseInsideJudge = isUseInsideJudge,
                    adSwitchStatus = adSwitchStatus,
                    isVip = isVip,
                    activity = activity,
                    interactionId = interactionId,
                    tag = tag,
                    listener = adListener
                )
            }

            AdType.ADTYPE_TP -> {
                com.sy.lib_topon_ad.AdShowUtils.loadInterstitialAd(
                    activity = activity,
                    isUseInsideJudge = isUseInsideJudge,
                    adSwitchStatus = adSwitchStatus,
                    isVip = isVip,
                    tag = tag,
                    adListener = adListener
                )
            }

            AdType.ADTYPE_KS -> {
                if (activity !is FragmentActivity) {
                    ToastUtils.showShort("快手广告请传入FragmentActivity")
                    return
                }

                com.ijianji.lib_kuaishou_ad.AdShowUtils.getInstance()
                    .loadInteractionAd(isUseInsideJudge, adSwitchStatus, isVip, activity, interactionId, tag, object : com.ijianji.lib_kuaishou_ad.AdShowUtils.FullScreenVideoAdInteractionListener {
                        override fun onAdLoadError() {
                            adListener?.onAdLoadError()
                            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
                        }

                        override fun onAdShow() {
                            adListener?.onAdShow()
                        }

                        override fun onAdVideoClick() {
                            adListener?.onAdVideoBarClick()
                        }

                        override fun onAdClose() {
                            adListener?.onAdClose()
                        }

                        override fun onVideoComplete() {
                            adListener?.onVideoComplete()
                        }

                        override fun onVideoError() {
                            adListener?.onVideoError()
                        }

                        override fun onSkippedVideo() {
                            adListener?.onSkippedVideo()
                        }
                    })
            }

            AdType.ADTYPE_GDT -> {
                if (activity !is FragmentActivity) {
                    ToastUtils.showShort("广点通广告请传入FragmentActivity")
                    return
                }
                com.ijianji.libgdtad.AdShowUtils.getInstance()
                    .loadInteractionAd(isUseInsideJudge, adSwitchStatus, isVip, activity, interactionId, tag, object : com.ijianji.libgdtad.AdShowUtils.FullScreenVideoAdInteractionListener {
                        override fun onAdLoadError() {
                            adListener?.onAdLoadError()
                            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
                        }

                        override fun onAdShow() {
                            adListener?.onAdShow()
                        }

                        override fun onAdVideoClick() {
                            adListener?.onAdVideoBarClick()
                        }

                        override fun onAdClose() {
                            adListener?.onAdClose()
                        }

                        override fun onVideoComplete() {
                            adListener?.onVideoComplete()
                        }

                        override fun onVideoError() {
                            adListener?.onVideoError()
                        }

                        override fun onSkippedVideo() {
                            adListener?.onSkippedVideo()
                        }
                    })
            }

            else -> {
                LogUtils.e("加载插屏广告失败: 广告平台不匹配$adType  请核对AdType")
                adListener?.onAdLoadError()
                adListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
            }
        }
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //                                         加载信息流广告                                                                                                                         //
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    @JvmStatic
    fun loadInformationFlowAd(
        activity: ComponentActivity,
        informationTag: String?,
        mExpressContainer: FrameLayout,
    ) {
        loadInformationFlowAd(
            isUseInsideJudge = false,
            adSwitchStatus = false,
            isVip = false,
            activity = activity,
            informationTag = informationTag,
            mExpressContainer = mExpressContainer,
            informationFlowId = adConfig?.informationFlowId,
            widthDp = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
            heightDp = 0f,
            adStatusListener = null
        )
    }

    @JvmStatic
    fun loadInformationFlowAd(
        activity: ComponentActivity,
        informationTag: String?,
        mExpressContainer: FrameLayout,
        adStatusListener: IAdListener?,
    ) {
        loadInformationFlowAd(
            isUseInsideJudge = false,
            adSwitchStatus = false,
            isVip = false,
            activity = activity,
            informationTag = informationTag,
            mExpressContainer = mExpressContainer,
            informationFlowId = adConfig?.informationFlowId,
            widthDp = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
            heightDp = 0f,
            adStatusListener = adStatusListener
        )
    }

    @JvmStatic
    fun loadInformationFlowAd(
        activity: ComponentActivity,
        informationTag: String?,
        mExpressContainer: FrameLayout,
        widthDp: Float,
        heightDp: Float,
        adStatusListener: IAdListener?,
    ) {
        loadInformationFlowAd(
            isUseInsideJudge = false,
            adSwitchStatus = false,
            isVip = false,
            activity = activity,
            informationTag = informationTag,
            mExpressContainer = mExpressContainer,
            informationFlowId = adConfig?.informationFlowId,
            widthDp = widthDp,
            heightDp = heightDp,
            adStatusListener = adStatusListener
        )
    }

    @JvmStatic
    fun loadInformationFlowAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        informationTag: String?,
        mExpressContainer: FrameLayout,
    ) {
        loadInformationFlowAd(
            isUseInsideJudge = isUseInsideJudge,
            adSwitchStatus = adSwitchStatus,
            isVip = isVip,
            activity = activity,
            informationTag = informationTag,
            mExpressContainer = mExpressContainer,
            informationFlowId = adConfig?.informationFlowId,
            widthDp = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
            heightDp = 0f,
            adStatusListener = null
        )
    }

    @JvmStatic
    fun loadInformationFlowAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        informationTag: String?,
        mExpressContainer: FrameLayout,
        adStatusListener: IAdListener?,
    ) {
        loadInformationFlowAd(
            isUseInsideJudge = isUseInsideJudge,
            adSwitchStatus = adSwitchStatus,
            isVip = isVip,
            activity = activity,
            informationTag = informationTag,
            mExpressContainer = mExpressContainer,
            informationFlowId = adConfig?.informationFlowId,
            widthDp = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
            heightDp = 0f,
            adStatusListener = adStatusListener
        )
    }

    @JvmStatic
    fun loadInformationFlowAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        informationTag: String?,
        mExpressContainer: FrameLayout,
        informationFlowId: String?,
        adStatusListener: IAdListener?,
    ) {
        loadInformationFlowAd(
            isUseInsideJudge = isUseInsideJudge,
            adSwitchStatus = adSwitchStatus,
            isVip = isVip,
            activity = activity,
            informationTag = informationTag,
            mExpressContainer = mExpressContainer,
            informationFlowId = informationFlowId,
            widthDp = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
            heightDp = 0f,
            adStatusListener = adStatusListener
        )
    }

    @JvmStatic
    fun loadInformationFlowAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        informationTag: String?,
        mExpressContainer: FrameLayout,
        informationFlowId: String?,
        widthDp: Float,
        heightDp: Float,
        adStatusListener: IAdListener?,
        isProxy:Boolean = false,
    ) {
        if (!isProxy && gravityEngineListener != null){
            loadInformationFlowAd(isUseInsideJudge, adSwitchStatus, isVip, activity, informationTag, mExpressContainer, informationFlowId, widthDp, heightDp, proxyListener(adStatusListener), true)
            return
        }
        if (null == adConfig) {
            LogUtils.e("加载信息流广告 失败:adConfig未初始化")
            adStatusListener?.onAdLoadError()
            adStatusListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
            return
        }
        mExpressContainer.setBackgroundColor(Color.WHITE)
        adConfig!!.flowAdDpWidth = widthDp.toInt()
        adConfig!!.flowAdDpHeight = heightDp.toInt()

        if (mode == "v4") {
            adType = adImformationIDType
        }
        when (adType) {
            AdType.ADTYPE_CSJ, AdType.ADTYPE_GM -> {
                com.fenghuajueli.lib_ad.AdShowUtils.loadInformationFlowAd(
                    isUseInsideJudge = isUseInsideJudge,
                    adSwitchStatus = adSwitchStatus,
                    isVip = isVip,
                    activity = activity,
                    informationTag = informationTag,
                    informationAdId = informationFlowId,
                    adContainer = mExpressContainer,
                    listener = adStatusListener
                )
            }

            AdType.ADTYPE_TP -> {
                com.sy.lib_topon_ad.AdShowUtils.loadFlowAd(
                    activity = activity,
                    isUseInsideJudge = isUseInsideJudge,
                    adSwitchStatus = adSwitchStatus,
                    isVip = isVip,
                    flowContainer = mExpressContainer,
                    tag = informationTag,
                    adListener = adStatusListener
                )
            }

            AdType.ADTYPE_KS -> {
                if (activity !is FragmentActivity) {
                    ToastUtils.showShort("快手广告请传入FragmentActivity")
                    return
                }
                com.ijianji.lib_kuaishou_ad.AdShowUtils.getInstance()
                    .loadFeedAd(isUseInsideJudge, adSwitchStatus, isVip, activity, informationTag, informationFlowId, mExpressContainer, object : com.ijianji.lib_kuaishou_ad.AdShowUtils.AdCloseListener {
                        override fun onAdClose() {
                            adStatusListener?.onAdClose()
                        }

                        override fun onAdError() {
                            adStatusListener?.onAdLoadError()
                            adStatusListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
                        }
                    })
            }

            AdType.ADTYPE_GDT -> {
                if (activity !is FragmentActivity) {
                    ToastUtils.showShort("广点通广告请传入FragmentActivity")
                    return
                }
                com.ijianji.libgdtad.AdShowUtils.getInstance()
                    .loadFeedAd(isUseInsideJudge, adSwitchStatus, isVip, activity, informationTag, informationFlowId, mExpressContainer, object : com.ijianji.libgdtad.AdShowUtils.AdCloseListener {
                        override fun onAdClose() {
                            adStatusListener?.onAdClose()
                        }

                        override fun onAdError() {
                            adStatusListener?.onAdLoadError()
                            adStatusListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
                        }
                    })
            }

            else -> {
                LogUtils.e("加载信息流广告失败: 广告平台不匹配$adType  请核对AdType")
                adStatusListener?.onAdLoadError()
                adStatusListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
            }
        }
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //                                         加载Banner广告                                                                                                                         //
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    @JvmStatic
    fun loadBannerAd(
        activity: ComponentActivity,
        bannerTag: String?,
        bannerContainer: FrameLayout,
    ) {
        loadBannerAd(
            isUseInsideJudge = false,
            adSwitchStatus = false,
            isVip = false,
            activity = activity,
            bannerTag = bannerTag,
            bannerContainer = bannerContainer,
            bannerId = adConfig?.bannerId,
            widthDp = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
            heightDp = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels * 75 / 300f).toFloat(),
            adListener = null,
        )
    }

    @JvmStatic
    fun loadBannerAd(
        activity: ComponentActivity,
        bannerTag: String?,
        bannerContainer: FrameLayout,
        widthDp: Float,
        heightDp: Float,
    ) {
        loadBannerAd(
            isUseInsideJudge = false,
            adSwitchStatus = false,
            isVip = false,
            activity = activity,
            bannerTag = bannerTag,
            bannerContainer = bannerContainer,
            bannerId = adConfig?.bannerId,
            widthDp = widthDp,
            heightDp = heightDp,
            adListener = null,
        )
    }

    @JvmStatic
    fun loadBannerAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        bannerTag: String?,
        bannerContainer: FrameLayout,
    ) {
        loadBannerAd(
            isUseInsideJudge = isUseInsideJudge,
            adSwitchStatus = adSwitchStatus,
            isVip = isVip,
            activity = activity,
            bannerTag = bannerTag,
            bannerContainer = bannerContainer,
            bannerId = adConfig?.bannerId,
            widthDp = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
            heightDp = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels * 75 / 300f).toFloat(),
            adListener = null,
        )
    }

    @JvmStatic
    fun loadBannerAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        bannerTag: String?,
        bannerContainer: FrameLayout,
        bannerId: String?,
        widthDp: Float,
        heightDp: Float,
        adListener: IAdListener?,
        isProxy:Boolean = false
    ) {
        if (!isProxy && gravityEngineListener != null){
            loadBannerAd(isUseInsideJudge, adSwitchStatus, isVip, activity, bannerTag, bannerContainer,bannerId, widthDp, heightDp, proxyListener(adListener), true)
            return
        }
        if (null == adConfig) {
            LogUtils.e("加载Banner广告 失败:adConfig未初始化")
            adListener?.onAdLoadError()
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
            return
        }
        bannerContainer.setBackgroundColor(Color.WHITE)
        adConfig!!.bannerDpWidth = widthDp.toInt()
        adConfig!!.bannerDpHeight = heightDp.toInt()

        if (mode == "v4") {
            adType = adBannerIdType
        }

        when (adType) {
            AdType.ADTYPE_CSJ, AdType.ADTYPE_GM -> {
                com.fenghuajueli.lib_ad.AdShowUtils.loadBannerAd(
                    isUseInsideJudge = isUseInsideJudge,
                    adSwitchStatus = adSwitchStatus,
                    isVip = isVip,
                    activity = activity,
                    bannerAdId = bannerId,
                    bannerTag = bannerTag,
                    bannerContainer = bannerContainer,
                    adListener = adListener
                )
            }

            AdType.ADTYPE_TP -> {
                com.sy.lib_topon_ad.AdShowUtils.loadBannerAd(
                    activity = activity,
                    isUseInsideJudge = isUseInsideJudge,
                    adSwitchStatus = adSwitchStatus,
                    isVip = isVip,
                    bannerContainer = bannerContainer,
                    tag = bannerTag,
                    adListener = adListener
                )
            }

            AdType.ADTYPE_KS -> {
                LogUtils.d("加载banner广告失败: 快手工具类没有banner")
                adListener?.onAdLoadError()
                adListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
            }

            AdType.ADTYPE_GDT -> {
                com.ijianji.libgdtad.AdShowUtils.getInstance().loadBannerAd(isUseInsideJudge, adSwitchStatus, isVip, activity, bannerTag, bannerId, bannerContainer)
            }

            else -> {
                LogUtils.e("加载banner广告失败: 广告平台不匹配$adType  请核对AdType")
            }
        }
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //                                          加载激励视频广告                                                                                                                                        //
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    @JvmStatic
    fun loadRewardVideoAd(activity: ComponentActivity, adListener: RewardAdListener?) {
        loadRewardVideoAd(
            isUseInsideJudge = false,
            adSwitchStatus = false,
            isVip = false,
            activity = activity,
            rewardId = adConfig?.rewardVideoId,
            adListener = adListener
        )
    }

    @JvmStatic
    fun loadRewardVideoAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        adListener: RewardAdListener?,
    ) {
        loadRewardVideoAd(
            isUseInsideJudge = isUseInsideJudge,
            adSwitchStatus = adSwitchStatus,
            isVip = isVip,
            activity = activity,
            rewardId = adConfig?.rewardVideoId,
            adListener = adListener
        )
    }

    @JvmStatic
    fun loadRewardVideoAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        rewardId: String?,
        adListener: RewardAdListener?,
    ) {
        loadRewardVideoAd(
            isUseInsideJudge = isUseInsideJudge,
            adSwitchStatus = adSwitchStatus,
            isVip = isVip,
            activity = activity,
            rewardId = rewardId,
            tag = null,
            adListener = adListener,
            ignoreIntervalTime = false
        )
    }

    @JvmStatic
    fun loadRewardVideoAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        rewardId: String?,
        tag: String?,
        adListener: RewardAdListener?,
        ignoreIntervalTime: Boolean,
        isProxy:Boolean = false
    ) {
        if (!isProxy && gravityEngineListener != null){
            val realListener = adListener?:object :RewardAdListener{
                override fun onAdReward(rewardValue: String?, bundle: Bundle?) = Unit

                override fun onAdRewardAgain(rewardValue: String?, bundle: Bundle?) = Unit
            }
            val proxyListener =  object : RewardAdListener by realListener {
                override fun onAdShow(gravityEngineAdConfig: GravityEngineAdConfig?) {
                    // 拦截上报 引力引擎 广告观看事件
                    gravityEngineListener?.invoke(gravityEngineAdConfig)
                    realListener.onAdShow(gravityEngineAdConfig)
                }
            }
            loadRewardVideoAd(isUseInsideJudge, adSwitchStatus, isVip, activity, rewardId, tag, proxyListener, ignoreIntervalTime, true)
            return
        }
        if (null == adConfig) {
            LogUtils.e("加载激励视频广告 失败:adConfig未初始化")
            adListener?.onAdLoadError()
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
            return
        }
        if (mode == "v4") {
            adType = adIncentiveVideoIdType
        }

        when (adType) {
            AdType.ADTYPE_CSJ, AdType.ADTYPE_GM -> {
                com.fenghuajueli.lib_ad.AdShowUtils.loadRewardVideoAd(
                    isUseInsideJudge = isUseInsideJudge,
                    adSwitchStatus = adSwitchStatus,
                    isVip = isVip,
                    activity = activity,
                    rewardAdId = rewardId,
                    tag = tag,
                    csjRewardInfo = null,
                    listener = adListener,
                    ignoreIntervalTime = ignoreIntervalTime
                )
            }

            AdType.ADTYPE_TP -> {
                com.sy.lib_topon_ad.AdShowUtils.loadRewardAd(
                    activity = activity,
                    isUseInsideJudge = isUseInsideJudge,
                    adSwitchStatus = adSwitchStatus,
                    isVip = isVip,
                    rewardId = rewardId,
                    tag = tag,
                    userId = null,
                    userData = null,
                    adListener = adListener,
                    ignoreIntervalTime = ignoreIntervalTime
                )
            }

            AdType.ADTYPE_KS -> {
                if (activity !is FragmentActivity) {
                    ToastUtils.showShort("快手广告请传入FragmentActivity")
                    return
                }
                loadKsRewardAd(isUseInsideJudge, adSwitchStatus, isVip, activity, rewardId ?: adConfig!!.rewardVideoId, adListener)
            }

            AdType.ADTYPE_GDT -> {
                if (activity !is FragmentActivity) {
                    ToastUtils.showShort("广点通广告请传入FragmentActivity")
                    return
                }
                loadGdtRewardAd(isUseInsideJudge, adSwitchStatus, isVip, activity, rewardId ?: adConfig!!.rewardVideoId, adListener)
            }

            else -> {
                adListener?.onAdLoadError()
                adListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
                LogUtils.e("加载激励视频广告失败: 广告平台不匹配$adType  请核对AdType")
            }
        }
    }

    private fun loadGdtRewardAd(isUseInsideJudge: Boolean, adSwitchStatus: Boolean, isVip: Boolean, activity: FragmentActivity, rewardId: String, adListener: RewardAdListener?) {
        com.ijianji.libgdtad.AdShowUtils.getInstance().loadRewardVideoAd(isUseInsideJudge, adSwitchStatus, isVip, activity, rewardId, object : com.ijianji.libgdtad.AdShowUtils.RewardAdInteractionListener {
            override fun onADLoad() {}
            override fun onVideoCached() {}
            override fun onADShow() {
                adListener?.onAdShow()
            }

            override fun onADExpose() {}
            override fun onReward(var1: Map<String, Any>) {
                adListener?.onAdReward(var1.toString(), null)
            }

            override fun onADClick() {
                adListener?.onAdVideoBarClick()
            }

            override fun onVideoComplete() {
                adListener?.onVideoComplete()
            }

            override fun onADClose() {
                adListener?.onAdClose()
            }

            override fun onError(code: Int, message: String) {
                adListener?.onAdLoadError()
                adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, message)
            }
        })
    }

    private fun loadKsRewardAd(isUseInsideJudge: Boolean, adSwitchStatus: Boolean, isVip: Boolean, activity: FragmentActivity, rewardId: String, adListener: RewardAdListener?) {
        com.ijianji.lib_kuaishou_ad.AdShowUtils.getInstance()
            .loadRewardVideoAd(isUseInsideJudge, adSwitchStatus, isVip, activity, rewardId, object : com.ijianji.lib_kuaishou_ad.AdShowUtils.RewardAdInteractionListener {
                override fun onAdLoadError() {
                    adListener?.onAdLoadError()
                    adListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
                }

                override fun onAdShow() {
                    adListener?.onAdShow()
                }

                override fun onAdVideoClick() {
                    adListener?.onAdVideoBarClick()
                }

                override fun onAdClose() {
                    adListener?.onAdClose()
                }

                override fun onVideoComplete() {
                    adListener?.onVideoComplete()
                }

                override fun onVideoError() {
                    adListener?.onVideoError()
                }

                override fun onRewardVerify() {
                    adListener?.onAdReward(null, null)
                }

                override fun onSkippedVideo() {
                    adListener?.onSkippedVideo()
                }
            })
    }


    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //                                          加载全屏视频广告                                                                                                                                        //
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    @JvmStatic
    fun loadFullScreenVideoAd(activity: ComponentActivity, onVideoAdListener: IAdListener?) {
        loadFullScreenVideoAd(
            isUseInsideJudge = false,
            adSwitchStatus = false,
            isVip = false,
            activity = activity,
            fullVideoId = adConfig?.fullScreenVideoId,
            adListener = onVideoAdListener
        )
    }

    @JvmStatic
    fun loadFullScreenVideoAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        onVideoAdListener: IAdListener?,
    ) {
        loadFullScreenVideoAd(
            isUseInsideJudge = isUseInsideJudge,
            adSwitchStatus = adSwitchStatus,
            isVip = isVip,
            activity = activity,
            fullVideoId = adConfig?.fullScreenVideoId,
            adListener = onVideoAdListener
        )
    }

    @JvmStatic
    fun loadFullScreenVideoAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: ComponentActivity,
        fullVideoId: String?,
        adListener: IAdListener?,
        isProxy:Boolean = false
    ) {

        if (!isProxy && gravityEngineListener != null){
            loadFullScreenVideoAd(isUseInsideJudge, adSwitchStatus, isVip, activity, fullVideoId, proxyListener(adListener), true)
            return
        }
        if (null == adConfig) {
            LogUtils.e("加载全屏视频广告 失败:adConfig未初始化")
            adListener?.onAdLoadError()
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
            return
        }

        if (mode == "v4") {
            adType = adNewInsertFullScreenIdType
        }

        when (adType) {
            AdType.ADTYPE_CSJ, AdType.ADTYPE_GM -> {
                com.fenghuajueli.lib_ad.AdShowUtils.loadFullScreenVideoAd(
                    isUseInsideJudge = isUseInsideJudge,
                    adSwitchStatus = adSwitchStatus,
                    isVip = isVip,
                    activity = activity,
                    fullAdId = fullVideoId,
                    tag = "full_video_csj",
                    listener = adListener
                )
            }

            AdType.ADTYPE_TP -> {
                com.sy.lib_topon_ad.AdShowUtils.loadFullAd(
                    activity = activity,
                    isUseInsideJudge = isUseInsideJudge,
                    adSwitchStatus = adSwitchStatus,
                    isVip = isVip,
                    fullId = fullVideoId,
                    tag = "full_video_topon",
                    adListener = adListener
                )
            }

            AdType.ADTYPE_KS -> {
                if (activity !is FragmentActivity) {
                    ToastUtils.showShort("快手广告请传入FragmentActivity")
                    return
                }
                loadKsFullScreenAd(isUseInsideJudge, adSwitchStatus, isVip, activity, fullVideoId ?: adConfig!!.fullScreenVideoId, adListener)
            }

            AdType.ADTYPE_GDT -> {
                LogUtils.e("加载全屏视频广告失败: 广点通工具类没有全屏视频广告")
                adListener?.onAdLoadError()
                adListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
            }

            else -> {
                adListener?.onAdLoadError()
                adListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
                LogUtils.e("加载全屏视频广告失败: 广告平台不匹配$adType  请核对AdType")
            }
        }
    }

    private fun loadKsFullScreenAd(
        isUseInsideJudge: Boolean,
        adSwitchStatus: Boolean,
        isVip: Boolean,
        activity: FragmentActivity,
        fullVideoId: String,
        onVideoAdListener: IAdListener?,
    ) {
        com.ijianji.lib_kuaishou_ad.AdShowUtils.getInstance().loadFullScreenVideoAd(
            isUseInsideJudge,
            adSwitchStatus,
            isVip,
            activity,
            fullVideoId,
            object : com.ijianji.lib_kuaishou_ad.AdShowUtils.FullScreenVideoAdInteractionListener {
                override fun onAdLoadError() {
                    onVideoAdListener?.onAdLoadError()
                    onVideoAdListener?.onAdLoadError(AdErrorEnum.AD_ERROR)
                }

                override fun onAdShow() {
                    onVideoAdListener?.onAdShow()
                }

                override fun onAdVideoClick() {
                    onVideoAdListener?.onAdVideoBarClick()
                }

                override fun onAdClose() {
                    onVideoAdListener?.onAdClose()
                }

                override fun onVideoComplete() {
                    onVideoAdListener?.onVideoComplete()
                }

                override fun onSkippedVideo() {
                    onVideoAdListener?.onSkippedVideo()
                }

                override fun onVideoError() {
                    onVideoAdListener?.onVideoError()
                }
            })
    }

    private fun ComponentActivity.preloadInterstitialAds(interstitialAdIds: List<String> = emptyList()): IMediationPreloadRequestInfo? {
        if (mode == "v4") {
            adType = adNewInsertHalfScreenIdType
        }
        return if (adType == AdType.ADTYPE_CSJ || adType == AdType.ADTYPE_GM) {
            com.fenghuajueli.lib_ad.AdShowUtils.preloadInterstitialAdsRequestInfo(interstitialAdIds)
        } else {
            if (adType == AdType.ADTYPE_TP) {
                com.sy.lib_topon_ad.AdShowUtils.preLoadInsertAd(this)
            }
            null
        }
    }

    private fun ComponentActivity.preloadRewardAdIds(rewardAdIds: List<String> = emptyList()): IMediationPreloadRequestInfo? {
        if (mode == "v4") {
            adType = adIncentiveVideoIdType
        }
        return if (adType == AdType.ADTYPE_CSJ || adType == AdType.ADTYPE_GM) {
            com.fenghuajueli.lib_ad.AdShowUtils.preloadRewardAdIdsRequestInfo(rewardAdIds)
        } else {
            if (adType == AdType.ADTYPE_TP) {
                com.sy.lib_topon_ad.AdShowUtils.preLoadRewardAd(this)
            }
            null
        }
    }

    private fun ComponentActivity.preloadFeedAdIds(feedAdIds: List<String> = emptyList()): IMediationPreloadRequestInfo? {
        if (mode == "v4") {
            adType = adImformationIDType
        }
        return if (adType == AdType.ADTYPE_CSJ || adType == AdType.ADTYPE_GM) {
            com.fenghuajueli.lib_ad.AdShowUtils.preloadFeedAdIdsRequestInfo(feedAdIds)
        } else {
            null
        }
    }

    private fun ComponentActivity.preloadBannerAdIds(bannerAdIds: List<String> = emptyList()): IMediationPreloadRequestInfo? {
        if (mode == "v4") {
            adType = adBannerIdType
        }
        return if (adType == AdType.ADTYPE_CSJ || adType == AdType.ADTYPE_GM) com.fenghuajueli.lib_ad.AdShowUtils.preloadBannerAdIdsRequestInfo(bannerAdIds) else null
    }

    private fun ComponentActivity.preloadFullAdIds(fullAdIds: List<String> = emptyList()): IMediationPreloadRequestInfo? {
        if (mode == "v4") {
            adType = adNewInsertFullScreenIdType
        }
        return if (adType == AdType.ADTYPE_CSJ || adType == AdType.ADTYPE_GM) com.fenghuajueli.lib_ad.AdShowUtils.preloadFullAdIdsRequestInfo(fullAdIds) else null
    }

    /**
     * 预加载插屏
     */
    @JvmStatic
    fun preloadAds(activity: ComponentActivity) {
        try {
            with(activity) {
                if (AppConfigInfo.APP_DEBUG || debugTest) {
                    adConfig?.apply {
                        val interstitialAdIds = listOf(interactionId)
                        val rewardAdIds = listOf(rewardVideoId)
                        val feedAdIds = listOf(informationFlowId)
                        //            val bannerAdIds = listOf(bannerId)
                        val fullAdIds = listOf(fullScreenVideoId)

                        val requestInfoList = mutableListOf<IMediationPreloadRequestInfo>()
                        preloadInterstitialAds(interstitialAdIds)?.also { requestInfoList.add(it) }
                        preloadRewardAdIds(rewardAdIds)?.also { requestInfoList.add(it) }
                        preloadFeedAdIds(feedAdIds)?.also { requestInfoList.add(it) }
                        //            preloadBannerAdIds(bannerAdIds)?.also { requestInfoList.add(it) }
                        preloadFullAdIds(fullAdIds)?.also { requestInfoList.add(it) }

                        if (requestInfoList.isEmpty()) return
                        com.fenghuajueli.lib_ad.AdShowUtils.preloadAds(activity, requestInfoList.size, 2, requestInfoList)
                    }
                }
            }
        } catch (e: Exception) {
            LogUtils.d("preloadAds: $e")
        }
    }

    fun getIncentiveId(): String {
        return if (mode == "v4") {
            AdV4Config.adIncentiveVideoIdConfig
        } else {
            adConfig?.rewardVideoId ?: ""
        }
    }

    fun proxyListener(listener:IAdListener?):IAdListener{
        val realListener = listener?:object :IAdListener{}
        return object : IAdListener by realListener {
            override fun onAdShow(gravityEngineAdConfig: GravityEngineAdConfig?) {
                // 拦截上报 引力引擎 广告观看事件
                gravityEngineListener?.invoke(gravityEngineAdConfig)
                realListener.onAdShow(gravityEngineAdConfig)
            }
        }
    }
}

internal fun String.toast() {
    if (testToast) {
        ToastUtils.showShort(this)
    }
}