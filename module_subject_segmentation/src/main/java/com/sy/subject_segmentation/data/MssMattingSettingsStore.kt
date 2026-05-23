package com.sy.subject_segmentation.data

import android.content.Context
import androidx.core.content.edit

internal object MssMattingSettingsStore {
  private const val PREFS = "mss_segmentation_prefs"
  /** 旧版刻度与新版语义不同：新版 1.5 = 旧版 1.0 的物理尺寸，迁移时 legacy × 1.5。 */
  private const val KEY_FRAME_SCALE = "matting_frame_scale"
  private const val KEY_FRAME_SCALE_V2 = "matting_frame_scale_v2"
  private const val KEY_OUTLINE_COLOR = "matting_outline_color"
  private const val KEY_OUTLINE_WIDTH = "matting_outline_width"

  fun read(context: Context): MssMattingSettings {
    val sp = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    return MssMattingSettings.clamped(
      frameScale = readFrameScaleMigrated(sp),
      outlineColorArgb = sp.getInt(
        KEY_OUTLINE_COLOR,
        MssMattingSettings.DEFAULT_OUTLINE_COLOR_ARGB,
      ),
      outlineWidthPx = sp.getInt(
        KEY_OUTLINE_WIDTH,
        MssMattingSettings.DEFAULT_OUTLINE_WIDTH_PX,
      ),
    )
  }

  fun write(context: Context, value: MssMattingSettings) {
    val v = MssMattingSettings.clamped(
      frameScale = value.frameScale,
      outlineColorArgb = value.outlineColorArgb,
      outlineWidthPx = value.outlineWidthPx,
    )
    val sp = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    sp.edit {
      putFloat(KEY_FRAME_SCALE_V2, v.frameScale)
      remove(KEY_FRAME_SCALE)
      putInt(KEY_OUTLINE_COLOR, v.outlineColorArgb)
      putInt(KEY_OUTLINE_WIDTH, v.outlineWidthPx)
    }
  }

  private fun readFrameScaleMigrated(sp: android.content.SharedPreferences): Float {
    if (sp.contains(KEY_FRAME_SCALE_V2)) {
      return sp.getFloat(KEY_FRAME_SCALE_V2, MssMattingSettings.FRAME_SCALE_MAX)
    }
    if (sp.contains(KEY_FRAME_SCALE)) {
      val legacy = sp.getFloat(KEY_FRAME_SCALE, 1f)
      val migrated =
        (legacy * MssMattingSettings.FRAME_SCALE_MAX).coerceIn(
          MssMattingSettings.FRAME_SCALE_MIN,
          MssMattingSettings.FRAME_SCALE_MAX,
        )
      sp.edit {
        putFloat(KEY_FRAME_SCALE_V2, migrated)
        remove(KEY_FRAME_SCALE)
      }
      return migrated
    }
    return MssMattingSettings.FRAME_SCALE_MAX
  }
}
