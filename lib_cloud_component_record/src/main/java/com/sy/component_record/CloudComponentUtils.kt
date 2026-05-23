package com.sy.component_record

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.util.Log
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import kotlin.coroutines.EmptyCoroutineContext

object CloudComponentUtils {
    private const val TAG = "CloudComponentUtils"
    private val apiServices by lazy {
        createApi<ApiServices>("http://ijj-admin.ijianji.cn/api/")
    }

    @JvmStatic
    fun uploadUseRecord(
        context: Context,
        componentName: String,
        versionCode: String,
    ) {
        CoroutineScope(EmptyCoroutineContext).launch(Dispatchers.IO) {
            val par: MutableMap<String, String> = HashMap()
            par["timestamp"] = System.currentTimeMillis().toString()
            par["nonce"] = 32.randomSequence()
            par["component_name"] = componentName
            par["version_code"] = versionCode
            par["app_pack_name"] = context.packageName
            par["app_name"] = context.appName
            val requestBody = Gson().toJson(par).toRequestBody("application/json;charset=UTF-8".toMediaTypeOrNull())
            try {
                val responseData = apiServices.uploadUseRecord(requestBody)
                if (responseData.code == 10000) {
                    context.logD("云组件${componentName}使用记录上传成功------》${responseData.data}")
                } else {
                    context.logD("云组件${componentName}使用记录上传失败------》code：${responseData.code}  message：${responseData.msg}")
                }
            } catch (e: IOException) {
                e.printStackTrace()
                context.logD("云组件${componentName}使用记录上传异常------》message：${e.message}")
            }
        }
    }

    private fun Context.logD(message: String) {
        if (appDebuggable) Log.d(TAG, message)
    }
}

private val Context.appDebuggable: Boolean
    get() = try {
        val pi = packageManager.getPackageInfo(packageName, 0)
        (pi.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    } catch (e: PackageManager.NameNotFoundException) {
        e.printStackTrace()
        false
    }

private val Context.appName: String
    get() = try {
        val pi = packageManager.getPackageInfo(packageName, 0)
        pi.applicationInfo.loadLabel(packageManager).toString()
    } catch (e: PackageManager.NameNotFoundException) {
        e.printStackTrace()
        ""
    }