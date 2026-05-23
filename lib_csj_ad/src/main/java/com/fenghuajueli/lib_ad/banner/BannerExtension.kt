package com.fenghuajueli.lib_ad.banner

import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import com.fenghuajueli.lib_ad.adConfig
import com.fenghuajueli.lib_ad.checkSDKInit
import com.fenghuajueli.lib_ad.toast
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_base_ad.checkCanLoadAdByTag

internal val bannerManagerMap = mutableMapOf<String, AdBannerManager>()

/**
 *
 * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
 * @param adSwitchStatus 广告开关的状态
 * @param isVip 是否是vip
 * @param bannerId banner广告的id
 * @param bannerContainer 容器宽高决定banner广告宽高，必须跟TopOn后台配置的Banner广告源宽高比例一致或接近，假设尺寸为320x50
 * @param tag 标识当前banner广告的tag 重要！！！
 * @param adListener banner广告回调
 */
internal fun ComponentActivity.loadBannerAd(
    isUseInsideJudge: Boolean,
    adSwitchStatus: Boolean,
    isVip: Boolean,
    bannerId: String?,
    bannerContainer: FrameLayout,
    tag: String?,
    adListener: IAdListener?,
) {
    val newTag = tag ?: "LoadBanner"
    val logTag = "banner"

    if (!logTag.checkSDKInit(adListener)) {
        return
    }

    checkCanLoadAdByTag(
        isUseInsideJudge = isUseInsideJudge,
        adSwitchStatus = adSwitchStatus,
        isVip = isVip,
        tag = newTag,
        logTag = logTag,
        ignoreIntervalTime = false,
        intervalTime = adConfig?.intervalTime ?: 180
    ) { showAd, errorCode, errorMessege ->

        if (!showAd) {
            "后台配置参数不符合显示$logTag ，时间间隔改小点试试".toast()
            adListener?.onAdLoadError(errorMessege)
            adListener?.onAdLoadError(errorCode, errorMessege)
            return@checkCanLoadAdByTag
        }

        if (!bannerManagerMap.containsKey(newTag) || bannerManagerMap[newTag]?.checkBannerContainer(bannerContainer) == false) {
            bannerManagerMap[newTag] = AdBannerManager(activity = this, bannerContainer = bannerContainer, bannerId = bannerId ?: adConfig?.bannerId, adConfig = adConfig!!, tag = newTag, adListener = adListener)
        }

        bannerManagerMap[newTag]?.loadBannerAd()
    }
}