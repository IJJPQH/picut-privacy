package com.fenghuajueli.module_user.mine

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.alibaba.android.arouter.launcher.ARouter
import com.blankj.utilcode.util.ToastUtils
import com.fenghuajueli.libbasecoreui.baseswitch.PublicFunction
import com.fenghuajueli.libbasecoreui.constants.EventBusConstants
import com.fenghuajueli.libbasecoreui.data.entity.eventbus.EventEntity
import com.fenghuajueli.libbasecoreui.dialog.CommonTipsDialog
import com.fenghuajueli.libbasecoreui.feedback.ReportFeedbackActivity
import com.fenghuajueli.libbasecoreui.user.UserInfoUtils
import com.fenghuajueli.libbasecoreui.utils.JumpActivityUtils
import com.fenghuajueli.libbasecoreui.utils.MmkvUtils
import com.fenghuajueli.libbasecoreui.widget.CustomProgressDialog
import com.fenghuajueli.module_route.PermissionCenterModuleRoute
import com.fenghuajueli.module_route.UserModuleRoute
import com.fenghuajueli.module_user.R
import com.fenghuajueli.module_user.model.RequestInfoModel
import com.fenghuajueli.module_user.network.result.TemplateResult
import com.fenghuajueli.module_user.ui.helpcenter.HelpCenterActivity
import com.fenghuajueli.module_user.ui.helpcenter.ProblemGuidanceActivity
import com.fenghuajueli.module_user.ui.theme.ModuleDevTheme
import com.sy.module_permission_center_hmy.ThirdManifestActivity
import com.sy.module_permission_center_hmy.collectlist.PersonInfoCollectionListActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * @Author: sz_ijj
 * @Date: 2024-01-08 9:32
 **/
class ComposeMineFragment : BaseMineFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                MineWidget(
                    viewModel = viewModel,
                    toComment = ::toComment,
                    toUserFeedBack = ::toUserFeedBack,
                    toClearCache = ::toClearCache,
                    toAboutUs = ::toAboutUs,
                    toContactServer = ::toContactServer,
                    toAllAgreement = ::toAllAgreement,
                    toReportFeedBack = ::toReportFeedBack,
                    toInfoCollectList = ::toInfoCollectList,
                    toThirdSdkList = ::toThirdSdkList,
                    toUserInfoContainer = ::toUserInfoContainer,
                    toVipContainer = ::toVipContainer
                )
            }
        }
    }
}

@Preview
@Composable
fun MineScreen(viewModel: UserMineViewModel = viewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val loadingDialog = remember { CustomProgressDialog(context) }
    val commonTipsDialog = remember { CommonTipsDialog(context, "你确定要清除缓存吗？") }

    LifecycleStartEffect(Unit) {
        scope.launch {
            viewModel.isLoading
                .flowWithLifecycle(lifecycle, Lifecycle.State.CREATED)
                .collectLatest {
                    if (it) {
                        loadingDialog.dismiss()
                        ToastUtils.showShort("清理成功")
                    }
                }
        }

        onStopOrDispose { }
    }

    LifecycleResumeEffect(Unit) {
        viewModel.refreshInfo()
        onPauseOrDispose { }
    }

    EventBusListener(EventEntity::class.java) { eventBusEntity ->
        if (eventBusEntity.code == EventBusConstants.REGISTER_SUCCESS) {
            viewModel.refreshInfo()
        }
        if (eventBusEntity.code == EventBusConstants.LOGIN_SUCCESS) {
            viewModel.refreshInfo()
        }
        if (eventBusEntity.code == EventBusConstants.LOGIN_OUT) {
            viewModel.refreshInfo()
        }
        if (eventBusEntity.code == EventBusConstants.DELETE_USER) {
            viewModel.refreshInfo()
        }
        if (eventBusEntity.code == EventBusConstants.UPDATE_USER_INFO) {
            viewModel.refreshInfo()
        }
    }

    fun toUserInfoContainer() {
        if (UserInfoUtils.getInstance().isLogin || !MmkvUtils.get(RequestInfoModel.LOGIN_OUT, false)) {
            ARouter.getInstance().build(UserModuleRoute.USER_INFO_ACTIVITY).navigation()
        } else {
            ARouter.getInstance().build(UserModuleRoute.USER_LOGIN).navigation()
        }
    }

    fun toVipContainer() {
        ARouter.getInstance().build(UserModuleRoute.USER_OPEN_VIP_ACTIVITY).navigation()
    }

    fun toComment() {
        PublicFunction.goComment(context)
    }

    fun toUserFeedBack() {
        viewModel.saveDot()
        HelpCenterActivity.start(context)
    }

    fun showLoadingDialog() {
        loadingDialog.apply {
            setCancelable(false)
            if (!loadingDialog.isShowing) {
                loadingDialog.show()
            }
        }
    }

    fun toClearCache() {
        commonTipsDialog.apply {
            setCancelListener {
                commonTipsDialog.dismiss()
            }
            setConfirmListener {
                commonTipsDialog.dismiss()
                showLoadingDialog()
                viewModel.fakeLoading()
            }
            if (!commonTipsDialog.isShowing) {
                commonTipsDialog.show()
            }
        }
    }

    fun toAboutUs() {
        JumpActivityUtils.goAboutUsActivity(context)
    }

    fun toContactServer() {
        ProblemGuidanceActivity.start(context)
    }

    fun toAllAgreement() {
        ARouter.getInstance().build(PermissionCenterModuleRoute.PRIVACY_SETTING_ACTIVITY).navigation()
    }

    fun toReportFeedBack() {
        JumpActivityUtils.goNormalActivity(context, ReportFeedbackActivity::class.java)
    }

    fun toInfoCollectList() {
        PersonInfoCollectionListActivity.start(context)
    }

    fun toThirdSdkList() {
        ThirdManifestActivity.start(context)
    }

    MineWidget(
        viewModel = viewModel,
        toComment = ::toComment,
        toUserFeedBack = ::toUserFeedBack,
        toClearCache = ::toClearCache,
        toAboutUs = ::toAboutUs,
        toContactServer = ::toContactServer,
        toAllAgreement = ::toAllAgreement,
        toReportFeedBack = ::toReportFeedBack,
        toInfoCollectList = ::toInfoCollectList,
        toThirdSdkList = ::toThirdSdkList,
        toUserInfoContainer = ::toUserInfoContainer,
        toVipContainer = ::toVipContainer
    )
}

