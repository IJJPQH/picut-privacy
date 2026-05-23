package com.fenghuajueli.module_user.network.model.refund

import kotlinx.serialization.Serializable
import retrofit2.http.Query

/**
 * @Author: sz_ijj
 * @Date: 2024-04-02 11:28
 **/
@Serializable
data class RefundRequest(
    val user_id: Int,
    val app_id: String,
    val refund_reason: String,
    val payment_voucher: List<String>
)