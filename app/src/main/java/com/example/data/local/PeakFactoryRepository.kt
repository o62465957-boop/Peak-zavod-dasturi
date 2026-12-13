package com.example.data.local

import androidx.room.withTransaction
import com.example.domain.PasswordHasher
import com.example.domain.PeakCatalog
import com.example.domain.StrategicBenchmarks
import com.example.domain.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

data class MessageReply(
    val whoRoleKey: String,
    val text: String,
    val timestamp: String
)

sealed interface AuthResult {
    data class Success(val user: UserEntity) : AuthResult
    data class Failure(val errorKey: String) : AuthResult
}

sealed interface OpResult {
    data object Ok : OpResult
    data class Error(val key: String, val detail: String = "") : OpResult
}

class PeakFactoryRepository(
    private val db: PeakFactoryDatabase,
    val prefs: SessionPreferences
) {
    private val userDao = db.userDao()
    private val configDao = db.appConfigDao()
    private val factoryDao = db.factoryDao()
    private val taskDao = db.taskDao()
    private val hrDao = db.hrDao()
    private val msgAuditDao = db.messageAndAuditDao()
    private val accountingDao = db.accountingDao()

    val users: Flow<List<UserEntity>> = userDao.observeAll()
    val config: Flow<AppConfigEntity?> = configDao.observe()
    val orders: Flow<List<ProductionOrderEntity>> = factoryDao.observeOrders()
    val inventory: Flow<List<InventoryItemEntity>> = factoryDao.observeInventory()
    val batches: Flow<List<QualityBatchEntity>> = factoryDao.observeBatches()
    val tasks: Flow<List<TaskItemEntity>> = taskDao.observeAll()
    val hrPositions: Flow<List<HrPositionEntity>> = hrDao.observePositions()
    val candidates: Flow<List<CandidateEntity>> = hrDao.observeCandidates()
    val messages: Flow<List<MessageEntity>> = msgAuditDao.observeMessages()
    val auditLogs: Flow<List<AuditLogEntity>> = msgAuditDao.observeAuditLogs()
    val journalEntries: Flow<List<JournalEntryEntity>> = accountingDao.observeJournalEntries()
    val financialDocs: Flow<List<FinancialDocEntity>> = accountingDao.observeFinancialDocs()

    suspend fun ensureSeeded() {
        db.withTransaction {
            if (userDao.count() == 0) {
                val now = nowStamp()
                val seededUsers = listOf(
                    seedUser("director", "Alisher Karimov", UserRole.CEO, "PeakCeo@2026", now),
                    seedUser("accountant", "Dilshod Tursunov", UserRole.ACCOUNTANT, "PeakAcc@2026", now),
                    seedUser("operations", "Rustam Xolmatov", UserRole.OPERATIONS, "PeakOps@2026", now),
                    seedUser("hr", "Madina Umarova", UserRole.HR, "PeakHr@2026", now),
                    seedUser("quality", "Aziza Karimova", UserRole.QUALITY, "PeakQc@2026", now),
                    seedUser("stats", "Dilnoza Rakhimova", UserRole.STATS, "PeakStat@2026", now),
                    seedUser("employee", "Sardor Toshmatov", UserRole.EMPLOYEE, "PeakEmp@2026", now)
                )
                userDao.insertAllIgnore(seededUsers)
            }
            if (configDao.get() == null) {
                seedOperationalData()
            }
        }
    }

    private fun seedUser(
        username: String,
        fullName: String,
        role: UserRole,
        plainPassword: String,
        createdAt: String
    ): UserEntity {
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashSecret(plainPassword, salt)
        return UserEntity(
            username = username,
            fullName = fullName,
            roleKey = role.key,
            passwordHash = hash,
            salt = salt,
            isActive = true,
            createdAt = createdAt
        )
    }

    private suspend fun seedOperationalData() {
        configDao.upsert(AppConfigEntity())

        factoryDao.insertOrders(
            listOf(
                ProductionOrderEntity("PO-2041", "PEAK Frost 0.5 L PET", 12000, 12000, "2", 1L),
                ProductionOrderEntity("PO-2042", "PEAK Citrus 0.33 L", 9600, 9600, "1", 2L),
                ProductionOrderEntity("PO-2043", "PEAK Berry 1.0 L PET", 6000, 6000, "2", 3L),
                ProductionOrderEntity("PO-2044", "PEAK Zero 0.5 L PET", 8000, 5200, "1", 4L)
            )
        )

        factoryDao.insertInventory(
            listOf(
                InventoryItemEntity(0, 12000.0, 1500.0),
                InventoryItemEntity(1, 1800.0, 2000.0),
                InventoryItemEntity(2, 96.0, 60.0),
                InventoryItemEntity(3, 24000.0, 15000.0),
                InventoryItemEntity(4, 8200.0, 10000.0),
                InventoryItemEntity(5, 31000.0, 20000.0),
                InventoryItemEntity(6, 540.0, 300.0)
            )
        )

        factoryDao.insertBatches(
            listOf(
                QualityBatchEntity(
                    batchId = "PEAK-FROST-20261213-001",
                    productName = "PEAK Frost 0.5 L PET",
                    line = "2",
                    qty = 12000,
                    rejects = 180,
                    checksCsv = "1,1,1,1,0,0",
                    measurementsCsv = "10.6,3.1,4.0,100.2,,",
                    released = false,
                    releasedBy = "",
                    releasedAt = "",
                    poCode = "PO-2041",
                    usedBomCsv = "",
                    sortOrder = 3L
                ),
                QualityBatchEntity(
                    batchId = "PEAK-CITRUS-20261212-002",
                    productName = "PEAK Citrus 0.33 L",
                    line = "1",
                    qty = 9600,
                    rejects = 240,
                    checksCsv = "1,1,1,1,1,1",
                    measurementsCsv = "10.2,3.0,3.9,99.8,,",
                    released = false,
                    releasedBy = "",
                    releasedAt = "",
                    poCode = "PO-2042",
                    usedBomCsv = "",
                    sortOrder = 2L
                ),
                QualityBatchEntity(
                    batchId = "PEAK-BERRY-20261211-001",
                    productName = "PEAK Berry 1.0 L PET",
                    line = "2",
                    qty = 6000,
                    rejects = 310,
                    checksCsv = "1,2,1,1,1,1",
                    measurementsCsv = "11.1,3.8,4.1,100.0,,",
                    released = false,
                    releasedBy = "",
                    releasedAt = "",
                    poCode = "PO-2043",
                    usedBomCsv = "",
                    sortOrder = 1L
                )
            )
        )

        taskDao.insertAll(
            listOf(
                TaskItemEntity(titleKeyIdx = 0, ownerKey = "w0", dueValue = "d0", status = 0, priority = 1),
                TaskItemEntity(titleKeyIdx = 1, ownerKey = "w0", dueValue = "d1", status = 2, priority = 0),
                TaskItemEntity(titleKeyIdx = 2, ownerKey = "w1", dueValue = "d0", status = 3, priority = 0)
            )
        )

        val defaultSalaries = listOf(12.0, 7.0, 6.0, 6.0, 7.0, 4.5, 6.0, 6.0, 6.0)
        hrDao.insertPositions(
            StrategicBenchmarks.hrPlannedCounts.mapIndexed { idx, cnt ->
                HrPositionEntity(id = idx, plannedCount = cnt, filledCount = 0, salaryM = defaultSalaries[idx])
            }
        )

        hrDao.insertCandidates(
            listOf(
                CandidateEntity(name = "Aziza K.", positionIdx = 2, interviewTime = "2026-12-16 10:00", status = 1),
                CandidateEntity(name = "Jasur M.", positionIdx = 5, interviewTime = "2026-12-16 14:30", status = 1),
                CandidateEntity(name = "Dilnoza R.", positionIdx = 8, interviewTime = "2026-12-17 11:00", status = 0),
                CandidateEntity(name = "Sardor T.", positionIdx = 1, interviewTime = "", status = 0)
            )
        )

        msgAuditDao.insertMessage(
            MessageEntity(
                isDefault = true,
                toRole = "stat",
                topic = "rev",
                kind = 0,
                dueDate = "",
                body = "",
                timestamp = "2026-12-13 09:00",
                repliesJson = "[]"
            )
        )
    }

    suspend fun authenticate(username: String, plainPassword: String): AuthResult {
        ensureSeeded()
        val cleanUser = username.trim().lowercase(Locale.ROOT)
        val user = userDao.findByUsername(cleanUser) ?: return AuthResult.Failure("invalid_creds")
        if (!user.isActive) return AuthResult.Failure("account_disabled")
        val ok = PasswordHasher.verifySecret(plainPassword, user.salt, user.passwordHash)
        if (!ok) return AuthResult.Failure("invalid_creds")
        logAction(UserRole.fromKey(user.roleKey), user.username, "l_login", user.username)
        return AuthResult.Success(user)
    }

    suspend fun getUser(username: String): UserEntity? = userDao.findByUsername(username)

    suspend fun changePassword(username: String, currentPwd: String, newPwd: String): OpResult {
        val user = userDao.findByUsername(username) ?: return OpResult.Error("invalid_creds")
        if (!PasswordHasher.verifySecret(currentPwd, user.salt, user.passwordHash)) {
            return OpResult.Error("invalid_creds")
        }
        val newSalt = PasswordHasher.generateSalt()
        val newHash = PasswordHasher.hashSecret(newPwd, newSalt)
        userDao.upsert(user.copy(passwordHash = newHash, salt = newSalt))
        return OpResult.Ok
    }

    suspend fun createUser(
        actorRole: UserRole,
        actorUsername: String,
        username: String,
        fullName: String,
        targetRole: UserRole,
        plainPassword: String
    ): OpResult {
        if (!actorRole.canManageUsers) return OpResult.Error("access_denied")
        val clean = username.trim().lowercase(Locale.ROOT)
        if (clean.isBlank() || fullName.isBlank() || plainPassword.length < 6) {
            return OpResult.Error("password_short")
        }
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashSecret(plainPassword, salt)
        userDao.upsert(
            UserEntity(
                username = clean,
                fullName = fullName.trim(),
                roleKey = targetRole.key,
                passwordHash = hash,
                salt = salt,
                isActive = true,
                createdAt = nowStamp()
            )
        )
        logAction(actorRole, actorUsername, "user_created", "$clean (${targetRole.defaultUsername})")
        return OpResult.Ok
    }

    suspend fun adminResetPassword(
        actorRole: UserRole,
        actorUsername: String,
        targetUsername: String,
        newPlainPassword: String
    ): OpResult {
        if (!actorRole.canManageUsers) return OpResult.Error("access_denied")
        if (newPlainPassword.length < 6) return OpResult.Error("password_short")
        val target = userDao.findByUsername(targetUsername) ?: return OpResult.Error("invalid_creds")
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashSecret(newPlainPassword, salt)
        userDao.upsert(target.copy(passwordHash = hash, salt = salt))
        logAction(actorRole, actorUsername, "reset_pwd", targetUsername)
        return OpResult.Ok
    }

    suspend fun toggleUserActive(
        actorRole: UserRole,
        actorUsername: String,
        targetUsername: String
    ): OpResult {
        if (!actorRole.canManageUsers) return OpResult.Error("access_denied")
        if (targetUsername == actorUsername) return OpResult.Error("access_denied")
        val target = userDao.findByUsername(targetUsername) ?: return OpResult.Error("invalid_creds")
        userDao.upsert(target.copy(isActive = !target.isActive))
        return OpResult.Ok
    }

    suspend fun resetDemoData(actorRole: UserRole, actorUsername: String): OpResult {
        if (!actorRole.canResetDemo) return OpResult.Error("access_denied")
        db.withTransaction {
            factoryDao.clearOrders()
            factoryDao.clearInventory()
            factoryDao.clearBatches()
            taskDao.clear()
            hrDao.clearPositions()
            hrDao.clearCandidates()
            msgAuditDao.clearMessages()
            accountingDao.clearJournalEntries()
            accountingDao.clearFinancialDocs()
            msgAuditDao.clearAuditLogs()
            seedOperationalData()
            logAction(actorRole, actorUsername, "l_reset", "")
        }
        return OpResult.Ok
    }

    suspend fun updateFinanceConfig(
        role: UserRole,
        scenarioIdx: Int? = null,
        priceUzs: Int? = null,
        year1VolM: Double? = null
    ) {
        val current = configDao.get() ?: AppConfigEntity()
        val updated = current.copy(
            scenarioIdx = scenarioIdx ?: current.scenarioIdx,
            priceUzs = if (role.canEditFinance) (priceUzs ?: current.priceUzs) else current.priceUzs,
            year1VolM = if (role.canEditFinance) (year1VolM ?: current.year1VolM) else current.year1VolM
        )
        configDao.upsert(updated)
    }

    suspend fun updateKpiActual(role: UserRole, kpiIdx: Int, rawValue: String) {
        if (!role.canEditGrowthKpis || kpiIdx !in 0..6) return
        val current = configDao.get() ?: AppConfigEntity()
        val parts = current.kpiActualsCsv.split(",").toMutableList()
        while (parts.size < 7) parts.add("")
        parts[kpiIdx] = rawValue
        configDao.upsert(current.copy(kpiActualsCsv = parts.joinToString(",")))
    }

    suspend fun openProductionBatch(
        role: UserRole,
        username: String,
        productIdx: Int,
        line: String,
        rawQty: Int,
        rawRejects: Int
    ): OpResult {
        if (!role.canManageFactory) return OpResult.Error("access_denied")
        val product = PeakCatalog.products.getOrElse(productIdx) { return OpResult.Error("short") }
        val qty = max(100, rawQty)
        val rejects = rawRejects.coerceIn(0, qty)
        val used = product.bomPer1000.map { round1(it * qty / 1000.0) }

        return db.withTransaction {
            val inv = factoryDao.getInventory().sortedBy { it.id }
            var firstShortIdx = -1
            for (i in used.indices) {
                if (used[i] > (inv.getOrNull(i)?.onHand ?: 0.0)) {
                    firstShortIdx = i
                    break
                }
            }
            if (firstShortIdx >= 0) {
                return@withTransaction OpResult.Error("short", "n$firstShortIdx")
            }

            for (i in used.indices) {
                val item = inv[i]
                factoryDao.updateInventoryItem(item.copy(onHand = round1(item.onHand - used[i])))
            }

            val datePart = todayCompact()
            val prefix = "PEAK-${product.code}-$datePart-"
            val existingBatches = factoryDao.getOrders()
            val maxPoNum = existingBatches.maxOfOrNull {
                it.orderCode.removePrefix("PO-").toIntOrNull() ?: 2040
            } ?: 2040
            val poCode = "PO-${maxPoNum + 1}"

            val seqNum = (System.currentTimeMillis() % 900 + 100).toInt()
            val batchId = "$prefix${seqNum.toString().padStart(3, '0')}"
            val sortOrder = System.currentTimeMillis()

            factoryDao.insertOrder(
                ProductionOrderEntity(
                    orderCode = poCode,
                    productName = product.name,
                    plannedQty = qty,
                    actualQty = qty,
                    line = line,
                    sortOrder = sortOrder
                )
            )
            factoryDao.upsertBatch(
                QualityBatchEntity(
                    batchId = batchId,
                    productName = product.name,
                    line = line,
                    qty = qty,
                    rejects = rejects,
                    checksCsv = "0,0,0,0,0,0",
                    measurementsCsv = ",,,,,",
                    released = false,
                    releasedBy = "",
                    releasedAt = "",
                    poCode = poCode,
                    usedBomCsv = used.joinToString(","),
                    sortOrder = sortOrder
                )
            )
            logAction(role, username, "l6", batchId)
            OpResult.Ok
        }
    }

    suspend fun cancelUnreleasedBatch(role: UserRole, username: String, batchId: String): OpResult {
        if (!role.canManageFactory) return OpResult.Error("access_denied")
        return db.withTransaction {
            val batch = factoryDao.getBatch(batchId) ?: return@withTransaction OpResult.Error("access_denied")
            if (batch.released || batch.usedBomCsv.isBlank()) {
                return@withTransaction OpResult.Error("access_denied")
            }
            val used = batch.usedBomCsv.split(",").mapNotNull { it.toDoubleOrNull() }
            val inv = factoryDao.getInventory().sortedBy { it.id }
            for (i in used.indices) {
                inv.getOrNull(i)?.let { item ->
                    factoryDao.updateInventoryItem(item.copy(onHand = round1(item.onHand + used[i])))
                }
            }
            if (batch.poCode.isNotBlank()) factoryDao.deleteOrder(batch.poCode)
            factoryDao.deleteBatch(batchId)
            logAction(role, username, "l8", batchId)
            OpResult.Ok
        }
    }

    suspend fun restockInventory(
        role: UserRole,
        username: String,
        itemId: Int,
        amount: Double,
        itemNameForLog: String
    ): OpResult {
        if (!role.canManageFactory) return OpResult.Error("access_denied")
        if (amount <= 0.0) return OpResult.Ok
        db.withTransaction {
            val item = factoryDao.getInventory().firstOrNull { it.id == itemId } ?: return@withTransaction
            factoryDao.updateInventoryItem(item.copy(onHand = round1(item.onHand + amount)))
            logAction(role, username, "l7", "$itemNameForLog +${round1(amount)}")
        }
        return OpResult.Ok
    }

    suspend fun updateBatchRejects(role: UserRole, batchId: String, rejects: Int) {
        if (!role.canInspectAndReleaseQuality) return
        val batch = factoryDao.getBatch(batchId) ?: return
        if (batch.released) return
        factoryDao.upsertBatch(batch.copy(rejects = rejects.coerceIn(0, batch.qty)))
    }

    suspend fun updateQualityReading(
        role: UserRole,
        batchId: String,
        checkIdx: Int,
        rawReading: String
    ) {
        if (!role.canInspectAndReleaseQuality || checkIdx !in 0..3) return
        val batch = factoryDao.getBatch(batchId) ?: return
        if (batch.released) return

        val checks = parseChecks(batch.checksCsv)
        val measurements = parseMeasurements(batch.measurementsCsv)

        if (rawReading.isBlank()) {
            measurements[checkIdx] = null
            checks[checkIdx] = 0
        } else {
            val num = rawReading.replace(',', '.').toDoubleOrNull() ?: return
            measurements[checkIdx] = num
            val spec = PeakCatalog.specRangeForCheck(batch.productName, checkIdx)
            checks[checkIdx] = if (spec != null && num in spec) 1 else 2
        }

        factoryDao.upsertBatch(
            batch.copy(
                checksCsv = checks.joinToString(","),
                measurementsCsv = measurements.joinToString(",") { it?.toString() ?: "" }
            )
        )
    }

    suspend fun updateQualityToggle(role: UserRole, batchId: String, checkIdx: Int, value: Int) {
        if (!role.canInspectAndReleaseQuality || checkIdx !in 4..5) return
        val batch = factoryDao.getBatch(batchId) ?: return
        if (batch.released) return
        val checks = parseChecks(batch.checksCsv)
        checks[checkIdx] = value.coerceIn(0, 2)
        factoryDao.upsertBatch(batch.copy(checksCsv = checks.joinToString(",")))
    }

    suspend fun releaseBatch(
        role: UserRole,
        username: String,
        signerDisplayName: String,
        batchId: String
    ): OpResult {
        if (!role.canInspectAndReleaseQuality) return OpResult.Error("access_denied")
        val batch = factoryDao.getBatch(batchId) ?: return OpResult.Error("access_denied")
        val checks = parseChecks(batch.checksCsv)
        if (!checks.all { it == 1 }) return OpResult.Error("access_denied")
        factoryDao.upsertBatch(
            batch.copy(
                released = true,
                releasedBy = signerDisplayName,
                releasedAt = nowStamp()
            )
        )
        logAction(role, username, "l2", batchId)
        return OpResult.Ok
    }

    suspend fun createTask(
        role: UserRole,
        username: String,
        title: String,
        ownerKey: String,
        due: String,
        priority: Int
    ): OpResult {
        if (!role.canManageTasks) return OpResult.Error("access_denied")
        val clean = title.trim()
        if (clean.isBlank()) return OpResult.Ok
        taskDao.insert(
            TaskItemEntity(
                titleKeyIdx = null,
                customTitle = clean,
                ownerKey = ownerKey,
                dueValue = due,
                status = 0,
                priority = priority.coerceIn(0, 1)
            )
        )
        logAction(role, username, "l4", clean)
        return OpResult.Ok
    }

    suspend fun advanceTask(role: UserRole, taskId: Long): OpResult {
        val task = taskDao.findById(taskId) ?: return OpResult.Ok
        val nextStatus = task.status + 1
        if (nextStatus > 4) return OpResult.Ok
        val isManagerApproval = nextStatus == 4
        if (isManagerApproval && !role.canManageTasks) return OpResult.Error("access_denied")
        if (!isManagerApproval && role.canManageTasks) return OpResult.Error("access_denied")
        taskDao.update(task.copy(status = nextStatus))
        return OpResult.Ok
    }

    suspend fun returnTask(role: UserRole, username: String, taskId: Long): OpResult {
        if (!role.canManageTasks) return OpResult.Error("access_denied")
        val task = taskDao.findById(taskId) ?: return OpResult.Ok
        if (task.status != 3) return OpResult.Ok
        taskDao.update(task.copy(status = 2))
        logAction(role, username, "l5", task.customTitle)
        return OpResult.Ok
    }

    suspend fun updateHrPosition(
        role: UserRole,
        posId: Int,
        filled: Int? = null,
        salaryM: Double? = null
    ) {
        if (!role.canManageHr) return
        val pos = hrDao.getPositions().firstOrNull { it.id == posId } ?: return
        hrDao.updatePosition(
            pos.copy(
                filledCount = filled?.coerceIn(0, pos.plannedCount) ?: pos.filledCount,
                salaryM = salaryM?.coerceAtLeast(0.0) ?: pos.salaryM
            )
        )
    }

    suspend fun addCandidate(
        role: UserRole,
        username: String,
        name: String,
        positionIdx: Int,
        interviewTime: String
    ): OpResult {
        if (!role.canManageHr) return OpResult.Error("access_denied")
        val clean = name.trim()
        if (clean.isBlank()) return OpResult.Ok
        hrDao.insertCandidate(
            CandidateEntity(
                name = clean,
                positionIdx = positionIdx.coerceIn(0, 8),
                interviewTime = interviewTime.trim(),
                status = 0
            )
        )
        logAction(role, username, "l3", clean)
        return OpResult.Ok
    }

    suspend fun updateCandidateStatus(role: UserRole, candidateId: Long, newStatus: Int) {
        if (!role.canManageHr) return
        db.withTransaction {
            val cand = hrDao.findCandidate(candidateId) ?: return@withTransaction
            val prevStatus = cand.status
            hrDao.updateCandidate(cand.copy(status = newStatus.coerceIn(0, 4)))
            val pos = hrDao.getPositions().firstOrNull { it.id == cand.positionIdx } ?: return@withTransaction
            if (newStatus == 4 && prevStatus != 4 && pos.filledCount < pos.plannedCount) {
                hrDao.updatePosition(pos.copy(filledCount = pos.filledCount + 1))
            } else if (prevStatus == 4 && newStatus != 4 && pos.filledCount > 0) {
                hrDao.updatePosition(pos.copy(filledCount = pos.filledCount - 1))
            }
        }
    }

    suspend fun updateCandidateInterviewTime(role: UserRole, candidateId: Long, time: String) {
        if (!role.canManageHr) return
        val cand = hrDao.findCandidate(candidateId) ?: return
        hrDao.updateCandidate(cand.copy(interviewTime = time))
    }

    suspend fun sendExecutiveMessage(
        role: UserRole,
        username: String,
        toRole: String,
        topic: String,
        kind: Int,
        dueDate: String,
        body: String
    ): OpResult {
        if (!role.canSendExecutiveMessages) return OpResult.Error("access_denied")
        val clean = body.trim()
        if (clean.isBlank()) return OpResult.Ok
        msgAuditDao.insertMessage(
            MessageEntity(
                isDefault = false,
                toRole = toRole,
                topic = topic,
                kind = kind,
                dueDate = dueDate,
                body = clean,
                timestamp = nowStamp(),
                repliesJson = "[]"
            )
        )
        logAction(role, username, "l0", toRole)
        return OpResult.Ok
    }

    suspend fun replyToMessage(
        role: UserRole,
        username: String,
        messageId: Long,
        replyText: String
    ): OpResult {
        if (role == UserRole.CEO) return OpResult.Error("access_denied")
        val clean = replyText.trim()
        if (clean.isBlank()) return OpResult.Ok
        val msg = msgAuditDao.findMessage(messageId) ?: return OpResult.Ok
        val existing = parseReplies(msg.repliesJson).toMutableList()
        if (existing.any { it.whoRoleKey == role.key }) return OpResult.Ok
        existing.add(MessageReply(role.key, clean, nowStamp()))
        msgAuditDao.updateMessage(msg.copy(repliesJson = serializeReplies(existing)))
        logAction(role, username, "l1", "")
        return OpResult.Ok
    }

    suspend fun postJournalEntry(
        role: UserRole,
        username: String,
        drAccount: String,
        crAccount: String,
        amountM: Double,
        note: String
    ): OpResult {
        if (!role.canManageAccounting) return OpResult.Error("access_denied")
        if (drAccount == crAccount || amountM <= 0.0) return OpResult.Ok
        accountingDao.insertJournalEntry(
            JournalEntryEntity(
                timestamp = nowStamp(),
                drAccount = drAccount,
                crAccount = crAccount,
                amountM = amountM,
                note = note.trim()
            )
        )
        logAction(role, username, "l9", "$drAccount/$crAccount")
        return OpResult.Ok
    }

    suspend fun postPayrollAction(
        role: UserRole,
        username: String,
        isAccrual: Boolean,
        noteLabel: String
    ): OpResult {
        if (!role.canManageAccounting) return OpResult.Error("access_denied")
        val payrollTotal = hrDao.getPositions().sumOf { it.plannedCount * it.salaryM }
        if (payrollTotal <= 0.0) return OpResult.Ok
        val dr = if (isAccrual) "9430" else "6710"
        val cr = if (isAccrual) "6710" else "5110"
        accountingDao.insertJournalEntry(
            JournalEntryEntity(
                timestamp = nowStamp(),
                drAccount = dr,
                crAccount = cr,
                amountM = round1(payrollTotal),
                note = noteLabel
            )
        )
        logAction(role, username, "l9", "$dr/$cr")
        return OpResult.Ok
    }

    suspend fun addFinancialDoc(
        role: UserRole,
        username: String,
        docKind: Int,
        docNumber: String,
        amountM: Double
    ): OpResult {
        if (!role.canManageAccounting) return OpResult.Error("access_denied")
        val cleanNo = docNumber.trim()
        if (cleanNo.isBlank()) return OpResult.Ok
        accountingDao.insertFinancialDoc(
            FinancialDocEntity(
                timestamp = nowStamp(),
                docKind = docKind.coerceIn(0, 3),
                docNumber = cleanNo,
                amountM = max(0.0, amountM)
            )
        )
        logAction(role, username, "l10", cleanNo)
        return OpResult.Ok
    }

    suspend fun getConfig(): AppConfigEntity = configDao.get() ?: AppConfigEntity()

    suspend fun applyCloudConfig(
        scenarioIdx: Int,
        priceUzs: Int,
        year1VolM: Double,
        kpiActuals: List<String>
    ) {
        val current = configDao.get() ?: AppConfigEntity()
        val padded = MutableList(7) { idx -> kpiActuals.getOrNull(idx).orEmpty() }
        configDao.upsert(
            current.copy(
                scenarioIdx = scenarioIdx.coerceIn(0, 2),
                priceUzs = priceUzs.coerceIn(3240, 4140),
                year1VolM = year1VolM.coerceIn(2.0, 8.0),
                kpiActualsCsv = padded.joinToString(",")
            )
        )
    }

    suspend fun getBatch(batchId: String): QualityBatchEntity? = factoryDao.getBatch(batchId)

    suspend fun getAllBatches(): List<QualityBatchEntity> = batches.first()

    suspend fun getTask(taskId: Long): TaskItemEntity? = taskDao.findById(taskId)

    suspend fun getAllTasks(): List<TaskItemEntity> = tasks.first()

    suspend fun getLatestJournalEntry(): JournalEntryEntity? = journalEntries.first().firstOrNull()

    suspend fun getLatestAuditLog(): AuditLogEntity? = auditLogs.first().firstOrNull()

    private suspend fun logAction(
        role: UserRole,
        username: String,
        actionKey: String,
        details: String
    ) {
        msgAuditDao.insertAuditLog(
            AuditLogEntity(
                timestamp = nowStamp(),
                actorRole = role.key,
                actorUsername = username,
                actionKey = actionKey,
                details = details
            )
        )
    }

    companion object {
        fun parseChecks(csv: String): MutableList<Int> {
            val list = csv.split(",").map { it.toIntOrNull() ?: 0 }.toMutableList()
            while (list.size < 6) list.add(0)
            return list.take(6).toMutableList()
        }

        fun parseMeasurements(csv: String): MutableList<Double?> {
            val list = csv.split(",").map { it.toDoubleOrNull() }.toMutableList()
            while (list.size < 6) list.add(null)
            return list.take(6).toMutableList()
        }

        fun parseReplies(json: String): List<MessageReply> {
            return try {
                val arr = JSONArray(json)
                (0 until arr.length()).map { i ->
                    val obj = arr.getJSONObject(i)
                    MessageReply(
                        whoRoleKey = obj.optString("w"),
                        text = obj.optString("t"),
                        timestamp = obj.optString("ts")
                    )
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        fun serializeReplies(replies: List<MessageReply>): String {
            val arr = JSONArray()
            replies.forEach { r ->
                arr.put(
                    JSONObject().apply {
                        put("w", r.whoRoleKey)
                        put("t", r.text)
                        put("ts", r.timestamp)
                    }
                )
            }
            return arr.toString()
        }

        private fun round1(v: Double): Double = round(v * 10.0) / 10.0

        private fun nowStamp(): String =
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

        private fun todayCompact(): String =
            SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    }
}
