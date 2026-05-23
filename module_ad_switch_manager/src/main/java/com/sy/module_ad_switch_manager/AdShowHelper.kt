package com.sy.module_ad_switch_manager

import android.os.Bundle
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.fragment.app.FragmentActivity
import com.blankj.utilcode.util.LogUtils
import com.blankj.utilcode.util.SizeUtils
import com.fenghuajueli.libbasecoreui.data.adv4.AdV4Type
import com.fenghuajueli.libbasecoreui.data.entity.ad.AdModeConfig
import com.kwad.sdk.core.b.a.it
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_base_ad.IncentiveModeType
import com.sy.lib_base_ad.RewardAdListener
import com.sy.lib_base_ad.SimpleAdListener
import com.sy.lib_base_ad.SplashAdListener
import com.sy.module_ad_switch_manager.AdSwitchManger.adConfig
import com.sy.module_ad_switch_manager.dialog.IncentiveModeTipDialog
import com.sy.module_ad_switch_manager.dialog.PopupConfigDialog
import com.sy.module_ad_switch_manager.listener.IPayEventCallback
import com.sy.module_ad_switch_manager.listener.OnPopupClickButtonListener
import com.sy.module_ad_switch_manager.utils.MmkvUtils
import java.util.*


/**
 * Create by linyue
 * Time:2023/2/16 16:15
 */
object AdShowHelper {
    private const val TAG = "AdShowHelper"

    private const val KEY_V3_SPLASH_SHOWED = "key_v3_splash_showed"
    private const val KEY_V3_INSERT_SHOWED = "key_v3_insert_showed"
    private const val KEY_V3_BANNER_SHOWED = "key_v3_banner_showed"
    private const val KEY_V3_REWARD_SHOWED = "key_v3_reward_showed"
    private const val KEY_V3_FULL_SHOWED = "key_v3_full_showed"
    private const val KEY_V3_INFORMATION_SHOWED = "key_v3_information_showed"

    private const val CLICK_EVENT1 = "click_model_function1"
    private const val CLICK_EVENT2 = "click_model_function2"
    private const val CLICK_EVENT3 = "click_model_function3"
    private const val CLICK_EVENT4 = "click_model_function4"
    private const val CLICK_EVENT5 = "click_model_function5"
    private var clickCount1 = 0
    private var clickCount2 = 0
    private var clickCount3 = 0
    private var clickCount4 = 0
    private var clickCount5 = 0

    //激励模式使用次数统计
    private var incentiveCount = 0

    //激励模式标首次点击
    private var incentiveModeFirstClick = true

    var adModeConfig: AdModeConfig? = null
        private set

    val modelTypeName by lazy { modelTypeName() }
    const val defaultTimeInterval = 180

    @JvmStatic
    fun setModeConfig(_adModeConfig: AdModeConfig?) {
        adModeConfig = _adModeConfig
        LogUtils.d("setModeConfig: 广告模式参数--->${adModeConfig}")
    }

    /**
     * 在有需要展示广告的点击事件中调用
     * @param pos: 功能页 1-5
     */
    @Deprecated("不传TAG在多个功能中调用的回调listener异常，请使用adEvent(vipState, adSwitch, pos, tag, activity, listener)", ReplaceWith("adEvent(vipState, adSwitch, pos, tag, activity, listener)"))
    @JvmStatic
    fun adEvent(
        vipState: Boolean,
        adSwitch: Boolean,
        @androidx.annotation.IntRange(from = 1, to = 5) pos: Int,
        activity: FragmentActivity,
        listener: SimpleAdListener?,
    ) {
        when (pos) {
            1 -> p1FunctionCLick(vipState, adSwitch, pos, CLICK_EVENT1, activity, listener)
            2 -> p2FunctionCLick(vipState, adSwitch, pos, CLICK_EVENT2, activity, listener)
            3 -> p3FunctionCLick(vipState, adSwitch, pos, CLICK_EVENT3, activity, listener)
            4 -> p4FunctionCLick(vipState, adSwitch, pos, CLICK_EVENT4, activity, listener)
            5 -> p5FunctionCLick(vipState, adSwitch, pos, CLICK_EVENT5, activity, listener)
            else -> listener?.onAdLoadError(AdErrorEnum.AD_UNDEFINED, "传入的功能点：$pos，只支持传入功能点击事件范围【1，5】")
        }
    }

