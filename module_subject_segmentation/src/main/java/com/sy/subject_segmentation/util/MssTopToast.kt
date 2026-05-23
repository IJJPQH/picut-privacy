package com.sy.subject_segmentation.util

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.roundToInt

/**
 * 顶部居中短时提示（避开系统 Toast 在 Android 11+ 常忽略 [Toast.setGravity] 的问题）。
 */
object MssTopToast {

  private val viewTag = Any()

  private const val EXTRA_BELOW_STATUS_DP = 12f
  private const val HORIZONTAL_MARGIN_DP = 24f
  private const val PAD_H_DP = 24f
  private const val PAD_V_DP = 12f
  private const val CORNER_RADIUS_DP = 24f

  private fun dp(context: Context, value: Float): Int =
    TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value,
        context.resources.displayMetrics,
      )
      .roundToInt()

  private tailrec fun Context.findActivity(): Activity? =
    when (this) {
      is Activity -> this
      is ContextWrapper -> baseContext.findActivity()
      else -> null
    }

  fun show(context: Context, text: CharSequence, duration: Int = Toast.LENGTH_SHORT) {
    val activity = context.findActivity()
    val alive =
      activity != null &&
        !activity.isFinishing &&
        (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN_MR1 || !activity.isDestroyed)
    if (!alive) {
      Toast.makeText(context.applicationContext, text, duration).show()
      return
    }
    activity!!.runOnUiThread { showOverlay(activity, text, duration) }
  }

  fun show(context: Context, @StringRes resId: Int, duration: Int = Toast.LENGTH_SHORT) {
    show(context, context.getString(resId), duration)
  }

  @SuppressLint("SetTextI18n")
  private fun showOverlay(activity: Activity, text: CharSequence, duration: Int) {
    val root =
      activity.findViewById<FrameLayout>(android.R.id.content)
        ?: run {
          Toast.makeText(activity, text, duration).show()
          return
        }
    for (i in root.childCount - 1 downTo 0) {
      if (root.getChildAt(i).tag === viewTag) {
        root.removeViewAt(i)
      }
    }

    val tv =
      TextView(activity).apply {
        this.text = text
        setTextColor(Color.WHITE)
        textSize = 14f
        val ph = dp(activity, PAD_H_DP)
        val pv = dp(activity, PAD_V_DP)
        setPadding(ph, pv, ph, pv)
        background =
          GradientDrawable().apply {
            cornerRadius = dp(activity, CORNER_RADIUS_DP).toFloat()
            setColor(0xE6606060.toInt())
          }
        elevation = dp(activity, 4f).toFloat()
        tag = viewTag
      }

    val topInset =
      ViewCompat.getRootWindowInsets(activity.window.decorView)
        ?.getInsets(WindowInsetsCompat.Type.statusBars())
        ?.top ?: 0
    val lp =
      FrameLayout.LayoutParams(
          FrameLayout.LayoutParams.WRAP_CONTENT,
          FrameLayout.LayoutParams.WRAP_CONTENT,
          Gravity.TOP or Gravity.CENTER_HORIZONTAL,
        )
        .apply {
          topMargin = topInset + dp(activity, EXTRA_BELOW_STATUS_DP)
          marginStart = dp(activity, HORIZONTAL_MARGIN_DP)
          marginEnd = dp(activity, HORIZONTAL_MARGIN_DP)
        }

    root.addView(tv, lp)

    val delayMs =
      when (duration) {
        Toast.LENGTH_LONG -> 3500L
        else -> 2000L
      }
    tv.postDelayed(
      {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed) {
          return@postDelayed
        }
        val parent = tv.parent as? ViewGroup ?: return@postDelayed
        parent.removeView(tv)
      },
      delayMs,
    )
  }
}
