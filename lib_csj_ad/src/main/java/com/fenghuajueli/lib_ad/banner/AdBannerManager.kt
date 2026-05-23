package com.fenghuajueli.lib_ad.banner

import android.view.View
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdDislike
import com.bytedance.sdk.openadsdk.TTAdNative.NativeExpressAdListener
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTNativeExpressAd
import com.bytedance.sdk.openadsdk.TTNativeExpressAd.ExpressAdInteractionListener
import com.fenghuajueli.lib_ad.TAG
import com.fenghuajueli.lib_ad.UIUtils
import com.fenghuajueli.lib_ad.getGravityEngineAdConfig
import com.fenghuajueli.lib_ad.log
import com.fenghuajueli.lib_ad.printShowInfo
import com.fenghuajueli.lib_ad.toast
import com.sy.lib_base_ad.AdConfig
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.AdType
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_base_ad.dp2px
import com.sy.lib_base_ad.px2dp


class AdBannerManager(
    private val activity: ComponentActivity,
    private val bannerContainer: FrameLayout,
    private val bannerId: String?,
    private val adConfig: AdConfig,
    private val tag: String,
    private val adListener: IAdListener?,
) : LifecycleEventObserver {

    private val logTag = "banner广告"

    init {
        activity.lifecycle.addObserver(this)
    }

    private var mBannerAd: TTNativeExpressAd? = null

    private val mBannerListener = object : NativeExpressAdListener {
        override fun onError(code: Int, s: String) {
            TAG.log("${logTag}加载失败, errCode: $code, errMsg: $s")
            "$logTag 加载错误 $code".toast()
            adListener?.onAdLoadError("${logTag}加载失败: errCode: $code, errMsg: $s")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}加载失败: errCode: $code, errMsg: $s")
        }

        override fun onNativeExpressAdLoad(list: List<TTNativeExpressAd>) {
            if (list.isNotEmpty()) {
                TAG.log("${logTag}加载成功")
                "$logTag 加载成功".toast()
                mBannerAd = list[0]
                showBannerAd()
            } else {
                TAG.log("${logTag}加载成功，但是返回的广告列表为空 ")
                "$logTag 加载成功，但是返回的广告列表为空".toast()
                adListener?.onAdLoadError("${logTag}加载成功: 但是返回的广告列表为空                                                                                        0")
                adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}加载成功: 但是返回的广告列表为空")
            }
        }
    }
    private val mBannerInteractionListener = object : ExpressAdInteractionListener {
        override fun onAdClicked(view: View?, i: Int) {
            TAG.log("${logTag}点击")
            adListener?.onAdVideoBarClick()
        }

        override fun onAdShow(view: View?, i: Int) {
            TAG.log("${logTag}展示")
            mBannerAd?.apply {
                adListener?.onAdShow(mediationManager.getGravityEngineAdConfig(AdType.Banner,bannerId))
            }
            adListener?.onAdShow()
        }

        override fun onRenderFail(view: View?, s: String, code: Int) {
            TAG.log("${logTag}渲染失败, errCode: $code, errMsg: $s")
            "$logTag 渲染失败 $code".toast()
            adListener?.onAdLoadError("${logTag}渲染失败: errCode: $code, errMsg: $s")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}渲染失败: errCode: $code, errMsg: $s")
        }

        override fun onRenderSuccess(view: View?, v: Float, v1: Float) {
            mBannerAd?.apply {
                val bannerView: View = expressAdView
                UIUtils.removeFromParent(bannerView)
                bannerContainer.removeAllViews()
                bannerContainer.addView(bannerView)
                TAG.log("${logTag}渲染成功")
                "$logTag 渲染成功".toast()
                mediationManager?.printShowInfo()
            }
        }
    }
    private val mDislikeCallback = object : TTAdDislike.DislikeInteractionCallback {
        override fun onShow() {}
        override fun onCancel() {}
        override fun onSelected(i: Int, s: String, b: Boolean) {
            TAG.log("用户点击不喜欢关闭${logTag}")
            bannerContainer.removeAllViews()
            adListener?.onAdClose()
        }
    }

    fun loadBannerAd() {
        if (bannerId.isNullOrEmpty()) {
            TAG.log("loadBannerAd: ${logTag}ID为空，不加载${logTag}")
            "${logTag}ID为空".toast()
            adListener?.onAdLoadError("${logTag}ID为空，不加载${logTag}")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}ID为空，不加载${logTag}")
            return
        }

        val builder = AdSlot.Builder()
            .setCodeId(bannerId)
            .setAdCount(1)

        var widthPixels = activity.resources.displayMetrics.widthPixels
        var heightPixels = widthPixels * 75 / 300
        if (adConfig.bannerDpWidth == -1) {
            builder.setImageAcceptedSize(widthPixels, heightPixels) // 单位px
            builder.setExpressViewAcceptedSize(widthPixels.px2dp, heightPixels.px2dp)
        } else {
            widthPixels = adConfig.bannerDpWidth.dp2px.toInt()
            heightPixels = adConfig.bannerDpHeight.dp2px.toInt()
            builder.setImageAcceptedSize(widthPixels, heightPixels) // 单位px
            builder.setExpressViewAcceptedSize(adConfig.bannerDpWidth.toFloat(), adConfig.bannerDpHeight.toFloat())
        }

        TAG.log("banner宽高：$widthPixels,$heightPixels")

        val adNativeLoader = TTAdSdk.getAdManager().createAdNative(activity)
        adNativeLoader.loadBannerExpressAd(builder.build(), mBannerListener)
    }

    private fun showBannerAd() {
        mBannerAd?.apply {
            TAG.log("$logTag  模板类型：${mediationManager?.isExpress}")
            "$logTag 是不是模板：${mediationManager?.isExpress}".toast()
            setExpressInteractionListener(mBannerInteractionListener)
            setDislikeCallback(activity, mDislikeCallback)
            render()
        }
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_DESTROY) {
            TAG.log("onStateChanged: ${logTag}ON_DESTROY")
            mBannerAd?.destroy()
            bannerManagerMap.remove(tag)
            activity.lifecycle.removeObserver(this)
        }
    }

    fun checkBannerContainer(bannerContainer: FrameLayout):Boolean{
        return bannerContainer === this.bannerContainer
    }
}