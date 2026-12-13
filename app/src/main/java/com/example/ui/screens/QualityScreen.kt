package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.i18n.Strings
import com.example.data.local.PeakFactoryRepository
import com.example.domain.PeakCatalog
import com.example.domain.UserRole
import com.example.ui.MainUiState
import com.example.ui.components.PeakCard
import com.example.ui.components.PeakDropdownSelector
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalPeakColors
import com.example.ui.theme.TabularSmallStyle

@Composable
fun QualityScreen(
    state: MainUiState,
    onOpenBatch: (productIdx: Int, line: String, qty: Int, rejects: Int) -> Unit,
    onCancelBatch: (batchId: String) -> Unit,
    onUpdateRejects: (batchId: String, rejects: Int) -> Unit,
    onUpdateReading: (batchId: String, checkIdx: Int, reading: String) -> Unit,
    onUpdateToggle: (batchId: String, checkIdx: Int, value: Int) -> Unit,
    onReleaseBatch: (batchId: String) -> Unit
) {
    val lang = state.lang
    val peak = LocalPeakColors.current
    val role = state.currentRole ?: UserRole.EMPLOYEE
    val canQc = role.canInspectAndReleaseQuality
    val canOpenBatch = role.canManageFactory

    var selectedProd by remember { mutableStateOf(PeakCatalog.products.first()) }
    var selectedLine by remember { mutableStateOf("2") }
    var qtyInput by remember { mutableStateOf("5000") }
    var rejInput by remember { mutableStateOf("0") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = Strings.get("quality", lang),
            style = MaterialTheme.typography.headlineMedium,
            color = peak.navy
        )

        if (!canQc) {
            PeakCard(borderColor = peak.warn) {
                Text(
                    text = Strings.get("rolenote", lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = peak.muted
                )
            }
        }

        if (canOpenBatch) {
            PeakCard {
                Text(
                    text = Strings.get("newb", lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = peak.navy
                )
                Spacer(Modifier.height(8.dp))
                PeakDropdownSelector(
                    label = Strings.get("product", lang),
                    items = PeakCatalog.products,
                    selectedItem = selectedProd,
                    itemLabel = { it.name },
                    onSelect = { selectedProd = it }
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PeakDropdownSelector(
                        label = Strings.get("line", lang),
                        items = listOf("1", "2"),
                        selectedItem = selectedLine,
                        itemLabel = { "${Strings.get("line", lang)} $it" },
                        onSelect = { selectedLine = it },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = qtyInput,
                        onValueChange = { if (it.all(Char::isDigit)) qtyInput = it },
                        label = { Text(Strings.get("qty", lang)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rejInput,
                        onValueChange = { if (it.all(Char::isDigit)) rejInput = it },
                        label = { Text(Strings.get("rej", lang)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.9f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        onOpenBatch(
                            selectedProd.index,
                            selectedLine,
                            qtyInput.toIntOrNull() ?: 5000,
                            rejInput.toIntOrNull() ?: 0
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(Strings.get("openb", lang))
                }
            }
        }

        state.batches.forEach { batch ->
            val checks = PeakFactoryRepository.parseChecks(batch.checksCsv)
            val readings = PeakFactoryRepository.parseMeasurements(batch.measurementsCsv)
            val allPassed = checks.all { it == 1 }
            val (statusKey, statusTone) = when {
                batch.released -> "s0" to PillTone.OK
                checks.contains(2) -> "s1" to PillTone.BAD
                checks.contains(0) -> "s2" to PillTone.WARN
                else -> "s3" to PillTone.OK
            }
            val yieldPct = if (batch.qty > 0) {
                ((batch.qty - batch.rejects).toDouble() / batch.qty) * 100.0
            } else 0.0

            PeakCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = batch.batchId,
                        style = MaterialTheme.typography.titleMedium,
                        color = peak.navy,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPill(text = Strings.get(statusKey, lang), tone = statusTone)
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${batch.productName} · ${Strings.get("line", lang)} ${batch.line} · ${Strings.formatIntSpaced(batch.qty)} ${Strings.get("made", lang)} · ${Strings.get("yield", lang)} ${Strings.formatNum(yieldPct, 1)}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = peak.muted
                )

                if (batch.released && batch.releasedAt.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Verified,
                            contentDescription = null,
                            tint = peak.ok
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${batch.releasedBy} · ${batch.releasedAt}",
                            style = MaterialTheme.typography.labelMedium,
                            color = peak.ok
                        )
                    }
                }

                if (canQc && !batch.released) {
                    Spacer(Modifier.height(8.dp))
                    var rejText by remember(batch.batchId, batch.rejects) {
                        mutableStateOf(batch.rejects.toString())
                    }
                    OutlinedTextField(
                        value = rejText,
                        onValueChange = { raw ->
                            if (raw.all(Char::isDigit)) {
                                rejText = raw
                                raw.toIntOrNull()?.let { onUpdateRejects(batch.batchId, it) }
                            }
                        },
                        label = { Text(Strings.get("rej", lang)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(140.dp)
                    )
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = peak.border.copy(alpha = 0.5f))
                Spacer(Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    (0..5).forEach { ci ->
                        val checkVal = checks[ci]
                        val checkTone = listOf(PillTone.WARN, PillTone.OK, PillTone.BAD)[checkVal.coerceIn(0, 2)]
                        val checkLabel = Strings.get(listOf("pending", "pass", "fail")[checkVal.coerceIn(0, 2)], lang)
                        val spec = PeakCatalog.specRangeForCheck(batch.productName, ci)

                        if (spec != null) {
                            var readingText by remember(batch.batchId, ci, readings[ci]) {
                                mutableStateOf(readings[ci]?.toString() ?: "")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = Strings.get("c$ci", lang),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = "${Strings.get("norml", lang)}: ${spec.start}–${spec.endInclusive}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = peak.muted
                                    )
                                }
                                if (batch.released || !canQc) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = readings[ci]?.toString() ?: "—",
                                            style = TabularSmallStyle
                                        )
                                        StatusPill(text = checkLabel, tone = checkTone)
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = readingText,
                                            onValueChange = { raw ->
                                                readingText = raw
                                                onUpdateReading(batch.batchId, ci, raw)
                                            },
                                            placeholder = { Text(Strings.get("val", lang)) },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            modifier = Modifier
                                                .width(90.dp)
                                                .testTag("qc_reading_${batch.batchId}_$ci")
                                        )
                                        StatusPill(text = checkLabel, tone = checkTone)
                                    }
                                }
                            }
                        } else {
                            // Packaging & Label Integrity toggles
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = Strings.get("c$ci", lang),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    if (batch.released || !canQc) {
                                        StatusPill(text = checkLabel, tone = checkTone)
                                    }
                                }
                                if (!batch.released && canQc) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        (0..2).forEach { opt ->
                                            val key = listOf("pending", "pass", "fail")[opt]
                                            FilterChip(
                                                selected = checkVal == opt,
                                                onClick = { onUpdateToggle(batch.batchId, ci, opt) },
                                                label = { Text(Strings.get(key, lang)) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!batch.released) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onReleaseBatch(batch.batchId) },
                            enabled = canQc && allPassed,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("release_batch_${batch.batchId}")
                        ) {
                            Text(Strings.get("release", lang))
                        }
                        if (canOpenBatch && batch.usedBomCsv.isNotBlank()) {
                            OutlinedButton(
                                onClick = { onCancelBatch(batch.batchId) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = peak.bad),
                                modifier = Modifier.testTag("cancel_batch_${batch.batchId}")
                            ) {
                                Text(Strings.get("cxb", lang))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = Strings.get("spec", lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = peak.muted
                )
            }
        }
    }
}
