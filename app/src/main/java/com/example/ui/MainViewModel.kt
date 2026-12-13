package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.i18n.Strings
import com.example.data.local.AppConfigEntity
import com.example.data.local.AuditLogEntity
import com.example.data.local.AuthResult
import com.example.data.local.CandidateEntity
import com.example.data.local.FinancialDocEntity
import com.example.data.local.HrPositionEntity
import com.example.data.local.InventoryItemEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.MessageEntity
import com.example.data.local.OpResult
import com.example.data.local.PeakFactoryDatabase
import com.example.data.local.PeakFactoryRepository
import com.example.data.local.ProductionOrderEntity
import com.example.data.local.QualityBatchEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.SessionPrefsState
import com.example.data.local.TaskItemEntity
import com.example.data.local.UserEntity
import com.example.domain.AppLang
import com.example.domain.NavModule
import com.example.domain.PasswordHasher
import com.example.domain.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MainUiState(
    val isReady: Boolean = false,
    val lang: AppLang = AppLang.UZ,
    val darkThemeOverride: Boolean? = null,
    val currentUser: UserEntity? = null,
    val currentRole: UserRole? = null,
    val activeModule: NavModule = NavModule.HOME,
    val isLocked: Boolean = false,
    val rememberSession: Boolean = false,
    val savedUsername: String? = null,
    val hasQuickPin: Boolean = false,
    val biometricEnabled: Boolean = false,
    val timeoutMinutes: Int = 5,
    val authErrorMessage: String? = null,
    val toastMessage: String? = null,
    val taskFilter: String = "all",
    val config: AppConfigEntity = AppConfigEntity(),
    val orders: List<ProductionOrderEntity> = emptyList(),
    val inventory: List<InventoryItemEntity> = emptyList(),
    val batches: List<QualityBatchEntity> = emptyList(),
    val tasks: List<TaskItemEntity> = emptyList(),
    val hrPositions: List<HrPositionEntity> = emptyList(),
    val candidates: List<CandidateEntity> = emptyList(),
    val messages: List<MessageEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val financialDocs: List<FinancialDocEntity> = emptyList(),
    val users: List<UserEntity> = emptyList()
)

private data class SessionRuntimeState(
    val isReady: Boolean = false,
    val currentUser: UserEntity? = null,
    val activeModule: NavModule = NavModule.HOME,
    val isLocked: Boolean = false,
    val authErrorKey: String? = null,
    val toastMessage: String? = null,
    val taskFilter: String = "all"
)

private data class OperationsBundle(
    val config: AppConfigEntity,
    val orders: List<ProductionOrderEntity>,
    val inventory: List<InventoryItemEntity>,
    val batches: List<QualityBatchEntity>,
    val tasks: List<TaskItemEntity>
)

