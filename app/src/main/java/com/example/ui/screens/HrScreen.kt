package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.i18n.Strings
import com.example.domain.UserRole
import com.example.ui.MainUiState
import com.example.ui.components.MetricKpiCard
import com.example.ui.components.PeakCard
import com.example.ui.components.PeakDropdownSelector
import com.example.ui.components.PeakSectionTitle
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalPeakColors
import com.example.ui.theme.TabularSmallStyle
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun HrScreen(
    state: MainUiState,
    onUpdatePosition: (posId: Int, filled: Int?, salaryM: Double?) -> Unit,
    onAddCandidate: (name: String, posIdx: Int, interviewTime: String) -> Unit,
    onUpdateCandidateStatus: (id: Long, status: Int) -> Unit,
    onUpdateCandidateInterview: (id: Long, time: String) -> Unit
) {
    val lang = state.lang
    val peak = LocalPeakColors.current
    val canEdit = state.currentRole?.canManageHr == true

    val totalPlanned = state.hrPositions.sumOf { it.plannedCount }
    val totalFilled = state.hrPositions.sumOf { it.filledCount }
    val totalOpen = max(0, totalPlanned - totalFilled)
    val totalPayroll = state.hrPositions.sumOf { it.plannedCount * it.salaryM }
    val fixedSharePct = ((totalPayroll / 200.0) * 100.0).roundToInt()

    var candName by remember { mutableStateOf("") }
    var candPosIdx by remember { mutableStateOf(0) }
    var candTime by remember { mutableStateOf("2026-12-18 10:00") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = Strings.get("hr", lang),
            style = MaterialTheme.typography.headlineMedium,
            color = peak.navy
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricKpiCard(
                label = Strings.get("hc", lang),
                value = totalPlanned.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricKpiCard(
                label = Strings.get("vac", lang),
                value = totalOpen.toString(),
                valueColor = if (totalOpen > 0) peak.warn else peak.ok,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricKpiCard(
                label = Strings.get("payr", lang),
                value = Strings.formatNum(totalPayroll, 1),
                modifier = Modifier.weight(1f)
            )
            MetricKpiCard(
                label = Strings.get("shr", lang),
                value = "$fixedSharePct%",
                modifier = Modifier.weight(1f)
            )
        }

        PeakCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.hrPositions.forEachIndexed { idx, pos ->
                    val openCnt = max(0, pos.plannedCount - pos.filledCount)
                    var filledText by remember(pos.id, pos.filledCount) {
                        mutableStateOf(pos.filledCount.toString())
                    }
                    var salaryText by remember(pos.id, pos.salaryM) {
                        mutableStateOf(Strings.formatNum(pos.salaryM, 1))
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Strings.get("p${pos.id}", lang),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${Strings.get("cnt", lang)}: ${pos.plannedCount} · ${Strings.get("sum", lang)}: ${Strings.formatNum(pos.plannedCount * pos.salaryM, 1)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = peak.muted
                                )
                            }
                            StatusPill(
                                text = "${Strings.get("opn", lang)}: $openCnt",
                                tone = if (openCnt > 0) PillTone.WARN else PillTone.OK
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = filledText,
                                onValueChange = { raw ->
                                    if (raw.all(Char::isDigit)) {
                                        filledText = raw
                                        raw.toIntOrNull()?.let { onUpdatePosition(pos.id, it, null) }
                                    }
                                },
                                enabled = canEdit,
                                label = { Text(Strings.get("fil", lang)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = TabularSmallStyle,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = salaryText,
                                onValueChange = { raw ->
                                    salaryText = raw
                                    raw.replace(',', '.').toDoubleOrNull()?.let {
                                        onUpdatePosition(pos.id, null, it)
                                    }
                                },
                                enabled = canEdit,
                                label = { Text(Strings.get("sal", lang)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                textStyle = TabularSmallStyle,
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                    }

                    if (idx < state.hrPositions.lastIndex) {
                        HorizontalDivider(color = peak.border.copy(alpha = 0.45f))
                    }
                }
            }
        }

        PeakSectionTitle(Strings.get("cand", lang))

        if (canEdit) {
            PeakCard {
                Text(
                    text = Strings.get("addc", lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = peak.navy
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = candName,
                    onValueChange = { candName = it },
                    label = { Text(Strings.get("nm", lang)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("candidate_name_input")
                )
                Spacer(Modifier.height(8.dp))
                PeakDropdownSelector(
                    label = Strings.get("pos", lang),
                    items = (0..8).toList(),
                    selectedItem = candPosIdx,
                    itemLabel = { Strings.get("p$it", lang) },
                    onSelect = { candPosIdx = it }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = candTime,
                    onValueChange = { candTime = it },
                    label = { Text(Strings.get("iv", lang)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (candName.isNotBlank()) {
                            onAddCandidate(candName, candPosIdx, candTime)
                            candName = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_candidate_button")
                ) {
                    Text(Strings.get("addc", lang))
                }
            }
        }

        PeakCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.candidates.forEachIndexed { idx, cand ->
                    var ivTime by remember(cand.id, cand.interviewTime) {
                        mutableStateOf(cand.interviewTime)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cand.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = Strings.get("p${cand.positionIdx}", lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = peak.muted
                                )
                            }
                            StatusPill(
                                text = Strings.get("cs${cand.status}", lang),
                                tone = when (cand.status) {
                                    4 -> PillTone.OK
                                    3 -> PillTone.BAD
                                    2 -> PillTone.WARN
                                    else -> PillTone.NEUTRAL
                                }
                            )
                        }
                        if (canEdit) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = ivTime,
                                    onValueChange = {
                                        ivTime = it
                                        onUpdateCandidateInterview(cand.id, it)
                                    },
                                    label = { Text(Strings.get("iv", lang)) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                PeakDropdownSelector(
                                    label = Strings.get("status", lang),
                                    items = (0..4).toList(),
                                    selectedItem = cand.status,
                                    itemLabel = { Strings.get("cs$it", lang) },
                                    onSelect = { onUpdateCandidateStatus(cand.id, it) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else if (cand.interviewTime.isNotBlank()) {
                            Text(
                                text = "${Strings.get("iv", lang)}: ${cand.interviewTime}",
                                style = MaterialTheme.typography.labelSmall,
                                color = peak.muted
                            )
                        }
                    }
                    if (idx < state.candidates.lastIndex) {
                        HorizontalDivider(color = peak.border.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}
