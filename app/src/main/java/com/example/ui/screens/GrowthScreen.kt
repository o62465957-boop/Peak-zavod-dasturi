package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.i18n.Strings
import com.example.domain.StrategicBenchmarks
import com.example.ui.MainUiState
import com.example.ui.components.LaunchGanttCard
import com.example.ui.components.PeakBarChart
import com.example.ui.components.PeakCard
import com.example.ui.components.PeakSectionTitle
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalPeakColors
import com.example.ui.theme.TabularSmallStyle
import kotlin.math.roundToInt

@Composable
fun GrowthScreen(
    state: MainUiState,
    onUpdateKpi: (Int, String) -> Unit
) {
    val lang = state.lang
    val peak = LocalPeakColors.current
    val canEdit = state.currentRole?.canEditGrowthKpis == true
    val kpiActuals = state.config.kpiActualsCsv.split(",").let { list ->
        List(7) { idx -> list.getOrElse(idx) { "" } }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = Strings.get("growth", lang),
            style = MaterialTheme.typography.headlineMedium,
            color = peak.navy
        )

        PeakCard {
            Text(
                text = Strings.get("qs", lang),
                style = MaterialTheme.typography.labelLarge,
                color = peak.muted
            )
            Spacer(Modifier.height(6.dp))
            PeakBarChart(
                values = StrategicBenchmarks.quarterlySalesM,
                labels = listOf("Q1", "Q2", "Q3", "Q4"),
                decimals = 1
            )
        }

        PeakCard {
            Text(
                text = Strings.get("outl", lang),
                style = MaterialTheme.typography.labelLarge,
                color = peak.muted
            )
            Spacer(Modifier.height(6.dp))
            PeakBarChart(
                values = StrategicBenchmarks.cumulativeOutlets.map { it.second },
                labels = StrategicBenchmarks.cumulativeOutlets.map { "${it.first} ${Strings.get("mo", lang)}" },
                decimals = 0
            )
        }

        PeakSectionTitle(Strings.get("kpi", lang))

        PeakCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StrategicBenchmarks.kpiTargets.forEachIndexed { idx, target ->
                    val rawActual = kpiActuals[idx]
                    val numActual = rawActual.replace(',', '.').toDoubleOrNull()
                    val pct = numActual?.let { (it / target) * 100.0 }
                    val targetFormatted = if (target % 1.0 == 0.0) {
                        Strings.formatIntSpaced(target)
                    } else {
                        Strings.formatNum(target, 2)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = Strings.get("k$idx", lang),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "${Strings.get("tgt", lang)}: $targetFormatted",
                                style = MaterialTheme.typography.labelSmall,
                                color = peak.muted
                            )
                            if (pct != null) {
                                Spacer(Modifier.height(4.dp))
                                val rounded = pct.roundToInt()
                                val tone = when {
                                    pct >= 100.0 -> PillTone.OK
                                    pct >= 70.0 -> PillTone.WARN
                                    else -> PillTone.BAD
                                }
                                val statusKey = when {
                                    pct >= 100.0 -> "ds"
                                    pct >= 70.0 -> "dp"
                                    else -> "db"
                                }
                                StatusPill(
                                    text = "$rounded% · ${Strings.get(statusKey, lang)}",
                                    tone = tone
                                )
                            }
                        }

                        OutlinedTextField(
                            value = rawActual,
                            onValueChange = { onUpdateKpi(idx, it) },
                            enabled = canEdit,
                            label = { Text(Strings.get("act", lang)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = TabularSmallStyle,
                            modifier = Modifier
                                .width(116.dp)
                                .testTag("kpi_input_$idx")
                        )
                    }
                    if (idx < StrategicBenchmarks.kpiTargets.lastIndex) {
                        HorizontalDivider(color = peak.border.copy(alpha = 0.5f))
                    }
                }
            }
        }

        PeakSectionTitle(Strings.get("tlt", lang))
        LaunchGanttCard(lang = lang)

        PeakSectionTitle(Strings.get("segt", lang))
        val segmentSkus = listOf("Frost, Berry 0.33–0.5 L", "Citrus, Zero", "1.0 L PET, 6-pack", "Zero")
        PeakCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                (0..3).forEach { idx ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = Strings.get("g$idx", lang),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = segmentSkus[idx],
                                style = MaterialTheme.typography.labelSmall,
                                color = peak.muted
                            )
                        }
                        StatusPill(
                            text = Strings.get(if (idx < 2) "pm" else "ps", lang),
                            tone = if (idx < 2) PillTone.OK else PillTone.NEUTRAL
                        )
                    }
                    if (idx < 3) HorizontalDivider(color = peak.border.copy(alpha = 0.4f))
                }
            }
        }
    }
}
