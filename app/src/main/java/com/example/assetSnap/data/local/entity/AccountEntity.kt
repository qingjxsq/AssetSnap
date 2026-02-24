package com.example.assetSnap.data.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,           // 关联动态分类 ID
    val displayName: String,        // 用户自定义账户名，如“我的工资卡”
    val providerCode: String,       // 机构代码，如 "CMB"
    val lastFourDigits: String?,    // 尾号，如 "1234"
    val currency: String = "CNY",   // 币种

    // 专用属性封装
    val totalLimit: Double? = null, // 信用卡额度 或 借出初始金额

    val createTime: Long = System.currentTimeMillis()
)