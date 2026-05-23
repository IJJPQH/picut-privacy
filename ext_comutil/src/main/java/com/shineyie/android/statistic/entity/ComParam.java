package com.shineyie.android.statistic.entity;

import com.shineyie.android.base.sign.BaseSignParam;

public class ComParam extends BaseSignParam {

    private String access_key;
    private String app_id;
    private String app_version;
    private String device_id;
    //APP 类型 1:IOS 2:安卓
    private int app_type = 2;
    private String system_type = "Android";
    private String system_version;
    private String phone_model;
    private String producer;
    private int market_channel;

    public String getAccess_key() {
        return access_key;
    }

    public void setAccess_key(String access_key) {
        this.access_key = access_key;
    }

    public String getApp_id() {
        return app_id;
    }

    public void setApp_id(String app_id) {
        this.app_id = app_id;
    }

    public String getApp_version() {
        return app_version;
    }

    public void setApp_version(String app_version) {
        this.app_version = app_version;
    }

    public String getDevice_id() {
        return device_id;
    }

    public void setDevice_id(String device_id) {
        this.device_id = device_id;
    }

    public int getApp_type() {
        return app_type;
    }

    public void setApp_type(int app_type) {
        this.app_type = app_type;
    }

    public String getSystem_type() {
        return system_type;
    }

    public void setSystem_type(String system_type) {
        this.system_type = system_type;
    }

    public String getSystem_version() {
        return system_version;
    }

    public void setSystem_version(String system_version) {
        this.system_version = system_version;
    }

    public String getPhone_model() {
        return phone_model;
    }

    public void setPhone_model(String phone_model) {
        this.phone_model = phone_model;
    }

    public String getProducer() {
        return producer;
    }

    public void setProducer(String producer) {
        this.producer = producer;
    }

    public int getMarket_channel() {
        return market_channel;
    }

    public void setMarket_channel(int market_channel) {
        this.market_channel = market_channel;
    }
}
