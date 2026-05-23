package com.sy.lib_topon_ad.full

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.anythink.core.api.ATAdInfo
import com.anythink.core.api.ATNetworkConfirmInfo
import com.anythink.core.api.AdError
import com.anythink.interstitial.api.ATInterstitial
import com.anythink.interstitial.api.ATInterstitialExListener
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.AdType
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_topon_ad.TAG
import com.sy.lib_topon_ad.getGravityEngineAdConfig
import com.sy.lib_topon_ad.log
import com.sy.lib_topon_ad.toast


class AdFullManager(
    private val activity: ComponentActivity,
    private val fullId: String?,
    private val adListener: IAdListener?,
    private val tag: String,
) : LifecycleEventObserver {

    var interstitialAd: ATInterstitial? = null
        private set

    private val logTag = "全屏广告"

    init {
        activity.lifecycle.addObserver(this)
    }

    private val eventListener = object : ATInterstitialExListener {
        override fun onInterstitialAdLoaded() {
            TAG.log("onInterstitialAdLoaded: ${logTag}加载完成")
            "$logTag 加载完成".toast()
            interstitialAd?.show(activity)
        }

        override fun onInterstitialAdLoadFail(p0: AdError?) {
            TAG.log("onInterstitialAdLoadFail: ${logTag}加载失败: ${p0?.fullErrorInfo}")
            "$logTag 加载错误 ${p0?.code}  ${p0?.fullErrorInfo}".toast()
            adListener?.onAdLoadError("${logTag}加载失败: ${p0?.fullErrorInfo}")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR,"${logTag}加载失败: ${p0?.fullErrorInfo}")
        }

        override fun onInterstitialAdClicked(p0: ATAdInfo?) {
            TAG.log("onInterstitialAdClicked: ${logTag}点击")
            adListener?.onAdVideoBarClick()
        }

        override fun onInterstitialAdShow(p0: ATAdInfo?) {
            TAG.log("onInterstitialAdShow: ${logTag}展示 ${p0}")
            adListener?.onAdShow(p0.getGravityEngineAdConfig(AdType.Interstitial))
            adListener?.onAdShow()
        }

        override fun onInterstitialAdClose(p0: ATAdInfo?) {
            TAG.log("onInterstitialAdClose: ${logTag}关闭")
            adListener?.onAdClose()
        }

        override fun onInterstitialAdVideoStart(p0: ATAdInfo?) {
            TAG.log("onInterstitialAdVideoStart: ${logTag}视频开始")
        }

        override fun onInterstitialAdVideoEnd(p0: ATAdInfo?) {
            TAG.log("onInterstitialAdVideoEnd: ${logTag}视频结束")
            adListener?.onVideoComplete()
        }

        override fun onInterstitialAdVideoError(p0: AdError?) {
            TAG.log("onInterstitialAdVideoError: ${logTag}视频加载失败: ${p0?.fullErrorInfo}")
            adListener?.onVideoError()
        }

        override fun onDeeplinkCallback(p0: ATAdInfo?, p1: Boolean) {

        }

        override fun onDownloadConfirm(p0: Context?, p1: ATAdInfo?, p2: ATNetworkConfirmInfo?) {
            TAG.log("onDownloadConfirm: ${logTag}下载二次弹窗")
        }

    }

    fun loadInterstitialAd() {
        interstitialAd?.apply {
            TAG.log("loadInterstitialAd: 再次加载$logTag")
            setAdListener(eventListener)
            if (isAdReady) {
                show(activity)
            } else {
                load()
            }
            return
        }


        if (fullId.isNullOrEmpty()) {
            TAG.log("loadInterstitialAd: ${logTag}ID为空，不加载${logTag}")
            "${logTag}ID为空".toast()
            adListener?.onAdLoadError("${logTag}ID为空，不加载${logTag}")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}ID为空，不加载${logTag}")
            return
        }

        TAG.log("loadInterstitialAd: 首次加载$logTag")
        interstitialAd = ATInterstitial(activity, fullId).apply {
            setAdListener(eventListener)
            if (isAdReady) {
                show(activity)
            } else {
                load()
            }
        }
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_DESTROY) {
            TAG.log("onStateChanged: ${logTag}ON_DESTROY")
            interstitialAd = null
            fullAdManagerMap.remove(tag)
            activity.lifecycle.removeObserver(this)
        }
    }
}