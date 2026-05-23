package com.fenghuajueli.module_user.network.model

import kotlinx.serialization.Serializable

/**
 * @Author: sz_ijj
 * @Date: 2024-03-20 17:02
 **/
@Serializable
data class NetworkBackgroundResponse<T>(
    val request_id: String,
    val code: Int,
    val msg: String,
    val data: T,
)

@Serializable
data class BlankBackgroundResponse(
    val request_id: String,
    val code: Int,
    val msg: String,
)
