package com.sy.module_permission_center_hmy.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * @Author: sz_ijj
 * @Date: 2023-12-29 15:15
 **/
@Entity
data class ThirdManifestData(
    @PrimaryKey(autoGenerate = false)
    val subject: String,
    val sdk: String,
    val objective: String,
    val authority: String,
    val information: String,
    val link: String,
)