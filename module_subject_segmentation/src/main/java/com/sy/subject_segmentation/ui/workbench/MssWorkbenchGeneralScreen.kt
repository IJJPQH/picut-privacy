package com.sy.subject_segmentation.ui.workbench

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.ui.MssFavoritesUnreadBadge
import com.sy.subject_segmentation.ui.editor.MssEditorMattingControls
import com.sy.subject_segmentation.ui.editor.MssSegmentationPreviewAndroidView
import com.sy.subject_segmentation.ui.home.ArtStampHomeUiEvent
import com.sy.subject_segmentation.ui.home.MssHomeTokens
import com.sy.subject_segmentation.widget.FreePanZoomImageView
import com.sy.subject_segmentation.widget.GraphicOverlay
import com.sy.subject_segmentation.widget.ViewfinderView

/**
 * 「工作台-通用功能」：纸纹底 [module_subject_segmentation_bg_home]；Tab0 抠图整合原编辑预览（拖拽缩放 + 黄虚线框）及蒙版面板。
 */
private const val WorkbenchMattingQjkOuterHorizontalPad = 14
private const val WorkbenchMattingQjkOuterVerticalPad = 13
private const val WorkbenchMattingQjkInnerPad = 14
/** 兼容 [workbenchToolTabIndex] 仍为 0〜4；底栏 Tab 已移除，通常仅使用 0（抠图）。 */
private const val WorkbenchToolTabCount = 5

/**
 * 通用功能中部：预览在上、**工具条紧挨预览下方**（不换行到浮层内）；仅通过 [preview] 替换中间画板。
 */
@Composable
private fun GeneralWorkbenchPreviewWithToolbar(
  onToolbarHy: () -> Unit,
  onRotate: () -> Unit,
  onToolbarHt: () -> Unit,
  onToolbarBc: () -> Unit,
  saveBusy: Boolean = false,
  modifier: Modifier = Modifier,
  preview: @Composable () -> Unit,
) {
  Column(modifier = modifier.fillMaxSize()) {
    Box(
      modifier = Modifier.fillMaxWidth(),
      contentAlignment = Alignment.TopCenter,
    ) {
      preview()
    }
    GeneralToolbarRow(
      onHyClick = onToolbarHy,
      onXzClick = onRotate,
      onHtClick = onToolbarHt,
      onBcClick = onToolbarBc,
      bcBusy = saveBusy,
    )
  }
}

/**
 * 抠图 Tab：中央预览区叠在 [module_subject_segmentation_bg_qjk] 上（外/内边距与稿一致）；
 * 布局与 [GeneralWorkbenchPreviewWithToolbar] 与其它 Tab 一致。抠图模板/设置在 [WorkbenchMattingBottomSheet] 全宽浮层中；预览画板按切图 bg_qjk 固有尺寸固定，不随余量伸缩。
 */