private data class CorporateBundle(
    val hrPositions: List<HrPositionEntity>,
    val candidates: List<CandidateEntity>,
    val messages: List<MessageEntity>,
    val auditLogs: List<AuditLogEntity>,
    val journalEntries: List<JournalEntryEntity>,
    val financialDocs: List<FinancialDocEntity>,
    val users: List<UserEntity>
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = PeakFactoryDatabase.getInstance(application)
    private val prefs = SessionPreferences(application)
    private val repo = PeakFactoryRepository(db, prefs)

    private val runtime = MutableStateFlow(SessionRuntimeState())
    private var lastInteractionMs: Long = System.currentTimeMillis()
    private var latestPrefs: SessionPrefsState = SessionPrefsState()

    private val opsBundle = combine(
        repo.config,
        repo.orders,
        repo.inventory,
        repo.batches,
        repo.tasks
    ) { cfg, ord, inv, bat, tsk ->
        OperationsBundle(
            config = cfg ?: AppConfigEntity(),
            orders = ord,
            inventory = inv,
            batches = bat,
            tasks = tsk
        )
    }

    private val corpBundle = combine(
        repo.hrPositions,
        repo.candidates,
        repo.messages,
        repo.auditLogs,
        repo.journalEntries,
        repo.financialDocs,
        repo.users
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        CorporateBundle(
            hrPositions = arr[0] as List<HrPositionEntity>,
            candidates = arr[1] as List<CandidateEntity>,
            messages = arr[2] as List<MessageEntity>,
            auditLogs = arr[3] as List<AuditLogEntity>,
            journalEntries = arr[4] as List<JournalEntryEntity>,
            financialDocs = arr[5] as List<FinancialDocEntity>,
            users = arr[6] as List<UserEntity>
        )
    }

    val uiState: StateFlow<MainUiState> = combine(
        prefs.state,
        runtime,
        opsBundle,
        corpBundle
    ) { prefState, rt, ops, corp ->
        latestPrefs = prefState
        val lang = AppLang.fromIndex(prefState.langIdx)
        val role = rt.currentUser?.let { UserRole.fromKey(it.roleKey) }
        val resolvedModule = if (role != null) {
            if (rt.activeModule in role.allowedModules) rt.activeModule else role.allowedModules.first()
        } else {
            NavModule.HOME
        }
        // Keep currentUser synced with DB updates (e.g. password change or active toggle)
        val syncedUser = rt.currentUser?.let { cur ->
            corp.users.firstOrNull { it.username == cur.username } ?: cur
        }
        MainUiState(
            isReady = rt.isReady,
            lang = lang,
            darkThemeOverride = prefState.darkModeOverride,
            currentUser = syncedUser,
            currentRole = role,
            activeModule = resolvedModule,
            isLocked = rt.isLocked,
            rememberSession = prefState.rememberSession,
            savedUsername = prefState.savedUsername,
            hasQuickPin = !prefState.quickPinHash.isNullOrBlank(),
            biometricEnabled = prefState.biometricEnabled,
            timeoutMinutes = prefState.timeoutMinutes,
            authErrorMessage = rt.authErrorKey?.let { Strings.get(it, lang) },
            toastMessage = rt.toastMessage,
            taskFilter = rt.taskFilter,
            config = ops.config,
            orders = ops.orders,
            inventory = ops.inventory,
            batches = ops.batches,
            tasks = ops.tasks,
            hrPositions = corp.hrPositions,
            candidates = corp.candidates,
            messages = corp.messages,
            auditLogs = corp.auditLogs,
            journalEntries = corp.journalEntries,
            financialDocs = corp.financialDocs,
            users = corp.users
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            val p = prefs.state.first()
            latestPrefs = p
            var restoredUser: UserEntity? = null
            var locked = false
            if (p.rememberSession && !p.savedUsername.isNullOrBlank()) {
                val u = repo.getUser(p.savedUsername)
                if (u != null && u.isActive) {
                    restoredUser = u
                    val elapsedMs = System.currentTimeMillis() - p.lastActiveEpochMs
                    val timeoutMs = p.timeoutMinutes * 60_000L
                    locked = p.sessionLocked || (p.lastActiveEpochMs > 0L && elapsedMs >= timeoutMs)
                }
            }
            val role = restoredUser?.let { UserRole.fromKey(it.roleKey) }
            runtime.value = SessionRuntimeState(
                isReady = true,
                currentUser = restoredUser,
                activeModule = role?.allowedModules?.first() ?: NavModule.HOME,
                isLocked = locked
            )
            lastInteractionMs = System.currentTimeMillis()
        }

        // Session inactivity timeout watchdog
        viewModelScope.launch {
            while (isActive) {
                delay(15_000L)
                val rt = runtime.value
                if (rt.currentUser != null && !rt.isLocked) {
                    val timeoutMs = latestPrefs.timeoutMinutes * 60_000L
                    if (System.currentTimeMillis() - lastInteractionMs >= timeoutMs) {
                        lockSession()
                    }
                }
            }
        }
    }

    fun recordActivity() {
        lastInteractionMs = System.currentTimeMillis()
        if (runtime.value.currentUser != null && !runtime.value.isLocked) {
            viewModelScope.launch {
                prefs.touchActivity(lastInteractionMs)
            }
        }
    }

    fun setLanguage(lang: AppLang) {
        viewModelScope.launch { prefs.setLanguage(lang.ordinal) }
    }

    fun toggleTheme(currentlyDark: Boolean) {
        viewModelScope.launch { prefs.setDarkModeOverride(!currentlyDark) }
    }

    fun selectModule(module: NavModule) {
        recordActivity()
        val role = uiState.value.currentRole ?: return
        if (module !in role.allowedModules) {
            showLocalizedToast("access_denied")
            return
        }
        runtime.value = runtime.value.copy(activeModule = module)
    }

    fun clearAuthError() {
        runtime.value = runtime.value.copy(authErrorKey = null)
    }

    fun clearToast() {
        runtime.value = runtime.value.copy(toastMessage = null)
    }

    fun login(username: String, password: String, rememberSession: Boolean) {
        viewModelScope.launch {
            when (val res = repo.authenticate(username, password)) {
                is AuthResult.Success -> {
                    val role = UserRole.fromKey(res.user.roleKey)
                    lastInteractionMs = System.currentTimeMillis()
                    prefs.saveLoginSession(res.user.username, rememberSession, lastInteractionMs)
                    runtime.value = runtime.value.copy(
                        currentUser = res.user,
                        activeModule = role.allowedModules.first(),
                        isLocked = false,
                        authErrorKey = null
                    )
                }
                is AuthResult.Failure -> {
                    runtime.value = runtime.value.copy(authErrorKey = res.errorKey)
                }
            }
        }
    }

    fun quickUnlockWithRememberedAccount(password: String) {
        val saved = uiState.value.savedUsername ?: return
        login(saved, password, rememberSession = true)
    }

    fun unlockWithPin(pin: String) {
        val hash = latestPrefs.quickPinHash ?: return
        if (PasswordHasher.hashPin(pin) == hash) {
            viewModelScope.launch {
                val saved = latestPrefs.savedUsername
                if (runtime.value.currentUser == null && !saved.isNullOrBlank()) {
                    val u = repo.getUser(saved)
                    if (u != null && u.isActive) {
                        val role = UserRole.fromKey(u.roleKey)
                        lastInteractionMs = System.currentTimeMillis()
                        prefs.setLocked(false, lastInteractionMs)
                        runtime.value = runtime.value.copy(
                            currentUser = u,
                            activeModule = role.allowedModules.first(),
                            isLocked = false,
                            authErrorKey = null
                        )
                        return@launch
                    }
                }
                lastInteractionMs = System.currentTimeMillis()
                prefs.setLocked(false, lastInteractionMs)
                runtime.value = runtime.value.copy(isLocked = false, authErrorKey = null)
            }
        } else {
            runtime.value = runtime.value.copy(authErrorKey = "invalid_pin")
        }
    }

    fun unlockViaBiometricSuccess() {
        viewModelScope.launch {
            val saved = latestPrefs.savedUsername
            if (runtime.value.currentUser == null && !saved.isNullOrBlank()) {
                val u = repo.getUser(saved)
                if (u != null && u.isActive) {
                    val role = UserRole.fromKey(u.roleKey)
                    lastInteractionMs = System.currentTimeMillis()
                    prefs.setLocked(false, lastInteractionMs)
                    runtime.value = runtime.value.copy(
                        currentUser = u,
                        activeModule = role.allowedModules.first(),
                        isLocked = false,
                        authErrorKey = null
                    )
                    return@launch
                }
            }
            lastInteractionMs = System.currentTimeMillis()
            prefs.setLocked(false, lastInteractionMs)
            runtime.value = runtime.value.copy(isLocked = false, authErrorKey = null)
        }
    }

    fun lockSession() {
        if (runtime.value.currentUser == null) return
        viewModelScope.launch {
            prefs.setLocked(true, System.currentTimeMillis())
            runtime.value = runtime.value.copy(isLocked = true, authErrorKey = null)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            prefs.clearSession()
            runtime.value = SessionRuntimeState(isReady = true)
        }
    }

    fun setupQuickUnlock(pin: String?, biometricEnabled: Boolean) {
        viewModelScope.launch {
            val pinHash = pin?.takeIf { it.length == 4 }?.let { PasswordHasher.hashPin(it) }
            prefs.setQuickPin(pinHash, biometricEnabled)
            showLocalizedToast("pin_saved")
        }
    }

    fun setTimeoutMinutes(minutes: Int) {
        viewModelScope.launch { prefs.setTimeoutMinutes(minutes) }
    }

    fun changePassword(currentPwd: String, newPwd: String, confirmPwd: String) {
        val user = uiState.value.currentUser ?: return
        if (newPwd.length < 6) {
            showLocalizedToast("password_short")
            return
        }
        if (newPwd != confirmPwd) {
            showLocalizedToast("password_mismatch")
            return
        }
        viewModelScope.launch {
            when (val res = repo.changePassword(user.username, currentPwd, newPwd)) {
                OpResult.Ok -> showLocalizedToast("password_updated")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    fun createUser(username: String, fullName: String, role: UserRole, password: String) {
        val actor = uiState.value.currentUser ?: return
        val actorRole = uiState.value.currentRole ?: return
        viewModelScope.launch {
            when (val res = repo.createUser(actorRole, actor.username, username, fullName, role, password)) {
                OpResult.Ok -> showLocalizedToast("user_created")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    fun adminResetPassword(targetUsername: String, newPassword: String) {
        val actor = uiState.value.currentUser ?: return
        val actorRole = uiState.value.currentRole ?: return
        viewModelScope.launch {
            when (val res = repo.adminResetPassword(actorRole, actor.username, targetUsername, newPassword)) {
                OpResult.Ok -> showLocalizedToast("password_updated")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    fun toggleUserActive(targetUsername: String) {
        val actor = uiState.value.currentUser ?: return
        val actorRole = uiState.value.currentRole ?: return
        viewModelScope.launch {
            repo.toggleUserActive(actorRole, actor.username, targetUsername)
        }
    }

    fun resetDemoData() {
        val actor = uiState.value.currentUser ?: return
        val actorRole = uiState.value.currentRole ?: return
        viewModelScope.launch {
            when (val res = repo.resetDemoData(actorRole, actor.username)) {
                OpResult.Ok -> showLocalizedToast("l_reset")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    // Finance & Growth
    fun setScenario(index: Int) {
        recordActivity()
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch { repo.updateFinanceConfig(role, scenarioIdx = index) }
    }

    fun setPrice(price: Int) {
        recordActivity()
        val role = uiState.value.currentRole ?: return
        if (!role.canEditFinance) return
        viewModelScope.launch { repo.updateFinanceConfig(role, priceUzs = price) }
    }

    fun setYear1Vol(vol: Double) {
        recordActivity()
        val role = uiState.value.currentRole ?: return
        if (!role.canEditFinance) return
        viewModelScope.launch { repo.updateFinanceConfig(role, year1VolM = vol) }
    }

    fun updateKpiActual(index: Int, value: String) {
        recordActivity()
        val role = uiState.value.currentRole ?: return
        if (!role.canEditGrowthKpis) return
        viewModelScope.launch { repo.updateKpiActual(role, index, value) }
    }

    // Factory & Inventory
    fun openProductionBatch(productIdx: Int, line: String, qty: Int, rejects: Int) {
        recordActivity()
        val user = uiState.value.currentUser ?: return
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch {
            when (val res = repo.openProductionBatch(role, user.username, productIdx, line, qty, rejects)) {
                OpResult.Ok -> showLocalizedToast("l6")
                is OpResult.Error -> {
                    val lang = uiState.value.lang
                    val msg = if (res.detail.isNotBlank()) {
                        "${Strings.get(res.key, lang)}: ${Strings.get(res.detail, lang)}"
                    } else {
                        Strings.get(res.key, lang)
                    }
                    runtime.value = runtime.value.copy(toastMessage = msg)
                }
            }
        }
    }

    fun cancelUnreleasedBatch(batchId: String) {
        recordActivity()
        val user = uiState.value.currentUser ?: return
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch {
            when (val res = repo.cancelUnreleasedBatch(role, user.username, batchId)) {
                OpResult.Ok -> showLocalizedToast("l8")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    fun restockInventory(itemId: Int, amount: Double) {
        recordActivity()
        val user = uiState.value.currentUser ?: return
        val role = uiState.value.currentRole ?: return
        val lang = uiState.value.lang
        val itemName = Strings.get("n$itemId", lang)
        viewModelScope.launch {
            when (val res = repo.restockInventory(role, user.username, itemId, amount, itemName)) {
                OpResult.Ok -> showLocalizedToast("l7")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    // Quality Control
    fun updateBatchRejects(batchId: String, rejects: Int) {
        recordActivity()
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch { repo.updateBatchRejects(role, batchId, rejects) }
    }

    fun updateQualityReading(batchId: String, checkIdx: Int, reading: String) {
        recordActivity()
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch { repo.updateQualityReading(role, batchId, checkIdx, reading) }
    }

    fun updateQualityToggle(batchId: String, checkIdx: Int, value: Int) {
        recordActivity()
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch { repo.updateQualityToggle(role, batchId, checkIdx, value) }
    }

    fun releaseBatch(batchId: String) {
        recordActivity()
        val user = uiState.value.currentUser ?: return
        val role = uiState.value.currentRole ?: return
        val lang = uiState.value.lang
        val signer = "${user.fullName} (${Strings.get(role.labelKey, lang)})"
        viewModelScope.launch {
            when (val res = repo.releaseBatch(role, user.username, signer, batchId)) {
                OpResult.Ok -> {
                    runtime.value = runtime.value.copy(
                        toastMessage = "${Strings.get("s0", lang)}: $batchId"
                    )
                }
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    // Tasks
    fun setTaskFilter(filter: String) {
        recordActivity()
        runtime.value = runtime.value.copy(taskFilter = filter)
    }

    fun createTask(title: String, ownerKey: String, due: String, priority: Int) {
        recordActivity()
        val user = uiState.value.currentUser ?: return
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch {
            when (val res = repo.createTask(role, user.username, title, ownerKey, due, priority)) {
                OpResult.Ok -> showLocalizedToast("l4")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    fun advanceTask(taskId: Long) {
        recordActivity()
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch { repo.advanceTask(role, taskId) }
    }

    fun returnTask(taskId: Long) {
        recordActivity()
        val user = uiState.value.currentUser ?: return
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch {
            when (val res = repo.returnTask(role, user.username, taskId)) {
                OpResult.Ok -> showLocalizedToast("l5")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    // HR
    fun updateHrPosition(posId: Int, filled: Int? = null, salaryM: Double? = null) {
        recordActivity()
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch { repo.updateHrPosition(role, posId, filled, salaryM) }
    }

    fun addCandidate(name: String, posIdx: Int, interviewTime: String) {
        recordActivity()
        val user = uiState.value.currentUser ?: return
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch {
            when (val res = repo.addCandidate(role, user.username, name, posIdx, interviewTime)) {
                OpResult.Ok -> showLocalizedToast("l3")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    fun updateCandidateStatus(candidateId: Long, status: Int) {
        recordActivity()
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch { repo.updateCandidateStatus(role, candidateId, status) }
    }

    fun updateCandidateInterview(candidateId: Long, time: String) {
        recordActivity()
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch { repo.updateCandidateInterviewTime(role, candidateId, time) }
    }

    // Messages
    fun sendExecutiveMessage(toRole: String, topic: String, kind: Int, dueDate: String, body: String) {
        recordActivity()
        val user = uiState.value.currentUser ?: return
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch {
            when (val res = repo.sendExecutiveMessage(role, user.username, toRole, topic, kind, dueDate, body)) {
                OpResult.Ok -> showLocalizedToast("l0")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    fun replyToMessage(messageId: Long, replyText: String) {
        recordActivity()
        val user = uiState.value.currentUser ?: return
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch {
            when (val res = repo.replyToMessage(role, user.username, messageId, replyText)) {
                OpResult.Ok -> showLocalizedToast("l1")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    // Accounting
    fun postJournalEntry(dr: String, cr: String, amountM: Double, note: String) {
        recordActivity()
        val user = uiState.value.currentUser ?: return
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch {
            when (val res = repo.postJournalEntry(role, user.username, dr, cr, amountM, note)) {
                OpResult.Ok -> showLocalizedToast("l9")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    fun postPayrollAction(isAccrual: Boolean) {
        recordActivity()
        val user = uiState.value.currentUser ?: return
        val role = uiState.value.currentRole ?: return
        val label = Strings.get("tp_pay", uiState.value.lang)
        viewModelScope.launch {
            when (val res = repo.postPayrollAction(role, user.username, isAccrual, label)) {
                OpResult.Ok -> showLocalizedToast("l9")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    fun addFinancialDoc(kind: Int, docNo: String, amountM: Double) {
        recordActivity()
        val user = uiState.value.currentUser ?: return
        val role = uiState.value.currentRole ?: return
        viewModelScope.launch {
            when (val res = repo.addFinancialDoc(role, user.username, kind, docNo, amountM)) {
                OpResult.Ok -> showLocalizedToast("l10")
                is OpResult.Error -> showLocalizedToast(res.key)
            }
        }
    }

    private fun showLocalizedToast(key: String) {
        val msg = Strings.get(key, uiState.value.lang)
        runtime.value = runtime.value.copy(toastMessage = msg)
    }
}
