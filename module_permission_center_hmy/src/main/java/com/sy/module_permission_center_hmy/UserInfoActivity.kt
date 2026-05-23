package com.sy.module_permission_center_hmy

import android.Manifest
import android.os.Build
import android.text.TextUtils
import androidx.appcompat.app.AppCompatDelegate
import com.alibaba.android.arouter.facade.annotation.Route
import com.blankj.utilcode.util.BarUtils
import com.blankj.utilcode.util.ColorUtils
import com.fenghuajueli.libbasecoreui.R
import com.fenghuajueli.libbasecoreui.baseswitch.SwitchKeyUtils
import com.fenghuajueli.libbasecoreui.recycler.ViewBindAdapter
import com.fenghuajueli.libbasecoreui.recycler.bindAdapter
import com.fenghuajueli.libbasecoreui.recycler.hide
import com.fenghuajueli.libbasecoreui.recycler.show
import com.fenghuajueli.libbasecoreui.user.UserInfoUtils
import com.fenghuajueli.libbasecoreui.viewmodel.BaseViewModelActivity
import com.fenghuajueli.module_route.PermissionCenterModuleRoute
import com.fenghuajueli.module_user.model.UserViewModel
import com.ll.permission.AllowPermissionUseCase
import com.sy.module_permission_center_hmy.databinding.ModulePermissionActivityUserinfoBinding
import com.sy.module_permission_center_hmy.databinding.ModulePermissionItemUserinfoBinding
import com.sy.module_permission_center_hmy.model.PrivacyViewModel

@Route(path = PermissionCenterModuleRoute.USER_INFO_ACTIVITY)
class UserInfoActivity : BaseViewModelActivity<UserViewModel, ModulePermissionActivityUserinfoBinding>() {

    private val userInfoList = arrayListOf<Pair<String, String>>()
    private var downloadUserinfo: StringBuilder = StringBuilder()
    private val privacyViewModel = PrivacyViewModel()
    private lateinit var bindAdapter: ViewBindAdapter<Pair<String, String>, ModulePermissionItemUserinfoBinding>

    override fun createViewModel(): UserViewModel {
        //return ViewModelProvider(this, defaultViewModelProviderFactory)[UserViewModel::class.java]
        return UserViewModel()
    }

    override fun createViewBinding(): ModulePermissionActivityUserinfoBinding {
        return ModulePermissionActivityUserinfoBinding.inflate(layoutInflater)
    }

    override fun initView() {
        initStatusBarColor()

        bindAdapter = binding.rclUserInfo.bindAdapter<Pair<String, String>, ModulePermissionItemUserinfoBinding> {
            onBindView { itemViewHolder, itemData, position ->
                itemViewHolder.tvName.text = itemData.first
                itemViewHolder.tvDescribe.text = itemData.second
            }
        }

        binding.tvSaveInfo.setOnClickListener {
            AllowPermissionUseCase.useGalleryImages(this, "userinfo_save", "请开启权限") {
                privacyViewModel.saveUserInfo(this, downloadUserinfo.toString())
            }
        }

        model.userInfoGetSuccess.observe(this) { setUserInfo() }
        initUserInfo()
    }

    private fun initUserInfo() {
        showLoadingDialog()
        if (!TextUtils.isEmpty(UserInfoUtils.getInstance().userInfoEntity.token)) {
            model.getUserInfo(this, UserInfoUtils.getInstance().userInfoEntity.token)
        } else {
            setUserInfo()
        }
        hideLoadingDialog()
    }

    private fun setUserInfo() {
        if (UserInfoUtils.getInstance().userInfoEntity != null) {
            binding.tvSaveInfo.show()
            val userInfo = UserInfoUtils.getInstance().userInfoEntity.userInfo
            userInfoList.add("用户ID" to "${userInfo.user_id}")
            userInfoList.add("用户手机" to userInfo.phone)
            userInfoList.add("用户名称" to userInfo.user_name)
            downloadUserinfo.append("用户ID：${userInfo.user_id}\n\n用户手机：${userInfo.phone}\n\n用户名称：${userInfo.user_name}")
            if (SwitchKeyUtils.getPayStatus()) {
                userInfoList.add("VIP类型" to UserInfoUtils.getInstance().vipNameByType)
                userInfoList.add("VIP天数" to UserInfoUtils.getInstance().showVipDaysByType)
                userInfoList.add("会员ID" to userInfo.share_id)
                downloadUserinfo.append("\n\nVIP类型：${UserInfoUtils.getInstance().vipNameByType}\n\nVIP天数：${UserInfoUtils.getInstance().showVipDaysByType}\n\n会员ID：${userInfo.share_id}")
            }
            bindAdapter.submitList(userInfoList)
        } else {
            binding.tvSaveInfo.hide()
        }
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