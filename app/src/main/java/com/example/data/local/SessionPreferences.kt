package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "peak_session_prefs")

data class SessionPrefsState(
    val langIdx: Int = 0,
    val darkModeOverride: Boolean? = null,
    val rememberSession: Boolean = false,
    val savedUsername: String? = null,
    val sessionLocked: Boolean = false,
    val lastActiveEpochMs: Long = 0L,
    val timeoutMinutes: Int = 5,
    val biometricEnabled: Boolean = false,
    val quickPinHash: String? = null
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val LANG_IDX = intPreferencesKey("lang_idx")
        val DARK_MODE = stringPreferencesKey("dark_mode_override")
        val REMEMBER_SESSION = booleanPreferencesKey("remember_session")
        val SAVED_USERNAME = stringPreferencesKey("saved_username")
        val SESSION_LOCKED = booleanPreferencesKey("session_locked")
        val LAST_ACTIVE_MS = longPreferencesKey("last_active_ms")
        val TIMEOUT_MINUTES = intPreferencesKey("timeout_minutes")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val QUICK_PIN_HASH = stringPreferencesKey("quick_pin_hash")
    }

    val state: Flow<SessionPrefsState> = context.dataStore.data.map { prefs ->
        val darkOverride = when (prefs[Keys.DARK_MODE]) {
            "dark" -> true
            "light" -> false
            else -> null
        }
        SessionPrefsState(
            langIdx = prefs[Keys.LANG_IDX] ?: 0,
            darkModeOverride = darkOverride,
            rememberSession = prefs[Keys.REMEMBER_SESSION] ?: false,
            savedUsername = prefs[Keys.SAVED_USERNAME],
            sessionLocked = prefs[Keys.SESSION_LOCKED] ?: false,
            lastActiveEpochMs = prefs[Keys.LAST_ACTIVE_MS] ?: 0L,
            timeoutMinutes = prefs[Keys.TIMEOUT_MINUTES] ?: 5,
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            quickPinHash = prefs[Keys.QUICK_PIN_HASH]
        )
    }

    suspend fun setLanguage(index: Int) {
        context.dataStore.edit { it[Keys.LANG_IDX] = index }
    }

    suspend fun setDarkModeOverride(isDark: Boolean?) {
        context.dataStore.edit {
            it[Keys.DARK_MODE] = when (isDark) {
                true -> "dark"
                false -> "light"
                null -> "system"
            }
        }
    }

    suspend fun saveLoginSession(username: String, remember: Boolean, nowMs: Long) {
        context.dataStore.edit {
            it[Keys.REMEMBER_SESSION] = remember
            if (remember) {
                it[Keys.SAVED_USERNAME] = username
            } else {
                it.remove(Keys.SAVED_USERNAME)
            }
            it[Keys.SESSION_LOCKED] = false
            it[Keys.LAST_ACTIVE_MS] = nowMs
        }
    }

    suspend fun setLocked(locked: Boolean, nowMs: Long) {
        context.dataStore.edit {
            it[Keys.SESSION_LOCKED] = locked
            it[Keys.LAST_ACTIVE_MS] = nowMs
        }
    }

    suspend fun touchActivity(nowMs: Long) {
        context.dataStore.edit { it[Keys.LAST_ACTIVE_MS] = nowMs }
    }

    suspend fun setTimeoutMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.TIMEOUT_MINUTES] = minutes.coerceIn(1, 60) }
    }

    suspend fun setQuickPin(pinHash: String?, biometricEnabled: Boolean) {
        context.dataStore.edit {
            if (pinHash != null) it[Keys.QUICK_PIN_HASH] = pinHash else it.remove(Keys.QUICK_PIN_HASH)
            it[Keys.BIOMETRIC_ENABLED] = biometricEnabled
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit {
            it[Keys.REMEMBER_SESSION] = false
            it.remove(Keys.SAVED_USERNAME)
            it[Keys.SESSION_LOCKED] = false
        }
    }
}
