package com.example.assetSnap.data.local.model

data class AccountDashboardItem(
    val accountId: Long,
    val displayName: String,
    val lastFourDigits: String?,
    val totalLimit: Double?,

    val categoryId: Long,
    val categoryName: String?,
    val isDebt: Boolean?,

    // 👇 核心修复：请务必确保这 4 个字段的类型后面有问号 `?`
    val providerCode: String?,
    val providerName: String?,
    val brandColor: String?,
    val logoRes: String?,

    val currentBalance: Double?,
    val lastUpdateTime: Long?
)