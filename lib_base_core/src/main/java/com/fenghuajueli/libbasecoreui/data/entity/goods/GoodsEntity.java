package com.fenghuajueli.libbasecoreui.data.entity.goods;

public class GoodsEntity {

    private int weight;
    private int renew_duration;
    private double goods_price;
    private double original_price;
    private String goods_name;
    private String goods_times;
    private double renew_price;
    private String create_time;
    private String end_time;
    private int channel;
    private int new_user_duration;
    private String goods_desc;
    private int status;
    private int vip_type;
    private String start_time;
    private String goods_badge;
    private String app_id;
    private String goods_img;
    private int goods_duration;
    private int id;
    private int sub_type;
    //调价计划 id
    private int adjust_plan_id;
    private int points;

    private int is_hidden;

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public int getRenew_duration() {
        return renew_duration;
    }

    public void setRenew_duration(int renew_duration) {
        this.renew_duration = renew_duration;
    }

    public double getGoods_price() {
        return goods_price;
    }

    public void setGoods_price(double goods_price) {
        this.goods_price = goods_price;
    }

    public double getOriginal_price() {
        return original_price;
    }

    public void setOriginal_price(double original_price) {
        this.original_price = original_price;
    }

    public String getGoods_name() {
        return goods_name;
    }

    public void setGoods_name(String goods_name) {
        this.goods_name = goods_name;
    }

    public String getGoods_times() {
        return goods_times;
    }

    public void setGoods_times(String goods_times) {
        this.goods_times = goods_times;
    }

    public double getRenew_price() {
        return renew_price;
    }

    public void setRenew_price(double renew_price) {
        this.renew_price = renew_price;
    }

    public String getCreate_time() {
        return create_time;
    }

    public void setCreate_time(String create_time) {
        this.create_time = create_time;
    }

    public String getEnd_time() {
        return end_time;
    }

    public void setEnd_time(String end_time) {
        this.end_time = end_time;
    }

    public int getChannel() {
        return channel;
    }

    public void setChannel(int channel) {
        this.channel = channel;
    }

    public int getNew_user_duration() {
        return new_user_duration;
    }

    public void setNew_user_duration(int new_user_duration) {
        this.new_user_duration = new_user_duration;
    }

    public String getGoods_desc() {
        return goods_desc;
    }

    public void setGoods_desc(String goods_desc) {
        this.goods_desc = goods_desc;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getVip_type() {
        return vip_type;
    }

    public void setVip_type(int vip_type) {
        this.vip_type = vip_type;
    }

    public String getStart_time() {
        return start_time;
    }

    public void setStart_time(String start_time) {
        this.start_time = start_time;
    }

    public String getGoods_badge() {
        return goods_badge;
    }

    public void setGoods_badge(String goods_badge) {
        this.goods_badge = goods_badge;
    }

    public String getApp_id() {
        return app_id;
    }

    public void setApp_id(String app_id) {
        this.app_id = app_id;
    }

    public String getGoods_img() {
        return goods_img;
    }

    public void setGoods_img(String goods_img) {
        this.goods_img = goods_img;
    }

    public int getGoods_duration() {
        return goods_duration;
    }

    public void setGoods_duration(int goods_duration) {
        this.goods_duration = goods_duration;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSub_type() {
        return sub_type;
    }

    public void setSub_type(int sub_type) {
        this.sub_type = sub_type;
    }

    public int getIs_hidden() {
        return is_hidden;
    }

    public void setIs_hidden(int is_hidden) {
        this.is_hidden = is_hidden;
    }

    public int getAdjust_plan_id() {
        return adjust_plan_id;
    }

    public void setAdjust_plan_id(int adjust_plan_id) {
        this.adjust_plan_id = adjust_plan_id;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    @Override
    public String toString() {
        return "GoodsEntity{" +
                "adjust_plan_id=" + adjust_plan_id +
                ", points=" + points +
                ", weight=" + weight +
                ", renew_duration=" + renew_duration +
                ", goods_price=" + goods_price +
                ", original_price=" + original_price +
                ", goods_name='" + goods_name + '\'' +
                ", goods_times='" + goods_times + '\'' +
                ", renew_price=" + renew_price +
                ", create_time='" + create_time + '\'' +
                ", end_time='" + end_time + '\'' +
                ", channel=" + channel +
                ", new_user_duration=" + new_user_duration +
                ", goods_desc='" + goods_desc + '\'' +
                ", status=" + status +
                ", vip_type=" + vip_type +
                ", start_time='" + start_time + '\'' +
                ", goods_badge='" + goods_badge + '\'' +
                ", app_id='" + app_id + '\'' +
                ", goods_img='" + goods_img + '\'' +
                ", goods_duration=" + goods_duration +
                ", id=" + id +
                ", sub_type=" + sub_type +
                ", is_hidden=" + is_hidden +
                '}';
    }
}
