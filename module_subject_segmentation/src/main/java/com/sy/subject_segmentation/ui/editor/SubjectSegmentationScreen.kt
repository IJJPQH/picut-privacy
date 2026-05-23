package com.sy.subject_segmentation.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.ui.camera.MssCameraPageDrawables
import com.sy.subject_segmentation.matting.MssMattingMould
import com.sy.subject_segmentation.ui.home.ArtStampHomeDrawables
import com.sy.subject_segmentation.widget.FreePanZoomImageView
import com.sy.subject_segmentation.widget.GraphicOverlay
import com.sy.subject_segmentation.widget.ViewfinderView

@Immutable
internal data class MattingTemplateRow(
  val id: String,
  val labelRes: Int,
  val norRes: Int,
  val selRes: Int,
)

internal val mattingTemplateRows: List<MattingTemplateRow> = listOf(
  MattingTemplateRow(
    MssMattingMould.SMART,
    R.string.mss_matting_tpl_smart,
    R.mipmap.module_subject_segmentation_icon_ktmb_zn_nor,
    R.mipmap.module_subject_segmentation_icon_ktmb_zn_sel,
  ),
  MattingTemplateRow(
    MssMattingMould.STAMP,
    R.string.mss_matting_tpl_stamp,
    R.mipmap.module_subject_segmentation_icon_ktmb_yp_nor,
    R.mipmap.module_subject_segmentation_icon_ktmb_yp_sel,
  ),
  MattingTemplateRow(
    MssMattingMould.HEART,
    R.string.mss_matting_tpl_heart,
    R.mipmap.module_subject_segmentation_icon_ktmb_ax_nor,
    R.mipmap.module_subject_segmentation_icon_ktmb_ax_sel,
  ),
  MattingTemplateRow(
    MssMattingMould.STAR,
    R.string.mss_matting_tpl_star,
    R.mipmap.module_subject_segmentation_icon_ktmb_wjx_nor,
    R.mipmap.module_subject_segmentation_icon_ktmb_wjx_sel,
  ),
  MattingTemplateRow(
    MssMattingMould.CIRCLE,
    R.string.mss_matting_tpl_circle,
    R.mipmap.module_subject_segmentation_icon_ktmb_yx_nor,
    R.mipmap.module_subject_segmentation_icon_ktmb_yx_sel,
  ),
  MattingTemplateRow(
    MssMattingMould.FLOWER,
    R.string.mss_matting_tpl_flower,
    R.mipmap.module_subject_segmentation_icon_ktmb_hd_nor,
    R.mipmap.module_subject_segmentation_icon_ktmb_hd_sel,
  ),
  MattingTemplateRow(
    MssMattingMould.CLOVER,
    R.string.mss_matting_tpl_clover,
    R.mipmap.module_subject_segmentation_icon_ktmb_syc_nor,
    R.mipmap.module_subject_segmentation_icon_ktmb_syc_sel,
  ),
  MattingTemplateRow(
    MssMattingMould.POLYGON,
    R.string.mss_matting_tpl_polygon,
    R.mipmap.module_subject_segmentation_icon_ktmb_dbx_nor,
    R.mipmap.module_subject_segmentation_icon_ktmb_dbx_sel,
  ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MssEditorMattingControls(
  selectedMould: String,
  onMouldChange: (String) -> Unit,
  recognizeEnabled: Boolean,
  isRecognizeBusy: Boolean,
  onPunchAndSave: () -> Unit,
  onChangePhoto: () -> Unit,
  onRotate: () -> Unit,
  onResetView: () -> Unit,
  modifier: Modifier = Modifier,
  header: @Composable () -> Unit = {},
  /** 工作台底部：白底圆角区，不显示「打孔并保存」大按钮与重复的模板标题（与顶部分段标签一致）。 */
  workbenchSheetStyle: Boolean = false,
  /**
   * 工作台浮层底栏内：全宽不留父级水平 padding，横向内边距只作用于模板列表；底部安全区由外层 [WorkbenchMattingBottomSheet] 处理。
   */
  workbenchInOverlaySheet: Boolean = false,
) {
  val onSurface = colorResource(R.color.mss_home_on_surface)
  val ph = MssCameraPageDrawables.Placeholder
  val templateListState = rememberLazyListState()
  LaunchedEffect(selectedMould) {
    val idx = mattingTemplateRows.indexOfFirst { it.id == selectedMould }
    if (idx >= 0) {
      templateListState.animateScrollToItem(idx)
    }
  }

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(
          if (workbenchSheetStyle) {
            Color.Transparent
          } else {
            colorResource(R.color.mss_editor_panel_bg)
          },
        )
        .then(
          if (workbenchSheetStyle && workbenchInOverlaySheet) {
            Modifier
          } else {
            Modifier.navigationBarsPadding()
          },
        )
        .padding(
          horizontal =
            when {
              workbenchSheetStyle && workbenchInOverlaySheet -> 0.dp
              workbenchSheetStyle -> 16.dp
              else -> 12.dp
            },
          vertical =
            when {
              workbenchSheetStyle && workbenchInOverlaySheet -> 6.dp
              workbenchSheetStyle -> 10.dp
              else -> 8.dp
            },
        ),
  ) {
    header()
    if (!workbenchSheetStyle) {
      Text(
        text = stringResource(R.string.mss_matting_template_title),
        color = colorResource(R.color.mss_editor_subtitle),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
      )
    }
    LazyRow(
      state = templateListState,
      contentPadding =
        if (workbenchSheetStyle && workbenchInOverlaySheet) {
          PaddingValues(horizontal = 16.dp)
        } else {
          PaddingValues(0.dp)
        },
      horizontalArrangement =
        Arrangement.spacedBy(if (workbenchSheetStyle) 10.dp else 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      items(mattingTemplateRows, key = { it.id }) { row ->
        val selected = row.id == selectedMould
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier =
              Modifier
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  role = Role.Button,
                  onClick = { onMouldChange(row.id) },
                ),
            contentAlignment = Alignment.Center,
          ) {
            Image(
              painter =
                painterResource(if (selected) row.selRes else row.norRes),
              contentDescription = stringResource(row.labelRes),
            )
          }
          Spacer(Modifier.height(if (workbenchSheetStyle) 6.dp else 4.dp))
          Text(
            text = stringResource(row.labelRes),
            color =
              if (workbenchSheetStyle) {
                colorResource(R.color.mss_home_on_surface)
              } else {
                colorResource(R.color.mss_editor_subtitle)
              },
            fontSize = if (workbenchSheetStyle) 12.sp else 11.sp,
          )
        }
      }
    }
    if (!workbenchSheetStyle) {
      Spacer(Modifier.height(10.dp))
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(50.dp),
        contentAlignment = Alignment.Center,
      ) {
        if (isRecognizeBusy) {
          CircularProgressIndicator(
            modifier = Modifier.size(36.dp),
            color = colorResource(R.color.mss_home_fab),
            strokeWidth = 3.dp,
          )
        } else {
          Button(
            onClick = onPunchAndSave,
            enabled = recognizeEnabled,
            modifier =
              Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.mss_home_fab),
                contentColor = Color.White,
                disabledContainerColor = colorResource(R.color.mss_editor_button_disabled),
              ),
          ) {
            Icon(
              painter = painterResource(ph.punchButtonIcon),
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.mss_cam_punch_and_save),
              fontWeight = FontWeight.Medium,
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
      Spacer(Modifier.height(8.dp))
    } else {
      Spacer(Modifier.height(6.dp))
    }
    if (!workbenchSheetStyle) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = colorResource(R.color.mss_editor_card_bg),
        border = BorderStroke(1.dp, colorResource(R.color.mss_editor_card_border)),
      ) {
        Row(
          Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Surface(
            onClick = onChangePhoto,
            color = Color.Transparent,
            modifier = Modifier.weight(1f),
          ) {
            Row(
              Modifier
                .fillMaxWidth()
                .padding(8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                painter = painterResource(ArtStampHomeDrawables.Placeholder.selectPhotoLeadingIcon),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = onSurface,
              )
              Spacer(Modifier.size(6.dp))
              Text(
                text = stringResource(R.string.mss_editor_change_photo),
                color = onSurface,
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
          Box(Modifier.wrapContentSize(), contentAlignment = Alignment.Center) {
            Surface(
              onClick = onRotate,
              shape = RoundedCornerShape(8.dp),
              color = colorResource(R.color.mss_editor_fab_ghost),
            ) {
              Text(
                text = "⟲",
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                color = onSurface,
                fontSize = 18.sp,
              )
            }
          }
          Spacer(Modifier.size(4.dp))
          Box(Modifier.wrapContentSize(), contentAlignment = Alignment.Center) {
            Surface(
              onClick = onResetView,
              shape = RoundedCornerShape(8.dp),
              color = colorResource(R.color.mss_editor_fab_ghost),
            ) {
              Text(
                text = "↺",
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                color = onSurface,
                fontSize = 18.sp,
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SubjectSegmentationScreen(
  modifier: Modifier = Modifier.fillMaxSize(),
  mattingFrameScale: Float,
  mattingOutlineColorArgb: Int,
  selectedMould: String,
  onMouldChange: (String) -> Unit,
  recognizeEnabled: Boolean,
  isRecognizeBusy: Boolean,
  onPreviewAreaPlaced: (widthPx: Int, heightPx: Int) -> Unit,
  onViewsReady: (FreePanZoomImageView, GraphicOverlay, ViewfinderView) -> Unit,
  onPunchAndSave: () -> Unit,
  onChangePhoto: () -> Unit,
  onTakePhoto: () -> Unit,
  onAdjustClick: () -> Unit,
  onWandClick: () -> Unit,
  onRotate: () -> Unit,
  onResetView: () -> Unit,
  onViewsRelease: () -> Unit = {},
) {
  val canvasBg = colorResource(R.color.mss_editor_canvas_bg)
  val spec = ArtStampHomeDrawables.Specified
  val ph = MssCameraPageDrawables.Placeholder
  val fabBg = colorResource(R.color.mss_home_fab)

  Column(modifier) {
    MssSegmentationPreviewAndroidView(
      mattingFrameScale = mattingFrameScale,
      mattingMouldId = selectedMould,
      mattingOutlineColorArgb = mattingOutlineColorArgb,
      onPreviewAreaPlaced = onPreviewAreaPlaced,
      onViewsReady = onViewsReady,
      onViewsRelease = onViewsRelease,
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .background(canvasBg),
      overlay = {
        Box(
          Modifier
            .fillMaxSize()
            .padding(16.dp),
        ) {
          FloatingActionButton(
            onClick = onTakePhoto,
            containerColor = fabBg,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(2.dp, 2.dp, 2.dp, 2.dp),
            modifier =
              Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .size(52.dp),
          ) {
            Icon(
              painter = painterResource(spec.camera),
              contentDescription = stringResource(R.string.mss_home_a11y_camera),
              modifier = Modifier.size(26.dp),
              tint = Color.White,
            )
          }
          Row(
            modifier =
              Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            FloatingActionButton(
              onClick = onAdjustClick,
              containerColor = fabBg,
              contentColor = Color.White,
              modifier = Modifier.size(48.dp),
            ) {
              Icon(
                painter = painterResource(ph.toolDashRect),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = Color.White,
              )
            }
            FloatingActionButton(
              onClick = onWandClick,
              containerColor = fabBg,
              contentColor = Color.White,
              modifier = Modifier.size(48.dp),
            ) {
              Icon(
                painter = painterResource(ph.toolWand),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = Color.White,
              )
            }
          }
        }
      },
    )

    MssEditorMattingControls(
      selectedMould = selectedMould,
      onMouldChange = onMouldChange,
      recognizeEnabled = recognizeEnabled,
      isRecognizeBusy = isRecognizeBusy,
      onPunchAndSave = onPunchAndSave,
      onChangePhoto = onChangePhoto,
      onRotate = onRotate,
      onResetView = onResetView,
    )
  }
}

