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
        // 将 DAO 返回的 POJO (AccountDashboardItem) 映射为 Domain 层的 DashboardAccount
        return dao.getDashboardAccounts().map { items ->
            items.map { item ->
                DashboardAccount(
                    accountId = item.accountId,
                    displayName = item.displayName,
                    providerCode = item.providerCode,
                    lastFourDigits = item.lastFourDigits,
                    totalLimit = item.totalLimit,
                    category = Category(
                        id = item.categoryId,
                        name = item.categoryName,
                        isDebt = item.isDebt
                    ),
                    provider = Provider(
                        code = item.providerCode,
                        name = item.providerName,
                        brandColor = item.brandColor,
                        logoRes = item.logoRes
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
        displayName: String,
        providerCode: String,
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
}