package com.example.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Offline-safe: when [db] is null (Firebase not configured) every operation is a no-op,
 * so the app works purely on the local Room database.
 */
class CloudSyncRepository(
    private val db: FirebaseFirestore? = null,
    private val auth: FirebaseAuth? = null
) {

    private fun requireUserId(): String {
        return auth?.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun isSafeDocId(id: String): Boolean =
        id.length in 1..128 && id.matches(Regex("^[a-zA-Z0-9_\\-]+$"))

    fun observeWorkspaceProfile(userId: String): Flow<UserWorkspaceProfile?> = flow {
        val db = this.db ?: return@flow
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserWorkspaceProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeBatches(userId: String): Flow<List<CloudBatchRecord>> = flow {
        val db = this.db ?: return@flow
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/batches"
        emitAll(
            db.collection("users").document(uid).collection("batches")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudBatchRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTasks(userId: String): Flow<List<CloudTaskRecord>> = flow {
        val db = this.db ?: return@flow
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/tasks"
        emitAll(
            db.collection("users").document(uid).collection("tasks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudTaskRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeJournalEntries(userId: String): Flow<List<CloudJournalRecord>> = flow {
        val db = this.db ?: return@flow
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/journalEntries"
        emitAll(
            db.collection("users").document(uid).collection("journalEntries")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudJournalRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAuditLogs(userId: String): Flow<List<CloudAuditRecord>> = flow {
        val db = this.db ?: return@flow
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/auditLogs"
        emitAll(
            db.collection("users").document(uid).collection("auditLogs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudAuditRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureWorkspaceProfile(
        displayName: String,
        email: String?,
        scenarioIdx: Int,
        priceUzs: Int,
        year1VolM: Double,
        kpiActuals: List<String>
    ): Result<Unit> {
        if (db == null) return Result.success(Unit)
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val cleanName = displayName.trim().ifBlank { "PEAK Operator" }.take(100)
                val cleanEmail = email?.trim()?.takeIf { it.isNotBlank() }?.take(160)
                val safeKpis = kpiActuals.take(7).map { it.take(32) }
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "scenarioIdx" to scenarioIdx.coerceIn(0, 2),
                    "priceUzs" to priceUzs.coerceIn(3240, 4140),
                    "year1VolM" to year1VolM.coerceIn(2.0, 8.0),
                    "kpiActuals" to safeKpis,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateFinanceAndKpis(
        displayName: String,
        email: String?,
        scenarioIdx: Int,
        priceUzs: Int,
        year1VolM: Double,
        kpiActuals: List<String>
    ): Result<Unit> {
        if (db == null) return Result.success(Unit)
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            val cleanName = displayName.trim().ifBlank { "PEAK Operator" }.take(100)
            val cleanEmail = email?.trim()?.takeIf { it.isNotBlank() }?.take(160)
            val safeKpis = kpiActuals.take(7).map { it.take(32) }
            val clampedScenario = scenarioIdx.coerceIn(0, 2)
            val clampedPrice = priceUzs.coerceIn(3240, 4140)
            val clampedVol = year1VolM.coerceIn(2.0, 8.0)

            if (snap.exists()) {
                val updates = mapOf(
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "scenarioIdx" to clampedScenario,
                    "priceUzs" to clampedPrice,
                    "year1VolM" to clampedVol,
                    "kpiActuals" to safeKpis,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "scenarioIdx" to clampedScenario,
                    "priceUzs" to clampedPrice,
                    "year1VolM" to clampedVol,
                    "kpiActuals" to safeKpis,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertOrReleaseBatch(
        batchId: String,
        productName: String,
        line: String,
        qty: Int,
        rejects: Int,
        released: Boolean,
        releasedBy: String?,
        releasedAt: String?
    ): Result<Unit> {
        if (db == null) return Result.success(Unit)
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}/batches/$batchId"
        return try {
            val uid = requireUserId()
            val safeId = batchId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            require(isSafeDocId(safeId)) { "Invalid batch document ID" }
            val docRef = db.collection("users").document(uid).collection("batches").document(safeId)
            docPath = docRef.path

            val safeQty = qty.coerceIn(100, 10_000_000)
            val safeRejects = rejects.coerceIn(0, safeQty)
            val snap = docRef.get().await()

            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "batchCode" to batchId.take(64),
                    "productName" to productName.trim().ifBlank { "PEAK Beverage" }.take(80),
                    "line" to line.trim().ifBlank { "1" }.take(16),
                    "qty" to safeQty,
                    "rejects" to safeRejects,
                    "released" to released,
                    "releasedBy" to releasedBy?.trim()?.takeIf { it.isNotBlank() }?.take(100),
                    "releasedAt" to releasedAt?.trim()?.takeIf { it.isNotBlank() }?.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val alreadyReleased = snap.getBoolean("released") == true
                if (!alreadyReleased) {
                    val updates = mapOf(
                        "rejects" to safeRejects,
                        "released" to released,
                        "releasedBy" to releasedBy?.trim()?.takeIf { it.isNotBlank() }?.take(100),
                        "releasedAt" to releasedAt?.trim()?.takeIf { it.isNotBlank() }?.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    docRef.update(updates).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteUnreleasedBatch(batchId: String): Result<Unit> {
        if (db == null) return Result.success(Unit)
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}/batches/$batchId"
        return try {
            val uid = requireUserId()
            val safeId = batchId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            val docRef = db.collection("users").document(uid).collection("batches").document(safeId)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (snap.exists() && snap.getBoolean("released") != true) {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertTask(
        localTaskId: Long,
        title: String,
        ownerKey: String,
        dueValue: String,
        status: Int,
        priority: Int
    ): Result<Unit> {
        if (db == null) return Result.success(Unit)
        val docId = "task_$localTaskId"
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}/tasks/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("tasks").document(docId)
            docPath = docRef.path
            val snap = docRef.get().await()
            val safeStatus = status.coerceIn(0, 4)
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "status" to safeStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "title" to title.trim().ifBlank { "Factory Task" }.take(160),
                    "ownerKey" to ownerKey.trim().ifBlank { "w0" }.take(24),
                    "dueValue" to dueValue.trim().ifBlank { "d0" }.take(32),
                    "status" to safeStatus,
                    "priority" to priority.coerceIn(0, 1),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createJournalEntry(
        entryKey: String,
        drAccount: String,
        crAccount: String,
        amountM: Double,
        note: String?,
        timestampLabel: String
    ): Result<Unit> {
        if (db == null) return Result.success(Unit)
        val docId = entryKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}/journalEntries/$docId"
        return try {
            val uid = requireUserId()
            require(drAccount != crAccount) { "Debit and credit accounts must differ" }
            require(amountM > 0.0 && amountM <= 1_000_000.0) { "Amount out of bounds" }
            val docRef = db.collection("users").document(uid).collection("journalEntries").document(docId)
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "drAccount" to drAccount.trim().take(8),
                "crAccount" to crAccount.trim().take(8),
                "amountM" to amountM,
                "note" to note?.trim()?.takeIf { it.isNotBlank() }?.take(200),
                "timestampLabel" to timestampLabel.trim().ifBlank { "now" }.take(32),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun appendAuditLog(
        logKey: String,
        actorRole: String,
        actorUsername: String,
        actionKey: String,
        details: String?,
        timestampLabel: String
    ): Result<Unit> {
        if (db == null) return Result.success(Unit)
        val docId = logKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}/auditLogs/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("auditLogs").document(docId)
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "actorRole" to actorRole.trim().ifBlank { "system" }.take(24),
                "actorUsername" to actorUsername.trim().ifBlank { "system" }.take(64),
                "actionKey" to actionKey.trim().ifBlank { "event" }.take(32),
                "details" to details?.trim()?.takeIf { it.isNotBlank() }?.take(200),
                "timestampLabel" to timestampLabel.trim().ifBlank { "now" }.take(32),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
