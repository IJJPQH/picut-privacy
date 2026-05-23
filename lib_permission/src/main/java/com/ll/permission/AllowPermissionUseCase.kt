package com.ll.permission

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.AppUtils
import com.blankj.utilcode.util.LogUtils
import com.blankj.utilcode.util.ToastUtils
import com.ll.permission.data.CustomResult
import com.ll.permission.data.PermissionCase
import com.ll.permission.data.PermissionCase.PER_CAMERA
import com.ll.permission.data.PermissionCase.permissionParis
import com.ll.permission.data.PermissionParis
import com.ll.permission.data.TimeDataSource
import com.permissionx.guolindev.PermissionX
import kotlinx.coroutines.launch

/**
 * @Author: ll
 * @CreateTime: 2022/12/03 11:07
 */
object AllowPermissionUseCase {
    @JvmStatic
    fun useCamera(
        context: Fragment,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val name = "相机权限"
        val description = "用于实现拍摄照片、录制视频进行创作，需要访问您的相机权限，如若拒绝，将无法使用上述功能。"
        val requestTip = "相机权限：该功能需要相机权限才可以正常运行，用于拍摄照片或录制视频等"
        useCamera(context.requireActivity(), name, description, requestTip, tag, message, allow)
    }

    @JvmStatic
    fun useCamera(
        context: FragmentActivity,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val name = "相机权限"
        val description = "用于实现拍摄照片、录制视频进行创作，需要访问您的相机权限，如若拒绝，将无法使用上述功能。"
        val requestTip = "相机权限：该功能需要相机权限才可以正常运行，用于拍摄照片或录制视频等"
        useCamera(context, name, description, requestTip, tag, message, allow)
    }

    @JvmStatic
    fun useCamera(
        context: FragmentActivity,
        name: String = "相机权限",
        description: String = "用于实现拍摄照片、录制视频进行创作，需要访问您的相机权限，如若拒绝，将无法使用上述功能。",
        requestTip: String = "相机权限：该功能需要相机权限才可以正常运行，用于拍摄照片或录制视频等。",
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        requestWithPreviewDialog(
            context = context,
            paris = PermissionParis(
                name = name,
                description = description,
                res = R.drawable.icon_camera,
                list = listOf(PER_CAMERA),
                requestTip = requestTip,
            ),
            timeLimitTag = tag,
            deniedMessage = message,
            canceledOnTouchOutside = false,
            allow = allow
        )
    }

    @JvmStatic
    fun useGallery(
        context: Fragment,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val name = "相册权限"
        val description = "用于实现照片、视频制作，需要访问您的相册权限，如若拒绝，将无法使用上述功能。"
        val requestTip = "相册权限：该功能需要相册权限才可以正常运行，用于照片、视频制作。"
        useGallery(context.requireActivity(), name, description, requestTip, tag, message, allow)
    }

    @JvmStatic
    fun useGallery(
        context: FragmentActivity,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val name = "相册权限"
        val description = "用于实现照片、视频制作，需要访问您的相册权限，如若拒绝，将无法使用上述功能。"
        val requestTip = "相册权限：该功能需要相册权限才可以正常运行，用于照片、视频制作。"
        useGallery(context, name, description, requestTip, tag, message, allow)
    }

