package com.sy.lib_topon_ad.splash

import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import com.sy.lib_base_ad.SplashAdListener
import com.sy.lib_topon_ad.TAG
import com.sy.lib_topon_ad.adConfig
import com.sy.lib_topon_ad.atSdkInit
import com.sy.lib_topon_ad.log
import com.sy.lib_topon_ad.toast


/**
 * 加载开屏广告
 * @param adContainer
 * @param splashAdListener
 */
internal fun ComponentActivity.loadSplashAd(
    adContainer: FrameLayout,
    splashAdListener: SplashAdListener?,
) {
    loadSplashAd(adContainer, adConfig?.splashId, splashAdListener)
}

internal fun ComponentActivity.loadSplashAd(
    adContainer: FrameLayout,
    splashId: String?,
    splashAdListener: SplashAdListener?,
) {

    if (!atSdkInit) {
        TAG.log("loadSplashAd: 广告SDK未初始化，不加载开屏广告")
        "SDK未初始化，不加载开屏广告".toast()
        splashAdListener?.jumpToMain()
        return
    }

    if (null == adConfig) {
        TAG.log("loadSplashAd: 广告参数为空，不加载开屏广告，请检查AdConfig")
        "开屏ID为空".toast()
        splashAdListener?.jumpToMain()
        return
    }

    var defaultSplashConfig = adConfig?.splashConfig
    if (defaultSplashConfig.isNullOrEmpty()) defaultSplashConfig = null
    AdSplashManager(this, adContainer, splashId, splashAdListener, defaultSplashConfig).loadSplashAd()
}

