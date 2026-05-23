package com.fenghuajueli.lib_ad.splash

import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.CSJAdError
import com.bytedance.sdk.openadsdk.CSJSplashAd
import com.bytedance.sdk.openadsdk.CSJSplashCloseType
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.mediation.ad.MediationAdSlot
import com.bytedance.sdk.openadsdk.mediation.ad.MediationSplashRequestInfo
import com.fenghuajueli.lib_ad.TAG
import com.fenghuajueli.lib_ad.UIUtils
import com.fenghuajueli.lib_ad.getGravityEngineAdConfig
import com.fenghuajueli.lib_ad.log
import com.fenghuajueli.lib_ad.printShowInfo
import com.fenghuajueli.lib_ad.toast
import com.sy.lib_base_ad.AdConfig
import com.sy.lib_base_ad.AdType
import com.sy.lib_base_ad.SplashAdListener
import com.sy.lib_base_ad.px2dp


class AdSplashManager(
    private val activity: ComponentActivity,
    private val adContainer: FrameLayout,
    private val splashId: String?,
    private val adConfig: AdConfig,
    private val splashAdListener: SplashAdListener?,
) : LifecycleEventObserver {

    private val logTag = "开屏广告"
    private var mSplashAd: CSJSplashAd? = null

    init {
        activity.lifecycle.addObserver(this)
    }

    val csjSplashAdListener: CSJSplashAd.SplashAdListener = object : CSJSplashAd.SplashAdListener {
        override fun onSplashAdShow(ad: CSJSplashAd?) {
            TAG.log("onAdShow ${logTag}展示")
            mSplashAd?.apply {
                splashAdListener?.onAdShow(mediationManager.getGravityEngineAdConfig(AdType.Splash,splashId))
            }
            splashAdListener?.onAdShow()
        }

        override fun onSplashAdClick(ad: CSJSplashAd?) {
            TAG.log("onAdClicked ${logTag}点击")
        }

        override fun onSplashAdClose(ad: CSJSplashAd?, closeType: Int) {
            when (closeType) {
                CSJSplashCloseType.CLICK_SKIP -> {
                    TAG.log("onSplashAdClose: ${logTag}点击跳过")
                }

                CSJSplashCloseType.COUNT_DOWN_OVER -> {
                    TAG.log("onSplashAdClose: ${logTag}点击倒计时结束")
                }

                CSJSplashCloseType.CLICK_JUMP -> {
                    TAG.log("onSplashAdClose: 点击跳转")
                }
            }
            splashAdListener?.jumpToMain()
        }
    }

    private val adNativeCSJSplashAdListener = object : TTAdNative.CSJSplashAdListener {
        override fun onSplashLoadSuccess(csjSplashAd: CSJSplashAd?) {
            TAG.log("${logTag}加载成功")
        }

        override fun onSplashLoadFail(error: CSJAdError?) {
            TAG.log(error?.code.toString() + ": onSplashLoadFail: " + error?.msg)
            "${logTag}加载失败，错误码：${error?.code}".toast()
            adContainer.removeAllViews()
            splashAdListener?.jumpToMain()
        }

        override fun onSplashRenderSuccess(splashAd: CSJSplashAd?) {
            TAG.log("${logTag}渲染成功 宽高${adContainer.width}X${adContainer.height}")
            mSplashAd = splashAd
            mSplashAd?.apply {
                //设置SplashView的交互监听器
                setSplashAdListener(csjSplashAdListener)
                UIUtils.removeFromParent(splashView)
                adContainer.removeAllViews()
                adContainer.addView(splashView)
                "${logTag}渲染成功，宽高${adContainer.width}X${adContainer.height}".toast()

                mediationManager?.printShowInfo()
            }
        }

        override fun onSplashRenderFail(ad: CSJSplashAd?, csjAdError: CSJAdError?) {
            TAG.log("onSplashRenderFail: ${csjAdError?.code} ${csjAdError?.msg}")
            "${logTag}渲染失败，错误码：${csjAdError?.code}".toast()
            adContainer.removeAllViews()
            splashAdListener?.jumpToMain()
        }
    }

    fun loadSplashAd(newSplashId: String? = null) {
        val id = newSplashId ?: splashId
        if (id.isNullOrEmpty()) {
            TAG.log("loadSplashAd: ${logTag}ID为空，不加载${logTag}")
            "${logTag}ID为空".toast()
            splashAdListener?.jumpToMain()
            return
        }

        val builder = AdSlot.Builder()
            .setCodeId(id)
            .setOrientation(adConfig.splashOrientation.num)
            .setExpressViewAcceptedSize(adContainer.width.px2dp, adContainer.height.px2dp) // 单位是dp
            .setImageAcceptedSize(adContainer.width, adContainer.height) // 单位是px
        val splashRequestInfo = adConfig.csjSplashRequestInfo
        if (splashRequestInfo != null) {
            val csjSplashRequestInfo: MediationSplashRequestInfo = object : MediationSplashRequestInfo(
                splashRequestInfo.platform.platformName,
                splashRequestInfo.platformSplashCodeId,  // adn穿山甲代码位Id，注意不是聚合广告位Id
                splashRequestInfo.appId,  // adn应用id，注意要跟初始化传入的保持一致
                splashRequestInfo.appKey // adn没有appKey时，传入空即可
            ) {}
            builder.setMediationAdSlot(
                MediationAdSlot.Builder() //将自定义兜底对象设置给AdSlot
                    .setMediationSplashRequestInfo(csjSplashRequestInfo)
                    .build()
            )
        }

        val mTTAdNative = TTAdSdk.getAdManager().createAdNative(activity)
        mTTAdNative.loadSplashAd(builder.build(), adNativeCSJSplashAdListener, adConfig.splashTimeOut)
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_DESTROY) {
            TAG.log("onStateChanged: ${logTag}ON_DESTROY")
            mSplashAd?.mediationManager?.destroy()
            activity.lifecycle.removeObserver(this)
            adContainer.removeAllViews()
        }
    }
}