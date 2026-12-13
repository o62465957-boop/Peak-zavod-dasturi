package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        AppConfigEntity::class,
        ProductionOrderEntity::class,
        InventoryItemEntity::class,
        QualityBatchEntity::class,
        TaskItemEntity::class,
        HrPositionEntity::class,
        CandidateEntity::class,
        MessageEntity::class,
        JournalEntryEntity::class,
        FinancialDocEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PeakFactoryDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun appConfigDao(): AppConfigDao
    abstract fun factoryDao(): FactoryDao
    abstract fun taskDao(): TaskDao
    abstract fun hrDao(): HrDao
    abstract fun messageAndAuditDao(): MessageAndAuditDao
    abstract fun accountingDao(): AccountingDao

    companion object {
        @Volatile
        private var INSTANCE: PeakFactoryDatabase? = null

        fun getInstance(context: Context): PeakFactoryDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PeakFactoryDatabase::class.java,
                    "peak_factory_os.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
