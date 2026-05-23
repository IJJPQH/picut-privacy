package com.fenghuajueli.lib_ad.ext

import android.app.Activity
import android.view.View
import androidx.annotation.IntRange
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.blankj.utilcode.util.LogUtils
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdDislike
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTNativeExpressAd


fun Activity.loadFlowAdList(
    adId: String,
    widthDp: Float = 0f,
    heightDp: Float = 0f,
    @IntRange(from = 1, to = 20)
    adCount: Int = 1,
    nativeExpressAdListener: TTAdNative.NativeExpressAdListener
) {
    if (!TTAdSdk.isInitSuccess()) {
        nativeExpressAdListener.onError(-1, "SDK未初始化")
        return
    }

    if (adId.isEmpty()) {
        nativeExpressAdListener.onError(-1, "模板信息流ID为空")
        return
    }

    val adSlot = AdSlot.Builder()
        .setCodeId(adId) //广告位id
        .setAdCount(adCount) //请求广告数量为1到3条
        .setSupportDeepLink(true)
        .setExpressViewAcceptedSize(widthDp, heightDp) //期望模板广告view的size,单位dp
        .setIsAutoPlay(false)
        .build()

    TTAdSdk.getAdManager().createAdNative(this).loadNativeExpressAd(adSlot, nativeExpressAdListener)
}

fun List<TTNativeExpressAd>.bindAdListener(activity: Activity, onAdDismiss: (TTNativeExpressAd) -> Unit) {
    forEach {
        it.setExpressInteractionListener(object : TTNativeExpressAd.AdInteractionListener {
            override fun onAdClicked(view: View, type: Int) = Unit
            override fun onAdShow(view: View, type: Int) = Unit

            override fun onRenderFail(view: View, msg: String, code: Int) = Unit
            override fun onRenderSuccess(view: View, width: Float, height: Float) = Unit

            override fun onAdDismiss() {
                LogUtils.d("onAdDismiss: 关闭")
                onAdDismiss(it)
            }
        })
        it.setDislikeCallback(activity, object : TTAdDislike.DislikeInteractionCallback {
            override fun onShow() = Unit
            override fun onCancel() = Unit
            override fun onSelected(i: Int, s: String, b: Boolean) {
                LogUtils.d("onAdDismiss: 不喜欢")
                onAdDismiss(it)
            }
        })
        it.render()
    }
}


internal fun Activity.loaAD(
    isVip: Boolean,
    isAdOpen: Boolean,
    adId: String,
    loading: Boolean,
    itemSize: DpSize,
    columnIntervalItem: Int,
    rowIntervalItem: Int,
    dataSize: Int,
    adList: List<TTNativeExpressAd>,
    cancelAdIndexList: List<Int>,
    loadRowAd: Boolean,
    columnAdEnabled: Boolean,
    loadingStart: () -> Unit,
    loadingFinish: () -> Unit,
    onAdDismiss: (TTNativeExpressAd) -> Unit,
    onAdRequest: (List<TTNativeExpressAd>) -> Unit
) {
    if (isVip || !isAdOpen || loading || itemSize.width == 0.dp || adId.isEmpty()) return
    val adCount = getAdCount(dataSize, columnIntervalItem, rowIntervalItem, loadRowAd, columnAdEnabled)
    var needAdCount = adCount - adList.size - cancelAdIndexList.size
    if (needAdCount > 3) needAdCount = 3
    LogUtils.d("loaAD: 请求加载的广告数量 $needAdCount  横屏广告：$loadRowAd  总广告数量:$adCount  广告尺寸:$itemSize")
    if (adList.isEmpty() || needAdCount > 0) {
        loadingStart()
        loadFlowAdList(adId, widthDp = itemSize.width.value, heightDp = itemSize.height.value, adCount = needAdCount, nativeExpressAdListener = object : TTAdNative.NativeExpressAdListener {
            override fun onError(code: Int, message: String) {
                loadingFinish()
                LogUtils.d("请求信息流广告失败: $code  $message")
            }

            override fun onNativeExpressAdLoad(ads: List<TTNativeExpressAd>) {
                if (ads.isNotEmpty()) {
                    ads.bindAdListener(this@loaAD, onAdDismiss)
                    onAdRequest(ads)
                }
                loadingFinish()
                LogUtils.d("请求信息流广告成功: 广告数量 ${ads.size}")
            }
        })
    }
}

