# 用户模块

# 使用

**所有新包需要接入默认付费!**
## 依赖方式(未改变)
```
api project(path: ':module_user')
```


## 初始化(未改变)
```
UserModuleInitUtils.init(this);
```

## 主题切换(未改变)
```
public class MyApplication extends BaseApplication {

    @Override
    @AppCompatDelegate.NightMode
    public int getDayNightMode() {
        //白色主题
        return AppCompatDelegate.MODE_NIGHT_NO;
        //黑色主题
        return AppCompatDelegate.MODE_NIGHT_YES;
    }

    略...
}
```
---
## 新特性

1. 预埋付费
2. 新增`我的`页面会员banner
3. 新增默认支付页面
4. 新增黑夜模式付费页面
5. 抽离相关接口至`lib_user_core`

---
**使用步骤**
- 我的页面
> **更新内容:** 新包`我的`页面中需添加默认付费banner
> 
> **方式1:** 替换`我的`页面为用户模块中的`UserMineFragment`,根据ui还原界面,保留原布局id
>
> **方式2:** 创建`我的`页面,在原始功能基础上加入默认付费banner图片并还原付费逻辑
>
> banner图片路径: module_user=>xxhdpi
>
> 未开通:user_mine_membershipcard_01 已开通:user_mine_membershipcard_02
>
> **需根据ui切图替换默认banner** 没有则使用默认图片 文件名已统一
>
- 用户相关页面
> **更新内容:** 新登录界面已去除原`logo`,新界面替换为app图标,本次更新已处理相关逻辑,研发**无需修改**
>
> 研发处理新包默认用户系统可能会有少部分修改 需`根据ui需求将相应图片文件替换至对应目录`

## release note

v1.0.0 预埋付费版本