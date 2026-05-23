package com.sy.subject_segmentation

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import com.fenghuajueli.lib_pictureselect.PhotoSelectorBuilder
import com.fenghuajueli.lib_pictureselect.config.PhotoConfig
import com.ll.permission.AllowPermissionUseCase
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.ToastUtils
import com.fenghuajueli.libbasecoreui.mvp.BaseActivity
import com.fenghuajueli.libbasecoreui.utils.AdUtil
import com.fenghuajueli.libbasecoreui.utils.UmEventLocalUtils
import com.sy.subject_segmentation.camera.MssPngToMediaStore
import com.sy.subject_segmentation.camera.MssCameraXBinder
import com.sy.subject_segmentation.data.MssFavoritesRepository
import com.sy.subject_segmentation.matting.MssMattingMould
import com.sy.subject_segmentation.matting.MssMattingMould.orderedIds
import com.sy.subject_segmentation.matting.mattingIdToViewfinderShape
import com.sy.subject_segmentation.segmentation.MssStickerPipelineOutcome
import com.sy.subject_segmentation.segmentation.MssSegmentationPipeline
import com.sy.subject_segmentation.segmentation.MssU2NetEngineHolder
import com.sy.subject_segmentation.segmentation.ViewImageMapper
import com.sy.subject_segmentation.ui.camera.MssCameraScreen
import com.sy.subject_segmentation.ui.editor.MssEditorScreen
import com.sy.subject_segmentation.ui.effect.MssFlyToFavoritesOverlay
import com.sy.subject_segmentation.ui.favorites.ArtStampFavoritesScreen
import com.sy.subject_segmentation.ui.home.ArtStampHomeScreen
import com.sy.subject_segmentation.ui.home.ArtStampHomeUiEvent
import com.sy.subject_segmentation.ui.home.ArtStampHomeUiState
import com.sy.subject_segmentation.ui.matting.MssMattingSettingsSheet
import com.sy.subject_segmentation.ui.matting.MssMattingSheetDragHandle
import com.sy.subject_segmentation.ui.navigation.MssAppNavigation
import com.sy.subject_segmentation.ui.navigation.MssAppRoute
import com.sy.subject_segmentation.ui.workbench.MssWorkbenchGeneralScreen
import com.sy.subject_segmentation.ui.settings.MssMineFragmentScreen
import com.sy.subject_segmentation.ui.collage.MssCollageScreen
import com.sy.subject_segmentation.ui.mosaic.MssMosaicScreen
import com.sy.subject_segmentation.ui.ninegrid.MssNineGridScreen
import com.sy.subject_segmentation.ui.crop.MssCropScreen
import com.sy.subject_segmentation.ui.editor.mattingTemplateRows
import com.sy.subject_segmentation.util.MssLog
import com.sy.subject_segmentation.util.MssTopToast
import com.sy.subject_segmentation.util.SubjectBitmapUtils
import com.sy.subject_segmentation.viewmodel.MssFavoritesViewModel
import com.sy.subject_segmentation.viewmodel.MssSegmentationViewModel
import com.sy.subject_segmentation.viewmodel.MssUiEvent
import com.sy.subject_segmentation.viewmodel.MssWindowRect
import com.sy.subject_segmentation.widget.FreePanZoomImageView
import com.sy.subject_segmentation.widget.GraphicOverlay
import com.sy.subject_segmentation.widget.ViewfinderView
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 手抄报抠图：选静图 / 拍照、U-2-Net ONNX 显著性遮罩、取景框 ROI 推理。
 * 模型可在设置中选内置低精度或下载全量高精度 u2net.onnx。
 */
@OptIn(ExperimentalMaterial3Api::class)
open class SubjectSegmentationActivity : BaseActivity() {

  private var preview: FreePanZoomImageView? = null
  private var graphicOverlay: GraphicOverlay? = null
  private var viewfinder: ViewfinderView? = null
  private var displayBitmap: Bitmap? = null
  private var imageUri: Uri? = null
  private var imageMaxWidth = 0
  private var imageMaxHeight = 0

  private var layoutRetryCount = 0

  /**
   * 非空：本次相册选择成功后先进入 [MssAppRoute.WorkbenchGeneral] 并选中该 Tab，再加载图片；
   * 为空：沿用原逻辑（如进入编辑器或留在工作台抠图 Tab）。
   */
  private var workbenchTabPendingAfterImagePick: Int? = null

  @Volatile
  private var cameraSaveInProgress = false

  private val mssViewModel: MssSegmentationViewModel by lazy {
    ViewModelProvider(
      this,
      ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )[MssSegmentationViewModel::class.java]
  }

  private val favoritesRepository: MssFavoritesRepository by lazy { MssFavoritesRepository(this) }
  private val favoritesViewModel: MssFavoritesViewModel by lazy {
    ViewModelProvider(
      this,
      ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )[MssFavoritesViewModel::class.java]
  }

  private val cameraBinder = MssCameraXBinder(this)
  private val cameraIoExecutor = Executors.newSingleThreadExecutor()
  /** 离开抠图预览时暂存的手势矩阵；与 [mattingSavedTransformKey] 成对，仅进程内有效。 */
  private var mattingSavedUserTransform: FloatArray? = null

  private var mattingSavedTransformKey: String? = null

