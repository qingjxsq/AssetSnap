package com.example.assetSnap.domain.repository

import com.example.assetSnap.domain.model.Category
import com.example.assetSnap.domain.model.Provider
import kotlinx.coroutines.flow.Flow

// 供首页展示的复合业务模型
data class DashboardAccount(
    val accountId: Long,
    val displayName: String,
    val providerCode: String,
    val lastFourDigits: String?,
    val totalLimit: Double?,
    val category: Category,
    val provider: Provider,
    val currentBalance: Double // 如果没有快照则为 0.0
)

interface AssetRepository {
    // 获取首页账户列表
    fun getDashboardAccounts(): Flow<List<DashboardAccount>>

    // 获取所有分类（用于添加账户时选择）
    fun getAllCategories(): Flow<List<Category>>


    // 添加账户
    suspend fun addAccount(
        categoryId: Long,
        providerCode: String, // 依然使用 code 进行关联
        displayName: String,
        lastFourDigits: String?,
        totalLimit: Double?
    )
    fun getAllProviders(): Flow<List<Provider>>
    suspend fun addProvider(name: String)
    // 录入余额快照（同时自动生成变动记录）
    suspend fun updateBalance(
        accountId: Long,
        newBalance: Double,
        tag: String? = null,
        note: String? = null
    )
    suspend fun addCategory(name: String, isDebt: Boolean)
}