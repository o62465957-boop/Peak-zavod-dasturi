package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.Strings
import com.example.data.local.UserEntity
import com.example.domain.AppLang
import com.example.domain.UserRole
import com.example.ui.theme.LocalPeakColors
import com.example.ui.theme.TabularMetricStyle

enum class PillTone { NEUTRAL, OK, WARN, BAD }

@Composable
fun PeakCard(
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val peak = LocalPeakColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = peak.card,
        border = BorderStroke(1.dp, borderColor ?: peak.border.copy(alpha = 0.55f)),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun PeakSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.padding(top = 12.dp, bottom = 6.dp)
    )
}

@Composable
fun MetricKpiCard(
    label: String,
    value: String,
    unit: String = "",
    valueColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val peak = LocalPeakColors.current
    PeakCard(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = peak.muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = TabularMetricStyle,
            color = valueColor ?: peak.navy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (unit.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = peak.muted
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    tone: PillTone = PillTone.NEUTRAL,
    modifier: Modifier = Modifier
) {
    val peak = LocalPeakColors.current
    val (bg, fg) = when (tone) {
        PillTone.OK -> peak.okBg to peak.ok
        PillTone.WARN -> peak.warnBg to peak.warn
        PillTone.BAD -> peak.badBg to peak.bad
        PillTone.NEUTRAL -> peak.ice.copy(alpha = 0.2f) to peak.navy
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(99.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LanguagePillSwitcher(
    current: AppLang,
    onSelect: (AppLang) -> Unit,
    modifier: Modifier = Modifier
) {
    val peak = LocalPeakColors.current
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(peak.card)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        AppLang.entries.forEach { lang ->
            val selected = lang == current
            val bg by animateColorAsState(
                targetValue = if (selected) peak.navy else Color.Transparent,
                label = "langBg"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) peak.onNavy else peak.muted,
                label = "langFg"
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(bg)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(lang)
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("lang_${lang.code}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lang.label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = fg
                )
            }
        }
    }
}

@Composable
fun ScenarioSegmentedControl(
    selectedIdx: Int,
    lang: AppLang,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val peak = LocalPeakColors.current
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(peak.card)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        (0..2).forEach { idx ->
            val selected = idx == selectedIdx
            val bg by animateColorAsState(
                targetValue = if (selected) peak.navy else Color.Transparent,
                label = "scBg"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) peak.onNavy else peak.muted,
                label = "scFg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(idx)
                    }
                    .padding(horizontal = 6.dp, vertical = 8.dp)
                    .testTag("scenario_$idx"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = Strings.get("sc$idx", lang),
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PeakProgressBar(
    progress: Float,
    color: Color = LocalPeakColors.current.ice,
    modifier: Modifier = Modifier
) {
    val peak = LocalPeakColors.current
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "barProgress"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(peak.muted.copy(alpha = 0.22f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animated)
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> PeakDropdownSelector(
    label: String,
    items: List<T>,
    selectedItem: T,
    itemLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = itemLabel(selectedItem),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = enabled)
        )
        ExposedDropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(itemLabel(item)) },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun ChangePasswordDialog(
    lang: AppLang,
    onDismiss: () -> Unit,
    onSubmit: (current: String, newPwd: String, confirm: String) -> Unit
) {
    var current by remember { mutableStateOf("") }
    var newPwd by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Lock, contentDescription = null) },
        title = { Text(Strings.get("change_password", lang)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it },
                    label = { Text(Strings.get("current_password", lang)) },
                    singleLine = true,
                    visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { show = !show }) {
                            Icon(
                                if (show) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPwd,
                    onValueChange = { newPwd = it },
                    label = { Text(Strings.get("new_password", lang)) },
                    singleLine = true,
                    visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = { Text(Strings.get("confirm_password", lang)) },
                    singleLine = true,
                    visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(current, newPwd, confirm)
                    onDismiss()
                },
                modifier = Modifier.testTag("confirm_pwd_change")
            ) {
                Text(Strings.get("confirm", lang))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(Strings.get("cancel", lang)) }
        }
    )
}

@Composable
fun PinSetupDialog(
    lang: AppLang,
    biometricAvailable: Boolean,
    initialBiometric: Boolean,
    onDismiss: () -> Unit,
    onSave: (pin: String?, biometric: Boolean) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf(initialBiometric) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Strings.get("set_pin", lang)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin = it },
                    label = { Text(Strings.get("enter_pin", lang)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (biometricAvailable) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(Strings.get("biometric_unlock", lang))
                        Switch(checked = bio, onCheckedChange = { bio = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(pin.takeIf { it.length == 4 }, bio)
                onDismiss()
            }) {
                Text(Strings.get("confirm", lang))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(Strings.get("cancel", lang)) }
        }
    )
}

