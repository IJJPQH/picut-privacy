package com.shineyie.android.base;

public class ServerResult {

    /**状态码*/
    private int code;

    /**返回数据对象*/
    private Object data;

    /**消息*/
    private String msg;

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

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
