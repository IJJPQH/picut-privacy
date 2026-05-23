package com.fenghuajueli.libbasecoreui.upload

import android.content.Context
import com.umeng.commonsdk.UMConfigure
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

object UmOaidUtil {

    var oaid: String? = ""
        internal set

    fun getOaidCallback(context: Context) = callbackFlow<String> {
        if (oaid.isNullOrBlank()) {
            UMConfigure.getOaid(context) {
                oaid = it ?: ""
                trySend(oaid?:"")
                channel.close()
            }
        } else {
            trySend(oaid?:"")
            channel.close()
        }
        awaitClose { }
    }
}