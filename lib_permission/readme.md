# 权限申请模块

## 依赖方式
~~~
    api 'com.aijianji.lib:permissionx:1.0.1'
~~~

## 内部依赖 需保证版本一致
~~~
    api 'com.guolindev.permissionx:permissionx:1.7.1'
    api rootProject.ext.library.utilcodex
    implementation("androidx.datastore:datastore-preferences:1.0.0")
~~~

## 使用
### 使用情况 1
1. 读取手机媒体库中的文件: 图片 视频 音频 
2. 申请普通权限(小组件,日历)
3. 安卓10以下申请读写权限保存文件至公共目录

- 方式1: 
- java
~~~java
        List<String> permissions;
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions = Collections.singletonList(Manifest.permission.READ_MEDIA_IMAGES);
        } else {
            permissions = Collections.singletonList(Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        AllowPermissionUseCase.invoke(this, permissions, "Tag", new Function0<Unit>() {
            @Override
            public Unit invoke() {
                ToastUtils.showShort("权限申请成功!");
                return null;
            }
        });
~~~

- kotlin
~~~kotlin
    AllowPermissionUseCase(
                context,
                listOf(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Manifest.permission.READ_MEDIA_IMAGES
                    } else {
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    }
                )
            ) {
                permissionState.value = true
            }
~~~
        
- 方式2: 沿用原`com.fenghuajueli.libbasecoreui.recycler`文件的`requestPermission`方法,旧包**手动处理**完逻辑仍可继续使用,未处理需使用`方式1`

### 使用情况 2
**在需要使用选择某项文件且排除使用情况1时 优先选择使用存储访问框架 (SAF)**
1. 需要申请管理手机全部文件
2. 访问mediastore.files
3. 访问mediastore.downloads

~~~kotlin
            AllowPermissionUseCase(context) {
                permissionState.value = true
            }
~~~

## 参数说明
- `context` 传入Fragment/FragmentActivity
- `permissions` 传入申请权限列表
- `tag` 需要对功能时间间隔分开判断时传入不同tag 可缺省
- `message` 拒绝提示toast 默认值为`请先申请必要权限`
- `allow` 权限申请成功回调

## release note

v1.0.0 权限申请基础库
v1.0.1 新增管理所有权限