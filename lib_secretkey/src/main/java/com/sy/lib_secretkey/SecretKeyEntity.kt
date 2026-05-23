package com.sy.lib_secretkey

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SecretKeyEntity(
    val code: Int,
    val `data`: Data,
    val msg: String,
    val request_id: String,
) : Parcelable

@Parcelize
data class Data(
    val list: List<SecretKeyBean>,
    val total: Int,
) : Parcelable

@Parcelize
data class SecretKeyBean(
    val desc: String,
    val key: String,
    val type: Int,
    val `val`: String,
) : Parcelable {

    fun newInstance(
        desc: String = this.desc,
        key: String = this.key,
        type: Int = this.type,
        `val`: String = this.`val`,
    ) = SecretKeyBean(desc, key, type, `val`)
}