package com.sy.lib_activity_embedding

import android.annotation.SuppressLint
import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import androidx.window.WindowSdkExtensions
import androidx.window.embedding.ActivityEmbeddingController
import androidx.window.embedding.ActivityFilter
import androidx.window.embedding.ActivityRule
import androidx.window.embedding.DividerAttributes
import androidx.window.embedding.DividerAttributes.DragRange
import androidx.window.embedding.EmbeddingAspectRatio
import androidx.window.embedding.EmbeddingConfiguration
import androidx.window.embedding.EmbeddingConfiguration.DimAreaBehavior
import androidx.window.embedding.RuleController
import androidx.window.embedding.SplitAttributes
import androidx.window.embedding.SplitPairFilter
import androidx.window.embedding.SplitPairRule
import androidx.window.embedding.SplitPlaceholderRule
import androidx.window.embedding.SplitRule

/**
 * api 'androidx.window:window:1.3.0'
 */
object SplitManager {
    @JvmStatic
    fun splitAllWithoutADActivity(
        application: Application,
        mainActivity: String,
        extraRules: List<Any /* SplitPairRule | SplitPlaceholderRule | ActivityRule */>? = null
    ) {
        val context = application.applicationContext
        val activities = findAllActivities(context)
        if (activities.isEmpty()) {
            AppLogger.e("SplitManager", "No activities found in manifest")
            return
        }

        val launcherActivity = findLauncherActivity(context)
        val adActivities = activities.plus(launcherActivity).filterNotNull().filter {
            it.startsWith("com.qq.e")
                    || it.startsWith("com.anythink")
                    || it.startsWith("com.kwad")
                    || it.startsWith("com.bytedance")
                    || it.startsWith("com.byted.live.lite")
                    || it.startsWith("com.baidu")
                    || it == launcherActivity
        }

        val plus = activities.filterNot { activity ->
            adActivities.any { it == activity }
        }.map { activity ->
            SplitActivitiesInfo(mainActivity, activity)
        }

        if (plus.isEmpty()) {
            AppLogger.e("SplitManager", "No secondary activities found")
            return
        }

        val splitAttributes = createSplitAttributes(context)
        val splitPairActivityRule = createSplitPairActivityRule(context, plus, splitAttributes)
        val expandActivityRule = createExpandActivityRule(context, adActivities)

        val ruleController = RuleController.getInstance(context)
        ruleController.addRule(splitPairActivityRule)
        ruleController.addRule(expandActivityRule)

        extraRules?.forEach { rule ->
            when (rule) {
                is SplitPairRule -> ruleController.addRule(rule)
                is SplitPlaceholderRule -> ruleController.addRule(rule)
                is ActivityRule -> ruleController.addRule(rule)
                else -> AppLogger.w("SplitManager", "Unknown rule type: ${rule.javaClass.name}")
            }
        }

        AppLogger.d("SplitManager", "SplitPairActivityRule ==> $splitPairActivityRule")
        AppLogger.d("SplitManager", "expandActivityRule ==> $expandActivityRule")
        if (!extraRules.isNullOrEmpty()) {
            AppLogger.d("SplitManager", "Added ${extraRules.size} extra rules")
        }
    }

    @JvmStatic
    fun splitWithCustomRule(
        application: Application,
        mainActivity: String,
        splitInfoList: List<SplitActivitiesInfo>,
        needDefaultRule: Boolean = true,
        extraRules: List<Any /* SplitPairRule | SplitPlaceholderRule | ActivityRule */>? = null
    ) {
        val context = application.applicationContext
        val activities = findAllActivities(context)
        if (activities.isEmpty()) {
            AppLogger.e("SplitManager", "No activities found in manifest")
            return
        }

        val plus = if (needDefaultRule) splitInfoList.plus(defaultSplitInfoList(mainActivity)) else splitInfoList
        if (plus.isEmpty()) {
            AppLogger.e("SplitManager", "No secondary activities found")
            return
        }

        val splitAttributes = createSplitAttributes(context)
        val splitPairActivityRule = createSplitPairActivityRule(context, plus, splitAttributes)

        val activityNamesFromSplitInfo = plus.flatMap { splitInfo ->
            listOf(splitInfo.primaryActivityName, splitInfo.secondaryActivityName)
        }.distinct()
        val expandActivities = activities.filterNot { activityNamesFromSplitInfo.contains(it) }
        val expandActivityRule = createExpandActivityRule(context, expandActivities)

        val ruleController = RuleController.getInstance(context)
        ruleController.addRule(splitPairActivityRule)
        ruleController.addRule(expandActivityRule)

        extraRules?.forEach { rule ->
            when (rule) {
                is SplitPairRule -> ruleController.addRule(rule)
                is SplitPlaceholderRule -> ruleController.addRule(rule)
                is ActivityRule -> ruleController.addRule(rule)
                else -> AppLogger.w("SplitManager", "Unknown rule type: ${rule.javaClass.name}")
            }
        }

        AppLogger.d("SplitManager", "SplitPairActivityRule \n$splitPairActivityRule")
        AppLogger.d("SplitManager", "expandActivityRule \n$expandActivityRule")
        if (!extraRules.isNullOrEmpty()) {
            AppLogger.d("SplitManager", "Added ${extraRules.size} extra rules")
        }
    }

