package com.fenghuajueli.lib_ad

import android.app.Application
import android.util.Log
import com.blankj.utilcode.util.ToastUtils
import com.bytedance.sdk.openadsdk.TTAdConfig
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTCustomController
import com.bytedance.sdk.openadsdk.mediation.init.MediationConfig
import com.bytedance.sdk.openadsdk.mediation.init.MediationPrivacyConfig
import com.bytedance.sdk.openadsdk.mediation.manager.MediationBaseManager
import com.qq.e.comm.managers.setting.GlobalSetting
import com.sy.lib_base_ad.AdConfig
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.AdType
import com.sy.lib_base_ad.GravityEngineAdConfig
import com.sy.lib_base_ad.IAdListener
import org.json.JSONObject


const val TAG = "lib_csj_ad"

/**
 * 广告是否初始化
 */
internal var atSdkInit = false
    private set

/**
 * 广告参数
 */
var adConfig: AdConfig? = null
    private set

var buildDebug: Boolean = false
    private set

var testToast: Boolean = false
    private set

/**
 * 穿山甲融合SDK的初始化方法
 * @param adConfig 广告参数
 * @param buildDebug debug模式
 */
internal fun Application.initCsjSdk(adConfig: AdConfig, buildDebug: Boolean, testToast: Boolean, initSdkState: ((Boolean) -> Unit)? = null) {
    com.fenghuajueli.lib_ad.buildDebug = buildDebug
    com.fenghuajueli.lib_ad.testToast = testToast
    com.fenghuajueli.lib_ad.adConfig = adConfig

    TAG.log("initCsjSdk: csjUseMediation=>${adConfig.csjUseMediation}  广告参数：$adConfig")
    if (adConfig.adAppId.isEmpty()) {
        "初始化SDK失败，未设置广告参数".toast()
        atSdkInit = false
        initSdkState?.invoke(atSdkInit)
        return
    }
    GlobalSetting.setPersonalizedState(0)
    val adConfigBuilder = TTAdConfig.Builder()
        .appId(adConfig.adAppId)
        .useMediation(adConfig.csjUseMediation) //使用聚合功能一定要打开此开关，否则不会请求聚合广告，默认这个值为false
        .allowShowNotify(true) //是否允许sdk展示通知栏提示
        .debug(buildDebug) //测试阶段打开，可以通过日志排查问题，上线时去除该调用
        .supportMultiProcess(false) //是否支持多进程，true支持
        .customController(getTTCustomController())

    if (adConfig.splashConfig.isNotEmpty()) {
        runCatching {
            adConfigBuilder.setMediationConfig(
                MediationConfig.Builder()
                    .setCustomLocalConfig(JSONObject(adConfig.splashConfig))
                    .build()
            )
        }
    }

    TTAdSdk.init(this, adConfigBuilder.build())
    TTAdSdk.start(object : TTAdSdk.Callback {
        override fun success() {
            atSdkInit = true
            initSdkState?.invoke(atSdkInit)
            "SDK初始化成功".toast()
            TAG.log("------------------------广告sdk:${TTAdSdk.getAdManager().sdkVersion}初始化成功-------------------------")
        }

        override fun fail(i: Int, s: String) {
            atSdkInit = false
            initSdkState?.invoke(atSdkInit)
            "SDK初始化失败".toast()
            TAG.log("广告sdk初始化失败：code：" + i + "message：" + s)
        }
    })
}

/**
 *函数返回值表示隐私开关开启状态，未重写函数使用默认值
 * @return
 */
