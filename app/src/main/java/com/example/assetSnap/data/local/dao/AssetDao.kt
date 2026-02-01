package com.example.assetSnap.data.local.dao

import androidx.room.*
import com.example.assetSnap.data.local.entity.AccountEntity
import com.example.assetSnap.data.local.entity.SnapshotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AssetDao {
    @Query("SELECT * FROM accounts")
    fun getAllAccounts(): Flow<List<AccountEntity>>

    @Insert
    suspend fun insertAccount(account: AccountEntity)

    @Insert
    suspend fun insertSnapshot(snapshot: SnapshotEntity)

    @Query("""
        SELECT s.* FROM snapshots s
        INNER JOIN (SELECT accountId, MAX(recordTime) as maxT FROM snapshots GROUP BY accountId) latest
        ON s.accountId = latest.accountId AND s.recordTime = latest.maxT
    """)
    fun getLatestSnapshots(): Flow<List<SnapshotEntity>>
}