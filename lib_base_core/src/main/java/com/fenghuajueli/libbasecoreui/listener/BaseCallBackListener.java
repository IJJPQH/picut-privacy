package com.fenghuajueli.libbasecoreui.listener;

/**
 * 基础操作结果回调
 *
 * @param <T>
 */
public interface BaseCallBackListener<T> {

    void onSuccess(T data);

    void onFailed(String error);

    /**
     * 显示对话框等
     */
    void onHandlerStart();

}
