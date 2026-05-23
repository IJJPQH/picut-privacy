package com.fenghuajueli.lib_ad.flow

import android.view.View
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdDislike
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTFeedAd
import com.bytedance.sdk.openadsdk.TTNativeExpressAd
import com.bytedance.sdk.openadsdk.mediation.ad.MediationExpressRenderListener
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


class AdFlowManager(
    private val activity: ComponentActivity,
    private var flowContainer: FrameLayout,
    private val flowId: String?,
    private val adConfig: AdConfig,
    private val tag: String,
    private var adListener: IAdListener?,
) : LifecycleEventObserver {

    private val logTag = "信息流广告"

    init {
        activity.lifecycle.addObserver(this)
    }

    private var mTTFeedAd: TTFeedAd? = null
    private var mTTNativeExpressAd: TTNativeExpressAd? = null

    private val mFeedAdListener = object : TTAdNative.FeedAdListener {
        override fun onError(code: Int, s: String) {
            TAG.log("${logTag}加载失败,id:$flowId  errCode: $code, errMsg: $s")
            "$logTag 加载错误 $code".toast()
            adListener?.onAdLoadError("${logTag}加载失败: errCode: $code, errMsg: $s")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}加载失败: errCode: $code, errMsg: $s")
        }

        override fun onFeedAdLoad(list: List<TTFeedAd>) {
            if (list.isNotEmpty()) {
                TAG.log("${logTag}加载成功")
                "$logTag 加载成功".toast()
                mTTFeedAd = list[0]
                showFeedAd()
            } else {
                TAG.log("${logTag}加载成功，但是返回的广告列表为空 ")
                "$logTag 加载成功，但是返回的广告列表为空".toast()
                adListener?.onAdLoadError("${logTag}加载成功: 但是返回的广告列表为空                                                                                        0")
                adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}加载成功: 但是返回的广告列表为空")
            }
        }
    }
    private val mMediationExpressRenderListener = object : MediationExpressRenderListener {
        override fun onRenderFail(view: View?, s: String, code: Int) {
            TAG.log("${logTag}渲染失败, errCode: $code, errMsg: $s")
            "$logTag 渲染失败 $code".toast()
            adListener?.onAdLoadError("${logTag}渲染失败: errCode: $code, errMsg: $s")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}渲染失败: errCode: $code, errMsg: $s")
        }

        override fun onAdClick() {
            TAG.log("${logTag}点击")
            adListener?.onAdVideoBarClick()
        }

        override fun onAdShow() {
            TAG.log("${logTag}展示")
            mTTFeedAd?.apply {
                adListener?.onAdShow(mediationManager.getGravityEngineAdConfig(AdType.Native,flowId))
            }
            adListener?.onAdShow()
        }

        override fun onRenderSuccess(view: View?, v: Float, v1: Float, b: Boolean) {
            TAG.log("${logTag}渲染成功  mTTFeedAd==null=>${mTTFeedAd == null}")
            mTTFeedAd?.apply {
                val expressFeedView = adView
                UIUtils.removeFromParent(expressFeedView)
                flowContainer.removeAllViews()
                flowContainer.addView(expressFeedView)
                "$logTag 渲染成功".toast()
                mediationManager?.printShowInfo()
            }
        }
    }





    private val mExpressAdInteractionListener = object : TTNativeExpressAd.ExpressAdInteractionListener {
        override fun onAdClicked(p0: View?, p1: Int) {
            TAG.log("${logTag}点击")
            adListener?.onAdVideoBarClick()
        }

        override fun onAdShow(p0: View?, p1: Int) {
            TAG.log("${logTag}展示")
            mTTNativeExpressAd?.apply {
                adListener?.onAdShow(mediationManager.getGravityEngineAdConfig(AdType.Native,flowId))
            }
            adListener?.onAdShow()
        }

        override fun onRenderFail(view: View?, s: String, code: Int) {
            TAG.log("${logTag}渲染失败, errCode: $code, errMsg: $s")
            "$logTag 渲染失败 $code".toast()
            adListener?.onAdLoadError("${logTag}渲染失败: errCode: $code, errMsg: $s")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}渲染失败: errCode: $code, errMsg: $s")
        }

        override fun onRenderSuccess(view: View?, p1: Float, p2: Float) {
            TAG.log("${logTag}渲染成功 mTTNativeExpressAd==null=>${mTTNativeExpressAd == null}")
            mTTNativeExpressAd?.apply {
                flowContainer.removeAllViews()
                flowContainer.addView(view)
                "$logTag 渲染成功".toast()
                mediationManager?.printShowInfo()
            }
        }
    }

    private val mNativeExpressAdListener = object : TTAdNative.NativeExpressAdListener {
        override fun onError(code: Int, s: String) {
            TAG.log("${logTag}加载失败,id:$flowId  errCode: $code, errMsg: $s")
            "$logTag 加载错误 $code".toast()
            adListener?.onAdLoadError("${logTag}加载失败: errCode: $code, errMsg: $s")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}加载失败: errCode: $code, errMsg: $s")
        }

        override fun onNativeExpressAdLoad(list: MutableList<TTNativeExpressAd>?) {
            if (!list.isNullOrEmpty()) {
                TAG.log("${logTag}加载成功")
                "$logTag 加载成功".toast()
                mTTNativeExpressAd = list[0]
                showNativeAd()
            } else {
                TAG.log("${logTag}加载成功，但是返回的广告列表为空 ")
                "$logTag 加载成功，但是返回的广告列表为空".toast()
                adListener?.onAdLoadError("${logTag}加载成功: 但是返回的广告列表为空                                                                                        0")
                adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}加载成功: 但是返回的广告列表为空")
            }
        }
    }

    private val dislikeCallback = object : TTAdDislike.DislikeInteractionCallback {
        override fun onShow() {}
        override fun onCancel() {}
        override fun onSelected(i: Int, s: String, b: Boolean) {
            TAG.log("用户点击不喜欢关闭${logTag}")
            flowContainer.removeAllViews()
            adListener?.onAdClose()
        }
    }


    fun loadFlowAd(flowContainer: FrameLayout) {
        this.flowContainer = flowContainer
        if (flowId.isNullOrEmpty()) {
            TAG.log("loadFlowAd: ${logTag}ID为空，不加载${logTag}")
            "${logTag}ID为空".toast()
            adListener?.onAdLoadError("${logTag}ID为空，不加载${logTag}")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}ID为空，不加载${logTag}")
            return
        }

        val builder = AdSlot.Builder()
            .setCodeId(flowId)
            .setAdCount(1) // 请求广告数量为1到3条 （优先采用平台配置的数量）

        if (adConfig.flowAdDpWidth == -1) {
            val widthPixels = activity.resources.displayMetrics.widthPixels
            builder.setImageAcceptedSize(widthPixels, 340f.dp2px.toInt()) // 单位px
            builder.setExpressViewAcceptedSize(widthPixels.px2dp, 0f)
        } else {
            builder.setImageAcceptedSize(adConfig.flowAdDpWidth.dp2px.toInt(), if (adConfig.flowAdDpHeight == 0) 340f.dp2px.toInt() else adConfig.flowAdDpHeight.dp2px.toInt()) // 单位px
            builder.setExpressViewAcceptedSize(adConfig.flowAdDpWidth.toFloat(), adConfig.flowAdDpHeight.toFloat())
        }

        val adNativeLoader = TTAdSdk.getAdManager().createAdNative(activity)
        val adSlot = builder.build()
        if (adConfig.csjUseMediation) {
            adNativeLoader.loadFeedAd(adSlot, mFeedAdListener)
        } else {
            adNativeLoader.loadNativeExpressAd(adSlot, mNativeExpressAdListener)
        }
    }

    private fun showFeedAd() {
        mTTFeedAd?.apply {
            TAG.log("$logTag  模板类型：${mediationManager?.isExpress==true} ")
            "$logTag 是不是模板：${mediationManager?.isExpress}".toast()
            setDislikeCallback(activity, dislikeCallback)
            setExpressRenderListener(mMediationExpressRenderListener)
            render()
        }
    }
    private fun showNativeAd() {
        mTTNativeExpressAd?.apply {
            TAG.log("$logTag  模板类型：${mediationManager?.isExpress==true} ")
            "$logTag 是不是模板：${mediationManager?.isExpress}".toast()
            setDislikeCallback(activity, dislikeCallback)
            setExpressInteractionListener(mExpressAdInteractionListener)
            render()
        }
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_DESTROY) {
            TAG.log("onStateChanged: ${logTag}ON_DESTROY")
            mTTFeedAd?.destroy()
            mTTNativeExpressAd?.destroy()
            flowManagerMap.remove(tag)
            activity.lifecycle.removeObserver(this)
        }
    }

    fun checkFlowContainer(flowContainer: FrameLayout): Boolean {
        return flowContainer === this.flowContainer
    }
}