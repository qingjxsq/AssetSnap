package com.example.assetSnap.data.local.model

data class AccountDashboardItem(
    // 来自 AccountEntity
    val accountId: Long,
    val displayName: String,
    val lastFourDigits: String?,
    val totalLimit: Double?,

    // 来自 CategoryEntity
    val categoryId: Long,
    val categoryName: String,
    val isDebt: Boolean,

    // 你的 Provider 属性：
    val providerCode: String,
    val providerName: String,
    val brandColor: String,
    val logoRes: String,

    // 来自 SnapshotEntity (可能为 null，因为刚创建的账户还没有快照)
    val currentBalance: Double?,
    val lastUpdateTime: Long?
)