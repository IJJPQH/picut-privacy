package com.sy.subject_segmentation.util

import android.util.Log
import com.sy.subject_segmentation.BuildConfig

/** Logcat: `tag:SySubjSeg`（仅 debug 构建输出） */
internal object MssLog {
  const val TAG: String = "SySubjSeg"

  fun i(msg: String) {
    if (BuildConfig.DEBUG) Log.i(TAG, msg)
  }

  fun w(msg: String) {
    if (BuildConfig.DEBUG) Log.w(TAG, msg)
  }

  fun e(msg: String, t: Throwable? = null) {
    if (!BuildConfig.DEBUG) return
    if (t != null) Log.e(TAG, msg, t) else Log.e(TAG, msg)
  }
}