@Suppress("LongMethod")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkbenchMattingTabContent(
  mattingFrameScale: Float,
  mattingOutlineColorArgb: Int,
  onMattingPreviewAreaPlaced: (widthPx: Int, heightPx: Int) -> Unit,
  onMattingViewsReady: (FreePanZoomImageView, GraphicOverlay, ViewfinderView) -> Unit,
  onMattingViewsRelease: () -> Unit,
  selectedMould: String,
  onRotate: () -> Unit,
  onToolbarHy: () -> Unit,
  onToolbarHt: () -> Unit,
  onToolbarBc: () -> Unit,
  saveBusy: Boolean,
) {
  val canvasBg = colorResource(R.color.mss_editor_canvas_bg)
  val qjkPainter = painterResource(id = R.mipmap.module_subject_segmentation_bg_qjk)
  val density = LocalDensity.current
  val sz = qjkPainter.intrinsicSize
  val plateModifier =
    remember(sz, density) {
      if (sz.width.isFinite() && sz.height.isFinite() && sz.width > 0f && sz.height > 0f) {
        with(density) {
          Modifier.width(sz.width.toDp()).height(sz.height.toDp())
        }
      } else {
        Modifier.fillMaxWidth(0.92f).aspectRatio(1f)
      }
    }
  GeneralWorkbenchPreviewWithToolbar(
    onToolbarHy = onToolbarHy,
    onRotate = onRotate,
    onToolbarHt = onToolbarHt,
    onToolbarBc = onToolbarBc,
    saveBusy = saveBusy,
  ) {
    Box(
      modifier =
        Modifier.padding(
          horizontal = WorkbenchMattingQjkOuterHorizontalPad.dp,
          vertical = WorkbenchMattingQjkOuterVerticalPad.dp,
        ),
    ) {
      Box(modifier = plateModifier) {
        Image(
          painter = qjkPainter,
          contentDescription = null,
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.FillBounds,
        )
        MssSegmentationPreviewAndroidView(
          mattingFrameScale = mattingFrameScale,
          mattingMouldId = selectedMould,
          mattingOutlineColorArgb = mattingOutlineColorArgb,
          onPreviewAreaPlaced = onMattingPreviewAreaPlaced,
          onViewsReady = onMattingViewsReady,
          onViewsRelease = onMattingViewsRelease,
          modifier =
            Modifier
              .fillMaxSize()
              .padding(WorkbenchMattingQjkInnerPad.dp)
              .background(canvasBg),
          overlay = {},
        )
      }
    }
  }
}
@Suppress("ComposableLambdaParameterNaming")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MssWorkbenchGeneralScreen(
  selectedToolTabIndex: Int,
  favoritesUnreadCount: Int,
  onHomeUiEvent: (ArtStampHomeUiEvent) -> Unit,
  mattingFrameScale: Float,
  mattingOutlineColorArgb: Int,
  selectedMould: String,
  onMouldChange: (String) -> Unit,
  recognizeEnabled: Boolean,
  isRecognizeBusy: Boolean,
  onMattingPreviewAreaPlaced: (widthPx: Int, heightPx: Int) -> Unit,
  onMattingViewsReady: (FreePanZoomImageView, GraphicOverlay, ViewfinderView) -> Unit,
  onMattingViewsRelease: () -> Unit,
  onPunchAndSave: () -> Unit,
  onChangePhoto: () -> Unit,
  onTakePhoto: () -> Unit,
  onOpenMattingSettings: () -> Unit,
  onRotate: () -> Unit,
  onResetView: () -> Unit,
  onToolbarHy: () -> Unit,
  onToolbarHt: () -> Unit,
  onToolbarBc: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tab = selectedToolTabIndex.coerceIn(0, WorkbenchToolTabCount - 1)
  var mattingDockSheetVisible by rememberSaveable { mutableStateOf(true) }

  Box(modifier = modifier.fillMaxSize()) {
    Image(
      painter = painterResource(id = R.mipmap.module_subject_segmentation_bg_home),
      contentDescription = null,
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.FillBounds,
    )
    Column(
      Modifier
        .fillMaxSize()
        .padding(horizontal = MssHomeTokens.ScreenPaddingHorizontal),
    ) {
      GeneralWorkbenchTopBar(
        modifier = Modifier.statusBarsPadding(),
        favoritesUnreadCount = favoritesUnreadCount,
        onSettings = { onHomeUiEvent(ArtStampHomeUiEvent.OpenSettings) },
        onTakePhoto = { onHomeUiEvent(ArtStampHomeUiEvent.TakePhoto) },
        onFavorites = { onHomeUiEvent(ArtStampHomeUiEvent.OpenFavorites) },
      )
      Column(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
      ) {
        Crossfade(
          targetState = tab,
          modifier = Modifier.fillMaxWidth().weight(1f),
          label = "workbench_general_preview",
        ) { t ->
          when (t) {
            0 ->
              WorkbenchMattingTabContent(
                mattingFrameScale = mattingFrameScale,
                mattingOutlineColorArgb = mattingOutlineColorArgb,
                onMattingPreviewAreaPlaced = onMattingPreviewAreaPlaced,
                onMattingViewsReady = onMattingViewsReady,
                onMattingViewsRelease = onMattingViewsRelease,
                selectedMould = selectedMould,
                onRotate = onRotate,
                onToolbarHy = onToolbarHy,
                onToolbarHt = onToolbarHt,
                onToolbarBc = onToolbarBc,
                saveBusy = isRecognizeBusy,
              )
            else ->
              GeneralWorkbenchPreviewWithToolbar(
                onToolbarHy = {},
                onRotate = {},
                onToolbarHt = {},
                onToolbarBc = {},
              ) {
                GeneralPreviewCard(toolTabIndex = t)
              }
          }
        }
      }
    }
    if (tab == 0 && mattingDockSheetVisible) {
      WorkbenchMattingBottomSheet(
        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
        bottomContentReserve = 0.dp,
        onFullyCollapsed = { mattingDockSheetVisible = false },
      ) {
        MssEditorMattingControls(
          selectedMould = selectedMould,
          onMouldChange = onMouldChange,
          recognizeEnabled = recognizeEnabled,
          isRecognizeBusy = isRecognizeBusy,
          onPunchAndSave = onPunchAndSave,
          onChangePhoto = onChangePhoto,
          onRotate = onRotate,
          onResetView = onResetView,
          workbenchSheetStyle = true,
          workbenchInOverlaySheet = true,
          header = {
            WorkbenchMattingTabStrip(
              onMaskTab = {},
              onSettingsTab = onOpenMattingSettings,
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          },
        )
      }
    }
    if (tab == 0 && !mattingDockSheetVisible) {
      FloatingActionButton(
        onClick = { mattingDockSheetVisible = true },
        modifier =
          Modifier
            .align(Alignment.BottomEnd)
            .navigationBarsPadding()
            .padding(end = 16.dp, bottom = 16.dp),
        containerColor = colorResource(R.color.mss_home_fab),
        contentColor = Color.White,
        elevation = FloatingActionButtonDefaults.elevation(4.dp, 4.dp, 4.dp, 4.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.KeyboardArrowUp,
          contentDescription =
            stringResource(R.string.mss_workbench_restore_matting_panel_a11y),
        )
      }
    }
  }
}

@Composable
private fun WorkbenchMattingTabStrip(
  onMaskTab: () -> Unit,
  onSettingsTab: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val onSurface = colorResource(R.color.mss_home_on_surface)
  val muted = colorResource(R.color.mss_editor_subtitle)
  Row(
    modifier = modifier.fillMaxWidth().padding(bottom = 10.dp, start = 20.dp, end = 20.dp),
    horizontalArrangement = Arrangement.SpaceEvenly,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = stringResource(R.string.mss_workbench_matting_tab_mask),
      fontSize = 16.sp,
      fontWeight = FontWeight.Bold,
      color = onSurface,
      modifier =
        Modifier
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Button,
            onClick = onMaskTab,
          )
          .padding(horizontal = 2.dp),
    )
    Text(
      text = stringResource(R.string.mss_workbench_matting_tab_settings),
      fontSize = 15.sp,
      fontWeight = FontWeight.Normal,
      color = muted,
      modifier =
        Modifier
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Button,
            onClick = onSettingsTab,
          )
          .padding(horizontal = 2.dp),
    )
  }
}

