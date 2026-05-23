package com.fenghuajueli.libbasecoreui.baseswitch.data;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

public class AdConfigEntity implements Parcelable {

    /**
     * YYBAD : 1
     * OPPOAD : 1
     * VIVOAD : 1
     * HUAWEIAD : 1
     * XIAOMIAD : 1
     * bannerId : 945908662
     * openScreenId : 887446988
     * imformationID : 948581263,948584857,948584860,948584864,948584868,948584870,948584874
     * IncentiveVideoId : 945897478
     * DrawImformationID : 948577565
     * fullScreenVideoId : 945897476
     * oldInsertScreenId : 945908659
     * newInsertFullScreenId : 948577576
     * newInsertHalfScreenId : 946804847
     * APPID : 5149458
     */

    private String YYBAD;
    private String OPPOAD;
    private String VIVOAD;
    private String HUAWEIAD;
    private String XIAOMIAD;

    private String bannerId;
    private String openScreenId;
    private String imformationID;
    private String IncentiveVideoId;
    private String DrawImformationID;
    private String fullScreenVideoId;
    private String oldInsertScreenId;
    private String newInsertFullScreenId;
    private String newInsertHalfScreenId;
    private String APPID;

    public AdConfigEntity() {
    }


    protected AdConfigEntity(Parcel in) {
        YYBAD = in.readString();
        OPPOAD = in.readString();
        VIVOAD = in.readString();
        HUAWEIAD = in.readString();
        XIAOMIAD = in.readString();
        bannerId = in.readString();
        openScreenId = in.readString();
        imformationID = in.readString();
        IncentiveVideoId = in.readString();
        DrawImformationID = in.readString();
        fullScreenVideoId = in.readString();
        oldInsertScreenId = in.readString();
        newInsertFullScreenId = in.readString();
        newInsertHalfScreenId = in.readString();
        APPID = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(YYBAD);
        dest.writeString(OPPOAD);
        dest.writeString(VIVOAD);
        dest.writeString(HUAWEIAD);
        dest.writeString(XIAOMIAD);
        dest.writeString(bannerId);
        dest.writeString(openScreenId);
        dest.writeString(imformationID);
        dest.writeString(IncentiveVideoId);
        dest.writeString(DrawImformationID);
        dest.writeString(fullScreenVideoId);
        dest.writeString(oldInsertScreenId);
        dest.writeString(newInsertFullScreenId);
        dest.writeString(newInsertHalfScreenId);
        dest.writeString(APPID);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<AdConfigEntity> CREATOR = new Creator<AdConfigEntity>() {
        @Override
        public AdConfigEntity createFromParcel(Parcel in) {
            return new AdConfigEntity(in);
        }

        @Override
        public AdConfigEntity[] newArray(int size) {
            return new AdConfigEntity[size];
        }
    };

    public int getYYBAD() {
        if (TextUtils.isEmpty(YYBAD)){
            return 0;
        }
        return Integer.parseInt(YYBAD.trim());
    }

    public void setYYBAD(String YYBAD) {
        this.YYBAD = YYBAD;
    }

    public int getOPPOAD() {
        if (TextUtils.isEmpty(OPPOAD)){
            return 0;
        }
        return Integer.parseInt(OPPOAD.trim());
    }

    public void setOPPOAD(String OPPOAD) {
        this.OPPOAD = OPPOAD;
    }

    public int getVIVOAD() {
        if (TextUtils.isEmpty(VIVOAD)){
            return 0;
        }
        return Integer.parseInt(VIVOAD.trim());
    }

    public void setVIVOAD(String VIVOAD) {
        this.VIVOAD = VIVOAD;
    }

    public int getHUAWEIAD() {
        if (TextUtils.isEmpty(HUAWEIAD)){
            return 0;
        }
        return Integer.parseInt(HUAWEIAD.trim());
    }

    public void setHUAWEIAD(String HUAWEIAD) {
        this.HUAWEIAD = HUAWEIAD;
    }

    public int getXIAOMIAD() {
        if (TextUtils.isEmpty(XIAOMIAD)){
            return 0;
        }
        return Integer.parseInt(XIAOMIAD.trim());
    }

    public void setXIAOMIAD(String XIAOMIAD) {
        this.XIAOMIAD = XIAOMIAD;
    }

    public String getBannerId() {
        if (TextUtils.isEmpty(bannerId)||TextUtils.equals("null",bannerId)){
            return "";
        }
        return bannerId.trim();
    }

    public void setBannerId(String bannerId) {
        this.bannerId = bannerId;
    }

    public String getOpenScreenId() {
        if (TextUtils.isEmpty(openScreenId)||TextUtils.equals("null",openScreenId)){
            return "";
        }
        return openScreenId.trim();
    }

    public void setOpenScreenId(String openScreenId) {
        this.openScreenId = openScreenId;
    }

    public String getImformationID() {
        if (TextUtils.isEmpty(imformationID)||TextUtils.equals("null",imformationID)){
            return "";
        }
        return imformationID.trim();
    }

    public void setImformationID(String imformationID) {
        this.imformationID = imformationID;
    }

    public String getIncentiveVideoId() {
        if (TextUtils.isEmpty(IncentiveVideoId)||TextUtils.equals("null",IncentiveVideoId)){
            return "";
        }
        return IncentiveVideoId.trim();
    }

    public void setIncentiveVideoId(String incentiveVideoId) {
        IncentiveVideoId = incentiveVideoId;
    }

    public String getDrawImformationID() {
        if (TextUtils.isEmpty(DrawImformationID)||TextUtils.equals("null",DrawImformationID)){
            return "";
        }
        return DrawImformationID.trim();
    }

    public void setDrawImformationID(String drawImformationID) {
        DrawImformationID = drawImformationID;
    }

    public String getFullScreenVideoId() {
        if (TextUtils.isEmpty(fullScreenVideoId)||TextUtils.equals("null",fullScreenVideoId)){
            return "";
        }
        return fullScreenVideoId.trim();
    }

    public void setFullScreenVideoId(String fullScreenVideoId) {
        this.fullScreenVideoId = fullScreenVideoId;
    }

    public String getOldInsertScreenId() {
        if (TextUtils.isEmpty(oldInsertScreenId)||TextUtils.equals("null",oldInsertScreenId)){
            return "";
        }
        return oldInsertScreenId.trim();
    }

    public void setOldInsertScreenId(String oldInsertScreenId) {
        this.oldInsertScreenId = oldInsertScreenId;
    }

    public String getNewInsertFullScreenId() {
        if (TextUtils.isEmpty(newInsertFullScreenId)||TextUtils.equals("null",newInsertFullScreenId)){
            return "";
        }
        return newInsertFullScreenId.trim();
    }

    public void setNewInsertFullScreenId(String newInsertFullScreenId) {
        this.newInsertFullScreenId = newInsertFullScreenId;
    }

    public String getNewInsertHalfScreenId() {
        if (TextUtils.isEmpty(newInsertHalfScreenId)||TextUtils.equals("null",newInsertHalfScreenId)){
            return "";
        }
        return newInsertHalfScreenId.trim();
    }

    public void setNewInsertHalfScreenId(String newInsertHalfScreenId) {
        this.newInsertHalfScreenId = newInsertHalfScreenId;
    }

    public String getAPPID() {
        if (TextUtils.isEmpty(APPID)||TextUtils.equals("null",APPID)){
            return "";
        }
        return APPID.trim();
    }

    public void setAPPID(String APPID) {
        this.APPID = APPID;
    }

    @Override
    public String toString() {
        return "AdConfigEntity{" +
                "YYBAD=" + YYBAD +
                ", OPPOAD=" + OPPOAD +
                ", VIVOAD=" + VIVOAD +
                ", HUAWEIAD=" + HUAWEIAD +
                ", XIAOMIAD=" + XIAOMIAD +
                ", bannerId='" + bannerId + '\'' +
                ", openScreenId='" + openScreenId + '\'' +
                ", imformationID='" + imformationID + '\'' +
                ", IncentiveVideoId='" + IncentiveVideoId + '\'' +
                ", DrawImformationID='" + DrawImformationID + '\'' +
                ", fullScreenVideoId='" + fullScreenVideoId + '\'' +
                ", oldInsertScreenId='" + oldInsertScreenId + '\'' +
                ", newInsertFullScreenId='" + newInsertFullScreenId + '\'' +
                ", newInsertHalfScreenId='" + newInsertHalfScreenId + '\'' +
                ", APPID='" + APPID + '\'' +
                '}';
    }
}
