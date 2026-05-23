package com.sy.module_permission_center_hmy.model

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.webkit.MimeTypeMap
import androidx.lifecycle.liveData
import com.blankj.utilcode.util.LogUtils
import com.blankj.utilcode.util.PermissionUtils
import com.blankj.utilcode.util.ToastUtils
import com.fenghuajueli.libbasecoreui.viewmodel.BaseViewModel2
import com.permissionx.guolindev.R
import com.permissionx.guolindev.dialog.allSpecialPermissions
import com.permissionx.guolindev.dialog.permissionMapOnQ
import com.permissionx.guolindev.dialog.permissionMapOnR
import com.permissionx.guolindev.dialog.permissionMapOnS
import com.permissionx.guolindev.dialog.permissionMapOnT
import com.sy.module_permission_center_hmy.entity.PermissionData
import com.sy.module_permission_center_hmy.entity.permissionDescribeStr
import com.sy.module_permission_center_hmy.entity.permissionUseScenario
import com.sy.module_permission_center_hmy.entity.permissionUseStr
import kotlinx.coroutines.launch
import java.io.File

class PrivacyViewModel : BaseViewModel2() {

    fun getPermissionInfo(context: Context, fromCollection: Boolean = false) = liveData<List<PermissionData>> {
        val permissionDatas = arrayListOf<PermissionData>()

        runCatching {
            val currentVersion = Build.VERSION.SDK_INT

            val packageInfo = if (Build.VERSION.SDK_INT == Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            } else {
                context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            }
            packageInfo.requestedPermissions.forEach { permission ->

                val permissionGroup = when {
                    currentVersion < Build.VERSION_CODES.Q -> {
                        try {
                            context.packageManager.getPermissionInfo(permission, 0).group
                        } catch (e: PackageManager.NameNotFoundException) {
                            e.printStackTrace()
                            null
                        }
                    }

                    currentVersion == Build.VERSION_CODES.Q -> permissionMapOnQ[permission]
                    currentVersion == Build.VERSION_CODES.R -> permissionMapOnR[permission]
                    currentVersion == Build.VERSION_CODES.S -> permissionMapOnS[permission]
                    currentVersion == Build.VERSION_CODES.TIRAMISU -> permissionMapOnT[permission]
                    else -> permissionMapOnT[permission]
                }


                if (
                    (permission in allSpecialPermissions && permissionDatas.find { it.permissionStr == permission } == null)
                    || (permissionGroup != null && permissionDatas.find { it.permissionStr == permissionGroup } == null)
                ) {
                    val permissionName: String
                    val permissionIcon: Int
                    val permissionGroupInfo = permissionGroup?.let { context.packageManager.getPermissionGroupInfo(it, 0) }
                    val permissionDescribe: String = permissionDescribeStr[permission] ?: permissionGroupInfo?.let { context.getString(it.descriptionRes) } ?: ""
                    val permissionSwitch: Boolean = getPermissionSwitch(permission, context)
                    val permissionStr: String = permissionGroup ?: permission

                    when {
                        permission == Manifest.permission.ACCESS_BACKGROUND_LOCATION -> {
                            permissionName = context.getString(R.string.permissionx_access_background_location)
                            permissionIcon = permissionGroupInfo?.icon ?: com.sy.module_permission_center_hmy.R.mipmap.module_permission_ic_location
                        }

                        permission == Manifest.permission.SYSTEM_ALERT_WINDOW -> {
                            permissionName = context.getString(R.string.permissionx_system_alert_window)
                            permissionIcon = R.drawable.permissionx_ic_alert
                        }

                        permission == Manifest.permission.WRITE_SETTINGS -> {
                            permissionName = context.getString(R.string.permissionx_write_settings)
                            permissionIcon = R.drawable.permissionx_ic_setting
                        }

                        permission == Manifest.permission.MANAGE_EXTERNAL_STORAGE -> {
                            permissionName = context.getString(R.string.permissionx_manage_external_storage)
                            permissionIcon = permissionGroupInfo?.icon ?: com.sy.module_permission_center_hmy.R.mipmap.module_permission_ic_storage
                        }

                        permission == Manifest.permission.REQUEST_INSTALL_PACKAGES -> {
                            permissionName = context.getString(R.string.permissionx_request_install_packages)
                            permissionIcon = R.drawable.permissionx_ic_install
                        }

                        permission == Manifest.permission.POST_NOTIFICATIONS && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU -> {
                            permissionName = context.getString(R.string.permissionx_post_notification)
                            permissionIcon = R.drawable.permissionx_ic_notification
                        }

                        permission == Manifest.permission.BODY_SENSORS_BACKGROUND -> {
                            permissionName = context.getString(R.string.permissionx_body_sensor_background)
                            permissionIcon = permissionGroupInfo?.icon ?: com.sy.module_permission_center_hmy.R.mipmap.module_permission_ic_storage
                        }

                        else -> {
                            permissionName = permissionGroupInfo?.let { context.getString(it.labelRes) } ?: ""
                            permissionIcon = permissionGroupInfo?.icon ?: 0
                        }
                    }
                    if (permissionDatas.find { it.name == permissionName } != null) {
                        return@forEach
                    }
                    val s = if (fromCollection) {
                        permissionUseStr[permission] ?: permissionStr
                    } else {
                        permissionStr
                    }
                    permissionDatas.add(PermissionData(permissionName, permissionIcon, permissionDescribe, permissionSwitch, s, permissionUseScenario[permission] ?: "", permission))
                }
            }

        }.onSuccess {
            emit(permissionDatas)
        }.onFailure {
            LogUtils.d("getPermissionInfo: ${it.printStackTrace()}")
            emit(permissionDatas)
        }
    }

