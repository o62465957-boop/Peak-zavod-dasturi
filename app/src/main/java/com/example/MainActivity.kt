package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.i18n.Strings
import com.example.data.local.PeakFactoryDatabase
import com.example.data.local.PeakFactoryRepository
import com.example.data.local.SessionPreferences
import com.example.data.local.SessionPrefsState
import com.example.data.remote.CloudSyncRepository
import com.example.domain.AppLang
import com.example.domain.UserRole
import com.example.ui.MainViewModel
import com.example.ui.PeakAppShell
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.SessionLockedScreen
import com.example.ui.theme.PeakFactoryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PeakFactoryRootApp()
        }
    }
}

@Composable
private fun PeakFactoryRootApp() {
    val context = LocalContext.current
    val prefs = remember(context) { SessionPreferences(context.applicationContext) }
    val prefState by prefs.state.collectAsStateWithLifecycle(initialValue = SessionPrefsState())
    val systemDark = isSystemInDarkTheme()
    val isDark = prefState.darkModeOverride ?: systemDark

    PeakFactoryTheme(darkTheme = isDark) {
        LocalWorkspace(isDarkTheme = isDark)
    }
}

@Composable
private fun LocalWorkspace(
    isDarkTheme: Boolean
) {
    // Offline mode: no Firebase / Google sign-in. All data lives in the local Room database.
    val uid = "local"

    val viewModel: MainViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val sessionPrefs = SessionPreferences(app)
                val localDb = PeakFactoryDatabase.getInstance(app)
                val localRepo = PeakFactoryRepository(localDb, sessionPrefs)
                val cloudRepo = CloudSyncRepository(null, null)
                MainViewModel(
                    repo = localRepo,
                    cloudRepo = cloudRepo,
                    googleUserId = uid,
                    googleEmail = "",
                    googleDisplayName = "PEAK Operator"
                )
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val onGoogleSignOut: () -> Unit = {
        viewModel.signOut()
    }

    when {
        !state.isReady -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        state.currentUser == null -> {
            LoginScreen(
                lang = state.lang,
                rememberedUsername = state.savedUsername,
                hasQuickPin = state.hasQuickPin,
                biometricEnabled = state.biometricEnabled,
                authError = state.authErrorMessage,
                googleEmail = state.googleEmail,
                cloudSynced = state.cloudSynced,
                onSelectLang = viewModel::setLanguage,
                onLogin = viewModel::login,
                onUnlockWithPin = viewModel::unlockWithPin,
                onBiometricUnlock = viewModel::unlockViaBiometricSuccess,
                onGoogleSignOut = onGoogleSignOut,
                onClearError = viewModel::clearAuthError
            )
        }
        state.isLocked -> {
            val user = state.currentUser!!
            val role = state.currentRole ?: UserRole.EMPLOYEE
            SessionLockedScreen(
                lang = state.lang,
                username = user.username,
                fullName = user.fullName,
                roleLabel = Strings.get(role.labelKey, state.lang),
                hasQuickPin = state.hasQuickPin,
                biometricEnabled = state.biometricEnabled,
                authError = state.authErrorMessage,
                onUnlockWithPassword = viewModel::quickUnlockWithRememberedAccount,
                onUnlockWithPin = viewModel::unlockWithPin,
                onBiometricUnlock = viewModel::unlockViaBiometricSuccess,
                onSignOut = viewModel::signOut,
                onClearError = viewModel::clearAuthError
            )
        }
        else -> {
            PeakAppShell(
                state = state,
                isDarkTheme = isDarkTheme,
                viewModel = viewModel,
                onGoogleSignOut = onGoogleSignOut
            )
        }
    }
}
