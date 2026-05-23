package com.fenghuajueli.lib_pictureselect.interfaces;

public interface OnRatioResultListener<T> extends OnSelectResultListener<T> {

    void onRatioResult(int ratio, T data);

}
