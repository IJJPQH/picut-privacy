package com.sy.module_permission_center_hmy

import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModelProvider
import com.alibaba.android.arouter.facade.annotation.Route
import com.blankj.utilcode.util.BarUtils
import com.blankj.utilcode.util.ColorUtils
import com.blankj.utilcode.util.PermissionUtils
import com.fenghuajueli.libbasecoreui.recycler.ViewBindAdapter
import com.fenghuajueli.libbasecoreui.recycler.bindAdapter
import com.fenghuajueli.libbasecoreui.recycler.hide
import com.fenghuajueli.libbasecoreui.recycler.show
import com.fenghuajueli.libbasecoreui.utils.MyStatusBarUtils
import com.fenghuajueli.libbasecoreui.viewmodel.BaseViewModelActivity2
import com.fenghuajueli.module_route.PermissionCenterModuleRoute
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.sy.module_permission_center_hmy.databinding.ModulePermissionActivityManagerBinding
import com.sy.module_permission_center_hmy.databinding.ModulePermissionDialogPermissionTipBinding
import com.sy.module_permission_center_hmy.databinding.ModulePermissionItemManagerBinding
import com.sy.module_permission_center_hmy.entity.PermissionData
import com.sy.module_permission_center_hmy.model.PrivacyViewModel

@Route(path = PermissionCenterModuleRoute.PERMISSION_MANAGER_ACTIVITY)
class PermissionManagerActivity : BaseViewModelActivity2<PrivacyViewModel, ModulePermissionActivityManagerBinding>() {

    private var tipDialog: BottomSheetDialog? = null
    private var tipBinding: ModulePermissionDialogPermissionTipBinding? = null
    private lateinit var bindAdapter: ViewBindAdapter<PermissionData, ModulePermissionItemManagerBinding>

    override fun createViewModel(): PrivacyViewModel {
        return PrivacyViewModel()
    }

    override fun createViewBinding(): ModulePermissionActivityManagerBinding {
        return ModulePermissionActivityManagerBinding.inflate(layoutInflater)
    }

    override fun initView() {
        initStatusBarColor()

        initTipDialog()

        binding.tvGoSetting.setOnClickListener {
            PermissionUtils.launchAppDetailsSettings()
        }

        bindAdapter = binding.rclPrivacyManager.bindAdapter<PermissionData, ModulePermissionItemManagerBinding> {
            onBindView { itemViewHolder, itemData, position ->
                itemViewHolder.tvName.text = itemData.name
                itemViewHolder.tvDescribe.text = itemData.describe
                itemViewHolder.tvSwitch.text = if (itemData.switch) "已开启" else "已关闭"
            }

            onItemClick { itemViewHolder, itemData, position ->
                showTipDialog(itemData)
            }
        }

    }

    override fun onResume() {
        super.onResume()
        model.getPermissionInfo(this).observe(this) { permissionDatas ->
            if (permissionDatas.isNullOrEmpty()) {
                binding.tvEmptyTip.show()
                binding.rclPrivacyManager.hide()
                return@observe
            }

            binding.tvEmptyTip.hide()
            binding.rclPrivacyManager.show()

            bindAdapter.submitList(permissionDatas)
        }
    }

    private fun showTipDialog(itemData: PermissionData) {
        tipBinding?.tvName?.text = itemData.name
        tipBinding?.tvDescribe?.text = itemData.describe
        tipDialog?.show()
    }

    private fun initTipDialog() {
        tipDialog = BottomSheetDialog(this, R.style.StyleBaseDialog).also {
            tipBinding = ModulePermissionDialogPermissionTipBinding.inflate(layoutInflater)
            it.setContentView(tipBinding!!.root)
        }

    }

    private fun initStatusBarColor() {
        if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_NO) {
            //白天
            BarUtils.setStatusBarColor(this, ColorUtils.getColor(com.fenghuajueli.libbasecoreui.R.color.white))
            BarUtils.setStatusBarLightMode(this, true)
        } else {
            //黑天
            BarUtils.setStatusBarColor(this, ColorUtils.getColor(com.fenghuajueli.libbasecoreui.R.color.black))
            BarUtils.setStatusBarLightMode(this, false)
        }
    }


    override fun onDestroy() {
        tipBinding = null
        super.onDestroy()
    }
}