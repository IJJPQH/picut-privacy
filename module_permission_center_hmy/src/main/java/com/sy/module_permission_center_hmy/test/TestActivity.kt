package com.sy.module_permission_center_hmy.test

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.launcher.ARouter
import com.fenghuajueli.libbasecoreui.recycler.requestPermission
import com.fenghuajueli.module_route.PermissionCenterModuleRoute
import com.permissionx.guolindev.dialog.allSpecialPermissions
import com.permissionx.guolindev.dialog.permissionMapOnS

class TestActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

//        val toMutableList = permissionMapOnS.map { it.key }.toMutableList()
//        toMutableList.addAll(allSpecialPermissions.map { it })
//        requestPermission(toMutableList){
//
//        }

        ARouter.getInstance().build(PermissionCenterModuleRoute.PRIVACY_SETTING_ACTIVITY).navigation()
    }
}