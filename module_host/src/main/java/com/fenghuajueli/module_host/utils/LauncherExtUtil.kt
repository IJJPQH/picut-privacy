package com.fenghuajueli.module_host.utils

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blankj.utilcode.util.LogUtils
import com.fenghuajueli.libbasecoreui.baseswitch.GeneratorUtil
import com.fenghuajueli.libbasecoreui.baseswitch.SwitchKeyUtils
import com.fenghuajueli.libbasecoreui.baseswitch.SwitchKeyV4Helper
import com.fenghuajueli.libbasecoreui.constants.AppConfigInfo
import com.fenghuajueli.libbasecoreui.data.adv4.AdV4Type
import com.fenghuajueli.libbasecoreui.listener.BaseCallBackListener
import com.fenghuajueli.libbasecoreui.upload.UmOaidUtil
import com.fenghuajueli.libbasecoreui.utils.UserDeviceInfoUtil
import com.fenghuajueli.module_user.network.repository.RefundRepository
import com.fenghuajueli.module_user.network.repository.TemplateRepository
import com.fenghuajueli.module_user.utils.UserModuleInitUtils
import com.sy.lib_base_ad.IncentiveMode
import com.sy.lib_base_ad.IncentiveModeType
import com.sy.module_ad_switch_manager.AdSwitchManger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

sealed interface LaunchState {
    data object Default : LaunchState
    data object Success : LaunchState
    data object Fail : LaunchState
}

class LauncherViewModel : ViewModel() {
    private val timestamp: Long by lazy { System.currentTimeMillis() }
    private val nonce: String by lazy { GeneratorUtil.randomSequence(32) }
    private val appId: String by lazy { AppConfigInfo.APPLICATION_ID }
    private val channel: String by lazy { AppConfigInfo.CHANNEL }

    private val _v2Switch = MutableStateFlow<LaunchState>(LaunchState.Default)
    val v2Switch = _v2Switch.asStateFlow()

    private val _v3Switch = MutableStateFlow<LaunchState>(LaunchState.Default)
    val v3Switch = _v3Switch.asStateFlow()

    private val _v4Switch = MutableStateFlow<LaunchState>(LaunchState.Default)
    val v4Switch = _v4Switch.asStateFlow()

    private fun <T> wrapFlow(tag: String, block: (BaseCallBackListener<T>) -> Unit) = callbackFlow {
        val startTime = System.currentTimeMillis()
        LogUtils.d("$tag 请求开始")

        block(object : BaseCallBackListener<T> {
            override fun onSuccess(data: T) {
                LogUtils.d("$tag 成功，耗时：${System.currentTimeMillis() - startTime}")
                trySend(true)
                close()
            }

            override fun onFailed(error: String?) {
                LogUtils.e("$tag 失败: $error，耗时：${System.currentTimeMillis() - startTime}")
                trySend(false)
                close()
            }

            override fun onHandlerStart() = Unit
        })
        awaitClose { LogUtils.d("$tag 流关闭") }
    }

    private fun v2SwitchKeyFlow() = wrapFlow<String>("v2开关") {
        SwitchKeyUtils.getSwitchKey(timestamp, nonce, appId, channel, it)
    }

    private fun v3SwitchKeyFlow() = wrapFlow<String>("v3开关") {
        SwitchKeyUtils.getV3SwitchKey(AppConfigInfo.VERSION_CODE, timestamp, nonce, appId, channel, it)
    }

    private fun v4TopOnKeyFlow() = wrapFlow<String>("v4TopOnKey") {
        SwitchKeyUtils.getV4TopOnKey(timestamp, nonce, appId, it)
    }

    private fun v4SwitchKeyFlow(oaid: String) = wrapFlow<String>("v4开关") {
        SwitchKeyUtils.getV4SwitchKey(AppConfigInfo.VERSION_CODE, timestamp, nonce, appId, channel, oaid, UserDeviceInfoUtil.getUserDeviceInfoUrlBase64(), it)
    }

    fun getSwitchKeyV2() = viewModelScope.launch {
        v2SwitchKeyFlow().collect { success ->
            if (success) {
                launch(Dispatchers.IO) {
                    UserModuleInitUtils.updateUserInfoByToken(false)
                    launcherInitData()
                }
            }
            _v2Switch.value = success.toLaunchState()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun getSwitchKey(context: Context) = viewModelScope.launch {
        UmOaidUtil.getOaidCallback(context).flatMapConcat { oaid ->
            combine(v4SwitchKeyFlow(oaid), v4TopOnKeyFlow()) { v4Key, topOnKey ->
                val v4BusinessSuccess = v4Key  && SwitchKeyV4Helper.calculateAdTypeConfigs.isNotEmpty()
                v4BusinessSuccess
            }
        }.collect { v4Success ->
            _v4Switch.value = v4Success.toLaunchState()

            if (!v4Success) {
                v3SwitchKeyFlow().collect { v3Success ->
                    _v3Switch.value = v3Success.toLaunchState()
                }
            }
        }
    }

    private suspend fun launcherInitData() = coroutineScope {
        launch(Dispatchers.IO) { TemplateRepository.initTemplateData() }
        launch(Dispatchers.IO) { RefundRepository.initRefundData() }
        launch(Dispatchers.Default) { initIncentiveMode() }
    }

    private fun initIncentiveMode() {
        val config = SwitchKeyUtils.getIncentiveModeConfig()
        val type = IncentiveModeType.entries.find { it.code == config.incentiveSwitch } ?: IncentiveModeType.NO_INCENTIVE
        val times = config.incentiveTimes.coerceAtLeast(0)

        AdSwitchManger.incentiveMode = IncentiveMode(
            incentiveModeSwitch = type != IncentiveModeType.NO_INCENTIVE && times > 0,
            incentiveModeType = type,
            incentiveFreeTimes = times,
            incentiveStartSwitch = config.incentiveStartSwitch == 1
        )
        LogUtils.d("激励模式参数优化后: ${AdSwitchManger.incentiveMode}")
    }

    override fun onCleared() {
        super.onCleared()
        SwitchKeyV4Helper.calculateAdTypeConfigs.clear()
    }

    private fun Boolean.toLaunchState() = if (this) LaunchState.Success else LaunchState.Fail
}
