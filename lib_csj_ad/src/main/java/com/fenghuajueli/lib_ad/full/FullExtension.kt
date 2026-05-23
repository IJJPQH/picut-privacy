package com.fenghuajueli.lib_ad.full

import androidx.activity.ComponentActivity
import com.fenghuajueli.lib_ad.adConfig
import com.fenghuajueli.lib_ad.checkSDKInit
import com.fenghuajueli.lib_ad.toast
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_base_ad.checkCanLoadAdByTag


internal val fullAdManagerMap = mutableMapOf<String, AdFullManager>()


/**
 *
 * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
 * @param adSwitchStatus 广告开关的状态
 * @param isVip 是否是vip
 * @param fullId 全屏广告的id
 * @param tag 标识当前全屏广告的tag 重要！！！
 * @param adListener 全屏广告回调
 */
internal fun ComponentActivity.loadFullAd(
    isUseInsideJudge: Boolean,
    adSwitchStatus: Boolean,
    isVip: Boolean,
    fullId: String?,
    tag: String?,
    adListener: IAdListener?,
) {
    val newTag = tag ?: "LoadFullVideo"
    val logTag = "全屏"

    if (!logTag.checkSDKInit(adListener)) {
        return
    }

    checkCanLoadAdByTag(
        isUseInsideJudge,
        adSwitchStatus,
        isVip,
        newTag,
        logTag,
        false,
        adConfig?.intervalTime ?: 180
    ) { showAd, errorCode, errorMessege ->

        if (!showAd) {
            "后台配置参数不符合显示$logTag ，时间间隔改小点试试".toast()
            adListener?.onAdLoadError(errorMessege)
            adListener?.onAdLoadError(errorCode, errorMessege)
            return@checkCanLoadAdByTag
        }

        if (!fullAdManagerMap.containsKey(newTag)) {
            fullAdManagerMap[newTag] = AdFullManager(this, fullId ?: adConfig?.fullScreenVideoId, adConfig!!, adListener, newTag)
        }

        fullAdManagerMap[newTag]?.loadInterstitialAd()
    }
}