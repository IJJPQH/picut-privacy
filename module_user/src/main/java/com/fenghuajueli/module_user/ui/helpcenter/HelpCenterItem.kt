package com.fenghuajueli.module_user.ui.helpcenter

import com.fenghuajueli.module_user.R

/**
 * @Author: sz_ijj
 * @Date: 2024-03-30 14:17
 **/
data class HelpCenterItem(
    val icon: Int,
    val title:String,
    val desc:String,
){
    companion object {
        val data = listOf(
            HelpCenterItem(R.mipmap.module_user_icon_gnyc,"功能异常","功能闪退，内容报错，功能缺少"),
            HelpCenterItem(R.mipmap.module_user_icon_hywt,"会员问题","会员不显示，取消订阅，退款申请"),
            HelpCenterItem(R.mipmap.module_user_icon_ggwt,"广告问题","广告无法关闭，广告太多，广告扣费"),
            HelpCenterItem(R.mipmap.module_user_syjc,"使用教程","对功能使用有疑问"),
        )
        val problemGuidanceData = listOf(
            HelpCenterItem(R.drawable.module_user_icon_memberrefund,"会员退款","针对VIP开通会员的退款申请渠道"),
            HelpCenterItem(R.drawable.module_user_icon_advertising,"广告退款","针对广告页面扣费的退款指南"),
            HelpCenterItem(R.drawable.module_user_icon_qa,"常见问题","关于APP功能使用的常见问题说明"),
            HelpCenterItem(R.drawable.module_user_icon_customerservice,"人工客服","工作日9:00-18:00（非工作时间请留言）"),
        )
    }
}
