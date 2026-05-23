package com.ijianji.module_play_video.extension

import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ijianji.module_play_video.data.remote.model.VideoInfoEntity
import com.fenghuajueli.libbasecoreui.listener.OnListClickListener
import com.ijianji.module_play_video.adapter.*



fun RecyclerView.initSelectVideoPositionOneAdapter(list: MutableList<VideoInfoEntity>,
                                                   onBaseItemClickListener: OnListClickListener<VideoInfoEntity>): VideoSelectPositionOneAdapter {
    val layoutManager = LinearLayoutManager(this.context)
    this.layoutManager = layoutManager
//    val itemDecoration = CustomItemDecoration(this.context, ConvertUtils.dp2px(10f).toFloat(),
//            ConvertUtils.dp2px(16f).toFloat())
    val videoListAdapter = VideoSelectPositionOneAdapter(this.context, list)
    this.adapter = videoListAdapter
//    this.addItemDecoration(itemDecoration)
    videoListAdapter.onBaseItemClickListener = onBaseItemClickListener
    return videoListAdapter
}

fun RecyclerView.initSelectVideoPositionTwoAdapter(list: MutableList<VideoInfoEntity>,
                                                   onBaseItemClickListener: OnListClickListener<VideoInfoEntity>): VideoSelectPositionTwoAdapter {
    val gridLayoutManager = GridLayoutManager(this.context,2)
    this.layoutManager = gridLayoutManager
//    val itemDecoration = CustomItemDecoration(this.context, ConvertUtils.dp2px(10f).toFloat(),
//            ConvertUtils.dp2px(16f).toFloat())
    val videoListAdapter = VideoSelectPositionTwoAdapter(this.context, list)
    this.adapter = videoListAdapter
//    this.addItemDecoration(itemDecoration)
    videoListAdapter.onBaseItemClickListener = onBaseItemClickListener
    return videoListAdapter
}

fun RecyclerView.initSelectVideoPositionThreeAdapter(list: MutableList<VideoInfoEntity>,
                                                     onBaseItemClickListener: OnListClickListener<VideoInfoEntity>): VideoSelectPositionThreeAdapter {
    val layoutManager = LinearLayoutManager(this.context)
    this.layoutManager = layoutManager
//    val itemDecoration = CustomItemDecoration(this.context, ConvertUtils.dp2px(10f).toFloat(),
//            ConvertUtils.dp2px(16f).toFloat())
    val videoListAdapter = VideoSelectPositionThreeAdapter(this.context, list)
    this.adapter = videoListAdapter
//    this.addItemDecoration(itemDecoration)
    videoListAdapter.onBaseItemClickListener = onBaseItemClickListener
    return videoListAdapter
}