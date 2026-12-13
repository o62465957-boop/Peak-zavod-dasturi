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
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.i18n.Strings
import com.example.core.security.authStateFlow
import com.example.core.security.signOutGoogle
import com.example.data.local.PeakFactoryDatabase
import com.example.data.local.PeakFactoryRepository
import com.example.data.local.SessionPreferences
import com.example.data.local.SessionPrefsState
import com.example.data.remote.CloudSyncRepository
import com.example.domain.AppLang
import com.example.domain.UserRole
import com.example.ui.MainViewModel
import com.example.ui.PeakAppShell
import com.example.ui.screens.GoogleAuthScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.SessionLockedScreen
import com.example.ui.theme.PeakFactoryTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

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
    val scope = rememberCoroutineScope()
    val prefs = remember(context) { SessionPreferences(context.applicationContext) }
    val prefState by prefs.state.collectAsStateWithLifecycle(initialValue = SessionPrefsState())
    val systemDark = isSystemInDarkTheme()
    val isDark = prefState.darkModeOverride ?: systemDark
    val appLang = AppLang.fromIndex(prefState.langIdx)

    val auth = Firebase.auth
    val firebaseUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    PeakFactoryTheme(darkTheme = isDark) {
        val currentFirebaseUser = firebaseUser
        if (currentFirebaseUser == null) {
            GoogleAuthScreen(
                lang = appLang,
                onSelectLang = { selected -> scope.launch { prefs.setLanguage(selected.ordinal) } },
                onAuthSuccess = { }
            )
        } else {
            key(currentFirebaseUser.uid) {
                AuthenticatedWorkspace(
                    firebaseUser = currentFirebaseUser,
                    isDarkTheme = isDark
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedWorkspace(
    firebaseUser: FirebaseUser,
    isDarkTheme: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val uid = firebaseUser.uid

    val viewModel: MainViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(databaseId)
                val sessionPrefs = SessionPreferences(app)
                val localDb = PeakFactoryDatabase.getInstance(app)
                val localRepo = PeakFactoryRepository(localDb, sessionPrefs)
                val cloudRepo = CloudSyncRepository(firestore)
                MainViewModel(
                    repo = localRepo,
                    cloudRepo = cloudRepo,
                    googleUserId = uid,
                    googleEmail = firebaseUser.email.orEmpty(),
                    googleDisplayName = firebaseUser.displayName.orEmpty().ifBlank {
                        firebaseUser.email?.substringBefore("@") ?: "PEAK Operator"
                    }
                )
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val onGoogleSignOut: () -> Unit = {
        viewModel.signOut()
        signOutGoogle(credentialManager, scope)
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
