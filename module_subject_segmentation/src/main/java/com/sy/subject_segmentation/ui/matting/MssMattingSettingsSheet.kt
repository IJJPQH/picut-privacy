package com.sy.subject_segmentation.ui.matting

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.skydoves.colorpicker.compose.BrightnessSlider
import com.github.skydoves.colorpicker.compose.ColorEnvelope
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.data.MssMattingSettings
import com.sy.subject_segmentation.data.MssModelPrecision
import com.sy.subject_segmentation.viewmodel.MssModelDownloadUi
import kotlin.math.roundToInt

private val MssSliderInactiveGrey = Color(0xFFE0E0E0)
private val MssSliderActiveBlack = Color(0xFF000000)

/** 与设计稿一致：浅灰细轨 + 黑色粗已选段 + 白圆拇指（带轻阴影）。 */
@Composable
private fun MssDesignSlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  valueRange: ClosedFloatingPointRange<Float>,
  modifier: Modifier = Modifier,
  snapStep: Float? = null,
  discreteSegments: Int = 0,
) {
  val span = valueRange.endInclusive - valueRange.start
  val onValueChangeUpdated by rememberUpdatedState(onValueChange)
  Canvas(
    modifier
      .fillMaxWidth()
      .height(40.dp)
      .pointerInput(valueRange, discreteSegments, snapStep) {
          fun mapX(rawX: Float): Float {
            val wPx = size.width.toFloat()
            val f = (rawX / wPx).coerceIn(0f, 1f)
            var v = valueRange.start + f * span
            if (discreteSegments > 0 && span > 0f) {
              val step = span / discreteSegments
              val idx =
                ((v - valueRange.start) / step).roundToInt().coerceIn(0, discreteSegments)
              v = valueRange.start + idx * step
            }
            snapStep?.let { s ->
              if (s > 0f) v = (v / s).roundToInt() * s
            }
            return v.coerceIn(valueRange.start, valueRange.endInclusive)
          }
          awaitEachGesture {
            val down = awaitFirstDown()
            onValueChangeUpdated(mapX(down.position.x))
            horizontalDrag(down.id) { change ->
              onValueChangeUpdated(mapX(change.position.x))
            }
          }
        }
    ) {
      val w = this.size.width
      val h = this.size.height
      val cy = h / 2f
      val inactiveH = 1.5.dp.toPx()
      val activeH = 3.5.dp.toPx()
      val thumbRPx = 12.dp.toPx()
      val fr =
        if (span <= 0f) {
          0f
        } else {
          ((value - valueRange.start) / span).coerceIn(0f, 1f)
        }
      val thumbCx = (fr * w).coerceIn(thumbRPx, w - thumbRPx)
      drawLine(
        color = MssSliderInactiveGrey,
        start = Offset(0f, cy),
        end = Offset(w, cy),
        strokeWidth = inactiveH,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = MssSliderActiveBlack,
        start = Offset(0f, cy),
        end = Offset(thumbCx, cy),
        strokeWidth = activeH,
        cap = StrokeCap.Round,
      )
      drawCircle(
        color = Color(0x33000000),
        radius = thumbRPx,
        center = Offset(thumbCx + 0.8f, cy + 1.2f),
      )
      drawCircle(
        color = Color.White,
        radius = thumbRPx,
        center = Offset(thumbCx, cy),
      )
    }
}
    
/** 底部弹窗紧凑拖条，减少相对「抠图设置」标题的顶部留白。 */
@Composable
internal fun MssMattingSheetDragHandle() {
  Box(
    Modifier
      .fillMaxWidth()
      .padding(top = 4.dp, bottom = 2.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      Modifier
        .width(36.dp)
        .height(4.dp)
        .clip(RoundedCornerShape(2.dp))
        .background(Color(0xFFD0D0D0)),
    )
  }
}

