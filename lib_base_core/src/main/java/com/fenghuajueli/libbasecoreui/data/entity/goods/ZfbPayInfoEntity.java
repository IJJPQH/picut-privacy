package com.fenghuajueli.libbasecoreui.data.entity.goods;

public class ZfbPayInfoEntity {

    private String order_string;
    private String order_no;
    private String goods_name;
    private double goods_price;

    public String getOrder_string() {
        return order_string;
    }

    public void setOrder_string(String order_string) {
        this.order_string = order_string;
    }

    public String getOrder_no() {
        return order_no;
    }

    public void setOrder_no(String order_no) {
        this.order_no = order_no;
    }

    public String getGoods_name() {
        return goods_name;
    }

    public void setGoods_name(String goods_name) {
        this.goods_name = goods_name;
    }

    public double getGoods_price() {
        return goods_price;
    }

    public void setGoods_price(double goods_price) {
        this.goods_price = goods_price;
    }
}
