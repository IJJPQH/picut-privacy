package com.sy.module_ad_switch_manager.listener

/**
 * Create by linyue
 * Time:2023/2/16 20:35
 * “选择看广告或买会员”弹窗会回调
 */
interface IPayEventCallback {

    fun onGotoBuyVip()

    fun onCloseDialog()

    fun onNormalExecute()
}