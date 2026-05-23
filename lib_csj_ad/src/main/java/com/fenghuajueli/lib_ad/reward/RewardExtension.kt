package com.fenghuajueli.lib_ad.reward

import androidx.activity.ComponentActivity
import com.fenghuajueli.lib_ad.adConfig
import com.fenghuajueli.lib_ad.checkSDKInit
import com.fenghuajueli.lib_ad.toast
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.CsjRewardInfo
import com.sy.lib_base_ad.RewardAdListener
import com.sy.lib_base_ad.checkCanLoadAdByTag


internal val rewardManagerMap = mutableMapOf<String, AdRewardManager>()

/**
 *
 * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
 * @param adSwitchStatus 广告开关的状态
 * @param isVip 是否是vip
 * @param rewardId 激励视频广告的id
 * @param tag 标识当前激励视频广告的tag 重要！！！
 * @param adListener 激励视频广告回调
 */
internal fun ComponentActivity.loadRewardAd(
    isUseInsideJudge: Boolean,
    adSwitchStatus: Boolean,
    isVip: Boolean,
    rewardId: String?,
    tag: String?,
    rewardInfo: CsjRewardInfo?,
    adListener: RewardAdListener?,
    ignoreIntervalTime: Boolean = false,
) {
    val newTag = tag ?: "LoadReward"
    val logTag = "激励视频"

    if (!logTag.checkSDKInit(adListener)) {
        return
    }

    checkCanLoadAdByTag(
        isUseInsideJudge,
        adSwitchStatus,
        isVip,
        newTag,
        logTag,
        ignoreIntervalTime,
        adConfig?.intervalTime ?: 180
    ) { showAd, errorCode, errorMessege ->

        if (!showAd) {
            "后台配置参数不符合显示$logTag ，时间间隔改小点试试".toast()
            adListener?.onAdLoadError(errorMessege)
            adListener?.onAdLoadError(errorCode, errorMessege)
            return@checkCanLoadAdByTag
        }

        val newId = rewardId ?: adConfig?.rewardVideoId
        if (newId.isNullOrEmpty()) {
            "$logTag ID为空".toast()
            adListener?.onAdLoadError("${logTag}ID为空，不加载${logTag}广告")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}ID为空，不加载${logTag}广告")
            return@checkCanLoadAdByTag
        }

        if (!rewardManagerMap.containsKey(newTag)) {
            rewardManagerMap[newTag] = AdRewardManager(this, rewardId ?: adConfig?.rewardVideoId, adConfig!!, adListener, newTag)
        }

        rewardManagerMap[newTag]?.loadRewardAd(rewardInfo)
    }
}
