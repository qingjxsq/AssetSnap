package com.example.assetSnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "change_logs")
data class ChangeLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,            // 关联账户
    val snapshotId: Long,           // 关联对应的快照
    val diffAmount: Double,         // 变动差值（本次余额 - 上次余额）
    val tag: String? = null,        // 变动标签（如：工资、消费、盈亏）
    val note: String? = null,       // 备注
    val timestamp: Long = System.currentTimeMillis()
)