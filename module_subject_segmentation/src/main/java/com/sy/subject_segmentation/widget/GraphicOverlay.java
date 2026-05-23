package com.sy.subject_segmentation.widget;

import static java.lang.Math.max;
import static java.lang.Math.min;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * A view which renders a series of custom graphics to be overlayed on top of an associated preview
 * (i.e. the camera preview or still image), copied from the vision-quickstart app module.
 */
public class GraphicOverlay extends View {
  private final Object lock = new Object();
  private final List<Graphic> graphics = new ArrayList<>();
  private final Matrix transformationMatrix = new Matrix();

  private int imageWidth;
  private int imageHeight;
  private float scaleFactor = 1.0f;
  private float postScaleWidthOffset;
  private float postScaleHeightOffset;
  private boolean isImageFlipped;
  private boolean needUpdateTransformation = true;
  /**
   * 非 null 时（如 [com.sy.subject_segmentation.widget.FreePanZoomImageView]）叠层与 [ImageView] 的 imageMatrix
   * 一致，以支持平移/缩放后仍与 ROI 对齐。
   */
  @Nullable private ImageView imageMatrixSource;

  public abstract static class Graphic {
    private GraphicOverlay overlay;

    public Graphic(GraphicOverlay overlay) {
      this.overlay = overlay;
    }

    public abstract void draw(Canvas canvas);

    protected void drawRect(
        Canvas canvas, float left, float top, float right, float bottom, Paint paint) {
      canvas.drawRect(left, top, right, bottom, paint);
    }

    protected void drawText(Canvas canvas, String text, float x, float y, Paint paint) {
      canvas.drawText(text, x, y, paint);
    }

    public float scale(float imagePixel) {
      return imagePixel * overlay.scaleFactor;
    }

    public Context getApplicationContext() {
      return overlay.getContext().getApplicationContext();
    }

    public boolean isImageFlipped() {
      return overlay.isImageFlipped;
    }

    public float translateX(float x) {
      if (overlay.isImageFlipped) {
        return overlay.getWidth() - (scale(x) - overlay.postScaleWidthOffset);
      } else {
        return scale(x) - overlay.postScaleWidthOffset;
      }
    }

    public float translateY(float y) {
      return scale(y) - overlay.postScaleHeightOffset;
    }

    public Matrix getTransformationMatrix() {
      return overlay.transformationMatrix;
    }

    public void postInvalidate() {
      overlay.postInvalidate();
    }

    public void updatePaintColorByZValue(
        Paint paint,
        Canvas canvas,
        boolean visualizeZ,
        boolean rescaleZForVisualization,
        float zInImagePixel,
        float zMin,
        float zMax) {
      if (!visualizeZ) {
        return;
      }

      float zLowerBoundInScreenPixel;
      float zUpperBoundInScreenPixel;

      if (rescaleZForVisualization) {
        zLowerBoundInScreenPixel = min(-0.001f, scale(zMin));
        zUpperBoundInScreenPixel = max(0.001f, scale(zMax));
      } else {
        float defaultRangeFactor = 1f;
        zLowerBoundInScreenPixel = -defaultRangeFactor * canvas.getWidth();
        zUpperBoundInScreenPixel = defaultRangeFactor * canvas.getWidth();
      }

      float zInScreenPixel = scale(zInImagePixel);

      if (zInScreenPixel < 0) {
        int v = (int) (zInScreenPixel / zLowerBoundInScreenPixel * 255);
        v = max(0, min(255, v));
        paint.setARGB(255, 255, 255 - v, 255 - v);
      } else {
        int v = (int) (zInScreenPixel / zUpperBoundInScreenPixel * 255);
        v = max(0, min(255, v));
        paint.setARGB(255, 255 - v, 255 - v, 255);
      }
    }
  }

  public GraphicOverlay(Context context, AttributeSet attrs) {
    super(context, attrs);
    addOnLayoutChangeListener(
        (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
            needUpdateTransformation = true);
  }

  public void clear() {
    synchronized (lock) {
      graphics.clear();
    }
    postInvalidate();
  }

  public void add(Graphic graphic) {
    synchronized (lock) {
      graphics.add(graphic);
    }
  }

  public void remove(Graphic graphic) {
    synchronized (lock) {
      graphics.remove(graphic);
    }
    postInvalidate();
  }

  public void setImageSourceInfo(int imageWidth, int imageHeight, boolean isFlipped) {
    if (imageWidth <= 0) {
      throw new IllegalStateException("image width must be positive");
    }
    if (imageHeight <= 0) {
      throw new IllegalStateException("image height must be positive");
    }
    synchronized (lock) {
      this.imageWidth = imageWidth;
      this.imageHeight = imageHeight;
      this.isImageFlipped = isFlipped;
      needUpdateTransformation = true;
    }
    postInvalidate();
  }

  public int getImageWidth() {
    return imageWidth;
  }

  public int getImageHeight() {
    return imageHeight;
  }

  public void setImageMatrixSource(@Nullable ImageView source) {
    this.imageMatrixSource = source;
    needUpdateTransformation = true;
  }

  /** 图片矩阵变化时（预览缩放/拖动）调用，重算叠层。 */
  public void markImageTransformDirty() {
    needUpdateTransformation = true;
    postInvalidate();
  }

  private void updateTransformationIfNeeded() {
    if (imageWidth <= 0 || imageHeight <= 0) {
      return;
    }
    if (imageMatrixSource != null) {
      float[] v = new float[9];
      if (imageMatrixSource.getImageMatrix() != null) {
        imageMatrixSource.getImageMatrix().getValues(v);
        transformationMatrix.set(imageMatrixSource.getImageMatrix());
      } else {
        transformationMatrix.reset();
        v[Matrix.MSCALE_X] = 1f;
        v[Matrix.MSCALE_Y] = 1f;
      }
      float sx = Math.abs(v[Matrix.MSCALE_X]);
      float sy = Math.abs(v[Matrix.MSCALE_Y]);
      float s = max(sx, sy);
      scaleFactor = s > 1e-6f ? s : 1f;
      postScaleWidthOffset = 0;
      postScaleHeightOffset = 0;
      return;
    }
    if (!needUpdateTransformation) {
      return;
    }
    float viewAspectRatio = (float) getWidth() / getHeight();
    float imageAspectRatio = (float) imageWidth / imageHeight;
    postScaleWidthOffset = 0;
    postScaleHeightOffset = 0;
    if (viewAspectRatio > imageAspectRatio) {
      scaleFactor = (float) getWidth() / imageWidth;
      postScaleHeightOffset = ((float) getWidth() / imageAspectRatio - getHeight()) / 2;
    } else {
      scaleFactor = (float) getHeight() / imageHeight;
      postScaleWidthOffset = ((float) getHeight() * imageAspectRatio - getWidth()) / 2;
    }

    transformationMatrix.reset();
    transformationMatrix.setScale(scaleFactor, scaleFactor);
    transformationMatrix.postTranslate(-postScaleWidthOffset, -postScaleHeightOffset);

    if (isImageFlipped) {
      transformationMatrix.postScale(-1f, 1f, getWidth() / 2f, getHeight() / 2f);
    }

    needUpdateTransformation = false;
  }

  @Override
  protected void onDraw(Canvas canvas) {
    super.onDraw(canvas);

    synchronized (lock) {
      updateTransformationIfNeeded();

      for (Graphic graphic : graphics) {
        graphic.draw(canvas);
      }
    }
  }
}
