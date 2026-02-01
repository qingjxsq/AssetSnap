package com.example.assetSnap.data.repository

import com.example.assetSnap.data.local.dao.AssetDao
import com.example.assetSnap.data.local.entity.AccountEntity
import com.example.assetSnap.data.local.entity.SnapshotEntity
import com.example.assetSnap.data.mapper.toDomain
import com.example.assetSnap.domain.model.Account
import com.example.assetSnap.domain.model.AccountType
import com.example.assetSnap.domain.repository.AssetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class AssetRepositoryImpl(private val dao: AssetDao) : AssetRepository {

    /**
     * 获取账户及其最新余额贡献值
     * 利用 Flow.combine 监听账户表和快照表，任何一张表变动都会触发 UI 更新
     */
    override fun getAccountsWithBalance(): Flow<List<Pair<Account, Double>>> {
        return combine(
            dao.getAllAccounts(),
            dao.getLatestSnapshots()
        ) { entities, snapshots ->
            entities.map { entity ->
                // 查找该账户对应的最新快照，如果没有则默认为 0.0
                val balance = snapshots.find { it.accountId == entity.id }?.amount ?: 0.0
                // 使用 Mapper 将 Entity 转为 Domain Model (Savings 或 Credit)
                entity.toDomain() to balance
            }
        }
    }

    /**
     * 添加新账户
     * 这里展示了如何将可选参数封装进 AccountEntity
     */
    override suspend fun addAccount(
        name: String,
        type: AccountType,
        providerCode: String,
        lastFourDigits: String?,
        creditLimit: Double?,
        billingDay: Int?,
        repaymentDay: Int?
    ) {
        val newAccount = AccountEntity(
            type = type.name, // 存储为 "SAVINGS" 或 "CREDIT"
            name = name,
            providerCode = providerCode,
            lastFourDigits = lastFourDigits,
            // 只有当 type 为 CREDIT 时，这些参数才有意义
            creditLimit = if (type == AccountType.CREDIT) creditLimit else null,
            billingDay = if (type == AccountType.CREDIT) billingDay else null,
            repaymentDay = if (type == AccountType.CREDIT) repaymentDay else null
        )
        dao.insertAccount(newAccount)
    }

    /**
     * 录入余额快照
     * contribution: 储蓄账户为正数余额，信用账户为负数欠款额
     */
    override suspend fun updateBalance(accountId: Long, contribution: Double) {
        val snapshot = SnapshotEntity(
            accountId = accountId,
            amount = contribution
        )
        dao.insertSnapshot(snapshot)
    }

    /**
     * 删除账户
     * 依赖数据库的外键级联删除 (ForeignKey.CASCADE) 自动清理快照
     */
    override suspend fun deleteAccount(accountId: Long) {
        // 需要在 Dao 中补充 delete 方法，此处示意
        // dao.deleteAccountById(accountId)
    }
}