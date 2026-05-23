package com.ll.permission

import android.app.Dialog
import android.app.UiModeManager
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import com.blankj.utilcode.util.LogUtils
import com.ll.permission.data.PermissionParis
import com.ll.permission.databinding.DialogPermissionRequestTipBinding

class PermissionTipMaskDialog(context: Context, private val paris: PermissionParis) : Dialog(context) {
    private lateinit var binding: DialogPermissionRequestTipBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogPermissionRequestTipBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window?.let {
            it.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL)
            it.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
        if (uiModeManager.getNightMode() == UiModeManager.MODE_NIGHT_YES) {
            setDarkTheme()
        }
        initView()
    }

    private fun setDarkTheme() {
        binding.dialogRoot.setBackgroundResource(R.drawable.dialog_bg_dark)
        binding.tvTitle.setTextColor(context.resources.getColor(R.color.dialog_bg_color))
        binding.tvContent.setTextColor(context.resources.getColor(R.color.dialog_bg_color))
    }

    private fun initView() {
        setCanceledOnTouchOutside(false)
        binding.ivIcon.setImageResource(paris.res)
        binding.tvTitle.text = paris.name
        binding.tvContent.text = paris.requestTip
    }
}