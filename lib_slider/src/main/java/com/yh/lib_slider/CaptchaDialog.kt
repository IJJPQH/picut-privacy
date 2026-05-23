package com.yh.lib_slider

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.Window
import com.yh.lib_slider.databinding.DialogCaptchaBinding
import kotlin.math.abs

/**
 * 滑动拼图验证对话框。
 * 凹槽随机位置，滑块随底部拇指移动，二者重合时验证通过并显示成功图标。
 */
class CaptchaDialog(
    context: Context,
    private val onSuccess: (() -> Unit)? = null
) : Dialog(context, android.R.style.Theme_Material_Light_Dialog) {

    private lateinit var binding: DialogCaptchaBinding
    private var grooveX = 0
    private var grooveY = 0
    private var pieceX = 0
    private var puzzleAreaWidth = 0
    private var puzzleAreaHeight = 0
    private var trackWidth = 0
    private var thumbWidth = 0
    private val density = context.resources.displayMetrics.density
    private val pieceSizePx = (PIECE_SIZE_DP * density).toInt()
    private val minGapPx = (MIN_GAP_DP * density).toInt()
    private val tolerancePx = (TOLERANCE_DP * density).toInt()
    private var isVerified = false
    private var downX = 0f
    private var slideStartTimeMs = 0L

    private val successRunnable = Runnable {
        if (!isShowing) return@Runnable
        onSuccess?.invoke()
        dismiss()
    }
    private val errorResetRunnable = Runnable {
        if (!isShowing) return@Runnable
        binding.layoutCaptchaError.visibility = View.GONE
        resetSliderOnly()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogCaptchaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setCancelable(false)
        setCanceledOnTouchOutside(false)
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        binding.btnCaptchaShutdown.setOnClickListener {
            dismiss()
            getActivityFromContext(context)?.finishAffinity()
        }
        binding.btnCaptchaRefresh.setOnClickListener { resetAndShuffle() }
        initPuzzle()
        setupSlider()
    }

    override fun onStop() {
        binding.root.removeCallbacks(successRunnable)
        binding.root.removeCallbacks(errorResetRunnable)
        super.onStop()
    }

    private fun initPuzzle() {
        switchToNextBackgroundImage()
        binding.layoutCaptchaSuccess.visibility = View.GONE
        binding.layoutCaptchaError.visibility = View.GONE
        binding.flCaptchaPuzzle.post {
            puzzleAreaWidth = binding.flCaptchaPuzzle.width
            puzzleAreaHeight = binding.flCaptchaPuzzle.height
            placeGrooveAndPiece()
        }
        binding.flCaptchaSlider.post {
            trackWidth = binding.flCaptchaSlider.width
            thumbWidth = binding.ivSliderThumb.width
            if (thumbWidth <= 0) binding.ivSliderThumb.post { thumbWidth = binding.ivSliderThumb.width }
        }
    }

    private fun getActivityFromContext(ctx: Context): Activity? = getActivity(ctx)

    /** 随机切换 iv_captcha_bg 为 pci_verification_01～pci_verification_12 中的一张 */
    private fun switchToNextBackgroundImage() {
        val index = (1..12).random()
        val name = "pci_verification_%02d".format(index)
        val resId = context.resources.getIdentifier(name, "mipmap", context.packageName)
        if (resId != 0) {
            binding.ivCaptchaBg.setImageResource(resId)
        }
    }

    private fun placeGrooveAndPiece() {
        // X：凹槽至少与滑块(初始在 0)保持 20dp
        val minGrooveX = pieceSizePx + minGapPx
        val maxGrooveX = (puzzleAreaWidth - pieceSizePx).coerceAtLeast(minGrooveX)
        grooveX = if (maxGrooveX > minGrooveX) (minGrooveX..maxGrooveX).random() else minGrooveX
        // Y：在拼图区域内随机，保证 45dp 不超出底部
        val maxGrooveY = (puzzleAreaHeight - pieceSizePx).coerceAtLeast(0)
        grooveY = if (maxGrooveY > 0) (0..maxGrooveY).random() else 0
        pieceX = 0
        updatePieceAndGroovePosition()
        binding.ivSliderThumb.translationX = 0f
    }

    /** 仅更新凹槽和滑块的位置，宽高固定 45dp 由 XML 决定；Y 与凹槽随机一致 */
    private fun updatePieceAndGroovePosition() {
        binding.ivCaptchaGroove.x = grooveX.toFloat()
        binding.ivCaptchaGroove.y = grooveY.toFloat()
        binding.ivCaptchaPiece.x = pieceX.toFloat()
        binding.ivCaptchaPiece.y = grooveY.toFloat()
    }

    private fun setupSlider() {
        val container = binding.flCaptchaSlider
        val thumb = binding.ivSliderThumb
        container.setOnTouchListener { _, event ->
            if (isVerified) return@setOnTouchListener true
            if (trackWidth <= 0) trackWidth = container.width
            if (thumbWidth <= 0) thumbWidth = thumb.width.coerceAtLeast(1)
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.x - thumb.translationX
                    slideStartTimeMs = System.currentTimeMillis()
                }
                MotionEvent.ACTION_MOVE -> {
                    var tx = event.x - downX
                    val maxTx = (trackWidth - thumbWidth).toFloat().coerceAtLeast(0f)
                    tx = tx.coerceIn(0f, maxTx)
                    thumb.translationX = tx
                    val ratio = if (maxTx > 0) tx / maxTx else 0f
                    val maxPieceX = (puzzleAreaWidth - pieceSizePx).coerceAtLeast(0)
                    pieceX = (ratio * maxPieceX).toInt()
                    binding.ivCaptchaPiece.x = pieceX.toFloat()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (abs(pieceX - grooveX) <= tolerancePx) {
                        showSuccessAndDismiss()
                    } else {
                        showErrorThenReset()
                    }
                }
            }
            true
        }
    }

    private fun showSuccessAndDismiss() {
        isVerified = true
        binding.layoutCaptchaSuccess.visibility = View.VISIBLE
        val elapsedSec = if (slideStartTimeMs > 0) {
            (System.currentTimeMillis() - slideStartTimeMs) / 1000.0
        } else 0.0
        binding.tvCaptchaSuccessMsg.text = "只用了${formatElapsedSeconds(elapsedSec)}s,这速度简直完美"
        binding.flCaptchaSlider.isEnabled = false
        binding.btnCaptchaRefresh.isEnabled = false
        binding.root.removeCallbacks(successRunnable)
        binding.root.postDelayed(successRunnable, SUCCESS_DELAY_MS)
    }

    private fun formatElapsedSeconds(sec: Double): String = when {
        sec < 1 -> "%.2f".format(sec)
        sec < 10 -> "%.1f".format(sec)
        else -> sec.toInt().toString()
    }

    private fun showErrorThenReset() {
        binding.layoutCaptchaError.visibility = View.VISIBLE
        binding.root.removeCallbacks(errorResetRunnable)
        binding.root.postDelayed(errorResetRunnable, ERROR_RESET_DELAY_MS)
    }

    private fun resetSliderOnly() {
        binding.ivSliderThumb.translationX = 0f
        pieceX = 0
        binding.ivCaptchaPiece.x = 0f
    }

    private fun resetAndShuffle() {
        isVerified = false
        binding.layoutCaptchaSuccess.visibility = View.GONE
        binding.layoutCaptchaError.visibility = View.GONE
        binding.flCaptchaSlider.isEnabled = true
        binding.btnCaptchaRefresh.isEnabled = true
        initPuzzle()
    }

    companion object {
        private const val PIECE_SIZE_DP = 45
        private const val MIN_GAP_DP = 20
        private const val TOLERANCE_DP = 3
        private const val SUCCESS_DELAY_MS = 800L
        private const val ERROR_RESET_DELAY_MS = 1500L

        private fun getActivity(ctx: Context): Activity? {
            var c = ctx
            while (c is ContextWrapper) {
                if (c is Activity) return c
                c = c.baseContext
            }
            return null
        }

        /**
         * 在指定 Context 上显示滑动验证对话框，验证通过后回调。
         * 若 context 为已销毁的 Activity 则不 show，避免 WindowLeaked。
         */
        @JvmStatic
        fun show(context: Context, onVerifySuccess: (() -> Unit)? = null): CaptchaDialog {
            val dialog = CaptchaDialog(context, onVerifySuccess)
            val activity = getActivity(context)
            if (activity != null && (activity.isFinishing || activity.isDestroyed)) {
                return dialog
            }
            dialog.show()
            return dialog
        }
    }
}
