package com.sy.module_ad_switch_manager.constants

/**
 * 存储一些常量 比如用于sharedPreferences，mmkv。本框架主要采用mmkv来存储一些变量到本地，抛弃安卓自带的sharedPreferences
 */
@Deprecated("这些常量是广告V2模式使用")
object KVConstants {
    /**
     * 首页广告
     *
     * 已经使用的计数
     */
    var ALREADY_USE_COUNT_FIRSTLOADAD = "ALREADY_USE_COUNT_FIRSTLOADAD"

    /**
     * 通用配置广告
     *
     * 已经使用的计数
     */
    var ALREADY_USE_COUNT_COMMONAD = "ALREADY_USE_COUNT_COMMONAD"

    /**
     * tabAll广告
     *
     * 已经使用的计数
     */
    var ALREADY_USE_COUNT_TABALL = "ALREADY_USE_COUNT_TABALL"

    /**
     * tab广告
     *
     * 已经使用的计数
     */
    var ALREADY_USE_COUNT_TAB = "ALREADY_USE_COUNT_TAB"


    /**
     * banner广告
     *
     * 已经使用的计数
     */
    var ALREADY_USE_COUNT_BANNER = "ALREADY_USE_COUNT_BANNER"

    /**
     * 信息流广告
     *
     * 已经使用的计数
     */
    var ALREADY_USE_COUNT_FLOW = "ALREADY_USE_COUNT_FLOW"
}