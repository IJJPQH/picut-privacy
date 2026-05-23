package com.ijianji.module_play_video.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ijianji.module_play_video.data.remote.model.VideoInfoEntity
import com.fenghuajueli.libbasecoreui.listener.OnListClickListener
import com.fenghuajueli.libbasecoreui.utils.ImageLoadManager
import com.ijianji.module_play_video.databinding.ItemVideoSelectPositionLayoutOneBinding
import com.ijianji.module_play_video.utils.RandomUtils
import com.ijianji.module_play_video.view.normalizeUrl

/**
 * 视频选集的适配器
 */
class VideoSelectPositionOneAdapter(val context: Context, var videoList: MutableList<VideoInfoEntity>) : RecyclerView.Adapter<VideoSelectPositionOneAdapter.ViewHolder>() {

    var onBaseItemClickListener: OnListClickListener<VideoInfoEntity>? = null

    var selectPosition: Int = -1;

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layoutInflater = LayoutInflater.from(context)
        val binding = ItemVideoSelectPositionLayoutOneBinding.inflate(layoutInflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val entity = videoList[position]
        holder.binding.tvTitle.text = ((position + 1).toString())+"."+entity.title
        holder.binding.tvView.text = "${RandomUtils.getSeeCount(entity.vid)}人看过";
        ImageLoadManager.loadForImageView(holder.binding.ivVideoFace, entity.img_oss_id.normalizeUrl)
        holder.binding.layoutTop.setOnClickListener {
            if (selectPosition == position) {
                return@setOnClickListener
            }
            selectPosition = position
            notifyDataSetChanged()
            onBaseItemClickListener?.itemClick(position, entity)
        }
    }

    override fun getItemCount(): Int {
        return videoList.size
    }


    fun refreshData(videoList: MutableList<VideoInfoEntity>) {
        this.videoList = videoList
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: ItemVideoSelectPositionLayoutOneBinding) : RecyclerView.ViewHolder(binding.root)
}