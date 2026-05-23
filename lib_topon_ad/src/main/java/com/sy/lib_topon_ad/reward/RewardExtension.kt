package com.sy.lib_topon_ad.reward

import androidx.activity.ComponentActivity
import com.anythink.core.api.ATAdConst
import com.anythink.core.api.ATAdInfo
import com.anythink.core.api.AdError
import com.anythink.rewardvideo.api.ATRewardVideoAutoAd
import com.anythink.rewardvideo.api.ATRewardVideoAutoAd.setLocalExtra
import com.anythink.rewardvideo.api.ATRewardVideoAutoEventListener
import com.anythink.rewardvideo.api.ATRewardVideoAutoLoadListener
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.RewardAdListener
import com.sy.lib_base_ad.checkCanLoadAdByTag
import com.sy.lib_topon_ad.TAG
import com.sy.lib_topon_ad.adConfig
import com.sy.lib_topon_ad.checkSDKInit
import com.sy.lib_topon_ad.log
import com.sy.lib_topon_ad.toast


internal val rewardManagerMap = mutableMapOf<String, AdRewardManager>()

private val autoLoadRewardIdList by lazy { mutableListOf<String>() }
private var loadRewardAdAgain = false

/**
 *
 * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
 * @param adSwitchStatus 广告开关的状态
 * @param isVip 是否是vip
 * @param rewardId 激励视频广告的id
 * @param tag 标识当前激励视频广告的tag 重要！！！
 * @param userId 用于服务器激励，用户唯一ID
 * @param userData 用于服务器激励，用户自定义数据
 * @param adListener 激励视频广告回调
 */
internal fun ComponentActivity.loadRewardAd(
    isUseInsideJudge: Boolean,
    adSwitchStatus: Boolean,
    isVip: Boolean,
    rewardId: String?,
    tag: String?,
    userId: String?,
    userData: String?,
    adListener: RewardAdListener?,
    autoLoad: Boolean = true,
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

        if (autoLoad) {
            if (ATRewardVideoAutoAd.isAdReady(newId)) {
                showAutoRewardAd(newId, adListener)
            } else {
                preLoadRewardAd(newId, userId = userId, userData = userData, adListener = adListener)
                loadRewardAdAgain = true
            }
            return@checkCanLoadAdByTag
        }

        if (!rewardManagerMap.containsKey(newTag)) {
            rewardManagerMap[newTag] = AdRewardManager(this, rewardId ?: adConfig?.rewardVideoId, adListener, newTag)
        }

        rewardManagerMap[newTag]?.loadRewardAd(userId, userData)
    }
}


/**
 * 预加载激励视频广告
 * 建议在主Activity onCreate时传入Activity进行初始化
 */
internal fun ComponentActivity.preLoadRewardAd(vararg rewardIds: String, userId: String?, userData: String?, adListener: RewardAdListener? = null) {
    userId?.let { setRewardData(rewardIds[0], it, userData) }

    if (autoLoadRewardIdList.isNotEmpty()) {
        rewardIds.filterNot { autoLoadRewardIdList.contains(it) || it.isEmpty() }.forEach {
            autoLoadRewardIdList.add(it)
            ATRewardVideoAutoAd.addPlacementId(it)
        }
    } else {
        autoLoadRewardIdList.addAll(rewardIds)
        ATRewardVideoAutoAd.init(this, rewardIds, object : ATRewardVideoAutoLoadListener {
            override fun onRewardVideoAutoLoaded(p0: String?) {
                TAG.log("onRewardVideoAutoLoaded: 激励视频广告预加载成功")
                userId?.let { setRewardData(rewardIds[0], it, userData) }

                if (loadRewardAdAgain) {
                    //这里处理点击第一次时广告未展示
                    showAutoRewardAd(rewardIds[0], adListener)
                    loadRewardAdAgain = false
                }
            }

            override fun onRewardVideoAutoLoadFail(p0: String?, p1: AdError?) {
                TAG.log("onRewardVideoAutoLoadFail: 激励视频广告预加载失败 $p1")
                if (loadRewardAdAgain) {
                    loadRewardAdAgain = false
                    adListener?.onAdLoadError("激励视频广告预加载失败")
                    adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "激励视频广告预加载失败")
                }
            }

        })
    }
}

private fun ComponentActivity.showAutoRewardAd(newId: String, adListener: RewardAdListener?) {
    ATRewardVideoAutoAd.show(this, newId, object : ATRewardVideoAutoEventListener() {

        override fun onRewardedVideoAdPlayStart(p0: ATAdInfo?) {
            TAG.log("onRewardedVideoAdPlayStart: 激励视频广告播放开始")
            adListener?.onAdShow()
            TAG.log("onRewardedVideoAdPlayStart: 激励视频广告展示 $p0")
            "激励视频广告 自动模式加载完成".toast()
        }

        override fun onRewardedVideoAdPlayEnd(p0: ATAdInfo?) {
            TAG.log("onRewardedVideoAdPlayEnd: 激励视频广告播放结束")
        }

        override fun onRewardedVideoAdPlayFailed(p0: AdError?, p1: ATAdInfo?) {
            TAG.log("onRewardedVideoAdPlayFailed: 激励视频广告播放失败")
            "激励视频广告 自动模式加载失败 ${p0?.code}".toast()
            adListener?.onAdLoadError("激励视频广告播放失败")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "激励视频广告播放失败")
        }

        override fun onRewardedVideoAdClosed(p0: ATAdInfo?) {
            TAG.log("onRewardedVideoAdClosed: 激励视频广告关闭")
            adListener?.onAdClose()
        }

        override fun onRewardedVideoAdPlayClicked(p0: ATAdInfo?) {
            TAG.log("onRewardedVideoAdPlayClicked: 激励视频广告点击")
        }

        override fun onReward(p0: ATAdInfo?) {
            TAG.log("onReward: 激励视频广告获得奖励${p0}")
            adListener?.onAdReward("$p0", null)
        }

    })
}

/**
 * 设置时机1：初始化前或添加广告位前
 * 设置时机2：广告填充后,在onRewardVideoAutoLoaded回调
 * @param rewardId
 * @param userid
 * @param userdata
 */
private fun setRewardData(rewardId: String, userid: String, userdata: String?) {
    val localMap: MutableMap<String, Any> = HashMap()
    localMap[ATAdConst.KEY.USER_ID] = userid
    userdata?.also { localMap[ATAdConst.KEY.USER_CUSTOM_DATA] = userdata }
    setLocalExtra(rewardId, localMap)
}
