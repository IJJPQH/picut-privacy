package com.sy.module_permission_center_hmy.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import com.blankj.utilcode.util.SizeUtils
import com.sy.module_permission_center_hmy.R
import com.sy.module_permission_center_hmy.databinding.ModulePermissionDialogComonTipBinding

class CommonTipDialog : Dialog {

    private var binding: ModulePermissionDialogComonTipBinding? = null
    private var onCancelClick: ((view: View) -> Unit)? = null
    private var onConfirmClick: ((view: View) -> Unit)? = null
    private var title: String? = null
    private var content: String? = null
    private var cancelStr: String? = null
    private var confirmStr: String? = null

    constructor(context: Context) : super(context, R.style.StyleBaseDialog)

    constructor(context: Context, title: String, content: String, cancelStr: String, confirmStr: String) : super(context, R.style.StyleBaseDialog) {
        this.title = title
        this.content = content
        this.cancelStr = cancelStr
        this.confirmStr = confirmStr
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ModulePermissionDialogComonTipBinding.inflate(layoutInflater)

        binding?.apply {
            setContentView(root)

            title?.let { tvTitle.text = it }
            content?.let { tvContent.text = it }
            cancelStr?.let { tvCancel.text = it }
            confirmStr?.let { tvConfirm.text = it }


            tvCancel.setOnClickListener {
                dismiss()
                onCancelClick?.invoke(it)
            }

            tvConfirm.setOnClickListener {
                dismiss()
                onConfirmClick?.invoke(it)
            }
        }
    }

    override fun onStart() {
        super.onStart()

        resetWidthHeight(SizeUtils.dp2px(287f), WindowManager.LayoutParams.WRAP_CONTENT)
        setCanceledOnTouchOutside(true)
        setOnDismissListener {
            binding = null
        }
    }

    fun resetWidthHeight(width: Int, height: Int) {
        window?.attributes?.let {
            it.width = width
            it.height = height
            window?.attributes = it
        }
    }

    fun setOnCancelClick(cancelClick: (view: View) -> Unit) {
        onCancelClick = cancelClick
    }

    fun setOnConfirmClick(confirmClick: (view: View) -> Unit) {
        onConfirmClick = confirmClick
    }

}