package com.sy.subject_segmentation.ui.favorites

import android.widget.Toast
import androidx.activity.compose.BackHandler
import com.sy.subject_segmentation.util.MssTopToast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.data.MssFavoriteItem
import com.sy.subject_segmentation.viewmodel.MssFavoritesViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers

/** 收藏网格缩略图解码并发上限，避免首屏同时解太多大图拖满 CPU */
private val mssFavoriteGridDecodeDispatcher = Dispatchers.IO.limitedParallelism(4)

/**
 * 仅用于手势里做 localToWindow，勿用 mutableStateOf 保存 LayoutCoordinates：
 * onGloballyPositioned 在布局/滚动中会频繁回调，写入 State 会导致整页（含 Grid）无谓重组。
 */
private class MssRootLayoutCoordsHolder {
  var coords: LayoutCoordinates? = null
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ArtStampFavoritesScreen(
  onBack: () -> Unit,
) {
  val viewModel: MssFavoritesViewModel = viewModel()
  val ui by viewModel.state.collectAsStateWithLifecycle()
  val detail by viewModel.detail.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val thumbDecodePx = rememberFavoriteGridThumbDecodePx()
  val itemWindowBounds = remember { mutableStateMapOf<Long, Rect>() }
  val rootCoordsHolder = remember { MssRootLayoutCoordsHolder() }

  LaunchedEffect(ui.selectionMode) {
    if (!ui.selectionMode) {
      itemWindowBounds.clear()
    }
  }

  BackHandler(enabled = ui.selectionMode && detail == null) {
    viewModel.exitSelectionMode()
  }

  Box(
    Modifier
      .fillMaxSize()
  ) {
    Image(
      painter = painterResource(id = R.mipmap.module_subject_segmentation_bg_home),
      contentDescription = null,
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.FillBounds,
    )
    Column(Modifier.fillMaxSize()) {
      FavoritesTopBar(
        title = stringResource(R.string.mss_favorites_title),
        selectionMode = ui.selectionMode,
        onLeadingIconClick = {
          when {
            detail != null -> viewModel.closeDetail()
            ui.selectionMode -> viewModel.exitSelectionMode()
            else -> onBack()
          }
        },
        allSelected =
          ui.selection.size == ui.flatOrder.size && ui.flatOrder.isNotEmpty(),
        onToggleSelectAll = { viewModel.toggleSelectAll() },
        onEdit = { viewModel.enterSelectionMode() },
        onCloseSelection = { viewModel.exitSelectionMode() },
      )
      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .onGloballyPositioned { rootCoordsHolder.coords = it }
          .then(
            if (ui.selectionMode) {
              Modifier.pointerInput(ui.selectionMode) {
                detectDragGestures { change, _ ->
                  val w =
                    rootCoordsHolder.coords?.localToWindow(change.position)
                      ?: return@detectDragGestures
                  val hit = itemWindowBounds.mapNotNull { (id, r) ->
                    if (r.contains(w)) id else null
                  }
                  if (hit.isNotEmpty()) {
                    viewModel.addToSelection(hit.toSet())
                  }
                }
              }
            } else {
              Modifier
            }
          )
      ) {
        if (!ui.initialLoading) {
          if (ui.sections.isEmpty()) {
            Text(
              text = stringResource(R.string.mss_favorites_empty),
              modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
              color = colorResource(R.color.mss_favorites_muted),
              textAlign = TextAlign.Center,
            )
          } else {
            LazyVerticalGrid(
              columns = GridCells.Fixed(3),
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top),
            ) {
              for (section in ui.sections) {
                val headerKey = "hdr_${section.items.first().id}"
                items(
                  count = 1,
                  key = { headerKey },
                  span = { GridItemSpan(maxLineSpan) },
                  contentType = { "section_hdr" },
                ) {
                  Text(
                    text = section.label,
                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorResource(R.color.mss_favorites_muted),
                  )
                }
                items(
                  items = section.items,
                  key = { it.id },
                  contentType = { "fav_cell" },
                ) { item ->
                  Box(
                    Modifier
                      .fillMaxWidth()
                      .then(
                        if (ui.selectionMode) {
                          Modifier.onGloballyPositioned { coords ->
                            itemWindowBounds[item.id] = coords.boundsInWindow()
                          }
                        } else {
                          Modifier
                        },
                      )
                  ) {
                    DisposableEffect(item.id) {
                      onDispose { itemWindowBounds.remove(item.id) }
                    }
                    FavoritesItemCell(
                      item = item,
                      thumbDecodePx = thumbDecodePx,
                      selected = item.id in ui.selection,
                      showCheckbox = ui.selectionMode,
                      onClick = {
                        if (ui.selectionMode) {
                          viewModel.toggleSelect(item.id)
                        } else {
                          viewModel.openDetail(item.id)
                        }
                      },
                      onLongClick = {
                        if (!ui.selectionMode) {
                          viewModel.enterSelectionWith(item.id)
                        } else {
                          viewModel.addToSelection(setOf(item.id))
                        }
                      },
                    )
                  }
                }
              }
            }
          }
        }
    if (ui.initialLoading) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          CircularProgressIndicator(
            modifier = Modifier.size(40.dp),
            color = colorResource(R.color.mss_favorites_link),
            trackColor = colorResource(R.color.mss_favorites_bar),
          )
          Text(
            text = stringResource(R.string.mss_favorites_loading),
            color = colorResource(R.color.mss_favorites_muted),
            fontSize = 15.sp,
          )
        }
      }
        }
        if (ui.initialLoading) {
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(40.dp),
                color = colorResource(R.color.mss_favorites_link),
                trackColor = colorResource(R.color.mss_favorites_bar),
              )
              Text(
                text = stringResource(R.string.mss_favorites_loading),
                color = colorResource(R.color.mss_favorites_muted),
                fontSize = 15.sp,
              )
            }
          }
        }
      }
      if (ui.selectionMode) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(152.dp, 50.dp)
              .shadow(elevation = 1.dp, shape = RoundedCornerShape(12.dp), spotColor = Color(0x80FFFFFF), ambientColor = Color(0x80FFFFFF))
              .background(Color.Black, RoundedCornerShape(12.dp))
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
              ) {
                viewModel.deleteSelected { msg -> MssTopToast.show(context, msg, Toast.LENGTH_SHORT) }
              },
            contentAlignment = Alignment.Center
          ) {
            Text(
              stringResource(R.string.mss_favorites_delete_fmt, ui.selection.size),
              color = Color.White,
              fontSize = 16.sp
            )
          }
          Box(
            modifier = Modifier
              .size(152.dp, 50.dp)
              .shadow(elevation = 1.dp, shape = RoundedCornerShape(12.dp), spotColor = Color(0x80FFFFFF), ambientColor = Color(0x80FFFFFF))
              .background(Color.Black, RoundedCornerShape(12.dp))
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
              ) {
                viewModel.exportSelected { msg -> MssTopToast.show(context, msg, Toast.LENGTH_SHORT) }
              },
            contentAlignment = Alignment.Center
          ) {
            Text(
              stringResource(R.string.mss_favorites_export_fmt, ui.selection.size),
              color = Color.White,
              fontSize = 16.sp
            )
          }
        }
      }
    }
    detail?.let { d ->
      ArtStampFavoriteDetailOverlay(
        session = d,
        onClose = { viewModel.closeDetail() },
        onDelete = { id, page, toast ->
          viewModel.deleteInDetail(id, page) { msg -> toast(msg) }
        },
        onExport = { id, toast ->
          viewModel.exportInDetail(id) { msg -> toast(msg) }
        },
      )
    }
  }
}