@Composable
private fun GeneralWorkbenchTopBar(
  favoritesUnreadCount: Int,
  onSettings: () -> Unit,
  onTakePhoto: () -> Unit,
  onFavorites: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.Start,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      HomeStyleIconTap(
        iconRes = R.mipmap.module_subject_segmentation_icon_sz,
        contentDesc = stringResource(id = R.string.mss_home_a11y_settings),
        onClick = onSettings,
      )
    }
    Image(
      painter = painterResource(id = R.mipmap.module_subject_segmentation_title_home),
      contentDescription = stringResource(id = R.string.mss_home_a11y_brand_logo),
      modifier = Modifier.wrapContentSize(),
      contentScale = ContentScale.Fit,
    )
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.End,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      HomeStyleIconTap(
        iconRes = R.mipmap.module_subject_segmentation_icon_xj,
        contentDesc = stringResource(id = R.string.mss_home_a11y_take_photo),
        onClick = onTakePhoto,
      )
      Box(
        contentAlignment = Alignment.TopEnd,
        modifier = Modifier.padding(start = 8.dp),
      ) {
        HomeStyleIconTap(
          iconRes = R.mipmap.module_subject_segmentation_icon_sc,
          contentDesc = stringResource(id = R.string.mss_home_a11y_projects),
          onClick = onFavorites,
        )
        MssFavoritesUnreadBadge(
          count = favoritesUnreadCount,
          modifier = Modifier.offset(x = (-2).dp, y = 2.dp),
        )
      }
    }
  }
}

