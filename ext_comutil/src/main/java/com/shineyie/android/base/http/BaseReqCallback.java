package com.shineyie.android.base.http;

public interface BaseReqCallback<T> {

    void onResult(boolean success, T obj);

}
