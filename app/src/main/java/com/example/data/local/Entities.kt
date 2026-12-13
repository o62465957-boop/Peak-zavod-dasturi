package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val username: String,
    val fullName: String,
    val roleKey: String,
    val passwordHash: String,
    val salt: String,
    val isActive: Boolean = true,
    val createdAt: String
)

@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val id: Int = 1,
    val scenarioIdx: Int = 1,
    val priceUzs: Int = 3600,
    val year1VolM: Double = 3.6,
    val kpiActualsCsv: String = ",,,,,,"
)

@Entity(tableName = "production_orders")
data class ProductionOrderEntity(
    @PrimaryKey val orderCode: String,
    val productName: String,
    val plannedQty: Int,
    val actualQty: Int,
    val line: String,
    val sortOrder: Long
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey val id: Int,
    val onHand: Double,
    val minimum: Double
)

@Entity(tableName = "quality_batches")
data class QualityBatchEntity(
    @PrimaryKey val batchId: String,
    val productName: String,
    val line: String,
    val qty: Int,
    val rejects: Int,
    val checksCsv: String,
    val measurementsCsv: String,
    val released: Boolean,
    val releasedBy: String,
    val releasedAt: String,
    val poCode: String,
    val usedBomCsv: String,
    val sortOrder: Long
)

@Entity(tableName = "tasks")
data class TaskItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titleKeyIdx: Int? = null,
    val customTitle: String = "",
    val ownerKey: String,
    val dueValue: String,
    val status: Int,
    val priority: Int
)

@Entity(tableName = "hr_positions")
data class HrPositionEntity(
    @PrimaryKey val id: Int,
    val plannedCount: Int,
    val filledCount: Int,
    val salaryM: Double
)

@Entity(tableName = "candidates")
data class CandidateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val positionIdx: Int,
    val interviewTime: String,
    val status: Int
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isDefault: Boolean,
    val toRole: String,
    val topic: String,
    val kind: Int,
    val dueDate: String,
    val body: String,
    val timestamp: String,
    val repliesJson: String
)

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: String,
    val drAccount: String,
    val crAccount: String,
    val amountM: Double,
    val note: String
)

@Entity(tableName = "financial_docs")
data class FinancialDocEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: String,
    val docKind: Int,
    val docNumber: String,
    val amountM: Double
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: String,
    val actorRole: String,
    val actorUsername: String,
    val actionKey: String,
    val details: String
)
