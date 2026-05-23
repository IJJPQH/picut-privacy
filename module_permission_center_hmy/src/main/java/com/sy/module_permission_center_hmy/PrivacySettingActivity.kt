package com.sy.module_permission_center_hmy

import android.text.TextUtils
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModelProvider
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.blankj.utilcode.util.AppUtils
import com.blankj.utilcode.util.BarUtils
import com.blankj.utilcode.util.ColorUtils
import com.blankj.utilcode.util.SizeUtils
import com.fenghuajueli.libbasecoreui.R
import com.fenghuajueli.libbasecoreui.baseswitch.SwitchKeyUtils
import com.fenghuajueli.libbasecoreui.constants.AppConfigInfo
import com.fenghuajueli.libbasecoreui.constants.ConfigConstants
import com.fenghuajueli.libbasecoreui.recycler.bindAdapter
import com.fenghuajueli.libbasecoreui.recycler.hide
import com.fenghuajueli.libbasecoreui.recycler.show
import com.fenghuajueli.libbasecoreui.ui.PrivacyWebActivity
import com.fenghuajueli.libbasecoreui.user.UserInfoUtils
import com.fenghuajueli.libbasecoreui.utils.MmkvUtils
import com.fenghuajueli.libbasecoreui.constants.PrivacyConstantsUtils
import com.fenghuajueli.libbasecoreui.viewmodel.BaseViewModelActivity
import com.fenghuajueli.module_route.PermissionCenterModuleRoute
import com.fenghuajueli.module_route.UserModuleRoute
import com.fenghuajueli.module_user.model.UserViewModel
import com.sy.module_permission_center_hmy.databinding.ModulePermissionActivitySettingBinding
import com.sy.module_permission_center_hmy.databinding.ModulePermissionItemSettingBinding
import com.sy.module_permission_center_hmy.dialog.CommonTipDialog


@Route(path = PermissionCenterModuleRoute.PRIVACY_SETTING_ACTIVITY)
class PrivacySettingActivity : BaseViewModelActivity<UserViewModel, ModulePermissionActivitySettingBinding>() {
    override fun createViewModel(): UserViewModel {
        return UserViewModel()
    }

    override fun createViewBinding(): ModulePermissionActivitySettingBinding {
        return ModulePermissionActivitySettingBinding.inflate(layoutInflater)
    }

    override fun initView() {
        initStatusBarColor()

        initAgreement()

        initPermissionManager()

        initUserInfoManager()

        val companyEmail = SwitchKeyUtils.getCompanyEmail()
        if (!TextUtils.isEmpty(companyEmail)){
            binding.tvCompanyEmail.visibility = View.VISIBLE
            binding.tvCompanyEmail.text = "联系邮箱：$companyEmail"
        }
    }

    private fun initUserInfoManager() {
        if (!AppConfigInfo.HTTP_HOST.isNullOrEmpty()) {
            if (SwitchKeyUtils.getPayStatus()) {
                binding.groupUserInfo.show()
            } else {
                binding.groupUserInfo.hide()
            }
        } else {
            binding.groupUserInfo.hide()
        }


        val userInfoManagerList = arrayListOf("个人信息浏览与导出", "账号注销")

        binding.rclUserInfo.bindAdapter<String, ModulePermissionItemSettingBinding>(userInfoManagerList) {
            onBindView { itemViewHolder, itemData, position ->
                itemViewHolder.tvName.text = itemData
            }

            onItemClick { itemViewHolder, itemData, position ->
                if (!UserInfoUtils.getInstance().isLogin) {
                    ARouter.getInstance().build(UserModuleRoute.USER_LOGIN).navigation()
                    return@onItemClick
                }

                when (position) {
                    0 -> {
                        ARouter.getInstance().build(PermissionCenterModuleRoute.USER_INFO_ACTIVITY).navigation()
                    }
                    1 -> {
                        logOut()
                    }
                }
            }
        }
    }

