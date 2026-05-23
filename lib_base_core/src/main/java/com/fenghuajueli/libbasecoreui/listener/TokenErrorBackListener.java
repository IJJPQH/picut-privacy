package com.fenghuajueli.libbasecoreui.listener;

/**
 * token错误回调，需要检测token错误回调的接口使用
 *
 * @param <T>
 */
public interface TokenErrorBackListener<T>  extends BaseCallBackListener<T> {

    void tokenError(int code, String error);

}
