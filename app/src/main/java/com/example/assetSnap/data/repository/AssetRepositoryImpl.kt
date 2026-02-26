package com.example.assetSnap.data.repository

import com.example.assetSnap.data.local.dao.AssetDao
import com.example.assetSnap.data.local.entity.AccountEntity
import com.example.assetSnap.data.local.entity.CategoryEntity
import com.example.assetSnap.data.local.entity.ChangeLogEntity
import com.example.assetSnap.data.local.entity.SnapshotEntity
import com.example.assetSnap.domain.model.Category
import com.example.assetSnap.domain.model.Provider
import com.example.assetSnap.domain.repository.AssetRepository
import com.example.assetSnap.domain.repository.DashboardAccount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AssetRepositoryImpl(private val dao: AssetDao) : AssetRepository {

    override fun getDashboardAccounts(): Flow<List<DashboardAccount>> {
        return dao.getDashboardAccounts().map { items ->
            items.map { item ->
                DashboardAccount(
                    accountId = item.accountId,
                    displayName = item.displayName,
                    lastFourDigits = item.lastFourDigits,
                    totalLimit = item.totalLimit,

                    // 1. 安全组装 Category (查不到就归入'未分类')
                    category = Category(
                        id = item.categoryId,
                        name = item.categoryName ?: "未分类",
                        isDebt = item.isDebt ?: false
                    ),

                    // 2. 安全组装 Provider (查不到就给个灰色兜底)
                    provider = Provider(
                        code = item.providerCode ?: "UNKNOWN",
                        name = item.providerName ?: "未知机构",
                        brandColor = item.brandColor ?: "#9E9E9E", // 默认灰色
                        logoRes = item.logoRes ?: "ic_default"
                    ),

                    currentBalance = item.currentBalance ?: 0.0
                )
            }
        }
    }

    override fun getAllCategories(): Flow<List<Category>> {
        return dao.getAllCategories().map { entities ->
            entities.map { Category(it.id, it.name, it.isDebt) }
        }
    }
    override fun getAllProviders(): Flow<List<Provider>> {
        return dao.getAllProviders().map { entities ->
            entities.map {
                Provider(
                    code = it.code,
                    name = it.name,
                    brandColor = it.brandColor,
                    logoRes = it.logoRes
                )
            }
        }
    }
    // 在 AssetRepositoryImpl 类中追加此方法：
    override suspend fun addProvider(name: String) {
        // 1. 生成唯一的 Code (利用时间戳)
        val code = "CUSTOM_${System.currentTimeMillis()}"

        // 2. 准备一组好看的 Material Design 备选色
        val colors = listOf("#F44336", "#9C27B0", "#3F51B5", "#009688", "#FF9800", "#795548", "#607D8B")
        // 根据名字的 Hash 值随机固定分配一个颜色
        val brandColor = colors[Math.abs(name.hashCode()) % colors.size]

        // 3. 构造实体并插入数据库
        val entity = com.example.assetSnap.data.local.entity.ProviderEntity(
            code = code,
            name = name,
            brandColor = brandColor,
            logoRes = "ic_custom" // 默认图标占位符
        )
        dao.insertProvider(entity)
    }
    override suspend fun addAccount(
        categoryId: Long,
        displayName: String,   // 👈 确保和接口顺序一致
        providerCode: String,  // 👈 确保和接口顺序一致
        lastFourDigits: String?,
        totalLimit: Double?
    ) {
        val account = AccountEntity(
            categoryId = categoryId,
            displayName = displayName,
            providerCode = providerCode,
            lastFourDigits = lastFourDigits,
            totalLimit = totalLimit
        )
        dao.insertAccount(account)
    }

    override suspend fun updateBalance(
        accountId: Long,
        newBalance: Double,
        tag: String?,
        note: String?
    ) {
        // 1. 获取上一次的余额 (需要你在 AssetDao 中补一个获取最新快照金额的方法，这里简写逻辑)
        // 假设我们在 Dao 补了: @Query("SELECT amount FROM snapshots WHERE accountId = :id ORDER BY recordTime DESC LIMIT 1")
        val previousBalance = dao.getLatestBalance(accountId) ?: 0.0

        // 2. 计算差值
        val diffAmount = newBalance - previousBalance

        // 3. 插入快照并获取生成的 Snapshot ID
        val snapshotId = dao.insertSnapshot(
            SnapshotEntity(accountId = accountId, amount = newBalance)
        )

        // 4. 如果发生了资金变动，插入变动记录 (ChangeLog)
        if (diffAmount != 0.0 || previousBalance == 0.0) {
            val changeLog = ChangeLogEntity(
                accountId = accountId,
                snapshotId = snapshotId,
                diffAmount = diffAmount,
                tag = tag ?: if (diffAmount > 0) "收入/转入" else "支出/转出",
                note = note
            )
            dao.insertChangeLog(changeLog)
        }
    }
    override suspend fun addCategory(name: String, isDebt: Boolean) {
        // order 可以简单地设为一个较大的数字，排在最后
        val entity = CategoryEntity(name = name, isDebt = isDebt, order = 99)
        dao.insertCategory(entity)
    }
    override fun getChangeLogs(accountId: Long): Flow<List<com.example.assetSnap.domain.model.ChangeLog>> {
        return dao.getChangeLogsByAccount(accountId).map { entities ->
            entities.map { entity ->
                com.example.assetSnap.domain.model.ChangeLog(
                    id = entity.id,
                    diffAmount = entity.diffAmount,
                    tag = entity.tag ?: "资金变动",
                    note = entity.note,
                    timestamp = entity.timestamp
                )
            }
        }
    }
}