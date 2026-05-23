# 文件管理组件 filex

提供通用的文件存储，文件读取，图片保存到相册功能

# 使用

## 依赖方式
``` kotlin
implementation 'com.aijianji.lib:filex:1.0.1'
```
## 初始化
```kotlin
IFileUtils.instance.init(context)
```

## 接口说明

| 类          | 方法                      | 参数                                 | 返回值                | 说明                      |
|------------|-------------------------|------------------------------------|--------------------|-------------------------|
| IFileUtils | init                    | context: Context                   | 无返回值               | 初始化方法，一般在Application中调用 |
| IFileUtils | getAppDir               | 无形参                                | String 返回缓存目录      | 获取应用内缓存目录               |
| IFileUtils | createFile              | type: IFileType                    | File 返回文件对象        | 创建空文件                   |
| IFileUtils | saveBitmap2Png          | bmp: Bitmap                        | String 返回文件路径      | 保存png格式的bitmap          |
| IFileUtils | saveBitmap2Jpg          | bmp: Bitmap                        | String 返回文件路径      | 保存jpg格式的bitmap          |
| IFileUtils | readBitmapByPath        | path: String                       | Bitmap 返回图片对象      | 通过文件读取bitmap            |
| IFileUtils | saveBitmap2Gallery      | bmp: Bitmap, imageType: IImageType | Boolean 保存成功返回true | 保存bitmap到相册             |
| IFileUtils | saveImage2GalleryByPath | path: String                       | Boolean 保存成功返回true | 通过图片路径保存到相册             |
| IFileUtils | saveImage2GalleryByPath | path: String                       | Boolean 保存成功返回true | 通过图片路径保存到相册             |
| IFileUtils | saveVideo2Gallery       | path: String                       | Boolean 保存成功返回true | 通过视频路径保存到相册             |
| IFileUtils | saveTxtFile             | content: String                    | String 返回文件路径      | 保存文本文件                  |
| IFileUtils | saveTxtFile             | inputStream: InputStream           | String 返回文件路径      | 保存文本文件                  |
| IFileUtils | getFileByName           | fileName: String                   | File 返回文件对象        | 通过文件名获取缓存目录下的文件对象       |


## release note
v1.0.2 保存视频到相册
|
v1.0.1 保存图片到相册
|
v1.0.0 初始化、缓存目录获取、文件存储能力