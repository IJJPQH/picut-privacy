package com.fenghuajueli.libbasecoreui.baseswitch.data;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

public class PayAndMultiFunEntity implements Parcelable {

    /**
     * YYBPAY : 1
     * OPPOPAY : 1
     * VIVOPAY : 1
     * HUAWEIPAY : 1
     * XIAOMIPAY : 1
     * function1Times : 1
     * function2Times : 1
     * function3Times : 1
     * function4Times : 1
     * function5Times : 1
     */

    private String YYBPAY;
    private String OPPOPAY;
    private String VIVOPAY;
    private String HUAWEIPAY;
    private String XIAOMIPAY;
    private String HONORPAY;
    private String OTHERPAY;
    private String function1Times;
    private String function2Times;
    private String function3Times;
    private String function4Times;
    private String function5Times;

    public PayAndMultiFunEntity() {
    }


    protected PayAndMultiFunEntity(Parcel in) {
        YYBPAY = in.readString();
        OPPOPAY = in.readString();
        VIVOPAY = in.readString();
        HUAWEIPAY = in.readString();
        XIAOMIPAY = in.readString();
        HONORPAY = in.readString();
        OTHERPAY = in.readString();
        function1Times = in.readString();
        function2Times = in.readString();
        function3Times = in.readString();
        function4Times = in.readString();
        function5Times = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(YYBPAY);
        dest.writeString(OPPOPAY);
        dest.writeString(VIVOPAY);
        dest.writeString(HUAWEIPAY);
        dest.writeString(XIAOMIPAY);
        dest.writeString(HONORPAY);
        dest.writeString(OTHERPAY);
        dest.writeString(function1Times);
        dest.writeString(function2Times);
        dest.writeString(function3Times);
        dest.writeString(function4Times);
        dest.writeString(function5Times);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<PayAndMultiFunEntity> CREATOR = new Creator<PayAndMultiFunEntity>() {
        @Override
        public PayAndMultiFunEntity createFromParcel(Parcel in) {
            return new PayAndMultiFunEntity(in);
        }

        @Override
        public PayAndMultiFunEntity[] newArray(int size) {
            return new PayAndMultiFunEntity[size];
        }
    };

    public int getYYBPAY() {
        if (TextUtils.isEmpty(YYBPAY)){
            return 0;
        }
        return Integer.parseInt(YYBPAY.trim());
    }

    public void setYYBPAY(String YYBPAY) {
        this.YYBPAY = YYBPAY;
    }

    public int getOPPOPAY() {
        if (TextUtils.isEmpty(OPPOPAY)){
            return 0;
        }
        return Integer.parseInt(OPPOPAY.trim());
    }

    public void setOPPOPAY(String OPPOPAY) {
        this.OPPOPAY = OPPOPAY;
    }

    public int getVIVOPAY() {
        if (TextUtils.isEmpty(VIVOPAY)){
            return 0;
        }
        return Integer.parseInt(VIVOPAY.trim());
    }

    public void setVIVOPAY(String VIVOPAY) {
        this.VIVOPAY = VIVOPAY;
    }

    public int getHUAWEIPAY() {
        if (TextUtils.isEmpty(HUAWEIPAY)){
            return 0;
        }
        return Integer.parseInt(HUAWEIPAY.trim());
    }

    public void setHUAWEIPAY(String HUAWEIPAY) {
        this.HUAWEIPAY = HUAWEIPAY;
    }

    public int getXIAOMIPAY() {
        if (TextUtils.isEmpty(XIAOMIPAY)){
            return 0;
        }
        return Integer.parseInt(XIAOMIPAY.trim());
    }

    public void setXIAOMIPAY(String XIAOMIPAY) {
        this.XIAOMIPAY = XIAOMIPAY;
    }

    public int getHONORPAY() {
        if (TextUtils.isEmpty(HONORPAY)){
            return 0;
        }
        return Integer.parseInt(HONORPAY.trim());
    }

    public void setHONORPAY(String HONORPAY) {
        this.HONORPAY = HONORPAY;
    }

    public int getOTHERPAY() {
        if (TextUtils.isEmpty(OTHERPAY)){
            return 0;
        }
        return Integer.parseInt(OTHERPAY.trim());
    }

    public void setOTHERPAY(String OTHERPAY) {
        this.OTHERPAY = OTHERPAY;
    }

    public int getFunction1Times() {
        if (TextUtils.isEmpty(function1Times)){
            return 0;
        }
        return Integer.parseInt(function1Times.trim());
    }

    public void setFunction1Times(String function1Times) {
        this.function1Times = function1Times;
    }

    public int getFunction2Times() {
        if (TextUtils.isEmpty(function2Times)){
            return 0;
        }
        return Integer.parseInt(function2Times.trim());
    }

    public void setFunction2Times(String function2Times) {
        this.function2Times = function2Times;
    }

    public int getFunction3Times() {
        if (TextUtils.isEmpty(function3Times)){
            return 0;
        }
        return Integer.parseInt(function3Times.trim());
    }

    public void setFunction3Times(String function3Times) {
        this.function3Times = function3Times;
    }

    public int getFunction4Times() {
        if (TextUtils.isEmpty(function4Times)){
            return 0;
        }
        return Integer.parseInt(function4Times.trim());
    }

    public void setFunction4Times(String function4Times) {
        this.function4Times = function4Times;
    }

    public int getFunction5Times() {
        if (TextUtils.isEmpty(function5Times)){
            return 0;
        }
        return Integer.parseInt(function5Times.trim());
    }

    public void setFunction5Times(String function5Times) {
        this.function5Times = function5Times;
    }

    @Override
    public String toString() {
        return "PayAndMultiFunEntity{" +
                "YYBPAY=" + YYBPAY +
                ", OPPOPAY=" + OPPOPAY +
                ", VIVOPAY=" + VIVOPAY +
                ", HUAWEIPAY=" + HUAWEIPAY +
                ", XIAOMIPAY=" + XIAOMIPAY +
                ", HONORPAY=" + HONORPAY +
                ", OTHERPAY=" + OTHERPAY +
                ", function1Times=" + function1Times +
                ", function2Times=" + function2Times +
                ", function3Times=" + function3Times +
                ", function4Times=" + function4Times +
                ", function5Times=" + function5Times +
                '}';
    }
}
