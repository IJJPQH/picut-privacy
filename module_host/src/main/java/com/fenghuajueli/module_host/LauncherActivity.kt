package com.fenghuajueli.module_host

import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.fenghuajueli.module_route.CommonRoute

@Route(path = CommonRoute.COMMON_LAUNCHER)
class LauncherActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(FrameLayout(this))
        // Skip splash - go directly to main
        ARouter.getInstance().build(CommonRoute.COMMON_MAIN).navigation()
        finish()
    }

    override fun onBackPressed() {
        // No back press during launch
    }
}
