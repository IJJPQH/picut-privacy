package com.fenghuajueli.libbasecoreui.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import androidx.core.view.updateLayoutParams
import com.blankj.utilcode.util.SizeUtils.dp2px
import com.fenghuajueli.libbasecoreui.R
import com.fenghuajueli.libbasecoreui.databinding.CoreDialogOperationBinding

class OperationDialog(context: Context) : Dialog(context, R.style.StyleBaseDialog) {
    private var binding: CoreDialogOperationBinding? = null
    private var onConfirmClick: (() -> Unit)? = null
    private var onCustomerServiceClick: (() -> Unit)? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setCanceledOnTouchOutside(false)
        setCancelable(false)
        binding = CoreDialogOperationBinding.inflate(layoutInflater).apply {
            setContentView(root)
            container.updateLayoutParams<ViewGroup.LayoutParams> {
                width = dp2px(290f)
            }
            tvConfirm.setOnClickListener {
                onConfirmClick?.invoke()
            }
            val content = context.resources.getString(R.string.core_operation)
            val color = "#1DB1FF".toColorInt()

            val clickableSpanCustomerService: ClickableSpan = object : ClickableSpan() {
                override fun updateDrawState(ds: TextPaint) {
                    ds.setColor(color)
                    ds.isUnderlineText = false
                }

                override fun onClick(view: View) {
                    onCustomerServiceClick?.invoke()
                }
            }

            val indentationStart = content.indexOf("空格")
            val indentationEnd = indentationStart + 2

            val customerServiceStart = content.indexOf("【联系客服】")
            val customerServiceEnd = customerServiceStart + 6

            val spannableString = SpannableString(content)
            spannableString.setSpan(ForegroundColorSpan(Color.TRANSPARENT), indentationStart, indentationEnd, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
            spannableString.setSpan(ForegroundColorSpan(color), customerServiceStart, customerServiceEnd, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
            spannableString.setSpan(clickableSpanCustomerService, customerServiceStart, customerServiceEnd, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
            tvContent.movementMethod = LinkMovementMethod.getInstance()
            tvContent.text = spannableString
        }
    }

    fun setOnConfirmClickListener(onConfirmClick: () -> Unit): OperationDialog {
        this.onConfirmClick = onConfirmClick
        return this
    }

    fun setOnCustomerServiceClickListener(onCustomerServiceClick: () -> Unit): OperationDialog {
        this.onCustomerServiceClick = onCustomerServiceClick
        return this
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        binding = null
    }
}