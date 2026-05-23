package com.sy.subject_segmentation.segmentation

import kotlin.math.max
import kotlin.math.min

/**
 * 二维盒式均值滤波（积分图 O(1) 单像素），用于引导滤波中的 mean、corr 等。
 */
internal object MssBoxFilterFloat {

  /**
   * @param kernelRadius 半宽，窗边长 = `2*kernelRadius+1`
   */
  fun mean2D(
    input: FloatArray,
    w: Int,
    h: Int,
    kernelRadius: Int,
  ): FloatArray {
    if (kernelRadius <= 0) {
      return input.copyOf()
    }
    val n = w * h
    val out = FloatArray(n)
    val sat = FloatArray((w + 1) * (h + 1))
    mean2DInto(input, w, h, kernelRadius, sat, out)
    return out
  }

  /** 复用 [sat]（长度 ≥ (w+1)(h+1)），结果写入 [out]。 */
  fun mean2DInto(
    input: FloatArray,
    w: Int,
    h: Int,
    kernelRadius: Int,
    sat: FloatArray,
    out: FloatArray,
  ) {
    if (kernelRadius <= 0) {
      input.copyInto(out)
      return
    }
    val n = w * h
    require(sat.size >= (w + 1) * (h + 1) && out.size >= n)
    sat.fill(0f)
    for (y in 1..h) {
      for (x in 1..w) {
        val v = input[(y - 1) * w + (x - 1)]
        val idx = y * (w + 1) + x
        sat[idx] =
          v + sat[(y - 1) * (w + 1) + x] + sat[y * (w + 1) + (x - 1)] -
            sat[(y - 1) * (w + 1) + (x - 1)]
      }
    }
    for (y in 0 until h) {
      for (x in 0 until w) {
        val x0 = max(0, x - kernelRadius)
        val y0 = max(0, y - kernelRadius)
        val x1 = min(w - 1, x + kernelRadius)
        val y1 = min(h - 1, y + kernelRadius)
        val a00 = y0 * (w + 1) + x0
        val a01 = y0 * (w + 1) + (x1 + 1)
        val a10 = (y1 + 1) * (w + 1) + x0
        val a11 = (y1 + 1) * (w + 1) + (x1 + 1)
        val s = sat[a11] - sat[a01] - sat[a10] + sat[a00]
        val count = (x1 - x0 + 1) * (y1 - y0 + 1)
        out[y * w + x] = s / count
      }
    }
  }
}
