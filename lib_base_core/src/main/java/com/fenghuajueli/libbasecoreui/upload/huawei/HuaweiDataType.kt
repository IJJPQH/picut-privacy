package com.fenghuajueli.libbasecoreui.upload.huawei

sealed class HuaweiDataType(val value: Int) {
    data object Activation : HuaweiDataType(1)
    data object Retention : HuaweiDataType(3)
    data object Pay : HuaweiDataType(4)
    data object Register : HuaweiDataType(7)
}