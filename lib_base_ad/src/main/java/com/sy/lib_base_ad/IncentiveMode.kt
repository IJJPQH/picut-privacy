package com.sy.lib_base_ad

data class IncentiveMode(
    //激励模式开关
    val incentiveModeSwitch: Boolean = false,
    //激励模式类型
    val incentiveModeType: IncentiveModeType = IncentiveModeType.NO_INCENTIVE,
    //激励模式免费次数
    val incentiveFreeTimes: Int = 0,
    //首次点击开关
    val incentiveStartSwitch:Boolean = false
)

enum class IncentiveModeType(val code: Int,val desc: String) {
    //有付费有激励
    INCENTIVE_PAY(1,"有付费有激励"),

    //无付费有激励
    INCENTIVE_NO_PAY(2,"无付费有激励"),

    //无激励模式
    NO_INCENTIVE(3,"无激励模式"),
}