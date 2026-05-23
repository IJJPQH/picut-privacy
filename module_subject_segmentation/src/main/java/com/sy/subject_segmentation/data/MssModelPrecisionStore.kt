package com.sy.subject_segmentation.data

import android.content.Context
import androidx.core.content.edit

internal enum class MssModelPrecision {
  /** 内置 u2netp.onnx 轻量模型（assets） */
  Low,

  /** 高精度 U2Net（当前为 FP16 等，见 [MssOnnxModelSource] 下载 URL） */
  High,
}

internal object MssModelPrecisionStore {
  private const val PREFS = "mss_segmentation_prefs"
  private const val KEY = "u2net_model_precision"

  fun read(context: Context): MssModelPrecision {
    val sp = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    return when (sp.getString(KEY, "low")) {
      "high" -> MssModelPrecision.High
      else -> MssModelPrecision.Low
    }
  }

  fun write(context: Context, value: MssModelPrecision) {
    val sp = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    sp.edit {
        putString(
            KEY,
            when (value) {
                MssModelPrecision.High -> "high"
                MssModelPrecision.Low -> "low"
            }
        )
    }
  }
}
