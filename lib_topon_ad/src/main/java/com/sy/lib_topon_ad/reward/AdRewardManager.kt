package com.sy.lib_topon_ad.reward

import android.app.ProgressDialog.show
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.anythink.core.api.ATAdConst
import com.anythink.core.api.ATAdInfo
import com.anythink.core.api.ATNetworkConfirmInfo
import com.anythink.core.api.AdError
import com.anythink.rewardvideo.api.ATRewardVideoAd
import com.anythink.rewardvideo.api.ATRewardVideoExListener
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.AdType
import com.sy.lib_base_ad.RewardAdListener
import com.sy.lib_base_ad.doIfNotEmpty
import com.sy.lib_topon_ad.TAG
import com.sy.lib_topon_ad.getGravityEngineAdConfig
import com.sy.lib_topon_ad.log
import com.sy.lib_topon_ad.testToast
import com.sy.lib_topon_ad.toast


class AdRewardManager(
    private val activity: ComponentActivity,
    private val rewardId: String?,
    private val adListener: RewardAdListener?,
    private val tag: String,
) : LifecycleEventObserver {

    var rewardVideoAd: ATRewardVideoAd? = null
        private set

    private val logTag = "激励视频广告"

    init {
        activity.lifecycle.addObserver(this)
    }

    private val eventListener = object : ATRewardVideoExListener {
        override fun onRewardedVideoAdLoaded() {
            TAG.log("onRewardedVideoAdLoaded: ${logTag}加载完成")
            "$logTag 加载完成".toast()
            rewardVideoAd?.show(activity)
        }

        override fun onRewardedVideoAdFailed(p0: AdError?) {
            TAG.log("onRewardedVideoAdFailed: ${logTag}加载失败: ${p0?.fullErrorInfo}")
            "$logTag 加载错误 ${p0?.code}  ${p0?.fullErrorInfo}".toast()
            adListener?.onAdLoadError("${logTag}加载失败: ${p0?.fullErrorInfo}")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}加载失败: ${p0?.fullErrorInfo}")
        }

        override fun onRewardedVideoAdPlayStart(p0: ATAdInfo?) {
            TAG.log("onRewardedVideoAdPlayStart: ${logTag}播放开始")
            adListener?.onAdShow(p0.getGravityEngineAdConfig(AdType.Reward))
            adListener?.onAdShow()
            TAG.log("onRewardedVideoAdPlayStart: ${logTag}展示 $p0")
        }

        override fun onRewardedVideoAdPlayEnd(p0: ATAdInfo?) {
            TAG.log("onRewardedVideoAdPlayEnd: ${logTag}播放结束")
            adListener?.onVideoComplete()
        }

        override fun onRewardedVideoAdPlayFailed(p0: AdError?, p1: ATAdInfo?) {
            TAG.log("onRewardedVideoAdPlayFailed: ${logTag}播放失败: ${p0?.fullErrorInfo}")
            adListener?.onVideoError()
        }

        override fun onRewardedVideoAdClosed(p0: ATAdInfo?) {
            TAG.log("onRewardedVideoAdClosed: ${logTag}关闭")
            adListener?.onAdClose()
        }

        override fun onRewardedVideoAdPlayClicked(p0: ATAdInfo?) {
            TAG.log("onRewardedVideoAdPlayClicked: ${logTag}点击")
            adListener?.onAdVideoBarClick()
        }

        override fun onReward(p0: ATAdInfo?) {
            TAG.log("onReward: ${logTag}获得奖励${p0}")
            adListener?.onAdReward("$p0", null)
        }

        override fun onRewardFailed(p0: ATAdInfo?) {
        }

        override fun onDeeplinkCallback(p0: ATAdInfo?, p1: Boolean) {

        }

        override fun onDownloadConfirm(p0: Context?, p1: ATAdInfo?, p2: ATNetworkConfirmInfo?) {
            TAG.log("onDownloadConfirm: ${logTag}下载二次弹窗")
        }

        override fun onRewardedVideoAdAgainPlayStart(p0: ATAdInfo?) {
            TAG.log("onRewardedVideoAdAgainPlayStart: ${logTag}再次播放开始")
        }

        override fun onRewardedVideoAdAgainPlayEnd(p0: ATAdInfo?) {
            TAG.log("onRewardedVideoAdAgainPlayEnd: ${logTag}再次播放结束")
        }

        override fun onRewardedVideoAdAgainPlayFailed(p0: AdError?, p1: ATAdInfo?) {
            TAG.log("onRewardedVideoAdAgainPlayFailed: ${logTag}再次播放失败: ${p0?.fullErrorInfo}")
        }

        override fun onRewardedVideoAdAgainPlayClicked(p0: ATAdInfo?) {
            TAG.log("onRewardedVideoAdAgainPlayClicked: ${logTag}再次点击")
        }

        override fun onAgainReward(p0: ATAdInfo?) {
            TAG.log("onAgainReward: ${logTag}再次获得奖励${p0}")
            adListener?.onAdRewardAgain("$p0", null)
        }

        override fun onAgainRewardFailed(p0: ATAdInfo?) {

        }
    }

    fun loadRewardAd(userid: String?, userdata: String?) {
        rewardVideoAd?.apply {
            TAG.log("loadRewardAd: 再次加载$logTag")
            setAdListener(eventListener)
            if (isAdReady) {
                show(activity)
            } else {
                userid?.doIfNotEmpty {
                    setData(userid, userdata)
                }
                load()
            }
            return
        }


        if (rewardId.isNullOrEmpty()) {
            TAG.log("loadSplashAd: ${logTag}ID为空，不加载${logTag}")
            "$logTag ID为空".toast()
            adListener?.onAdLoadError("${logTag}ID为空，不加载${logTag}")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}ID为空，不加载${logTag}")
            return
        }

        TAG.log("loadInterstitialAd: 首次加载$logTag")
        rewardVideoAd = ATRewardVideoAd(activity, rewardId).apply {
            setAdListener(eventListener)
            if (isAdReady) {
                show(activity)
            } else {
                userid?.doIfNotEmpty {
                    setData(userid, userdata)
                }
                load()
            }
        }
    }

    private fun ATRewardVideoAd.setData(userid: String, userdata: String?) {
        val localMap: MutableMap<String, Any> = HashMap()
        localMap[ATAdConst.KEY.USER_ID] = userid
        userdata?.let { localMap[ATAdConst.KEY.USER_CUSTOM_DATA] = userdata }
        setLocalExtra(localMap)
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_DESTROY) {
            TAG.log("onStateChanged: ${logTag}ON_DESTROY")
            rewardVideoAd = null
            rewardManagerMap.remove(tag)
            activity.lifecycle.removeObserver(this)
        }
    }
}