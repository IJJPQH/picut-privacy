package com.sy.module_permission_center_hmy.entity

import android.Manifest
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * 权限声明
 */
val permissionDescribeStr = mapOf(
    Manifest.permission.SYSTEM_ALERT_WINDOW to "获取允许显示在其他应用上层权限，用于保证小组件能够正常更新数据",
    "android.permission.MANAGE_EXTERNAL_STORAGE" to "获取所有文件访问权限，用于识别特定格式文件提供给用户便捷打开功能",
    Manifest.permission.WRITE_SETTINGS to "此权限允许修改系统设置",
    "android.permission.REQUEST_INSTALL_PACKAGES" to "此权限允许安装未知应用",
    "android.permission.POST_NOTIFICATIONS" to "此权限允许应用发送通知",

    Manifest.permission.READ_CALENDAR to "访问日历信息以提供小组件、日程提醒等功能。",
    Manifest.permission.WRITE_CALENDAR to "访问日历信息以提供小组件、日程提醒等功能。",

    Manifest.permission.CAMERA to "访问摄像头以提供拍摄照片或视频等功能。",

    Manifest.permission.ACCESS_FINE_LOCATION to "获取当前位置，提供与位置相关的功能。",
    Manifest.permission.ACCESS_COARSE_LOCATION to "获取当前位置，提供与位置相关的功能。",
    "android.permission.ACCESS_BACKGROUND_LOCATION" to "获取当前位置，提供与位置相关的功能。",

    Manifest.permission.RECORD_AUDIO to "使用麦克风以提供录音等功能。",

    Manifest.permission.READ_PHONE_STATE to "读取手机状态，涉及到用户设备的IMEI信息，用于进行用户数据统计（安装、活跃度）及识别用户、保障您的帐号、网络、运营及系统安全，降低盗号风险。",
    Manifest.permission.INSTALL_PACKAGES to "获取手机软件安装列表信息，用于在需要调起微信和支付宝时判断是否有安装微信和支付宝软件。",

    Manifest.permission.BODY_SENSORS to "获取用于读取您的活动步数，展示在用户自己的小组件上。",
    "android.permission.BODY_SENSORS_BACKGROUND" to "获取用于在后台读取您的活动步数，展示在用户自己的小组件上。",

    Manifest.permission.WAKE_LOCK to "获取防止手机休眠的权限，用于用户桌面小组件能够定时更新数据",

    Manifest.permission.READ_EXTERNAL_STORAGE to "访问设备上的照片视频和文件，以及保存内容到系统。",
    Manifest.permission.WRITE_EXTERNAL_STORAGE to "访问设备上的照片视频和文件，以及保存内容到系统。",
)

val permissionUseScenario = mapOf(
    Manifest.permission.READ_EXTERNAL_STORAGE to "应用内文件导入、导出时",
    Manifest.permission.WRITE_EXTERNAL_STORAGE to "应用内文件导入、导出时",
    "android.permission.READ_MEDIA_AUDIO" to "应用内文件导入、导出时",
    "android.permission.READ_MEDIA_VIDEO" to "应用内文件导入、导出时",
    "android.permission.READ_MEDIA_IMAGES" to "应用内功能进行照片导入或导出时",

    Manifest.permission.CAMERA to "应用内使用拍照、录像功能时",
    Manifest.permission.RECORD_AUDIO to "应用内使用语音识别、声音录制",

    Manifest.permission.ACCESS_FINE_LOCATION to "应用内反作弊系统监测时",
    Manifest.permission.ACCESS_COARSE_LOCATION to "应用内反作弊系统监测时",
    "android.permission.ACCESS_BACKGROUND_LOCATION" to "应用内反作弊系统监测时",

    Manifest.permission.READ_PHONE_STATE to "号码认证登录",

    Manifest.permission.READ_CALENDAR to "应用内使用日历、提醒事项时",
    Manifest.permission.WRITE_CALENDAR to "应用内使用日历、提醒事项时",


    Manifest.permission.BODY_SENSORS to "记录步数等",
    "android.permission.BODY_SENSORS_BACKGROUND" to "记录步数等",
)

val permissionUseStr = mapOf(
    Manifest.permission.READ_EXTERNAL_STORAGE to "读取存储空间内的媒体内容",
    Manifest.permission.WRITE_EXTERNAL_STORAGE to "读取存储空间内的媒体内容",
    "android.permission.READ_MEDIA_AUDIO" to "读取存储空间内的媒体内容",
    "android.permission.READ_MEDIA_VIDEO" to "读取存储空间内的媒体内容",
    "android.permission.READ_MEDIA_IMAGES" to "导入、导出照片",

    Manifest.permission.CAMERA to "拍摄照片或录制视频",
    Manifest.permission.RECORD_AUDIO to "声音录取或语音识别",

    Manifest.permission.ACCESS_FINE_LOCATION to "获取当前的位置信息",
    Manifest.permission.ACCESS_COARSE_LOCATION to "获取当前的位置信息",
    "android.permission.ACCESS_BACKGROUND_LOCATION" to "获取当前的位置信息",

    Manifest.permission.READ_PHONE_STATE to "读取通话状态和移动网络状况",

    Manifest.permission.READ_CALENDAR to "用户查看、增加、删除、修改日历的活动事件",
    Manifest.permission.WRITE_CALENDAR to "用户查看、增加、删除、修改日历的活动事件",


    Manifest.permission.BODY_SENSORS to "读取传感器的数据",
    "android.permission.BODY_SENSORS_BACKGROUND" to "读取传感器的数据",
)