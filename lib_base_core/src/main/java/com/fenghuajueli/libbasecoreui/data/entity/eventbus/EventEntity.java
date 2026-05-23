package com.fenghuajueli.libbasecoreui.data.entity.eventbus;

public class EventEntity {

    private int code;
    private Object data;
    private Object tag;

    public EventEntity(int code) {
        this.code = code;
    }

    public EventEntity(int code, Object data) {
        this.code = code;
        this.data = data;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public Object getTag() {
        return tag;
    }

    public void setTag(Object tag) {
        this.tag = tag;
    }
}
