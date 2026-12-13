package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.i18n.Strings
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
            val viewModel: MainViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = state.darkThemeOverride ?: systemDark

            PeakFactoryTheme(darkTheme = isDark) {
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
                            onSelectLang = viewModel::setLanguage,
                            onLogin = viewModel::login,
                            onUnlockWithPin = viewModel::unlockWithPin,
                            onBiometricUnlock = viewModel::unlockViaBiometricSuccess,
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
                            isDarkTheme = isDark,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}
