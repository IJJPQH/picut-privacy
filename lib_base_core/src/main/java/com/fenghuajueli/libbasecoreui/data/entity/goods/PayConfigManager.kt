package com.fenghuajueli.libbasecoreui.data.entity.goods

/**
 * @param payAmount     付费金额 单位为分
 * @param payType       货币类型 按照国际标准组织ISO 4217中规范的3位字母，例如CNY人民币、USD美金等
 * @param orderId       订单号
 * @param payReason     付费原因 例如：购买钻石、办理月卡
 * @param payMethod     付费方式 例如：支付宝、微信、银联等
 */
data class PayConfig(
    var payAmount: Int = 0,
    var payType: String = "CNY",
    var orderId: String = "",
    var payReason: String = "",
    var payMethod: String = ""
)

object PayConfigManager {
    @JvmStatic
    var payConfig = PayConfig()
    var gravityEnginePayListener:((PayConfig?) -> Unit)? = null

    /**
     * 设置付费金额并将元转为分
     */
    @JvmStatic
    fun setConvertPayAmount(pay:Double){
        payConfig.payAmount = (pay * 100).toInt()
    }
    @JvmStatic
    fun onPay(){
        gravityEnginePayListener?.invoke(payConfig)
    }
}