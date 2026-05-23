package com.fenghuajueli.libbasecoreui.viewmodel.data;

public class ToastData {

    public final static int TIME_SHORT = 1;
    public final static int TIME_LONG = 2;

    //toast显示时长的类型
    private int timeType = TIME_SHORT;

    private String content = "";


    public ToastData(String content) {
        this.content = content;
    }

    public ToastData(int timeType, String content) {
        this.timeType = timeType;
        this.content = content;
    }

    public int getTimeType() {
        return timeType;
    }

    public void setTimeType(int timeType) {
        this.timeType = timeType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
