package com.sy.subject_segmentation.ui.crop

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.ui.common.MssPlaceholderScreen

@Composable
fun MssCropScreen(onBack: () -> Unit) {
  MssPlaceholderScreen(
    title = stringResource(id = R.string.mss_home_tool_crop),
    onBack = onBack,
  )
}

@Preview(showBackground = true, name = "ArtStamp crop")
@Composable
private fun MssCropScreenPreview() {
  MssCropScreen(onBack = {})
}
