package com.sy.module_permission_center_hmy.test

import android.app.Application
import com.alibaba.android.arouter.launcher.ARouter
import com.tencent.mmkv.MMKV

class TestApplication : Application(){

    override fun onCreate() {
        super.onCreate()

        ARouter.init(this)
        MMKV.initialize(this)

    }

}