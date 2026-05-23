package com.sy.lib_base_ad

interface IAdListener {
    /**
     * 广告展示
     */
    @Deprecated("新的onAdShow增加了广告返回参数")
    fun onAdShow(){}

    fun onAdShow(gravityEngineAdConfig: GravityEngineAdConfig? = null){}

    /**
     * 广告关闭
     */
    fun onAdClose(){}

    fun onSkippedVideo(){}

    fun onAdVideoBarClick(){}

    fun onVideoComplete(){}

    fun onVideoError(){}
    /**
     * 广告加载失败
     */
    @Deprecated("")
    fun onAdLoadError(errorMessage: String? = null){}

    fun onAdLoadError(errorCode: AdErrorEnum, errorMessage: String? = null){}
}