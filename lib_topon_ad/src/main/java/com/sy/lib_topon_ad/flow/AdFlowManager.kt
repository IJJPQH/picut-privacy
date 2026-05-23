package com.sy.lib_topon_ad.flow

import android.content.Context
import android.graphics.Bitmap
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.anythink.core.api.ATAdConst
import com.anythink.core.api.ATAdInfo
import com.anythink.core.api.AdError
import com.anythink.nativead.api.ATNative
import com.anythink.nativead.api.ATNativeAdView
import com.anythink.nativead.api.ATNativeDislikeListener
import com.anythink.nativead.api.ATNativeEventListener
import com.anythink.nativead.api.ATNativeImageView
import com.anythink.nativead.api.ATNativeMaterial
import com.anythink.nativead.api.ATNativeNetworkListener
import com.anythink.nativead.api.ATNativePrepareInfo
import com.anythink.nativead.api.NativeAd
import com.anythink.network.gdt.GDTATConst
import com.anythink.network.toutiao.TTATConst
import com.qq.e.ads.nativ.ADSize
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.AdType
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_topon_ad.TAG
import com.sy.lib_topon_ad.banner.bannerManagerMap
import com.sy.lib_topon_ad.databinding.FlowRenderViewBinding
import com.sy.lib_topon_ad.dp
import com.sy.lib_topon_ad.getGravityEngineAdConfig
import com.sy.lib_topon_ad.log
import com.sy.lib_topon_ad.toast


