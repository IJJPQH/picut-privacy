package com.sy.module_permission_center_hmy.entity

import android.os.Parcelable
import androidx.annotation.DrawableRes
import kotlinx.parcelize.Parcelize

@Parcelize
data class PermissionData(
    val name:String,
    @DrawableRes
    val icon:Int,
    val describe:String,
    val switch:Boolean,
    val permissionStr:String,
    val useScenario: String,
    val permission: String,
) : Parcelable