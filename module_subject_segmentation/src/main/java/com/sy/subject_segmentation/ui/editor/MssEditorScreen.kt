package com.sy.subject_segmentation.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.ui.MssFavoritesUnreadBadge
import com.sy.subject_segmentation.ui.camera.MssCameraPageDrawables
import com.sy.subject_segmentation.ui.home.ArtStampHomeDrawables
import com.sy.subject_segmentation.viewmodel.MssWindowRect
import com.sy.subject_segmentation.widget.FreePanZoomImageView
import com.sy.subject_segmentation.widget.GraphicOverlay
import com.sy.subject_segmentation.widget.ViewfinderView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MssEditorScreen(
  selectedMould: String,
  onMouldChange: (String) -> Unit,
  onBack: () -> Unit,
  onOpenFavorites: () -> Unit,
  favoritesUnreadCount: Int,
  recognizeEnabled: Boolean,
  isRecognizeBusy: Boolean,
  mattingFrameScale: Float,
  mattingOutlineColorArgb: Int,
  onOpenMattingSettings: () -> Unit,
  onFavoritesIconBoundsInWindow: (MssWindowRect) -> Unit,
  onPreviewAreaPlaced: (widthPx: Int, heightPx: Int) -> Unit,
  onViewsReady: (FreePanZoomImageView, GraphicOverlay, ViewfinderView) -> Unit,
  onChangePhoto: () -> Unit,
  onTakePhoto: () -> Unit,
  onPunchAndSave: () -> Unit,
  onRotate: () -> Unit,
  onResetView: () -> Unit,
  onViewsRelease: () -> Unit = {},
) {
  val onSurface = colorResource(R.color.mss_home_on_surface)
  val spec = ArtStampHomeDrawables.Specified
  val camSpec = MssCameraPageDrawables.Specified

  Column(Modifier.fillMaxSize().background(colorResource(R.color.mss_editor_panel_bg))) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(colorResource(R.color.mss_home_top_bar))
          .padding(horizontal = 4.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        onClick = onBack,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent
      ) {
        Icon(
          painter = painterResource(ArtStampHomeDrawables.Placeholder.editorBack),
          contentDescription = stringResource(R.string.mss_home_back_content_desc),
          modifier = Modifier
            .padding(12.dp)
            .size(24.dp),
          tint = onSurface
        )
      }
      Text(
        text = stringResource(R.string.mss_home_title),
        modifier = Modifier.weight(1f),
        textAlign = TextAlign.Center,
        color = onSurface,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.titleLarge
      )
      Surface(
        onClick = onOpenMattingSettings,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent
      ) {
        Icon(
          painter = painterResource(camSpec.settings),
          contentDescription = stringResource(R.string.mss_editor_matting_settings_a11y),
          modifier = Modifier
            .padding(12.dp)
            .size(24.dp),
          tint = onSurface
        )
      }
      Box {
        Surface(
          onClick = onOpenFavorites,
          shape = RoundedCornerShape(12.dp),
          color = Color.Transparent
        ) {
          Icon(
            painter = painterResource(spec.projectsOrGallery),
            contentDescription = stringResource(R.string.mss_home_a11y_projects),
            modifier = Modifier
              .padding(12.dp)
              .size(24.dp)
              .onGloballyPositioned { coords ->
                onFavoritesIconBoundsInWindow(
                  MssWindowRect.fromBoundsInWindow(coords.boundsInWindow())
                )
              },
            tint = onSurface
          )
        }
        MssFavoritesUnreadBadge(
          count = favoritesUnreadCount,
          modifier =
            Modifier
              .align(Alignment.TopEnd)
              .offset(x = 2.dp, y = 2.dp)
        )
      }
    }
    SubjectSegmentationScreen(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      mattingFrameScale = mattingFrameScale,
      mattingOutlineColorArgb = mattingOutlineColorArgb,
      selectedMould = selectedMould,
      onMouldChange = onMouldChange,
      recognizeEnabled = recognizeEnabled,
      isRecognizeBusy = isRecognizeBusy,
      onPreviewAreaPlaced = onPreviewAreaPlaced,
      onViewsReady = onViewsReady,
      onPunchAndSave = onPunchAndSave,
      onChangePhoto = onChangePhoto,
      onTakePhoto = onTakePhoto,
      onAdjustClick = onOpenMattingSettings,
      onWandClick = {},
      onRotate = onRotate,
      onResetView = onResetView,
      onViewsRelease = onViewsRelease,
    )
  }
}
