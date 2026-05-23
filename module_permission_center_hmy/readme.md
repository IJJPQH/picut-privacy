# permission_ui模块

## 依赖方式
~~~
    api 'com.aijianji.lib:permission_ui:1.0.0'
~~~

## 使用
使用用户模块自动接入

或者：
```kotlin
// 隐私设置页
ARouter.getInstance().build(PermissionCenterModuleRoute.PRIVACY_SETTING_ACTIVITY).navigation()
// 应用权限管理页
ARouter.getInstance().build(PermissionCenterModuleRoute.PERMISSION_MANAGER_ACTIVITY).navigation()
// 广告设置页
ARouter.getInstance().build(PermissionCenterModuleRoute.PERSONAL_AD_MANAGER_ACTIVITY).navigation()
// 用户信息页
ARouter.getInstance().build(PermissionCenterModuleRoute.USER_INFO_ACTIVITY).navigation()

```

## release note

v1.0.0 云化module_permission_center_hmy