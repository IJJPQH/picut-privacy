package com.fenghuajueli.libbasecoreui.data.entity.user;

public class ThirdLoginInfoEntity {

    private String third_token;
    private int user_id;
    private String app_id;
    private int third_type;
    private String third_id;

    public String getThird_token() {
        return third_token;
    }

    public void setThird_token(String third_token) {
        this.third_token = third_token;
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public String getApp_id() {
        return app_id;
    }

    public void setApp_id(String app_id) {
        this.app_id = app_id;
    }

    public int getThird_type() {
        return third_type;
    }

    public void setThird_type(int third_type) {
        this.third_type = third_type;
    }

    public String getThird_id() {
        return third_id;
    }

    public void setThird_id(String third_id) {
        this.third_id = third_id;
    }
}
