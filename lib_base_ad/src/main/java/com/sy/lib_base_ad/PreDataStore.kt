package com.sy.lib_base_ad

import android.content.Context
import android.content.res.Resources
import android.provider.Settings
import android.util.Log
import android.util.TypedValue
import androidx.activity.ComponentActivity
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private const val TAG = "lib_base_ad"

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings_base_ad")

suspend fun Context.saveShowTime(tag: String, value: Long = System.currentTimeMillis()) {
    val tagKey = longPreferencesKey(tag)
    dataStore.edit { settings ->
        settings[tagKey] = value
    }
}

fun Context.getShowTime(tag: String): Flow<Long> {
    val tagKey = longPreferencesKey(tag)
    return dataStore.data.map { preferences ->
        preferences[tagKey] ?: 0
    }
}

/**
 * 检查tag的时间间隔是否可以加载广告
 *
 * @param isUseInsideJudge 是否使用内部逻辑来控制广告的展示，当设置为true的时候需要同步设置广告开关状态、用户是否是vip等
 * @param adSwitchStatus 广告开关的状态
 * @param isVip 是否是vip
 * @param tag 保存当前广告展示时间的tag 重要！！！
 * @param logTag 这个是区分哪种广告的tag
 * @param ignoreIntervalTime 是否忽略广告展示时间间隔
 * @param intervalTime 广告展示时间间隔
 * @param callBack 检查结果回调
 */
fun ComponentActivity.checkCanLoadAdByTag(
    isUseInsideJudge: Boolean,
    adSwitchStatus: Boolean,
    isVip: Boolean,
    tag: String,
    logTag: String,
    ignoreIntervalTime: Boolean,
    intervalTime: Int = 180,
    callBack: (showAd: Boolean, errorCode: AdErrorEnum, errorMassege: String) -> Unit,
) = lifecycleScope.launch {
    if (isUseInsideJudge) {
        if (!adSwitchStatus) {
            Log.d(TAG, "checkCanLoadAdByTag: 广告开关没打开，不加载${logTag}广告")
            callBack.invoke(false, AdErrorEnum.AD_UNSATISFIED_SHOW, "广告开关没打开，不加载${logTag}广告")
            return@launch
        }

        if (isVip) {
            Log.d(TAG, "checkCanLoadAdByTag: 用户是Vip，不加载${logTag}广告")
            callBack.invoke(false, AdErrorEnum.AD_UNSATISFIED_SHOW, "用户是Vip，不加载${logTag}广告")
            return@launch
        }

        if (ignoreIntervalTime) {
            Log.d(TAG, "checkCanLoadAdByTag: 忽略${logTag}广告间隔时间，直接加载${logTag}广告")
            saveShowTime(tag)
            callBack.invoke(true, AdErrorEnum.AD_UNDEFINED, "")
            return@launch
        }

        val saveTime = getShowTime(tag).first()
        val currentTime = System.currentTimeMillis()

        val diffTime = (currentTime - saveTime) / 1000 //秒数
        if (diffTime >= intervalTime) {
            Log.d(TAG, "$tag===>当前的时间差值大于${intervalTime}秒钟,可以显示${logTag}广告------》$diffTime")
            saveShowTime(tag)
            callBack.invoke(true, AdErrorEnum.AD_UNDEFINED, "")
        } else {
            Log.d(TAG, "$tag===>当前的时间差值小于${intervalTime}秒钟,跳过显示${logTag}广告------》$diffTime")
            callBack.invoke(false, AdErrorEnum.AD_UNSATISFIED_SHOW, "没有达到${logTag}广告间隔时间，不加载${logTag}广告")
        }

    } else {
        Log.d(TAG, "checkCanLoadAdByTag: 不执行内部逻辑控制，请研发自行控制【广告开关】【${logTag}广告间隔时间】【Vip关闭${logTag}广告】")
        saveShowTime(tag)
        callBack.invoke(true, AdErrorEnum.AD_UNDEFINED, "")
    }
}


inline fun String.doIfNotEmpty(callBack: () -> Unit) {
    if (isNotEmpty()) {
        callBack()
    }
}

fun Context.getAndroidID(): String {
    val id = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
    return if ("9774d56d682e549c" == id) "" else id ?: ""
}

val Int.dp2px: Float
    get() = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, this.toFloat(), Resources.getSystem().displayMetrics)

val Float.dp2px: Float
    get() = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, this, Resources.getSystem().displayMetrics)

val Int.px2dp: Float
    get() = this / Resources.getSystem().displayMetrics.density

val Float.px2dp: Float
    get() = this / Resources.getSystem().displayMetrics.density