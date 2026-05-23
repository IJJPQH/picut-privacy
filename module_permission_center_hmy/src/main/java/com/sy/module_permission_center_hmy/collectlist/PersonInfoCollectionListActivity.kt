package com.sy.module_permission_center_hmy.collectlist

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.blankj.utilcode.util.BarUtils
import com.blankj.utilcode.util.ColorUtils
import com.fenghuajueli.libbasecoreui.R
import com.sy.module_permission_center_hmy.databinding.ModulePermissionActivityCollectionListBinding


class PersonInfoCollectionListActivity : AppCompatActivity() {
    companion object {
        @JvmStatic
        fun start(context: Context) {
            val starter = Intent(context, PersonInfoCollectionListActivity::class.java)
            context.startActivity(starter)
        }
    }

    private var binding: ModulePermissionActivityCollectionListBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initStatusBarColor()
        binding = ModulePermissionActivityCollectionListBinding.inflate(layoutInflater)
        binding?.apply {
            setContentView(root)
            //用户基本信息
            tvUserInfo.setOnClickListener {
                CollectionInfoListActivity.start(this@PersonInfoCollectionListActivity,CollectionType.UserInfo)
            }
            //个人信息权限清单
            tvUsePermissionInfo.setOnClickListener {
                CollectionInfoListActivity.start(this@PersonInfoCollectionListActivity,CollectionType.UsedPermissionInfo)
            }
            //当前设备信息
            tvDeviceInfo.setOnClickListener {
                CollectionInfoListActivity.start(this@PersonInfoCollectionListActivity,CollectionType.DeviceInfo)
            }
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun initStatusBarColor() {
        if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_NO) {
            //白天
            BarUtils.setStatusBarColor(this, ColorUtils.getColor(R.color.white))
            BarUtils.setStatusBarLightMode(this, true)
        } else {
            //黑天
            BarUtils.setStatusBarColor(this, ColorUtils.getColor(R.color.black))
            BarUtils.setStatusBarLightMode(this, false)
        }
    }
}