package com.fenghuajueli.libbasecoreui.viewmodel.data;

/**
 * 处理一些其他情况的状态
 */
public class OtherCodeData {

    public static final int PAY_SUCCESS = 2;
    public static final int UPDATE_USER_INFO = 3;

    private int code = -1;

    public OtherCodeData(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int status) {
        this.code = status;
    }
}
