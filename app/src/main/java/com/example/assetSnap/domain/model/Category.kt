package com.example.assetSnap.domain.model

/**
 * 业务层的分类模型 (Domain Model)
 * 供 UI 层和业务逻辑层使用，不依赖任何如 Room 的底层框架
 */
data class Category(
    val id: Long,
    val name: String,
    val isDebt: Boolean // 核心业务属性：决定该分类下的钱是加到总资产里，还是作为负债扣除
)