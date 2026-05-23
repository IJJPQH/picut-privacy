package com.sy.module_permission_center_hmy.collectlist

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
sealed class CollectionType : Parcelable {
    data object UserInfo : CollectionType()
    data object UsedPermissionInfo : CollectionType()
    data object DeviceInfo : CollectionType()
}