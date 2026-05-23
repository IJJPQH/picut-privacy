package com.sy.subject_segmentation.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sy.subject_segmentation.data.MssMattingSettings
import com.sy.subject_segmentation.data.MssMattingSettingsStore
import com.sy.subject_segmentation.data.MssModelPrecision
import com.sy.subject_segmentation.data.MssModelPrecisionStore
import com.sy.subject_segmentation.data.MssU2NetHighPrecisionModel
import com.sy.subject_segmentation.matting.MssMattingMould
import com.sy.subject_segmentation.segmentation.MssU2NetEngineHolder
import com.sy.subject_segmentation.ui.navigation.MssAppRoute
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 可组合界面状态（路由 + 是否可点「识别」），与
 * [com.sy.subject_segmentation.SubjectSegmentationActivity] 内图片/引擎等非 Compose 资源分离。
 */
internal class MssSegmentationViewModel(application: Application) : AndroidViewModel(application) {

  private companion object {
    /** 通用功能底栏 Tab 最大索引（0〜4） */
    private const val WorkbenchToolTabLastIndex = 4
  }

  private val _uiState = MutableStateFlow(
    MssUiState(
      modelPrecision = MssModelPrecisionStore.read(application),
      matting = MssMattingSettingsStore.read(application),
    )
  )
  val uiState: StateFlow<MssUiState> = _uiState.asStateFlow()

  private val _modelDownloadUi = MutableStateFlow<MssModelDownloadUi>(MssModelDownloadUi.Hidden)
  val modelDownloadUi: StateFlow<MssModelDownloadUi> = _modelDownloadUi.asStateFlow()

  private val _userMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val userMessages: SharedFlow<String> = _userMessages.asSharedFlow()

  /** 飞入动画用贴纸位图；动画结束由 Overlay 回调 [clearFlySticker]。 */
  private val _flySticker = MutableStateFlow<Bitmap?>(null)
  val flySticker: StateFlow<Bitmap?> = _flySticker.asStateFlow()

  /** 顶栏「我的收藏 / 相册」图标在窗口中的范围，用于抛物线终点。 */
  private val _favoritesTargetInWindow = MutableStateFlow<MssWindowRect?>(null)
  val favoritesTargetInWindow: StateFlow<MssWindowRect?> = _favoritesTargetInWindow.asStateFlow()

  /**
   * 每次识别并写入「我的收藏」成功 +1；[onEvent] 进入收藏页时清零。
   */
  private val _favoritesUnreadCount = MutableStateFlow(0)
  val favoritesUnreadCount: StateFlow<Int> = _favoritesUnreadCount.asStateFlow()

  fun setFavoritesTargetInWindow(rect: MssWindowRect?) {
    _favoritesTargetInWindow.value = rect
  }

  fun incrementFavoritesUnread() {
    _favoritesUnreadCount.update { c -> (c + 1).coerceAtMost(999) }
  }

  private fun clearFavoritesUnread() {
    _favoritesUnreadCount.value = 0
  }

  fun startFlySticker(bitmap: Bitmap) {
    scheduleRecycle(_flySticker.value)
    _flySticker.value = bitmap
  }

  /** 飞入动效播完或界面退出时：下一帧再 recycle，避免 Image 仍引用已回收位图。 */
  fun endFlyToFavoritesAnimation() {
    val b = _flySticker.value
    _flySticker.value = null
    _uiState.update { s -> s.copy(recognizeBusy = false, recognizeEnabled = true) }
    scheduleRecycle(b)
  }

  private fun scheduleRecycle(b: Bitmap?) {
    if (b == null || b.isRecycled) {
      return
    }
    Handler(Looper.getMainLooper()).post {
      if (!b.isRecycled) {
        b.recycle()
      }
    }
  }

  fun clearFlySticker() {
    val b = _flySticker.value
    _flySticker.value = null
    scheduleRecycle(b)
  }

  fun updateMattingSettings(matting: MssMattingSettings) {
    val v = MssMattingSettings.clamped(
      frameScale = matting.frameScale,
      outlineColorArgb = matting.outlineColorArgb,
      outlineWidthPx = matting.outlineWidthPx,
    )
    MssMattingSettingsStore.write(getApplication(), v)
    _uiState.update { it.copy(matting = v) }
  }

  fun openMattingSheet() {
    _uiState.update { it.copy(mattingSheetVisible = true) }
  }

  fun dismissMattingSheet() {
    _uiState.update { it.copy(mattingSheetVisible = false) }
  }