    private fun getPermissionSwitch(permission: String?, context: Context): Boolean {
        return if (permission == "android.permission.MANAGE_EXTERNAL_STORAGE") {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Environment.isExternalStorageManager()
            } else {
                false
            }
        } else if (permission == "android.permission.REQUEST_INSTALL_PACKAGES") {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.packageManager.canRequestPackageInstalls()
            } else {
                false
            }
        } else if (permission == Manifest.permission.WRITE_SETTINGS) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Settings.System.canWrite(context)
            } else {
                false
            }
        } else if (permission == Manifest.permission.SYSTEM_ALERT_WINDOW) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Settings.canDrawOverlays(context)
            } else {
                false
            }
        } else {
            PermissionUtils.isGranted(permission)
        }
    }

    fun saveUserInfo(context: Context, userInfoStr: String) = launch {
        showLoading()
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues().apply {
                    put(MediaStore.Files.FileColumns.DISPLAY_NAME, "个人信息${System.currentTimeMillis()}.txt")
                    put(MediaStore.Files.FileColumns.MIME_TYPE, MimeTypeMap.getSingleton().getMimeTypeFromExtension("txt"))
                    put(MediaStore.Files.FileColumns.TITLE, context.applicationContext.packageName)
                    put(MediaStore.Files.FileColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)

                    with(context.contentResolver) {
                        insert(MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL), this@apply)?.also {
                            openOutputStream(it)?.write(userInfoStr.toByteArray())
                        }
                    }
                }
            } else {
                val file =
                    File("${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)}/个人信息${System.currentTimeMillis()}.txt")
                file.createNewFile()
                file.outputStream().use {
                    it.write(userInfoStr.toByteArray())
                    it.flush()
                }

                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(file.absolutePath),
                    arrayOf(MimeTypeMap.getSingleton().getMimeTypeFromExtension("txt")),
                    null
                )
            }
        }.onSuccess {
            ToastUtils.showShort("个人信息已保存到${Environment.DIRECTORY_DOWNLOADS}")
            hideLoading()
        }.onFailure {
            hideLoading()
            ToastUtils.showShort("保存个人信息失败")
            LogUtils.d("保存用户信息失败:${it.message} ")
        }
    }
}