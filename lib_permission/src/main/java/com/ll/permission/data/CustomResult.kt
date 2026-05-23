package com.ll.permission.data

import com.permissionx.guolindev.callback.RequestCallback

class CustomResult {
    var resultCallback: RequestCallback? = null
        private set

    fun setOnResultListener(resultCallback: RequestCallback) {
        this.resultCallback = resultCallback
    }
}