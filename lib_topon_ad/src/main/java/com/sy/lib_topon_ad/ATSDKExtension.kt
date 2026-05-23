package com.sy.lib_topon_ad

import android.app.Application
import android.content.res.Resources
import android.os.Build
import android.util.Log
import android.util.TypedValue
import android.webkit.WebView
import com.anythink.core.api.ATAdConst
import com.anythink.core.api.ATAdInfo
import com.anythink.core.api.ATDebuggerConfig
import com.anythink.core.api.ATSDK
import com.anythink.network.ks.KSATCustomController
import com.anythink.network.ks.KSATInitManager
import com.anythink.network.toutiao.TTATInitManager
import com.blankj.utilcode.util.ToastUtils
import com.bytedance.sdk.openadsdk.TTCustomController
import com.bytedance.sdk.openadsdk.mediation.init.MediationPrivacyConfig
import com.kwad.sdk.api.KsCustomController
import com.qq.e.comm.managers.setting.GlobalSetting
import com.sy.lib_base_ad.AdConfig
import com.sy.lib_base_ad.AdErrorEnum
import com.sy.lib_base_ad.AdType
import com.sy.lib_base_ad.GravityEngineAdConfig
import com.sy.lib_base_ad.IAdListener
import com.sy.lib_base_ad.TopOnNetworkPlatform
import com.sy.lib_base_ad.doIfNotEmpty
import com.sy.lib_base_ad.getAndroidID
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import org.json.JSONObject


const val TAG = "lib_top-on_ad"

/**
 * 广告是否初始化
 */
internal var atSdkInit = false
    private set

/**
 * 广告参数
 */
internal var adConfig: AdConfig? = null
    private set

/**
 * 测试标记
 */
internal var buildDebug: Boolean = true
    private set

/**
 * androidId
 * 设置调试模式必须（DebuggerConfig）
 */
internal var deviceAndroidId: String = ""
    private set

var testToast: Boolean = false
    private set

/**
 * 广告平台列表
 * 设置调试模式必须（DebuggerConfig）
 */
internal var topOnNetworkPlatformLists = TopOnNetworkPlatform.entries

internal var topOnNetworkPlatform: TopOnNetworkPlatform = topOnNetworkPlatformLists.random()

/**
 * 多进程WebView兼容
 * 在Application#onCreate()中最开始的位置（必须在初始化其他第三方SDK之前进行设置）添加Webview设置的代码：
 */
private fun Application.adaptWebview() {
    //Android 9及以上必须设置
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val processName: String = Application.getProcessName()
        if (!packageName.equals(processName)) {
            WebView.setDataDirectorySuffix(processName)
        }
    }
}

/**
 * TopOnSDK的初始化方法
 * @param adConfig 广告参数
 * @param buildDebug debug模式
 */
internal fun Application.initTopOnSdk(adConfig: AdConfig, buildDebug: Boolean, testToast: Boolean, initSdkState: ((Boolean) -> Unit)? = null) {
    //多进程WebView兼容
    adaptWebview()

    com.sy.lib_topon_ad.adConfig = adConfig
    com.sy.lib_topon_ad.buildDebug = buildDebug
    com.sy.lib_topon_ad.testToast = testToast

    //Debug日志输出,测试阶段把它打开，方便验证广告回调状态
    ATSDK.setNetworkLogDebug(buildDebug)
    if (buildDebug) {
        //检查广告平台的集成状态,不能在提交审核的包上使用此API
        ATSDK.integrationChecking(applicationContext)
    }

    //设置渠道信息，用于TopOn后台区分广告数据
    adConfig.channelName.doIfNotEmpty {
        ATSDK.setChannel(adConfig.channelName)
    }

    //个性化推荐开关
    setPersonalizedAdStatus(adConfig)

    TAG.log("initTopOnSdk: 广告参数：$adConfig  buildDebug:$buildDebug")
    if (adConfig.adAppId.isEmpty() || adConfig.adAppKey.isEmpty()) {
        TAG.log("adAppId、adAppKey不能为空，请检查AdConfig")
        "SDK初始化失败，adAppId、adAppKey不能为空".toast()
        atSdkInit = false
        initSdkState?.invoke(atSdkInit)
        return
    }

    initThirdSDKConfig()
    if (adConfig.wXAppId.isNotEmpty()) {
        ATSDK.setWXAppId(adConfig.wXAppId)
    }
    //TopOnSDK的初始化方法
    ATSDK.init(this, adConfig.adAppId, adConfig.adAppKey)
    atSdkInit = true
    "SDK初始化成功".toast()
    initSdkState?.invoke(atSdkInit)

    //设置调试模式
    setDebuggerConfig()
}

