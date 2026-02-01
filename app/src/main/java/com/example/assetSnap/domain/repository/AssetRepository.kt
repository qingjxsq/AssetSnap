package com.example.assetSnap.domain.repository

import com.example.assetSnap.domain.model.Account
import com.example.assetSnap.domain.model.AccountType
import kotlinx.coroutines.flow.Flow

interface AssetRepository {

    // 1. 获取所有账户及其最新余额贡献值 (Pair 结构方便 UI 直接显示)
    // 这里的 Double 是该账户对净资产的贡献值（资产为正，负债为负）
    fun getAccountsWithBalance(): Flow<List<Pair<Account, Double>>>

    // 2. 添加新账户 (参数增加，适配混合建模)
    suspend fun addAccount(
        name: String,
        type: AccountType,
        providerCode: String,
        lastFourDigits: String?,
        // 信用卡特有参数，非必填
        creditLimit: Double? = null,
        billingDay: Int? = null,
        repaymentDay: Int? = null
    )

    // 3. 录入新的余额快照
    // 注意：这里的 contribution 应该是经过逻辑计算后的“贡献值”
    // 建议在 ViewModel 或 Repository 实现类中完成计算（可用额度 - 总额度 = 贡献值）
    suspend fun updateBalance(accountId: Long, contribution: Double)

    // 4. (可选) 删除账户及其所有历史快照
    suspend fun deleteAccount(accountId: Long)
}