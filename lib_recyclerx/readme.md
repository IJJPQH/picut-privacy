# recyclerx模块

## 依赖方式
~~~
    api 'com.aijianji.lib:recyclerx:1.0.0'
~~~

## 使用
```kotlin
binding.rvData.bindAdapter<Int, ItemRecyclerDemoBinding> {
            onBindView { itemViewHolder, itemData, position ->
                itemViewHolder.tvTitle.text = "$itemData"
            }
        }
```

## 更新
- 新增`isRefresh`参数控制事件刷新,默认不刷新

## release note

v1.0.0 简单列表适配器