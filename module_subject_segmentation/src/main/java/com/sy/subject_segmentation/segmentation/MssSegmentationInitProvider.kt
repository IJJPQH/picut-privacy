package com.sy.subject_segmentation.segmentation

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri

/**
 * 在 Application 启动早期初始化 [MssU2NetEngineHolder]，不依赖各 Activity 的创建顺序。
 */
class MssSegmentationInitProvider : ContentProvider() {

  override fun onCreate(): Boolean {
    val c = context ?: return true
    MssU2NetEngineHolder.init(c)
    return true
  }

  override fun query(
    uri: Uri,
    projection: Array<out String>?,
    selection: String?,
    selectionArgs: Array<out String>?,
    sortOrder: String?,
  ): Cursor? = null

  override fun getType(uri: Uri): String? = null

  override fun insert(uri: Uri, values: ContentValues?): Uri? = null

  override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

  override fun update(
    uri: Uri,
    values: ContentValues?,
    selection: String?,
    selectionArgs: Array<out String>?,
  ): Int = 0
}
