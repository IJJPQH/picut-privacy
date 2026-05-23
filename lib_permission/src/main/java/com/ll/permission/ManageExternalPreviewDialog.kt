package com.ll.permission

import android.app.UiModeManager
import android.content.Context
import android.os.Bundle
import android.view.View
import com.ll.permission.data.PermissionParis
import com.ll.permission.databinding.DialogPermissionPreviewBinding
import com.permissionx.guolindev.dialog.RationaleDialog

/**
 * 通用提示选择对话框
 * 取消、确认点击事件交给PermissionX库处理
 */
class ManageExternalPreviewDialog(context: Context, private val paris: PermissionParis) :
    RationaleDialog(context, R.style.StyleBaseDialog) {
    private lateinit var binding: DialogPermissionPreviewBinding

    //是否点击按钮时自动关闭对话框
    private val isAutoDismiss = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogPermissionPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window?.let {
            val param = it.attributes
            val width = (context.resources.displayMetrics.widthPixels * 0.8).toInt()
            val height = param.height
            it.setLayout(width, height)
        }
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
        if (uiModeManager.getNightMode() == UiModeManager.MODE_NIGHT_YES) {
            setDarkTheme()
        }
        initView()
    }

    override fun getPositiveButton(): View {
        return binding.tvConfirm
    }

    override fun getNegativeButton(): View {
        return binding.tvCancel
    }

    override fun getPermissionsToRequest(): MutableList<String> {
        return paris.list.toMutableList()
    }

    fun setDarkTheme() {
        binding.dialogRoot.setBackgroundResource(R.drawable.dialog_bg_dark)
        binding.tvTitle.setTextColor(context.resources.getColor(R.color.dialog_bg_color))
        binding.tvTop.setTextColor(context.resources.getColor(R.color.dialog_bg_color))
    }

    private fun initView() {
        val ivIcon = binding.ivIcon
        binding.ivClose.setOnClickListener { dismiss() }
        binding.tvContent.text = paris.description
        ivIcon.setImageResource(paris.res)
        val tvTitle = binding.tvTitle
        tvTitle.text = paris.name
        binding.tvCancel.setOnClickListener(View.OnClickListener { v ->
            if (isAutoDismiss) {
                dismiss()
            }
        })
        binding.tvConfirm.setOnClickListener(View.OnClickListener { v ->
            if (isAutoDismiss) {
                dismiss()
            }
        })
    }
}
