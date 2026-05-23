package com.fenghuajueli.libbasecoreui.data.entity.goods;

public class WxMiniPayResult {


    public static final int PAY_SUCCESS = 200;
    public static final int PAY_FAIL = 119;


    private int code;
    private String order_no;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getOrder_no() {
        return order_no;
    }

    public void setOrder_no(String order_no) {
        this.order_no = order_no;
    }
}
