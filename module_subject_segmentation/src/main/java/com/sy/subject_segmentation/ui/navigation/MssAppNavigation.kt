package com.sy.subject_segmentation.ui.navigation

import androidx.compose.runtime.Composable

@Composable
internal fun MssAppNavigation(
  route: MssAppRoute,
  home: @Composable () -> Unit,
  workbenchGeneral: @Composable () -> Unit,
  settings: @Composable () -> Unit,
  camera: @Composable () -> Unit,
  editor: @Composable () -> Unit,
  favorites: @Composable () -> Unit,
  collage: @Composable () -> Unit,
  mosaic: @Composable () -> Unit,
  nineGrid: @Composable () -> Unit,
  crop: @Composable () -> Unit,
) {
  when (route) {
    MssAppRoute.Home -> home()
    MssAppRoute.WorkbenchGeneral -> workbenchGeneral()
    MssAppRoute.Settings -> settings()
    MssAppRoute.Camera -> camera()
    MssAppRoute.Editor -> editor()
    MssAppRoute.Favorites -> favorites()
    MssAppRoute.Collage -> collage()
    MssAppRoute.Mosaic -> mosaic()
    MssAppRoute.NineGrid -> nineGrid()
    MssAppRoute.Crop -> crop()
  }
}