@Composable
private fun HomeStyleIconTap(
  iconRes: Int,
  contentDesc: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .defaultMinSize(MssHomeTokens.MinTouchTarget, MssHomeTokens.MinTouchTarget)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          role = Role.Button,
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = iconRes),
      contentDescription = contentDesc,
      modifier = Modifier.wrapContentSize(),
      contentScale = ContentScale.Fit,
    )
  }
}

@Composable
private fun GeneralPreviewCard(
  toolTabIndex: Int,
  modifier: Modifier = Modifier,
) {
  val qjkPainter =
    painterResource(id = R.mipmap.module_subject_segmentation_bg_qjk)
  val density = LocalDensity.current
  val sz = qjkPainter.intrinsicSize
  val plateModifier =
    remember(sz, density) {
      if (sz.width.isFinite() && sz.height.isFinite() && sz.width > 0f && sz.height > 0f) {
        with(density) {
          Modifier.width(sz.width.toDp()).height(sz.height.toDp())
        }
      } else {
        Modifier.fillMaxWidth(0.92f).aspectRatio(1f)
      }
    }

  Box(
    modifier = modifier.fillMaxWidth().wrapContentSize(Alignment.Center),
    contentAlignment = Alignment.Center,
  ) {
    Box(modifier = plateModifier) {
      Image(
        painter = qjkPainter,
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.FillBounds,
      )
      Box(
        modifier =
          Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 24.dp),
      ) {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
          Image(
            painter = painterResource(id = R.mipmap.module_subject_segmentation_jgg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
          )
          when (toolTabIndex) {
            2 ->
              Image(
                painter = painterResource(id = R.mipmap.module_subject_segmentation_icon_msk),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().alpha(0.14f),
                contentScale = ContentScale.Crop,
              )
            3 ->
              Image(
                painter =
                  painterResource(
                    id = R.mipmap.module_subject_segmentation_edit_grid_nine_linear,
                  ),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
              )
            4 ->
              Box(
                modifier =
                  Modifier
                    .padding(horizontal = 16.dp, vertical = 18.dp)
                    .fillMaxSize()
                    .border(
                      BorderStroke(1.5.dp, Color.White.copy(alpha = 0.92f)),
                    ),
              )
            else -> Unit
          }
        }
      }
    }
  }
}

@Composable
private fun GeneralToolbarRow(
  modifier: Modifier = Modifier,
  onHyClick: () -> Unit = {},
  onXzClick: () -> Unit = {},
  onHtClick: () -> Unit = {},
  onBcClick: () -> Unit = {},
  bcBusy: Boolean = false,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      TygnToolbarIconOnly(
        iconRes = R.mipmap.module_subject_segmentation_icon_tygn_hy,
        contentDescription =
          stringResource(id = R.string.mss_workbench_gzt_tool_frame),
        onClick = onHyClick,
      )
      TygnToolbarIconOnly(
        iconRes = R.mipmap.module_subject_segmentation_icon_tygn_xz,
        contentDescription =
          stringResource(id = R.string.mss_workbench_gzt_tool_rotate),
        onClick = onXzClick,
      )
    }
    Row(
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      TygnToolbarIconOnly(
        iconRes = R.mipmap.module_subject_segmentation_icon_tygn_ht,
        contentDescription =
          stringResource(id = R.string.mss_workbench_gzt_tool_save),
        onClick = onHtClick,
      )
      if (bcBusy) {
        Box(
          modifier =
            Modifier.defaultMinSize(
              MssHomeTokens.MinTouchTarget,
              MssHomeTokens.MinTouchTarget,
            ),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(
            modifier = Modifier.size(36.dp),
            color = colorResource(R.color.mss_home_fab),
            strokeWidth = 3.dp,
          )
        }
      } else {
        TygnToolbarIconOnly(
          iconRes = R.mipmap.module_subject_segmentation_icon_tygn_bc,
          contentDescription =
            stringResource(id = R.string.mss_workbench_gzt_tool_export),
          onClick = onBcClick,
        )
      }
    }
  }
}

@Composable
private fun TygnToolbarIconOnly(
  iconRes: Int,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .defaultMinSize(MssHomeTokens.MinTouchTarget, MssHomeTokens.MinTouchTarget)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          role = Role.Button,
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = iconRes),
      contentDescription = contentDescription,
      modifier = Modifier.wrapContentSize(),
      contentScale = ContentScale.Fit,
    )
  }
}