private val MssPresetOutlineColors: List<Color> =
  listOf(
    Color(0xFFFFFFFF),
    Color(0xFFFF0000),
    Color(0xFFFF9800),
    Color(0xFFFFEB3B),
    Color(0xFF4CAF50),
    Color(0xFF2196F3),
    Color(0xFF9C27B0),
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MssMattingSettingsSheet(
  matting: MssMattingSettings,
  modelPrecision: MssModelPrecision,
  modelDownloadUi: MssModelDownloadUi,
  onMattingChange: (MssMattingSettings) -> Unit,
  onSelectLowPrecision: () -> Unit,
  onSelectHighPrecision: () -> Unit,
  onDismiss: () -> Unit,
) {
  val scroll = rememberScrollState()
  var showRgbPicker by remember { mutableStateOf(false) }
  val outlineArgb = matting.outlineColorArgb or 0xFF000000.toInt()
  val presetIndex =
    remember(matting.outlineColorArgb) {
      MssPresetOutlineColors.indexOfFirst { preset ->
        presetToArgb(preset) == (outlineArgb and 0x00FFFFFF or 0xFF000000.toInt())
      }
    }
  val matchesPreset = presetIndex >= 0
  val showRgbPanel = showRgbPicker || !matchesPreset

  Column(
    Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .verticalScroll(scroll)
      .padding(horizontal = 20.dp)
      .padding(top = 2.dp, bottom = 24.dp)
  ) {
    Row(
      Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(R.string.mss_matting_settings_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF000000),
        modifier = Modifier.weight(1f),
      )
      IconButton(
        onClick = onDismiss,
        modifier = Modifier.size(40.dp),
      ) {
        Box(
          Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color(0xFFE8E8E8)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            Icons.Filled.Close,
            contentDescription = stringResource(R.string.mss_matting_close_a11y),
            modifier = Modifier.size(18.dp),
            tint = Color(0xFF333333),
          )
        }
      }
    }
    Spacer(Modifier.height(4.dp))

    Row(
      Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(R.string.mss_matting_frame_range),
        style = MaterialTheme.typography.bodyLarge,
        color = Color(0xFF000000),
      )
      Text(
        text = stringResource(R.string.mss_matting_scale_fmt, matting.frameScale),
        style = MaterialTheme.typography.bodyLarge,
        color = Color(0xFF000000),
      )
    }
    MssDesignSlider(
      value = matting.frameScale,
      onValueChange = { v ->
        onMattingChange(
          matting.copy(
            frameScale =
              (roundToStep(v, 0.05f)).coerceIn(
                MssMattingSettings.FRAME_SCALE_MIN,
                MssMattingSettings.FRAME_SCALE_MAX,
              ),
          ),
        )
      },
      valueRange = MssMattingSettings.FRAME_SCALE_MIN..MssMattingSettings.FRAME_SCALE_MAX,
      snapStep = 0.05f,
      modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.height(10.dp))
    Text(
      text = stringResource(R.string.mss_matting_border_color),
      style = MaterialTheme.typography.bodyLarge,
      color = Color(0xFF000000),
    )
    Spacer(Modifier.height(6.dp))
    val colorRowScroll = rememberScrollState()
    Row(
      Modifier
        .fillMaxWidth()
        .horizontalScroll(colorRowScroll),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      MssPresetOutlineColors.forEachIndexed { index, c ->
        val selected = matchesPreset && !showRgbPicker && index == presetIndex
        MssColorSwatch(
          color = c,
          selected = selected,
          onClick = {
            showRgbPicker = false
            onMattingChange(matting.copy(outlineColorArgb = presetToArgb(c)))
          },
        )
      }
      MssGradientPickerSwatch(
        selected = showRgbPanel,
        onClick = { showRgbPicker = true },
      )
    }

    if (showRgbPanel) {
      Spacer(Modifier.height(12.dp))
      HorizontalDivider()
      Spacer(Modifier.height(12.dp))
      val customPreviewColor =
        Color(
          red = android.graphics.Color.red(outlineArgb) / 255f,
          green = android.graphics.Color.green(outlineArgb) / 255f,
          blue = android.graphics.Color.blue(outlineArgb) / 255f,
          alpha = 1f,
        )
      Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(R.string.mss_matting_color_picker_hint),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
          Modifier
            .size(24.dp)
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, Color(0x33000000), RoundedCornerShape(6.dp))
            .background(customPreviewColor),
        )
      }
      Spacer(Modifier.height(8.dp))
      val controller = rememberColorPickerController()
      val initialHsvColor =
        Color(
          red = android.graphics.Color.red(outlineArgb) / 255f,
          green = android.graphics.Color.green(outlineArgb) / 255f,
          blue = android.graphics.Color.blue(outlineArgb) / 255f,
          alpha = 1f,
        )
      HsvColorPicker(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(200.dp),
        controller = controller,
        initialColor = initialHsvColor,
        onColorChanged = { envelope: ColorEnvelope ->
          if (!envelope.fromUser) return@HsvColorPicker
          val c = envelope.color
          onMattingChange(
            matting.copy(
              outlineColorArgb =
                android.graphics.Color.rgb(
                  (c.red * 255f).roundToInt().coerceIn(0, 255),
                  (c.green * 255f).roundToInt().coerceIn(0, 255),
                  (c.blue * 255f).roundToInt().coerceIn(0, 255),
                ) or 0xFF000000.toInt(),
            ),
          )
        },
      )
      Spacer(Modifier.height(8.dp))
      BrightnessSlider(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(36.dp),
        controller = controller,
      )
    }

    Spacer(Modifier.height(16.dp))
    Row(
      Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(R.string.mss_matting_border_width),
        style = MaterialTheme.typography.bodyLarge,
        color = Color(0xFF000000),
      )
      Text(
        text = stringResource(R.string.mss_matting_width_px_fmt, matting.outlineWidthPx),
        style = MaterialTheme.typography.bodyLarge,
        color = Color(0xFF000000),
      )
    }
    MssDesignSlider(
      value = matting.outlineWidthPx.toFloat(),
      onValueChange = { v ->
        onMattingChange(
          matting.copy(outlineWidthPx = v.roundToInt().coerceIn(0, MssMattingSettings.OUTLINE_WIDTH_MAX)),
        )
      },
      valueRange = 0f..MssMattingSettings.OUTLINE_WIDTH_MAX.toFloat(),
      discreteSegments = MssMattingSettings.OUTLINE_WIDTH_MAX,
      modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.height(16.dp))
    HorizontalDivider()
    Spacer(Modifier.height(12.dp))
    Text(
      text = stringResource(R.string.mss_settings_model_section),
      style = MaterialTheme.typography.bodyLarge,
      color = Color(0xFF000000),
      fontWeight = FontWeight.Medium,
    )
    Spacer(Modifier.height(4.dp))
    val precisionEnabled = modelDownloadUi == MssModelDownloadUi.Hidden
    MssModelPrecisionRow(
      selected = modelPrecision == MssModelPrecision.Low,
      title = stringResource(R.string.mss_settings_model_low_title),
      subtitle = stringResource(R.string.mss_settings_model_low_desc),
      enabled = precisionEnabled,
      onSelect = onSelectLowPrecision,
    )
    MssModelPrecisionRow(
      selected = modelPrecision == MssModelPrecision.High,
      title = stringResource(R.string.mss_settings_model_high_title),
      subtitle = stringResource(R.string.mss_settings_model_high_desc),
      enabled = precisionEnabled,
      onSelect = onSelectHighPrecision,
    )
    Spacer(Modifier.height(8.dp))
  }

  if (modelDownloadUi is MssModelDownloadUi.Visible) {
    AlertDialog(
      onDismissRequest = {},
      confirmButton = {},
      title = { Text(modelDownloadUi.message) },
      text = {
        Column {
          val prog = modelDownloadUi.progress
          if (prog < 0f) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Text(
              stringResource(R.string.mss_model_download_indeterminate),
              modifier = Modifier.padding(top = 12.dp),
              style = MaterialTheme.typography.bodyMedium,
            )
          } else {
            LinearProgressIndicator(
              progress = { prog.coerceIn(0f, 1f) },
              modifier = Modifier.fillMaxWidth(),
            )
            Text(
              stringResource(
                R.string.mss_model_download_progress_fmt,
                (prog * 100).toInt().coerceIn(0, 100),
              ),
              modifier = Modifier.padding(top = 12.dp),
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      },
    )
  }
}

@Composable
private fun MssModelPrecisionRow(
  selected: Boolean,
  title: String,
  subtitle: String,
  enabled: Boolean,
  onSelect: () -> Unit,
) {
  val alpha = if (enabled) 1f else 0.45f
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          enabled = enabled,
          role = Role.RadioButton,
          onClick = onSelect,
        )
        .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    RadioButton(
      selected = selected,
      onClick = onSelect,
      enabled = enabled,
    )
    Column(Modifier.weight(1f).padding(end = 12.dp)) {
      Text(
        title,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
      )
      Text(
        subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
        modifier = Modifier.padding(top = 2.dp),
      )
    }
  }
}

