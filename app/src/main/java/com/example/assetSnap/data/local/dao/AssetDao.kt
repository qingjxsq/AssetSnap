package com.example.assetSnap.data.local.dao

import androidx.room.*
import com.example.assetSnap.data.local.entity.AccountEntity
import com.example.assetSnap.data.local.entity.CategoryEntity
import com.example.assetSnap.data.local.entity.ChangeLogEntity
import com.example.assetSnap.data.local.entity.ProviderEntity
import com.example.assetSnap.data.local.entity.SnapshotEntity
import com.example.assetSnap.data.local.model.AccountDashboardItem
import kotlinx.coroutines.flow.Flow

@Dao
interface AssetDao {

    // ==========================================
    // 核心联合查询：供首页 Dashboard 直接使用
    // ==========================================
    @Query("""
        SELECT 
            a.id AS accountId,
            a.displayName,
            a.lastFourDigits,
            a.totalLimit,
            c.id AS categoryId,
            c.name AS categoryName,
            c.isDebt,
            p.code AS providerCode,
            p.name AS providerName,
            p.brandColor,
            p.logoRes,
            s.amount AS currentBalance,
            s.recordTime AS lastUpdateTime
        FROM accounts a
        LEFT JOIN categories c ON a.categoryId = c.id   -- 【修改点1】改为 LEFT JOIN
        LEFT JOIN providers p ON a.providerCode = p.code -- 【修改点2】改为 LEFT JOIN
        LEFT JOIN (
            SELECT s1.accountId, s1.amount, s1.recordTime 
            FROM snapshots s1
            INNER JOIN (
                SELECT accountId, MAX(recordTime) as maxTime 
                FROM snapshots 
                GROUP BY accountId
            ) s2 ON s1.accountId = s2.accountId AND s1.recordTime = s2.maxTime
        ) s ON a.id = s.accountId
        ORDER BY c.`order` ASC, a.createTime DESC
    """)
    fun getDashboardAccounts(): kotlinx.coroutines.flow.Flow<List<com.example.assetSnap.data.local.model.AccountDashboardItem>>

    // ==========================================
    // 基础插入与查询方法
    // ==========================================

    // --- Category (分类) ---
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Query("SELECT * FROM categories ORDER BY `order` ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    // --- Account (账户) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: AccountEntity): Long

    // --- Snapshot (快照) ---
    @Insert
    suspend fun insertSnapshot(snapshot: SnapshotEntity): Long

    // --- ChangeLog (变动记录) ---
    @Insert
    suspend fun insertChangeLog(changeLog: ChangeLogEntity)
    @Query("SELECT amount FROM snapshots WHERE accountId = :id ORDER BY recordTime DESC LIMIT 1")
    suspend fun getLatestBalance(id: Long): Double?

    // ---Provider 发行商
    @Query("SELECT * FROM providers")
    fun getAllProviders(): Flow<List<ProviderEntity>>
    // --- Provider (发行机构) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProvider(provider: ProviderEntity)

    // --- ChangeLog 查询 ---
    @Query("SELECT * FROM change_logs WHERE accountId = :accountId ORDER BY timestamp DESC")
    fun getChangeLogsByAccount(accountId: Long): kotlinx.coroutines.flow.Flow<List<com.example.assetSnap.data.local.entity.ChangeLogEntity>>
}