package com.sy.subject_segmentation.camera

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.sy.subject_segmentation.util.MssLog
import java.io.File
import java.io.FileInputStream

/** 将私有目录 PNG 复制到系统相册。 */
internal object MssPngToMediaStore {

  fun insertPngFromFile(context: Context, pngFile: File): Uri? {
    if (!pngFile.exists() || pngFile.length() == 0L) {
      return null
    }
    val name = "artstamp_fav_${System.currentTimeMillis()}.png"
    val values =
      ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, name)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ArtStamp")
          put(MediaStore.Images.Media.IS_PENDING, 1)
        }
      }
    val collection =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
      } else {
        @Suppress("DEPRECATION")
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI
      }
    val resolver = context.applicationContext.contentResolver
    val uri = resolver.insert(collection, values) ?: return null
    return try {
      val out = resolver.openOutputStream(uri) ?: return null
      out.use { o -> FileInputStream(pngFile).use { it.copyTo(o) } }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
      }
      uri
    } catch (e: Exception) {
      MssLog.e("insertPng", e)
      try {
        resolver.delete(uri, null, null)
      } catch (_: Exception) { }
      null
    }
  }
}
