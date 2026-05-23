package com.fenghuajueli.libbasecoreui.upload.xiaomi

sealed class XmKeyActionType(val name: String, val code: Int, val threshold: Int) {
    /**
     * APP打开频次(单位：次)
     */
    data object AppOpenTime: XmKeyActionType("OPEN_TIME_ACTION", 100, 5)

    /**
     * APP使用时长(单位：秒)
     */
    data object AppTimeUsage: XmKeyActionType("TIME_USAGE_ACTION", 101, 600)

    /**
     * IPU次数(单位：次)
     */
    data object IpuCount: XmKeyActionType("IPU_COUNT", 102, 5)
}
