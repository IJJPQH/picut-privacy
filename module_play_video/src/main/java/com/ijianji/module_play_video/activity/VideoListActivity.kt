package com.ijianji.module_play_video.activity

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Bundle
import android.view.Window
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.blankj.utilcode.util.LogUtils
import com.blankj.utilcode.util.ToastUtils
import com.fenghuajueli.libbasecoreui.listener.BaseCallBackListener
import com.ijianji.module_play_video.R
import com.ijianji.module_play_video.data.remote.model.VideoCategoryEntity
import com.ijianji.module_play_video.data.remote.videoapi.VideoPlayList

class VideoListActivity : FragmentActivity() {
    companion object {
        private const val KEY_CATEGORY_ID = "category_id"
        private const val KEY_TITLE = "title"

        @JvmStatic
        fun start(context: Context, title: String, categoryId: String) {
            val starter = Intent(context, VideoListActivity::class.java)
                .putExtra(KEY_CATEGORY_ID, categoryId)
                .putExtra(KEY_TITLE, title)
            context.startActivity(starter)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StatusBarColor(color = Color.White)
            VideoListPage(intent?.getStringExtra(KEY_TITLE) ?: "", intent?.getStringExtra(KEY_CATEGORY_ID) ?: "", ::finish)
        }
    }
}

@Preview
@Composable
private fun VideoListPagePreview() {
    VideoListPage("播单分类列表", "2")
}

@Composable
fun VideoListPage(title: String, categoryId: String, onBack: () -> Unit = {}) {
    val dataList = remember { mutableStateListOf<VideoCategoryEntity>() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val showLoading = remember { mutableStateOf(false) }
    val inputCategoryId = remember { mutableStateOf(categoryId) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_CREATE) {
                loadCategoryVideos(lifecycleOwner, inputCategoryId.value, showLoading, dataList)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (showLoading.value) {
        LoadingDialog("加载中...")
    }
    Scaffold(
        containerColor = Color.White,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth(), contentAlignment = Alignment.CenterStart
            ) {
                Image(modifier = Modifier
                    .clickable { onBack() }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                    painter = painterResource(id = R.drawable.video_icon_back),
                    colorFilter = ColorFilter.tint(Color.Black),
                    contentDescription = "")
                Text(modifier = Modifier.align(Alignment.Center), text = title, color = Color.Black, fontSize = 18.sp)
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
        ) {
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                maxLines = 1,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    loadCategoryVideos(lifecycleOwner, inputCategoryId.value, showLoading, dataList)
                    keyboardController?.hide()
                    focusManager.clearFocus()
                }),
                value = inputCategoryId.value,
                onValueChange = { str ->
                    inputCategoryId.value = str
                },
                placeholder = {
                    Text("请输入分类ID")
                },
                suffix = {
                    Text(modifier = Modifier.clickable {
                        loadCategoryVideos(lifecycleOwner, inputCategoryId.value, showLoading, dataList)
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    }, text = "搜索")
                }
            )
            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(dataList) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .clickable {
                                VideoListPlayActivity.start(pid = it.pid)
                            }, verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = it.img,
                            modifier = Modifier
                                .size(120.dp, 80.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentDescription = "",
                            contentScale = ContentScale.Crop,
                            placeholder = ColorPainter(Color.Gray.copy(0.2f)),
                            error = ColorPainter(Color.Gray.copy(0.2f))
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 16.dp)
                        ) {
                            Text(text = it.title, color = Color.Black, fontSize = 14.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(text = it.create_time, color = Color.Black, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun loadCategoryVideos(
    lifecycleOwner: LifecycleOwner,
    categoryId: String,
    showLoading: MutableState<Boolean>,
    dataList: SnapshotStateList<VideoCategoryEntity>
) {
    VideoPlayList.getVideoCategoryList(lifecycleOwner, categoryId, object : BaseCallBackListener<List<VideoCategoryEntity>> {
        override fun onSuccess(data: List<VideoCategoryEntity>?) {
            showLoading.value = false
            if (!data.isNullOrEmpty()) {
                dataList.clear()
                dataList.addAll(data)
            } else {
                LogUtils.e("onFailed: 获取播单分类列表失败")
                ToastUtils.showShort("加载失败")
            }
        }

        override fun onFailed(error: String?) {
            showLoading.value = false
            LogUtils.e("onFailed: 获取播单分类列表失败  $error")
            ToastUtils.showShort("加载失败")
        }

        override fun onHandlerStart() {
            showLoading.value = true
        }
    })
}

@Composable
internal fun StatusBarColor(color: Color = Color.Transparent, darkIcon: Boolean = true, fitsSystemWindows: Boolean = true) {
    findWindow()?.apply {
        statusBarColor = color.toArgb()
        WindowCompat.setDecorFitsSystemWindows(this, fitsSystemWindows)
        WindowCompat.getInsetsController(this, LocalView.current).isAppearanceLightStatusBars = darkIcon
    }
}

@Composable
private fun findWindow(): Window? =
    (LocalView.current.parent as? DialogWindowProvider)?.window
        ?: LocalView.current.context.findWindow()

private tailrec fun Context.findWindow(): Window? =
    when (this) {
        is Activity -> window
        is ContextWrapper -> baseContext.findWindow()
        else -> null
    }

@Composable
internal fun LoadingDialog(
    content: String,
    modifier: Modifier = Modifier
        .width(150.dp)
        .background(Color.White, RoundedCornerShape(12.dp)),
    dimAmount: Float = 0.5f,
    properties: DialogProperties = DialogProperties(
        dismissOnBackPress = false,
        dismissOnClickOutside = false,
        usePlatformDefaultWidth = false
    ),
    onDismissRequest: () -> Unit = {},
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        val parent = LocalView.current.parent
        if (parent is DialogWindowProvider) {
            parent.window.setDimAmount(dimAmount)
        }
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(27.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                color = Color(0XFF3E60A2),
                strokeWidth = 4.dp,
                trackColor = Color(0XFFEDEDED),
                strokeCap = StrokeCap.Round
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(text = content, color = Color(0XFF333333), fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
