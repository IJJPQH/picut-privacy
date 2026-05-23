package com.fenghuajueli.libbasecoreui.baseswitch;

import com.fenghuajueli.libbasecoreui.constants.SwitchKeyConstants;
import com.fenghuajueli.libbasecoreui.data.entity.ad.AdModeConfig;
import com.fenghuajueli.libbasecoreui.data.entity.ad.AdTypeConfig;
import com.fenghuajueli.libbasecoreui.utils.MmkvUtils;

/**
 * Create by linyue
 * Time:2023/2/21 15:35
 */
public class SwitchKeyV3Helper {

    public static AdTypeConfig adTypeConfig = null;
    public static AdModeConfig adModeConfig = null;


    public static AdModeConfig getV3ModeConfig(){
        return adModeConfig;
    }

    public static int getAdType(){
        if (adTypeConfig != null) {
            return adTypeConfig.getType();
        }
        return 0;
    }

    /**
     * 设置默认开关值
     */
    public static void initDefaultSwitchKey() {
        saveAdSwitch(false);
        saveAdAppIdV3("");
        saveSplashIdV3("");
        saveBannerIdV3("");
        saveInsertHalfIdV3("");
        saveInsertFullIdV3("");
        saveRewardIdV3("");
        savInfoFlowIdV3("");
    }


    public static void saveAdAppIdV3(String splashId){
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_APP_ID_V3,splashId);
    }

    public static void saveSplashIdV3(String splashId){
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_SPLASH_ID_V3,splashId);
    }
    public static void saveBannerIdV3(String bannerId){
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_BANNER_ID_V3,bannerId);
    }
    public static void saveInsertHalfIdV3(String insertHalfId){
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_INSERT_HALF_ID_V3,insertHalfId);
    }
    public static void saveInsertFullIdV3(String insertFullId){
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_INSERT_FULL_ID_V3,insertFullId);
    }
    public static void saveRewardIdV3(String rewardId){
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_REWARD_VIDEO_ID_V3,rewardId);
    }
    public static void savInfoFlowIdV3(String infoFlowId){
        MmkvUtils.save(SwitchKeyConstants.KEY_AD_FLOW_ID_V3,infoFlowId);
    }


    public static String getAdAppIdV3() {
        if (null != adTypeConfig) {
            return adTypeConfig.getAppId();
        }
        return MmkvUtils.get(SwitchKeyConstants.KEY_AD_APP_ID_V3, "");
    }

    public static String getSplashIdV3() {
        if (null != adTypeConfig) {
            return adTypeConfig.getOpenScreenId();
        }
        return MmkvUtils.get(SwitchKeyConstants.KEY_AD_SPLASH_ID_V3, "");
    }

    public static String getBannerIdV3() {
        if (null != adTypeConfig) {
            return adTypeConfig.getBannerId();
        }
        return MmkvUtils.get(SwitchKeyConstants.KEY_AD_BANNER_ID_V3, "");
    }

    public static String getInsertFullIdV3() {
        if (null != adTypeConfig) {
            return adTypeConfig.getNewInsertFullScreenId();
        }

        return MmkvUtils.get(SwitchKeyConstants.KEY_AD_INSERT_FULL_ID_V3, "");
    }
    public static String getInsertHalfIdV3() {
        if (null != adTypeConfig) {
            return adTypeConfig.getNewInsertHalfScreenId();
        }

        return MmkvUtils.get(SwitchKeyConstants.KEY_AD_INSERT_HALF_ID_V3, "");
    }

    public static String getFullScreenVideoIdV3() {
        if (null != adTypeConfig) {
            return adTypeConfig.getNewInsertFullScreenId();
        }
        return MmkvUtils.get(SwitchKeyConstants.KEY_AD_INSERT_FULL_ID_V3,"");
    }
    public static String getRewardIdV3() {
        if (null != adTypeConfig) {
            return adTypeConfig.getIncentiveVideoId();
        }
        return MmkvUtils.get(SwitchKeyConstants.KEY_AD_REWARD_VIDEO_ID_V3,"");
    }
    public static String getInfoFlowIdV3() {
        if (null != adTypeConfig) {
            return adTypeConfig.getImformationID();
        }
        return MmkvUtils.get(SwitchKeyConstants.KEY_AD_FLOW_ID_V3,"");
    }

    public static void saveToponAppkey(String appkey){
        SwitchKeyV4Helper.saveToponAppkey(appkey);
    }

    public static String getLocalToponAppkey(){
        return SwitchKeyV4Helper.getLocalToponAppkey();
    }

    /**
     * 设置广告开关的值
     *
     * @param status
     */
    public static void saveAdSwitch(boolean status) {
        SwitchKeyV4Helper.saveAdSwitch(status);
    }
    public static boolean getAdSwitch(){
        return SwitchKeyV4Helper.getAdSwitch();
    }
}