    @JvmStatic
    fun useGallery(
        context: FragmentActivity,
        name: String = "相册权限",
        description: String = "用于实现照片、视频制作，需要访问您的相册权限，如若拒绝，将无法使用上述功能。",
        requestTip: String = "相册权限：该功能需要相册权限才可以正常运行，用于照片、视频制作。",
        timeLimitTag: String = AllowPermissionTag,
        deniedMessage: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val list = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(PermissionCase.PER_READ_IMAGES, PermissionCase.PER_READ_VIDEO)
        } else {
            listOf(PermissionCase.PER_STORAGE_WRITE, PermissionCase.PER_STORAGE_READ)
        }
        requestWithPreviewDialog(
            context = context,
            paris = PermissionParis(
                name = name,
                description = description,
                res = R.drawable.icon_photoalbum,
                list = list,
                requestTip = requestTip,
            ),
            timeLimitTag = timeLimitTag,
            deniedMessage = deniedMessage,
            canceledOnTouchOutside = false,
            allow = allow
        )
    }

    @JvmStatic
    fun useGalleryImages(
        context: FragmentActivity,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val name = "相册权限"
        val description = "用于实现照片制作，需要访问您的相册权限，如若拒绝，将无法使用上述功能。"
        val requestTip = "相册权限：该功能需要相册权限才可以正常运行，用于照片制作。"
        useGalleryImages(context, name, description, requestTip, tag, message, allow)
    }

    @JvmStatic
    fun useGalleryImages(
        context: Fragment,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val name = "相册权限"
        val description = "用于实现照片制作，需要访问您的相册权限，如若拒绝，将无法使用上述功能。"
        val requestTip = "相册权限：该功能需要相册权限才可以正常运行，用于照片制作。"
        useGalleryImages(context.requireActivity(), name, description, requestTip, tag, message, allow)
    }

    @JvmStatic
    fun useGalleryImages(
        context: FragmentActivity,
        name: String = "相册权限",
        description: String = "用于实现照片制作，需要访问您的相册权限，如若拒绝，将无法使用上述功能。",
        requestTip: String = "相册权限：该功能需要相册权限才可以正常运行，用于照片制作。",
        timeLimitTag: String = AllowPermissionTag,
        deniedMessage: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val p = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            PermissionCase.PER_READ_IMAGES
        } else {
            PermissionCase.PER_STORAGE_WRITE
        }
        requestWithPreviewDialog(
            context = context,
            paris = PermissionParis(
                name = name,
                description = description,
                res = R.drawable.icon_photoalbum,
                list = listOf(p),
                requestTip = requestTip,
            ),
            timeLimitTag = timeLimitTag,
            deniedMessage = deniedMessage,
            canceledOnTouchOutside = false,
            allow = allow
        )
    }

    @JvmStatic
    fun useGalleryVideo(
        context: Fragment,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val name = "相册权限"
        val description = "用于实现视频制作，需要访问您的相册权限，如若拒绝，将无法使用上述功能。"
        val requestTip = "相册权限：该功能需要相册权限才可以正常运行，用于视频制作。"
        useGalleryVideo(context.requireActivity(), name, description, requestTip, tag, message, allow)
    }

    @JvmStatic
    fun useGalleryVideo(
        context: FragmentActivity,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val name = "相册权限"
        val description = "用于实现视频制作，需要访问您的相册权限，如若拒绝，将无法使用上述功能。"
        val requestTip = "相册权限：该功能需要相册权限才可以正常运行，用于视频制作。"
        useGalleryVideo(context, name, description, requestTip, tag, message, allow)
    }

    @JvmStatic
    fun useGalleryVideo(
        context: FragmentActivity,
        name: String = "相册权限",
        description: String = "用于实现视频制作，需要访问您的相册权限，如若拒绝，将无法使用上述功能。",
        requestTip: String = "相册权限：该功能需要相册权限才可以正常运行，用于视频制作。",
        timeLimitTag: String = AllowPermissionTag,
        deniedMessage: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val p = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            PermissionCase.PER_READ_VIDEO
        } else {
            PermissionCase.PER_STORAGE_WRITE
        }
        requestWithPreviewDialog(
            context = context,
            paris = PermissionParis(
                name = name,
                description = description,
                res = R.drawable.icon_photoalbum,
                list = listOf(p),
                requestTip = requestTip,
            ),
            timeLimitTag = timeLimitTag,
            deniedMessage = deniedMessage,
            canceledOnTouchOutside = false,
            allow = allow
        )
    }

    @JvmStatic
    fun useStorage(
        context: Fragment,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val name = "存储权限"
        val description = "用于实现文件保存到手机上，需要访问您的存储权限，如若拒绝，将无法使用上述功能。"
        val requestTip = "存储权限：该功能需要存储权限才可以正常运行，用于读取存储空间内的媒体内容，诸如照片，音乐，视频等。"
        useStorage(context.requireActivity(), name, description, requestTip, tag, message, allow)
    }

    @JvmStatic
    fun useStorage(
        context: FragmentActivity,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val name = "存储权限"
        val description = "用于实现文件保存到手机上，需要访问您的存储权限，如若拒绝，将无法使用上述功能。"
        val requestTip = "存储权限：该功能需要存储权限才可以正常运行，用于读取存储空间内的媒体内容，诸如照片，音乐，视频等。"
        useStorage(context, name, description, requestTip, tag, message, allow)
    }

    @JvmStatic
    fun useStorage(
        context: FragmentActivity,
        name: String = "存储权限",
        description: String = "用于实现文件保存到手机上，需要访问您的存储权限，如若拒绝，将无法使用上述功能。",
        requestTip: String = "存储权限：该功能需要存储权限才可以正常运行，用于读取存储空间内的媒体内容，诸如照片，音乐，视频等。",
        timeLimitTag: String = AllowPermissionTag,
        deniedMessage: String = defaultMessage,
        allow: () -> Unit,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            allow.invoke()
            return
        }

        requestWithPreviewDialog(
            context = context,
            paris = PermissionParis(
                name = name,
                description = description,
                res = R.drawable.icon_store,
                list = listOf(PermissionCase.PER_STORAGE_WRITE),
                requestTip = requestTip,
            ),
            timeLimitTag = timeLimitTag,
            deniedMessage = deniedMessage,
            canceledOnTouchOutside = false,
            allow = allow
        )
    }

    @JvmStatic
    fun useLocation(
        context: Fragment,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val name = "定位权限"
        val description = "用于实现当前位置信息，需要访问您的定位权限，如若拒绝，将无法使用上述功能。"
        val requestTip = "定位权限：该功能需要定位权限才可以正常运行，用于获取您当前的位置信息。"
        useLocation(context.requireActivity(), name, description, requestTip, tag, message, allow)
    }

    @JvmStatic
    fun useLocation(
        context: FragmentActivity,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        val name = "定位权限"
        val description = "用于实现当前位置信息，需要访问您的定位权限，如若拒绝，将无法使用上述功能。"
        val requestTip = "定位权限：该功能需要定位权限才可以正常运行，用于获取您当前的位置信息。"
        useLocation(context, name, description, requestTip, tag, message, allow)
    }

    /**
     * 定位权限获取失败时，请检查
     *     <uses-permission
     *         android:name="android.permission.ACCESS_FINE_LOCATION"
     *         tools:node="remove" />
     */
    @JvmStatic
    fun useLocation(
        context: FragmentActivity,
        name: String = "定位权限",
        description: String = "用于实现当前位置信息，需要访问您的定位权限，如若拒绝，将无法使用上述功能。",
        requestTip: String = "定位权限：该功能需要定位权限才可以正常运行，用于获取您当前的位置信息。",
        timeLimitTag: String = AllowPermissionTag,
        deniedMessage: String = defaultMessage,
        allow: () -> Unit,
    ) {
        requestWithPreviewDialog(
            context = context,
            paris = PermissionParis(
                name = name,
                description = description,
                res = R.drawable.icon_orientation,
                list = listOf(PermissionCase.PER_FINE_LOCATION),
                requestTip = requestTip,
            ),
            timeLimitTag = timeLimitTag,
            deniedMessage = deniedMessage,
            canceledOnTouchOutside = false,
            allow = allow
        )
    }

    @JvmStatic
    fun useStorageManager(
        context: FragmentActivity,
        name: String = "外部存储权限",
        description: String = "用于实现文件管理（增、删、改、查），需要访问您的外部存储权限，如若拒绝，将无法使用上述功能。",
        requestTip: String = "外部存储权限：该功能需要外部存储权限才可以正常运行，用于手机文件管理。",
        timeLimitTag: String = AllowPermissionTag,
        deniedMessage: String = defaultMessage,
        allow: () -> Unit,
    ) {
        var p = PermissionCase.PER_EXTERNAL_MANAGE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager()) {
                allow.invoke()
                return
            }
        } else {
            p = PermissionCase.PER_STORAGE_WRITE
            if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                allow.invoke()
                return
            }
        }
        val paris = PermissionParis(
            name = name,
            description = description,
            res = R.drawable.icon_store,
            list = listOf(p),
            requestTip = requestTip,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.lifecycleScope.launch {
                if (checkIsShowApplyPermission(context, timeLimitTag)) {
                    val previewDialog = ManageExternalPreviewDialog(context, paris)
                    val tipMaskDialog = PermissionTipMaskDialog(context, paris)
                    PermissionX.init(context)
                        .permissions(paris.list)
                        .onExplainRequestReason { scope, deniedList ->
                            tipMaskDialog.show()
                            scope.showRequestReasonDialog(previewDialog)
                            previewDialog.setOnDismissListener {
                                tipMaskDialog.dismiss()
                            }
                        }
                        .request { allGranted, grantedList, deniedList ->
                            if (allGranted) {
                                allow.invoke()
                                grantedList.forEach { permissionStr ->
                                    TimeDataSource.updateTime(context, permissionStr)
                                }
                            } else {
                                deniedBlock(context, timeLimitTag, deniedMessage)
                            }
                            tipMaskDialog.dismiss()
                        }
                } else {
                    toPermissionSetting(context, paris.description)
                }
            }
        } else {
            requestWithPreviewDialog(
                context = context,
                paris = paris,
                timeLimitTag = timeLimitTag,
                deniedMessage = deniedMessage,
                canceledOnTouchOutside = false,
                allow = allow
            )
        }
    }

    @JvmStatic
    fun requestWithPreviewDialog(
        context: FragmentActivity,
        paris: PermissionParis,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        requestWithPreviewDialog(context, paris, tag, message, false, allow)
    }

    @JvmStatic
    fun requestWithPreviewDialog(
        context: Fragment,
        paris: PermissionParis,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        requestWithPreviewDialog(context.requireActivity(), paris, tag, message, false, allow)
    }

    @JvmStatic
    fun requestWithPreviewDialog(
        context: FragmentActivity,
        paris: PermissionParis,
        timeLimitTag: String = AllowPermissionTag,
        deniedMessage: String = defaultMessage,
        canceledOnTouchOutside: Boolean = false,
        allow: () -> Unit,
    ) {
        if (checkAllowPermission(context, paris.list)) {
            allow.invoke()
            return
        }

        context.lifecycleScope.launch {
            if (checkIsShowApplyPermission(context, timeLimitTag)) {
                PermissionCase.showPreviewDialog(context, paris, canceledOnTouchOutside) {
                    val tipMaskDialog = PermissionTipMaskDialog(context, paris)
                    if (it) {
                        tipMaskDialog.show()
                        PermissionX.init(context)
                            .permissions(paris.list)
                            .request { allGranted, grantedList, deniedList ->
                                if (allGranted) {
                                    allow.invoke()
                                    grantedList.forEach { permissionStr ->
                                        TimeDataSource.updateTime(context, permissionStr)
                                    }
                                } else {
                                    deniedBlock(context, timeLimitTag, deniedMessage)
                                }
                                tipMaskDialog.dismiss()
                            }
                    } else {
                        deniedBlock(context, timeLimitTag, deniedMessage)
                    }
                }
            } else {
                toPermissionSetting(context, paris.description)
            }
        }
    }

    @JvmStatic
    fun requestSpecialWithPreviewDialog(
        context: FragmentActivity,
        paris: PermissionParis,
        timeLimitTag: String = AllowPermissionTag,
        deniedMessage: String = defaultMessage,
        allow: () -> Unit,
    ) {
        if (checkAllowPermission(context, paris.list)) {
            allow.invoke()
            return
        }

        context.lifecycleScope.launch {
            if (checkIsShowApplyPermission(context, timeLimitTag)) {
                val previewDialog = ManageExternalPreviewDialog(context, paris)
                val tipMaskDialog = PermissionTipMaskDialog(context, paris)
                tipMaskDialog.show()
                PermissionX.init(context)
                    .permissions(paris.list)
                    .onExplainRequestReason { scope, deniedList ->
                        tipMaskDialog.show()
                        scope.showRequestReasonDialog(previewDialog)
                        previewDialog.setOnDismissListener {
                            tipMaskDialog.dismiss()
                        }
                    }
                    .request { allGranted, grantedList, deniedList ->
                        if (allGranted) {
                            allow.invoke()
                            grantedList.forEach { permissionStr ->
                                TimeDataSource.updateTime(context, permissionStr)
                            }
                        } else {
                            deniedBlock(context, timeLimitTag, deniedMessage)
                        }
                        tipMaskDialog.dismiss()
                    }
            } else {
                toPermissionSetting(context, paris.description)
            }
        }
    }

    @JvmStatic
    fun requestCustomWithPreviewDialog(
        context: FragmentActivity,
        paris: PermissionParis,
        timeLimitTag: String = AllowPermissionTag,
        deniedMessage: String = defaultMessage,
        checkPermission: () -> Boolean = { false },
        requestPermission: () -> Unit,
        requestResult: CustomResult,
        allow: () -> Unit,
    ) {
        if (checkPermission()) {
            allow.invoke()
            return
        }
        context.lifecycleScope.launch {
            if (checkIsShowApplyPermission(context, timeLimitTag)) {
                val tipMaskDialog = PermissionTipMaskDialog(context, paris)
                val previewDialog = ManageExternalPreviewDialog(context, paris)
                tipMaskDialog.show()
                previewDialog.show()
                previewDialog.apply {
                    setCancelable(false)
                    setCanceledOnTouchOutside(false)
                    positiveButton.isClickable = true
                    positiveButton.setOnClickListener {
                        dismiss()
                        requestPermission()
                    }
                    negativeButton.setOnClickListener {
                        dismiss()
                    }
                    setOnDismissListener {
                        tipMaskDialog.dismiss()
                    }
                    requestResult.setOnResultListener { allGranted, grantedList, deniedList ->
                        if (allGranted) {
                            allow.invoke()
                            grantedList.forEach { permissionStr ->
                                TimeDataSource.updateTime(context, permissionStr)
                            }
                        } else {
                            deniedBlock(context, timeLimitTag, deniedMessage)
                        }
                        tipMaskDialog.dismiss()
                    }
                }
            } else {
                toPermissionSetting(context, paris.description)
            }
        }
    }

    @JvmStatic
    fun requestWithPreviewDialogMulti(
        context: FragmentActivity,
        paris: List<PermissionParis>,
        timeLimitTag: String = AllowPermissionTag,
        deniedMessage: String = defaultMessage,
        canceledOnTouchOutside: Boolean = false,
        allow: () -> Unit,
    ) {
        if (checkAllowPermission(context, paris.flatMap { it.list })) {
            allow.invoke()
            return
        }
        var i = 0
        var granted: (() -> Unit)? = null
        granted = {
            i++
            if (i < paris.size) {
                requestWithPreviewDialog(context, paris[i], timeLimitTag, deniedMessage, canceledOnTouchOutside, granted!!)
            } else {
                allow.invoke()
            }
        }
        requestWithPreviewDialog(context, paris[i], timeLimitTag, deniedMessage, canceledOnTouchOutside, granted)
    }

    @JvmStatic
    fun requestWithPreviewDialogMulti(
        context: FragmentActivity,
        permissions: List<String>,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        if (checkAllowPermission(context, permissions)) {
            allow.invoke()
            return
        }
        val permissionParisList = permissions.map { getPreviewDialogContent(it) }
        requestWithPreviewDialogMulti(context, permissionParisList, tag, message, false, allow)
    }

    @JvmStatic
    fun requestWithPreviewDialogMulti(
        context: Fragment,
        permissions: List<String>,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        if (checkAllowPermission(context.requireContext(), permissions)) {
            allow.invoke()
            return
        }
        val permissionParisList = permissions.map { getPreviewDialogContent(it) }
        requestWithPreviewDialogMulti(context.requireActivity(), permissionParisList, tag, message, false, allow)
    }

    @JvmStatic
    fun requestWithPreviewDialog(
        context: FragmentActivity,
        permission: String,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        if (checkAllowPermission(context, listOf(permission))) {
            allow.invoke()
            return
        }
        requestWithPreviewDialogMulti(context, listOf(getPreviewDialogContent(permission)), tag, message, false, allow)
    }

    @JvmStatic
    fun requestWithPreviewDialogMulti2(
        context: FragmentActivity,
        paris: List<PermissionParis>,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        requestWithPreviewDialogMulti(context, paris, tag, message, false, allow)
    }

    private fun deniedBlock(context: Context, tag: String, message: String) {
        saveCurrentPermissionApplyTime(context, tag)
        ToastUtils.showLong(message)
        LogUtils.e("权限申请失败，请检查AndroidManifest是否正确声明")
    }

    @JvmStatic
    operator fun invoke(
        context: Fragment,
        permissions: List<String>,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        if (checkAllowPermission(context.requireContext(), permissions)) {
            allow.invoke()
            return
        }
        val permissionParisList = permissions.map { getPreviewDialogContent(it) }
        requestWithPreviewDialogMulti(context.requireActivity(), permissionParisList, tag, message, false, allow)
    }

    @JvmStatic
    operator fun invoke(
        context: FragmentActivity,
        permissions: List<String>,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        if (checkAllowPermission(context, permissions)) {
            allow.invoke()
            return
        }
        val permissionParisList = permissions.map { getPreviewDialogContent(it) }
        requestWithPreviewDialogMulti(context, permissionParisList, tag, message, false, allow)
    }

    @JvmStatic
    operator fun invoke(
        context: Fragment,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        useStorageManager(context = context.requireActivity(), timeLimitTag = tag, deniedMessage = message, allow = allow)
    }

    @JvmStatic
    operator fun invoke(
        context: FragmentActivity,
        tag: String = AllowPermissionTag,
        message: String = defaultMessage,
        allow: () -> Unit,
    ) {
        useStorageManager(context = context, timeLimitTag = tag, deniedMessage = message, allow = allow)
    }

    @JvmStatic
    fun getPreviewDialogContent(permission: String): PermissionParis {
        val target = permissionParis.findLast {
            it.list.contains(permission)
        }
        return target ?: PermissionParis(
            "权限申请", "该功能需要您授予权限才可正常运行", 0,
            listOf(permission)
        )
    }

    /**
     * @description 跳转权限设置
     */
    private fun toPermissionSetting(
        context: Context,
        msg: String,
        toSetting: (() -> Unit)? = null,
    ) {
        val dialog = PermissionAfterDialog(context, msg)
        dialog.show()
        dialog.setConfirmListener {
            toSetting?.invoke() ?: jumpPermissionSetting(context)
        }
    }

    private fun jumpPermissionSetting(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(Uri.fromParts("package", context.packageName, null))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private fun checkAllowPermission(context: Context, list: List<String>) =
        list.all {
            PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(context, it)
        }

    private suspend fun checkIsShowApplyPermission(context: Context, tag: String): Boolean {
        val lastTime = TimeDataSource.getTimeStream(context, tag)
        val currentTime = System.currentTimeMillis()
        val minIntervalTime = if (AppUtils.isAppDebug()) 5 * 1000 else 10 * 60 * 1000
        val isChecked = currentTime - lastTime > minIntervalTime
        LogUtils.d(
            "最后拒绝时间:$lastTime",
            "当前:$currentTime",
            "当前间隔:$minIntervalTime",
            "是否申请权限：$isChecked"
        )
        return isChecked
    }

    private fun saveCurrentPermissionApplyTime(context: Context, tag: String) {
        TimeDataSource.updateTime(context, tag)
    }

    private const val AllowPermissionTag = "AllowPermissionTag"
    private const val defaultMessage = "请先申请必要权限!"
}