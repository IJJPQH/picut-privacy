package com.sy.subject_segmentation.camera

import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.sy.subject_segmentation.util.MssLog
import java.io.File
import java.util.concurrent.Executor

/**
 * CameraX 预览与拍照绑定；与界面解耦，便于在 [androidx.compose.ui.viewinterop.AndroidView] 中挂接 [PreviewView]。
 */
internal class MssCameraXBinder(
  private val activity: AppCompatActivity,
) {
  private var imageCapture: ImageCapture? = null

  fun bind(previewView: PreviewView) {
    val future = ProcessCameraProvider.getInstance(activity)
    future.addListener(
      {
        val cameraProvider = future.get()
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        val capture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
        imageCapture = capture
        try {
          cameraProvider.unbindAll()
          cameraProvider.bindToLifecycle(
            activity,
            CameraSelector.DEFAULT_BACK_CAMERA,
            preview,
            capture,
          )
        } catch (e: Exception) {
          MssLog.e("MssCameraXBinder", e)
        }
      },
      ContextCompat.getMainExecutor(activity),
    )
  }

  fun unbind() {
    try {
      val future = ProcessCameraProvider.getInstance(activity)
      future.get().unbindAll()
    } catch (e: Exception) {
      MssLog.e("MssCameraXBinder unbind", e)
    }
    imageCapture = null
  }

  fun takePhoto(
    outputJpeg: File,
    lightExecutor: Executor,
    onResult: (Result<Unit>) -> Unit,
  ) {
    val ic = imageCapture
    if (ic == null) {
      onResult(Result.failure(IllegalStateException("camera not ready")))
      return
    }
    val options = ImageCapture.OutputFileOptions.Builder(outputJpeg).build()
    val main = ContextCompat.getMainExecutor(activity)
    ic.takePicture(
      options,
      lightExecutor,
      object : ImageCapture.OnImageSavedCallback {
        override fun onImageSaved(@Suppress("unused") output: ImageCapture.OutputFileResults) {
          main.execute { onResult(Result.success(Unit)) }
        }

        override fun onError(e: ImageCaptureException) {
          MssLog.e("takePhoto", e)
          main.execute { onResult(Result.failure(e)) }
        }
      },
    )
  }
}
