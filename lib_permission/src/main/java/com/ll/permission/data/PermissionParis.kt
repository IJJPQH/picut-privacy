package com.ll.permission.data

data class PermissionParis(
    val name: String,
    val description: String,
    val res: Int,
    val list: List<String>,
    val requestTip: String = description,
)
