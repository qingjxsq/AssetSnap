package com.example.assetSnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "providers")
data class ProviderEntity(
    @PrimaryKey val code: String, // 核心：使用你的 code 作为主键
    val name: String,
    val brandColor: String,
    val logoRes: String
)