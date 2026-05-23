package com.sy.subject_segmentation.ui.ninegrid

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.ui.common.MssPlaceholderScreen

@Composable
fun MssNineGridScreen(onBack: () -> Unit) {
  MssPlaceholderScreen(
    title = stringResource(id = R.string.mss_home_tool_ninegrid),
    onBack = onBack,
  )
}

@Preview(showBackground = true, name = "ArtStamp nine grid")
@Composable
private fun MssNineGridScreenPreview() {
  MssNineGridScreen(onBack = {})
}