    @JvmStatic
    fun addRules(
        application: Application,
        rules: List<Any /* SplitPairRule | SplitPlaceholderRule | ActivityRule */>
    ) {
        val context = application.applicationContext
        val ruleController = RuleController.getInstance(context)
        rules.forEach { rule ->
            when (rule) {
                is SplitPairRule -> ruleController.addRule(rule)
                is SplitPlaceholderRule -> ruleController.addRule(rule)
                is ActivityRule -> ruleController.addRule(rule)
                else -> AppLogger.w("SplitManager", "Unknown rule type: ${rule.javaClass.name}")
            }
        }
        AppLogger.d("SplitManager", "Added ${rules.size} rules")
    }

    private fun findLauncherActivity(context: Context): String? = try {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setPackage(context.packageName)
        }
        context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.name
    } catch (e: Exception) {
        AppLogger.e("SplitManager", "Failed to resolve launcher activity: ${e.message}")
        null
    }

    private fun findAllActivities(context: Context): List<String> = try {
        context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_ACTIVITIES).activities?.mapNotNull { it.name } ?: emptyList()
    } catch (e: Exception) {
        AppLogger.e("SplitManager", "Failed to get activities: ${e.message}")
        emptyList()
    }

    @SuppressLint("RequiresWindowSdk")
    fun createSplitAttributes(
        context: Context,
        ratio: Float = 0.5f,
        dividerWidthDp: Int = 1,
        dividerColor: Int = Color.BLACK,
        dividerDragRange: DragRange = DragRange.DRAG_RANGE_SYSTEM_DEFAULT,
        mDimAreaBehavior: DimAreaBehavior = DimAreaBehavior.ON_TASK
    ): SplitAttributes {
        val splitAttributesBuilder = SplitAttributes.Builder()
            .setSplitType(SplitAttributes.SplitType.ratio(ratio))
            .setLayoutDirection(SplitAttributes.LayoutDirection.LEFT_TO_RIGHT)

        if (WindowSdkExtensions.getInstance().extensionVersion >= 6) {
            splitAttributesBuilder.setDividerAttributes(
                DividerAttributes.DraggableDividerAttributes.Builder()
                    .setWidthDp(dividerWidthDp)
                    .setColor(dividerColor)
                    .setDragRange(dividerDragRange)
                    .build()
            )
        }

        if (WindowSdkExtensions.getInstance().extensionVersion >= 5) {
            ActivityEmbeddingController.getInstance(context).setEmbeddingConfiguration(
                EmbeddingConfiguration.Builder()
                    .setDimAreaBehavior(mDimAreaBehavior)
                    .build()
            )
        }
        return splitAttributesBuilder.build()
    }

    fun createSplitPairActivityRule(
        context: Context,
        splitPairActivities: List<SplitActivitiesInfo>,
        splitAttributes: SplitAttributes,
        clearTopActivity: Boolean = false,
        minWidthDp: Int = SplitRule.SPLIT_MIN_DIMENSION_DP_DEFAULT,
        minHeightDp: Int = SplitRule.SPLIT_MIN_DIMENSION_DP_DEFAULT,
        minSmallestWidthDp: Int = SplitRule.SPLIT_MIN_DIMENSION_DP_DEFAULT,
        maxAspectRatioInPortrait: EmbeddingAspectRatio = SplitRule.SPLIT_MAX_ASPECT_RATIO_PORTRAIT_DEFAULT,
        maxAspectRatioInLandscape: EmbeddingAspectRatio = SplitRule.SPLIT_MAX_ASPECT_RATIO_LANDSCAPE_DEFAULT,
        finishPrimaryWithSecondary: SplitRule.FinishBehavior = SplitRule.FinishBehavior.NEVER,
        finishSecondaryWithPrimary: SplitRule.FinishBehavior = SplitRule.FinishBehavior.ALWAYS,
        tag: String? = null
    ): SplitPairRule {
        val filters = splitPairActivities.map { splitInfo ->
            SplitPairFilter(
                ComponentName(context, splitInfo.primaryActivityName),
                ComponentName(context, splitInfo.secondaryActivityName),
                null
            )
        }.toSet()
        AppLogger.d("SplitManager", "Created SplitPairActivityRule with ${filters.size} filters")
        return SplitPairRule.Builder(filters)
            .setDefaultSplitAttributes(splitAttributes)
            .setFinishPrimaryWithSecondary(finishPrimaryWithSecondary)
            .setFinishSecondaryWithPrimary(finishSecondaryWithPrimary)
            .setClearTop(clearTopActivity)
            .setMinWidthDp(minWidthDp)
            .setMinHeightDp(minHeightDp)
            .setMinSmallestWidthDp(minSmallestWidthDp)
            .setMaxAspectRatioInLandscape(maxAspectRatioInLandscape)
            .setMaxAspectRatioInPortrait(maxAspectRatioInPortrait)
            .setTag(tag)
            .build()
    }

    fun createExpandActivityRule(
        context: Context,
        expandActivities: List<String>,
        alwaysExpand: Boolean = true,
        tag: String? = null
    ): ActivityRule {
        val activityFilters = expandActivities
            .map { expandActivity ->
                ActivityFilter(ComponentName(context, expandActivity), null)
            }
            .toSet()
        AppLogger.d("SplitManager", "Created ExpandActivityRule with ${activityFilters.size} filters")
        return ActivityRule.Builder(activityFilters)
            .setAlwaysExpand(alwaysExpand)
            .setTag(tag)
            .build()
    }

    fun createSplitPlaceholderRule(
        context: Context,
        primaryActivityName: String,
        placeholderActivityName: String,
        splitAttributes: SplitAttributes,
        finishPrimaryWithPlaceholder: SplitRule.FinishBehavior = SplitRule.FinishBehavior.ALWAYS,
        tag: String? = null
    ): SplitPlaceholderRule {
        val primaryFilter = ActivityFilter(ComponentName(context, primaryActivityName), null)
        return SplitPlaceholderRule.Builder(
            setOf(primaryFilter),
            Intent(context, Class.forName(placeholderActivityName))
        )
            .setDefaultSplitAttributes(splitAttributes)
            .setFinishPrimaryWithPlaceholder(finishPrimaryWithPlaceholder)
            .setTag(tag)
            .build()
    }

    fun createSplitPlaceholderRules(
        context: Context,
        placeholderPairs: List<SplitActivitiesInfo>,
        splitAttributes: SplitAttributes,
        finishPrimaryWithPlaceholder: SplitRule.FinishBehavior = SplitRule.FinishBehavior.ALWAYS,
        tag: String? = null
    ): List<SplitPlaceholderRule> {
        return placeholderPairs.map { pair ->
            createSplitPlaceholderRule(
                context,
                pair.primaryActivityName,
                pair.secondaryActivityName,
                splitAttributes,
                finishPrimaryWithPlaceholder,
                tag
            )
        }
    }


    private fun defaultSplitInfoList(mainActivity: String) = listOf(
        SplitActivitiesInfo(
            mainActivity,
            "com.fenghuajueli.module_user.activity.userinfo.UserInfoActivity"
        ),
        SplitActivitiesInfo(
            mainActivity,
            "com.fenghuajueli.module_user.activity.login.LoginActivity"
        ),
        SplitActivitiesInfo(
            mainActivity,
            "com.fenghuajueli.module_user.vip.UiVipActivity"
        ),
        SplitActivitiesInfo(
            mainActivity,
            "com.fenghuajueli.module_user.vip.VipTemplateActivity"
        ),
        SplitActivitiesInfo(
            mainActivity,
            "com.fenghuajueli.module_user.activity.vip.OpenVipActivity"
        ),
        SplitActivitiesInfo(
            mainActivity,
            "com.sy.module_permission_center_hmy.PrivacySettingActivity",
        ),
        SplitActivitiesInfo(
            mainActivity,
            "com.fenghuajueli.module_user.ui.helpcenter.HelpCenterActivity",
        ),
        SplitActivitiesInfo(
            mainActivity,
            "com.fenghuajueli.libbasecoreui.ui.CustomerServiceActivity",
        ),
        SplitActivitiesInfo(
            mainActivity,
            "com.fenghuajueli.libbasecoreui.ui.AboutUsActivity",
        ),
        SplitActivitiesInfo(
            mainActivity,
            "com.sy.module_permission_center_hmy.collectlist.PersonInfoCollectionListActivity",
        ),
        SplitActivitiesInfo(
            mainActivity,
            "com.sy.module_permission_center_hmy.ThirdManifestActivity",
        ),
        SplitActivitiesInfo(
            "com.fenghuajueli.module_user.activity.login.LoginActivity",
            "com.fenghuajueli.module_user.activity.forget.ForgetPasswordActivity"
        ),
        SplitActivitiesInfo(
            "com.fenghuajueli.module_user.activity.login.LoginActivity",
            "com.fenghuajueli.module_user.activity.register.RegisterActivity"
        ),
        SplitActivitiesInfo(
            "com.fenghuajueli.module_user.activity.login.LoginActivity",
            "com.fenghuajueli.libbasecoreui.ui.PrivacyWebActivity"
        ),
        SplitActivitiesInfo(
            "com.fenghuajueli.module_user.vip.UiVipActivity",
            "com.fenghuajueli.libbasecoreui.ui.PrivacyWebActivity"
        ),
        SplitActivitiesInfo(
            "com.fenghuajueli.module_user.vip.VipTemplateActivity",
            "com.fenghuajueli.libbasecoreui.ui.PrivacyWebActivity"
        ),
        SplitActivitiesInfo(
            "com.fenghuajueli.module_user.activity.vip.OpenVipActivity",
            "com.fenghuajueli.libbasecoreui.ui.PrivacyWebActivity"
        ),
        SplitActivitiesInfo(
            "com.sy.module_permission_center_hmy.PrivacySettingActivity",
            "com.fenghuajueli.libbasecoreui.ui.PrivacyWebActivity"
        ),
        SplitActivitiesInfo(
            "com.sy.module_permission_center_hmy.PrivacySettingActivity",
            "com.sy.module_permission_center_hmy.PermissionManagerActivity"
        ),
        SplitActivitiesInfo(
            "com.sy.module_permission_center_hmy.PrivacySettingActivity",
            "com.sy.module_permission_center_hmy.UserInfoActivity"
        ),
        SplitActivitiesInfo(
            "com.sy.module_permission_center_hmy.PrivacySettingActivity",
            "com.sy.module_permission_center_hmy.PersonalAdManagerActivity"
        ),
        SplitActivitiesInfo(
            "com.sy.module_permission_center_hmy.PrivacySettingActivity",
            "com.fenghuajueli.module_user.activity.login.LoginActivity"
        ),
        SplitActivitiesInfo(
            "com.fenghuajueli.module_user.ui.helpcenter.HelpCenterActivity",
            "com.fenghuajueli.module_user.ui.helpcenter.HelpDetailActivity"
        ),
        SplitActivitiesInfo(
            "com.fenghuajueli.module_user.ui.helpcenter.HelpDetailActivity",
            "com.fenghuajueli.module_user.ui.helpcenter.HelpContentActivity"
        ),
        SplitActivitiesInfo(
            "com.fenghuajueli.module_user.ui.helpcenter.HelpCenterActivity",
            "com.fenghuajueli.libbasecoreui.feedback.FeedbackPrevActivity"
        ),
        SplitActivitiesInfo(
            "com.fenghuajueli.libbasecoreui.feedback.FeedbackPrevActivity",
            "com.fenghuajueli.libbasecoreui.feedback.ThreeFeedbackActivity"
        ),
        SplitActivitiesInfo(
            "com.fenghuajueli.libbasecoreui.feedback.FeedbackPrevActivity",
            "com.fenghuajueli.libbasecoreui.ui.CustomerServiceActivity"
        ),
        SplitActivitiesInfo(
            "com.fenghuajueli.module_user.ui.helpcenter.HelpCenterActivity",
            "com.fenghuajueli.libbasecoreui.ui.CustomerServiceActivity"
        ),
        SplitActivitiesInfo(
            "com.sy.module_permission_center_hmy.collectlist.PersonInfoCollectionListActivity",
            "com.sy.module_permission_center_hmy.collectlist.CollectionInfoListActivity"
        )
    )
}

data class SplitActivitiesInfo(
    val primaryActivityName: String,
    val secondaryActivityName: String,
)