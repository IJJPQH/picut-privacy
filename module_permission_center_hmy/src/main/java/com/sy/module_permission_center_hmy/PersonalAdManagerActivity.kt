package com.sy.module_permission_center_hmy

import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.lifecycle.ViewModelProvider
import com.alibaba.android.arouter.facade.annotation.Route
import com.fenghuajueli.libbasecoreui.ui.AboutUsActivity
import com.fenghuajueli.libbasecoreui.utils.MmkvUtils
import com.fenghuajueli.libbasecoreui.utils.MyStatusBarUtils
import com.fenghuajueli.libbasecoreui.viewmodel.BaseViewModelActivity2
import com.fenghuajueli.module_route.PermissionCenterModuleRoute
import com.sy.module_permission_center_hmy.databinding.ModulePermissionActivityPersonaladBinding
import com.sy.module_permission_center_hmy.model.PrivacyViewModel

@Route(path = PermissionCenterModuleRoute.PERSONAL_AD_MANAGER_ACTIVITY)
class PersonalAdManagerActivity : BaseViewModelActivity2<PrivacyViewModel, ModulePermissionActivityPersonaladBinding>() {
    override fun createViewModel(): PrivacyViewModel {
        return ViewModelProvider(this)[PrivacyViewModel::class.java]
    }

    override fun createViewBinding(): ModulePermissionActivityPersonaladBinding {
        return ModulePermissionActivityPersonaladBinding.inflate(layoutInflater)
    }

    override fun initView() {
        MyStatusBarUtils.setStatusBar(this, "#FFFFFF")

        binding.stRecommend.isChecked = MmkvUtils.get(AboutUsActivity.RECOMMEND_SWITCH, true)
        binding.stRecommend.setOnCheckedChangeListener { _, isChecked ->
            MmkvUtils.save(AboutUsActivity.RECOMMEND_SWITCH, isChecked)
            if (!isChecked) {
                showToast("已关闭！")
            }
        }

        val text = "若您不想接受个性化广告服务，您可点击相应按钮进行关闭管理。若您选择关闭，您看到的广告数量不会减少，但本产品将不再向您展示个性化广告，您看到的广告将可能与您的偏好相关度降低。"
        val spannableStr = SpannableStringBuilder(text)
        val indexOf = text.indexOf("若您选择关闭")
        spannableStr.setSpan(ForegroundColorSpan(Color.BLACK), indexOf, text.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        spannableStr.setSpan(StyleSpan(Typeface.BOLD), indexOf, text.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        binding.tvDescribe.text = spannableStr
    }

}