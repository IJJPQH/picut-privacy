package com.fenghuajueli.module_route;

/**
 * ===========================================================
 * author：songpeng on 1/14/21 15:47
 * email：fenghuajueli@gmail.com
 * ===========================================================
 * 不同模块下的路由 第一级名称一定不能一样 否则会失效
 * 视频播放模块路由清单
 */
public class PlayVideoModuleRoute {

    private static final String PREFIX = "/playvideo/route/";//定义父路径

    public static final String ACTIVITY_VIDEO_PLAY = PREFIX + "activity_video_play";

    public static final String FRAGMENT_VIDEO_LIST = PREFIX + "FRAGMENT_VIDEO_LIST";

    /**
     * fragment容器页面
     */
    public static final String FRAGMENT_CONTAINER_ACTIVITY = PREFIX + "FRAGMENT_CONTAINER_ACTIVITY";

    /**
     * 视频的收藏列表
     */
    public static final String FRAGMENT_VIDEO_COLLECTION = PREFIX + "FRAGMENT_VIDEO_COLLECTION";
    /**
     * 视频播放记录
     */
    public static final String FRAGMENT_VIDEO_PLAY_HISTORY = PREFIX + "FRAGMENT_VIDEO_PLAY_HISTORY";
    /**
     * 传入一个播单进行播放 默认播放第一个
     */
    public static final String ACTIVITY_VIDEO_LIST_PLAY = PREFIX + "ACTIVITY_VIDEO_LIST_PLAY";
    /**
     * 传入一个视频地址进行播放 ，默认全屏
     */
    public static final String ACTIVITY_VIDEO_URL_PLAY = PREFIX + "ACTIVITY_VIDEO_URL_PLAY";



}
