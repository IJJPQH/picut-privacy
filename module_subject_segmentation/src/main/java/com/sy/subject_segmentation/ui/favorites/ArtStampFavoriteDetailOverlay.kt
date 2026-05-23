package com.sy.subject_segmentation.ui.favorites

import android.widget.Toast
import com.sy.subject_segmentation.util.MssTopToast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size
import com.sy.subject_segmentation.R
import com.sy.subject_segmentation.data.MssFavoriteItem
import com.sy.subject_segmentation.viewmodel.MssFavoriteDetailSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ArtStampFavoriteDetailOverlay(
  session: MssFavoriteDetailSession,
  onClose: () -> Unit,
  onDelete: (itemId: Long, currentPageIndex: Int, onToast: (String) -> Unit) -> Unit,
  onExport: (itemId: Long, onToast: (String) -> Unit) -> Unit,
) {
  val context = LocalContext.current
  BackHandler { onClose() }

  if (session.items.isEmpty()) {
    LaunchedEffect(Unit) {
      onClose()
    }
    return
  }

  val dateFmt = remember {
    SimpleDateFormat("yyyy年  M月  d日", Locale.CHINA)
  }

  Box(
    Modifier
      .fillMaxSize()
      .background(colorResource(R.color.mss_favorite_detail_bg))
  ) {
    key(session.items.map { it.id } to session.initialPage) {
      val count = session.items.size
      val start = session.initialPage.coerceIn(0, count - 1)
      val pagerState = rememberPagerState(
        initialPage = start,
        pageCount = { count },
      )

      Column(Modifier.fillMaxSize()) {
        Text(
          text = stringResource(
            R.string.mss_favorite_detail_count_fmt,
            pagerState.currentPage + 1,
            count,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(vertical = 12.dp),
          textAlign = TextAlign.Center,
          color = colorResource(R.color.mss_favorite_detail_on_dark),
          fontSize = 16.sp,
          fontWeight = FontWeight.Medium,
        )
        HorizontalPager(
          state = pagerState,
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        ) { page ->
          val item = session.items[page]
          FavouriteDetailPageImage(item = item)
        }
        val settled = session.items.getOrNull(pagerState.currentPage)
        if (settled != null) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = stringResource(
                R.string.mss_favorite_detail_mould_fmt,
                mssMouldDisplayName(settled.mould)
              ),
              color = colorResource(R.color.mss_favorite_detail_muted),
              fontSize = 14.sp,
            )
            Text(
              text = dateFmt.format(Date(settled.createdAtMillis)),
              color = colorResource(R.color.mss_favorite_detail_muted),
              fontSize = 14.sp,
            )
          }
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          val cur = session.items.getOrNull(pagerState.currentPage)
          Surface(
            onClick = {
              if (cur != null) {
                onDelete(cur.id, pagerState.currentPage) { msg ->
                  MssTopToast.show(context, msg, Toast.LENGTH_SHORT)
                }
              }
            },
            modifier = Modifier
              .weight(1f)
              .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            color = colorResource(R.color.mss_favorite_detail_pill),
          ) {
            Text(
              text = stringResource(R.string.mss_favorite_detail_delete),
              modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp),
              textAlign = TextAlign.Center,
              color = colorResource(R.color.mss_favorite_detail_delete),
              fontSize = 16.sp,
            )
          }
          Surface(
            onClick = {
              if (cur != null) {
                onExport(cur.id) { msg ->
                  MssTopToast.show(context, msg, Toast.LENGTH_SHORT)
                }
              }
            },
            modifier = Modifier
              .weight(1f)
              .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            color = colorResource(R.color.mss_favorite_detail_pill),
          ) {
            Text(
              text = stringResource(R.string.mss_favorite_detail_export),
              modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp),
              textAlign = TextAlign.Center,
              color = colorResource(R.color.mss_favorite_detail_on_dark),
              fontSize = 16.sp,
            )
          }
        }
        Spacer(Modifier.size(4.dp))
      }
    }
  }
}

@Composable
private fun FavouriteDetailPageImage(item: MssFavoriteItem) {
  val context = LocalContext.current
  val clip = mssClipShapeForMould(item.mould)
  val scroll = rememberScrollState()
  BoxWithConstraints(Modifier.fillMaxSize()) {
    val minH = maxHeight
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .verticalScroll(scroll),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = minH),
        contentAlignment = Alignment.Center,
      ) {
        AsyncImage(
          model =
            ImageRequest.Builder(context)
              .data(item.file)
              .size(Size.ORIGINAL)
              .crossfade(120)
              .build(),
          contentDescription = null,
          contentScale = ContentScale.FillWidth,
          modifier =
            Modifier
              .fillMaxWidth()
              .wrapContentHeight()
              .padding(horizontal = 8.dp, vertical = 6.dp)
              .clip(clip),
        )
      }
    }
  }
}