private fun getTTCustomController(): TTCustomController {
    return object : TTCustomController() {
        override fun isCanUseWifiState(): Boolean {
            return false
        }

        override fun isCanUseWriteExternal(): Boolean {
            return false
        }

        override fun isCanUseAndroidId(): Boolean {
            return false
        }

        override fun isCanUseLocation(): Boolean {
            return false
        }

        override fun isCanUsePhoneState(): Boolean {
            return false
        }

        override fun alist(): Boolean {
            return false
        }

        override fun getDevOaid(): String? {
            return null
        }

        override fun getMediationPrivacyConfig(): MediationPrivacyConfig {
            return object : MediationPrivacyConfig() {
                override fun isLimitPersonalAds(): Boolean {
                    if (adConfig?.personalizedAdStatus == false) {
                        return true
                    }
                    return super.isLimitPersonalAds()
                }

                override fun isProgrammaticRecommend(): Boolean {
                    return super.isProgrammaticRecommend()
                }

                override fun isCanUseOaid(): Boolean {
                    return false
                }
            }
        }

        override fun isCanUsePermissionRecordAudio(): Boolean {
            return false
        }

        override fun userPrivacyConfig(): Map<String?, Any?>? {
            val map = HashMap<String?, Any?>()
            map["mcod"] = "0"
            return map
        }
    }
}

internal fun String.checkSDKInit(adListener: IAdListener?): Boolean {
    if (!atSdkInit) {
        TAG.log("checkSDKInit: 广告SDK未初始化，不加载${this}广告")
        "SDK未初始化，不加载$this".toast()
        adListener?.onAdLoadError("广告SDK未初始化，不加载${this}广告")
        adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "广告SDK未初始化，不加载${this}广告")
        return false
    }

    if (null == adConfig) {
        TAG.log("checkSDKInit: 广告参数为空，不加载${this}广告，请检查AdConfig")
        "SDK$this ID为空".toast()
        adListener?.onAdLoadError("广告参数为空，不加载${this}广告，请检查AdConfig")
        adListener?.onAdLoadError(AdErrorEnum.AD_ERROR, "广告参数为空，不加载${this}广告，请检查AdConfig")
        return false
    }

    return true
}

/**
 * 获取展示后广告信息事例
 */
internal fun MediationBaseManager.printShowInfo() {
    showEcpm?.let { item ->
        TAG.log(
            "EcpmInfo: \n" +
                    "adn名称 SdkName: " + item.sdkName + ",\n" +
                    "自定义adn名称 CustomSdkName: " + item.customSdkName + ",\n" +
                    "代码位Id SlotId: " + item.slotId + ",\n" +
                    "广告价格 Ecpm: " + item.ecpm + ",\n" +
                    "广告竞价类型 ReqBiddingType: " + item.reqBiddingType + ",\n" +
                    "多阶底价标签 LevelTag: " + item.levelTag + ",\n" +
                    "多阶底价标签解析失败原因 ErrorMsg: " + item.errorMsg + ",\n" +
                    "adn请求Id RequestId: " + item.requestId + ",\n" +
                    "广告类型 RitType: " + item.ritType + ",\n" +
                    "AB实验Id AbTestId: " + item.abTestId + ",\n" +
                    "场景Id ScenarioId: " + item.scenarioId + ",\n" +
                    "流量分组Id SegmentId: " + item.segmentId + ",\n" +
                    "流量分组渠道 Channel: " + item.channel + ",\n" +
                    "流量分组子渠道 SubChannel: " + item.subChannel + ",\n" +
                    "开发者传入的自定义数据 customData: " + item.customData
        )
    }
}

/**
 * 获取展示后广告信息事例
 */
internal fun MediationBaseManager.getGravityEngineAdConfig(adType:AdType,adPlacementId:String? = null): GravityEngineAdConfig? {
    val item = showEcpm ?: run {
        TAG.log("showEcpm为空")
        return null
    }
    val config = adConfig ?: run {
        TAG.log("checkSDKInit: 广告参数为空，请检查AdConfig")
        return null
    }

    return GravityEngineAdConfig(
        adUnionType = if (config.csjUseMediation) "gromore" else "csj",
        adPlacementId = adPlacementId?:"",
        adSourceId = item.slotId,
        adType = adType.type,
        adnType = item.sdkName,
        ecpm = item.ecpm.toFloatOrNull()?.div(100) ?: 0f
    )
}

internal fun String.log(message: String) {
    if (buildDebug) {
        Log.d(this, message)
    }
}

internal fun String.toast() {
    if (testToast) {
        ToastUtils.showShort(this)
    }
}

