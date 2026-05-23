package com.fenghuajueli.lib_pictureselect.constants

import androidx.fragment.app.FragmentActivity
import com.fenghuajueli.lib_pictureselect.config.PhotoConfig
import com.ll.permission.AllowPermissionUseCase

internal fun requestPermission(activity: FragmentActivity, allow: () -> Unit = {}) {
    when (PhotoConfig.getInstance().mode) {

        PhotoConfig.Mode.PHOTO -> AllowPermissionUseCase.useGalleryImages(context = activity, allow = allow)

        PhotoConfig.Mode.VIDEO -> AllowPermissionUseCase.useGalleryVideo(context = activity, allow = allow)

        else -> AllowPermissionUseCase.useGallery(context = activity, allow = allow)
    }
}