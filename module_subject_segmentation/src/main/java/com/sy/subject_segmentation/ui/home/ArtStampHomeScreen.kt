package com.sy.subject_segmentation.ui.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fenghuajueli.libbasecoreui.utils.BannerAdView
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.ui.MssFavoritesUnreadBadge

/** 工作台首页（设计稿「工作台」）；双大按钮选图/拍照进入抠图工作台。 */
@Composable
fun ArtStampHomeScreen(
  state: ArtStampHomeUiState,
  onEvent: (ArtStampHomeUiEvent) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MssHomeTokens.BackgroundColor)
  ) {
    HomeBackground()

    Column(
      modifier =
        Modifier
          .fillMaxSize()
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(
              PaddingValues(
                top = MssHomeTokens.ScreenPaddingTop,
                bottom = MssHomeTokens.ScreenPaddingBottom,
                start = MssHomeTokens.ScreenPaddingHorizontal,
                end = MssHomeTokens.ScreenPaddingHorizontal,
              )
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        HomeTopBar(
          favoritesUnreadCount = state.favoritesUnreadCount,
          onSettings = { onEvent(ArtStampHomeUiEvent.OpenSettings) },
          onFavorites = { onEvent(ArtStampHomeUiEvent.OpenFavorites) },
        )
        HomeShowcase(modifier = Modifier.padding(top = MssHomeTokens.ShowcaseTopSpacing))
        HomeQuickActions(
          modifier = Modifier.padding(top = MssHomeTokens.ActionRowTopSpacing),
          onTakePhoto = { onEvent(ArtStampHomeUiEvent.TakePhoto) },
          onUploadImage = { onEvent(ArtStampHomeUiEvent.PickImageThenOpenWorkbenchGeneralAtTab(0)) },
        )
      }

      BannerAdView(tag = "ArtStampHomeScreen")
    }
  }
}

@Composable
private fun HomeBackground() {
  Image(
    painter = painterResource(id = R.mipmap.module_subject_segmentation_bg_home),
    contentDescription = null,
    modifier = Modifier.fillMaxSize(),
    contentScale = ContentScale.FillBounds,
  )
}

@Composable
private fun HomeTopBar(
  favoritesUnreadCount: Int,
  onSettings: () -> Unit,
  onFavorites: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    HomeIconButton(
      iconRes = R.mipmap.module_subject_segmentation_icon_sz,
      contentDescriptionRes = R.string.mss_home_a11y_settings,
      onClick = onSettings,
    )

    Image(
      painter = painterResource(id = R.mipmap.module_subject_segmentation_title_home),
      contentDescription = stringResource(id = R.string.mss_home_a11y_brand_logo),
      modifier = Modifier.wrapContentSize(),
      contentScale = ContentScale.Fit,
    )

    Box(contentAlignment = Alignment.TopEnd) {
      HomeIconButton(
        iconRes = R.mipmap.module_subject_segmentation_icon_sc,
        contentDescriptionRes = R.string.mss_home_a11y_projects,
        onClick = onFavorites,
      )
      MssFavoritesUnreadBadge(
        count = favoritesUnreadCount,
        modifier = Modifier.offset(x = (-2).dp, y = 2.dp),
      )
    }
  }
}

/** 顶部栏图标：最小触控 48dp；mipmap 显示尺寸由资源 intrinsic 决定，不写死 dp。 */
@Composable
private fun HomeIconButton(
  @DrawableRes iconRes: Int,
  @StringRes contentDescriptionRes: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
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
      contentDescription = stringResource(id = contentDescriptionRes),
      modifier = Modifier.wrapContentSize(),
      contentScale = ContentScale.Fit,
    )
  }
}

@Composable
private fun HomeShowcase(modifier: Modifier = Modifier) {
  Image(
    painter = painterResource(id = R.mipmap.module_subject_segmentation_zs_home),
    contentDescription = stringResource(id = R.string.mss_home_a11y_showcase),
    modifier = modifier
      .fillMaxWidth()
      .wrapContentHeight(),
    contentScale = ContentScale.FillWidth,
  )
}

@Composable
private fun HomeQuickActions(
  onTakePhoto: () -> Unit,
  onUploadImage: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    HomeQuickActionImage(
      iconRes = R.mipmap.module_subject_segmentation_btn_pz,
      contentDescriptionRes = R.string.mss_home_a11y_take_photo,
      modifier = Modifier
        .weight(1f)
        .padding(end = MssHomeTokens.ActionGapHalf),
      onClick = onTakePhoto,
    )
    HomeQuickActionImage(
      iconRes = R.mipmap.module_subject_segmentation_btn_sctp,
      contentDescriptionRes = R.string.mss_home_a11y_upload_image,
      modifier = Modifier
        .weight(1f)
        .padding(start = MssHomeTokens.ActionGapHalf),
      onClick = onUploadImage,
    )
  }
}

@Composable
private fun HomeQuickActionImage(
  @DrawableRes iconRes: Int,
  @StringRes contentDescriptionRes: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Image(
    painter = painterResource(id = iconRes),
    contentDescription = stringResource(id = contentDescriptionRes),
    modifier = modifier.clickable(
      interactionSource = remember { MutableInteractionSource() },
      indication = null,
      role = Role.Button,
      onClick = onClick,
    ),
    contentScale = ContentScale.FillWidth,
  )
}

@Preview(showBackground = true, name = "ArtStamp home v3")
@Composable
private fun ArtStampHomeScreenPreview() {
  ArtStampHomeScreen(
    state = ArtStampHomeUiState(favoritesUnreadCount = 3),
    onEvent = {},
  )
}