private fun Color.needsLightOutline(): Boolean {
  return red > 0.92f && green > 0.92f && blue > 0.92f
}

@Composable
private fun MssColorSwatch(
  color: Color,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val ring =
    when {
      selected -> Color(0xFF000000)
      color.needsLightOutline() -> Color(0xFFBDBDBD)
      else -> Color.Transparent
    }
  val strokeW =
    when {
      selected -> 2.dp
      color.needsLightOutline() -> 1.dp
      else -> 0.dp
    }
  Box(
    modifier =
      Modifier
        .size(26.dp)
        .clip(CircleShape)
        .border(strokeW, ring, CircleShape)
        .background(color),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      onClick = onClick,
      modifier = Modifier.matchParentSize(),
      color = Color.Transparent,
    ) {}
  }
}

@Composable
private fun MssGradientPickerSwatch(
  selected: Boolean,
  onClick: () -> Unit,
) {
  Box(
    modifier =
      Modifier
        .size(26.dp)
        .clip(CircleShape)
        .then(
          if (selected) Modifier.border(2.dp, Color(0xFF000000), CircleShape) else Modifier,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(R.mipmap.module_subject_segmentation_icon_bkys_zdy),
      contentDescription = stringResource(R.string.mss_matting_color_picker_hint),
      modifier = Modifier.matchParentSize(),
    )
    Surface(
      onClick = onClick,
      modifier = Modifier.matchParentSize(),
      color = Color.Transparent,
    ) {}
  }
}

private fun presetToArgb(c: Color): Int {
  val r = (c.red * 255f).roundToInt().coerceIn(0, 255)
  val g = (c.green * 255f).roundToInt().coerceIn(0, 255)
  val b = (c.blue * 255f).roundToInt().coerceIn(0, 255)
  return android.graphics.Color.rgb(r, g, b) or 0xFF000000.toInt()
}

private fun roundToStep(v: Float, step: Float): Float {
  return (v / step).roundToInt() * step
}
