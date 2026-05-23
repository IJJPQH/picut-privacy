package com.sy.lib_topon_ad.flow

import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_base_ad.checkCanLoadAdByTag
import com.sy.lib_topon_ad.adConfig
import com.sy.lib_topon_ad.checkSDKInit
import com.sy.lib_topon_ad.toast

internal val flowManagerMap = mutableMapOf<String, AdFlowManager>()

/**
 *
 * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
 * @param adSwitchStatus 广告开关的状态
 * @param isVip 是否是vip
 * @param flowId 信息流
 * @param flowContainer 容器宽高决定信息流广告宽高，必须跟TopOn后台配置的flow广告源宽高比例一致或接近，假设尺寸为320x50
 * @param tag 标识当前信息流广告的tag 重要！！！
 * @param adListener 信息流广告回调
 */
internal fun ComponentActivity.loadFlowAd(
    isUseInsideJudge: Boolean,
    adSwitchStatus: Boolean,
    isVip: Boolean,
    flowId: String?,
    flowContainer: FrameLayout,
    tag: String?,
    adListener: IAdListener?,
) {
    val newTag = tag ?: "LoadFlow"
    val logTag = "信息流"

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

        if (!flowManagerMap.containsKey(newTag)) {
            flowManagerMap[newTag] = AdFlowManager(this, flowContainer, flowId ?: adConfig?.informationFlowId, newTag)
        }

        flowManagerMap[newTag]?.apply {
            this.adListener = adListener
            loadFlowAd()
        }
    }
}

internal fun ComponentActivity.preLoadFlowAd(flowContainer: FrameLayout, flowId: String?, tag: String? = null) {
    val newTag = tag ?: "LoadFlow"
    if (!flowManagerMap.containsKey(newTag)) {
        flowManagerMap[newTag] = AdFlowManager(this, flowContainer, flowId ?: adConfig?.informationFlowId, newTag)
    }
    flowManagerMap[newTag]?.preLoad()
}