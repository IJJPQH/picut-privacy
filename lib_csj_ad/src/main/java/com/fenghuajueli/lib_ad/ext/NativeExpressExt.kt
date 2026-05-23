package com.fenghuajueli.lib_ad.ext

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.IntDef
import androidx.annotation.IntRange
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import androidx.viewbinding.ViewBinding
import com.blankj.utilcode.util.LogUtils
import com.blankj.utilcode.util.SizeUtils
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.TTAdDislike
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTNativeExpressAd

/**
 * 信息流广告适配器
 *
 * @param activity
 * @param recyclerView
 * @param intervalItem
 */
class NativeExpressAdapter<T : Any, V : ViewBinding>(
    val isVip: Boolean,
    val isAdOpen: Boolean,
    val activity: Activity,
    val recyclerView: RecyclerView,
    val classes: Class<V>,
    @IntRange(from = 2)
    val intervalItem: Int,
    val adId: String,
    datas: List<T> = emptyList(),
    val onBindView: (holder: RecyclerView.ViewHolder, itemView: V, itemData: T) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    @Volatile
    private var mIsLoading = false
    private val allDatas: MutableList<Any> = mutableListOf()
    private val adList: MutableList<TTNativeExpressAd> = mutableListOf()
    private val userData: MutableList<T> = mutableListOf()
    private val cancelAdIndexList: MutableList<Int> = mutableListOf()
    private var widthDp: Float = 0f
    private var heightDp: Float = 0f

    init {
        if (datas.isNotEmpty()) {
            userData.addAll(datas)
            allDatas.addAll(datas)
        }

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (RecyclerView.SCROLL_STATE_IDLE == newState && !mIsLoading) {
                    val layoutManager = recyclerView.layoutManager
                    var lastCompletePosition = -1
                    if (layoutManager is LinearLayoutManager) {
                        lastCompletePosition = layoutManager.findLastCompletelyVisibleItemPosition()
                    } else if (layoutManager is StaggeredGridLayoutManager) {
                        val lastPos = layoutManager.findLastCompletelyVisibleItemPositions(IntArray(layoutManager.spanCount))
                        var maxVal = Int.MIN_VALUE
                        for (pos in lastPos) {
                            if (pos > maxVal) {
                                maxVal = pos
                            }
                        }
                        lastCompletePosition = maxVal
                    }
                    loaAD()
//                    if (lastCompletePosition == layoutManager!!.getItemCount() - 1) {
//                        loaAD()
//                    }
                }
            }
        })
    }

    private fun loaAD() {
        if (isVip || !isAdOpen || mIsLoading || widthDp == 0f) return
        val adCount = getAdCount()
        var needAdCount = adCount - adList.size - cancelAdIndexList.size
        if (adList.isEmpty() || needAdCount > 0) {
            if (needAdCount > 3) needAdCount = 3
            mIsLoading = true
            LogUtils.d("loaAD: 请求加载的广告数量 $needAdCount   总广告数量:$adCount  广告尺寸:$widthDp,$heightDp")
            activity.loadFlowAdList(adId, widthDp = widthDp, heightDp = heightDp, adCount = needAdCount, nativeExpressAdListener = object : TTAdNative.NativeExpressAdListener {
                override fun onError(code: Int, message: String) {
                    mIsLoading = false
                    LogUtils.d("请求信息流广告失败: $code  $message")
                }

                override fun onNativeExpressAdLoad(ads: List<TTNativeExpressAd>) {
                    if (ads.isNotEmpty()) {
                        ads.bindAdListener()
                        ads.insertAdList()
                    }
                    mIsLoading = false
                    LogUtils.d("请求信息流广告成功: 广告数量 ${ads.size}")
                }
            })
        }
    }

    private fun List<TTNativeExpressAd>.insertAdList() {
        adList.addAll(this@insertAdList)
        resetData()
    }

    private fun resetData() {
        allDatas.clear()
        allDatas.addAll(userData)
        var adListPosition = 0
        var currentIndex = 0
        userData.forEachIndexed { index, data ->
            if ((index + 1) % intervalItem == 0 && !cancelAdIndexList.contains(index)) {
                if (adListPosition < adList.size) {
                    allDatas.add(index, adList[adListPosition])
                    adListPosition++
                    currentIndex = index
                }
            }
        }

        currentIndex += intervalItem
        if (userData.size % intervalItem != 0 && currentIndex < allDatas.size) {
            if (adListPosition < adList.size) {
                allDatas.add(currentIndex, adList[adListPosition])
            }
        }
        notifyDataSetChanged()
    }

    fun refreshDatas(datas: List<T>) {
        if (datas.isNotEmpty()) {
            userData.clear()
            userData.addAll(datas)
            resetData()
            loaAD()
        }
    }

    fun getDatas(): List<T> = userData

    private fun List<TTNativeExpressAd>.bindAdListener() {
        forEach {
            it.setExpressInteractionListener(object : TTNativeExpressAd.AdInteractionListener {
                override fun onAdClicked(view: View, type: Int) = Unit
                override fun onAdShow(view: View, type: Int) = Unit

                override fun onRenderFail(view: View, msg: String, code: Int) = Unit
                override fun onRenderSuccess(view: View, width: Float, height: Float) = Unit

                override fun onAdDismiss() {
                    LogUtils.d("onAdDismiss: 关闭")
                    val index = allDatas.indexOf(it)
                    if (index == -1) {
                        return
                    }
                    cancelAdIndexList.add(index)
                    allDatas.remove(it)
                    adList.remove(it)
                    notifyDataSetChanged()
                }
            })
            it.setDislikeCallback(activity, object : TTAdDislike.DislikeInteractionCallback {
                override fun onShow() = Unit
                override fun onCancel() = Unit
                override fun onSelected(i: Int, s: String, b: Boolean) {
                    LogUtils.d("onAdDismiss: 不喜欢")
                    val index = allDatas.indexOf(it)
                    if (index == -1) {
                        return
                    }
                    cancelAdIndexList.add(index)
                    allDatas.remove(it)
                    adList.remove(it)
                    notifyDataSetChanged()
                }
            })
            it.render()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == ItemType.AD) {
            val adContainer = FrameLayout(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
            AdViewHolder(adContainer)
        } else {
            val viewBind = classes.inflateMethod().invoke(null, LayoutInflater.from(parent.context), parent, false) as V
            ViewBindViewHolder(viewBind)
        }
    }

    private fun <T> Class<T>.inflateMethod() = getMethod("inflate", LayoutInflater::class.java, ViewGroup::class.java, Boolean::class.javaPrimitiveType)


    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            if (position == 0 && adList.isEmpty()) {
                holder.itemView.post {
                    widthDp = SizeUtils.px2dp(holder.itemView.width.toFloat()).toFloat()
                    LogUtils.d("加载广告onBindViewHolder: $position")
                    loaAD()
                }
            }
            val data = allDatas[position]
            if (data is TTNativeExpressAd) {
                with(holder as AdViewHolder) {
                    data.expressAdView?.apply {
                        adContainer.removeAllViews()
                        adContainer.addView(this)
                    }
                }
            } else {
                onBindView(holder, (holder as ViewBindViewHolder<V>).bindView, data as T)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getOriginalPosition(adapterPosition: Int): Int {
        val element = allDatas[adapterPosition]
        if (getItemViewType(adapterPosition) == ItemType.AD) {
            return adList.indexOf(element)
        }
        return userData.indexOf(element)
    }

    private fun getAdCount(): Int {
        //计算当前可以容下广告的数量
        if (userData.isEmpty()) return 0
        return if (userData.size % intervalItem == 0) {
            userData.size / intervalItem
        } else {
            userData.size / intervalItem + 1
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (allDatas[position] is TTNativeExpressAd) ItemType.AD else ItemType.DEFAULT
    }

    override fun getItemCount(): Int {
        return allDatas.size
    }

    class AdViewHolder(val adContainer: FrameLayout) : RecyclerView.ViewHolder(adContainer)
    class ViewBindViewHolder<V : ViewBinding>(val bindView: V) : RecyclerView.ViewHolder(bindView.root)

    @Retention(AnnotationRetention.SOURCE)
    @IntDef(value = [ItemType.DEFAULT, ItemType.AD])
    private annotation class ItemType {
        companion object {
            const val DEFAULT = 1
            const val AD = 2
        }
    }

    private fun Activity.loadFlowAdList(
        adId: String,
        widthDp: Float = 0f,
        heightDp: Float = 0f,
        @IntRange(from = 1, to = 20)
        adCount: Int = 1,
        nativeExpressAdListener: TTAdNative.NativeExpressAdListener,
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
}