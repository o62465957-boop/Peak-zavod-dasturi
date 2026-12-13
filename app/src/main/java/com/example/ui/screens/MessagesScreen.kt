package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.Strings
import com.example.data.local.PeakFactoryRepository
import com.example.domain.UserRole
import com.example.ui.MainUiState
import com.example.ui.components.PeakCard
import com.example.ui.components.PeakDropdownSelector
import com.example.ui.components.PeakSectionTitle
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalPeakColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val RECIPIENTS = listOf("all", "ops", "hr", "stat", "acc", "qc")
private val TOPICS = listOf("rev", "pay", "util", "tax", "bud", "oth")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MessagesScreen(
    state: MainUiState,
    onSendMessage: (toRole: String, topic: String, kind: Int, dueDate: String, body: String) -> Unit,
    onReplyMessage: (messageId: Long, replyText: String) -> Unit
) {
    val lang = state.lang
    val peak = LocalPeakColors.current
    val role = state.currentRole ?: UserRole.EMPLOYEE
    val isCeo = role == UserRole.CEO

    val visibleMessages = remember(state.messages, role) {
        state.messages.filter { msg ->
            isCeo || msg.toRole == role.key || (msg.toRole == "all" && role != UserRole.EMPLOYEE)
        }
    }

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var toRole by remember { mutableStateOf("all") }
    var topic by remember { mutableStateOf("rev") }
    var kind by remember { mutableStateOf(0) }
    var dueDate by remember { mutableStateOf(todayStr) }
    var body by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = Strings.get("msgs", lang),
            style = MaterialTheme.typography.headlineMedium,
            color = peak.navy
        )

        if (isCeo) {
            PeakCard {
                Text(
                    text = Strings.get("newm", lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = peak.navy
                )
                Spacer(Modifier.height(8.dp))
                PeakDropdownSelector(
                    label = Strings.get("mm_to", lang),
                    items = RECIPIENTS,
                    selectedItem = toRole,
                    itemLabel = { if (it == "all") Strings.get("mm_all", lang) else Strings.get(it, lang) },
                    onSelect = { toRole = it }
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PeakDropdownSelector(
                        label = "Topic",
                        items = TOPICS,
                        selectedItem = topic,
                        itemLabel = { Strings.get("tp_$it", lang) },
                        onSelect = { topic = it },
                        modifier = Modifier.weight(1f)
                    )
                    PeakDropdownSelector(
                        label = Strings.get("mm_k0", lang),
                        items = listOf(0, 1),
                        selectedItem = kind,
                        itemLabel = { Strings.get("mm_k$it", lang) },
                        onSelect = { kind = it },
                        modifier = Modifier.weight(0.9f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text(Strings.get("due", lang)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text(Strings.get("ph", lang)) },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ceo_message_input")
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (body.isNotBlank()) {
                            onSendMessage(toRole, topic, kind, dueDate, body)
                            body = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("send_message_button")
                ) {
                    Text(Strings.get("send", lang))
                }
            }
        }

        visibleMessages.forEach { msg ->
            val replies = remember(msg.repliesJson) {
                PeakFactoryRepository.parseReplies(msg.repliesJson)
            }
            val canReply = !isCeo && replies.none { it.whoRoleKey == role.key }
            var replyText by remember(msg.id) { mutableStateOf("") }

            PeakCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val recipientLabel = if (msg.toRole == "all") {
                        Strings.get("mm_all", lang)
                    } else {
                        Strings.get(msg.toRole, lang)
                    }
                    Text(
                        text = "${Strings.get("ceo", lang)} → $recipientLabel",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPill(
                        text = Strings.get(if (replies.isNotEmpty()) "rep" else "wait", lang),
                        tone = if (replies.isNotEmpty()) PillTone.OK else PillTone.WARN
                    )
                }

                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusPill(text = Strings.get("tp_${msg.topic}", lang), tone = PillTone.NEUTRAL)
                    if (msg.kind == 1) {
                        val dueSuffix = if (msg.dueDate.isNotBlank()) " · ${msg.dueDate}" else ""
                        StatusPill(text = "${Strings.get("mm_k1", lang)}$dueSuffix", tone = PillTone.BAD)
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (msg.isDefault) Strings.get("defMsg", lang) else msg.body,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = msg.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = peak.muted
                )

                replies.forEach { rep ->
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = peak.border.copy(alpha = 0.45f))
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${Strings.get(rep.whoRoleKey, lang)} → ${Strings.get("ceo", lang)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = peak.navy
                    )
                    Text(text = rep.text, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = rep.timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = peak.muted
                    )
                }

                if (canReply) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        label = { Text(Strings.get("mm_r", lang)) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = {
                            if (replyText.isNotBlank()) {
                                onReplyMessage(msg.id, replyText)
                                replyText = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(Strings.get("sendr", lang))
                    }
                }
            }
        }

        PeakSectionTitle(Strings.get("logt", lang))
        PeakCard {
            if (state.auditLogs.isEmpty()) {
                Text("—", color = peak.muted)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.auditLogs.take(25).forEachIndexed { idx, log ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val detailPart = if (log.details.isNotBlank()) " — ${log.details}" else ""
                                Text(
                                    text = "${Strings.get(log.actionKey, lang)}$detailPart",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                )
                                Text(
                                    text = "${Strings.get(log.actorRole, lang)} (@${log.actorUsername}) · ${log.timestamp}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = peak.muted
                                )
                            }
                        }
                        if (idx < minOf(24, state.auditLogs.lastIndex)) {
                            HorizontalDivider(color = peak.border.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }
    }
}
