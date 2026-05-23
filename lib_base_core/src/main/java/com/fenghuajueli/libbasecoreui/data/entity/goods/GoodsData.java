package com.fenghuajueli.libbasecoreui.data.entity.goods;

import java.util.List;

public class GoodsData {


    /**
     * total : 3
     * list : [{"weight":0,"renew_duration":1000,"goods_price":0.01,"original_price":198,"goods_name":"永久会员","renew_price":0.01,"create_time":"2020-08-18 09:58:07","end_time":"2219-07-01 00:00:00","channel":1,"new_user_duration":1000,"goods_desc":null,"status":1,"vip_type":1,"start_time":"2019-07-01 00:00:00","goods_badge":null,"app_id":"50","goods_img":null,"goods_duration":1000,"id":144},{"weight":0,"renew_duration":365,"goods_price":0.01,"original_price":128,"goods_name":"年度会员","renew_price":0.01,"create_time":"2020-08-18 09:58:24","end_time":"2219-07-01 00:00:00","channel":1,"new_user_duration":365,"goods_desc":null,"status":1,"vip_type":2,"start_time":"2019-07-01 00:00:00","goods_badge":null,"app_id":"50","goods_img":null,"goods_duration":365,"id":145},{"weight":0,"renew_duration":31,"goods_price":0.01,"original_price":68,"goods_name":"月度会员","renew_price":0.01,"create_time":"2020-08-18 09:58:42","end_time":"2219-07-01 00:00:00","channel":1,"new_user_duration":31,"goods_desc":null,"status":1,"vip_type":5,"start_time":"2019-07-01 00:00:00","goods_badge":null,"app_id":"50","goods_img":null,"goods_duration":31,"id":146}]
     */

    private int total;
    private List<GoodsEntity> list;
    private String pay_enabled_app_id;
    private String sqb_xcx_id;

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public List<GoodsEntity> getList() {
        return list;
    }

    public void setList(List<GoodsEntity> list) {
        this.list = list;
    }


    public String getPay_enabled_app_id() {
        return pay_enabled_app_id;
    }

    public void setPay_enabled_app_id(String pay_enabled_app_id) {
        this.pay_enabled_app_id = pay_enabled_app_id;
    }

    public String getSqb_xcx_id() {
        return sqb_xcx_id;
    }

    public void setSqb_xcx_id(String sqb_xcx_id) {
        this.sqb_xcx_id = sqb_xcx_id;
    }
}
