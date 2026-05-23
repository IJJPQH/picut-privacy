package com.sy.module_ad_switch_manager.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.View
import com.sy.module_ad_switch_manager.AdShowHelper
import com.sy.module_ad_switch_manager.R
import com.sy.module_ad_switch_manager.databinding.DialogPopupConfigBinding
import com.sy.module_ad_switch_manager.listener.OnPopupClickButtonListener

class PopupConfigDialog(context: Context) : Dialog(context, R.style.StylePopupDialog) {

    var binding: DialogPopupConfigBinding? = null
        private set
    private var onPopupClickButtonListener: OnPopupClickButtonListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogPopupConfigBinding.inflate(layoutInflater)
        binding?.apply {
            setContentView(root)

            AdShowHelper.adModeConfig?.pay_model?.let { showModeConfig ->
                if (!showModeConfig.dialog_paper.isNullOrEmpty()) {
                    tvTitle.text = showModeConfig.dialog_paper
                }

                ivClose.visibility = View.VISIBLE
                tvCancel.visibility = View.GONE
            }

            ivClose.setOnClickListener {
                onPopupClickButtonListener?.onCancelClick()
                dismiss()
            }

            tvCancel.setOnClickListener {
                onPopupClickButtonListener?.onCancelClick()
                dismiss()
            }

            tvAd.setOnClickListener {
                onPopupClickButtonListener?.onAdClick()
                dismiss()
            }

            tvVip.setOnClickListener {
                onPopupClickButtonListener?.onVipClick()
                dismiss()
            }

            setCanceledOnTouchOutside(false)
            setOnDismissListener {
                binding = null
            }
        }
    }

    fun setOnPopupClickButtonListener(listener: OnPopupClickButtonListener) {
        onPopupClickButtonListener = listener
    }
}