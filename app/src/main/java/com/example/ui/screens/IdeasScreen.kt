package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.i18n.Strings
import com.example.domain.AppLang
import com.example.domain.StrategicBenchmarks
import com.example.ui.components.PeakCard
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalPeakColors

@Composable
fun IdeasScreen(lang: AppLang) {
    val peak = LocalPeakColors.current

    val sortedBusinessIdeas = remember {
        StrategicBenchmarks.businessIdeas
            .mapIndexed { idx, (impact, effort) -> idx to (impact.toDouble() / effort) }
            .sortedByDescending { it.second }
    }
    val sortedAppProposals = remember {
        StrategicBenchmarks.appIdeas
            .mapIndexed { idx, (impact, effort) -> idx to (impact.toDouble() / effort) }
            .sortedByDescending { it.second }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = Strings.get("ideas", lang),
            style = MaterialTheme.typography.headlineMedium,
            color = peak.navy
        )

        PeakCard {
            Text(
                text = Strings.get("risk", lang),
                style = MaterialTheme.typography.titleMedium,
                color = peak.navy
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StrategicBenchmarks.riskScores.forEachIndexed { idx, score ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Strings.get("r$idx", lang),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(
                            text = score.toString(),
                            tone = when {
                                score >= 15 -> PillTone.BAD
                                score >= 12 -> PillTone.WARN
                                else -> PillTone.NEUTRAL
                            }
                        )
                    }
                    if (idx < StrategicBenchmarks.riskScores.lastIndex) {
                        HorizontalDivider(color = peak.border.copy(alpha = 0.4f))
                    }
                }
            }
        }

        PeakCard {
            Text(
                text = Strings.get("bi", lang),
                style = MaterialTheme.typography.titleMedium,
                color = peak.navy
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sortedBusinessIdeas.forEachIndexed { pos, (idx, ratio) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Strings.get("i$idx", lang),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(text = Strings.formatNum(ratio, 1), tone = PillTone.OK)
                    }
                    if (pos < sortedBusinessIdeas.lastIndex) {
                        HorizontalDivider(color = peak.border.copy(alpha = 0.4f))
                    }
                }
            }
        }

        PeakCard {
            Text(
                text = Strings.get("ai", lang),
                style = MaterialTheme.typography.titleMedium,
                color = peak.navy
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sortedAppProposals.forEachIndexed { pos, (idx, ratio) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Strings.get("u$idx", lang),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(text = Strings.formatNum(ratio, 1), tone = PillTone.OK)
                    }
                    if (pos < sortedAppProposals.lastIndex) {
                        HorizontalDivider(color = peak.border.copy(alpha = 0.4f))
                    }
                }
            }
        }
    }
}