private fun initThirdSDKConfig() {
    //禁用穿山甲广告直接下载，初始化TopOn SDK之前调用此方法
    TTATInitManager.getInstance().setIsOpenDirectDownload(false)
    GlobalSetting.setEnableCollectAppInstallStatus(false)
    GlobalSetting.setAgreeReadPrivacyInfo(
        mapOf(
            "ssid" to false,
            "bssid" to false,
            "mac_address" to false,
            "android_id" to false,
            "device_id" to false,
            "wipaddr" to false
        )
    )
    TTATInitManager.getInstance().setTtCustomController(object : TTCustomController() {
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
    })
    KSATInitManager.getInstance().setKSATCustomController(object : KSATCustomController() {
        override fun getKsCustomeController(): KsCustomController {
            return object : KsCustomController() {
                override fun canReadInstalledPackages(): Boolean {
                    return false
                }

                override fun canReadLocation(): Boolean {
                    return false
                }

                override fun canUseMacAddress(): Boolean {
                    return false
                }

                override fun canUseOaid(): Boolean {
                    return false
                }

                override fun canUsePhoneState(): Boolean {
                    return false
                }

                override fun canUseStoragePermission(): Boolean {
                    return false
                }
            }
        }
    })
}

/**
 * 个性化推荐开关
 *
 * @param adConfig
 */
private fun setPersonalizedAdStatus(adConfig: AdConfig) {
    val status = if (adConfig.personalizedAdStatus) {
        //ATAdConst.PRIVACY.PERSIONALIZED_ALLOW_STATUS ：开启个性化推荐 (默认)
        ATAdConst.PRIVACY.PERSIONALIZED_ALLOW_STATUS
    } else {
        //ATAdConst.PRIVACY.PERSIONALIZED_LIMIT_STATUS：屏蔽个性化推荐
        ATAdConst.PRIVACY.PERSIONALIZED_LIMIT_STATUS
    }
    TAG.log("setPersonalizedAdStatus: 开启个性化推荐：$status")
    ATSDK.setPersonalizedAdStatus(status)
    GlobalSetting.setPersonalizedState(0)
}

/**
 * 设置调试模式（DebuggerConfig）
 */
internal fun Application.setDebuggerConfig() {
    if (buildDebug) {
        deviceAndroidId = getAndroidID()
        deviceAndroidId.doIfNotEmpty {
            TAG.log("setDebuggerConfig: 测试环境===>广告平台[$topOnNetworkPlatform] ${ATSDK.getSDKVersionName()}")
            ATSDK.setDebuggerConfig(this@setDebuggerConfig, deviceAndroidId, ATDebuggerConfig.Builder(topOnNetworkPlatform.platformKey).build())
        }
    }
}

private fun Application.finAndroidID() = callbackFlow<String> {
    ATSDK.testModeDeviceInfo(applicationContext) {
        trySend(JSONObject(it).getString("AndroidID"))
        close()
    }
    awaitClose {
        TAG.log("finAndroidID: 关闭callbackFlow")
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

internal fun ATAdInfo?.getGravityEngineAdConfig(adType: AdType): GravityEngineAdConfig? {
    if (this == null) return null
    return GravityEngineAdConfig(
        adUnionType = "topon",
        adPlacementId = placementId,
        adSourceId = adsourceId,
        adType = adType.type,
        adnType = adNetworkType,
        ecpm = ecpm.toFloat()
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

internal inline val Int.dp: Int
    get() = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, this.toFloat(), Resources.getSystem().displayMetrics)
        .toInt()

internal inline val Double.dp: Int
    get() = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, this.toFloat(), Resources.getSystem().displayMetrics)
        .toInt()

internal inline val Float.dp: Int
    get() = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, this, Resources.getSystem().displayMetrics).toInt()