@Composable
fun UserManagementDialog(
    lang: AppLang,
    users: List<UserEntity>,
    currentUsername: String,
    onDismiss: () -> Unit,
    onCreateUser: (username: String, fullName: String, role: UserRole, password: String) -> Unit,
    onResetPassword: (username: String, newPassword: String) -> Unit,
    onToggleActive: (username: String) -> Unit
) {
    var newUsername by remember { mutableStateOf("") }
    var newFullName by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var newRole by remember { mutableStateOf(UserRole.EMPLOYEE) }
    var resetTarget by remember { mutableStateOf<String?>(null) }
    var resetPwd by remember { mutableStateOf("") }
    val peak = LocalPeakColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Strings.get("user_mgmt", lang)) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        color = peak.card,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = peak.navy)
                                Spacer(Modifier.width(6.dp))
                                Text(Strings.get("add_user", lang), fontWeight = FontWeight.Bold)
                            }
                            OutlinedTextField(
                                value = newUsername,
                                onValueChange = { newUsername = it },
                                label = { Text(Strings.get("username", lang)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newFullName,
                                onValueChange = { newFullName = it },
                                label = { Text(Strings.get("full_name", lang)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            PeakDropdownSelector(
                                label = Strings.get("role", lang),
                                items = UserRole.entries,
                                selectedItem = newRole,
                                itemLabel = { Strings.get(it.labelKey, lang) },
                                onSelect = { newRole = it }
                            )
                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text(Strings.get("password", lang)) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onCreateUser(newUsername, newFullName, newRole, newPassword)
                                    newUsername = ""
                                    newFullName = ""
                                    newPassword = ""
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(Strings.get("add_user", lang))
                            }
                        }
                    }
                }
                items(users, key = { it.username }) { u ->
                    val role = UserRole.fromKey(u.roleKey)
                    Surface(
                        color = peak.card,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${u.fullName} (@${u.username})", fontWeight = FontWeight.Bold)
                                    Text(
                                        Strings.get(role.labelKey, lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = peak.muted
                                    )
                                }
                                StatusPill(
                                    text = Strings.get(if (u.isActive) "active" else "inactive", lang),
                                    tone = if (u.isActive) PillTone.OK else PillTone.BAD
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        resetTarget = u.username
                                        resetPwd = ""
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(Strings.get("reset_pwd", lang), fontSize = 12.sp)
                                }
                                if (u.username != currentUsername) {
                                    OutlinedButton(
                                        onClick = { onToggleActive(u.username) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            Strings.get(if (u.isActive) "inactive" else "active", lang),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(Strings.get("confirm", lang)) }
        }
    )

    resetTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { resetTarget = null },
            title = { Text("${Strings.get("reset_pwd", lang)}: @$target") },
            text = {
                OutlinedTextField(
                    value = resetPwd,
                    onValueChange = { resetPwd = it },
                    label = { Text(Strings.get("new_password", lang)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onResetPassword(target, resetPwd)
                    resetTarget = null
                }) {
                    Text(Strings.get("confirm", lang))
                }
            },
            dismissButton = {
                TextButton(onClick = { resetTarget = null }) { Text(Strings.get("cancel", lang)) }
            }
        )
    }
}
