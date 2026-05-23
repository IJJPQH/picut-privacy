package com.sy.subject_segmentation.segmentation

import android.graphics.Bitmap
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.data.MssFavoritesRepository
import com.sy.subject_segmentation.data.MssMattingSettings
import com.sy.subject_segmentation.matting.MssViewfinderShape
import com.sy.subject_segmentation.widget.FreePanZoomImageView
import com.sy.subject_segmentation.widget.ViewfinderView

/** 智能抠图 ROI 结果：用于区分「未识别到主体」与其它失败。 */
internal sealed class MssStickerPipelineOutcome {
  class Ok(val bitmap: Bitmap) : MssStickerPipelineOutcome()

  data object NoSubject : MssStickerPipelineOutcome()

  data object Failed : MssStickerPipelineOutcome()
}

/**
 * 识别结果：仅生成贴纸位图、或写入「我的收藏」，供编辑/相机与飞入动效复用。
 */
internal object MssSegmentationPipeline {

  private const val MAX_CAMERA_SIDE_PX = 1200

  suspend fun saveStickerToFavorites(
    sticker: Bitmap,
    mould: String,
    repository: MssFavoritesRepository
  ): Boolean {
    if (sticker.isRecycled) {
      return false
    }
    return try {
      repository.saveStickerPng(sticker, mould) != null
    } catch (_: Exception) {
      false
    }
  }

  /**
   * 当取景框对应的原图 ROI 像素过少时（即用户双指将图片放得很大，框内像素不足），
   * 使用双线性插值放大裁剪出的位图至屏幕取景框的物理像素尺寸。
   * 这样导出的贴纸分辨率就能与视觉感受一致，解决「小图马赛克」问题。
   */
  private fun upscaleCroppedBitmapIfNeeded(
    cropped: Bitmap,
    viewRect: RectF,
  ): Bitmap {
    val viewW = viewRect.width().toInt()
    val viewH = viewRect.height().toInt()
    if (viewW > 0 && viewH > 0 && (cropped.width < viewW || cropped.height < viewH)) {
      try {
        val scaled = Bitmap.createScaledBitmap(cropped, viewW, viewH, true)
        if (scaled !== cropped && !cropped.isRecycled) {
          cropped.recycle()
        }
        return scaled
      } catch (_: Exception) {
        // Fallback to original cropped if OOM
      }
    }
    return cropped
  }

  /**
   * 取景框内容与预览对齐：优先用 [ViewImageMapper.tryRenderViewRectToBitmapLikePreview]；
   * 失败时回退为原图矩形裁切 + [upscaleCroppedBitmapIfNeeded]。
   */
  private fun cropViewfinderStickerSource(
    preview: FreePanZoomImageView,
    fullBitmap: Bitmap,
    viewRect: RectF,
  ): Bitmap? {
    ViewImageMapper.tryRenderViewRectToBitmapLikePreview(preview, fullBitmap, viewRect)?.let {
      return it
    }
    val roi: Rect =
      ViewImageMapper.viewRectToBitmapRect(
        preview,
        fullBitmap.width,
        fullBitmap.height,
        viewRect,
      )
    if (roi.width() < 1 || roi.height() < 1) {
      return null
    }
    return try {
      val raw = Bitmap.createBitmap(fullBitmap, roi.left, roi.top, roi.width(), roi.height())
      upscaleCroppedBitmapIfNeeded(raw, viewRect)
    } catch (_: IllegalArgumentException) {
      null
    }
  }

  /**
   * 取景框 ROI 智能抠图（U-2-Net），**不**写库；调用方须 [Bitmap.recycle] 成功的位图。
   */
  suspend fun segmentViewfinderRoiToSticker(
    preview: FreePanZoomImageView,
    viewfinder: ViewfinderView,
    fullBitmap: Bitmap,
    engine: U2NetpOnnxEngine,
    matting: MssMattingSettings,
  ): MssStickerPipelineOutcome {
    val viewRect = viewfinder.getViewRectForMapping()
    val cropped =
      cropViewfinderStickerSource(preview, fullBitmap, viewRect)
        ?: return MssStickerPipelineOutcome.Failed
    return try {
      val out = engine.runMaskToOriginalSize(cropped)
      if (out.isFailure) {
        return MssStickerPipelineOutcome.Failed
      }
      val confCrop = out.getOrNull() ?: return MssStickerPipelineOutcome.Failed
      val sticker =
        MssSaliencyStickerRenderer.renderStickerToBitmap(
          cropped,
          confCrop,
          outlineColorArgb = matting.outlineColorArgb,
          outlineWidthPx = matting.outlineWidthPx,
        )
      if (sticker == null) {
        MssStickerPipelineOutcome.NoSubject
      } else {
        MssStickerPipelineOutcome.Ok(sticker)
      }
    } catch (_: Exception) {
      MssStickerPipelineOutcome.Failed
    } finally {
      if (cropped !== fullBitmap && !cropped.isRecycled) {
        cropped.recycle()
      }
    }
  }

