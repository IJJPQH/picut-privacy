# 图片选择器 picsel

提供图片、gif、video、网络图片展示及选择功能（网络图片需要自行实现网络请求）

# 使用

## 依赖方式
implementation 'com.aijianji.lib:picsel:1.0.2'

## 使用方法及相关说明
PhotoSelectorBuilder.builder(getActivity())
    .mode(PhotoConfig.Mode.ALL) //PhotoConfig.Mode.PHOTO、VIDEO、GIF、NET_PIC
    .isCopyToPrivate(false)
    .maxCount(9)
    .minCount(1)
    //.setDataStore(netDataStore) //当mode设置的是NET_PIC时，需要设置。 参考下方示例或HomePageFragment
    .listener(data -> LogUtils.json(data));

| 类                    | 方法                    | 参数               | 返回值             | 说明              |
|----------------------|-----------------------|------------------|-----------------|-----------------|
| PhotoSelectorBuilder | mode                  | PhotoConfig.Mode | PhotoSelectMode | 设置展示模式（图片或者视频等） |
| PhotoSelectorBuilder | static destroy        | -                | void            | 移除上下文           |
| PhotoSelectorBuilder | static removeListener | -                | void            | 移除回调            |

| 类               | 方法                | 参数                       | 返回值             | 说明                                                   |
|-----------------|-------------------|--------------------------|-----------------|------------------------------------------------------|
| PhotoSelectMode | maxCount          | int                      | PhotoSelectMode | 最多可以选多少张图片                                           |
|                 | minCount          | int                      | PhotoSelectMode | 最少可以选多少                                              |
|                 | isCopyToPrivate   | boolean                  | PhotoSelectMode | 是否拷贝到app私有目录下，有些情况下或第三方sdk没有适配安卓10的话 可以先打开考呗到私有目录来访问 |
|                 | isShowSelectRatio | boolean                  | PhotoSelectMode | 选择照片后会再弹出比例选择弹窗，listener需要设置OnRatioResultListener    |
|                 | setFilterList     | List<String>             | PhotoSelectMode |                                                      |
|                 | setDataStore      | PhotoConfig.NetDataStore | PhotoSelectMode | 自行实现网络图片获取                                           |
|                 | listener          | OnSelectResultListener   | void            | 照片选择并确认之后的回调                                         |

| 类            | 方法              | 参数               | 返回值                                   | 说明                            |
|--------------|-----------------|------------------|---------------------------------------|-------------------------------|
| NetDataStore | getCategoryList | 无形参              | List<CategoryUseCase> 返回网络图片分类        | 自行实现网络请求获取数据                  |
| NetDataStore | getNetPicList   | String subjectId | List<SelectMediaEntity> 返回对应分类的网络图片列表 | 根据分类的subjectId获取网络图片，自行实现网络请求 |

NetDataStore使用参考：
PhotoConfig.NetDataStore netDataStore = new PhotoConfig.NetDataStore() {
       @Override
       public List<CategoryUseCase> getCategoryList() {
            //获取网络图片的分类，此方法默认在子线程工作。
            //以下参考原有代码进行数据请求及验证。
           List<CategoryUseCase> categoryUseCaseList = new ArrayList<>();
           List<String> ids = new ArrayList<>();
           ids.add("637ddbd84415cdbe5c6a76ca");
           FodderRepository.INSTANCE.getCategorySync(ids, new NetCatCallback() {
               @Override
               public void success(List<CategoryUseCase> list) {
                   categoryUseCaseList.addAll(list);
               }
               @Override
               public void error(Exception e) {
               }
           });
           return categoryUseCaseList;
       }
       @Override
       public List<SelectMediaEntity> getNetPicList(String subjectId) {
            //根据分类中subjectId字段获取图片列表，此方法默认在子线程工作。
           List<SelectMediaEntity> selectMediaEntityList = new ArrayList<>();
           FodderRepository.INSTANCE.getFilesToMediaList(subjectId, new NetPicCallback() {
               @Override
               public void success(List<SelectMediaEntity> list) {
                   selectMediaEntityList.addAll(list);
               }
               @Override
               public void error(Exception e) {
               }
           });
           return selectMediaEntityList;
       }
   };

# release note
v1.0.1 分离网络图片的请求逻辑，交由调用者自行实现；增加权限请求并适配安卓11
|
v1.0.2 权限申请适配安卓13

#lib的依赖信息
implementation fileTree(dir: "libs", include: ["*.jar"])
implementation rootProject.ext.library.appcompat
implementation rootProject.ext.library.constraintlayout
implementation rootProject.ext.library.recyclerview
implementation rootProject.ext.library.cardview
implementation rootProject.ext.library.rxjava
implementation rootProject.ext.library.rxandroid
implementation rootProject.ext.library.utilcodex
implementation rootProject.ext.library.glide
implementation 'androidx.legacy:legacy-support-v4:1.0.0'
annotationProcessor rootProject.ext.library.glidecompiler
api rootProject.ext.library.MagicIndicator
implementation "com.squareup.okio:okio:2.6.0"
implementation "androidx.viewpager2:viewpager2:1.0.0"
api 'com.github.chrisbanes:PhotoView:2.3.0'
api rootProject.ext.library.kotlin
api rootProject.ext.library.corektx
api rootProject.ext.library.kotlincoroutines
api rootProject.ext.library.viewmodelktx
api rootProject.ext.library.permissionX

