package com.fenghuajueli.libbasecoreui.utils

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.telephony.TelephonyManager
import android.util.Base64
import com.blankj.utilcode.util.LogUtils
import com.blankj.utilcode.util.Utils
import java.net.NetworkInterface
import java.util.Collections
import java.util.Locale

object UserDeviceInfoUtil {

    /** 1. 设备基础信息 (这些通常不会抛出异常) **/

    // Android API 版本
    val api_level = Build.VERSION.SDK_INT

    // 设备Android版本
    val android_version = Build.VERSION.RELEASE ?: "unknown"

    // 获取设备品牌 (例如: google, samsung, Xiaomi)
    val brand = Build.BRAND ?: "unknown"

    // 获取设备型号 (例如: Pixel 6 Pro, SM-G991B)
    val model = Build.MODEL ?: "unknown"

    /** 2. 系统环境信息 **/

    // 系统语言代码
    fun getLanguage(): String = runCatching {
        Locale.getDefault().language
    }.getOrDefault("unknown")

    // 国家/地区代码
    fun getCountry(): String = runCatching {
        Locale.getDefault().country
    }.getOrDefault("unknown")

    /** 3. 网络状态信息 **/

    // 网络是否连接
    @SuppressLint("MissingPermission")
    fun isNetworkConnected(context: Context): String {
        return runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return "false"
            val capabilities = cm.getNetworkCapabilities(network) ?: return "false"
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).toString()
        }.getOrDefault("unknown")
    }

    // 网络类型分类
    @SuppressLint("MissingPermission")
    fun getNetworkType(context: Context): String {
        return runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return "NONE"
            val cap = cm.getNetworkCapabilities(network) ?: return "NONE"
            when {
                cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WIFI"
                cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "CELLULAR"
                cap.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ETHERNET"
                cap.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
                else -> "OTHER"
            }
        }.getOrDefault("unknown")
    }

    /** 4. 电池状态信息 **/

    // 电量百分比
    fun getBatteryLevel(context: Context): String {
        return runCatching {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).toString()
        }.getOrDefault("unknown")
    }

    // 充电状态
    fun isCharging(context: Context): String {
        return runCatching {
            // 1. 尝试通过 BatteryManager 直接获取
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager

            // 2. 获取粘性广播 Intent (兼容性补丁)
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

            // --- 判定维度 1: 状态 ---
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isChargingStatus = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL

            // --- 判定维度 2: 电源连接 (解决 USB 调试不识别问题) ---
            val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
            val isPlugged = plugged == BatteryManager.BATTERY_PLUGGED_USB ||
                    plugged == BatteryManager.BATTERY_PLUGGED_AC ||
                    plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS

            // --- 判定维度 3: 系统属性补充 ---
            val isChargingDirect = bm.isCharging

            // 只要满足任意一个条件，即判定为充电中
            (isChargingStatus || isPlugged || isChargingDirect).toString()
        }.getOrDefault("unknown")
    }

    /** 5. 系统设置信息 **/

    // 字体缩放比例
    fun getFontScale(context: Context): String {
        return runCatching {
            context.resources.configuration.fontScale.toString()
        }.getOrDefault("unknown")
    }

    /** 6. SIM 卡状态信息 **/
    fun getSimState(context: Context): String {
        return runCatching {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            when (tm.simState) {
                TelephonyManager.SIM_STATE_ABSENT -> "ABSENT,设备中没有 SIM 卡"          // 无卡
                TelephonyManager.SIM_STATE_READY -> "READY,SIM 卡正常，可用"            // 良好
                TelephonyManager.SIM_STATE_PIN_REQUIRED -> "LOCKED_PIN,SIM 被 PIN 码锁定"
                TelephonyManager.SIM_STATE_PUK_REQUIRED -> "LOCKED_PUK,PIN 输错多次，需要 PUK 解锁"
                TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "LOCKED_NETWORK,被运营商网络锁定"
                else -> "unknown"
            }
        }.getOrDefault("unknown")
    }

    /** 7. VPN 检测 **/
    fun isVpnConnected(context: Context): String {
        return runCatching {
            val isVpn = (getNetworkType(context) == "VPN") || isVpnUsedByNetworkInterfaces()
            isVpn.toString()
        }.getOrDefault("unknown")
    }

    private fun isVpnUsedByNetworkInterfaces(): Boolean {
        return try {
            val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
            interfaces.any { intf ->
                if (!intf.isUp || intf.interfaceAddresses.isEmpty()) return@any false
                val name = intf.name.lowercase()
                name == "tun0" || name == "ppp0" || name == "p2p0" || name == "utun0"
            }
        } catch (e: Exception) {
            false
        }
    }

    /** 8. 生成 URL 信息 **/

    // 设备信息url
    fun getUserDeviceInfoUrl(context: Context = Utils.getApp()): String {
        return runCatching {
            val params = mutableMapOf<String, String>(
                "api_level" to api_level.toString(),
                "android_version" to android_version,
                "brand" to brand,
                "model" to model,
                "language" to getLanguage(),
                "country" to getCountry(),
                "is_network_connected" to isNetworkConnected(context),
                "network_type" to getNetworkType(context),
                "battery_level" to getBatteryLevel(context),
                "charging" to isCharging(context),
                "font_scale" to getFontScale(context),
                "sim_state" to getSimState(context),
                "is_vpn" to isVpnConnected(context)
            )

            val url = params.map { "${it.key}=${it.value}" }.joinToString("&")
            LogUtils.iTag("UserDeviceInfoUtil", url)
            url
        }.getOrElse {
            "api_level=$api_level&error=unknown"
        }
    }

    // 将 URL 进行 Base64 编码
    fun getUserDeviceInfoUrlBase64(context: Context = Utils.getApp()): String {
        return runCatching {
            Base64.encodeToString(getUserDeviceInfoUrl(context).toByteArray(), Base64.NO_WRAP)
        }.getOrDefault("unknown")
    }
}