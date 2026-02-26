package com.example.assetSnap.domain.repository

import com.example.assetSnap.domain.model.Category
import com.example.assetSnap.domain.model.ChangeLog
import com.example.assetSnap.domain.model.Provider
import kotlinx.coroutines.flow.Flow

// 供首页展示的复合业务模型
// 供首页展示的复合业务模型
data class DashboardAccount(
    val accountId: Long,
    val displayName: String,
    // ⚠️ 注意：这里千万不要再写 val providerCode: String 了！它已经被下面的 provider 替代了
    val lastFourDigits: String?,
    val totalLimit: Double?,
    val category: Category,
    val provider: Provider, // 核心：现在直接持有 Provider 对象
    val currentBalance: Double
)

interface AssetRepository {
    // 获取首页账户列表
    fun getDashboardAccounts(): Flow<List<DashboardAccount>>

    // 获取所有分类（用于添加账户时选择）
    fun getAllCategories(): Flow<List<Category>>


    // 添加账户
    suspend fun addAccount(
        categoryId: Long,
        displayName: String,   // 👈 确保 displayName 在前面
        providerCode: String,  // 👈 providerCode 在后面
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
    // 新增：获取某个账户的历史流水
    fun getChangeLogs(accountId: Long): Flow<List<com.example.assetSnap.domain.model.ChangeLog>>
}