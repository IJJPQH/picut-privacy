package com.sy.subject_segmentation.segmentation

import com.sy.subject_segmentation.data.MssMattingSettings
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max

/** 原叠层预览同逻辑的「贴纸」图，在**原图像素坐标**下输出到位图，用于保存到私有目录。 */
object MssSaliencyStickerRenderer {

  private const val MASK_THRESHOLD = 0.2f
  /** 引导滤波后二值化：抬高阈值以去掉半透明脏边。 */
  private const val REFINED_MASK_THRESHOLD = 0.45f
  private const val GUIDED_FILTER_RADIUS = 4
  private const val GUIDED_FILTER_EPS = 0.0001f
  /** 超过该像素数则跳过滤波以省内存/耗时，仍用 [REFINED_MASK_THRESHOLD] 做二值化。 */
  private const val MAX_PIXELS_FOR_GUIDED_FILTER = 1_500_000
  private const val STICKER_SCALE = 1.14f
  private const val MIN_CUTOUT_REGION_PIXELS = 200
  private const val MIN_CUTOUT_AREA_FRACTION = 0.0012f
  /** 输出位图中，**非透明内容包围盒**相对画布宽高的最大占用比例（等比缩放，取宽高允许倍率的较小值）。 */
  private const val STICKER_SUBJECT_MAX_FILL_FRACTION = 0.95f
  /** [normalizeStickerAlphaBoundsToMaxFill] 中视为非空的最低 Alpha。 */
  private const val ALPHA_BBOX_THRESHOLD = 10
  /** 描边位图轻模糊基准；实际半径随生效宽度（设置值÷2）略增。 */
  private const val EDGE_MASK_BLUR_RADIUS_BASE_PX = 1.1f

  /**
   * @param outlineColorArgb 描边颜色；[outlineWidthPx] 为设置值 0～40，生效宽度为其一半（浮点，如 5→2.5）；为 0 时不绘制描边。
   * @return [ARGB_8888]、透明底；可能略大于原图以容纳缩放与描边；无有效前景时返回 `null`。
   */
  fun renderStickerToBitmap(
    sourceBitmap: Bitmap,
    confidence: FloatArray,
    outlineColorArgb: Int = MssMattingSettings.DEFAULT_OUTLINE_COLOR_ARGB,
    outlineWidthPx: Int = MssMattingSettings.DEFAULT_OUTLINE_WIDTH_PX,
  ): Bitmap? {
    val outlineW = MssMattingSettings.effectiveOutlineWidthRenderPx(outlineWidthPx)
    val edgeArgb = outlineColorArgb or 0xFF000000.toInt()
    val w = sourceBitmap.width
    val h = sourceBitmap.height
    val n = w * h
    if (confidence.size < n) {
      return null
    }
    if (w <= 0 || h <= 0) {
      return null
    }

    val srcPixels = IntArray(n)
    sourceBitmap.getPixels(srcPixels, 0, w, 0, 0, w, h)
    val cutoutColors = IntArray(n)
    val maskP =
      if (n <= MAX_PIXELS_FOR_GUIDED_FILTER) {
        val I = FloatArray(n) { i -> lum01FromArgb(srcPixels[i]) }
        try {
          MssGuidedFilter.filter(
            confidence,
            I,
            w,
            h,
            radius = GUIDED_FILTER_RADIUS,
            eps = GUIDED_FILTER_EPS
          )
        } catch (_: OutOfMemoryError) {
          confidence
        } catch (_: Exception) {
          confidence
        }
      } else {
        confidence
      }
    val binaryThreshold =
      if (maskP === confidence) {
        MASK_THRESHOLD
      } else {
        REFINED_MASK_THRESHOLD
      }
    val rawBinary = BooleanArray(n) { i -> maskP[i] > binaryThreshold }
    val minComponentPixels =
      max(
        MIN_CUTOUT_REGION_PIXELS,
        (n * MIN_CUTOUT_AREA_FRACTION).toInt().coerceAtLeast(1)
      )
    val binaryNoSmallBlobs = removeSmallForegroundBlobsIfNeeded(rawBinary, w, h, minComponentPixels)
    
    // 反转 mask，再次剔除小连通域，从而填补主体内部的细小孔洞（背景噪点）
    // 避免内部孔洞被当作边缘进行描边，导致出现白点
    val inverted = BooleanArray(n) { !binaryNoSmallBlobs[it] }
    val filledInverted = removeSmallForegroundBlobsIfNeeded(inverted, w, h, minComponentPixels)
    val binary = BooleanArray(n) { !filledInverted[it] }

    var minX = Int.MAX_VALUE
    var minY = Int.MAX_VALUE
    var maxX = Int.MIN_VALUE
    var maxY = Int.MIN_VALUE
    for (i in 0 until n) {
      if (binary[i]) {
        val px = srcPixels[i]
        cutoutColors[i] = px and 0x00FFFFFF or 0xFF000000.toInt()
        val x = i % w
        val y = i / w
        if (x < minX) minX = x
        if (y < minY) minY = y
        if (x > maxX) maxX = x
        if (y > maxY) maxY = y
      } else {
        cutoutColors[i] = 0
      }
    }
    if (minX == Int.MAX_VALUE) {
      return null
    }
    val stickerImageMatrix = Matrix()
    if (minX <= maxX && minY <= maxY) {
      val subCx = (minX + maxX + 1) * 0.5f
      val subCy = (minY + maxY + 1) * 0.5f
      val icx = w * 0.5f
      val icy = h * 0.5f
      stickerImageMatrix.postTranslate(icx - subCx, icy - subCy)
      stickerImageMatrix.postScale(STICKER_SCALE, STICKER_SCALE, icx, icy)
    }
    val cutoutBitmap = Bitmap.createBitmap(cutoutColors, w, h, Bitmap.Config.ARGB_8888)

    val pad = canvasPaddingForMatrixAndStroke(w, h, stickerImageMatrix, outlineW)
    val outW = w + pad.left + pad.right
    val outH = h + pad.top + pad.bottom
    val drawMatrix = Matrix(stickerImageMatrix)
    drawMatrix.postTranslate(pad.left.toFloat(), pad.top.toFloat())

    if (outlineW <= 0f) {
      val out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
      val c = Canvas(out)
      c.drawBitmap(cutoutBitmap, drawMatrix, Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true })
      cutoutBitmap.recycle()
      return normalizeStickerAlphaBoundsToMaxFill(out)
    }