  fun onEvent(event: MssUiEvent) {
    _uiState.update { s ->
      when (event) {
        MssUiEvent.NavigateHome -> {
          clearFlySticker()
          applyStack(
            s.copy(
              recognizeEnabled = false,
              selectedMould = MssMattingMould.SMART,
              recognizeBusy = false,
              mattingSheetVisible = false,
              workbenchToolTabIndex = 0,
            ),
            listOf(MssAppRoute.Home),
          )
        }
        MssUiEvent.NavigateSettings ->
          pushStack(s.copy(mattingSheetVisible = false), MssAppRoute.Settings)
        MssUiEvent.NavigateEditor ->
          pushStack(s.copy(mattingSheetVisible = false), MssAppRoute.Editor)
        MssUiEvent.NavigateCamera ->
          pushStack(
            s.copy(
              recognizeEnabled = false,
              mattingSheetVisible = false,
            ),
            MssAppRoute.Camera,
          )
        MssUiEvent.NavigateCollage ->
          pushStack(s.copy(mattingSheetVisible = false), MssAppRoute.Collage)
        MssUiEvent.NavigateMosaic ->
          pushStack(s.copy(mattingSheetVisible = false), MssAppRoute.Mosaic)
        MssUiEvent.NavigateNineGrid ->
          pushStack(s.copy(mattingSheetVisible = false), MssAppRoute.NineGrid)
        MssUiEvent.NavigateCrop ->
          pushStack(s.copy(mattingSheetVisible = false), MssAppRoute.Crop)
        MssUiEvent.NavigateFavorites -> {
          clearFavoritesUnread()
          pushStack(s, MssAppRoute.Favorites)
        }
        MssUiEvent.PopBackStack ->
          popStack(s)
        is MssUiEvent.NavigateWorkbenchGeneral -> {
          val i = event.tabIndex.coerceIn(0, WorkbenchToolTabLastIndex)
          when (s.backStack.last()) {
            MssAppRoute.WorkbenchGeneral ->
              if (s.workbenchToolTabIndex == i) {
                s
              } else {
                s.copy(workbenchToolTabIndex = i)
              }
            MssAppRoute.Home ->
              applyStack(
                s.copy(mattingSheetVisible = false, workbenchToolTabIndex = i),
                s.backStack + MssAppRoute.WorkbenchGeneral,
              )
            else -> s
          }
        }
        is MssUiEvent.SelectWorkbenchToolTab ->
          when (s.backStack.last()) {
            MssAppRoute.WorkbenchGeneral -> {
              val j = event.index.coerceIn(0, WorkbenchToolTabLastIndex)
              if (j == s.workbenchToolTabIndex) s else s.copy(workbenchToolTabIndex = j)
            }
            else -> s
          }
        is MssUiEvent.SetRecognizeEnabled ->
          s.copy(recognizeEnabled = event.enabled)
        is MssUiEvent.SetSelectedMould ->
          s.copy(selectedMould = event.mould)
        is MssUiEvent.SetRecognizeBusy ->
          s.copy(recognizeBusy = event.busy)
      }
    }
  }

  private fun pushStack(s: MssUiState, dest: MssAppRoute): MssUiState {
    if (s.backStack.last() == dest && dest != MssAppRoute.WorkbenchGeneral) {
      return s
    }
    return applyStack(s, s.backStack + dest)
  }

  private fun applyStack(s: MssUiState, stack: List<MssAppRoute>): MssUiState {
    val top = stack.last()
    return s.copy(
      backStack = stack,
      mattingSheetVisible =
        if (top == MssAppRoute.Camera || top == MssAppRoute.Editor) {
          s.mattingSheetVisible
        } else {
          false
        },
    )
  }

  private fun popStack(s: MssUiState): MssUiState {
    if (s.backStack.size <= 1) {
      return s
    }
    return applyStack(s, s.backStack.dropLast(1))
  }

  fun onSettingsSelectLow() {
    val app = getApplication<Application>()
    MssModelPrecisionStore.write(app, MssModelPrecision.Low)
    val actual = MssU2NetEngineHolder.syncEngine(app) ?: MssModelPrecision.Low
    _uiState.update { it.copy(modelPrecision = actual) }
  }

  fun onSettingsSelectHigh() {
    val app = getApplication<Application>()
    if (_modelDownloadUi.value is MssModelDownloadUi.Visible) {
      return
    }
    if (MssU2NetHighPrecisionModel.isDownloaded(app)) {
      applyHighSelection(app)
      return
    }
    viewModelScope.launch {
      val appCtx = getApplication<Application>()
      val res = appCtx.resources
      val title =
        res.getString(com.sy.subject_segmentation.R.string.mss_model_download_title)
      _modelDownloadUi.value = MssModelDownloadUi.Visible(0f, title)
      try {
        MssU2NetHighPrecisionModel.downloadIfMissing(appCtx) { p ->
          _modelDownloadUi.update { cur ->
            if (cur is MssModelDownloadUi.Visible) {
              val prog = if (p < 0f) cur.progress.coerceAtLeast(0.05f) else p
              cur.copy(progress = prog.coerceIn(0f, 1f))
            } else cur
          }
        }
        applyHighSelection(appCtx)
      } catch (_: Throwable) {
        val msg = res.getString(com.sy.subject_segmentation.R.string.mss_model_download_failed)
        _userMessages.tryEmit(msg)
      } finally {
        _modelDownloadUi.value = MssModelDownloadUi.Hidden
      }
    }
  }

  /**
   * 写入偏好后立即与引擎对齐：UI 显示**真实加载**的精度（避免「写了 High 但实际跑 Low」）。
   * 偏好仍保留 High，下次启动会再次尝试加载高精度模型。
   */
  private fun applyHighSelection(app: Application) {
    MssModelPrecisionStore.write(app, MssModelPrecision.High)
    val actual = MssU2NetEngineHolder.syncEngine(app)
    val display = actual ?: MssModelPrecision.Low
    _uiState.update { it.copy(modelPrecision = display) }
    if (actual != MssModelPrecision.High) {
      val msg =
        app.getString(com.sy.subject_segmentation.R.string.mss_model_high_load_failed)
      _userMessages.tryEmit(msg)
    }
  }

  /** 进入页面时按存储 + 真实加载结果回显，避免 UI 与实际跑的模型脱节。 */
  fun refreshModelPrecisionFromStore() {
    val app = getApplication<Application>()
    val pref = MssModelPrecisionStore.read(app)
    val actual = MssU2NetEngineHolder.actualPrecision ?: pref
    _uiState.update { it.copy(modelPrecision = actual) }
  }

  override fun onCleared() {
    super.onCleared()
    clearFlySticker()
  }
}
