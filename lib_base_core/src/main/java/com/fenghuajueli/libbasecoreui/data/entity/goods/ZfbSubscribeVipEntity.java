package com.fenghuajueli.libbasecoreui.data.entity.goods;

/**
 * 支付宝订阅接口返回数据实体
 */
public class ZfbSubscribeVipEntity {

    private String order_no;
    private String user_id;
    private String channel;
    private int vip_type;
    private int good_id;
    private String goods_name;
    private double goods_price;
    private double price;
    private String desc;
    private double money;
    private String app_id;
    private String app_version;
    private long duration;
    private String sub_notify_url;
    private String page_url;
    private String order_string;

    public String getOrder_no() {
        return order_no;
    }

    public void setOrder_no(String order_no) {
        this.order_no = order_no;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public int getVip_type() {
        return vip_type;
    }

    public void setVip_type(int vip_type) {
        this.vip_type = vip_type;
    }

    public int getGood_id() {
        return good_id;
    }

    public void setGood_id(int good_id) {
        this.good_id = good_id;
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public double getMoney() {
        return money;
    }

    public void setMoney(double money) {
        this.money = money;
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

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public String getSub_notify_url() {
        return sub_notify_url;
    }

    public void setSub_notify_url(String sub_notify_url) {
        this.sub_notify_url = sub_notify_url;
    }

    public String getPage_url() {
        return page_url;
    }

    public void setPage_url(String page_url) {
        this.page_url = page_url;
    }

    public String getOrder_string() {
        return order_string;
    }

    public void setOrder_string(String order_string) {
        this.order_string = order_string;
    }
}