  /**
   * 形状蒙版：在取景框 ROI 内按形状路径裁剪（非 AI）。
   */
  suspend fun segmentViewfinderShapeToSticker(
    preview: FreePanZoomImageView,
    viewfinder: ViewfinderView,
    fullBitmap: Bitmap,
    shape: MssViewfinderShape,
  ): MssStickerPipelineOutcome {
    val viewRect = viewfinder.getViewRectForMapping()
    val cropped =
      cropViewfinderStickerSource(preview, fullBitmap, viewRect)
        ?: return MssStickerPipelineOutcome.Failed
    val finalRw = cropped.width
    val finalRh = cropped.height
    val pathBounds = RectF(0f, 0f, finalRw.toFloat(), finalRh.toFloat())
    val path: Path = buildPathForBitmapRoi(shape, pathBounds)
    return try {
      val clipped =
        clipBitmapWithPath(
          cropped,
          path,
          whiteMatteOutsideShape = shape == MssViewfinderShape.Stamp,
        ) ?: return MssStickerPipelineOutcome.Failed
      MssStickerPipelineOutcome.Ok(clipped)
    } catch (_: Exception) {
      MssStickerPipelineOutcome.Failed
    } finally {
      if (cropped !== fullBitmap && !cropped.isRecycled) {
        cropped.recycle()
      }
    }
  }

  /**
   * 与 [MssCameraViewfinderOverlay] 一致：仅对「预览上 9:13 黄虚线框」在**成片**中对应的区域
   * 做分割（[ViewImageMapper.viewRectToBitmapRectCenterCover] 映射至 JPEG 像素）。
   * [viewW]/[viewH] 为 [PreviewView] 与蒙层同尺寸；[viewfinderBoxWidthMaxPx] 与蒙层 280dp 转 px 一致。
   */
  @Suppress("SameParameterValue")
  suspend fun segmentCamera9x13ViewfinderToSticker(
    fullBitmap: Bitmap,
    viewW: Int,
    viewH: Int,
    viewfinderBoxWidthMaxPx: Float,
    matting: MssMattingSettings,
    engine: U2NetpOnnxEngine,
    mouldId: String,
    /** 与相机页 [ViewfinderView.mappingVerticalOffsetPx] 一致（负值上移）。 */
    viewfinderVerticalOffsetPx: Float = 0f,
  ): Bitmap? {
    val work = downscaleForInferenceIfNeeded(fullBitmap) ?: return null
    val workOwned = work !== fullBitmap
    val vfW = viewW.coerceAtLeast(1)
    val vfH = viewH.coerceAtLeast(1)
    val shape = com.sy.subject_segmentation.matting.mattingIdToViewfinderShape(mouldId)
    val viewRect: RectF =
      if (viewW > 0 && viewH > 0 && viewfinderBoxWidthMaxPx > 0f) {
        when (shape) {
          com.sy.subject_segmentation.matting.MssViewfinderShape.Stamp -> {
            val canvasWidth = viewW.toFloat()
            val canvasHeight = viewH.toFloat()
            val w = canvasWidth * matting.frameScale
            val h = w * 1.25f
            val cx = canvasWidth / 2f
            val cy = canvasHeight / 2f
            RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
          }
          com.sy.subject_segmentation.matting.MssViewfinderShape.SmartRect -> {
            ViewImageMapper.viewfinderRect9x13InView(
              viewW,
              viewH,
              viewfinderBoxWidthMaxPx,
              matting.frameScale,
            )
          }
          else -> {
            val canvasWidth = viewW.toFloat()
            val canvasHeight = viewH.toFloat()
            val maxWAllowed = minOf(viewfinderBoxWidthMaxPx, canvasWidth)
            val wMaxByHeight = canvasHeight * 9f / 13f
            val baseW = minOf(maxWAllowed, wMaxByHeight)
            val w = baseW * matting.frameScale
            val cx = canvasWidth / 2f
            val cy = canvasHeight / 2f
            RectF(cx - w / 2f, cy - w / 2f, cx + w / 2f, cy + w / 2f)
          }
        }
      } else {
        RectF()
      }
    if (viewRect.width() > 0f && viewRect.height() > 0f && viewfinderVerticalOffsetPx != 0f) {
      viewRect.offset(0f, viewfinderVerticalOffsetPx)
    }
    val roi: Rect =
      if (viewRect.width() > 0f && viewRect.height() > 0f) {
        ViewImageMapper.viewRectToBitmapRectCenterCover(
          vfW,
          vfH,
          work.width,
          work.height,
          viewRect
        )
      } else {
        ViewImageMapper.centerRect9x13InBitmap(work.width, work.height)
      }
    val rw = roi.width()
    val rh = roi.height()
    if (rw < 1 || rh < 1) {
      if (workOwned && !work.isRecycled) {
        work.recycle()
      }
      return null
    }
    val cropped: Bitmap =
      try {
        Bitmap.createBitmap(work, roi.left, roi.top, rw, rh)
      } catch (_: IllegalArgumentException) {
        if (workOwned && !work.isRecycled) {
          work.recycle()
        }
        return null
      }
    return try {
      val shape = com.sy.subject_segmentation.matting.mattingIdToViewfinderShape(mouldId)
      if (shape == com.sy.subject_segmentation.matting.MssViewfinderShape.SmartRect) {
        val out = engine.runMaskToOriginalSize(cropped)
        if (out.isFailure) {
          return null
        }
        val confCrop = out.getOrNull() ?: return null
        MssSaliencyStickerRenderer.renderStickerToBitmap(
          cropped,
          confCrop,
          outlineColorArgb = matting.outlineColorArgb,
          outlineWidthPx = matting.outlineWidthPx,
        )
      } else {
        val pathBounds = RectF(0f, 0f, rw.toFloat(), rh.toFloat())
        val path: Path = buildPathForBitmapRoi(shape, pathBounds)
        clipBitmapWithPath(
          cropped,
          path,
          whiteMatteOutsideShape = shape == com.sy.subject_segmentation.matting.MssViewfinderShape.Stamp,
        )
      }
    } catch (_: Exception) {
      null
    } finally {
      if (cropped !== work && !cropped.isRecycled) {
        cropped.recycle()
      }
      if (workOwned && !work.isRecycled) {
        work.recycle()
      }
    }
  }

