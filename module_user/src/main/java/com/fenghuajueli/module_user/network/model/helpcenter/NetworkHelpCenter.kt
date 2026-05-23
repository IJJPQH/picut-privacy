package com.fenghuajueli.module_user.network.model.helpcenter

import kotlinx.serialization.Serializable

@Serializable
data class NetworkHelpCenter(
    val count: Int = 0,
    val data_list: List<HelpCenterData> = emptyList()
) :java.io.Serializable

@Serializable
data class HelpCenterData(
    val answer: String = "",
    val app_id: Int = 0,
    val create_time: String = "",
    val id: Int = 0,
    val images_url: List<String> = emptyList(),
    val question: String = "",
    val status: Int = 0,
    val type: Int = 0
):java.io.Serializable