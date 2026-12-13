package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.domain.UserRole
import com.example.ui.MainUiState
import com.example.ui.components.PeakCard
import com.example.ui.components.PeakDropdownSelector
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalPeakColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val TASK_OWNERS = listOf("w0", "w1", "qc", "stat", "hr", "acc")

@Composable
fun TasksScreen(
    state: MainUiState,
    onSelectFilter: (String) -> Unit,
    onCreateTask: (title: String, ownerKey: String, due: String, priority: Int) -> Unit,
    onAdvanceTask: (Long) -> Unit,
    onReturnTask: (Long) -> Unit
) {
    val lang = state.lang
    val peak = LocalPeakColors.current
    val role = state.currentRole ?: UserRole.EMPLOYEE
    val isManager = role.canManageTasks

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var titleInput by remember { mutableStateOf("") }
    var ownerKey by remember { mutableStateOf("w0") }
    var dueInput by remember { mutableStateOf(todayStr) }
    var priority by remember { mutableStateOf(0) }

    val filteredTasks = remember(state.tasks, state.taskFilter) {
        state.tasks.filter { task ->
            when (state.taskFilter) {
                "open" -> task.status < 4
                "done" -> task.status == 4
                else -> true
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = Strings.get("tasks", lang),
            style = MaterialTheme.typography.headlineMedium,
            color = peak.navy
        )

        if (isManager) {
            PeakCard {
                Text(
                    text = Strings.get("newt", lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = peak.navy
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text(Strings.get("tph", lang)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PeakDropdownSelector(
                        label = Strings.get("owner", lang),
                        items = TASK_OWNERS,
                        selectedItem = ownerKey,
                        itemLabel = { Strings.get(it, lang) },
                        onSelect = { ownerKey = it },
                        modifier = Modifier.weight(1f)
                    )
                    PeakDropdownSelector(
                        label = Strings.get("prio", lang),
                        items = listOf(0, 1),
                        selectedItem = priority,
                        itemLabel = { Strings.get(if (it == 1) "prio" else "norm", lang) },
                        onSelect = { priority = it },
                        modifier = Modifier.weight(0.9f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = dueInput,
                    onValueChange = { dueInput = it },
                    label = { Text(Strings.get("due", lang)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (titleInput.isNotBlank()) {
                            onCreateTask(titleInput, ownerKey, dueInput, priority)
                            titleInput = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_task_button")
                ) {
                    Text(Strings.get("addt", lang))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all" to "all", "open" to "dp", "done" to "ds").forEach { (filterKey, labelKey) ->
                FilterChip(
                    selected = state.taskFilter == filterKey,
                    onClick = { onSelectFilter(filterKey) },
                    label = { Text(Strings.get(labelKey, lang)) }
                )
            }
        }

        filteredTasks.forEach { task ->
            val taskTitle = task.titleKeyIdx?.let { Strings.get("t$it", lang) } ?: task.customTitle
            val ownerLabel = Strings.get(task.ownerKey, lang)
            val dueLabel = if (task.dueValue == "d0" || task.dueValue == "d1") {
                Strings.get(task.dueValue, lang)
            } else {
                task.dueValue
            }
            val nextStatus = task.status + 1
            val canAdvance = nextStatus < 5 && (if (nextStatus == 4) isManager else !isManager)

            PeakCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (task.priority == 1) {
                            StatusPill(text = "!", tone = PillTone.BAD)
                        }
                        Text(
                            text = taskTitle,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    StatusPill(
                        text = Strings.get("ts${task.status}", lang),
                        tone = when (task.status) {
                            4 -> PillTone.OK
                            3 -> PillTone.WARN
                            else -> PillTone.NEUTRAL
                        }
                    )
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${Strings.get("owner", lang)}: $ownerLabel · ${Strings.get("due", lang)}: $dueLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = peak.muted
                )

                if (nextStatus < 5 || (task.status == 3 && isManager)) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (nextStatus < 5) {
                            OutlinedButton(
                                onClick = { onAdvanceTask(task.id) },
                                enabled = canAdvance,
                                modifier = Modifier.testTag("advance_task_${task.id}")
                            ) {
                                Text(Strings.get("a$nextStatus", lang))
                            }
                        }
                        if (task.status == 3 && isManager) {
                            OutlinedButton(
                                onClick = { onReturnTask(task.id) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = peak.bad),
                                modifier = Modifier.testTag("return_task_${task.id}")
                            ) {
                                Text(Strings.get("rejBtn", lang))
                            }
                        }
                    }
                }
            }
        }
    }
}
