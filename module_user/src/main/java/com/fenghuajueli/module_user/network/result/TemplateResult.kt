package com.fenghuajueli.module_user.network.result

import com.fenghuajueli.module_user.network.model.template.NetworkTemplate

/**
 * @Author: sz_ijj
 * @Date: 2024-03-21 14:53
 **/
sealed class TemplateResult {
    data class Success(val data: NetworkTemplate) : TemplateResult()
    data class Default(val msg: String = "请求失败,走本地用户系统") : TemplateResult()
}
