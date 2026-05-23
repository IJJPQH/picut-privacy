package com.sy.subject_segmentation.segmentation

/**
 * 引导滤波（[He 2010]）：以原图灰度 I 为引导，对掩码 p 作边缘保持平滑。
 * 同一线程内复用一条积分图缓冲 [Scratch.sat]，降低大图上多次盒滤波的分配峰值。
 */
internal object MssGuidedFilter {

  /**
   * @param p 前景置信度，与 I 等长
   * @param I 引导明度，建议 [0,1]
   */
  fun filter(
    p: FloatArray,
    I: FloatArray,
    w: Int,
    h: Int,
    radius: Int,
    eps: Float,
  ): FloatArray {
    val n = w * h
    require(p.size >= n && I.size >= n) { "size" }
    val r = radius.coerceAtLeast(1)
    val s = Scratch(w, h)
    MssBoxFilterFloat.mean2DInto(I, w, h, r, s.sat, s.tMeanI)
    MssBoxFilterFloat.mean2DInto(p, w, h, r, s.sat, s.tMeanP)
    for (i in 0 until n) {
      s.pI[i] = p[i] * I[i]
      s.II[i] = I[i] * I[i]
    }
    MssBoxFilterFloat.mean2DInto(s.pI, w, h, r, s.sat, s.tMeanPI)
    MssBoxFilterFloat.mean2DInto(s.II, w, h, r, s.sat, s.tMeanII)
    for (i in 0 until n) {
      val varI = s.tMeanII[i] - s.tMeanI[i] * s.tMeanI[i]
      val covIP = s.tMeanPI[i] - s.tMeanI[i] * s.tMeanP[i]
      s.a[i] = covIP / (varI + eps)
      s.b[i] = s.tMeanP[i] - s.a[i] * s.tMeanI[i]
    }
    MssBoxFilterFloat.mean2DInto(s.a, w, h, r, s.sat, s.tMeanPI)
    MssBoxFilterFloat.mean2DInto(s.b, w, h, r, s.sat, s.tMeanII)
    val out = FloatArray(n)
    for (i in 0 until n) {
      var v = s.tMeanPI[i] * I[i] + s.tMeanII[i]
      if (v != v) {
        v = 0f
      } else if (v < 0f) {
        v = 0f
      } else if (v > 1f) {
        v = 1f
      }
      out[i] = v
    }
    return out
  }

  private class Scratch(w: Int, h: Int) {
    val n: Int = w * h
    val sat: FloatArray = FloatArray((w + 1) * (h + 1))
    val tMeanI: FloatArray = FloatArray(n)
    val tMeanP: FloatArray = FloatArray(n)
    val tMeanPI: FloatArray = FloatArray(n)
    val tMeanII: FloatArray = FloatArray(n)
    val pI: FloatArray = FloatArray(n)
    val II: FloatArray = FloatArray(n)
    val a: FloatArray = FloatArray(n)
    val b: FloatArray = FloatArray(n)
  }
}

/** ARGB 像素转 [0,1] 明度。 */
internal fun lum01FromArgb(pixel: Int): Float {
  val r = (pixel ushr 16) and 0xFF
  val g = (pixel ushr 8) and 0xFF
  val b = pixel and 0xFF
  return (0.299f * r + 0.587f * g + 0.114f * b) * (1f / 255f)
}