@Composable
private fun MineWidget(
    viewModel: UserMineViewModel,
    toComment: () -> Unit,
    toUserFeedBack: () -> Unit,
    toClearCache: () -> Unit,
    toAboutUs: () -> Unit,
    toContactServer: () -> Unit,
    toAllAgreement: () -> Unit,
    toReportFeedBack: () -> Unit,
    toInfoCollectList: () -> Unit,
    toThirdSdkList: () -> Unit,
    toUserInfoContainer: () -> Unit,
    toVipContainer: () -> Unit
) {
    val uiState by viewModel.userUiState.collectAsStateWithLifecycle()
    val templateResult: TemplateResult by viewModel.templateResult.collectAsState(initial = TemplateResult.Default())
    val mineFeatures = remember {
        listOf(
            MineFeature(title = "给个好评", onClick = toComment),
            MineFeature(title = "反馈与投诉", onClick = toUserFeedBack),
            MineFeature(title = "清理缓存", onClick = toClearCache),
            MineFeature(title = "关于我们", onClick = toAboutUs),
            MineFeature(title = "联系客服", onClick = toContactServer),
            MineFeature(title = "隐私设置", onClick = toAllAgreement),
            MineFeature(title = "举报反馈", onClick = toReportFeedBack),
            MineFeature(title = "个人信息收集清单", onClick = toInfoCollectList),
            MineFeature(title = "第三方共享清单", onClick = toThirdSdkList),
        )
    }

    ModuleDevTheme {
        Surface(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                if (uiState.payStatus) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp, bottom = 20.dp)
                            .clickable(
                                interactionSource = remember {
                                    MutableInteractionSource()
                                },
                                indication = null,
                                onClick = toUserInfoContainer
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = if (uiState.isLocalHead)
                                R.mipmap.icon_default_avatar
                            else
                                uiState.headIcon,
                            contentDescription = null
                        )
                        Text(text = if (uiState.isLogin) viewModel.getUserName() else "登录/注册")
                    }

                    AsyncImage(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember {
                                    MutableInteractionSource()
                                },
                                indication = null,
                                onClick = toVipContainer
                            ),
                        model = when (templateResult) {
                            is TemplateResult.Success -> {
                                if (uiState.isVip)
                                    (templateResult as TemplateResult.Success).data.images.user_pic_member_opened
                                else
                                    (templateResult as TemplateResult.Success).data.images.user_pic_member_notopened
                            }

                            else -> {
                                if (uiState.isVip)
                                    R.mipmap.user_mine_membershipcard_02
                                else
                                    R.mipmap.user_mine_membershipcard_01
                            }
                        },
                        contentDescription = null
                    )

                } else {
                    Spacer(modifier = Modifier.height(200.dp))
                }

                for (mineFeature in mineFeatures) {
                    if (mineFeature.title == "意见反馈") {
                        MineFeatureWidget(mineFeature, uiState.mDot)
                    } else {
                        MineFeatureWidget(mineFeature)
                    }
                }

                if (uiState.icp.isNotBlank()) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth(),
                        text = uiState.icp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun MineFeatureWidget(mine: MineFeature, mDot: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .clickable(
                interactionSource = remember {
                    MutableInteractionSource()
                },
                indication = null,
                onClick = mine.onClick
            )
    ) {
        AsyncImage(model = mine.icon, contentDescription = null)
        Text(text = mine.title)
        if (mDot) {
            Spacer(
                modifier = Modifier
                    .size(4.dp)
                    .background(Color.Red, shape = RoundedCornerShape(50))
            )
        }
    }
}

private data class MineFeature(
    val icon: Int = R.mipmap.user_icon_feedback,
    val title: String = "",
    val onClick: () -> Unit = { },
)

@Composable
private fun <T> EventBusListener(clazz: Class<T>, onEvent: (T) -> Unit) {
    DisposableEffect(clazz) {
        val subscriber = object {
            @Subscribe(threadMode = ThreadMode.MAIN)
            fun onEventReceived(event: Any) {
                if (clazz.isInstance(event)) {
                    @Suppress("UNCHECKED_CAST")
                    onEvent(event as T)
                }
            }
        }
        EventBus.getDefault().register(subscriber)
        onDispose {
            EventBus.getDefault().unregister(subscriber)
        }
    }
}