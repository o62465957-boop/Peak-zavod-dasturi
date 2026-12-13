package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserWorkspaceProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val scenarioIdx: Long = 1L,
    val priceUzs: Long = 3600L,
    val year1VolM: Double = 3.6,
    val kpiActuals: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBatchRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val batchCode: String = "",
    val productName: String = "",
    val line: String = "",
    val qty: Long = 0L,
    val rejects: Long = 0L,
    val released: Boolean = false,
    val releasedBy: String? = null,
    val releasedAt: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudTaskRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val ownerKey: String = "",
    val dueValue: String = "",
    val status: Long = 0L,
    val priority: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudJournalRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val drAccount: String = "",
    val crAccount: String = "",
    val amountM: Double = 0.0,
    val note: String? = null,
    val timestampLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAuditRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val actorRole: String = "",
    val actorUsername: String = "",
    val actionKey: String = "",
    val details: String? = null,
    val timestampLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
