package com.fenghuajueli.libbasecoreui.recycler

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.TypedValue
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.permissionx.guolindev.PermissionX

/**
 * =====================================================
 * 作    者: Xiuz
 * 创建日期: 2020/12/7 10:00
 * 描    述:
 * =====================================================
 */

fun Context.dp2px(value: Int): Int = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()

fun Context.dp2px(value: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)


/**
 * 权限申请
 * api 'com.guolindev.permissionx:permissionx:1.6.0'
 */
@Deprecated(message = "已弃用，不符合应用市场规范，请使用【AllowPermissionUseCase】", replaceWith = ReplaceWith("AllowPermissionUseCase"))
fun Fragment.requestPermission(
        permissions: List<String>,
        explainMessege: String = "需要您同意以下权限才能正常使用",
        requestReasonDiaLeftButtonStr: String? = "取消",
        requestReasonDiaRightButtonStr: String = "确定",
        forwardToSettingMessege: String = "去设置",
        forwardToSettingLeftButtonStr: String? = "取消",
        forwardToSettingRightButtonStr: String = "去设置开启权限",
        deniedBlock: (() -> Unit)? = null,
        grantedBlock: (() -> Unit)? = null
) {
    PermissionX.init(this)
            .permissions(permissions)
            .explainReasonBeforeRequest()
            .onExplainRequestReason { scope, deniedList ->
                scope.showRequestReasonDialog(
                        deniedList,
                        explainMessege,
                        requestReasonDiaRightButtonStr,
                        requestReasonDiaLeftButtonStr
                )
            }
            .onForwardToSettings { scope, deniedList ->
                scope.showForwardToSettingsDialog(
                        deniedList,
                        forwardToSettingMessege,
                        forwardToSettingRightButtonStr,
                        forwardToSettingLeftButtonStr
                )
            }
            .request { allGranted, grantedList, deniedList ->
                if (allGranted) {
                    grantedBlock?.invoke()
                } else {
                    deniedBlock?.invoke()
                }
            }
}

/**
 * 权限申请
 * api 'com.guolindev.permissionx:permissionx:1.6.0'
 */
@Deprecated(message = "已弃用，不符合应用市场规范，请使用【AllowPermissionUseCase】", replaceWith = ReplaceWith("AllowPermissionUseCase"))
fun FragmentActivity.requestPermission(
        permissions: List<String>,
        explainMessege: String = "需要您同意以下权限才能正常使用",
        requestReasonDiaLeftButtonStr: String? = "取消",
        requestReasonDiaRightButtonStr: String = "确定",
        forwardToSettingMessege: String = "去设置",
        forwardToSettingLeftButtonStr: String? = "取消",
        forwardToSettingRightButtonStr: String = "去设置开启权限",
        deniedBlock: (() -> Unit)? = null,
        grantedBlock: (() -> Unit)? = null
) {
    PermissionX.init(this)
            .permissions(permissions)
            .explainReasonBeforeRequest()
            .onExplainRequestReason { scope, deniedList ->
                scope.showRequestReasonDialog(
                        deniedList,
                        explainMessege,
                        requestReasonDiaRightButtonStr,
                        requestReasonDiaLeftButtonStr
                )
            }
            .onForwardToSettings { scope, deniedList ->
                scope.showForwardToSettingsDialog(
                        deniedList,
                        forwardToSettingMessege,
                        forwardToSettingRightButtonStr,
                        forwardToSettingLeftButtonStr
                )
            }
            .request { allGranted, grantedList, deniedList ->
                if (allGranted) {
                    grantedBlock?.invoke()
                } else {
                    deniedBlock?.invoke()
                }
            }
}


/**
 * 跳转到权限设置界面
 */
fun Context.actionToApplicationDetailSetting() {
    runCatching {
        startActivity(Intent().apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            data = Uri.fromParts("package", packageName, null)
        })
    }
}