  /** 与 [MssCameraViewfinderOverlay] / [PreviewView] 同尺寸，用于将虚线框映射到成片。 */
  private var cameraPreviewW: Int = 0
  private var cameraPreviewH: Int = 0
  private var cameraViewfinderBoxMaxPx: Float = 0f

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    //黑色字体颜色，SystemBarStyle.dark是白色字体
    enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(),Color.Transparent.toArgb()))
    MssLog.i("onCreate sdk=${Build.VERSION.SDK_INT} class=${this.javaClass.name}")
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    MssU2NetEngineHolder.init(application)

    if (savedInstanceState != null) {
      @Suppress("DEPRECATION")
      imageUri = savedInstanceState.getParcelable(KEY_IMAGE_URI)
      imageMaxWidth = savedInstanceState.getInt(KEY_IMAGE_MAX_WIDTH)
      imageMaxHeight = savedInstanceState.getInt(KEY_IMAGE_MAX_HEIGHT)
    }

    setContent {
      MaterialTheme {
        val ui by mssViewModel.uiState.collectAsStateWithLifecycle()
        val flySticker by mssViewModel.flySticker.collectAsStateWithLifecycle()
        val favTarget by mssViewModel.favoritesTargetInWindow.collectAsStateWithLifecycle()
        val favoritesUnread by mssViewModel.favoritesUnreadCount.collectAsStateWithLifecycle()
        val modelDownloadUi by mssViewModel.modelDownloadUi.collectAsStateWithLifecycle()
        val mattingSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val ctx = LocalContext.current
        LaunchedEffect(Unit) {
          mssViewModel.userMessages.collect { msg ->
            MssTopToast.show(ctx, msg, Toast.LENGTH_LONG)
          }
        }
        var flyAnchorInWindow by remember { mutableStateOf<MssWindowRect?>(null) }
        Box(
          Modifier
            .fillMaxSize()
            .onGloballyPositioned { c ->
              flyAnchorInWindow = MssWindowRect.fromBoundsInWindow(c.boundsInWindow())
            }
        ) {
          // 放在 MssAppNavigation 之前注册，子页面自己的 BackHandler 后注册、优先处理（如收藏详情蒙层）
          BackHandler(enabled = ui.backStack.size > 1) {
            when (ui.route) {
              MssAppRoute.Editor -> navigateToHome()
              MssAppRoute.Camera -> closeCamera()
              MssAppRoute.Favorites,
              MssAppRoute.Settings,
              MssAppRoute.WorkbenchGeneral,
              MssAppRoute.Collage,
              MssAppRoute.Mosaic,
              MssAppRoute.NineGrid,
              MssAppRoute.Crop ->
                mssViewModel.onEvent(MssUiEvent.PopBackStack)
              MssAppRoute.Home -> Unit
            }
          }
          MssAppNavigation(
            route = ui.route,
            home = {
              ArtStampHomeScreen(
                state = ArtStampHomeUiState(favoritesUnreadCount = favoritesUnread),
                onEvent = ::handleHomeEvent,
              )
            },
            workbenchGeneral = {
              MssWorkbenchGeneralScreen(
                selectedToolTabIndex = ui.workbenchToolTabIndex,
                favoritesUnreadCount = favoritesUnread,
                onHomeUiEvent = ::handleHomeEvent,
                mattingFrameScale = ui.matting.frameScale,
                mattingOutlineColorArgb = ui.matting.outlineColorArgb,
                selectedMould = ui.selectedMould,
                onMouldChange = {
                  orderedIds.indexOf(it).takeIf { it != -1 }?.let { index ->
                    UmEventLocalUtils.onEvent("cutout_type", "0${index + 1}")
                  }
                  mssViewModel.onEvent(MssUiEvent.SetSelectedMould(it))
                },
                recognizeEnabled = ui.recognizeEnabled,
                isRecognizeBusy = ui.recognizeBusy,
                onMattingPreviewAreaPlaced = { w, h ->
                  if (w > 0 && h > 0) {
                    val sizeChanged = imageMaxWidth != w || imageMaxHeight != h
                    imageMaxWidth = w
                    imageMaxHeight = h
                    layoutRetryCount = 0
                    if (sizeChanged) tryReloadImagePreview()
                  }
                },
                onMattingViewsReady = { pv, go, vf ->
                  preview = pv
                  graphicOverlay = go
                  viewfinder = vf
                  go.setImageMatrixSource(pv)
                  pv.setOnMatrixChangeListener { go.markImageTransformDirty() }
                  if (imageUri != null) {
                    pv.post { tryReloadImagePreview() }
                  }
                },
                onMattingViewsRelease = { clearPreviewViewRefs() },
                onPunchAndSave = {},
                onChangePhoto = { openGalleryWithPermission(workbenchTabAfterPick = null) },
                onTakePhoto = { openCameraWithPermission() },
                onOpenMattingSettings = { mssViewModel.openMattingSheet() },
                onRotate = { rotateDisplayBitmap90Clockwise() },
                onResetView = {
                  clearMattingPersistedGesture()
                  preview?.resetTransform()
                },
                onToolbarHy = { restoreMattingFromOriginal() },
                onToolbarHt = { openGalleryWithPermission(workbenchTabAfterPick = null) },
                onToolbarBc = {
                  UmEventLocalUtils.onEvent("cutout_save")
                  AdUtil.clickAdAndPay(this@SubjectSegmentationActivity, 1) {
                    runSegmentationOnCurrentImage()
                  }
                },
              )
            },
            settings = {
              MssMineFragmentScreen()
            },
            camera = {
              MssCameraScreen(
                selectedMould = ui.selectedMould,
                onPreviewViewReady = { cameraBinder.bind(it) },
                onCameraScreenDispose = { cameraBinder.unbind() },
                onClose = { closeCamera() },
                onOpenSettings = { mssViewModel.openMattingSheet() },
                onOpenFavorites = { mssViewModel.onEvent(MssUiEvent.NavigateFavorites) },
                onPunchAndSave = { captureFromCamera() },
                onShutter = {
                  UmEventLocalUtils.onEvent("cam_save")
                  AdUtil.clickAdAndPay(this@SubjectSegmentationActivity, 1) {
                    captureFromCamera()
                  }
                },
                onToolIndex = { index ->
                  UmEventLocalUtils.onEvent("cam_type","0${index+1}")
                  val mouldId = com.sy.subject_segmentation.ui.editor.mattingTemplateRows.getOrNull(index)?.id
                  if (mouldId != null) {
                    mssViewModel.onEvent(com.sy.subject_segmentation.viewmodel.MssUiEvent.SetSelectedMould(mouldId))
                  }
                },
                punchIsBusy = ui.recognizeBusy,
                favoritesUnreadCount = favoritesUnread,
                onTopRightTargetBoundsInWindow = { mssViewModel.setFavoritesTargetInWindow(it) },
                onPreviewLayoutForMapping = { w, h, vf ->
                  cameraPreviewW = w
                  cameraPreviewH = h
                  cameraViewfinderBoxMaxPx = vf
                },
                viewfinderFrameScale = ui.matting.frameScale,
                mattingOutlineColorArgb = ui.matting.outlineColorArgb,
              )
            },
            editor = {
              MssEditorScreen(
                selectedMould = ui.selectedMould,
                onMouldChange = { mssViewModel.onEvent(MssUiEvent.SetSelectedMould(it)) },
                onBack = { navigateToHome() },
                onOpenFavorites = { mssViewModel.onEvent(MssUiEvent.NavigateFavorites) },
                favoritesUnreadCount = favoritesUnread,
                recognizeEnabled = ui.recognizeEnabled,
                isRecognizeBusy = ui.recognizeBusy,
                mattingFrameScale = ui.matting.frameScale,
                mattingOutlineColorArgb = ui.matting.outlineColorArgb,
                onOpenMattingSettings = { mssViewModel.openMattingSheet() },
                onFavoritesIconBoundsInWindow = { mssViewModel.setFavoritesTargetInWindow(it) },
                onPreviewAreaPlaced = { w, h ->
                  if (w > 0 && h > 0) {
                    val sizeChanged = imageMaxWidth != w || imageMaxHeight != h
                    imageMaxWidth = w
                    imageMaxHeight = h
                    layoutRetryCount = 0
                    if (sizeChanged) tryReloadImagePreview()
                  }
                },
                onViewsReady = { pv, go, vf ->
                  preview = pv
                  graphicOverlay = go
                  viewfinder = vf
                  go.setImageMatrixSource(pv)
                  pv.setOnMatrixChangeListener { go.markImageTransformDirty() }
                  if (imageUri != null) {
                    pv.post { tryReloadImagePreview() }
                  }
                },
                onChangePhoto = { openGalleryWithPermission(workbenchTabAfterPick = null) },
                onTakePhoto = { openCameraWithPermission() },
                onPunchAndSave = { runSegmentationOnCurrentImage() },
                onRotate = { rotateDisplayBitmap90Clockwise() },
                onResetView = {
                  clearMattingPersistedGesture()
                  preview?.resetTransform()
                },
                onViewsRelease = { clearPreviewViewRefs() },
              )
            },
            favorites = {
              ArtStampFavoritesScreen(
                onBack = { mssViewModel.onEvent(MssUiEvent.PopBackStack) },
              )
            },
            collage = {
              MssCollageScreen(onBack = { mssViewModel.onEvent(MssUiEvent.PopBackStack) })
            },
            mosaic = {
              MssMosaicScreen(onBack = { mssViewModel.onEvent(MssUiEvent.PopBackStack) })
            },
            nineGrid = {
              MssNineGridScreen(onBack = { mssViewModel.onEvent(MssUiEvent.PopBackStack) })
            },
            crop = {
              MssCropScreen(onBack = { mssViewModel.onEvent(MssUiEvent.PopBackStack) })
            },
          )
          if (
            ui.mattingSheetVisible &&
              (ui.route == MssAppRoute.Camera ||
                ui.route == MssAppRoute.Editor ||
                (ui.route == MssAppRoute.WorkbenchGeneral &&
                  ui.workbenchToolTabIndex == 0))
          ) {
            ModalBottomSheet(
              onDismissRequest = { mssViewModel.dismissMattingSheet() },
              sheetState = mattingSheetState,
              dragHandle = { MssMattingSheetDragHandle() },
              containerColor = Color.White
            ) {
              MssMattingSettingsSheet(
                matting = ui.matting,
                modelPrecision = ui.modelPrecision,
                modelDownloadUi = modelDownloadUi,
                onMattingChange = { mssViewModel.updateMattingSettings(it) },
                onSelectLowPrecision = { mssViewModel.onSettingsSelectLow() },
                onSelectHighPrecision = { mssViewModel.onSettingsSelectHigh() },
                onDismiss = { mssViewModel.dismissMattingSheet() },
              )
            }
          }
          flySticker?.let { bmp ->
            MssFlyToFavoritesOverlay(
              sticker = bmp,
              target = favTarget,
              anchorInWindow = flyAnchorInWindow,
              onAnimationComplete = {
                favoritesViewModel.refresh()
                mssViewModel.endFlyToFavoritesAnimation()
                cameraSaveInProgress = false
              }
            )
          }
        }
      }
    }
    MssLog.i("contentView set (Compose + U-2-Netp ONNX)")
  }

  override fun onResume() {
    super.onResume()
    MssU2NetEngineHolder.syncEngine(applicationContext)
    mssViewModel.refreshModelPrecisionFromStore()
  }

  private fun clearPreviewViewRefs() {
    persistMattingGestureSnapshot()
    preview = null
    graphicOverlay = null
    viewfinder = null
  }

  private fun mattingTransformKey(uri: Uri, bitmapWidth: Int, bitmapHeight: Int) =
    "${uri}@${bitmapWidth}x${bitmapHeight}"

  private fun mattingTransformPersistenceKey(): String? {
    val u = imageUri ?: return null
    val b = displayBitmap ?: return null
    if (b.isRecycled) {
      return null
    }
    return mattingTransformKey(u, b.width, b.height)
  }

  private fun clearMattingPersistedGesture() {
    mattingSavedUserTransform = null
    mattingSavedTransformKey = null
  }

  private fun persistMattingGestureSnapshot() {
    val pv = preview ?: return
    val key = mattingTransformPersistenceKey() ?: return
    mattingSavedUserTransform = pv.getUserTransformSnapshot()
    mattingSavedTransformKey = key
  }

  private fun navigateToHome() {
    clearMattingPersistedGesture()
    imageUri = null
    displayBitmap = null
    mssViewModel.onEvent(MssUiEvent.NavigateHome)
    preview?.setImageBitmap(null)
    graphicOverlay?.clear()
  }

  /**
   * 工作台首页事件分发：把 UI 层的 [ArtStampHomeUiEvent] 转换为
   * 平台动作（权限申请、跳转）或 ViewModel 事件，避免业务逻辑泄露到 Composable。
   */
  private fun handleHomeEvent(event: ArtStampHomeUiEvent) {
    when (event) {
      ArtStampHomeUiEvent.TakePhoto -> {
        UmEventLocalUtils.onEvent("cam_use")
        openCameraWithPermission()
      }
      ArtStampHomeUiEvent.UploadImage,
      ArtStampHomeUiEvent.Matting -> openGalleryWithPermission(workbenchTabAfterPick = null)
      ArtStampHomeUiEvent.Collage -> mssViewModel.onEvent(MssUiEvent.NavigateCollage)
      ArtStampHomeUiEvent.Mosaic -> mssViewModel.onEvent(MssUiEvent.NavigateMosaic)
      ArtStampHomeUiEvent.NineGrid -> mssViewModel.onEvent(MssUiEvent.NavigateNineGrid)
      ArtStampHomeUiEvent.Crop -> mssViewModel.onEvent(MssUiEvent.NavigateCrop)
      ArtStampHomeUiEvent.OpenFavorites -> mssViewModel.onEvent(MssUiEvent.NavigateFavorites)
      ArtStampHomeUiEvent.OpenSettings -> mssViewModel.onEvent(MssUiEvent.NavigateSettings)
      is ArtStampHomeUiEvent.OpenWorkbenchGeneralAtTab ->
        mssViewModel.onEvent(MssUiEvent.NavigateWorkbenchGeneral(event.tabIndex))
      is ArtStampHomeUiEvent.PickImageThenOpenWorkbenchGeneralAtTab ->{
        UmEventLocalUtils.onEvent("cutout_use")
        openGalleryWithPermission(workbenchTabAfterPick = event.tabIndex)
      }
    }
  }

  /**
   * 进入相机预览前收尾：清 overlay；
   * 从首页进相机时清空已选图并摘掉预览；从编辑器/工作台抠图进相机时保留 [imageUri]/[displayBitmap]，
   * 且不调用 [preview] 的清图，否则会触发 [FreePanZoomImageView] 重置手势，dispose 时再持久化会存成空白矩阵。
   */
  private fun enterCameraScreen() {
    val ui = mssViewModel.uiState.value
    val keepImportedImage =
      ui.route == MssAppRoute.Editor ||
        (ui.route == MssAppRoute.WorkbenchGeneral && ui.workbenchToolTabIndex == 0)
    if (!keepImportedImage) {
      clearMattingPersistedGesture()
      imageUri = null
      val bmp = displayBitmap
      if (bmp != null && !bmp.isRecycled) {
        bmp.recycle()
      }
      displayBitmap = null
      preview?.setImageBitmap(null)
    }
    graphicOverlay?.clear()
  }

  private fun closeCamera() {
    mssViewModel.onEvent(MssUiEvent.PopBackStack)
  }

  private fun captureFromCamera() {
    if (cameraSaveInProgress) {
      return
    }
    val out = File(cacheDir, "mss_cap_${System.currentTimeMillis()}.jpg")
    cameraBinder.takePhoto(out, cameraIoExecutor) { result ->
      result.fold(
        onSuccess = {
          cameraSaveInProgress = true
          mssViewModel.onEvent(MssUiEvent.SetRecognizeBusy(true))
          mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(false))
          lifecycleScope.launch {
            try {
              val largeBitmap =
                withContext(Dispatchers.IO) {
                  try {
                    SubjectBitmapUtils.getBitmapFromFile(out)
                  } finally {
                    try {
                      out.delete()
                    } catch (_: Exception) {
                    }
                  }
                }
              if (largeBitmap == null) {
                withContext(Dispatchers.Main) {
                  mssViewModel.onEvent(MssUiEvent.SetRecognizeBusy(false))
                  mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(true))
                  cameraSaveInProgress = false
                  MssTopToast.show(
                    this@SubjectSegmentationActivity,
                    "无法读取照片",
                    Toast.LENGTH_LONG,
                  )
                }
                return@launch
              }
              val mouldId = mssViewModel.uiState.value.selectedMould
              val matting = mssViewModel.uiState.value.matting
              val vfOffsetUpPx =
                resources.getDimension(R.dimen.mss_camera_viewfinder_vertical_offset_up)
              val (sticker, hadEngine) =
                withContext(Dispatchers.Default) {
                  MssU2NetEngineHolder.init(applicationContext)
                  val eng = MssU2NetEngineHolder.getOrNull()
                  if (eng == null) {
                    Pair<Bitmap?, Boolean>(null, false)
                  } else {
                    Pair(
                      MssSegmentationPipeline.segmentCamera9x13ViewfinderToSticker(
                        largeBitmap,
                        cameraPreviewW,
                        cameraPreviewH,
                        cameraViewfinderBoxMaxPx,
                        matting,
                        eng,
                        mouldId,
                        viewfinderVerticalOffsetPx = -vfOffsetUpPx,
                      ),
                      true,
                    )
                  }
                }
              if (!largeBitmap.isRecycled) {
                largeBitmap.recycle()
              }
              if (!hadEngine) {
                withContext(Dispatchers.Main) {
                  mssViewModel.onEvent(MssUiEvent.SetRecognizeBusy(false))
                  mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(true))
                  cameraSaveInProgress = false
                  MssTopToast.show(
                    this@SubjectSegmentationActivity,
                    R.string.mss_segmentation_init_failed,
                    Toast.LENGTH_LONG,
                  )
                }
                return@launch
              }
              if (sticker == null) {
                withContext(Dispatchers.Main) {
                  mssViewModel.onEvent(MssUiEvent.SetRecognizeBusy(false))
                  mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(true))
                  cameraSaveInProgress = false
                  MssTopToast.show(
                    this@SubjectSegmentationActivity,
                    R.string.mss_toast_no_subject,
                    Toast.LENGTH_LONG,
                  )
                }
                return@launch
              }
              val storedMould = MssMattingMould.favoritesMouldStoredName(mouldId)
              val saved =
                withContext(Dispatchers.IO) {
                  MssSegmentationPipeline.saveStickerToFavorites(
                    sticker,
                    storedMould,
                    favoritesRepository
                  )
                }
              withContext(Dispatchers.Main) {
                if (isDestroyed) {
                  if (!sticker.isRecycled) {
                    sticker.recycle()
                  }
                  return@withContext
                }
                if (!saved) {
                  if (!sticker.isRecycled) {
                    sticker.recycle()
                  }
                  mssViewModel.onEvent(MssUiEvent.SetRecognizeBusy(false))
                  mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(true))
                  cameraSaveInProgress = false
                  MssTopToast.show(
                    this@SubjectSegmentationActivity,
                    R.string.mss_favorites_save_failed,
                    Toast.LENGTH_LONG,
                  )
                  return@withContext
                }
                mssViewModel.incrementFavoritesUnread()
                mssViewModel.startFlySticker(sticker)
              }
            } catch (e: Exception) {
              MssLog.e("camera segment save", e)
              withContext(Dispatchers.Main) {
                mssViewModel.onEvent(MssUiEvent.SetRecognizeBusy(false))
                mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(true))
                cameraSaveInProgress = false
                if (!isDestroyed) {
                  MssTopToast.show(
                    this@SubjectSegmentationActivity,
                    getString(R.string.mss_error, e.message ?: "unknown"),
                    Toast.LENGTH_LONG,
                  )
                }
              }
            }
          }
        },
        onFailure = { e ->
          MssTopToast.show(
            this,
            getString(R.string.mss_capture_failed) + (e.message?.let { ": $it" } ?: ""),
            Toast.LENGTH_LONG,
          )
        }
      )
    }
  }

  private fun rotateDisplayBitmap90Clockwise() {
    val b = displayBitmap
    if (b == null || b.isRecycled) {
      return
    }
    clearMattingPersistedGesture()
    val m = Matrix().apply { postRotate(90f) }
    val r =
      try {
        Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
      } catch (e: OutOfMemoryError) {
        MssLog.e("rotate bitmap oom", e)
        MssTopToast.show(this, "内存不足，无法旋转", Toast.LENGTH_SHORT)
        return
      } catch (e: Exception) {
        MssLog.e("rotate bitmap", e)
        return
      }
    if (r !== b) {
      b.recycle()
    }
    displayBitmap = r
    val pr = preview
    if (pr != null) {
      pr.setPendingUserTransformAfterNextBase(null)
      pr.setImageBitmap(r)
    }
    val go = graphicOverlay
    if (go != null) {
      go.setImageSourceInfo(r.width, r.height, false)
      go.markImageTransformDirty()
    }
  }

  public override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putParcelable(KEY_IMAGE_URI, imageUri)
    outState.putInt(KEY_IMAGE_MAX_WIDTH, imageMaxWidth)
    outState.putInt(KEY_IMAGE_MAX_HEIGHT, imageMaxHeight)
  }

  private fun openGalleryWithPermission(workbenchTabAfterPick: Int? = null) {
    workbenchTabPendingAfterImagePick = workbenchTabAfterPick
    AllowPermissionUseCase.useGalleryImages(
      this,
      "相册权限",
      "用于实现照片制作与抠图，需要访问您的相册权限，如若拒绝，将无法使用上述功能。",
      "相册权限：该功能需要相册权限才可以正常运行，用于从相册选择图片进行抠图。",
      "mss_subject_segmentation_gallery",
      "请开启权限",
    ) {
      startPhotoSelector()
    }
  }

  private fun openCameraWithPermission() {
    AllowPermissionUseCase.useCamera(
      this,
      "相机权限",
      "用于实现拍摄照片进行抠图创作，需要访问您的相机权限，如若拒绝，将无法使用上述功能。",
      "相机权限：该功能需要相机权限才可以正常运行，用于拍摄照片后进行抠图。",
      "mss_subject_segmentation_camera",
      "请开启权限",
    ) {
      enterCameraScreen()
      mssViewModel.onEvent(MssUiEvent.NavigateCamera)
    }
  }

  private fun startPhotoSelector() {
    PhotoSelectorBuilder.builder(this)
      .mode(PhotoConfig.Mode.PHOTO)
      .isCopyToPrivate(true)
      .maxCount(1)
      .minCount(1)
      .listener { result -> onPhotoSelectorResult(result) }
  }

  /**
   * 选择器回调为媒体实体列表；需要 [Uri] 时优先 `getUri()`，再回退 `getTargetPath()` / 路径字段。
   * 同时兼容 [String] / [Uri] 等形态。
   */
  private fun onPhotoSelectorResult(result: Any?) {
    val first =
      when (result) {
        is List<*> -> if (result.isEmpty()) null else result[0]
        else -> null
      }
    val picked = uriFromPhotoSelectorItem(first)
    MssLog.i("PhotoSelector first=$first uri=$picked")
    if (picked == null) {
      workbenchTabPendingAfterImagePick = null
      MssTopToast.show(this, "未获取到图片地址", Toast.LENGTH_SHORT)
      return
    }
    imageUri = picked
    clearMattingPersistedGesture()
    val pendingWorkbenchTab = workbenchTabPendingAfterImagePick
    workbenchTabPendingAfterImagePick = null
    if (pendingWorkbenchTab != null) {
      mssViewModel.onEvent(MssUiEvent.NavigateWorkbenchGeneral(pendingWorkbenchTab))
    } else {
      val pickerState = mssViewModel.uiState.value
      val stayOnWorkbenchMatting =
        pickerState.route == MssAppRoute.WorkbenchGeneral &&
          pickerState.workbenchToolTabIndex == 0
      if (!stayOnWorkbenchMatting) {
        mssViewModel.onEvent(MssUiEvent.NavigateEditor)
      }
    }
    tryReloadImagePreview()
  }

  private fun uriFromPhotoSelectorItem(item: Any?): Uri? {
    if (item == null) {
      return null
    }
    when (item) {
      is String ->
        if (item.isNotEmpty()) {
          return Uri.fromFile(File(item))
        }
      is Uri -> return item
    }
    val uri =
      runCatching { item.javaClass.getMethod("getUri").invoke(item) as? Uri }.getOrNull()
    if (uri != null) {
      return uri
    }
    val targetPath =
      runCatching { item.javaClass.getMethod("getTargetPath").invoke(item) as? String }.getOrNull()
    if (!targetPath.isNullOrEmpty()) {
      return Uri.fromFile(File(targetPath))
    }
    val realPath =
      runCatching { item.javaClass.getMethod("getRealPath").invoke(item) as? String }.getOrNull()
    if (!realPath.isNullOrEmpty()) {
      return Uri.fromFile(File(realPath))
    }
    val path =
      runCatching { item.javaClass.getMethod("getPath").invoke(item) as? String }.getOrNull()
    return if (!path.isNullOrEmpty()) Uri.fromFile(File(path)) else null
  }

  private fun tryReloadImagePreview() {
    if (imageUri == null) {
      mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(false))
      return
    }
    MssLog.i("tryReloadImagePreview uri=$imageUri")
    MssLog.i("bounds maxW=$imageMaxWidth maxH=$imageMaxHeight")
    if (imageMaxWidth <= 0 || imageMaxHeight <= 0) {
      if (layoutRetryCount < 8) {
        layoutRetryCount++
        window.decorView.post { tryReloadImagePreview() }
      } else {
        MssLog.e("layout still 0x0, giving up on this image load", null)
        MssTopToast.show(this, "界面尚未就绪，请稍后再试", Toast.LENGTH_SHORT)
        layoutRetryCount = 0
      }
      return
    }
    layoutRetryCount = 0
    try {
      val uriNonNull = imageUri!!
      val imageBitmap =
        if (uriNonNull.scheme.equals("file", ignoreCase = true)) {
          SubjectBitmapUtils.getBitmapFromFile(File(uriNonNull.path!!))
        } else {
          SubjectBitmapUtils.getBitmapFromContentUri(contentResolver, uriNonNull)
        }
      if (imageBitmap == null) {
        MssLog.w("decode bitmap returned null for uri=$uriNonNull")
        mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(false))
        MssTopToast.show(this, "无法读取该图片（可能无权限或格式不支持）", Toast.LENGTH_LONG)
        return
      }
      MssLog.i("decoded bitmap ${imageBitmap.width}x${imageBitmap.height}")
      val go = graphicOverlay
      if (go == null) {
        window.decorView.post { tryReloadImagePreview() }
        return
      }
      go.clear()

      val pv = preview
      val targetW =
        max(
          1,
          pv?.takeIf { it.width > 0 && it.height > 0 }?.width ?: imageMaxWidth,
        )
      val targetH =
        max(
          1,
          pv?.takeIf { it.width > 0 && it.height > 0 }?.height ?: imageMaxHeight,
        )
      val scaleFactor = max(
        imageBitmap.width.toFloat() / targetW,
        imageBitmap.height.toFloat() / targetH
      )
      val newW = max(1, (imageBitmap.width / scaleFactor).toInt())
      val newH = max(1, (imageBitmap.height / scaleFactor).toInt())
      val resizedBitmap = Bitmap.createScaledBitmap(
        imageBitmap,
        newW,
        newH,
        true
      )
      val prev = displayBitmap
      if (prev != null && !prev.isRecycled && prev !== resizedBitmap) {
        prev.recycle()
      }
      val uri = imageUri!!
      val keyForReload = mattingTransformKey(uri, newW, newH)
      val restoreUser =
        if (mattingSavedTransformKey == keyForReload) mattingSavedUserTransform else null
      preview?.setPendingUserTransformAfterNextBase(restoreUser)
      displayBitmap = resizedBitmap

      preview?.setImageBitmap(resizedBitmap)
      go.setImageSourceInfo(
        resizedBitmap.width,
        resizedBitmap.height,
        false
      )
      go.bringToFront()
      viewfinder?.bringToFront()
      mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(true))
    } catch (e: SecurityException) {
      MssLog.e("No read permission for image", e)
      mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(false))
      MssTopToast.show(
        this,
        "没有读取该图片的权限，请在系统设置中授予相册/存储权限",
        Toast.LENGTH_LONG,
      )
    } catch (e: IOException) {
      MssLog.e("Error loading image", e)
      mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(false))
      MssTopToast.show(
        this,
        "读取图片失败: ${e.message}",
        Toast.LENGTH_LONG,
      )
    } catch (e: Exception) {
      MssLog.e("Unexpected", e)
      mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(false))
      MssTopToast.show(
        this,
        "处理失败: ${e.message}",
        Toast.LENGTH_LONG,
      )
    }
  }

  private fun restoreMattingFromOriginal() {
    clearMattingPersistedGesture()
    preview?.resetTransform()
    tryReloadImagePreview()
  }

  private fun saveCurrentEditToFavoritesAndAlbum() {
    val src = displayBitmap
    if (src == null || src.isRecycled) {
      MssTopToast.show(this, R.string.mss_toast_need_image, Toast.LENGTH_SHORT)
      return
    }
    val copy =
      try {
        src.copy(Bitmap.Config.ARGB_8888, false)
      } catch (e: OutOfMemoryError) {
        MssTopToast.show(this, "内存不足", Toast.LENGTH_SHORT)
        return
      }
    lifecycleScope.launch(Dispatchers.IO) {
      val item = favoritesRepository.saveStickerPng(copy, MssMattingMould.EXPORT_EDIT_MOULD)
      if (!copy.isRecycled) {
        copy.recycle()
      }
      if (item == null) {
        withContext(Dispatchers.Main) {
          MssTopToast.show(
            this@SubjectSegmentationActivity,
            R.string.mss_favorites_save_failed,
            Toast.LENGTH_LONG,
          )
        }
        return@launch
      }
      val galleryUri =
        MssPngToMediaStore.insertPngFromFile(this@SubjectSegmentationActivity, item.file)
      withContext(Dispatchers.Main) {
        if (galleryUri != null) {
          MssTopToast.show(
            this@SubjectSegmentationActivity,
            R.string.mss_toast_save_success,
            Toast.LENGTH_SHORT,
          )
          mssViewModel.incrementFavoritesUnread()
        } else {
          MssTopToast.show(
            this@SubjectSegmentationActivity,
            R.string.mss_favorite_detail_export_failed,
            Toast.LENGTH_LONG,
          )
        }
      }
    }
  }

  private fun runSegmentationOnCurrentImage() {
    val resizedBitmap = displayBitmap
    if (resizedBitmap == null || imageUri == null) {
      MssTopToast.show(this, "请先选择图片", Toast.LENGTH_SHORT)
      return
    }
    MssU2NetEngineHolder.init(applicationContext)
    val engine = MssU2NetEngineHolder.getOrNull()
    if (engine == null) {
      MssTopToast.show(this, R.string.mss_segmentation_init_failed, Toast.LENGTH_LONG)
      return
    }
    val pr = preview
    val vf = viewfinder
    if (pr == null || vf == null) {
      return
    }
    val matting = mssViewModel.uiState.value.matting
    mssViewModel.onEvent(MssUiEvent.SetRecognizeBusy(true))
    mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(false))
    pr.post {
      if (isDestroyed) {
        mssViewModel.onEvent(MssUiEvent.SetRecognizeBusy(false))
        mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(true))
        return@post
      }
      if (pr.width <= 0 || pr.height <= 0) {
        mssViewModel.onEvent(MssUiEvent.SetRecognizeBusy(false))
        mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(true))
        return@post
      }
      vf.playBreathPulse()
      val viewRect = vf.getViewRectForMapping()
      val roiForQualityHint =
        ViewImageMapper.viewRectToBitmapRect(
          pr,
          resizedBitmap.width,
          resizedBitmap.height,
          viewRect,
        )
      val roiLongEdgeSmall =
        max(roiForQualityHint.width(), roiForQualityHint.height()) <
          MATTING_ROI_LONG_EDGE_HINT_PX
      lifecycleScope.launch(Dispatchers.Default) {
        val mouldId = mssViewModel.uiState.value.selectedMould
        val shape = mattingIdToViewfinderShape(mouldId)
        val outcome =
          if (MssMattingMould.isSmart(mouldId)) {
            MssSegmentationPipeline.segmentViewfinderRoiToSticker(
              pr,
              vf,
              resizedBitmap,
              engine,
              matting,
            )
          } else {
            MssSegmentationPipeline.segmentViewfinderShapeToSticker(
              pr,
              vf,
              resizedBitmap,
              shape,
            )
          }
        when (outcome) {
          is MssStickerPipelineOutcome.Ok -> {
            val sticker = outcome.bitmap
            val stored = MssMattingMould.favoritesMouldStoredName(mouldId)
            val saved =
              withContext(Dispatchers.IO) {
                MssSegmentationPipeline.saveStickerToFavorites(
                  sticker,
                  stored,
                  favoritesRepository,
                )
              }
            withContext(Dispatchers.Main) {
              if (isDestroyed) {
                if (!sticker.isRecycled) {
                  sticker.recycle()
                }
                return@withContext
              }
              if (!saved) {
                if (!sticker.isRecycled) {
                  sticker.recycle()
                }
                mssViewModel.onEvent(MssUiEvent.SetRecognizeBusy(false))
                mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(true))
                MssTopToast.show(
                  this@SubjectSegmentationActivity,
                  R.string.mss_favorites_save_failed,
                  Toast.LENGTH_LONG,
                )
                return@withContext
              }
              mssViewModel.incrementFavoritesUnread()
              mssViewModel.startFlySticker(sticker)
            }
          }
          MssStickerPipelineOutcome.NoSubject -> {
            withContext(Dispatchers.Main) {
              if (!isDestroyed) {
                mssViewModel.onEvent(MssUiEvent.SetRecognizeBusy(false))
                mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(true))
                MssTopToast.show(
                  this@SubjectSegmentationActivity,
                  R.string.mss_toast_no_subject,
                  Toast.LENGTH_LONG,
                )
              }
            }
          }
          MssStickerPipelineOutcome.Failed -> {
            withContext(Dispatchers.Main) {
              if (!isDestroyed) {
                mssViewModel.onEvent(MssUiEvent.SetRecognizeBusy(false))
                mssViewModel.onEvent(MssUiEvent.SetRecognizeEnabled(true))
                MssTopToast.show(
                  this@SubjectSegmentationActivity,
                  R.string.mss_favorites_save_failed,
                  Toast.LENGTH_LONG,
                )
              }
            }
          }
        }
      }
    }
  }

  override fun onDestroy() {
    cameraBinder.unbind()
    cameraIoExecutor.shutdown()
    graphicOverlay?.setImageMatrixSource(null)
    val bmp = displayBitmap
    if (bmp != null && !bmp.isRecycled) {
      bmp.recycle()
    }
    displayBitmap = null
    super.onDestroy()
  }

  companion object {
    private const val KEY_IMAGE_URI = "com.sy.subject_segmentation.image_uri"
    private const val KEY_IMAGE_MAX_WIDTH = "com.sy.subject_segmentation.max_w"
    private const val KEY_IMAGE_MAX_HEIGHT = "com.sy.subject_segmentation.max_h"
    /** 取景 ROI 长边小于此值时提示用户缩小缩放，减轻「双指放大后抠图发糊」观感（原图有效像素过少）。 */
    private const val MATTING_ROI_LONG_EDGE_HINT_PX = 400
    @JvmStatic
    fun start(context: Context) {
      context.startActivity(Intent(context, SubjectSegmentationActivity::class.java))
    }
  }
}
