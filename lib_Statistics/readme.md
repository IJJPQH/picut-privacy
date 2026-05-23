# umeng事件统计工具类

提供事件统计的接口.

# 使用

## 依赖方式
implementation 'com.aijianji.lib:umstatistics:1.0.2'

## 使用方法及相关说明

### 初始化
```
UmEventUtils.init(application);
```

###接口说明
| 类            | 方法      | 参数                                    | 返回值  | 说明         |
|--------------|---------|---------------------------------------|------|------------|
| UmEventUtils | init    | Application                           | void | 初始化工具类     |
|              | onEvent | String友盟事件ID, Map<String, String>事件参数 | void | 统计事件同时携带参数 |
|              | onEvent | String事件ID                            | void | 统计事件       |

//统计事件
UmEventUtils.onEvent("EVENT_ID")

//携带参数
Map<String, String> music = new HashMap<String, String>();
music.put("music_type", "popular");				//自定义参数：音乐类型，值：流行
music.put("singer", "JJ"); 						//歌手：(林俊杰)JJ
music.put("song_name","A_Thousand_Years_Later"); //歌名：一千年以后
music.put("song_price",100); 					//价格：100元
UmEventUtils.onEvent("EVENT_ID",music)

#版本
v1.0.2 

#依赖信息
implementation rootProject.ext.library.umasms     
implementation rootProject.ext.library.umcommon
