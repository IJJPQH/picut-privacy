package com.ijianji.module_play_video.activity

import android.os.Build
import android.text.TextUtils
import androidx.annotation.IntRange
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.fenghuajueli.libbasecoreui.viewmodel.BaseViewModelActivity
import com.fenghuajueli.module_route.PlayVideoModuleRoute
import com.ijianji.module_play_video.adapter.VideoSelectPositionOneAdapter
import com.ijianji.module_play_video.adapter.VideoSelectPositionThreeAdapter
import com.ijianji.module_play_video.adapter.VideoSelectPositionTwoAdapter
import com.ijianji.module_play_video.data.remote.model.VideoInfoEntity
import com.ijianji.module_play_video.databinding.ActivityVideoListPlayBinding
import com.ijianji.module_play_video.extension.initSelectVideoPositionOneAdapter
import com.ijianji.module_play_video.extension.initSelectVideoPositionThreeAdapter
import com.ijianji.module_play_video.extension.initSelectVideoPositionTwoAdapter
import com.ijianji.module_play_video.model.PlayVideoModel
import com.ijianji.module_play_video.utils.RandomUtils
import com.ijianji.module_play_video.view.VideoPlayerView


/**
 * 传入一个播单进行播放 默认播放第一集
 */
@Route(path = PlayVideoModuleRoute.ACTIVITY_VIDEO_LIST_PLAY)
class VideoListPlayActivity : BaseViewModelActivity<PlayVideoModel, ActivityVideoListPlayBinding>() {

    companion object {
        /**
         *
         * @param pid
         * @param uiStyle 代表了不同风格的播放页面 目前有三个页面，传值 1 2 3
         * @param videoType 代表了视频播单的类型，0是老视频，1是新视频
         * @param playPosition 播放的位置，对应List的Index
         */
        @JvmStatic
        fun start(
            pid: String,
            @IntRange(from = 1, to = 3) uiStyle: Int = 1,
            @IntRange(from = 0, to = 1) videoType: Int = 1,
            @IntRange(from = 0) playPosition: Int = 0
        ) {
            ARouter.getInstance().build(PlayVideoModuleRoute.ACTIVITY_VIDEO_LIST_PLAY)
                .withString("playListId", pid)
                .withInt("style", uiStyle)
                .withInt("videoType", videoType)
                .withInt("playPosition", playPosition)
                .navigation()
        }
    }

    private var videoSelectPositionAdapter: VideoSelectPositionOneAdapter? = null
    private var videoSelectPositionTwoAdapter: VideoSelectPositionTwoAdapter? = null
    private var videoSelectPositionThreeAdapter: VideoSelectPositionThreeAdapter? = null

    private var currentVideoEntity: VideoInfoEntity? = null
    private var videoUrl by mutableStateOf("")
    private var videoTitle by mutableStateOf("")

    /**
     * 播放列表加载的集数
     */
    private val PAGE_SIZE = 500

    /**
     * 当前播放视频所属的播单的id
     */
    @JvmField
    @Autowired(name = "playListId")
    var playListId: String = ""

    /**
     * 当前播放视频列表样式
     */
    @JvmField
    @Autowired(name = "style")
    var style = 1

    /**
     * 当前播放ID是老视频还是新视频,默认是新视频
     */
    @JvmField
    @Autowired(name = "videoType")
    var videoType = 1

    /**
     *
     */
    @JvmField
    @Autowired(name = "playPosition")
    var playPosition = 0


    override fun createViewModel(): PlayVideoModel {
        return PlayVideoModel()
    }

    override fun createViewBinding(): ActivityVideoListPlayBinding {
        return ActivityVideoListPlayBinding.inflate(layoutInflater)
    }

    override fun initView() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            WindowCompat.setDecorFitsSystemWindows(window, true)
        }
        if (!TextUtils.isEmpty(playListId)) {
            initVideoView()
            initAdapter()
            setObserver()
            model.loadVideoList(this, videoType, playListId, PAGE_SIZE)
        } else {
            showToast("必要参数为空！")
            finish()
        }
    }

    private fun setObserver() {
        model.videoUrlData.observe(this) {
            setVideoInfo()
            videoUrl = it
        }
        model.videoListData.observe(this) { listData ->
            if (listData.size > 0) {
                if (playPosition in listData.indices) {
                    currentVideoEntity = listData[playPosition]
                }
                currentVideoEntity?.let { data ->
                    currentVideoEntity = listData.find { data.vid == it.vid }
                }
                if (currentVideoEntity == null) {
                    currentVideoEntity = listData[0]
                }
                val selectPosition = listData.indexOf(currentVideoEntity)

                if (style == 1) {
                    videoSelectPositionAdapter?.selectPosition = selectPosition
                    videoSelectPositionAdapter?.refreshData(listData)
                } else if (style == 2) {
                    videoSelectPositionTwoAdapter?.selectPosition = selectPosition
                    videoSelectPositionTwoAdapter?.refreshData(listData)
                } else if (style == 3) {
                    videoSelectPositionThreeAdapter?.selectPosition = selectPosition
                    videoSelectPositionThreeAdapter?.refreshData(listData)
                }

                binding.rvSelectView.smoothScrollToPosition(selectPosition)
                checkHasCollection()
                updateCount()

                currentVideoEntity?.let {
                    model.getVideoRealUrl(this, videoType, it.vid)
                }
            } else {
                showToast("当前播单列表为空！")
                finish()
            }
        }

    }

    private fun initAdapter() {
        if (style == 1) {
            videoSelectPositionAdapter = binding.rvSelectView.initSelectVideoPositionOneAdapter(
                arrayListOf()
            ) { position, data ->
                //点击事件
                currentVideoEntity = data
                checkHasCollection()
                updateCount()
                model.getVideoRealUrl(this, videoType, data.vid)
            }
        } else if (style == 2) {
            videoSelectPositionTwoAdapter = binding.rvSelectView.initSelectVideoPositionTwoAdapter(
                arrayListOf()
            ) { position, data ->
                //点击事件
                currentVideoEntity = data

                checkHasCollection()
                updateCount()
                model.getVideoRealUrl(this, videoType, data.vid)
            }
        } else if (style == 3) {
            videoSelectPositionThreeAdapter =
                binding.rvSelectView.initSelectVideoPositionThreeAdapter(
                    arrayListOf()
                ) { position, data ->
                    //点击事件
                    currentVideoEntity = data

                    checkHasCollection()
                    updateCount()
                    model.getVideoRealUrl(this, videoType, data.vid)
                }
        }

    }


    private fun updateCount() {
        currentVideoEntity?.let {
            binding.tvSeeCount.text = "${RandomUtils.getSeeCount(it.vid)}人看过"
        }
    }

    private fun checkHasCollection() {

    }

    private fun initVideoView() {
        binding.playerViewContainer.setContent {
            VideoPlayerView(
                title = videoTitle,
                videoUrl = videoUrl,
                onBack = {
                    finish()
                }
            )
        }
    }

    private fun setVideoInfo() {
        currentVideoEntity?.let {
            binding.tvVideoName.text = it.title
            videoTitle = it.title
        }
    }
}