package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.Strings
import com.example.domain.FinanceCalculator
import com.example.domain.UserRole
import com.example.ui.MainUiState
import com.example.ui.components.CvpBreakEvenChart
import com.example.ui.components.MetricKpiCard
import com.example.ui.components.PeakCard
import com.example.ui.components.PeakProgressBar
import com.example.ui.components.PeakSectionTitle
import com.example.ui.components.ScenarioSegmentedControl
import com.example.ui.theme.LocalPeakColors
import com.example.ui.theme.TabularSmallStyle
import kotlin.math.roundToInt

@Composable
fun FinanceScreen(
    state: MainUiState,
    onSelectScenario: (Int) -> Unit,
    onPriceChange: (Int) -> Unit,
    onVolumeChange: (Double) -> Unit
) {
    val lang = state.lang
    val peak = LocalPeakColors.current
    val haptics = LocalHapticFeedback.current
    val canEdit = state.currentRole?.canEditFinance == true
    val sc = state.config.scenarioIdx
    val price = state.config.priceUzs
    val vol = state.config.year1VolM

    val y1 = remember(sc, price, vol) {
        FinanceCalculator.calculateYear(0, sc, price, vol)
    }
    val payback = remember(sc, price, vol) {
        FinanceCalculator.calculatePaybackMonths(sc, price, vol)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = Strings.get("finance", lang),
            style = MaterialTheme.typography.headlineMedium,
            color = peak.navy
        )

        ScenarioSegmentedControl(
            selectedIdx = sc,
            lang = lang,
            onSelect = onSelectScenario
        )

        PeakCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(Strings.get("price", lang), style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = Strings.formatIntSpaced(price),
                    style = TabularSmallStyle,
                    color = peak.navy
                )
            }
            Slider(
                value = price.toFloat(),
                onValueChange = { raw ->
                    val stepped = ((raw / 60f).roundToInt() * 60).coerceIn(3240, 4140)
                    if (stepped != price) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPriceChange(stepped)
                    }
                },
                valueRange = 3240f..4140f,
                steps = 14,
                enabled = canEdit,
                colors = SliderDefaults.colors(
                    thumbColor = peak.navy,
                    activeTrackColor = peak.ice
                ),
                modifier = Modifier.testTag("finance_price_slider")
            )

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(Strings.get("vol", lang), style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = Strings.formatNum(vol, 1),
                    style = TabularSmallStyle,
                    color = peak.navy
                )
            }
            Slider(
                value = vol.toFloat(),
                onValueChange = { raw ->
                    val stepped = (raw * 10f).roundToInt() / 10.0
                    if (stepped != vol) {
                        onVolumeChange(stepped.coerceIn(2.0, 8.0))
                    }
                },
                valueRange = 2.0f..8.0f,
                enabled = canEdit,
                colors = SliderDefaults.colors(
                    thumbColor = peak.navy,
                    activeTrackColor = peak.ice
                ),
                modifier = Modifier.testTag("finance_volume_slider")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricKpiCard(
                label = "${Strings.get("op", lang)} · ${Strings.get("y1", lang)}",
                value = Strings.formatNum(y1.operatingResultBn),
                unit = Strings.get("bn", lang),
                valueColor = if (y1.operatingResultBn < 0) peak.bad else peak.ok,
                modifier = Modifier.weight(1f)
            )
            MetricKpiCard(
                label = Strings.get("be", lang),
                value = Strings.formatNum(y1.breakEvenM),
                unit = Strings.get("mu", lang),
                modifier = Modifier.weight(1f)
            )
            MetricKpiCard(
                label = Strings.get("pay", lang),
                value = payback?.let { Strings.formatNum(it, 1) } ?: "—",
                unit = Strings.get("mo", lang),
                modifier = Modifier.weight(1f)
            )
        }

        PeakCard {
            Text(
                text = Strings.get("be", lang),
                style = MaterialTheme.typography.titleMedium,
                color = peak.navy
            )
            Spacer(Modifier.height(8.dp))
            CvpBreakEvenChart(
                projection = y1,
                priceUzs = price,
                fixedPlusMktBn = y1.totalFixedPlusMktBn,
                lang = lang
            )
        }

        PeakSectionTitle(Strings.get("bud", lang))

        PeakCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FinanceCalculator.marketingBudgetBreakdown.forEachIndexed { idx, amount ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = Strings.get("b$idx", lang),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "${Strings.formatNum(amount, 1)} ${Strings.get("bn", lang)}",
                                style = TabularSmallStyle.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        PeakProgressBar(progress = amount.toFloat())
                    }
                }
            }
        }
    }
}