@Synchronized
internal fun <T : Any> notifyDatas(
    allDatas: List<Any>,
    userData: List<T>,
    columnIntervalItem: Int,
    columnCancelAdIndexList: List<Int>,
    columnAdList: List<TTNativeExpressAd>,
    rowIntervalItem: Int,
    rowCancelAdIndexList: List<Int>,
    rowAdList: List<TTNativeExpressAd>,
    checkCanShowAd: ((index: String) -> Boolean),
    onRowAdIndexList: (List<Int>) -> Unit
): MutableList<Any> {
    val datas = notifyColumnDatas(allDatas, userData, columnIntervalItem, columnCancelAdIndexList, columnAdList, checkCanShowAd)
    return notifyRowDatas(datas, userData, columnAdList.isNotEmpty(), rowIntervalItem, rowCancelAdIndexList, rowAdList, checkCanShowAd, onRowAdIndexList)
}

private fun <T : Any> notifyColumnDatas(
    allDatas: List<Any>,
    userData: List<T>,
    columnIntervalItem: Int,
    columnCancelAdIndexList: List<Int>,
    columnAdList: List<TTNativeExpressAd>,
    checkCanShowAd: ((index: String) -> Boolean),
): MutableList<Any> {
    val newDatas = allDatas.toMutableList().apply {
        clear()
        addAll(userData)
    }

    if (columnAdList.isNotEmpty()) {
        var adListPosition = 0
        var currentIndex = 0
        userData.forEachIndexed { index, data ->
            if ((index + 1) % columnIntervalItem == 0 && adListPosition < columnAdList.size) {
                val contains = columnCancelAdIndexList.contains(index)
                if (!contains && index < newDatas.size) {
                    //用户点x关闭后到时间间隔重新展示
                    newDatas.add(index, columnAdList[adListPosition])
                    adListPosition++
                    currentIndex = index
                }
            }
        }

        currentIndex += columnIntervalItem
        if (userData.size % columnIntervalItem != 0 && currentIndex < allDatas.size && adListPosition < columnAdList.size) {
            val contains = columnCancelAdIndexList.contains(currentIndex)
            val data = columnAdList[adListPosition]
            if (!contains && currentIndex < newDatas.size) {
                newDatas.add(currentIndex, data)
            }
        }
    }
    return newDatas
}

private fun <T : Any> notifyRowDatas(
    allDatas: List<Any>,
    userData: List<T>,
    columnAdEnabled: Boolean,
    rowIntervalItem: Int,
    rowCancelAdIndexList: List<Int>,
    rowAdList: List<TTNativeExpressAd>,
    checkCanShowAd: ((index: String) -> Boolean),
    onRowAdIndexList: (List<Int>) -> Unit
): MutableList<Any> {
    val newDatas = allDatas.toMutableList().apply {
        if (!columnAdEnabled) {
            clear()
            addAll(userData)
        }
    }

    val rowAdIndexList = mutableListOf<Int>()
    if (rowAdList.isNotEmpty()) {

        var adListPosition = 0
        var currentIndex = rowIntervalItem
        for (index in (rowIntervalItem - 1) until allDatas.size step rowIntervalItem) {
            val contains = rowCancelAdIndexList.contains(index)
            if (adListPosition < rowAdList.size) {
                val data = rowAdList[adListPosition]
                if (!contains && index < newDatas.size) {
                    newDatas.add(index, data)
                    rowAdIndexList.add(index)
                    adListPosition++
                    currentIndex = index
                }
            }
        }

        currentIndex += rowIntervalItem
        if (currentIndex < newDatas.size && adListPosition < rowAdList.size) {
            val contains = rowCancelAdIndexList.contains(currentIndex)
            val data = rowAdList[adListPosition]
            if (!contains && currentIndex < newDatas.size) {
                newDatas.add(currentIndex, data)
                rowAdIndexList.add(currentIndex)
            }
        }

        LogUtils.d("notifyRowDatas: userData:${userData.size},allDatas:${allDatas.size},newDatas:${newDatas.size},columnAdEnabled:$columnAdEnabled,rowAdIndexList:$rowAdIndexList")
    }
    onRowAdIndexList(rowAdIndexList)
    return newDatas
}

private fun getAdCount(dataSize: Int, columnIntervalItem: Int, rowIntervalItem: Int, rowAd: Boolean, columnAdEnabled: Boolean): Int {
    val computeAdCount = computeAdCount(dataSize, columnIntervalItem)
    return if (rowAd) {
        computeAdCount(if (columnAdEnabled) dataSize + computeAdCount else dataSize, rowIntervalItem)
    } else computeAdCount
}


private fun computeAdCount(dataSize: Int, intervalItem: Int): Int {
    return if (dataSize % intervalItem == 0) {
        dataSize / intervalItem
    } else {
        dataSize / intervalItem + 1
    }
}