    @JvmStatic
    fun adEvent(
        vipState: Boolean,
        adSwitch: Boolean,
        @androidx.annotation.IntRange(from = 1, to = 5) pos: Int,
        tag: String,
        activity: FragmentActivity,
        listener: RewardAdListener?,
    ) {
        when (pos) {
            1 -> p1FunctionCLick(vipState, adSwitch, pos, tag, activity, listener)
            2 -> p2FunctionCLick(vipState, adSwitch, pos, tag, activity, listener)
            3 -> p3FunctionCLick(vipState, adSwitch, pos, tag, activity, listener)
            4 -> p4FunctionCLick(vipState, adSwitch, pos, tag, activity, listener)
            5 -> p5FunctionCLick(vipState, adSwitch, pos, tag, activity, listener)
            else -> listener?.onAdLoadError(AdErrorEnum.AD_UNDEFINED, "传入的功能点：$pos，只支持传入功能点击事件范围【1，5】")
        }
    }

    private fun p1FunctionCLick(
        vipState: Boolean,
        adSwitch: Boolean,
        @androidx.annotation.IntRange(from = 1, to = 5) pos: Int,
        tag: String,
        activity: FragmentActivity,
        listener: RewardAdListener?,
    ) {
        clickCount1++
        checkClickCanShowAd(vipState, adSwitch, clickCount1, "功能${pos}广告", adModeConfig?.click_model_function1) { showAd ->
            if (showAd) {
                showAd(activity, adModeConfig!!.click_model_function1.ad_type, tag, listener)
                clickCount1 = 0
            } else {
                "后台配置参数不符合显示功能${pos}广告，更改点击次数试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    private fun p2FunctionCLick(
        vipState: Boolean,
        adSwitch: Boolean,
        @androidx.annotation.IntRange(from = 1, to = 5) pos: Int,
        tag: String,
        activity: FragmentActivity,
        listener: RewardAdListener?,
    ) {
        clickCount2++
        checkClickCanShowAd(vipState, adSwitch, clickCount2, "功能${pos}广告", adModeConfig?.click_model_function2) { showAd ->
            if (showAd) {
                showAd(activity, adModeConfig!!.click_model_function2.ad_type, tag, listener)
                clickCount2 = 0
            } else {
                "后台配置参数不符合显示功能${pos}广告，更改点击次数试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    private fun p3FunctionCLick(
        vipState: Boolean,
        adSwitch: Boolean,
        @androidx.annotation.IntRange(from = 1, to = 5) pos: Int,
        tag: String,
        activity: FragmentActivity,
        listener: RewardAdListener?,
    ) {
        clickCount3++
        checkClickCanShowAd(vipState, adSwitch, clickCount3, "功能${pos}广告", adModeConfig?.click_model_function3) { showAd ->
            if (showAd) {
                showAd(activity, adModeConfig!!.click_model_function3.ad_type, tag, listener)
                clickCount3 = 0
            } else {
                "后台配置参数不符合显示功能${pos}广告，更改点击次数试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    private fun p4FunctionCLick(
        vipState: Boolean,
        adSwitch: Boolean,
        @androidx.annotation.IntRange(from = 1, to = 5) pos: Int,
        tag: String,
        activity: FragmentActivity,
        listener: RewardAdListener?,
    ) {
        clickCount4++
        checkClickCanShowAd(vipState, adSwitch, clickCount4, "功能${pos}广告", adModeConfig?.click_model_function4) { showAd ->
            if (showAd) {
                showAd(activity, adModeConfig!!.click_model_function4.ad_type, tag, listener)
                clickCount4 = 0
            } else {
                "后台配置参数不符合显示功能${pos}广告，更改点击次数试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    private fun p5FunctionCLick(
        vipState: Boolean,
        adSwitch: Boolean,
        @androidx.annotation.IntRange(from = 1, to = 5) pos: Int,
        tag: String,
        activity: FragmentActivity,
        listener: RewardAdListener?,
    ) {
        clickCount5++
        checkClickCanShowAd(vipState, adSwitch, clickCount5, "功能${pos}广告", adModeConfig?.click_model_function5) { showAd ->
            if (showAd) {
                showAd(activity, adModeConfig!!.click_model_function5.ad_type, tag, listener)
                clickCount5 = 0
            } else {
                "后台配置参数不符合显示功能${pos}广告，更改点击次数试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    /**
     * 展示“看广告”或“购买会员”弹窗;
     * 调用这个方法后需要把正常业务代码写在 eventCallback.onNormalExecute方法中
     * @param payState: 付费配置开关
     * @param vipState: 是否是会员
     * @param adCallback:广告回调
     * @param eventCallback:
     */
    @Deprecated(
        message = "不传TAG在多个功能中调用的回调adCallback异常, 请使用payEvent(payState: Boolean, vipState: Boolean, activity: FragmentActivity, adCallback: RewardAdListener?, eventCallback: IPayEventCallback)",
        replaceWith = ReplaceWith("payEvent(payState: Boolean, vipState: Boolean, activity: FragmentActivity, adCallback: RewardAdListener?, eventCallback: IPayEventCallback)")
    )
    @JvmStatic
    fun payEvent(
        payState: Boolean,
        vipState: Boolean,
        activity: FragmentActivity,
        adCallback: RewardAdListener?,
        eventCallback: IPayEventCallback,
    ) {
        payEvent(
            payState = payState,
            vipState = vipState,
            activity = activity,
            adCallback = adCallback,
            eventCallback = eventCallback,
            rewardId = AdSwitchManger.adConfig?.rewardVideoId ?: "",
            tag = "${System.currentTimeMillis()}"
        )
    }

    @JvmStatic
    fun payEvent(
        payState: Boolean,
        vipState: Boolean,
        activity: FragmentActivity,
        adCallback: RewardAdListener?,
        rewardId: String = AdSwitchManger.adConfig?.rewardVideoId ?: "",
        tag: String = "${System.currentTimeMillis()}",
        eventCallback: IPayEventCallback,
    ) {
        if (vipState) {
            LogUtils.d("payEvent: VIP正常使用")
            eventCallback.onNormalExecute()
            return
        }

        if (!payState) {
            LogUtils.d("payEvent: 付费总开关关闭，正常使用")
            eventCallback.onNormalExecute()
            return
        }

        val payModel = adModeConfig?.pay_model
        if (payModel != null) {
            if (payModel.pay_switch == 1 && payModel.dialog_switch == 1) {
                val dialog = PopupConfigDialog(activity)
                dialog.setOnPopupClickButtonListener(object : OnPopupClickButtonListener {
                    override fun onCancelClick() {
                        dialog.dismiss()
                        eventCallback.onCloseDialog()
                    }

                    override fun onAdClick() {
                        dialog.dismiss()
                        AdSwitchManger.loadRewardVideoAd(
                            isUseInsideJudge = false,
                            adSwitchStatus = false,
                            isVip = false,
                            activity = activity,
                            rewardId = rewardId,
                            tag = tag,
                            adListener = adCallback,
                            ignoreIntervalTime = false
                        )
                    }

                    override fun onVipClick() {
                        dialog.dismiss()
                        eventCallback.onGotoBuyVip()
                    }
                })
                dialog.show()
            } else if (payModel.pay_switch == 1) {
                eventCallback.onGotoBuyVip()
            } else {
                LogUtils.d("payEvent: 付费模式开关关闭，正常使用")
                eventCallback.onNormalExecute()
            }
            return
        }

        LogUtils.d("payEvent: 模式参数为空，正常使用")
        eventCallback.onNormalExecute()
    }

    /**
     * @param rewardId 激励广告id 不能直接用 AdSwitchManger.adConfig?.rewardVideoId ?: ""
     * 因为要用到广告配置自定义渠道的版本号，版本号配置成APP的版本号时，广告ID不会返回，此时激励模式不应该显示激励广告，
     */
    @JvmStatic
    fun incentiveModeEvent(
        payState: Boolean,
        vipState: Boolean,
        adSwitch: Boolean,
        activity: FragmentActivity,
        adCallback: RewardAdListener?,
        rewardId: String,
        tag: String,
        eventCallback: IPayEventCallback,
        onNoIncentiveMode: () -> Unit,
        onDialogShowBefore: () -> Unit
    ) {
        if (vipState) {
            LogUtils.d("incentiveModeClickEvent: VIP正常使用")
            "VIP正常使用".toast()
            eventCallback.onNormalExecute()
            return
        }

        val incentiveMode = AdSwitchManger.incentiveMode
        if (incentiveMode.incentiveModeSwitch) {
            //走激励模式
            val firstClick = incentiveMode.incentiveStartSwitch && incentiveModeFirstClick
            LogUtils.d("incentiveModeClickEvent: 激励模式首点开关$firstClick ${if (firstClick) "首点开启，不统计次数" else "首点关闭，统计次数"}")
            if (!firstClick) {
                incentiveCount++
            }
            if (firstClick || incentiveCount > incentiveMode.incentiveFreeTimes) {
                LogUtils.d("incentiveModeClickEvent: 超过激励模式免费次数，激励模式生效，当前次数:$incentiveCount，后台配置次数:${incentiveMode.incentiveFreeTimes},当前后台配置 ${incentiveMode.incentiveModeType.desc}")
                val needVip = incentiveMode.incentiveModeType == IncentiveModeType.INCENTIVE_PAY && payState
                val needAd = (adModeConfig?.excitation?._switch == 1) && adSwitch && rewardId.isNotBlank()
                LogUtils.d("incentiveModeClickEvent: 检查是否满足卡付费：付费开关$payState,激励模式有付费${incentiveMode.incentiveModeType == IncentiveModeType.INCENTIVE_PAY}｝")
                LogUtils.d("incentiveModeClickEvent: 检查是否满足卡广告：广告开关$adSwitch,广告模式配置的激励视频开关${adModeConfig?.excitation?._switch == 1}，激励广告ID为空：${rewardId.isBlank()}")

                if (!needVip && !needAd) {
                    LogUtils.d("incentiveModeClickEvent: 激励模式下不满足激励模式条件，正常使用")
                    eventCallback.onNormalExecute()
                } else if (needVip && !needAd) {
                    LogUtils.d("incentiveModeClickEvent: 激励模式下只满足激励模式付费，跳转购买会员")
                    eventCallback.onGotoBuyVip()
                } else {
                    LogUtils.d("incentiveModeClickEvent: 激励模式下满足激励模式广告${if (needVip) "、付费" else ""}，弹窗选择")
                    onDialogShowBefore()
                    val dialog = IncentiveModeTipDialog(context = activity, needVip = needVip, incentiveFreeTimes = incentiveMode.incentiveFreeTimes, firstClick = firstClick)
                    dialog.setOnPopupClickButtonListener(object : OnPopupClickButtonListener {
                        override fun onCancelClick() {
                            eventCallback.onCloseDialog()
                        }

                        override fun onAdClick() {
                            AdSwitchManger.loadRewardVideoAd(
                                isUseInsideJudge = false,
                                adSwitchStatus = false,
                                isVip = false,
                                activity = activity,
                                rewardId = rewardId,
                                tag = tag,
                                adListener = object : RewardAdListener {
                                    override fun onAdClose() {
                                        adCallback?.onAdClose()
                                    }

                                    override fun onAdLoadError(errorCode: AdErrorEnum, errorMessage: String?) {
                                        adCallback?.onAdLoadError(errorCode, errorMessage)
                                    }

                                    override fun onAdLoadError(errorMessage: String?) {
                                        adCallback?.onAdLoadError(errorMessage)
                                    }

                                    override fun onAdReward(rewardValue: String?, bundle: Bundle?) {
                                        incentiveCount = 0
                                        incentiveModeFirstClick = false
                                        adCallback?.onAdReward(rewardValue, bundle)
                                    }

                                    override fun onAdRewardAgain(rewardValue: String?, bundle: Bundle?) {
                                        adCallback?.onAdRewardAgain(rewardValue, bundle)
                                    }

                                    override fun onAdShow() {
                                        adCallback?.onAdShow()
                                    }

                                    override fun onAdVideoBarClick() {
                                        adCallback?.onAdVideoBarClick()
                                    }

                                    override fun onSkippedVideo() {
                                        adCallback?.onSkippedVideo()
                                    }

                                    override fun onVideoComplete() {
                                        adCallback?.onVideoComplete()
                                    }

                                    override fun onVideoError() {
                                        adCallback?.onVideoError()
                                    }

                                },
                                ignoreIntervalTime = false
                            )
                        }

                        override fun onVipClick() {
                            eventCallback.onGotoBuyVip()
                        }
                    })
                    dialog.show()
                }
            } else {
                LogUtils.d("incentiveModeClickEvent: 当前处于激励模式免费次数范围内，当前次数:$incentiveCount，后台配置次数:${incentiveMode.incentiveFreeTimes}，正常使用")
                eventCallback.onNormalExecute()
            }
        } else {
            //走原有卡付费/卡广告逻辑
            LogUtils.d("incentiveModeClickEvent: 激励模式关闭，不弹激励解锁,走原有卡付费/卡广告逻辑,根据运营需求处理")
            onNoIncentiveMode()
        }
    }

    private fun showAd(activity: FragmentActivity, adType: Int, tag: String?, listener: RewardAdListener?) {
        when (adType) {
            1 -> {
                LogUtils.d("showAd: 显示插屏广告")
                AdSwitchManger.loadInteractionAd(activity, tag ?: "insertAd", listener)
            }

            2 -> {
                LogUtils.d("showAd: 显示全屏广告")
                AdSwitchManger.loadFullScreenVideoAd(activity, listener)
            }

            3 -> {
                LogUtils.d("showAd: 显示激励广告")
                AdSwitchManger.loadRewardVideoAd(
                    isUseInsideJudge = false,
                    adSwitchStatus = false,
                    isVip = false,
                    activity = activity,
                    rewardId = AdSwitchManger.adConfig?.rewardVideoId,
                    tag = tag,
                    adListener = listener,
                    ignoreIntervalTime = false
                )
            }

            else -> {
                LogUtils.d("showAd: 广告类型不存在：$adType---请检查广告参数")
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    /**
     * 兼容v2广告模式展示插屏广告
     * @param activity FragmentActivity
     * @param adSwitch Boolean
     * @param vipState Boolean
     * @param tag String?
     * @param listener AdStatusListener?
     */
    @JvmStatic
    fun showInsertAd(
        vipState: Boolean,
        adSwitch: Boolean,
        activity: ComponentActivity,
        tag: String?,
        listener: IAdListener?,
    ) {
        val timeKey = tag ?: KEY_V3_INSERT_SHOWED
        checkTimeCanShowAd(vipState, adSwitch, timeKey, "插屏广告", adModeConfig?.insert_screen_half) { showAd ->
            if (showAd) {
                AdSwitchManger.loadInteractionAd(activity, timeKey, listener)
            } else {
                "后台配置参数不符合显示插屏广告，时间间隔改小点试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    @JvmStatic
    fun showBannerAd(
        vipState: Boolean,
        adSwitch: Boolean,
        activity: ComponentActivity,
        container: FrameLayout,
        tag: String?,
        widthDp: Float = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
        heightDp: Float = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels * 75 / 300f).toFloat(),
        listener: IAdListener? = null,
    ) {
        val timeKey = tag ?: KEY_V3_BANNER_SHOWED
        checkTimeCanShowAd(vipState, adSwitch, timeKey, "banner广告", adModeConfig?.banner) { showAd ->
            if (showAd) {
                AdSwitchManger.loadBannerAd(
                    isUseInsideJudge = false,
                    adSwitchStatus = false,
                    isVip = false,
                    activity = activity,
                    bannerTag = timeKey,
                    bannerContainer = container,
                    bannerId = adConfig?.bannerId,
                    widthDp = widthDp,
                    heightDp = heightDp,
                    adListener = listener
                )
            } else {
                "后台配置参数不符合显示banner广告，时间间隔改小点试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    @JvmStatic
    fun showBannerAd(
        vipState: Boolean,
        adSwitch: Boolean,
        activity: ComponentActivity,
        container: FrameLayout,
        tag: String?,
        widthDp: Float = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
        heightDp: Float = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels * 75 / 300f).toFloat(),
    ) {
        val timeKey = tag ?: KEY_V3_BANNER_SHOWED
        checkTimeCanShowAd(vipState, adSwitch, timeKey, "banner广告", adModeConfig?.banner) { showAd ->
            if (showAd) {
                AdSwitchManger.loadBannerAd(activity, timeKey, container, widthDp, heightDp)
            } else {
                "后台配置参数不符合显示banner广告，时间间隔改小点试试".toast()
            }
        }
    }

    @JvmStatic
    fun showBannerAd(
        vipState: Boolean,
        adSwitch: Boolean,
        activity: ComponentActivity,
        container: FrameLayout,
        tag: String?,
        listener: IAdListener?,
    ) {
        val timeKey = tag ?: KEY_V3_BANNER_SHOWED
        checkTimeCanShowAd(vipState, adSwitch, timeKey, "banner广告", adModeConfig?.banner) { showAd ->
            if (showAd) {
                AdSwitchManger.loadBannerAd(
                    isUseInsideJudge = false,
                    adSwitchStatus = false,
                    isVip = false,
                    activity = activity,
                    bannerTag = timeKey,
                    bannerContainer = container,
                    bannerId = adConfig?.bannerId,
                    widthDp = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
                    heightDp = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels * 75 / 300f).toFloat(),
                    adListener = listener
                )
            } else {
                "后台配置参数不符合显示banner广告，时间间隔改小点试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    @JvmStatic
    fun showBannerAd(
        vipState: Boolean,
        adSwitch: Boolean,
        activity: ComponentActivity,
        container: FrameLayout,
        tag: String?,
    ) {
        val timeKey = tag ?: KEY_V3_BANNER_SHOWED
        checkTimeCanShowAd(vipState, adSwitch, timeKey, "banner广告", adModeConfig?.banner) { showAd ->
            if (showAd) {
                AdSwitchManger.loadBannerAd(
                    activity,
                    timeKey,
                    container,
                    SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
                    SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels * 75 / 300f).toFloat()
                )
            } else {
                "后台配置参数不符合显示banner广告，时间间隔改小点试试".toast()
            }
        }
    }

    /**
     *
     *
     * @param vipState
     * @param adSwitch
     * @param activity
     * @param tag
     * @param listener
     */
    @JvmStatic
    fun showRewardAd(
        vipState: Boolean,
        adSwitch: Boolean,
        activity: ComponentActivity,
        listener: RewardAdListener?,
    ) {
        checkTimeCanShowAd(vipState, adSwitch, KEY_V3_REWARD_SHOWED, "激励视频广告", adModeConfig?.excitation) { showAd ->
            if (showAd) {
                AdSwitchManger.loadRewardVideoAd(activity, listener)
            } else {
                "后台配置参数不符合显示banner广告，时间间隔改小点试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    @JvmStatic
    fun showRewardAd(
        vipState: Boolean,
        adSwitch: Boolean,
        activity: ComponentActivity,
        rewardId: String,
        tag: String,
        listener: RewardAdListener?,
    ) {
        checkTimeCanShowAd(vipState, adSwitch, KEY_V3_REWARD_SHOWED, "激励视频广告", adModeConfig?.excitation) { showAd ->
            if (showAd) {
                AdSwitchManger.loadRewardVideoAd(
                    isUseInsideJudge = false,
                    adSwitchStatus = false,
                    isVip = false,
                    activity = activity,
                    rewardId = rewardId,
                    tag = tag,
                    adListener = listener,
                    ignoreIntervalTime = false
                )
            } else {
                "后台配置参数不符合显示banner广告，时间间隔改小点试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    @JvmStatic
    fun showFullAd(
        vipState: Boolean,
        adSwitch: Boolean,
        activity: ComponentActivity,
        listener: IAdListener?,
    ) {
        checkTimeCanShowAd(vipState, adSwitch, KEY_V3_FULL_SHOWED, "全屏广告", adModeConfig?.insert_screen_full) { showAd ->
            if (showAd) {
                AdSwitchManger.loadFullScreenVideoAd(activity, listener)
            } else {
                "后台配置参数不符合显示全屏广告，时间间隔改小点试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    /**
     * 兼容v2广告模式展示开屏广告
     * @param activity FragmentActivity
     * @param mSplashContainer FrameLayout
     * @param listener OnSplashAdListener
     */
    @JvmStatic
    fun showSplashAd(
        adSwitch: Boolean,
        activity: ComponentActivity,
        mSplashContainer: FrameLayout,
        listener: SplashAdListener,
    ) {
        checkTimeCanShowAd(false, adSwitch, KEY_V3_SPLASH_SHOWED, "开屏广告", adModeConfig?.open_screen) { showAd ->
            if (showAd) {
                AdSwitchManger.loadSplashAd(activity, mSplashContainer, listener)
            } else {
                "后台配置参数不符合显示开屏广告，时间间隔改小点试试".toast()
                listener.jumpToMain()
            }
        }
    }


    /**
     *
     * @param vipState Boolean  是否是vip
     * @param adState Boolean   是否开启了广告总开关
     * @param activity FragmentActivity
     * @param tag String?
     * @param container FrameLayout
     */
    @JvmStatic
    fun showInformationAd(
        vipState: Boolean,
        adSwitch: Boolean,
        activity: ComponentActivity,
        container: FrameLayout,
        tag: String?,
        widthDp: Float = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
        heightDp: Float = 0f,
        listener: IAdListener? = null,
    ) {
        val timeKey = tag ?: KEY_V3_INFORMATION_SHOWED
        checkTimeCanShowAd(vipState, adSwitch, timeKey, "信息流广告", adModeConfig?.information) { showAd ->
            if (showAd) {
                AdSwitchManger.loadInformationFlowAd(activity, timeKey, container, widthDp, heightDp, listener)
            } else {
                "后台配置参数不符合显示信息流广告，时间间隔改小点试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    @JvmStatic
    fun showInformationAd(
        vipState: Boolean,
        adSwitch: Boolean,
        activity: ComponentActivity,
        container: FrameLayout,
        tag: String?,
        widthDp: Float = SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(),
        heightDp: Float = 0f,
    ) {
        val timeKey = tag ?: KEY_V3_INFORMATION_SHOWED
        checkTimeCanShowAd(vipState, adSwitch, timeKey, "信息流广告", adModeConfig?.information) { showAd ->
            if (showAd) {
                AdSwitchManger.loadInformationFlowAd(activity, timeKey, container, widthDp, heightDp, null)
            } else {
                "后台配置参数不符合显示信息流广告，时间间隔改小点试试".toast()
            }
        }
    }

    @JvmStatic
    fun showInformationAd(
        vipState: Boolean,
        adSwitch: Boolean,
        activity: ComponentActivity,
        container: FrameLayout,
        tag: String?,
        listener: IAdListener? = null,
    ) {
        val timeKey = tag ?: KEY_V3_INFORMATION_SHOWED
        checkTimeCanShowAd(vipState, adSwitch, timeKey, "信息流广告", adModeConfig?.information) { showAd ->
            if (showAd) {
                AdSwitchManger.loadInformationFlowAd(activity, timeKey, container, SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(), 0f, listener)
            } else {
                "后台配置参数不符合显示信息流广告，时间间隔改小点试试".toast()
                listener?.onAdLoadError()
                listener?.onAdLoadError(AdErrorEnum.AD_UNSATISFIED_SHOW)
            }
        }
    }

    @JvmStatic
    fun showInformationAd(
        vipState: Boolean,
        adSwitch: Boolean,
        activity: ComponentActivity,
        container: FrameLayout,
        tag: String?,
    ) {
        val timeKey = tag ?: KEY_V3_INFORMATION_SHOWED
        checkTimeCanShowAd(vipState, adSwitch, timeKey, "信息流广告", adModeConfig?.information) { showAd ->
            if (showAd) {
                AdSwitchManger.loadInformationFlowAd(activity, timeKey, container, SizeUtils.px2dp(activity.resources.displayMetrics.widthPixels.toFloat()).toFloat(), 0f, null)
            } else {
                "后台配置参数不符合显示信息流广告，时间间隔改小点试试".toast()
            }
        }
    }

    /**
     * 检查时间间隔
     *
     * @param vipState
     * @param adSwitch
     * @param timeKey
     * @param logTag
     * @param config
     * @param callBack
     */
    fun checkTimeCanShowAd(
        vipState: Boolean,
        adSwitch: Boolean,
        timeKey: String,
        logTag: String,
        config: AdModeConfig.SubConfig?,
        callBack: (showAd: Boolean) -> Unit,
    ) {
        if (vipState) {
            LogUtils.d("checkTimeCanShowAd: VIP不显示广告")
            callBack(false)
            return
        }

        if (!adSwitch) {
            LogUtils.d("checkTimeCanShowAd: 广告总开关关闭")
            callBack(false)
            return
        }

        var timeInterval = defaultTimeInterval
        if (config != null) {
            if (config._switch != 1) {
                LogUtils.d("checkTimeCanShowAd: ${logTag}开关关闭")
                callBack(false)
                return
            }
            timeInterval = config.time_interval
        }

        if (logTag == "开屏广告" && null != config) {
            LogUtils.d("checkTimeCanShowAd: 模式参数为空，开屏广告必须展示")
            callBack(true)
            return
        }

        if (timeInterval < 1) {
            LogUtils.d("checkTimeCanShowAd: 显示${modelTypeName}控制的$logTag---时间间隔${timeInterval}秒---时间间隔小于1，必弹广告")
            callBack(true)
            return
        }

        val currTime = Calendar.getInstance().timeInMillis
        val diffTime = currTime - MmkvUtils.get(timeKey, 0L)

        if (diffTime > timeInterval * 1000) {
            if (null != config) {
                LogUtils.d("checkTimeCanShowAd: 显示${modelTypeName}控制的$logTag---时间间隔${timeInterval}秒---当前间隔${diffTime / 1000}秒")
            } else {
                LogUtils.d("checkTimeCanShowAd: 模式参数为空，显示普通的$logTag---时间间隔${timeInterval}秒---当前间隔${diffTime / 1000}秒")
            }
            callBack(true)
            MmkvUtils.save(timeKey, currTime)
            return
        }

        LogUtils.d("checkTimeCanShowAd: 不显示${logTag}---时间间隔${timeInterval}秒---当前间隔${diffTime / 1000}秒")
        callBack(false)
    }

    /**
     * 检查点击次数
     *
     * @param vipState
     * @param adSwitch
     * @param timeKey
     * @param logTag
     * @param config
     * @param callBack
     */
    private fun checkClickCanShowAd(
        vipState: Boolean,
        adSwitch: Boolean,
        clickCount: Int,
        logTag: String,
        config: AdModeConfig.SubConfig?,
        callBack: (showAd: Boolean) -> Unit,
    ) {
        if (vipState) {
            LogUtils.d("checkClickCanShowAd: VIP不显示广告")
            callBack(false)
            return
        }

        if (!adSwitch) {
            LogUtils.d("checkClickCanShowAd: 广告总开关关闭")
            callBack(false)
            return
        }

        if (config != null) {
            if (config._switch != 1) {
                LogUtils.d("checkClickCanShowAd: ${logTag}开关关闭")
                callBack(false)
                return
            }

            if (config.first_click == 1) {
                LogUtils.d("checkClickCanShowAd: ${logTag}首点开关打开")
                config.first_click = 0
                callBack(true)
                return
            }

            if (config.click_times < 1) {
                LogUtils.d("checkClickCanShowAd: 显示${logTag}---点击次数${config.click_times}---次数小于1，必弹广告")
                callBack(true)
                return
            }

            if (clickCount > config.click_times) {
                LogUtils.d("checkClickCanShowAd: 显示${logTag}---点击次数${config.click_times}---当前点击次数${clickCount}")
                callBack(true)
                return
            }

            LogUtils.d("checkClickCanShowAd: 不显示${logTag}---点击次数${config.click_times}---当前点击次数${clickCount}")
            callBack(false)
            return
        }

        LogUtils.d("checkClickCanShowAd: 模式参数为空，不显示${logTag}")
        callBack(false)
    }

    private fun modelTypeName(): String {
        return when (adModeConfig?.type) {
            0 -> "安全模式"
            1 -> "常规模式"
            2 -> "暴击模式"
            else -> ""
        }
    }
}