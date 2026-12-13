package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(users: List<UserEntity>)
}

@Dao
interface AppConfigDao {
    @Query("SELECT * FROM app_config WHERE id = 1")
    fun observe(): Flow<AppConfigEntity?>

    @Query("SELECT * FROM app_config WHERE id = 1")
    suspend fun get(): AppConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(config: AppConfigEntity)
}

@Dao
interface FactoryDao {
    @Query("SELECT * FROM production_orders ORDER BY sortOrder DESC")
    fun observeOrders(): Flow<List<ProductionOrderEntity>>

    @Query("SELECT * FROM production_orders")
    suspend fun getOrders(): List<ProductionOrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: ProductionOrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<ProductionOrderEntity>)

    @Query("DELETE FROM production_orders WHERE orderCode = :orderCode")
    suspend fun deleteOrder(orderCode: String)

    @Query("DELETE FROM production_orders")
    suspend fun clearOrders()

    @Query("SELECT * FROM inventory_items ORDER BY id ASC")
    fun observeInventory(): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items ORDER BY id ASC")
    suspend fun getInventory(): List<InventoryItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventory(items: List<InventoryItemEntity>)

    @Update
    suspend fun updateInventoryItem(item: InventoryItemEntity)

    @Query("DELETE FROM inventory_items")
    suspend fun clearInventory()

    @Query("SELECT * FROM quality_batches ORDER BY sortOrder DESC")
    fun observeBatches(): Flow<List<QualityBatchEntity>>

    @Query("SELECT * FROM quality_batches WHERE batchId = :batchId LIMIT 1")
    suspend fun getBatch(batchId: String): QualityBatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBatch(batch: QualityBatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatches(batches: List<QualityBatchEntity>)

    @Query("DELETE FROM quality_batches WHERE batchId = :batchId")
    suspend fun deleteBatch(batchId: String)

    @Query("DELETE FROM quality_batches")
    suspend fun clearBatches()
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY id DESC")
    fun observeAll(): Flow<List<TaskItemEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): TaskItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<TaskItemEntity>)

    @Update
    suspend fun update(task: TaskItemEntity)

    @Query("DELETE FROM tasks")
    suspend fun clear()
}

@Dao
interface HrDao {
    @Query("SELECT * FROM hr_positions ORDER BY id ASC")
    fun observePositions(): Flow<List<HrPositionEntity>>

    @Query("SELECT * FROM hr_positions ORDER BY id ASC")
    suspend fun getPositions(): List<HrPositionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPositions(positions: List<HrPositionEntity>)

    @Update
    suspend fun updatePosition(position: HrPositionEntity)

    @Query("DELETE FROM hr_positions")
    suspend fun clearPositions()

    @Query("SELECT * FROM candidates ORDER BY id ASC")
    fun observeCandidates(): Flow<List<CandidateEntity>>

    @Query("SELECT * FROM candidates WHERE id = :id LIMIT 1")
    suspend fun findCandidate(id: Long): CandidateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCandidate(candidate: CandidateEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCandidates(candidates: List<CandidateEntity>)

    @Update
    suspend fun updateCandidate(candidate: CandidateEntity)

    @Query("DELETE FROM candidates")
    suspend fun clearCandidates()
}

@Dao
interface MessageAndAuditDao {
    @Query("SELECT * FROM messages ORDER BY id DESC")
    fun observeMessages(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE id = :id LIMIT 1")
    suspend fun findMessage(id: Long): MessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: MessageEntity): Long

    @Update
    suspend fun updateMessage(msg: MessageEntity)

    @Query("DELETE FROM messages")
    suspend fun clearMessages()

    @Query("SELECT * FROM audit_logs ORDER BY id DESC LIMIT 200")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert
    suspend fun insertAuditLog(log: AuditLogEntity)

    @Query("DELETE FROM audit_logs")
    suspend fun clearAuditLogs()
}

@Dao
interface AccountingDao {
    @Query("SELECT * FROM journal_entries ORDER BY id DESC")
    fun observeJournalEntries(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries")
    suspend fun getJournalEntries(): List<JournalEntryEntity>

    @Insert
    suspend fun insertJournalEntry(entry: JournalEntryEntity)

    @Query("DELETE FROM journal_entries")
    suspend fun clearJournalEntries()

    @Query("SELECT * FROM financial_docs ORDER BY id DESC")
    fun observeFinancialDocs(): Flow<List<FinancialDocEntity>>

    @Insert
    suspend fun insertFinancialDoc(doc: FinancialDocEntity)

    @Query("DELETE FROM financial_docs")
    suspend fun clearFinancialDocs()
}
