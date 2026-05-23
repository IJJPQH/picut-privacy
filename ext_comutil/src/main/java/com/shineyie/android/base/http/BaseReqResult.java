package com.shineyie.android.base.http;

public class BaseReqResult<T> {

    private int statusCode;
    private T serverResult;

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public T getServerResult() {
        return serverResult;
    }

    public void setServerResult(T serverResult) {
        this.serverResult = serverResult;
    }
}
