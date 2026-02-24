package com.example.assetSnap.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.assetSnap.data.local.dao.AssetDao
import com.example.assetSnap.data.local.entity.AccountEntity
import com.example.assetSnap.data.local.entity.CategoryEntity
import com.example.assetSnap.data.local.entity.ChangeLogEntity
import com.example.assetSnap.data.local.entity.SnapshotEntity
import com.example.assetSnap.data.local.entity.ProviderEntity
@Database(
    entities = [
        CategoryEntity::class,
        AccountEntity::class,
        ProviderEntity::class,
        SnapshotEntity::class,
        ChangeLogEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun assetDao(): AssetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "assetsnap_database"
                )
                    // 核心：首次创建数据库时，注入基础分类
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // isDebt: 0 为资产, 1 为负债
                            db.execSQL("INSERT INTO categories (name, isDebt, `order`, iconRes) VALUES ('现金存款', 0, 1, 'ic_cash')")
                            db.execSQL("INSERT INTO categories (name, isDebt, `order`, iconRes) VALUES ('投资理财', 0, 2, 'ic_invest')")
                            db.execSQL("INSERT INTO categories (name, isDebt, `order`, iconRes) VALUES ('信用负债', 1, 3, 'ic_credit')")
                            db.execSQL("INSERT INTO categories (name, isDebt, `order`, iconRes) VALUES ('借出款项', 0, 4, 'ic_debt_rec')")
                            db.execSQL("INSERT INTO categories (name, isDebt, `order`, iconRes) VALUES ('受限资产', 0, 5, 'ic_lock')")

                            db.execSQL("INSERT INTO providers (code, name, brandColor, logoRes) VALUES ('CMB', '招商银行', '#CB0111', 'ic_cmb')")
                            db.execSQL("INSERT INTO providers (code, name, brandColor, logoRes) VALUES ('ALIPAY', '支付宝', '#1677FF', 'ic_alipay')")
                            db.execSQL("INSERT INTO providers (code, name, brandColor, logoRes) VALUES ('WECHAT', '微信支付', '#07C160', 'ic_wechat')")
                            db.execSQL("INSERT INTO providers (code, name, brandColor, logoRes) VALUES ('CASH', '现金', '#4CAF50', 'ic_cash')")
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}