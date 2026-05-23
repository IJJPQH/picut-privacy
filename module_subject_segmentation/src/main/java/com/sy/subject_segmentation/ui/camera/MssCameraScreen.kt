package com.sy.subject_segmentation.ui.camera

import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.sy.subject_segmentation.ui.editor.mattingTemplateRows
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.ui.MssFavoritesUnreadBadge
import com.sy.subject_segmentation.ui.home.ArtStampHomeDrawables
import com.sy.subject_segmentation.viewmodel.MssWindowRect

import com.sy.subject_segmentation.ui.editor.MattingTemplateRow
import com.sy.subject_segmentation.matting.MssMattingMould
import com.sy.subject_segmentation.matting.MssViewfinderShape
import com.sy.subject_segmentation.widget.ViewfinderView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MssCameraScreen(
  selectedMould: String,
  onPreviewViewReady: (PreviewView) -> Unit,
  onCameraScreenDispose: () -> Unit,
  onClose: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenFavorites: () -> Unit,
  onPunchAndSave: () -> Unit,
  onShutter: () -> Unit,
  onToolIndex: (Int) -> Unit,
  punchIsBusy: Boolean,
  favoritesUnreadCount: Int,
  onTopRightTargetBoundsInWindow: (MssWindowRect) -> Unit,
  /** 与 [MssCameraViewfinderOverlay] 同区域：用于将虚线框映射到成片像素。 */
  onPreviewLayoutForMapping: (widthPx: Int, heightPx: Int, viewfinderBoxMaxWidthPx: Float) -> Unit,
  viewfinderFrameScale: Float = 1f,
  mattingOutlineColorArgb: Int,
) {
  DisposableEffect(Unit) {
    onDispose { onCameraScreenDispose() }
  }
  val density = LocalDensity.current
  val context = LocalContext.current
  val cameraMappingVerticalOffsetPx =
    remember(context.resources.configuration) {
      -context.resources.getDimension(R.dimen.mss_camera_viewfinder_vertical_offset_up)
    }
  val viewfinderBoxMaxWidthPx = with(density) { 280.dp.toPx() }
  val spec = MssCameraPageDrawables.Specified
  val homeSpec = ArtStampHomeDrawables.Specified
  val ph = MssCameraPageDrawables.Placeholder
  val onDark = Color.White
  val glassBg = Color(0x66000000)
  
  val cameraTemplateRows = listOf(
    MattingTemplateRow(MssMattingMould.SMART, R.string.mss_matting_tpl_smart, R.mipmap.module_subject_segmentation_pzkt_mb_zn_nor, R.mipmap.module_subject_segmentation_pzkt_mb_zn_sel),
    MattingTemplateRow(MssMattingMould.STAMP, R.string.mss_matting_tpl_stamp, R.mipmap.module_subject_segmentation_pzkt_mb_yp_nor, R.mipmap.module_subject_segmentation_pzkt_mb_yp_sel),
    MattingTemplateRow(MssMattingMould.HEART, R.string.mss_matting_tpl_heart, R.mipmap.module_subject_segmentation_pzkt_mb_ax_nor, R.mipmap.module_subject_segmentation_pzkt_mb_ax_sel),
    MattingTemplateRow(MssMattingMould.STAR, R.string.mss_matting_tpl_star, R.mipmap.module_subject_segmentation_pzkt_mb_wjx_nor, R.mipmap.module_subject_segmentation_pzkt_mb_wjx_sel),
    MattingTemplateRow(MssMattingMould.CIRCLE, R.string.mss_matting_tpl_circle, R.mipmap.module_subject_segmentation_pzkt_mb_yx_nor, R.mipmap.module_subject_segmentation_pzkt_mb_yx_sel),
    MattingTemplateRow(MssMattingMould.FLOWER, R.string.mss_matting_tpl_flower, R.mipmap.module_subject_segmentation_pzkt_mb_hd_nor, R.mipmap.module_subject_segmentation_pzkt_mb_hd_sel),
    MattingTemplateRow(MssMattingMould.CLOVER, R.string.mss_matting_tpl_clover, R.mipmap.module_subject_segmentation_pzkt_mb_syc_nor, R.mipmap.module_subject_segmentation_pzkt_mb_syc_sel),
    MattingTemplateRow(MssMattingMould.POLYGON, R.string.mss_matting_tpl_polygon, R.mipmap.module_subject_segmentation_pzkt_mb_dbx_nor, R.mipmap.module_subject_segmentation_pzkt_mb_dbx_sel)
  )

  Box(Modifier.fillMaxSize().background(Color.Black)) {
    AndroidView(
      factory = { ctx ->
        PreviewView(ctx).apply {
          scaleType = PreviewView.ScaleType.FILL_CENTER
          onPreviewViewReady(this)
        }
      },
      modifier =
        Modifier
          .fillMaxSize()
          .onGloballyPositioned { coords ->
            val s = coords.size
            onPreviewLayoutForMapping(s.width, s.height, viewfinderBoxMaxWidthPx)
          },
    )
    AndroidView(
      factory = { ctx ->
        com.sy.subject_segmentation.widget.ViewfinderView(ctx).apply {
          drawOutsideDimming = true
        }
      },
      update = { view ->
        view.frameScale = viewfinderFrameScale
        view.outlineColorArgb = mattingOutlineColorArgb
        view.maskShape = com.sy.subject_segmentation.matting.mattingIdToViewfinderShape(selectedMould)
        view.mappingVerticalOffsetPx = cameraMappingVerticalOffsetPx
      },
      modifier = Modifier.fillMaxSize()
    )

    // 顶部栏
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Image(
        painter = painterResource(R.mipmap.icon_fh_pzkt),
        contentDescription = stringResource(R.string.mss_cam_a11y_close),
        modifier = Modifier.clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onClose
        )
      )

      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(
          painter = painterResource(R.mipmap.icon_ktsz_pzkt),
          contentDescription = stringResource(R.string.mss_cam_a11y_settings),
          modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onOpenSettings
          )
        )
        Box {
          Image(
            painter = painterResource(R.mipmap.icon_sc_pzkt),
            contentDescription = stringResource(R.string.mss_home_a11y_projects),
            modifier =
              Modifier
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  enabled = !punchIsBusy,
                  onClick = onOpenFavorites
                )
                .onGloballyPositioned { coords ->
                  onTopRightTargetBoundsInWindow(
                    MssWindowRect.fromBoundsInWindow(coords.boundsInWindow())
                  )
                }
          )
          MssFavoritesUnreadBadge(
            count = favoritesUnreadCount,
            modifier =
              Modifier
                .align(Alignment.TopEnd)
                .offset(x = 0.dp, y = 0.dp)
          )
        }
      }
    }

    // 底部控制区
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .align(Alignment.BottomCenter)
          .navigationBarsPadding()
          .padding(bottom = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      val selectedIndex = cameraTemplateRows.indexOfFirst { it.id == selectedMould }.coerceAtLeast(0)

      LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        itemsIndexed(cameraTemplateRows) { index, row ->
          val isSelected = index == selectedIndex
          Image(
            painter = painterResource(if (isSelected) row.selRes else row.norRes),
            contentDescription = null,
            modifier = Modifier
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                  onToolIndex(index)
                }
              )
          )
        }
      }

      Spacer(modifier = Modifier.height(32.dp))

      // 拍照快门
      Box(
        modifier =
          Modifier
            .size(76.dp)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              enabled = !punchIsBusy,
              onClick = onShutter,
            )
            .background(glassBg, CircleShape)
            .border(4.dp, Color(0x33FFFFFF), CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Box(
          modifier =
            Modifier
              .size(60.dp)
              .background(Color.White, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          if (punchIsBusy) {
            CircularProgressIndicator(
              modifier = Modifier.size(24.dp),
              color = Color.Black,
              strokeWidth = 2.dp
            )
          }
        }
      }
    }
  }
}
