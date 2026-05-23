package com.sy.subject_segmentation.data

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream

/**
 * 收藏：PNG 在 [Context.getFilesDir]/[DIR_NAME]，元数据在 Room [MssFavoritesDatabase]。
 */
internal class MssFavoritesRepository(context: Context) {

  private val appContext = context.applicationContext
  private val dir: File =
    File(appContext.filesDir, DIR_NAME).apply { mkdirs() }
  private val dao: MssFavoriteDao = MssFavoritesDatabase.getInstance(appContext).dao()

  /**
   * 写入 PNG 后插入 [MssFavoriteEntity]；[mould] 为模具标识
   */
  suspend fun saveStickerPng(
    bitmap: Bitmap,
    mould: String = "SmartCutout",
  ): MssFavoriteItem? {
    if (bitmap.isRecycled) {
      return null
    }
    val name = "fav_${System.currentTimeMillis()}.png"
    val f = File(dir, name)
    val ts = System.currentTimeMillis()
    return try {
      FileOutputStream(f).use { o ->
        if (!bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, o)) {
          f.delete()
          return null
        }
      }
      val id =
        dao.insert(
          MssFavoriteEntity(
            filePath = f.absolutePath,
            timestamp = ts,
            mould = mould,
          )
        )
      MssFavoriteItem(
        id = id,
        file = f,
        createdAtMillis = ts,
        mould = mould,
      )
    } catch (_: Exception) {
      try {
        f.delete()
      } catch (_: Exception) { }
      null
    }
  }

  suspend fun listSortedNewestFirst(): List<MssFavoriteItem> {
    return dao.getAllOrderByNewest()
      .map { e -> entityToItem(e) }
  }

  private fun entityToItem(e: MssFavoriteEntity): MssFavoriteItem {
    return MssFavoriteItem(
      id = e.id,
      file = File(e.filePath),
      createdAtMillis = e.timestamp,
      mould = e.mould,
    )
  }

  suspend fun deleteById(id: Long): Boolean {
    val e = dao.getById(id) ?: return false
    val f = File(e.filePath)
    return try {
      if (f.isFile) {
        f.delete()
      }
      dao.deleteById(id) > 0
    } catch (_: Exception) {
      false
    }
  }

  suspend fun getFileById(id: Long): File? {
    val e = dao.getById(id) ?: return null
    val f = File(e.filePath)
    return if (f.isFile) f else null
  }

  companion object {
    private const val DIR_NAME = "mss_favorites"
  }
}
