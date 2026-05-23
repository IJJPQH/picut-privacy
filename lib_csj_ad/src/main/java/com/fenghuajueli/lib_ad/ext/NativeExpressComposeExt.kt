package com.fenghuajueli.lib_ad.ext

import android.app.Activity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.IntRange
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.blankj.utilcode.util.LogUtils
import com.bytedance.sdk.openadsdk.TTNativeExpressAd

@Composable
fun <T : Any> CsjAdLazyVerticalGrid(
    modifier: Modifier = Modifier,
    columns: GridCells,
    userData: State<List<T>>,
    isVip: Boolean,
    isAdOpen: Boolean,
    checkCanShowAd: ((index: String) -> Boolean) = { true },
    @IntRange(from = 2)
    columnIntervalItem: Int = 6,
    columnAdId: String = "",
    columnItemSizeState: State<DpSize>? = null,
    columnAdViewModifier: Modifier = Modifier,
    @IntRange(from = 3)
    rowIntervalItem: Int = 7,
    rowAdId: String = "",
    rowItemSizeState: State<DpSize>? = null,
    rowAdViewModifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical = if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    flingBehavior: FlingBehavior = ScrollableDefaults.flingBehavior(),
    userScrollEnabled: Boolean = true,
    key: ((index: Int, item: Any) -> Any)? = null,
    itemSpan: (LazyGridItemSpanScope.(index: Int, item: Any) -> GridItemSpan)? = null,
    footerContent: (LazyGridScope.() -> Unit)? = null,
    headerContent: (LazyGridScope.() -> Unit)? = null,
    emptyContent: (() -> Unit)? = null,
    itemContent: @Composable LazyGridItemScope.(index: Int, item: T) -> Unit,
) {

    var columnAdLoading by remember { mutableStateOf(false) }
    var rowAdLoading by remember { mutableStateOf(false) }
    var allDatas by remember { mutableStateOf<List<Any>>(userData.value) }

    val columnItemSize = remember { derivedStateOf { columnItemSizeState?.value ?: DpSize(0.dp, 0.dp) } }
    var columnAdList by remember { mutableStateOf<List<TTNativeExpressAd>>(emptyList()) }
    var columnCancelAdIndexList by remember { mutableStateOf<List<Int>>(emptyList()) }

    val rowItemSize = remember { derivedStateOf { rowItemSizeState?.value ?: DpSize(0.dp, 0.dp) } }
    var rowAdList by remember { mutableStateOf<List<TTNativeExpressAd>>(emptyList()) }
    var rowCancelAdIndexList by remember { mutableStateOf<List<Int>>(emptyList()) }
    var rowAdIndexList by remember { mutableStateOf<List<Int>>(emptyList()) }

    val activity = LocalContext.current as Activity

    if (userData.value.isEmpty()) {
        emptyContent?.invoke()
        return
    }

    LaunchedEffect(key1 = userData.value) {
        if (allDatas.isEmpty() || (userData.value.isNotEmpty() && userData.value[0] != allDatas[0])) {
            columnAdLoading = false
            columnCancelAdIndexList = emptyList()
            rowAdLoading = false
            rowCancelAdIndexList = emptyList()
            allDatas = notifyDatas(allDatas, userData.value, columnIntervalItem, columnCancelAdIndexList, columnAdList, rowIntervalItem, rowCancelAdIndexList, rowAdList, checkCanShowAd,
                onRowAdIndexList = {
                    rowAdIndexList = it
                })
        }
    }
    LaunchedEffect(state, userData.value, columnItemSize.value, rowItemSize.value) {
        snapshotFlow { state.firstVisibleItemIndex }
            .collect {
                LogUtils.d(
                    "loaAD: 请求广告列表 开始 ${userData.value.size} \n" +
                            "columnLoading:$columnAdLoading  " +
                            "columnAdId:$columnAdId  " +
                            "columnItemSize:${columnItemSize.value} \n" +
                            "rowLoading:$rowAdLoading  " +
                            "rowAdId:$rowAdId  " +
                            "rowItemSize:${rowItemSize.value}  " +
                            "滚动中：${state.firstVisibleItemScrollOffset == 0}"
                )

                activity.loaAD(
                    isVip,
                    isAdOpen,
                    columnAdId,
                    columnAdLoading,
                    columnItemSize.value,
                    columnIntervalItem,
                    rowIntervalItem,
                    userData.value.size,
                    columnAdList,
                    columnCancelAdIndexList,
                    false,
                    columnAdList.isNotEmpty(),
                    loadingStart = {
                        columnAdLoading = columnAdId.isNotEmpty()
                    },
                    loadingFinish = {
                        columnAdLoading = false
                    },
                    onAdDismiss = {
                        val index = allDatas.indexOf(it)
                        if (index >= 0) {
                            columnCancelAdIndexList = columnCancelAdIndexList.toMutableList().apply { add(index) }
                            columnAdList = columnAdList.toMutableList().apply { remove(it) }
                            allDatas = notifyDatas(allDatas, userData.value, columnIntervalItem, columnCancelAdIndexList, columnAdList, rowIntervalItem, rowCancelAdIndexList, rowAdList, checkCanShowAd,
                                onRowAdIndexList = {
                                    rowAdIndexList = it
                                })
                        }
                    },
                    onAdRequest = {
                        columnAdList = columnAdList.toMutableList().apply { addAll(it) }
                        allDatas = notifyDatas(allDatas, userData.value, columnIntervalItem, columnCancelAdIndexList, columnAdList, rowIntervalItem, rowCancelAdIndexList, rowAdList, checkCanShowAd,
                            onRowAdIndexList = {
                                rowAdIndexList = it
                            })
                    })

                activity.loaAD(
                    isVip,
                    isAdOpen,
                    rowAdId,
                    rowAdLoading,
                    rowItemSize.value,
                    columnIntervalItem,
                    rowIntervalItem,
                    userData.value.size,
                    rowAdList,
                    rowCancelAdIndexList,
                    true,
                    columnAdList.isNotEmpty(),
                    loadingStart = {
                        rowAdLoading = rowAdId.isNotEmpty()
                    },
                    loadingFinish = {
                        rowAdLoading = false
                    },
                    onAdDismiss = {
                        val index = allDatas.indexOf(it)
                        if (index >= 0) {
                            rowCancelAdIndexList = rowCancelAdIndexList.toMutableList().apply { add(index) }
                            rowAdList = rowAdList.toMutableList().apply { remove(it) }
                            allDatas = notifyDatas(allDatas, userData.value, columnIntervalItem, columnCancelAdIndexList, columnAdList, rowIntervalItem, rowCancelAdIndexList, rowAdList, checkCanShowAd,
                                onRowAdIndexList = {
                                    rowAdIndexList = it
                                })
                        }
                    },
                    onAdRequest = {
                        rowAdList = rowAdList.toMutableList().apply { addAll(it) }
                        allDatas = notifyDatas(allDatas, userData.value, columnIntervalItem, columnCancelAdIndexList, columnAdList, rowIntervalItem, rowCancelAdIndexList, rowAdList, checkCanShowAd,
                            onRowAdIndexList = {
                                rowAdIndexList = it
                            })
                    })
            }
    }

    LazyVerticalGrid(columns, modifier, state, contentPadding, reverseLayout, verticalArrangement, horizontalArrangement, flingBehavior, userScrollEnabled) {
        headerContent?.invoke(this)
        itemsIndexed(allDatas, key = key, span = { index, item ->
            if (item is TTNativeExpressAd && rowAdIndexList.contains(index)) {
                GridItemSpan(maxLineSpan)
            } else {
                if (null != itemSpan) {
                    itemSpan(index, item)
                } else GridItemSpan(maxLineSpan)
            }
        }) { index, itemData ->
            if (itemData is TTNativeExpressAd) {
                AndroidView(modifier = if (rowAdIndexList.contains(index)) rowAdViewModifier else columnAdViewModifier, factory = {
                    FrameLayout(it).apply {
                        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    }
                }, update = {
                    itemData.expressAdView?.apply {
                        val currentParent = parent as? ViewGroup
                        currentParent?.removeView(this)
                        it.addView(this)
                    }
                })
            } else {
                itemContent(index, itemData as T)
            }
        }
        footerContent?.invoke(this)
    }
}


internal inline fun <T : Any> LazyGridScope.itemsIndexed(
    items: List<T>,
    noinline key: ((index: Int, item: T) -> Any)? = null,
    noinline span: (LazyGridItemSpanScope.(index: Int, item: T) -> GridItemSpan)? = null,
    crossinline contentType: (index: Int, item: T) -> Any? = { _, _ -> null },
    crossinline itemContent: @Composable LazyGridItemScope.(index: Int, item: T) -> Unit
) = items(
    count = items.size,
    key = if (key != null) { index: Int -> key(index, items[index]) } else null,
    span = if (span != null) {
        { span(it, items[it]) }
    } else null,
    contentType = { index -> contentType(index, items[index]) }
) {
    itemContent(it, items[it])
}






