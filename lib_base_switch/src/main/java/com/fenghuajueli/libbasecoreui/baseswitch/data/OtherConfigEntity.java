package com.fenghuajueli.libbasecoreui.baseswitch.data;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

import java.util.List;

public class OtherConfigEntity implements Parcelable {

    /**
     * 强制更新
     *
     * HW : 1
     * YYB : 1
     * OPPO : 1
     * VIVO : 1
     * XIAOMI : 1
     *
     * REMARK : 111 产品备注
     *
     * 功能隐藏
     * HWSwitch : 1
     * YYBSwitch : 1
     * OPPOSwitch : 1
     * VIVOSwitch : 1
     * XIAOMISwitch : 1
     *
     * 自定义参数开关 需要研发自行解析
     * customDataList : test
     */
    private String HW;
    private String YYB;
    private String OPPO;
    private String VIVO;
    private String XIAOMI;
    private String REMARK;
    private String HONOR;
    private String OTHER;

    private String HWSwitch;
    private String YYBSwitch;
    private String OPPOSwitch;
    private String VIVOSwitch;
    private String XIAOMISwitch;
    private String HONORSwitch;
    private String OTHERSwitch;


    private List<CustomDataEntity> customDataList;

    public OtherConfigEntity() {
    }


    protected OtherConfigEntity(Parcel in) {
        HW = in.readString();
        YYB = in.readString();
        OPPO = in.readString();
        VIVO = in.readString();
        XIAOMI = in.readString();
        REMARK = in.readString();
        HONOR = in.readString();
        OTHER = in.readString();
        HWSwitch = in.readString();
        YYBSwitch = in.readString();
        OPPOSwitch = in.readString();
        VIVOSwitch = in.readString();
        XIAOMISwitch = in.readString();
        HONORSwitch = in.readString();
        OTHERSwitch = in.readString();
        customDataList = in.createTypedArrayList(CustomDataEntity.CREATOR);
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(HW);
        dest.writeString(YYB);
        dest.writeString(OPPO);
        dest.writeString(VIVO);
        dest.writeString(XIAOMI);
        dest.writeString(REMARK);
        dest.writeString(HONOR);
        dest.writeString(OTHER);
        dest.writeString(HWSwitch);
        dest.writeString(YYBSwitch);
        dest.writeString(OPPOSwitch);
        dest.writeString(VIVOSwitch);
        dest.writeString(XIAOMISwitch);
        dest.writeString(HONORSwitch);
        dest.writeString(OTHERSwitch);
        dest.writeTypedList(customDataList);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<OtherConfigEntity> CREATOR = new Creator<OtherConfigEntity>() {
        @Override
        public OtherConfigEntity createFromParcel(Parcel in) {
            return new OtherConfigEntity(in);
        }

        @Override
        public OtherConfigEntity[] newArray(int size) {
            return new OtherConfigEntity[size];
        }
    };

    public int getHW() {
        if (TextUtils.isEmpty(HW)){
            return 0;
        }
        return Integer.parseInt(HW.trim());
    }

    public void setHW(String HW) {
        this.HW = HW;
    }

    public int getYYB() {
        if (TextUtils.isEmpty(YYB)){
            return 0;
        }
        return Integer.parseInt(YYB.trim());
    }

    public void setYYB(String YYB) {
        this.YYB = YYB;
    }

    public int getOPPO() {
        if (TextUtils.isEmpty(OPPO)){
            return 0;
        }
        return Integer.parseInt(OPPO.trim());
    }

    public void setOPPO(String OPPO) {
        this.OPPO = OPPO;
    }

    public int getVIVO() {
        if (TextUtils.isEmpty(VIVO)){
            return 0;
        }
        return Integer.parseInt(VIVO.trim());
    }

    public void setVIVO(String VIVO) {
        this.VIVO = VIVO;
    }

    public int getXIAOMI() {
        if (TextUtils.isEmpty(XIAOMI)){
            return 0;
        }
        return Integer.parseInt(XIAOMI.trim());
    }

    public void setXIAOMI(String XIAOMI) {
        this.XIAOMI = XIAOMI;
    }

    public String getREMARK() {
        return REMARK;
    }

    public void setREMARK(String REMARK) {
        this.REMARK = REMARK;
    }

    public int getHONOR() {
        if (TextUtils.isEmpty(HONOR)){
            return 0;
        }
        return Integer.parseInt(HONOR.trim());
    }

    public void setHONOR(String HONOR) {
        this.HONOR = HONOR;
    }

    public int getOTHER() {
        if (TextUtils.isEmpty(OTHER)){
            return 0;
        }
        return Integer.parseInt(OTHER.trim());
    }

    public void setOTHER(String OTHER) {
        this.OTHER = OTHER;
    }

    public int getHWSwitch() {
        if (TextUtils.isEmpty(HWSwitch)){
            return 0;
        }
        return Integer.parseInt(HWSwitch.trim());
    }

    public void setHWSwitch(String HWSwitch) {
        this.HWSwitch = HWSwitch;
    }

    public int getYYBSwitch() {
        if (TextUtils.isEmpty(YYBSwitch)){
            return 0;
        }
        return Integer.parseInt(YYBSwitch.trim());
    }

    public void setYYBSwitch(String YYBSwitch) {
        this.YYBSwitch = YYBSwitch;
    }

    public int getOPPOSwitch() {
        if (TextUtils.isEmpty(OPPOSwitch)){
            return 0;
        }
        return Integer.parseInt(OPPOSwitch.trim());
    }

    public void setOPPOSwitch(String OPPOSwitch) {
        this.OPPOSwitch = OPPOSwitch;
    }

    public int getVIVOSwitch() {
        if (TextUtils.isEmpty(VIVOSwitch)){
            return 0;
        }
        return Integer.parseInt(VIVOSwitch.trim());
    }

    public void setVIVOSwitch(String VIVOSwitch) {
        this.VIVOSwitch = VIVOSwitch;
    }

    public int getXIAOMISwitch() {
        if (TextUtils.isEmpty(XIAOMISwitch)){
            return 0;
        }
        return Integer.parseInt(XIAOMISwitch.trim());
    }

    public void setXIAOMISwitch(String XIAOMISwitch) {
        this.XIAOMISwitch = XIAOMISwitch;
    }

    public int getHONORSwitch() {
        if (TextUtils.isEmpty(HONORSwitch)){
            return 0;
        }
        return Integer.parseInt(HONORSwitch.trim());
    }

    public void setHONORSwitch(String HONORSwitch) {
        this.HONORSwitch = HONORSwitch;
    }

    public int getOTHERSwitch() {
        if (TextUtils.isEmpty(OTHERSwitch)){
            return 0;
        }
        return Integer.parseInt(OTHERSwitch.trim());
    }

    public void setOTHERSwitch(String OTHERSwitch) {
        this.OTHERSwitch = OTHERSwitch;
    }

    public List<CustomDataEntity> getCustomDataList() {
        return customDataList;
    }

    public void setCustomDataList(List<CustomDataEntity> customDataList) {
        this.customDataList = customDataList;
    }
}
