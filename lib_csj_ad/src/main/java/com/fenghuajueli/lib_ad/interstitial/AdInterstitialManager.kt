package com.fenghuajueli.lib_ad.interstitial

import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdNative.FullScreenVideoAdListener
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTFullScreenVideoAd
import com.bytedance.sdk.openadsdk.TTFullScreenVideoAd.FullScreenVideoAdInteractionListener
import com.bytedance.sdk.openadsdk.mediation.ad.MediationAdSlot
import com.fenghuajueli.lib_ad.TAG
import com.fenghuajueli.lib_ad.getGravityEngineAdConfig
import com.fenghuajueli.lib_ad.log
import com.fenghuajueli.lib_ad.printShowInfo
import com.fenghuajueli.lib_ad.toast
import com.sy.lib_base_ad.AdConfig
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.AdType
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_base_ad.px2dp
import kotlin.math.log


class AdInterstitialManager(
    private val activity: ComponentActivity,
    private val interstitialId: String?,
    private val adConfig: AdConfig,
    private val adListener: IAdListener?,
    private val tag: String,
) : LifecycleEventObserver {

    private val logTag = "插屏广告"
    private var isInForeground = false

    init {
        activity.lifecycle.addObserver(this)
    }

    private var mTTFullScreenVideoAd: TTFullScreenVideoAd? = null

    private val mFullScreenVideoListener = object : FullScreenVideoAdListener {
        override fun onError(code: Int, message: String) {
            TAG.log("${logTag}加载错误 onError code = $code msg = $message")
            "$logTag 加载错误 $code".toast()
            adListener?.onAdLoadError(message)
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, message)
        }

        override fun onFullScreenVideoAdLoad(ad: TTFullScreenVideoAd?) {
            TAG.log("${logTag}加载完成")
            "$logTag 加载完成".toast()
            mTTFullScreenVideoAd = ad
            showInterstitialFullAd()
        }

        @Deprecated("Deprecated in Java")
        override fun onFullScreenVideoCached() {
        }

        override fun onFullScreenVideoCached(ad: TTFullScreenVideoAd?) {
            TAG.log("${logTag}使用缓存加载完成")
            "${logTag}使用缓存加载完成".toast()
            mTTFullScreenVideoAd = ad
            showInterstitialFullAd()
        }

    }
    private val mFullScreenVideoAdInteractionListener = object : FullScreenVideoAdInteractionListener {
        override fun onAdShow() {
            TAG.log("${logTag}展示")
            mTTFullScreenVideoAd?.apply {
                adListener?.onAdShow(mediationManager.getGravityEngineAdConfig(AdType.Interstitial,interstitialId))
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

        override fun onSkippedVideo() {
            TAG.log("${logTag}跳过")
            adListener?.onSkippedVideo()
        }
    }

    fun loadInterstitialAd() {
        if (interstitialId.isNullOrEmpty()) {
            TAG.log("loadInterstitialAd: ${logTag}ID为空，不加载${logTag}")
            "${logTag}ID为空".toast()
            adListener?.onAdLoadError("${logTag}ID为空，不加载${logTag}")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}ID为空，不加载${logTag}")
            return
        }

        if (!isInForeground) {
            TAG.log("${activity.javaClass.simpleName}未进入前台，不加载$logTag")
            return
        }

        val displayMetrics = activity.resources.displayMetrics
        val widthPixels = displayMetrics.widthPixels
        val heightPixels = displayMetrics.heightPixels
        val adSlot = AdSlot.Builder()
            .setCodeId(interstitialId)
            .setOrientation(adConfig.interactionOrientation.num)
            .setImageAcceptedSize(widthPixels, heightPixels) // 单位px
            .setExpressViewAcceptedSize(widthPixels.px2dp, 0f)
            .setMediationAdSlot(
                MediationAdSlot.Builder()
                    .setMuted(true)//是否静音
                    .setVolume(0.7f)//设置音量
                    .setBidNotify(true)//竞价结果通知
                    .build()
            )
            .build()

        val adNativeLoader = TTAdSdk.getAdManager().createAdNative(activity)
        adNativeLoader.loadFullScreenVideoAd(adSlot, mFullScreenVideoListener)
    }

    private fun showInterstitialFullAd() {
        mTTFullScreenVideoAd?.apply {
            setFullScreenVideoAdInteractionListener(mFullScreenVideoAdInteractionListener)
            showFullScreenVideoAd(activity)

            mediationManager?.printShowInfo()
        }
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when(event){
            Lifecycle.Event.ON_CREATE -> Unit
            Lifecycle.Event.ON_START -> {
                isInForeground = true
                TAG.log("${activity.javaClass.simpleName}处于前台")
            }
            Lifecycle.Event.ON_RESUME -> Unit
            Lifecycle.Event.ON_PAUSE -> Unit
            Lifecycle.Event.ON_STOP -> {
                isInForeground = false
                TAG.log("${activity.javaClass.simpleName}处于后台")
            }
            Lifecycle.Event.ON_DESTROY -> {
                TAG.log("onStateChanged: ${logTag}ON_DESTROY")
                mTTFullScreenVideoAd?.mediationManager?.destroy()
                interstitialManagerMap.remove(tag)
                activity.lifecycle.removeObserver(this)
            }
            Lifecycle.Event.ON_ANY -> Unit
        }
    }
}