    private fun logOut() {
        val commonTipDialog = CommonTipDialog(
            this@PrivacySettingActivity,
            "注销账号告知",
            "为了保障您的账号安全，请阅读账号注销的影响：\n\n1.账号注销不是退出登陆，注销后不可恢复\n\n2.当您选择注销账号时，您的所有私有数  据包括会员权益、将不可恢复\n\n3.因您注销账号造成的会员权益损失，由用户个人承担。",
            "取消注销",
            "确认注销"
        )
        commonTipDialog.setOnConfirmClick {
            if (UserInfoUtils.getInstance().isPhoneNum) {
                ARouter.getInstance().build(UserModuleRoute.USER_DELETE_ACCOUNT).navigation()
            } else {
                val list = UserInfoUtils.getInstance().userInfoEntity.userInfo.login_list
                //因为目前只有微信登陆  所以只需判断是否有第三方账号的数据即可 阿里云一键登录是会读取手机号保存到手机号字段的
                if (list != null && list.size > 0) {
                    showWxLogOutDialog()
                } else {
                    showToast("账号异常，请联系客服进行注销！")
                }
            }
        }
        commonTipDialog.show()
        commonTipDialog.resetWidthHeight(SizeUtils.dp2px(330f), WindowManager.LayoutParams.WRAP_CONTENT)
    }

    private fun showWxLogOutDialog() {
        val commonTipDialog = CommonTipDialog(
            this@PrivacySettingActivity,
            "",
            "因您正在注销微信登录账号信息，需要再次验证您的微信身份信息，验证成功后将清除微信登录账号数据",
            "取消验证",
            "微信验证"
        )
        commonTipDialog.setOnConfirmClick {
            //走第三方解绑的接口 当做注销账号
            model.verificationWxToLogOut(this)
        }
        commonTipDialog.show()
    }

    private fun initPermissionManager() {
        val permissionManagerList = if (SwitchKeyUtils.getPersonalSwitch()) {
            arrayListOf("隐私政策授权撤销", "系统权限管理", "个性化广告管理")
        } else {
            arrayListOf("隐私政策授权撤销", "系统权限管理")
        }

        binding.rclPermissionManager.bindAdapter<String, ModulePermissionItemSettingBinding>(permissionManagerList) {

            onBindView { itemViewHolder, itemData, position ->
                itemViewHolder.tvName.text = itemData
            }

            onItemClick { itemViewHolder, itemData, position ->
                when (position) {
                    0 -> {
                        val privacyAbolishDialog = CommonTipDialog(this@PrivacySettingActivity)
                        privacyAbolishDialog.setOnConfirmClick {
                            MmkvUtils.save(ConfigConstants.MMKVKEY.privacyDialogIsShow.name, false)
                            AppUtils.relaunchApp(true)
                        }
                        privacyAbolishDialog.show()
                    }
                    1 -> {
                        ARouter.getInstance().build(PermissionCenterModuleRoute.PERMISSION_MANAGER_ACTIVITY).navigation()
                    }
                    2 -> {
                        ARouter.getInstance().build(PermissionCenterModuleRoute.PERSONAL_AD_MANAGER_ACTIVITY).navigation()
                    }
                }
            }
        }
    }

    private fun initAgreement() {
        val greementList = arrayListOf("隐私政策", "用户协议")

        if (SwitchKeyUtils.getPayStatus()) {
            if (AppConfigInfo.isShowBuyAgreement) {
                greementList.add("购买须知")
            }
            if (AppConfigInfo.isShowSubscribeAgreement) {
                greementList.add("订阅须知")
            }
        }

        binding.rclAgreement.bindAdapter<String, ModulePermissionItemSettingBinding>(greementList) {

            onBindView { itemViewHolder, itemData, position ->
                itemViewHolder.tvName.text = itemData
            }

            onItemClick { itemViewHolder, itemData, position ->
                when (position) {
                    0 -> {
                        PrivacyWebActivity.start(this@PrivacySettingActivity, PrivacyConstantsUtils.ProtocolType.PRIVACY)
                    }
                    1 -> {
                        PrivacyWebActivity.start(this@PrivacySettingActivity, PrivacyConstantsUtils.ProtocolType.USER_PROTOCOL)
                    }
                    2 -> {
                        if (AppConfigInfo.isShowBuyAgreement) {
                            PrivacyWebActivity.start(this@PrivacySettingActivity, PrivacyConstantsUtils.ProtocolType.BUY_PROTOCOL)
                        } else {
                            PrivacyWebActivity.start(this@PrivacySettingActivity, PrivacyConstantsUtils.ProtocolType.SUBSCRIBE_PROTOCOL)
                        }
                    }
                    3 -> {
                        PrivacyWebActivity.start(this@PrivacySettingActivity, PrivacyConstantsUtils.ProtocolType.SUBSCRIBE_PROTOCOL)
                    }
                }
            }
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