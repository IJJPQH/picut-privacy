package com.fenghuajueli.libbasecoreui.baseswitch

import com.fenghuajueli.libbasecoreui.constants.SwitchKeyConstants
import com.fenghuajueli.libbasecoreui.data.adv4.AdV4Config
import com.fenghuajueli.libbasecoreui.data.adv4.AdV4Type
import com.fenghuajueli.libbasecoreui.data.entity.ad.AdModeConfig
import com.fenghuajueli.libbasecoreui.data.entity.ad.AdTypeConfig
import com.fenghuajueli.libbasecoreui.utils.MmkvUtils

/**
 * @Author: sz_ijj
 * @Date: 2023-07-05 15:38
 **/
object SwitchKeyV4Helper {
    private const val openScreenId = "openScreenId"

    private const val newInsertFullScreenId = "newInsertFullScreenId"

    private const val newInsertHalfScreenId = "newInsertHalfScreenId"

    private const val IncentiveVideoId = "IncentiveVideoId"

    private const val imformationID = "imformationID"

    private const val bannerId = "bannerId"

    @JvmStatic
    val ads = listOf(
        openScreenId, newInsertFullScreenId, newInsertHalfScreenId,
        IncentiveVideoId, imformationID, bannerId
    )

    @JvmStatic
    fun calculateAll() {
        adTypeConfigs.groupBy {
            it.type
        }
            .forEach {
                calculateAdTypeConfigs.add(
                    it.value.fold(AdTypeConfig()) { config, adTypeConfig ->
                        adTypeConfig.apply {
                            type.let { config.type = it }
                            if (appId.isNotBlank()){
                                config.appId = appId
                            }
                            if (openScreenId.isNotBlank()){
                                config.openScreenId = openScreenId
                            }
                            if (newInsertHalfScreenId.isNotBlank()){
                                config.newInsertHalfScreenId = newInsertHalfScreenId
                            }
                            if (newInsertFullScreenId.isNotBlank()){
                                config.newInsertFullScreenId = newInsertFullScreenId
                            }
                            if (bannerId.isNotBlank()){
                                config.bannerId = bannerId
                            }
                            if (imformationID.isNotBlank()){
                                config.imformationID = imformationID
                            }
                            if (incentiveVideoId.isNotBlank()){
                                config.incentiveVideoId = incentiveVideoId
                            }
                        }
                        config
                    }
                )
            }
    }

    @JvmStatic
    fun map(
        adTypeConfig: AdTypeConfig,
        funName: String,
        id: String,
        appId: String,
        type: Int
    ): AdTypeConfig {
        adTypeConfig.appId = appId
        adTypeConfig.type = type

        when (funName) {
            openScreenId -> {
                adTypeConfig.openScreenId = id
                AdV4Config.adOpenScreenIdConfig = id
                AdV4Type.adOpenScreenIdType = type
            }

            newInsertFullScreenId -> {
                adTypeConfig.newInsertFullScreenId = id
                AdV4Config.adNewInsertFullScreenIdConfig = id
                AdV4Type.adNewInsertFullScreenIdType = type
            }

            newInsertHalfScreenId -> {
                adTypeConfig.newInsertHalfScreenId = id
                AdV4Config.adNewInsertHalfScreenIdConfig = id
                AdV4Type.adNewInsertHalfScreenIdType = type
            }

            IncentiveVideoId -> {
                adTypeConfig.incentiveVideoId = id
                AdV4Config.adIncentiveVideoIdConfig = id
                AdV4Type.adIncentiveVideoIdType = type
            }

            imformationID -> {
                adTypeConfig.imformationID = id
                AdV4Config.adImformationIDConfig = id
                AdV4Type.adImformationIDType = type
            }

            bannerId -> {
                adTypeConfig.bannerId = id
                AdV4Config.adBannerIdConfig = id
                AdV4Type.adBannerIdType = type
            }

            else -> {
                throw NullPointerException("未找到对应配置广告id")
            }
        }
        return adTypeConfig
    }

    @JvmStatic
    val adModeConfig = AdModeConfig()

    @JvmStatic
    val adTypeConfigs = mutableListOf<AdTypeConfig>()

    @JvmStatic
    val calculateAdTypeConfigs = mutableListOf<AdTypeConfig>()

    @JvmStatic
    fun saveToponAppkey(appkey: String) {
        MmkvUtils.save(SwitchKeyConstants.KEY_V3_TOPON_APPKEY, appkey)
    }

    @JvmStatic
    fun getLocalToponAppkey(): String {
        return MmkvUtils.get(SwitchKeyConstants.KEY_V3_TOPON_APPKEY, "")
    }

    /**
     * 设置广告开关的值
     *
     * @param status
     */
    @JvmStatic
    fun saveAdSwitch(status: Boolean) {
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_SWITCH_V3, status)
    }

    @JvmStatic
    fun getAdSwitch(): Boolean {
        return MmkvUtils.get(SwitchKeyConstants.KEY_AD_SWITCH_V3, false)
    }
}