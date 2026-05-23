package com.sy.subject_segmentation.data

import android.content.Context
import com.sy.subject_segmentation.segmentation.MSS_U2NET_HIGH_FULL_URL
import com.sy.subject_segmentation.util.MssLog
import java.io.BufferedOutputStream
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * 高精度 U2Net ONNX 缓存与下载（[MSS_U2NET_HIGH_FULL_URL]，当前工程指向 **FP32** 全量模型）。
 */
internal object MssU2NetHighPrecisionModel {

  private const val LOCAL_NAME = "u2net.onnx"
  private const val MIN_VALID_BYTES = 10L * 1024L * 1024L
  private const val DOWNLOAD_ATTEMPTS = 4
  private val USER_AGENT =
    "Mozilla/5.0 (Linux; Android 12; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

  fun targetFile(context: Context): File {
    val dir = File(context.applicationContext.filesDir, "models").apply { mkdirs() }
    return File(dir, LOCAL_NAME)
  }

  fun isDownloaded(context: Context): Boolean {
    val f = targetFile(context)
    return f.isFile && f.length() >= MIN_VALID_BYTES
  }

  /**
   * 删除原模型与所有旁路优化缓存（`u2net.onnx.opt-*.onnx`），用于换源/重下时确保不复用旧优化结果。
   */
  fun deleteAll(context: Context) {
    val target = targetFile(context)
    val dir = target.parentFile ?: return
    try {
      if (target.isFile) {
        target.delete()
      }
    } catch (_: Throwable) {
    }
    val name = target.name
    val children = dir.listFiles() ?: return
    for (child in children) {
      val n = child.name
      if (n.startsWith("$name.opt-") && n.endsWith(".onnx")) {
        try {
          child.delete()
        } catch (_: Throwable) {
        }
      }
    }
  }

  /**
   * @param onProgress 0..1 已确定进度；负数表示总长度未知，仅表示「进行中」。
   */
  suspend fun downloadIfMissing(
    context: Context,
    onProgress: (Float) -> Unit,
  ) = withContext(Dispatchers.IO) {
    if (isDownloaded(context)) {
      withContext(Dispatchers.Main) { onProgress(1f) }
      return@withContext
    }
    val file = targetFile(context)
    file.parentFile?.mkdirs()
    val tmp = File(file.parentFile, "$LOCAL_NAME.download")
    if (tmp.exists()) {
      tmp.delete()
    }
    var lastError: Throwable? = null
    repeat(DOWNLOAD_ATTEMPTS) { attempt ->
      if (attempt > 0) {
        delay(1000L * attempt)
        MssLog.w("u2net download retry ${attempt + 1}/$DOWNLOAD_ATTEMPTS")
        if (tmp.exists()) {
          tmp.delete()
        }
      }
      try {
        streamDownloadToTmp(tmp, onProgress)
        withContext(Dispatchers.Main) {
          onProgress(1f)
        }
        if (!tmp.renameTo(file)) {
          throw IOException("rename tmp failed")
        }
        if (!isDownloaded(context)) {
          throw IOException("downloaded file too small or missing")
        }
        return@withContext
      } catch (t: Throwable) {
        lastError = t
        MssLog.e("u2net download attempt ${attempt + 1} failed", t)
        try {
          if (tmp.exists()) {
            tmp.delete()
          }
        } catch (_: Throwable) { }
        if (attempt == DOWNLOAD_ATTEMPTS - 1) {
          throw lastError ?: t
        }
      }
    }
  }

  private suspend fun streamDownloadToTmp(
    tmp: File,
    onProgress: (Float) -> Unit,
  ) {
    val conn = openDownloadConnection()
    try {
      conn.connect()
      val code = conn.responseCode
      if (code !in 200..299) {
        val err =
          conn.errorStream?.bufferedReader()?.use { it.readText() }?.take(500) ?: ""
        throw IOException("HTTP $code $err")
      }
      val total = conn.contentLengthLong.takeIf { it > 0 } ?: -1L
      var lastDeterminateEmitted = -1f
      var lastChunkBytesForIndeterminate = 0L
      conn.inputStream.use { input ->
        BufferedOutputStream(tmp.outputStream(), 256 * 1024).use { out ->
          val buf = ByteArray(64 * 1024)
          var done = 0L
          var n: Int
          while (input.read(buf).also { n = it } != -1) {
            out.write(buf, 0, n)
            done += n
            if (total > 0) {
              val p = (done.toFloat() / total.toFloat()).coerceIn(0f, 1f)
              if (p >= lastDeterminateEmitted + 0.02f || done >= total) {
                lastDeterminateEmitted = p
                withContext(Dispatchers.Main) {
                  onProgress(p)
                }
              }
            } else {
              if (done - lastChunkBytesForIndeterminate >= 256 * 1024) {
                lastChunkBytesForIndeterminate = done
                withContext(Dispatchers.Main) {
                  onProgress(-1f)
                }
              }
            }
          }
        }
      }
    } finally {
      conn.disconnect()
    }
  }

  private fun openDownloadConnection(): HttpURLConnection {
    val conn = URL(MSS_U2NET_HIGH_FULL_URL).openConnection() as HttpURLConnection
    conn.connectTimeout = 45_000
    conn.readTimeout = 600_000
    conn.requestMethod = "GET"
    conn.instanceFollowRedirects = true
    conn.setRequestProperty("User-Agent", USER_AGENT)
    conn.setRequestProperty("Accept", "*/*")
    conn.setRequestProperty("Accept-Encoding", "identity")
    conn.setRequestProperty("Connection", "close")
    conn.useCaches = false
    return conn
  }
}
