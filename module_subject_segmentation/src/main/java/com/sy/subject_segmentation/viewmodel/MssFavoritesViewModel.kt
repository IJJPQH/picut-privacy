package com.sy.subject_segmentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.camera.MssPngToMediaStore
import com.sy.subject_segmentation.data.MssFavoriteItem
import com.sy.subject_segmentation.data.MssFavoritesRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class MssFavoritesDateSection(
  val label: String,
  val items: List<MssFavoriteItem>,
)

internal data class MssFavoritesUiState(
  val sections: List<MssFavoritesDateSection> = emptyList(),
  val flatOrder: List<Long> = emptyList(),
  val selection: Set<Long> = emptySet(),
  val selectionMode: Boolean = false,
  /** 首次进入页面拉取列表完成前为 true */
  val initialLoading: Boolean = true,
)

/** 全屏左右滑动详情的数据（与列表同源顺序）。 */
internal data class MssFavoriteDetailSession(
  val items: List<MssFavoriteItem>,
  val initialPage: Int,
)

internal class MssFavoritesViewModel(
  app: Application,
) : AndroidViewModel(app) {

  private val repository by lazy { MssFavoritesRepository(app) }
  private val _state = MutableStateFlow(MssFavoritesUiState())
  val state: StateFlow<MssFavoritesUiState> = _state.asStateFlow()

  private val _detail = MutableStateFlow<MssFavoriteDetailSession?>(null)
  val detail: StateFlow<MssFavoriteDetailSession?> = _detail.asStateFlow()

  init {
    refresh()
  }

  fun openDetail(itemId: Long) {
    val flat = _state.value.sections.flatMap { it.items }
    val idxMem = flat.indexOfFirst { it.id == itemId }
    if (idxMem >= 0) {
      _detail.value = MssFavoriteDetailSession(items = flat, initialPage = idxMem)
      return
    }
    viewModelScope.launch(Dispatchers.IO) {
      val list = repository.listSortedNewestFirst()
      val idx = list.indexOfFirst { it.id == itemId }
      if (idx < 0) {
        return@launch
      }
      withContext(Dispatchers.Main) {
        _detail.value = MssFavoriteDetailSession(items = list, initialPage = idx)
      }
    }
  }

  fun closeDetail() {
    _detail.value = null
  }

  /**
   * 删除当前浏览项，并调整页码；[currentPageIndex] 为 Pager 当前页下标（删除前）。
   */
  fun deleteInDetail(
    itemId: Long,
    currentPageIndex: Int,
    onResult: (String) -> Unit,
  ) {
    viewModelScope.launch(Dispatchers.IO) {
      val ok = repository.deleteById(itemId)
      withContext(Dispatchers.Main) {
        if (ok) {
          val d = _detail.value
          if (d != null) {
            val remain = d.items.filter { it.id != itemId }
            if (remain.isEmpty()) {
              _detail.value = null
            } else {
              val newPage = currentPageIndex.coerceIn(0, remain.lastIndex)
              _detail.value = MssFavoriteDetailSession(remain, newPage)
            }
          }
          refresh()
          onResult(
            getApplication<Application>().getString(R.string.mss_favorite_detail_deleted)
          )
        } else {
          onResult(
            getApplication<Application>().getString(R.string.mss_favorite_detail_delete_failed)
          )
        }
      }
    }
  }

  fun exportInDetail(
    itemId: Long,
    onResult: (String) -> Unit,
  ) {
    val app = getApplication<Application>()
    viewModelScope.launch(Dispatchers.IO) {
      val f = repository.getFileById(itemId) ?: run {
        withContext(Dispatchers.Main) {
          onResult(app.getString(R.string.mss_favorite_detail_file_missing))
        }
        return@launch
      }
      val uri = MssPngToMediaStore.insertPngFromFile(app, f)
      withContext(Dispatchers.Main) {
        onResult(
          if (uri != null) {
            app.getString(R.string.mss_favorite_detail_exported)
          } else {
            app.getString(R.string.mss_favorite_detail_export_failed)
          }
        )
      }
    }
  }

  fun refresh() {
    viewModelScope.launch(Dispatchers.Default) {
      if (_state.value.initialLoading) {
        kotlinx.coroutines.delay(250) // 延迟等待进场动画结束，避免初次排版和 IO 抢占主线程导致动画冻结
      }
      val list = withContext(Dispatchers.IO) {
        repository.listSortedNewestFirst()
      }
      val sections = buildSections(list)
      val order = list.map { it.id }
      withContext(Dispatchers.Main) {
        val newIds = list.map { it.id }.toSet()
        _state.update { old ->
          val keep = old.selection.filter { id -> id in newIds }.toSet()
          // 保留编辑态：全不选(取消全选)时仍可能处于 selectionMode；仅当已选项从数据中消失时退出
          val stillInMode =
            old.selectionMode &&
              (keep.isNotEmpty() || old.selection.isEmpty())
          old.copy(
            sections = sections,
            flatOrder = order,
            selection = keep,
            selectionMode = stillInMode,
            initialLoading = false,
          )
        }
      }
    }
  }

  private fun buildSections(flat: List<MssFavoriteItem>): List<MssFavoritesDateSection> {
    if (flat.isEmpty()) {
      return emptyList()
    }
    val map = linkedMapOf<Long, MutableList<MssFavoriteItem>>()
    val cal = Calendar.getInstance()
    for (item in flat) {
      cal.timeInMillis = item.createdAtMillis
      cal.set(Calendar.HOUR_OF_DAY, 0)
      cal.set(Calendar.MINUTE, 0)
      cal.set(Calendar.SECOND, 0)
      cal.set(Calendar.MILLISECOND, 0)
      val start = cal.timeInMillis
      map.getOrPut(start) { mutableListOf() }.add(item)
    }

    val startToday = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val startYesterday = Calendar.getInstance().apply {
      timeInMillis = startToday
      add(Calendar.DAY_OF_MONTH, -1)
    }.timeInMillis

    val dateFormat = SimpleDateFormat("yyyy年M月d日", Locale.CHINA)

    return map.map { (start, items) ->
      val label = when (start) {
        startToday -> "今天"
        startYesterday -> "昨天"
        else -> dateFormat.format(Date(start))
      }
      MssFavoritesDateSection(
        label = label,
        items = items,
      )
    }
  }

  fun enterSelectionWith(id: Long) {
    _state.update {
      it.copy(
        selectionMode = true,
        selection = it.selection + id,
      )
    }
  }

  fun toggleSelect(id: Long) {
    _state.update { s ->
      if (!s.selectionMode) {
        return@update s
      }
      val set = s.selection.toMutableSet()
      if (id in set) {
        set.remove(id)
      } else {
        set.add(id)
      }
      s.copy(
        selection = set,
        selectionMode = s.selectionMode,
      )
    }
  }

  fun selectAll() {
    _state.update { s ->
      s.copy(
        selectionMode = true,
        selection = s.flatOrder.toSet(),
      )
    }
  }

  /** 多选时在全选与取消全选之间切换。 */
  fun toggleSelectAll() {
    _state.update { s ->
      if (!s.selectionMode) {
        return@update s
      }
      val n = s.flatOrder.size
      if (n == 0) {
        return@update s
      }
      val allSelected = s.selection.size == n
      s.copy(
        selection = if (allSelected) emptySet() else s.flatOrder.toSet()
      )
    }
  }

  /** 进入多选，尚未勾选任何项（由右上角「编辑」使用）。 */
  fun enterSelectionMode() {
    _state.update { it.copy(selectionMode = true, selection = emptySet()) }
  }

  /** 仍停留在编辑/多选态，仅清空已选。 */
  fun deselectAll() {
    _state.update { s ->
      if (!s.selectionMode) {
        return@update s
      }
      s.copy(selection = emptySet())
    }
  }

  fun exitSelectionMode() {
    _state.update {
      it.copy(
        selectionMode = false,
        selection = emptySet(),
      )
    }
  }

  fun addToSelection(ids: Set<Long>) {
    if (ids.isEmpty()) {
      return
    }
    _state.update { s ->
      s.copy(
        selectionMode = true,
        selection = s.selection + ids,
      )
    }
  }

  fun deleteSelected(
    onDone: (String) -> Unit,
  ) {
    val sel = _state.value.selection
    if (sel.isEmpty()) {
      onDone("未选择")
      return
    }
    viewModelScope.launch(Dispatchers.IO) {
      var n = 0
      for (id in sel) {
        if (repository.deleteById(id)) {
          n++
        }
      }
      withContext(Dispatchers.Main) {
        _state.update {
          it.copy(
            selection = emptySet(),
            selectionMode = false,
          )
        }
        refresh()
        onDone("已删除 $n 项")
      }
    }
  }

  fun exportSelected(
    onResult: (String) -> Unit,
  ) {
    val app = getApplication<Application>()
    val sel = _state.value.selection
    if (sel.isEmpty()) {
      onResult("未选择")
      return
    }
    viewModelScope.launch(Dispatchers.IO) {
      var n = 0
      for (id in sel) {
        val f = repository.getFileById(id) ?: continue
        if (MssPngToMediaStore.insertPngFromFile(app, f) != null) {
          n++
        }
      }
      withContext(Dispatchers.Main) {
        onResult("已导出 $n 项到相册")
      }
    }
  }
}
