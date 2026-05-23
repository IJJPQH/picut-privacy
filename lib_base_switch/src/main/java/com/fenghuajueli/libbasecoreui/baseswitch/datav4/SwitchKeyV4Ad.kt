package com.fenghuajueli.libbasecoreui.baseswitch.datav4

data class SwitchKeyV4Ad(
    val app_id: String,
    val name: String,
    /**
     * 穿山甲 0
     * GM 1
     * 快手 2
     * gdt 3
     * 极光 4
     * topon 5
     */
    val platform: Int,
    val `val`: String
)