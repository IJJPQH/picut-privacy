package com.fenghuajueli.lib_ad.interstitial

import androidx.activity.ComponentActivity
import com.fenghuajueli.lib_ad.adConfig
import com.fenghuajueli.lib_ad.checkSDKInit
import com.fenghuajueli.lib_ad.toast
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_base_ad.checkCanLoadAdByTag


internal val interstitialManagerMap = mutableMapOf<String, AdInterstitialManager>()

//每次重新启动时 插屏广告不受显示逻辑的控制，必然弹出
internal var isLauncherLoadChaPinAd = true
    private set

/**
 *
 * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
 * @param adSwitchStatus 广告开关的状态
 * @param isVip 是否是vip
 * @param interactionId 插屏广告的id
 * @param tag 标识当前插屏广告的tag 重要！！！
 * @param adListener 插屏广告回调
 */
internal fun ComponentActivity.loadInterstitialAd(
    isUseInsideJudge: Boolean,
    adSwitchStatus: Boolean,
    isVip: Boolean,
    interactionId: String?,
    tag: String?,
    adListener: IAdListener?,
) {
    val newTag = tag ?: "LoadChaPin"
    val logTag = "插屏"

    if (!logTag.checkSDKInit(adListener)) {
        return
    }

    checkCanLoadAdByTag(
        isUseInsideJudge,
        adSwitchStatus,
        isVip,
        newTag,
        logTag,
        isLauncherLoadChaPinAd,
        adConfig?.intervalTime ?: 180
    ) { showAd, errorCode, errorMessege ->

        isLauncherLoadChaPinAd = false

        if (!showAd) {
            "后台配置参数不符合显示$logTag ，时间间隔改小点试试".toast()
            adListener?.onAdLoadError(errorMessege)
            adListener?.onAdLoadError(errorCode, errorMessege)
            return@checkCanLoadAdByTag
        }

        val newId = interactionId ?: adConfig?.interactionId
        if (newId.isNullOrEmpty()) {
            "$logTag ID为空".toast()
            adListener?.onAdLoadError("${logTag}ID为空，不加载${logTag}广告")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}ID为空，不加载${logTag}广告")
            return@checkCanLoadAdByTag
        }

        if (!interstitialManagerMap.containsKey(newTag)) {
            interstitialManagerMap[newTag] = AdInterstitialManager(this, newId, adConfig!!, adListener, newTag)
        }

        interstitialManagerMap[newTag]?.loadInterstitialAd()
    }
}
