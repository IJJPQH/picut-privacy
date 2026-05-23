package com.fenghuajueli.module_user.network.model

import kotlinx.serialization.Serializable

/**
 * @Author: sz_ijj
 * @Date: 2024-03-30 15:11
 **/
@Serializable
data class NetworkUserResponse<T>(
    val code: Int,
    val data: T,
    val msg: String
)