package com.example.assetSnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val name: String,
    val providerCode: String,
    val lastFourDigits: String?,
    val creditLimit: Double? = null,
    val billingDay: Int? = null,
    val repaymentDay: Int? = null,
    val createTime: Long = System.currentTimeMillis()
)