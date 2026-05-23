package com.fenghuajueli.libbasecoreui.data.entity.ad;

import android.text.TextUtils;

import com.google.gson.annotations.SerializedName;

/**
 * Create by linyue
 * Time:2023/2/15 20:50
 */
public class AdTypeConfig {
    private int  type;
    private String appId;
    private String openScreenId;//开屏
    private String newInsertHalfScreenId;//插屏-半屏
    private String newInsertFullScreenId;//插屏-全屏
    private String bannerId;
    private String imformationID;//信息流
    private String IncentiveVideoId;//激励

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getAppId() {
        if (TextUtils.isEmpty(appId) || TextUtils.equals("null", appId)) {
            return "";
        }
        return appId.trim();
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getBannerId() {
        if (TextUtils.isEmpty(bannerId) || TextUtils.equals("null", bannerId)) {
            return "";
        }
        return bannerId.trim();
    }

    public void setBannerId(String bannerId) {
        this.bannerId = bannerId;
    }

    public String getOpenScreenId() {
        if (TextUtils.isEmpty(openScreenId) || TextUtils.equals("null", openScreenId)) {
            return "";
        }
        return openScreenId;
    }

    public void setOpenScreenId(String openScreenId) {
        this.openScreenId = openScreenId;
    }

    public String getImformationID() {
        if (TextUtils.isEmpty(imformationID) || TextUtils.equals("null", imformationID)) {
            return "";
        }
        return imformationID.trim();
    }

    public void setImformationID(String imformationID) {
        this.imformationID = imformationID;
    }

    public String getIncentiveVideoId() {
        if (TextUtils.isEmpty(IncentiveVideoId) || TextUtils.equals("null", IncentiveVideoId)) {
            return "";
        }
        return IncentiveVideoId.trim();
    }

    public void setIncentiveVideoId(String IncentiveVideoId) {
        this.IncentiveVideoId = IncentiveVideoId;
    }

    public String getNewInsertFullScreenId() {
        if (TextUtils.isEmpty(newInsertFullScreenId) || TextUtils.equals("null", newInsertFullScreenId)) {
            return "";
        }
        return newInsertFullScreenId.trim();
    }

    public void setNewInsertFullScreenId(String newInsertFullScreenId) {
        this.newInsertFullScreenId = newInsertFullScreenId;
    }

    public String getNewInsertHalfScreenId() {
        if (TextUtils.isEmpty(newInsertHalfScreenId) || TextUtils.equals("null", newInsertHalfScreenId)) {
            return "";
        }
        return newInsertHalfScreenId;
    }

    public void setNewInsertHalfScreenId(String newInsertHalfScreenId) {
        this.newInsertHalfScreenId = newInsertHalfScreenId;
    }

    @Override
    public String toString() {
        return "AdTypeConfig{" +
                "type=" + type +
                ", appId='" + appId + '\'' +
                ", openScreenId='" + openScreenId + '\'' +
                ", newInsertHalfScreenId='" + newInsertHalfScreenId + '\'' +
                ", bannerId='" + bannerId + '\'' +
                ", informationID='" + imformationID + '\'' +
                ", IncentiveVideoId='" + IncentiveVideoId + '\'' +
                ", newInsertFullScreenId='" + newInsertFullScreenId + '\'' +
                '}';
    }
}