  /**
   * 全图推理，**不**写库；调用方须回收 [source]（若非降采样原图则仅回收降采样图由本方法完成）。
   */
  suspend fun segmentFullImageToSticker(
    source: Bitmap,
    engine: U2NetpOnnxEngine,
    matting: MssMattingSettings = MssMattingSettings(),
  ): Bitmap? {
    val work = downscaleForInferenceIfNeeded(source) ?: return null
    val workOwned = work !== source
    return try {
      val out = engine.runMaskToOriginalSize(work)
      if (out.isFailure) {
        return null
      }
      val conf = out.getOrNull() ?: return null
      MssSaliencyStickerRenderer.renderStickerToBitmap(
        work,
        conf,
        outlineColorArgb = matting.outlineColorArgb,
        outlineWidthPx = matting.outlineWidthPx,
      )
    } catch (_: Exception) {
      null
    } finally {
      if (workOwned && !work.isRecycled) {
        work.recycle()
      }
    }
  }

  /**
   * 全图识别并保存。若发生降采样，贴纸以工作图分辨率为准；降采样图由本方法回收。
   */
  suspend fun segmentFullImageAndSave(
    source: Bitmap,
    engine: U2NetpOnnxEngine,
    mould: String,
    repository: MssFavoritesRepository
  ): Boolean {
    val sticker = segmentFullImageToSticker(source, engine) ?: return false
    return try {
      saveStickerToFavorites(sticker, mould, repository)
    } finally {
      if (!sticker.isRecycled) {
        sticker.recycle()
      }
    }
  }

  private fun downscaleForInferenceIfNeeded(full: Bitmap): Bitmap? {
    val w = full.width
    val h = full.height
    if (w <= 0 || h <= 0) {
      return null
    }
    val maxSide = maxOf(w, h)
    if (maxSide <= MAX_CAMERA_SIDE_PX) {
      return full
    }
    val scale = MAX_CAMERA_SIDE_PX.toFloat() / maxSide
    val nw = (w * scale).toInt().coerceAtLeast(1)
    val nh = (h * scale).toInt().coerceAtLeast(1)
    return try {
      Bitmap.createScaledBitmap(full, nw, nh, true)
    } catch (_: Exception) {
      null
    }
  }
}
