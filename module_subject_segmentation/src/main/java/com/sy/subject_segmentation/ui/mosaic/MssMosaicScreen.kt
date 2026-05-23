package com.sy.subject_segmentation.ui.mosaic

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.ui.common.MssPlaceholderScreen

@Composable
fun MssMosaicScreen(onBack: () -> Unit) {
  MssPlaceholderScreen(
    title = stringResource(id = R.string.mss_home_tool_mosaic),
    onBack = onBack,
  )
}

@Preview(showBackground = true, name = "ArtStamp mosaic")
@Composable
private fun MssMosaicScreenPreview() {
  MssMosaicScreen(onBack = {})
}
