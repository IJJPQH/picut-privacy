package com.sy.lib_topon_ad.banner

import android.content.Context
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.anythink.banner.api.ATBannerExListener
import com.anythink.banner.api.ATBannerView
import com.anythink.core.api.ATAdConst
import com.anythink.core.api.ATAdInfo
import com.anythink.core.api.ATNetworkConfirmInfo
import com.anythink.core.api.AdError
import com.blankj.utilcode.util.SizeUtils
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.AdType
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_topon_ad.TAG
import com.sy.lib_topon_ad.getGravityEngineAdConfig
import com.sy.lib_topon_ad.log
import com.sy.lib_topon_ad.toast


class AdBannerManager(
    private val activity: ComponentActivity,
    private val bannerContainer: FrameLayout,
    private val bannerId: String?,
    private val adListener: IAdListener?,
    private val tag: String?,
    private val bannerDpWidth: Int? = null,
    private val bannerDpHeight: Int? = null,
) : LifecycleEventObserver {

    var bannerView: ATBannerView? = null
        private set

    private val logTag = "banner广告"

    init {
        activity.lifecycle.addObserver(this)
    }

    private val eventListener = object : ATBannerExListener {
        override fun onBannerLoaded() {
            TAG.log("onBannerLoaded: ${logTag}加载完成")
        }

        override fun onBannerFailed(p0: AdError?) {
            TAG.log("onBannerFailed: ${logTag}加载失败${p0?.fullErrorInfo}")
            "$logTag 加载错误 ${p0?.code}  ${p0?.fullErrorInfo}".toast()
            adListener?.onAdLoadError("${logTag}加载失败${p0?.fullErrorInfo}")
            adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "${logTag}加载失败${p0?.fullErrorInfo}")
        }

        override fun onBannerClicked(p0: ATAdInfo?) {
            TAG.log("onBannerClicked: ${logTag}点击")
            adListener?.onAdVideoBarClick()
        }

        override fun onBannerShow(p0: ATAdInfo?) {
            TAG.log("onBannerShow: ${logTag}展示")
            "$logTag 加载成功".toast()
            adListener?.onAdShow(p0.getGravityEngineAdConfig(AdType.Banner))
            adListener?.onAdShow()
        }

        override fun onBannerClose(p0: ATAdInfo?) {
            TAG.log("onBannerClose: ${logTag}关闭")
            bannerContainer.removeAllViews()
            adListener?.onAdClose()
        }

        override fun onBannerAutoRefreshed(p0: ATAdInfo?) {
//            TAG.log("onBannerAutoRefreshed: ${logTag}自动刷新")
        }

        override fun onBannerAutoRefreshFail(p0: AdError?) {
//            TAG.log("onBannerAutoRefreshFail: ${logTag}自动刷新失败")
        }

        override fun onDeeplinkCallback(p0: Boolean, p1: ATAdInfo?, p2: Boolean) {
        }

        override fun onDownloadConfirm(p0: Context?, p1: ATAdInfo?, p2: ATNetworkConfirmInfo?) {
            TAG.log("onDownloadConfirm: ${logTag}下载二次弹窗")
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

        TAG.log("loadBannerAd: 首次加载$logTag")
        bannerView = ATBannerView(activity).apply {
            setPlacementId(bannerId)
            var width = bannerDpWidth
            var height = bannerDpHeight
            // 自适应宽高
            if (width == null || width <= 0 || height == null || height <= 0) {
                width = activity.resources.displayMetrics.widthPixels
                height = width * 75 / 300
                setLocalExtra(
                    mapOf(
                        ATAdConst.KEY.AD_WIDTH to width,
                        ATAdConst.KEY.AD_HEIGHT to height,
                    )
                )
            }else{
                setLocalExtra(
                    mapOf(
                        ATAdConst.KEY.AD_WIDTH to SizeUtils.dp2px(width.toFloat()),
                        ATAdConst.KEY.AD_HEIGHT to SizeUtils.dp2px(height.toFloat()),
                    )
                )
            }

            TAG.log("banner宽高：$width,$height")
//            layoutParams = FrameLayout.LayoutParams(width, height)
            bannerContainer.removeAllViews()
            bannerContainer.addView(this)
            setBannerAdListener(eventListener)
            loadAd()
        }
    }

    fun releaseAd() {
        bannerContainer.removeAllViews()
        bannerView?.destroy()
        bannerView = null
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_DESTROY) {
            TAG.log("onStateChanged: ${logTag}ON_DESTROY")
            releaseAd()
            bannerManagerMap.remove(tag)
            activity.lifecycle.removeObserver(this)
        }
    }
}