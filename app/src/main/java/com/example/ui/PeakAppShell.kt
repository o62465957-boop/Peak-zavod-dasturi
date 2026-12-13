package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.Strings
import com.example.core.security.BiometricHelper
import com.example.domain.AppLang
import com.example.domain.NavModule
import com.example.domain.UserRole
import com.example.ui.components.ChangePasswordDialog
import com.example.ui.components.LanguagePillSwitcher
import com.example.ui.components.PinSetupDialog
import com.example.ui.components.UserManagementDialog
import com.example.ui.screens.AccountingScreen
import com.example.ui.screens.FactoryScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.GrowthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HrScreen
import com.example.ui.screens.IdeasScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.QualityScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.LocalPeakColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeakAppShell(
    state: MainUiState,
    isDarkTheme: Boolean,
    viewModel: MainViewModel,
    onGoogleSignOut: () -> Unit = {}
) {
    val lang = state.lang
    val peak = LocalPeakColors.current
    val role = state.currentRole ?: return
    val user = state.currentUser ?: return
    val allowed = role.allowedModules
    val primaryLanding = allowed.first()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    var isRefreshing by remember { mutableStateOf(false) }
    var showProfileMenu by remember { mutableStateOf(false) }
    var showChangePwd by remember { mutableStateOf(false) }
    var showPinSetup by remember { mutableStateOf(false) }
    var showUserMgmt by remember { mutableStateOf(false) }
    var showTimeoutDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = state.activeModule != primaryLanding) {
        viewModel.selectModule(primaryLanding)
    }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val drawerContent: @Composable () -> Unit = {
        ModalDrawerSheet(
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF08344F)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.peak_icon_fg),
                            contentDescription = "PEAK Logo"
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            "PEAK FACTORY OS",
                            style = MaterialTheme.typography.titleMedium,
                            color = peak.navy
                        )
                        Text(
                            "${user.fullName} · ${Strings.get(role.labelKey, lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = peak.muted
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(Modifier.height(6.dp))

                allowed.forEach { mod ->
                    NavigationDrawerItem(
                        selected = mod == state.activeModule,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.selectModule(mod)
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(iconForModule(mod), contentDescription = null) },
                        label = { Text(Strings.get(mod.labelKey, lang)) },
                        modifier = Modifier.testTag("drawer_${mod.routeKey}")
                    )
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LanguagePillSwitcher(current = lang, onSelect = viewModel::setLanguage)
                    IconButton(onClick = { viewModel.toggleTheme(isDarkTheme) }) {
                        Icon(
                            if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Theme"
                        )
                    }
                }
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = drawerContent,
        modifier = Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitPointerEvent(PointerEventPass.Initial)
                    viewModel.recordActivity()
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 640.dp
            val bottomTabs = remember(allowed) {
                if (allowed.size <= 4) allowed else allowed.take(4)
            }
            val showMoreTab = allowed.size > 4

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        tonalElevation = 1.dp
                    ) {
                        Column(modifier = Modifier.statusBarsPadding()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (!isWide) {
                                        IconButton(
                                            onClick = { scope.launch { drawerState.open() } },
                                            modifier = Modifier.testTag("open_drawer_button")
                                        ) {
                                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                                        }
                                    }
                                    Surface(
                                        modifier = Modifier.size(34.dp),
                                        shape = RoundedCornerShape(9.dp),
                                        color = Color(0xFF08344F)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.peak_icon_fg),
                                            contentDescription = null
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "PEAK FACTORY OS",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = peak.navy,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${Strings.get(role.labelKey, lang)} · @${user.username}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = peak.muted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = if (state.cloudSynced) Icons.Default.CloudDone else Icons.Default.CloudSync,
                                    contentDescription = if (state.cloudSynced) {
                                        Strings.get("cloud_synced", lang)
                                    } else {
                                        Strings.get("cloud_syncing", lang)
                                    },
                                    tint = if (state.cloudSyncError != null) {
                                        peak.bad
                                    } else if (state.cloudSynced) {
                                        peak.ok
                                    } else {
                                        peak.muted
                                    },
                                    modifier = Modifier
                                        .size(18.dp)
                                        .padding(end = 2.dp)
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (isWide) {
                                        LanguagePillSwitcher(
                                            current = lang,
                                            onSelect = viewModel::setLanguage
                                        )
                                    } else {
                                        TextButton(
                                            onClick = {
                                                val next = AppLang.fromIndex((lang.ordinal + 1) % AppLang.entries.size)
                                                viewModel.setLanguage(next)
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp)
                                        ) {
                                            Text(lang.label, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    IconButton(
                                        onClick = { viewModel.toggleTheme(isDarkTheme) },
                                        modifier = Modifier.testTag("theme_toggle_button")
                                    ) {
                                        Icon(
                                            if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                            contentDescription = "Theme"
                                        )
                                    }
                                    Box {
                                        IconButton(
                                            onClick = { showProfileMenu = true },
                                            modifier = Modifier.testTag("security_menu_button")
                                        ) {
                                            Icon(Icons.Default.Security, contentDescription = Strings.get("security_profile", lang))
                                        }
                                        DropdownMenu(
                                            expanded = showProfileMenu,
                                            onDismissRequest = { showProfileMenu = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text(Strings.get("change_password", lang)) },
                                                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                                                onClick = {
                                                    showProfileMenu = false
                                                    showChangePwd = true
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(Strings.get("set_pin", lang)) },
                                                leadingIcon = { Icon(Icons.Default.Pin, contentDescription = null) },
                                                onClick = {
                                                    showProfileMenu = false
                                                    showPinSetup = true
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("${Strings.get("timeout_setting", lang)} (${state.timeoutMinutes} ${Strings.get("minutes", lang)})") },
                                                leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null) },
                                                onClick = {
                                                    showProfileMenu = false
                                                    showTimeoutDialog = true
                                                }
                                            )
                                            if (role.canManageUsers) {
                                                DropdownMenuItem(
                                                    text = { Text(Strings.get("user_mgmt", lang)) },
                                                    leadingIcon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
                                                    onClick = {
                                                        showProfileMenu = false
                                                        showUserMgmt = true
                                                    }
                                                )
                                            }
                                            HorizontalDivider()
                                            DropdownMenuItem(
                                                text = { Text(Strings.get("lock_now", lang)) },
                                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                                onClick = {
                                                    showProfileMenu = false
                                                    viewModel.lockSession()
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(Strings.get("sign_out", lang)) },
                                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
                                                onClick = {
                                                    showProfileMenu = false
                                                    viewModel.signOut()
                                                }
                                            )
                                            if (state.googleEmail.isNotBlank()) {
                                                DropdownMenuItem(
                                                    text = {
                                                        Column {
                                                            Text(Strings.get("sign_out_google", lang))
                                                            Text(
                                                                state.googleEmail,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = peak.muted
                                                            )
                                                        }
                                                    },
                                                    leadingIcon = { Icon(Icons.Default.CloudDone, contentDescription = null) },
                                                    onClick = {
                                                        showProfileMenu = false
                                                        onGoogleSignOut()
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = peak.border.copy(alpha = 0.45f))
                        }
                    }
                },
                bottomBar = {
                    if (!isWide) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            bottomTabs.forEach { mod ->
                                NavigationBarItem(
                                    selected = mod == state.activeModule,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.selectModule(mod)
                                    },
                                    icon = { Icon(iconForModule(mod), contentDescription = Strings.get(mod.labelKey, lang)) },
                                    label = {
                                        Text(
                                            text = Strings.get(mod.labelKey, lang),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${mod.routeKey}")
                                )
                            }
                            if (showMoreTab) {
                                val inOverflow = state.activeModule !in bottomTabs
                                NavigationBarItem(
                                    selected = inOverflow,
                                    onClick = { scope.launch { drawerState.open() } },
                                    icon = { Icon(Icons.Default.MoreHoriz, contentDescription = Strings.get("more", lang)) },
                                    label = { Text(Strings.get("more", lang), maxLines = 1) },
                                    modifier = Modifier.testTag("nav_more")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWide) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier.verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                allowed.forEach { mod ->
                                    NavigationRailItem(
                                        selected = mod == state.activeModule,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            viewModel.selectModule(mod)
                                        },
                                        icon = { Icon(iconForModule(mod), contentDescription = Strings.get(mod.labelKey, lang)) },
                                        label = {
                                            Text(
                                                Strings.get(mod.labelKey, lang),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    PullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = {
                            scope.launch {
                                isRefreshing = true
                                viewModel.recordActivity()
                                delay(350L)
                                isRefreshing = false
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            AnimatedContent(
                                targetState = state.activeModule,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "moduleContent",
                                modifier = Modifier.widthIn(max = 880.dp)
                            ) { module ->
                                when (module) {
                                    NavModule.HOME -> HomeScreen(
                                        state = state,
                                        onSelectScenario = viewModel::setScenario,
                                        onResetDemo = viewModel::resetDemoData
                                    )
                                    NavModule.FINANCE -> FinanceScreen(
                                        state = state,
                                        onSelectScenario = viewModel::setScenario,
                                        onPriceChange = viewModel::setPrice,
                                        onVolumeChange = viewModel::setYear1Vol
                                    )
                                    NavModule.GROWTH -> GrowthScreen(
                                        state = state,
                                        onUpdateKpi = viewModel::updateKpiActual
                                    )
                                    NavModule.FACTORY -> FactoryScreen(
                                        state = state,
                                        onOpenBatch = viewModel::openProductionBatch,
                                        onRestock = viewModel::restockInventory
                                    )
                                    NavModule.QUALITY -> QualityScreen(
                                        state = state,
                                        onOpenBatch = viewModel::openProductionBatch,
                                        onCancelBatch = viewModel::cancelUnreleasedBatch,
                                        onUpdateRejects = viewModel::updateBatchRejects,
                                        onUpdateReading = viewModel::updateQualityReading,
                                        onUpdateToggle = viewModel::updateQualityToggle,
                                        onReleaseBatch = viewModel::releaseBatch
                                    )
                                    NavModule.BOOKS -> AccountingScreen(
                                        state = state,
                                        onPostEntry = viewModel::postJournalEntry,
                                        onPayrollAction = viewModel::postPayrollAction,
                                        onAddDoc = viewModel::addFinancialDoc
                                    )
                                    NavModule.HR -> HrScreen(
                                        state = state,
                                        onUpdatePosition = viewModel::updateHrPosition,
                                        onAddCandidate = viewModel::addCandidate,
                                        onUpdateCandidateStatus = viewModel::updateCandidateStatus,
                                        onUpdateCandidateInterview = viewModel::updateCandidateInterview
                                    )
                                    NavModule.MSGS -> MessagesScreen(
                                        state = state,
                                        onSendMessage = viewModel::sendExecutiveMessage,
                                        onReplyMessage = viewModel::replyToMessage
                                    )
                                    NavModule.TASKS -> TasksScreen(
                                        state = state,
                                        onSelectFilter = viewModel::setTaskFilter,
                                        onCreateTask = viewModel::createTask,
                                        onAdvanceTask = viewModel::advanceTask,
                                        onReturnTask = viewModel::returnTask
                                    )
                                    NavModule.IDEAS -> IdeasScreen(lang = lang)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showChangePwd) {
        ChangePasswordDialog(
            lang = lang,
            onDismiss = { showChangePwd = false },
            onSubmit = viewModel::changePassword
        )
    }

    if (showPinSetup) {
        PinSetupDialog(
            lang = lang,
            biometricAvailable = BiometricHelper.isBiometricAvailable(context),
            initialBiometric = state.biometricEnabled,
            onDismiss = { showPinSetup = false },
            onSave = viewModel::setupQuickUnlock
        )
    }

    if (showUserMgmt && role.canManageUsers) {
        UserManagementDialog(
            lang = lang,
            users = state.users,
            currentUsername = user.username,
            onDismiss = { showUserMgmt = false },
            onCreateUser = viewModel::createUser,
            onResetPassword = viewModel::adminResetPassword,
            onToggleActive = viewModel::toggleUserActive
        )
    }

    if (showTimeoutDialog) {
        AlertDialog(
            onDismissRequest = { showTimeoutDialog = false },
            title = { Text(Strings.get("timeout_setting", lang)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1, 5, 15, 30).forEach { min ->
                        val selected = state.timeoutMinutes == min
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) peak.navy else peak.card,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    viewModel.setTimeoutMinutes(min)
                                    showTimeoutDialog = false
                                }
                        ) {
                            Text(
                                text = "$min ${Strings.get("minutes", lang)}",
                                color = if (selected) peak.onNavy else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTimeoutDialog = false }) {
                    Text(Strings.get("cancel", lang))
                }
            }
        )
    }
}

private fun iconForModule(module: NavModule): ImageVector = when (module) {
    NavModule.HOME -> Icons.Default.Dashboard
    NavModule.FINANCE -> Icons.Default.AttachMoney
    NavModule.GROWTH -> Icons.AutoMirrored.Filled.TrendingUp
    NavModule.FACTORY -> Icons.Default.Factory
    NavModule.QUALITY -> Icons.AutoMirrored.Filled.FactCheck
    NavModule.BOOKS -> Icons.Default.AccountBalance
    NavModule.HR -> Icons.Default.Groups
    NavModule.MSGS -> Icons.Default.Mail
    NavModule.TASKS -> Icons.Default.Checklist
    NavModule.IDEAS -> Icons.Default.Lightbulb
}
