package com.sy.lib_base_ad

enum class CsjNetworkPlatform(val platformName: String) {
    /**
     * 穿山甲
     */
    ADN_PANGLE("pangle"),

    /**
     * 优量汇（腾讯广告）
     */
    ADN_GDT("gdt"),

    /**
     * Mintegral
     */
    ADN_MINTEGRAL("mintegral"),

    /**
     * 百度
     */
    ADN_BAIDU("baidu"),

    /**
     * 快手 28
     */
    ADN_KS("ks"),

    /**
     * Sigmob
     */
    ADN_SIGMOB("sigmob"),

    /**
     * 这个值用作激励视频额外参数的key
     */
    KEY_GROMORE_EXTRA("gromoreExtra")
}