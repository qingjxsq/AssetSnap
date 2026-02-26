package com.example.assetSnap.domain.model

data class ChangeLog(
    val id: Long,
    val diffAmount: Double, // 变动差值 (+500 或 -200)
    val tag: String,        // 标签 (如：收入/转入)
    val note: String?,      // 备注
    val timestamp: Long     // 时间戳
)