package com.fenghuajueli.lib_ad.reward

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTRewardVideoAd
import com.bytedance.sdk.openadsdk.mediation.ad.MediationAdSlot
import com.fenghuajueli.lib_ad.TAG
import com.fenghuajueli.lib_ad.getGravityEngineAdConfig
import com.fenghuajueli.lib_ad.log
import com.fenghuajueli.lib_ad.printShowInfo
import com.fenghuajueli.lib_ad.toast
import com.sy.lib_base_ad.AdConfig
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.AdType
import com.sy.lib_base_ad.CsjRewardInfo
import com.sy.lib_base_ad.RewardAdListener
import com.sy.lib_base_ad.px2dp


/**
 * 开启聚合SDK的服务端验证功能后，请不要在第三方ADN重复配置这些代码位的服务端验证，否则可能会导致奖励发放出现问题。
 *
 */
class AdRewardManager(
    private val activity: ComponentActivity,
    private val rewardId: String?,
    private val adConfig: AdConfig,
    private val adListener: RewardAdListener?,
    private val tag: String,
) : LifecycleEventObserver {

    private val logTag = "激励视频广告"

    init {
        activity.lifecycle.addObserver(this)
    }

    private var mTTRewardVideoAd: TTRewardVideoAd? = null

    private var mRewardVideoListener = object : TTAdNative.RewardVideoAdListener {
        override fun onError(code: Int, message: String) {
            TAG.log("${logTag}加载错误 onError code = $code msg = $message")
            "$logTag 加载错误 $code".toast()
            adListener?.onAdLoadError(message)
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, message)
        }

        override fun onRewardVideoAdLoad(ttRewardVideoAd: TTRewardVideoAd?) {
            TAG.log("${logTag}加载完成")
            "$logTag 加载完成".toast()
            mTTRewardVideoAd = ttRewardVideoAd
            showRewardVideoAd()
        }

        @Deprecated("Deprecated in Java")
        override fun onRewardVideoCached() {
        }

        override fun onRewardVideoCached(ttRewardVideoAd: TTRewardVideoAd?) {
            TAG.log("${logTag}使用缓存加载完成")
            "$logTag 使用缓存加载完成".toast()
            mTTRewardVideoAd = ttRewardVideoAd
            showRewardVideoAd()
        }
    }
    private var mRewardVideoAdInteractionListener = object : TTRewardVideoAd.RewardAdInteractionListener {
        override fun onAdShow() {
            TAG.log("${logTag}展示")
            adListener?.onAdShow()
            mTTRewardVideoAd?.apply {
                adListener?.onAdShow(mediationManager.getGravityEngineAdConfig(AdType.Reward,rewardId))
            }
        }

        override fun onAdVideoBarClick() {
            TAG.log("${logTag}点击")
            adListener?.onAdVideoBarClick()
        }

        override fun onAdClose() {
            TAG.log("${logTag}关闭")
            adListener?.onAdClose()
        }

        override fun onVideoComplete() {
            TAG.log("${logTag}完成")
            adListener?.onVideoComplete()
        }

        override fun onVideoError() {
            TAG.log("${logTag}视频错误")
            adListener?.onAdLoadError()
        }

        override fun onSkippedVideo() {
            TAG.log("${logTag}跳过")
            adListener?.onSkippedVideo()
        }

        @Deprecated("Deprecated in Java")
        override fun onRewardVerify(b: Boolean, i: Int, s: String, i1: Int, s1: String) {
        }

        override fun onRewardArrived(isRewardValid: Boolean, rewardType: Int, extraInfo: Bundle?) {
            TAG.log("${logTag}奖励到达")
            adListener?.onAdReward("$extraInfo", extraInfo)
        }
    }

    private val mRewardVideoAdPlayAgainInteractionListener = object : TTRewardVideoAd.RewardAdInteractionListener {
        override fun onAdShow() {
            TAG.log("${logTag}展示")
            mTTRewardVideoAd?.apply {
                adListener?.onAdShow(mediationManager.getGravityEngineAdConfig(AdType.Reward,rewardId))
            }
            adListener?.onAdShow()
        }

        override fun onAdVideoBarClick() {
            TAG.log("${logTag}点击")
            adListener?.onAdVideoBarClick()
        }

        override fun onAdClose() {
            TAG.log("${logTag}关闭")
            adListener?.onAdClose()
        }

        override fun onVideoComplete() {
            TAG.log("${logTag}完成")
            adListener?.onVideoComplete()
        }

        override fun onVideoError() {
            TAG.log("${logTag}视频错误")
            adListener?.onAdLoadError()
        }

        override fun onSkippedVideo() {
            TAG.log("${logTag}跳过")
            adListener?.onSkippedVideo()
        }

        @Deprecated("Deprecated in Java")
        override fun onRewardVerify(b: Boolean, i: Int, s: String, i1: Int, s1: String) {
        }

        override fun onRewardArrived(isRewardValid: Boolean, rewardType: Int, extraInfo: Bundle?) {
            TAG.log("${logTag}再次获得奖励到达")
            adListener?.onAdRewardAgain("$extraInfo", extraInfo)
        }
    }


    fun loadRewardAd(rewardInfo: CsjRewardInfo?) {
        if (rewardId.isNullOrEmpty()) {
            TAG.log("loadSplashAd: ${logTag}ID为空，不加载${logTag}")
            "$logTag ID为空".toast()
            adListener?.onAdLoadError("${logTag}ID为空，不加载${logTag}")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}ID为空，不加载${logTag}")
            return
        }

        val displayMetrics = activity.resources.displayMetrics
        val widthPixels = displayMetrics.widthPixels
        val heightPixels = displayMetrics.heightPixels
        val builder = AdSlot.Builder()
            .setCodeId(rewardId)
            .setOrientation(adConfig.rewardOrientation.num)
            .setImageAcceptedSize(widthPixels, heightPixels) // 单位px
            .setExpressViewAcceptedSize(widthPixels.px2dp, heightPixels.px2dp)

        if (rewardInfo != null) {
            builder.setUserID(rewardInfo.userId)
            val mediationAdSlotBuilder = MediationAdSlot.Builder()
                .setRewardName(rewardInfo.rewardName)
                .setRewardAmount(rewardInfo.rewardAmount)
            rewardInfo.mediaExtra.forEach {
                mediationAdSlotBuilder.setExtraObject(it.key.platformName, it.value)
            }
            builder.setMediationAdSlot(mediationAdSlotBuilder.build())
        }
        val adNativeLoader = TTAdSdk.getAdManager().createAdNative(activity)
        adNativeLoader.loadRewardVideoAd(builder.build(), mRewardVideoListener)
    }

    private fun showRewardVideoAd() {
        mTTRewardVideoAd?.apply {
            setRewardAdInteractionListener(mRewardVideoAdInteractionListener)
//            setRewardPlayAgainInteractionListener(mRewardVideoAdPlayAgainInteractionListener)
            showRewardVideoAd(activity)

            mediationManager?.printShowInfo()
        }
    }


    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_DESTROY) {
            TAG.log("onStateChanged: ${logTag}ON_DESTROY")
            mTTRewardVideoAd?.mediationManager?.destroy()
            rewardManagerMap.remove(tag)
            activity.lifecycle.removeObserver(this)
        }
    }
}