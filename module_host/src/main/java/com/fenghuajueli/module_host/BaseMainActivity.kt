package com.fenghuajueli.module_host

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.fenghuajueli.libbasecoreui.BaseApplication

abstract class BaseMainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    protected fun needOpenVip(): Boolean = false
}