class AdFlowManager(
    private val activity: ComponentActivity,
    private val flowContainer: FrameLayout,
    private val flowId: String?,
    private val tag: String,
) : LifecycleEventObserver {

    var atNative: ATNative? = null
        private set

    var flowView: ATNativeAdView? = null
        private set

    var adListener: IAdListener? = null

    private val logTag = "信息流广告"

    private val viewBinding by lazy { FlowRenderViewBinding.inflate(activity.layoutInflater) }

    private val nativePrepareInfo by lazy { ATNativePrepareInfo() }

    init {
        activity.lifecycle.addObserver(this)
    }

    private val aTNativeNetworkListener = object : ATNativeNetworkListener {
        override fun onNativeAdLoaded() {
            TAG.log("onNativeAdLoaded: ${logTag}加载完成")
            if (autoShow) {
                "$logTag 加载完成".toast()
                autoShow = false
                atNative?.nativeAd?.apply {
                    setNativeEventListener(eventListener)
                    renderAdView()
                }
            }
        }

        override fun onNativeAdLoadFail(p0: AdError?) {
            TAG.log("onNativeAdLoadFail: ${logTag}加载失败${p0?.fullErrorInfo}")
            if (autoShow) {
                "$logTag 加载错误 ${p0?.code}  ${p0?.fullErrorInfo}".toast()
                autoShow = false
                adListener?.onAdLoadError("${logTag}加载失败${p0?.fullErrorInfo}")
                adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}加载失败${p0?.fullErrorInfo}")
            }
        }
    }

    private fun NativeAd.renderAdView() {
        if (isNativeExpress) {
            //模板渲染
            setDislikeCallbackListener(dislikeListener)
            renderAdContainer(flowView, null)
            setDislikeCallbackListener(dislikeListener)
            prepare(flowView, null)
        } else {
            //自渲染
            bindSelfRenderView(activity, adMaterial, nativePrepareInfo)
            setDislikeCallbackListener(dislikeListener)
            renderAdContainer(flowView, viewBinding.root)
            prepare(flowView, nativePrepareInfo)
        }
    }

    private val dislikeListener = object : ATNativeDislikeListener() {
        override fun onAdCloseButtonClick(p0: ATNativeAdView?, p1: ATAdInfo?) {
            TAG.log("onAdCloseButtonClick: ${logTag}关闭")
            flowContainer.removeAllViews()
            adListener?.onAdClose()
        }
    }

    private val eventListener = object : ATNativeEventListener {
        override fun onAdImpressed(p0: ATNativeAdView?, p1: ATAdInfo?) {
            TAG.log("onAdImpressed: $logTag====>$p1")
            adListener?.onAdShow(p1.getGravityEngineAdConfig(AdType.Native))
            adListener?.onAdShow()
//            atNative?.makeAdRequest()
            preLoad()
        }

        override fun onAdClicked(p0: ATNativeAdView?, p1: ATAdInfo?) {
            TAG.log("onAdClicked: ${logTag}点击")
            adListener?.onAdVideoBarClick()
        }

        override fun onAdVideoStart(p0: ATNativeAdView?) {
            TAG.log("onAdVideoStart: ${logTag}视频开始")
        }

        override fun onAdVideoEnd(p0: ATNativeAdView?) {
            TAG.log("onAdVideoEnd: ${logTag}视频结束")
            adListener?.onVideoComplete()
        }

        override fun onAdVideoProgress(p0: ATNativeAdView?, p1: Int) {
        }
    }

    fun preLoad() {
        if (atNative == null) {
            atNative = ATNative(activity, flowId, aTNativeNetworkListener).apply {
                initFlowview()

                val localMap: MutableMap<String, Any> = HashMap()
                localMap[ATAdConst.KEY.AD_WIDTH] = flowContainer.width //单位：px，期望展示广告的宽度
                localMap[ATAdConst.KEY.AD_HEIGHT] = flowContainer.height //单位：px，期望展示广告的高度
                //以下针对平台可设置自适应高度（前提必须宽度有设置）
                //穿山甲（Pangle）
                localMap[TTATConst.NATIVE_AD_IMAGE_HEIGHT] = 0
                //腾讯广告（Tencent Ads），ADSize.AUTO_HEIGHT值为-2
                localMap[GDTATConst.AD_HEIGHT] = ADSize.AUTO_HEIGHT
                setLocalExtra(localMap)
            }
        }
        //发起广告请求
        atNative!!.makeAdRequest()
    }

    var autoShow = false
    fun loadFlowAd() {
        atNative?.apply {
            nativeAd?.apply {
                TAG.log("loadFlowAd: 再次加载$logTag")
                setAdListener(aTNativeNetworkListener)
                setNativeEventListener(eventListener)

                flowContainer.removeAllViews()
                initFlowview()

                if (flowView?.parent is ViewGroup) {
                    (flowView?.parent as? ViewGroup)?.removeAllViews()
                }
                setDislikeCallbackListener(dislikeListener)
                flowContainer.addView(flowView)
                renderAdView()
                return
            }
        }

        TAG.log("loadFlowAd: 首次加载$logTag")
        autoShow = true
        preLoad()
    }

    private fun initFlowview() {
        if (flowView != null) {
            return
        }
        flowView = ATNativeAdView(activity).apply {
            val containerParams = flowContainer.layoutParams
            layoutParams = FrameLayout.LayoutParams(containerParams.width, containerParams.height)
            flowContainer.removeAllViews()
            flowContainer.addView(this)
        }
    }

    fun releaseAd() {
        atNative?.nativeAd?.destory()
        atNative = null
        flowView?.destory()
        flowView = null
        flowContainer.removeAllViews()
    }

    private fun bindSelfRenderView(
        context: Context,
        adMaterial: ATNativeMaterial,
        nativePrepareInfo: ATNativePrepareInfo,
    ) {
        val titleView = viewBinding.nativeAdTitle
        val descView = viewBinding.nativeAdDesc
        val ctaView = viewBinding.nativeAdInstallBtn
        val adFromView = viewBinding.nativeAdFrom
        val iconArea = viewBinding.nativeAdImage
        val contentArea = viewBinding.nativeAdContentImageArea
        val logoView = viewBinding.nativeAdLogo
        val closeView = viewBinding.nativeAdClose

        // bind view
        val clickViewList: MutableList<View> = ArrayList() //click views


        val title = adMaterial.title
        // title
        if (!TextUtils.isEmpty(title)) {
            titleView.text = title
            nativePrepareInfo.titleView = titleView
            clickViewList.add(titleView)
            titleView.visibility = View.VISIBLE
        } else {
            titleView.visibility = View.GONE
        }

        // desc
        val descriptionText = adMaterial.descriptionText
        if (!TextUtils.isEmpty(descriptionText)) {
            descView.text = descriptionText
            nativePrepareInfo.descView = descView
            clickViewList.add(descView)
            descView.visibility = View.VISIBLE
        } else {
            descView.visibility = View.GONE
        }


        // icon
        val adIconView = adMaterial.adIconView
        val iconImageUrl = adMaterial.iconImageUrl
        iconArea.removeAllViews()
        val iconView = ATNativeImageView(context)
        if (adIconView != null) {
            iconArea.addView(adIconView)
            nativePrepareInfo.iconView = adIconView
            clickViewList.add(adIconView)
            iconArea.visibility = View.VISIBLE
        } else if (!TextUtils.isEmpty(iconImageUrl)) {
            iconArea.addView(iconView)
            iconView.setImage(iconImageUrl)
            nativePrepareInfo.iconView = iconView
            clickViewList.add(iconView)
            iconArea.visibility = View.VISIBLE
        } else {
            iconArea.visibility = View.INVISIBLE
        }


        // cta button
        val callToActionText = adMaterial.callToActionText
        if (!TextUtils.isEmpty(callToActionText)) {
            ctaView.text = callToActionText
            nativePrepareInfo.ctaView = ctaView
            clickViewList.add(ctaView)
            ctaView.visibility = View.VISIBLE
        } else {
            ctaView.visibility = View.GONE
        }


        // media view
        val mediaView = adMaterial.getAdMediaView(contentArea)
        val mainImageHeight = adMaterial.mainImageHeight
        val mainImageWidth = adMaterial.mainImageWidth
        val realMainImageWidth: Int = context.resources.displayMetrics.widthPixels - 10.dp
        var realMainHeight = 0
        val mainImageParam = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT
        )
        if (mainImageWidth > 0 && mainImageHeight > 0 && mainImageWidth > mainImageHeight) {
            realMainHeight = realMainImageWidth * mainImageHeight / mainImageWidth
            mainImageParam.width = realMainImageWidth
            mainImageParam.height = realMainHeight
        } else {
            mainImageParam.width = FrameLayout.LayoutParams.MATCH_PARENT
            mainImageParam.height = realMainImageWidth * 600 / 1024
        }

        contentArea.removeAllViews()
        if (mediaView != null) {
            if (mediaView.parent != null) {
                (mediaView.parent as ViewGroup).removeView(mediaView)
            }
            mainImageParam.gravity = Gravity.CENTER
            mediaView.layoutParams = mainImageParam
            contentArea.addView(mediaView, mainImageParam)
            clickViewList.add(mediaView)
            contentArea.visibility = View.VISIBLE
        } else if (!TextUtils.isEmpty(adMaterial.mainImageUrl)) {
            val imageView = ATNativeImageView(context)
            imageView.setImage(adMaterial.mainImageUrl)
            imageView.layoutParams = mainImageParam
            contentArea.addView(imageView, mainImageParam)
            nativePrepareInfo.mainImageView = imageView
            clickViewList.add(imageView)
            contentArea.visibility = View.VISIBLE
        } else {
            contentArea.removeAllViews()
            contentArea.visibility = View.GONE
        }

        //Ad Logo
        val adChoiceIconUrl = adMaterial.adChoiceIconUrl
        val adLogoBitmap: Bitmap? = adMaterial.adLogo
        if (!TextUtils.isEmpty(adChoiceIconUrl)) {
            logoView.setImage(adChoiceIconUrl)
            nativePrepareInfo.adLogoView = logoView
            logoView.visibility = View.VISIBLE
        } else if (adLogoBitmap != null) {
            logoView.setImageBitmap(adLogoBitmap)
            logoView.visibility = View.VISIBLE
        } else {
            logoView.setImageBitmap(null)
            logoView.visibility = View.GONE
        }

        // ad from
        val adFrom = adMaterial.adFrom
        if (!TextUtils.isEmpty(adFrom)) {
            adFromView.text = adFrom
            adFromView.visibility = View.VISIBLE
        } else {
            adFromView.visibility = View.GONE
        }
        nativePrepareInfo.adFromView = adFromView


        val layoutParams: FrameLayout.LayoutParams = FrameLayout.LayoutParams(40.dp, 10.dp)
        layoutParams.gravity = Gravity.BOTTOM or Gravity.END
        nativePrepareInfo.choiceViewLayoutParams = layoutParams

        nativePrepareInfo.closeView = closeView
        nativePrepareInfo.clickViewList = clickViewList

    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_DESTROY) {
            TAG.log("onStateChanged: ${logTag}ON_DESTROY")
            releaseAd()
            flowManagerMap.remove(tag)
            activity.lifecycle.removeObserver(this)
        }
    }
}