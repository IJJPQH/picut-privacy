package com.sy.subject_segmentation.ui.collage

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.ui.common.MssPlaceholderScreen

@Composable
fun MssCollageScreen(onBack: () -> Unit) {
  MssPlaceholderScreen(
    title = stringResource(id = R.string.mss_home_tool_collage),
    onBack = onBack,
  )
}

@Preview(showBackground = true, name = "ArtStamp collage")
@Composable
private fun MssCollageScreenPreview() {
  MssCollageScreen(onBack = {})
}
