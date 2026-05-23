package com.sy.lib_base_ad

enum class TopOnNetworkPlatform(val platformKey: Int, val platformName: String) {
    /**
     * Mintegral 6
     */
    MINTEGRAL_NETWORK(6, "Mintegral"),

    /**
     * 优量汇（腾讯广告） 8
     */
    GDT_NETWORK(8, "优量汇（腾讯广告）"),

    /**
     * 穿山甲 15
     */
    TT_NETWORK(15, "穿山甲"),

    /**
     * 百度 22
     */
    BAIDU_NETWORK(22, "百度"),

    /**
     * 快手 28
     */
    KS_NETWORK(28, "快手"),

    /**
     * Sigmob 29
     */
    SIGMOB_NETWORK(29, "Sigmob"),

    /**
     * 游可赢 51
     */
    KLEVIN_NETWORK(51, "游可赢 Klevin"),

    /**
     * ADX 66
     */
    ADX_NETWORK(66, "TopOn ADX");

    override fun toString(): String {
        return "$platformName:$platformKey"
    }
}