package com.sy.module_permission_center_hmy.collectlist

import com.kwad.sdk.core.b.a.it

data class CollectionInfo(
    /**
     * 信息名称
     */
    val messageName: String,
    /**
     * 使用目录
     */
    val useDirectory: String,
    /**
     * 使用场景
     */
    val useScenario: String,
    /**
     * 收集主体
     */
    val collectionSubject: String,
    /**
     * 收集情况
     */
    val collectionCondition: String,
    /**
     * 信息内容
     */
    val infoContent: String,
) {
    fun toListItem() = listOf(messageName, useDirectory, useScenario, collectionSubject, collectionCondition, infoContent)
}