package com.example.assetSnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,           // 如：流动资产、受限资产、我的借出
    val isDebt: Boolean = false, // 是否为负债性质（决定净资产计算的正负）
    val iconRes: String = "ic_default",
    val order: Int = 0          // 用于在列表中排序
)