@Composable
private fun FavoritesTopBar(
  title: String,
  selectionMode: Boolean,
  onLeadingIconClick: () -> Unit,
  allSelected: Boolean,
  onToggleSelectAll: () -> Unit,
  onEdit: () -> Unit,
  onCloseSelection: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .statusBarsPadding()
      .padding(horizontal = 2.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(onClick = onLeadingIconClick) {
      Image(
        painter = painterResource(R.mipmap.module_subject_segmentation_icon_fh_2),
        contentDescription = stringResource(R.string.mss_favorites_back)
      )
    }
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.Start,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (selectionMode) {
        TextButton(onClick = onToggleSelectAll) {
          Text(
            if (allSelected) {
              stringResource(R.string.mss_favorites_deselect_all)
            } else {
              stringResource(R.string.mss_favorites_select_all)
            },
            color = colorResource(R.color.mss_favorites_on_surface),
            fontSize = 14.sp,
            maxLines = 1,
          )
        }
      }
    }
    Text(
      text = title,
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 4.dp),
      textAlign = TextAlign.Center,
      fontSize = 18.sp,
      fontWeight = FontWeight.SemiBold,
      color = colorResource(R.color.mss_favorites_on_surface),
    )
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.End,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (selectionMode) {
        TextButton(onClick = onCloseSelection) {
          Text(
            text = stringResource(R.string.mss_favorites_cancel),
            color = colorResource(R.color.mss_favorites_link),
            fontSize = 16.sp,
          )
        }
      } else {
        TextButton(onClick = onEdit) {
          Text(
            text = stringResource(R.string.mss_favorites_edit),
            color = colorResource(R.color.mss_favorites_link),
            fontSize = 16.sp,
          )
        }
      }
    }
  }
}

@Composable
private fun rememberFavoriteGridThumbDecodePx(): Int {
  val res = LocalContext.current.resources
  val widthDp = res.configuration.screenWidthDp
  val density = res.displayMetrics.density
  return remember(widthDp, density) {
    // 与 LazyVerticalGrid：左右 12dp padding、三列间距 8+8
    val cellDp = (widthDp - 40) / 3f
    val px = (cellDp * density * 2f).roundToInt()
    px.coerceIn(160, 720)
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoritesItemCell(
  item: MssFavoriteItem,
  thumbDecodePx: Int,
  selected: Boolean,
  showCheckbox: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val context = LocalContext.current
  val request =
    remember(item.id, item.file.absolutePath, thumbDecodePx) {
      ImageRequest.Builder(context)
        .data(item.file)
        .size(Size(thumbDecodePx, thumbDecodePx))
        .decoderDispatcher(mssFavoriteGridDecodeDispatcher)
        .crossfade(false)
        .build()
    }
  val canvasBg = colorResource(R.color.mss_editor_canvas_bg)
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .aspectRatio(1f)
        .clip(RoundedCornerShape(8.dp))
        .combinedClickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onClick,
          onLongClick = onLongClick,
        )
  ) {
    AsyncImage(
      model = request,
      contentDescription = null,
      contentScale = ContentScale.Fit,
      placeholder = androidx.compose.ui.graphics.painter.ColorPainter(canvasBg),
      modifier =
        Modifier
          .fillMaxSize()
          .padding(4.dp),
    )
    if (showCheckbox) {
      val fill = if (selected) {
        colorResource(R.color.mss_favorites_fab)
      } else {
        colorResource(R.color.mss_favorites_bg)
      }
      Box(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(4.dp)
          .size(22.dp)
          .background(fill, CircleShape)
          .border(1.5.dp, colorResource(R.color.mss_favorites_muted), CircleShape),
        contentAlignment = Alignment.Center
      ) {
        if (selected) {
          Text("✓", color = colorResource(R.color.mss_favorites_badge_on), fontSize = 12.sp)
        }
      }
    }
  }
}