package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.Strings
import com.example.core.security.BiometricHelper
import com.example.domain.AppLang
import com.example.domain.UserRole
import com.example.ui.components.LanguagePillSwitcher
import com.example.ui.components.PeakCard
import com.example.ui.components.StatusPill
import com.example.ui.components.PillTone
import com.example.ui.theme.ExecutiveNavy
import com.example.ui.theme.LocalPeakColors

private data class DemoCredential(
    val username: String,
    val password: String,
    val role: UserRole
)

private val DEMO_CREDENTIALS = listOf(
    DemoCredential("director", "PeakCeo@2026", UserRole.CEO),
    DemoCredential("accountant", "PeakAcc@2026", UserRole.ACCOUNTANT),
    DemoCredential("operations", "PeakOps@2026", UserRole.OPERATIONS),
    DemoCredential("hr", "PeakHr@2026", UserRole.HR),
    DemoCredential("quality", "PeakQc@2026", UserRole.QUALITY),
    DemoCredential("stats", "PeakStat@2026", UserRole.STATS),
    DemoCredential("employee", "PeakEmp@2026", UserRole.EMPLOYEE)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(
    lang: AppLang,
    rememberedUsername: String?,
    hasQuickPin: Boolean,
    biometricEnabled: Boolean,
    authError: String?,
    googleEmail: String = "",
    cloudSynced: Boolean = false,
    onSelectLang: (AppLang) -> Unit,
    onLogin: (username: String, password: String, remember: Boolean) -> Unit,
    onUnlockWithPin: (String) -> Unit,
    onBiometricUnlock: () -> Unit,
    onGoogleSignOut: () -> Unit = {},
    onClearError: () -> Unit
) {
    var username by remember(rememberedUsername) { mutableStateOf(rememberedUsername.orEmpty()) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var rememberSession by remember { mutableStateOf(rememberedUsername != null) }
    var showQuickPinMode by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var showDemoAccounts by remember { mutableStateOf(true) }

    val peak = LocalPeakColors.current
    val context = LocalContext.current
    val activity = context as? Activity
    val canBiometric = remember(context, biometricEnabled, rememberedUsername) {
        biometricEnabled && rememberedUsername != null && BiometricHelper.isBiometricAvailable(context)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        peak.card.copy(alpha = 0.7f)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.End
            ) {
                LanguagePillSwitcher(current = lang, onSelect = onSelectLang)
            }

            Spacer(Modifier.height(16.dp))

            // Brand Hero
            Surface(
                modifier = Modifier.size(76.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF08344F),
                shadowElevation = 6.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.peak_icon_fg),
                    contentDescription = "PEAK FACTORY OS",
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "PEAK FACTORY OS",
                style = MaterialTheme.typography.headlineMedium,
                color = peak.navy,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = Strings.get("app_subtitle", lang),
                style = MaterialTheme.typography.bodyMedium,
                color = peak.muted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            PeakCard(modifier = Modifier.widthIn(max = 520.dp)) {
                if (googleEmail.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = if (cloudSynced) peak.ok else peak.navy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = googleEmail,
                                style = MaterialTheme.typography.labelMedium,
                                color = peak.muted
                            )
                        }
                        TextButton(onClick = onGoogleSignOut) {
                            Text(Strings.get("sign_out_google", lang))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Text(
                    text = Strings.get("login_title", lang),
                    style = MaterialTheme.typography.titleLarge,
                    color = peak.navy
                )
                Spacer(Modifier.height(14.dp))

                if (showQuickPinMode && rememberedUsername != null && hasQuickPin) {
                    Text(
                        text = "@$rememberedUsername",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            onClearError()
                            if (it.length <= 4 && it.all(Char::isDigit)) {
                                pinInput = it
                                if (it.length == 4) onUnlockWithPin(it)
                            }
                        },
                        label = { Text(Strings.get("enter_pin", lang)) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pin_unlock_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = { showQuickPinMode = false }) {
                        Text(Strings.get("sign_in", lang))
                    }
                } else {
                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            onClearError()
                            username = it
                        },
                        label = { Text(Strings.get("username", lang)) },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_username_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            onClearError()
                            password = it
                        },
                        label = { Text(Strings.get("password", lang)) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password"
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = { onLogin(username, password, rememberSession) }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input")
                    )

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = Strings.get("remember_session", lang),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = rememberSession,
                            onCheckedChange = { rememberSession = it },
                            modifier = Modifier.testTag("remember_session_switch")
                        )
                    }

                    if (!authError.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        StatusPill(text = authError, tone = PillTone.BAD)
                    }

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onLogin(username, password, rememberSession) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("login_submit_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = peak.navy,
                            contentColor = peak.onNavy
                        )
                    ) {
                        Text(
                            Strings.get("sign_in", lang),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (rememberedUsername != null && (hasQuickPin || canBiometric)) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (hasQuickPin) {
                                OutlinedButton(
                                    onClick = { showQuickPinMode = true },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(Strings.get("pin_unlock", lang))
                                }
                            }
                            if (canBiometric && activity != null) {
                                OutlinedButton(
                                    onClick = {
                                        BiometricHelper.authenticate(
                                            activity = activity,
                                            title = "PEAK FACTORY OS",
                                            subtitle = Strings.get("biometric_unlock", lang),
                                            negativeText = Strings.get("cancel", lang),
                                            onSuccess = onBiometricUnlock,
                                            onFailure = {}
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(Strings.get("biometric_unlock", lang))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Collapsible Role Demo Accounts for immediate evaluation
            PeakCard(modifier = Modifier.widthIn(max = 520.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDemoAccounts = !showDemoAccounts },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Badge, contentDescription = null, tint = peak.navy)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = Strings.get("demo_accounts", lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = peak.navy
                        )
                    }
                    Icon(
                        if (showDemoAccounts) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null
                    )
                }

                AnimatedVisibility(visible = showDemoAccounts) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DEMO_CREDENTIALS.forEach { cred ->
                            AssistChip(
                                onClick = {
                                    username = cred.username
                                    password = cred.password
                                    showQuickPinMode = false
                                    onClearError()
                                },
                                label = {
                                    Text("${Strings.get(cred.role.labelKey, lang)} (${cred.username})")
                                },
                                modifier = Modifier.testTag("demo_cred_${cred.username}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SessionLockedScreen(
    lang: AppLang,
    username: String,
    fullName: String,
    roleLabel: String,
    hasQuickPin: Boolean,
    biometricEnabled: Boolean,
    authError: String?,
    onUnlockWithPassword: (String) -> Unit,
    onUnlockWithPin: (String) -> Unit,
    onBiometricUnlock: () -> Unit,
    onSignOut: () -> Unit,
    onClearError: () -> Unit
) {
    var pwd by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var usePin by remember(hasQuickPin) { mutableStateOf(hasQuickPin) }
    val peak = LocalPeakColors.current
    val context = LocalContext.current
    val activity = context as? Activity
    val canBiometric = remember(context, biometricEnabled) {
        biometricEnabled && BiometricHelper.isBiometricAvailable(context)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ExecutiveNavy.copy(alpha = 0.96f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        PeakCard(modifier = Modifier.widthIn(max = 460.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(peak.ice.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = peak.navy,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    Strings.get("session_locked", lang),
                    style = MaterialTheme.typography.titleLarge,
                    color = peak.navy
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "$fullName (@$username) · $roleLabel",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    Strings.get("session_timeout_desc", lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = peak.muted,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))

                if (usePin && hasQuickPin) {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = {
                            onClearError()
                            if (it.length <= 4 && it.all(Char::isDigit)) {
                                pin = it
                                if (it.length == 4) onUnlockWithPin(it)
                            }
                        },
                        label = { Text(Strings.get("enter_pin", lang)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(onClick = { usePin = false }) {
                        Text(Strings.get("password", lang))
                    }
                } else {
                    OutlinedTextField(
                        value = pwd,
                        onValueChange = {
                            onClearError()
                            pwd = it
                        },
                        label = { Text(Strings.get("password", lang)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onUnlockWithPassword(pwd) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(Strings.get("quick_unlock", lang))
                    }
                    if (hasQuickPin) {
                        TextButton(onClick = { usePin = true }) {
                            Text(Strings.get("pin_unlock", lang))
                        }
                    }
                }

                if (!authError.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    StatusPill(text = authError, tone = PillTone.BAD)
                }

                if (canBiometric && activity != null) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            BiometricHelper.authenticate(
                                activity = activity,
                                title = "PEAK FACTORY OS",
                                subtitle = Strings.get("biometric_unlock", lang),
                                negativeText = Strings.get("cancel", lang),
                                onSuccess = onBiometricUnlock,
                                onFailure = {}
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(Strings.get("biometric_unlock", lang))
                    }
                }

                Spacer(Modifier.height(6.dp))
                TextButton(onClick = onSignOut) {
                    Text(Strings.get("sign_out", lang))
                }
            }
        }
    }
}