    // 提取透明通道并模糊
    val alphaMask = cutoutBitmap.extractAlpha()
    val blurredAlpha = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
    val blurredCanvas = Canvas(blurredAlpha)
    // 减小模糊半径，让描边更紧实、更实心，不要有那种晕开的“发光”感
    val blurRadius = max(1f, outlineW * 0.4f)
    val blurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      maskFilter = BlurMaskFilter(blurRadius, BlurMaskFilter.Blur.NORMAL)
    }
    blurredCanvas.drawBitmap(alphaMask, drawMatrix, blurPaint)
    alphaMask.recycle()

    // 生成外侧平滑蒙版 (Outer Mask)
    val strokeBitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
    val strokeCanvas = Canvas(strokeBitmap)
    val r = android.graphics.Color.red(edgeArgb).toFloat()
    val g = android.graphics.Color.green(edgeArgb).toFloat()
    val b = android.graphics.Color.blue(edgeArgb).toFloat()
    
    // 阈值化 Alpha 通道：A' = A * 25 - 600
    // 提高乘数（25）让边缘极其锐利，完全切断半透明的“发光”过渡带
    // -600 确保外边缘紧贴，不会向外晕染
    val cmOuter = android.graphics.ColorMatrix(floatArrayOf(
      0f, 0f, 0f, 0f, r,
      0f, 0f, 0f, 0f, g,
      0f, 0f, 0f, 0f, b,
      0f, 0f, 0f, 25f, -600f
    ))
    val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      colorFilter = android.graphics.ColorMatrixColorFilter(cmOuter)
    }
    strokeCanvas.drawBitmap(blurredAlpha, 0f, 0f, outerPaint)

    // 生成内侧平滑蒙版 (Inner Mask)，并在 Outer Mask 上挖洞
    // 阈值设在 A * 25 - 4000，确保向内收缩足够多，完美吃掉原图的狗牙
    val cmInner = android.graphics.ColorMatrix(floatArrayOf(
      0f, 0f, 0f, 0f, 0f,
      0f, 0f, 0f, 0f, 0f,
      0f, 0f, 0f, 0f, 0f,
      0f, 0f, 0f, 25f, -4000f
    ))
    val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      colorFilter = android.graphics.ColorMatrixColorFilter(cmInner)
      xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_OUT)
    }
    strokeCanvas.drawBitmap(blurredAlpha, 0f, 0f, innerPaint)
    blurredAlpha.recycle()

    // 合成：原图在下，平滑圆环（描边）在上
    val finalBitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
    val finalCanvas = Canvas(finalBitmap)
    
    // 先画原图（保留原始像素，不裁剪）
    val cutoutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true }
    finalCanvas.drawBitmap(cutoutBitmap, drawMatrix, cutoutPaint)
    cutoutBitmap.recycle()

    // 再把平滑圆环盖在上面，完美遮住原图的锯齿边缘
    // 因为圆环的内外边缘都是经过高斯模糊和阈值化处理的，所以内外侧都极其光滑
    finalCanvas.drawBitmap(strokeBitmap, 0f, 0f, null)
    strokeBitmap.recycle()

    return normalizeStickerAlphaBoundsToMaxFill(finalBitmap)
  }

  private data class StickerCanvasPadding(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
  )

  /** 左/上/右/下 需在最终位图中多留出的像素，避免缩放与描边模糊被画布裁切。 */
  private fun canvasPaddingForMatrixAndStroke(
    w: Int,
    h: Int,
    stickerImageMatrix: Matrix,
    outlineW: Float,
  ): StickerCanvasPadding {
    val r = RectF(0f, 0f, w.toFloat(), h.toFloat())
    stickerImageMatrix.mapRect(r)
    val spill =
      if (outlineW <= 0f) {
        4
      } else {
        ceil(outlineW * 1.5f).toInt() + 4
      }
    val padL = max(0f, -r.left).toInt() + spill
    val padT = max(0f, -r.top).toInt() + spill
    val padR = max(0f, r.right - w).toInt() + spill
    val padB = max(0f, r.bottom - h).toInt() + spill
    return StickerCanvasPadding(padL, padT, padR, padB)
  }

  /**
   * 按 Alpha 包围盒将贴纸**内容**等比缩放，使其在宽高上不超过画布的 [STICKER_SUBJECT_MAX_FILL_FRACTION]，
   * 并居中（改的是位图像素，不是 UI 控件）。
   */
  private fun normalizeStickerAlphaBoundsToMaxFill(src: Bitmap): Bitmap {
    val cw = src.width
    val ch = src.height
    if (cw < 1 || ch < 1) {
      return src
    }
    val n = cw * ch
    val pixels = IntArray(n)
    src.getPixels(pixels, 0, cw, 0, 0, cw, ch)
    var minX = cw
    var minY = ch
    var maxX = 0
    var maxY = 0
    for (y in 0 until ch) {
      val row = y * cw
      for (x in 0 until cw) {
        if (pixels[row + x] ushr 24 > ALPHA_BBOX_THRESHOLD) {
          if (x < minX) minX = x
          if (y < minY) minY = y
          if (x > maxX) maxX = x
          if (y > maxY) maxY = y
        }
      }
    }
    if (minX > maxX) {
      return src
    }
    val bw = (maxX - minX + 1).coerceAtLeast(1)
    val bh = (maxY - minY + 1).coerceAtLeast(1)
    val limitW = cw * STICKER_SUBJECT_MAX_FILL_FRACTION
    val limitH = ch * STICKER_SUBJECT_MAX_FILL_FRACTION
    val scale = minOf(limitW / bw.toFloat(), limitH / bh.toFloat())
    if (!scale.isFinite() || scale <= 0f) {
      return src
    }
    if (abs(scale - 1f) < 1e-3f) {
      return src
    }
    val dst = Bitmap.createBitmap(cw, ch, Bitmap.Config.ARGB_8888)
    dst.eraseColor(0)
    val canvas = Canvas(dst)
    val m =
      Matrix().apply {
        postTranslate(-minX.toFloat(), -minY.toFloat())
        postScale(scale, scale)
        val sw = bw * scale
        val sh = bh * scale
        postTranslate((cw - sw) / 2f, (ch - sh) / 2f)
      }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true }
    canvas.drawBitmap(src, m, paint)
    if (!src.isRecycled) {
      src.recycle()
    }
    return dst
  }

  private fun removeSmallForegroundBlobsIfNeeded(
    binary: BooleanArray,
    w: Int,
    h: Int,
    minArea: Int
  ): BooleanArray {
    if (minArea <= 1) {
      return binary
    }
    val n = binary.size
    val out = binary.copyOf()
    val visited = BooleanArray(n)
    val stack = IntArray(n)
    val smallRegion = ArrayList<Int>(minOf(minArea + 64, 1024))
    for (start in 0 until n) {
      if (!binary[start] || visited[start]) {
        continue
      }
      smallRegion.clear()
      var sp = 0
      stack[sp++] = start
      visited[start] = true
      var largeEnough = false
      while (sp > 0) {
        val cur = stack[--sp]
        if (!largeEnough) {
          smallRegion.add(cur)
          if (smallRegion.size >= minArea) {
            largeEnough = true
            smallRegion.clear()
          }
        }
        val x = cur % w
        val y = cur / w
        for (dy in -1..1) {
          for (dx in -1..1) {
            if (dx == 0 && dy == 0) {
              continue
            }
            val nx = x + dx
            val ny = y + dy
            if (nx < 0 || ny < 0 || nx >= w || ny >= h) {
              continue
            }
            val ni = ny * w + nx
            if (binary[ni] && !visited[ni]) {
              visited[ni] = true
              stack[sp++] = ni
            }
          }
        }
      }
      if (!largeEnough) {
        for (c in smallRegion) {
          out[c] = false
        }
      }
    }
    return out
  }

}
