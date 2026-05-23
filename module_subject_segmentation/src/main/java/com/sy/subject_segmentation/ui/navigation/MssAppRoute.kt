package com.sy.subject_segmentation.ui.navigation

internal enum class MssAppRoute {
  Home,
  /** 工作台-通用功能（与首页工作台为不同界面，底栏 Tab 0〜4） */
  WorkbenchGeneral,
  /** 设置（模型精度等） */
  Settings,
  /** 自定义全屏拍照界面（CameraX 预览，非系统相机） */
  Camera,
  Editor,
  /** 我的收藏（filesDir 中的抠图） */
  Favorites,
  Collage,
  Mosaic,
  NineGrid,
  Crop,
}
