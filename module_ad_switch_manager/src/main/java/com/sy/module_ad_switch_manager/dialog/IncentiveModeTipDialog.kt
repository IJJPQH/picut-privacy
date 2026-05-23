package com.sy.module_ad_switch_manager.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.View
import com.sy.module_ad_switch_manager.R
import com.sy.module_ad_switch_manager.databinding.DialogIncentiveModeTipBinding
import com.sy.module_ad_switch_manager.listener.OnPopupClickButtonListener

class IncentiveModeTipDialog(context: Context, private val needVip: Boolean, private val incentiveFreeTimes: Int, private val firstClick: Boolean) : Dialog(context, R.style.StylePopupDialog) {

    var binding: DialogIncentiveModeTipBinding? = null
        private set
    private var onPopupClickButtonListener: OnPopupClickButtonListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogIncentiveModeTipBinding.inflate(layoutInflater)
        binding?.apply {
            setContentView(root)

            if (!needVip) {
                tvVip.visibility = View.GONE
                tvAd.setBackgroundResource(R.drawable.shape_btn_gradient1)
                tvAd.text = "观看广告：获取${incentiveFreeTimes}次免费体验次数"
                if (firstClick) {
                    tvTitle.text = "完成观看广告可立即解锁功能，快来免费体验吧"
                }
            } else {
                if (firstClick) {
                    tvTitle.text = "完成观看广告可立即解锁功能，获得${incentiveFreeTimes}次免费体验次数"
                }
            }

            ivClose.setOnClickListener {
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