package com.sy.lib_base_ad

data class AdConfig(
    /**
     * 广告AppID
     */
    var adAppId: String = "",

    /**
     * 广告AppKey
     */
    var adAppKey: String = "",

    /**
     * 渠道名
     */
    var channelName: String = "",

    /**
     * 开屏广告位id
     */
    var splashId: String = "",

    /**
     * 插屏广告位id
     */
    var interactionId: String="",

    /**
     * 信息流广告位id
     */
    var informationFlowId: String = "",

    /**
     * banner广告的广告位id
     */
    var bannerId: String = "",

    /**
     * 激励视频的广告位id
     */
    var rewardVideoId: String = "",

    /**
     * 全屏视频的广告位id
     */
    var fullScreenVideoId: String = "",

    /**
     * 广告时间间隔
     * 默认180秒
     */
    var intervalTime: Int = 180,

    /**
     * 开屏广告位id
     */
    var splashTimeOut: Int = 3500,

    /**
     * 广告个性化开关
     */
    var personalizedAdStatus: Boolean = true,

    /**
     * banner宽高
     */
    var bannerDpWidth: Int = -1,

    var bannerDpHeight: Int = -1,
    /**
     * 信息流宽高
     */
    var flowAdDpWidth: Int = -1,

    var flowAdDpHeight: Int = -1,

    /**
     * 开屏广告配置广告源
     */
    var splashConfig: String = "",

    /**
     * 穿山甲控制开启聚合功能
     */
    var csjUseMediation: Boolean = false,
    /**
     * 开屏广告方向
     */
    var splashOrientation: Orientation = Orientation.VERTICAL,
    /**
     * 插屏广告方向
     */
    var interactionOrientation: Orientation = Orientation.VERTICAL,
    /**
     * 插屏广告方向
     */
    var rewardOrientation: Orientation = Orientation.VERTICAL,

    /**
     * 穿山甲聚合开屏兜底配置，由运营导出
     */
    var csjSplashRequestInfo: SplashRequestInfo? = null,

    var wXAppId:String = ""
)

data class SplashRequestInfo(
    val platform: CsjNetworkPlatform,
    //adn开屏广告代码位Id，注意不是聚合广告位Id
    val platformSplashCodeId: String,
    //adn应用id，注意要跟初始化传入的保持一致
    val appId: String,
    //adn没有appKey时，传入空即可
    val appKey: String,
)
data class CsjRewardInfo(
    //User ID
    val userId: String,
    //奖励名称
    val rewardName: String,
    //奖励数量
    val rewardAmount: Int,
    //服务端奖励验证透传参数
    val mediaExtra:Map<CsjNetworkPlatform,String>
)

enum class Orientation(val num:Int){
    VERTICAL(1),
    HORIZONTAL(2)
}


