package com.example.assetSnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "snapshots")
data class SnapshotEntity(
    @PrimaryKey(autoGenerate = true) val sid: Long = 0,
    val accountId: Long,
    val amount: Double,              // 净资产贡献值
    val recordTime: Long = System.currentTimeMillis(),
    val note: String? = null
)