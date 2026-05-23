# 视频播放组件 playerx

提供视频播单播放功能

## 依赖到的模块
> `net`
> `lib_base`

## 依赖方式

``` kotlin
implementation 'com.aijianji.lib:playerx:1.0.0'
```

## 初始化

```kotlin
PlayVideoModuleInitUtils.init(this);
```

## 接口说明

**视频播放**
 > `playListId` 当前播放视频所属的播单的id
 >
 > `style` 当前播放视频列表样式
 >
 > `videoType` 当前播放ID是老视频还是新视频,默认是新视频
```
ARouter.getInstance().build(PlayVideoModuleRoute.ACTIVITY_VIDEO_LIST_PLAY)
        .withString("playListId","bilibili_BV1kC4y1a7Cd")
        .withInt("style",1)
        .withInt("videoType",1)
        .navigation();
```

## release note

v1.0.0 初始化、视频播放、倍速播放、差异化UI、视频进度记忆等功能