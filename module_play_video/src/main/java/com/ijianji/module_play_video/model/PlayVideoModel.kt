package com.ijianji.module_play_video.model

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import com.ijianji.module_play_video.data.remote.model.VideoInfoEntity
import com.ijianji.module_play_video.data.remote.model.VideoResponseListEntity
import com.fenghuajueli.libbasecoreui.listener.BaseCallBackListener
import com.ijianji.module_play_video.data.remote.videoapi.VideoPlayList
import com.fenghuajueli.libbasecoreui.viewmodel.BaseViewModel
import com.ijianji.module_play_video.utils.RandomUtils
import kotlinx.coroutines.*

class PlayVideoModel : BaseViewModel(), CoroutineScope by CoroutineScope(SupervisorJob() + Dispatchers.IO) {

    /**
     * 视频列表数据观察者
     */
    val videoListData = MutableLiveData<MutableList<VideoInfoEntity>>()

    /**
     * 视频url的观察者
     */
    val videoUrlData = MutableLiveData<String>()

    /**
     * 获取视频播单列表
     */
    /**
     * @param owner
     * @param pid
     * @param tag 区分属于那一次请求的
     */
    fun loadVideoList(owner: LifecycleOwner,videoType:Int, pid: String, pageSize: Int) {
        VideoPlayList.getVideoList(owner,videoType, pid, pageSize, object : BaseCallBackListener<VideoResponseListEntity> {
            override fun onSuccess(data: VideoResponseListEntity?) {
                hideLoading()
                data?.search_lists?.let {
                    RandomUtils.createRandom(it)
                    videoListData.postValue(it)
                }
            }

            override fun onFailed(error: String?) {
                showToast(error)
                hideLoading()
            }

            override fun onHandlerStart() {
                showLoading("视频获取中...")
            }
        })
    }

    fun getVideoRealUrl(owner: LifecycleOwner,videoType:Int, vid: String) {
        VideoPlayList.getRealVideoPath(owner,videoType, vid, object : BaseCallBackListener<String> {
            override fun onSuccess(data: String?) {
                hideLoading()
                data?.let {
                    videoUrlData.postValue(it)
                }
            }

            override fun onFailed(error: String?) {
                hideLoading()
                showToast(error)
                finishActivity()
            }

            override fun onHandlerStart() {
                showLoading()
            }
        })
    }

}