package com.sy.lib_base_ad

/**
 * 上报广告观看事件 参数如下
 * @param adUnionType   广告聚合平台类型  （取值为：topon、gromore、admore、self，分别对应Topon、Gromore、Admore、自建聚合）
 * @param adPlacementId 广告瀑布流ID（广告位ID）
 * @param adSourceId    广告源ID（代码位ID）
 * @param adType        广告类型 （取值为：reward、banner、 native 、interstitial、 splash ，分别对应激励视频广告、横幅广告、信息流广告、插屏广告、开屏广告）
 * @param adnType       广告平台类型（取值为：csj、gdt、ks、 mint 、baidu、other，分别对应为穿山甲、优量汇、快手联盟、Mintegral、百度联盟、其他平台）
 * @param ecpm          预估ECPM价格（千次展示收入（单位元））
 */
data class GravityEngineAdConfig(
    val adUnionType:String = "",
    val adPlacementId:String = "",
    val adSourceId:String = "",
    val adType:String = "",
    val adnType:String = "",
    val ecpm:Float = 0f,
)

/**
 * 引力引擎广告类型
 * @param name 中文名称
 * @param type 类型
 */
sealed class AdType(val name: String, val type: String) {
    data object Reward : AdType("激励视频广告","reward")
    data object Banner : AdType("横幅广告","banner")
    data object Native : AdType("信息流广告","native")
    data object Interstitial : AdType("插屏广告","interstitial")
    data object Splash  : AdType("开屏广告","splash")
}
