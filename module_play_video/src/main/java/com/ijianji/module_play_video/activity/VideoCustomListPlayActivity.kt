package com.ijianji.module_play_video.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import coil.compose.AsyncImage
import com.ijianji.module_play_video.R
import com.ijianji.module_play_video.data.remote.model.VideoInfoEntity
import com.ijianji.module_play_video.utils.RandomUtils
import com.ijianji.module_play_video.view.VideoPlayerView

class VideoCustomListPlayActivity : FragmentActivity() {
    companion object {
        private const val KEY_POSITION = "POSITION"
        private const val KEY_VIDEO_LIST = "VIDEO_LIST"

        @JvmStatic
        fun start(context: Context, position: Int, videoList: List<VideoInfoEntity>) {
            val starter = Intent(context, VideoCustomListPlayActivity::class.java)
                .putExtra(KEY_POSITION, position)
                .putExtra(KEY_VIDEO_LIST,  ArrayList(videoList))
            context.startActivity(starter)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val position = intent.getIntExtra(KEY_POSITION, 0)
        val videoList = (intent.getSerializableExtra(KEY_VIDEO_LIST) as? ArrayList<VideoInfoEntity> )?: emptyList()
        setContent {
            if (videoList.isEmpty()) {
                return@setContent
            }
            var currentVideo by remember { mutableStateOf(videoList[position]) }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                VideoPlayerView(
                    title = currentVideo.title,
                    videoUrl = currentVideo.url,
                    fullScreen = false,
                    onBack = {
                        finish()
                    }
                )
                Text(modifier = Modifier.padding(16.dp), text = currentVideo.title, fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 16.sp)
                Text(modifier = Modifier.padding(start = 16.dp, top = 20.dp), text = "视频列表", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 18.sp)
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(videoList) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                                    currentVideo = it
                                }, verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = it.img_oss_id, contentDescription = it.title, modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .size(107.dp, 83.dp),
                                error = painterResource(R.mipmap.video_img_slt_1)
                            )
                            Column(modifier = Modifier.padding(start = 16.dp,top = 4.dp,bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(modifier = Modifier.fillMaxWidth(), text = it.title, fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.weight(1f))
                                Row(verticalAlignment = Alignment.CenterVertically,horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Image(painter = painterResource(id = R.mipmap.video_icon_lll), contentDescription = "")
                                    Text(text = "${RandomUtils.getSeeCount("${it.id}")}人看过", color = Color.Black.copy(0.5f), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}