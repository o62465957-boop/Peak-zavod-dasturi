package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.i18n.Strings
import com.example.domain.AppLang
import com.example.domain.FinanceCalculator
import com.example.domain.UserRole
import com.example.ui.MainUiState
import com.example.ui.components.MetricKpiCard
import com.example.ui.components.PeakBarChart
import com.example.ui.components.PeakCard
import com.example.ui.components.ScenarioSegmentedControl
import com.example.ui.theme.LocalPeakColors

@Composable
fun HomeScreen(
    state: MainUiState,
    onSelectScenario: (Int) -> Unit,
    onResetDemo: () -> Unit
) {
    val lang = state.lang
    val peak = LocalPeakColors.current
    val role = state.currentRole ?: UserRole.EMPLOYEE
    val sc = state.config.scenarioIdx
    val price = state.config.priceUzs
    val vol = state.config.year1VolM

    val projections = remember(sc, price, vol) {
        (0..2).map { FinanceCalculator.calculateYear(it, sc, price, vol) }
    }
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = Strings.get("home", lang),
            style = MaterialTheme.typography.headlineMedium,
            color = peak.navy
        )

        ScenarioSegmentedControl(
            selectedIdx = sc,
            lang = lang,
            onSelect = onSelectScenario
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricKpiCard(
                label = "${Strings.get("rev", lang)} · ${Strings.get("y1", lang)}",
                value = Strings.formatNum(projections[0].revenueBn),
                unit = Strings.get("bn", lang),
                modifier = Modifier.weight(1f)
            )
            MetricKpiCard(
                label = "${Strings.get("rev", lang)} · ${Strings.get("y3", lang)}",
                value = Strings.formatNum(projections[2].revenueBn),
                unit = Strings.get("bn", lang),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricKpiCard(
                label = "${Strings.get("op", lang)} · ${Strings.get("y1", lang)}",
                value = Strings.formatNum(projections[0].operatingResultBn),
                unit = Strings.get("bn", lang),
                valueColor = if (projections[0].operatingResultBn < 0) peak.bad else peak.ok,
                modifier = Modifier.weight(1f)
            )
            MetricKpiCard(
                label = "${Strings.get("op", lang)} · ${Strings.get("y3", lang)}",
                value = Strings.formatNum(projections[2].operatingResultBn),
                unit = Strings.get("bn", lang),
                valueColor = if (projections[2].operatingResultBn < 0) peak.bad else peak.ok,
                modifier = Modifier.weight(1f)
            )
        }

        val yearLabels = listOf(
            Strings.get("y1", lang),
            Strings.get("y2", lang),
            Strings.get("y3", lang)
        )

        PeakCard {
            Text(
                text = "${Strings.get("rev", lang)}, ${Strings.get("bn", lang)}",
                style = MaterialTheme.typography.labelLarge,
                color = peak.muted
            )
            Spacer(Modifier.height(6.dp))
            PeakBarChart(
                values = projections.map { it.revenueBn },
                labels = yearLabels,
                decimals = 2
            )
        }

        PeakCard {
            Text(
                text = "${Strings.get("op", lang)}, ${Strings.get("bn", lang)}",
                style = MaterialTheme.typography.labelLarge,
                color = peak.muted
            )
            Spacer(Modifier.height(6.dp))
            PeakBarChart(
                values = projections.map { it.operatingResultBn },
                labels = yearLabels,
                decimals = 2
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = Strings.get("demo", lang),
                style = MaterialTheme.typography.labelMedium,
                color = peak.muted,
                modifier = Modifier.weight(1f)
            )
            if (role.canResetDemo) {
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.testTag("reset_demo_button")
                ) {
                    Text(Strings.get("reset", lang))
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(Strings.get("reset", lang)) },
            text = { Text(Strings.get("reset_confirm", lang)) },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDemo()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = peak.bad)
                ) {
                    Text(Strings.get("confirm", lang))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(Strings.get("cancel", lang))
                }
            }
        )
    }
}
