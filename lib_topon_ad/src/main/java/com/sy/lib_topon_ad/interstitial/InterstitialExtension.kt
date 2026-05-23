package com.sy.lib_topon_ad.interstitial

import androidx.activity.ComponentActivity
import com.anythink.core.api.ATAdInfo
import com.anythink.core.api.AdError
import com.anythink.interstitial.api.ATInterstitialAutoAd
import com.anythink.interstitial.api.ATInterstitialAutoEventListener
import com.anythink.interstitial.api.ATInterstitialAutoLoadListener
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_base_ad.checkCanLoadAdByTag
import com.sy.lib_topon_ad.TAG
import com.sy.lib_topon_ad.adConfig
import com.sy.lib_topon_ad.checkSDKInit
import com.sy.lib_topon_ad.log
import com.sy.lib_topon_ad.toast


internal val interstitialManagerMap = mutableMapOf<String, AdInterstitialManager>()

private val autoLoadInsertIdList by lazy { mutableListOf<String>() }
private var loadInsertAdAgain = false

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
    autoLoad: Boolean = true,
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

        if (autoLoad) {
            if (ATInterstitialAutoAd.isAdReady(newId)) {
                showAutoInsertAd(newId, adListener)
            } else {
                preLoadInsertAd(newId, adListener = adListener)
                loadInsertAdAgain = true
            }
            return@checkCanLoadAdByTag
        }

        if (!interstitialManagerMap.containsKey(newTag)) {
            interstitialManagerMap[newTag] = AdInterstitialManager(this, newId, adListener, newTag)
        }

        interstitialManagerMap[newTag]?.loadInterstitialAd()
    }
}


/**
 * 预加载插屏广告
 * 建议在主Activity onCreate时传入Activity进行初始化
 */
internal fun ComponentActivity.preLoadInsertAd(vararg interactionIds: String, adListener: IAdListener? = null) {
    if (autoLoadInsertIdList.isNotEmpty()) {
        interactionIds.filterNot { autoLoadInsertIdList.contains(it) || it.isEmpty() }.forEach {
            autoLoadInsertIdList.add(it)
            ATInterstitialAutoAd.addPlacementId(it)
        }
    } else {
        autoLoadInsertIdList.addAll(interactionIds)
        ATInterstitialAutoAd.init(this, interactionIds, object : ATInterstitialAutoLoadListener {
            override fun onInterstitialAutoLoaded(p0: String?) {
                TAG.log("onInterstitialAutoLoaded: 插屏广告预加载成功")
                if (loadInsertAdAgain) {
                    showAutoInsertAd(interactionIds[0], adListener)
                    loadInsertAdAgain = false
                }
            }

            override fun onInterstitialAutoLoadFail(p0: String?, p1: AdError?) {
                TAG.log("onInterstitialAutoLoadFail: 插屏广告预加载失败 $p1")
                if (loadInsertAdAgain) {
                    loadInsertAdAgain = false
                    adListener?.onAdLoadError("插屏广告预加载失败")
                    adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "插屏广告预加载失败")
                }
            }

        })
    }
}


private fun ComponentActivity.showAutoInsertAd(newId: String, adListener: IAdListener?) {
    ATInterstitialAutoAd.show(this, newId, object : ATInterstitialAutoEventListener() {
        override fun onInterstitialAdClicked(p0: ATAdInfo?) {
            TAG.log("onInterstitialAdClicked: 插屏广告点击")
        }

        override fun onInterstitialAdShow(p0: ATAdInfo?) {
            TAG.log("onInterstitialAdShow: 插屏广告展示")
            "插屏广告 自动模式加载完成".toast()
            adListener?.onAdShow()
        }

        override fun onInterstitialAdClose(p0: ATAdInfo?) {
            TAG.log("onInterstitialAdClose: 插屏广告关闭")
            adListener?.onAdClose()
        }

        override fun onInterstitialAdVideoStart(p0: ATAdInfo?) {
            TAG.log("onInterstitialAdVideoStart: 插屏广告播放开始")
        }

        override fun onInterstitialAdVideoEnd(p0: ATAdInfo?) {
            TAG.log("onInterstitialAdVideoEnd: 插屏广告播放结束")
        }

        override fun onInterstitialAdVideoError(p0: AdError?) {
            TAG.log("onInterstitialAdVideoError: 插屏广告播放失败")
            "插屏广告 自动模式加载错误 ${p0?.code}".toast()
            adListener?.onAdLoadError("插屏广告播放失败")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "插屏广告播放失败")
        }

    })
}
