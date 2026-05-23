package com.sy.lib_topon_ad.splash

import android.content.Context
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.anythink.core.api.ATAdConst
import com.anythink.core.api.ATAdInfo
import com.anythink.core.api.ATNetworkConfirmInfo
import com.anythink.core.api.AdError
import com.anythink.splashad.api.ATSplashAd
import com.anythink.splashad.api.ATSplashAdExtraInfo
import com.anythink.splashad.api.ATSplashExListener
import com.sy.lib_base_ad.AdType
import com.sy.lib_base_ad.SplashAdListener
import com.sy.lib_topon_ad.TAG
import com.sy.lib_topon_ad.getGravityEngineAdConfig
import com.sy.lib_topon_ad.log
import com.sy.lib_topon_ad.toast


class AdSplashManager(
    private val activity: ComponentActivity,
    private val adContainer: FrameLayout,
    private val splashId: String?,
    private val splashAdListener: SplashAdListener?,
    private val defaultSplashConfig: String?,
) : LifecycleEventObserver {

    private var hasHandleJump = false
    private val localMap: MutableMap<String, Any> = HashMap()

    var splashAd: ATSplashAd? = null
        private set

    private val logTag = "开屏广告"

    private val aTSplashAdListener = object : ATSplashExListener {
        override fun onAdLoaded(p0: Boolean) {
            TAG.log("onAdLoaded: ${logTag}加载")
            "${logTag}加载成功，宽高${adContainer.width}X${adContainer.height}".toast()
            splashAd?.show(activity, adContainer)
        }

        override fun onAdLoadTimeout() {
            TAG.log("onAdLoadTimeout: ${logTag}加载超时")
            "${logTag}加载超时".toast()
            jumpToMainActivity()
        }

        override fun onNoAdError(error: AdError?) {
            TAG.log("onNoAdError: ${logTag}加载失败: ${error?.fullErrorInfo}")
            "${logTag}加载失败，错误码：${error?.code}  ${error?.fullErrorInfo}".toast()
            jumpToMainActivity()
        }

        override fun onAdShow(p0: ATAdInfo?) {
            TAG.log("onAdShow: ${logTag}展示")
            splashAdListener?.onAdShow(p0.getGravityEngineAdConfig(AdType.Splash))
            splashAdListener?.onAdShow()
        }

        override fun onAdClick(p0: ATAdInfo?) {
            TAG.log("onAdClick: ${logTag}点击 ")
        }

        override fun onAdDismiss(p0: ATAdInfo?, p1: ATSplashAdExtraInfo?) {
            TAG.log("onAdDismiss: ${logTag}关闭")
            jumpToMainActivity()
        }

        override fun onDeeplinkCallback(p0: ATAdInfo?, p1: Boolean) {
        }

        override fun onDownloadConfirm(context: Context?, p1: ATAdInfo?, p2: ATNetworkConfirmInfo?) {
            TAG.log("onDownloadConfirm: ${logTag}下载二次弹窗")
        }
    }

    init {
        activity.lifecycle.addObserver(this)
        localMap[ATAdConst.KEY.AD_WIDTH] = adContainer.width
        localMap[ATAdConst.KEY.AD_HEIGHT] = adContainer.height
        // Only for GDT (true: open download dialog, false: download directly)
        localMap[ATAdConst.KEY.AD_CLICK_CONFIRM_STATUS] = true
    }

    fun loadSplashAd(newSplashId: String? = null) {
        val id = newSplashId ?: splashId
        if (id.isNullOrEmpty()) {
            TAG.log("loadSplashAd: ${logTag}ID为空，不加载${logTag}")
            "${logTag}ID为空".toast()
            splashAdListener?.jumpToMain()
            return
        }

        splashAd = ATSplashAd(activity, id, aTSplashAdListener, 5000).apply {
            setLocalExtra(localMap)
            if (isAdReady) {
                show(activity, adContainer)
            } else {
                loadAd()
            }
        }
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_DESTROY) {
            TAG.log("onStateChanged: ${logTag}ON_DESTROY")
            splashAd = null
            activity.lifecycle.removeObserver(this)
            adContainer.removeAllViews()
        }
    }

    private fun jumpToMainActivity() {
        if (!hasHandleJump) {
            hasHandleJump = true
            splashAdListener?.jumpToMain()
        }
    }
}