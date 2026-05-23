package com.fenghuajueli.libbasecoreui.viewmodel.data;

public class LoadingData {

    public static final int LOADING_START = 1001;
    public static final int LOADING_STOP = 1002;

    private int status = LOADING_STOP;

    private String loadingTips = "请等待...";

    public LoadingData(int status) {
        this.status = status;
    }

    public LoadingData(int status, String loadingTips, boolean isShowTips) {
        this.status = status;
        this.loadingTips = loadingTips;
        this.isShowTips = isShowTips;
    }

    /**
     * 是否显示文案
     */
    private boolean isShowTips = true;


    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getLoadingTips() {
        return loadingTips;
    }

    public void setLoadingTips(String loadingTips) {
        this.loadingTips = loadingTips;
    }

    public boolean isShowTips() {
        return isShowTips;
    }

    public void setShowTips(boolean showTips) {
        isShowTips = showTips;
    }

}
