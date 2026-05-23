package com.fenghuajueli.libbasecoreui.baseswitch.datav4

data class SwitchKeyV4Mode(
    val type: Int? = null,
    val banner: SwitchKeyV4Controller,
    val excitation: SwitchKeyV4Controller,
    val information: SwitchKeyV4Controller,
    val insert_screen_full: SwitchKeyV4Controller,
    val insert_screen_half: SwitchKeyV4Controller,
    val open_screen: SwitchKeyV4Controller,
    val click_model_function1: ClickModelFunction,
    val click_model_function2: ClickModelFunction,
    val click_model_function3: ClickModelFunction,
    val click_model_function4: ClickModelFunction,
    val click_model_function5: ClickModelFunction,
    val pay_model: SwitchKeyV4PayModel,
)