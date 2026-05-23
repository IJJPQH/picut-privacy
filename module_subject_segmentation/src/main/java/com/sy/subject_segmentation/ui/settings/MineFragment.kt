package com.sy.subject_segmentation.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sy.subject_segmentation.R

class MineFragment : androidx.fragment.app.Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                SettingsContent(onBackClick = {
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsContent(onBackClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(text = "设置", fontSize = 18.sp, color = Color(0xff333333), fontWeight = FontWeight.Bold)
            },
            navigationIcon = {
                Image(
                    painter = painterResource(R.mipmap.module_subject_segmentation_icon_fh_2),
                    contentDescription = "返回",
                    modifier = Modifier
                        .padding(start = 20.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onBackClick,
                        ),
                )
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color.Transparent
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            listOf(
                Triple(R.drawable.module_subject_segmentation_icon_feedback, "反馈与投诉", {}),
                Triple(R.drawable.module_subject_segmentation_icon_clearcache, "清理缓存", {}),
                Triple(R.drawable.module_subject_segmentation_icon_privacy, "隐私设置", {}),
                Triple(R.drawable.module_subject_segmentation_icon_aboutus, "关于我们", {}),
                Triple(R.drawable.module_subject_segmentation_icon_customer, "联系客服", {}),
            ).forEach { (icon, label, onClick) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .shadow(
                            4.dp,
                            shape = RoundedCornerShape(30.5.dp),
                            spotColor = Color(0x1A95C3DB),
                            ambientColor = Color(0x1A95C3DB)
                        )
                        .background(color = Color.White, shape = RoundedCornerShape(30.5.dp))
                        .padding(horizontal = 23.dp, vertical = 20.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onClick,
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(model = icon, contentDescription = null)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = label,
                        color = Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    AsyncImage(
                        model = R.drawable.module_subject_segmentation_icon_enter,
                        contentDescription = null
                    )
                }
            }
        }
    }
}
