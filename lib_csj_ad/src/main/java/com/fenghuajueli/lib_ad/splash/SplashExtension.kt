package com.fenghuajueli.lib_ad.splash

import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import com.fenghuajueli.lib_ad.TAG
import com.fenghuajueli.lib_ad.adConfig
import com.fenghuajueli.lib_ad.atSdkInit
import com.fenghuajueli.lib_ad.log
import com.fenghuajueli.lib_ad.toast
import com.sy.lib_base_ad.SplashAdListener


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

    AdSplashManager(this, adContainer, splashId, adConfig!!, splashAdListener).loadSplashAd()
}

