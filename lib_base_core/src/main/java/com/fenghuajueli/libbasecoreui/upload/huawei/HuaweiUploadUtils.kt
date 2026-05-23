package com.fenghuajueli.libbasecoreui.upload.huawei

import android.app.Application
import com.blankj.utilcode.util.GsonUtils
import com.blankj.utilcode.util.LogUtils
import com.fenghuajueli.libbasecoreui.upload.BaseUpload
import com.fenghuajueli.libbasecoreui.upload.Channel
import com.fenghuajueli.libbasecoreui.upload.UmOaidUtil
import com.fenghuajueli.libbasecoreui.utils.MmkvUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HuaweiUploadUtils : BaseUpload() {

    companion object {
        @JvmStatic
        val instance: HuaweiUploadUtils by lazy(mode = LazyThreadSafetyMode.SYNCHRONIZED) {
            HuaweiUploadUtils()
        }
    }

    /**
     * 打开应用时检查
     * 首次安装
     * 次日留存
     * @param lifecycleOwner
     * @param application
     */
    fun openAction(application: Application) {
        appScope.launch {
            action(Channel.Huawei) {
                if (checkIsFirstInstall(application)) {
                    MmkvUtils.save(FIRST_LAUNCH, false)
                    LogUtils.d("firstInstallAction: 首次安装启动")
                    uploadActiveData(application, HuaweiDataType.Activation, null)
                } else if (checkSeconddayRetention()) {
                    LogUtils.d("firstInstallAction: 次留")
                    uploadActiveData(application, HuaweiDataType.Retention, null)
                }
            }
        }
    }


    /**
     * 注册
     * 注册完3分钟内算新注册用户
     * @param needCheck 一键登录、微信登录需要传true
     * @param application
     */
    fun registerAction(application: Application) {
        appScope.launch {
            action(Channel.Huawei) {
                uploadActiveData(application, HuaweiDataType.Register, null)
            }
        }
    }


    /**
     * 付费
     * 7天内付费才上传
     * @param lifecycleOwner
     * @param application
     * @param payAmount
     */
    fun payAction(application: Application, payAmount: Double) {
        appScope.launch {
            action(Channel.Huawei) {
                if (checkPayWithinSevendays()) {
                    uploadActiveData(application, HuaweiDataType.Pay, (payAmount * 100).toLong())
                }
            }
        }
    }

    /**
     * vivo转化数据同步接口
     *
     * @param dataType
     * @param payAmount
     */
    private suspend fun uploadActiveData(application: Application, dataType: HuaweiDataType, payAmount: Long? = null) {
        application.uploadActiveData(Channel.Huawei) {
            val contentsMap = hashMapOf<String, Any>()
            contentsMap.apply {
                //标识的值
                contentsMap["oaid"] = UmOaidUtil.getOaidCallback(application).first()
                //渠道
                contentsMap["channel"] = 2
                //事件类型
                contentsMap["data_type"] = dataType.value.toString()
                //包名
                contentsMap["app_pkg"] = application.packageName
                //付费金额
                payAmount?.let { contentsMap["pay_amount"] = it }
            }

            GsonUtils.toJson(contentsMap)
        }
    }

}