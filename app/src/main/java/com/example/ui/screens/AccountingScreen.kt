package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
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
import com.example.domain.ChartAccount
import com.example.domain.UserRole
import com.example.domain.UzbekistanNasChart
import com.example.ui.MainUiState
import com.example.ui.components.PeakCard
import com.example.ui.components.PeakDropdownSelector
import com.example.ui.components.PeakSectionTitle
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalPeakColors
import com.example.ui.theme.TabularSmallStyle
import kotlin.math.abs

@Composable
fun AccountingScreen(
    state: MainUiState,
    onPostEntry: (dr: String, cr: String, amountM: Double, note: String) -> Unit,
    onPayrollAction: (isAccrual: Boolean) -> Unit,
    onAddDoc: (docKind: Int, docNo: String, amountM: Double) -> Unit
) {
    val lang = state.lang
    val peak = LocalPeakColors.current
    val role = state.currentRole ?: UserRole.EMPLOYEE
    val canPost = role.canManageAccounting

    val balances = remember(state.journalEntries) {
        UzbekistanNasChart.accounts.associateWith { acc ->
            var d = 0.0
            var c = 0.0
            state.journalEntries.forEach { e ->
                if (e.drAccount == acc.code) d += e.amountM
                if (e.crAccount == acc.code) c += e.amountM
            }
            if (acc.isPassive) acc.openingBalanceM + c - d else acc.openingBalanceM + d - c
        }
    }
    val totalActive = UzbekistanNasChart.accounts.filter { !it.isPassive }.sumOf { balances[it] ?: 0.0 }
    val totalPassive = UzbekistanNasChart.accounts.filter { it.isPassive }.sumOf { balances[it] ?: 0.0 }
    val isBalanced = abs(totalActive - totalPassive) < 0.01
    val payrollFundM = state.hrPositions.sumOf { it.plannedCount * it.salaryM }

    var drAccount by remember { mutableStateOf(UzbekistanNasChart.accounts[3]) }
    var crAccount by remember { mutableStateOf(UzbekistanNasChart.accounts[8]) }
    var amtInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }

    var docKind by remember { mutableStateOf(0) }
    var docNo by remember { mutableStateOf("") }
    var docAmt by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = Strings.get("books", lang),
            style = MaterialTheme.typography.headlineMedium,
            color = peak.navy
        )

        if (!canPost) {
            PeakCard(borderColor = peak.warn) {
                Text(
                    text = Strings.get("bk_ro", lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = peak.muted
                )
            }
        }

        PeakCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Strings.get("bk_coa", lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = peak.navy,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(
                    text = Strings.get(if (isBalanced) "bk_eq" else "bk_ne", lang),
                    tone = if (isBalanced) PillTone.OK else PillTone.BAD
                )
            }
            Spacer(Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                UzbekistanNasChart.accounts.forEach { acc ->
                    val bal = balances[acc] ?: 0.0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${acc.code} · ${Strings.get(acc.labelKey, lang)}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = Strings.get(if (acc.isPassive) "bk_p" else "bk_a", lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = peak.muted
                            )
                        }
                        Text(
                            text = Strings.formatNum(bal, 1),
                            style = TabularSmallStyle,
                            color = peak.navy
                        )
                    }
                    HorizontalDivider(color = peak.border.copy(alpha = 0.4f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${Strings.get("bk_a", lang)} / ${Strings.get("bk_p", lang)}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "${Strings.formatNum(totalActive, 1)} / ${Strings.formatNum(totalPassive, 1)}",
                        style = TabularSmallStyle,
                        color = if (isBalanced) peak.ok else peak.bad
                    )
                }
            }
        }

        if (canPost) {
            PeakCard {
                Text(
                    text = Strings.get("bk_post", lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = peak.navy
                )
                Spacer(Modifier.height(8.dp))
                PeakDropdownSelector(
                    label = Strings.get("bk_dr", lang),
                    items = UzbekistanNasChart.accounts,
                    selectedItem = drAccount,
                    itemLabel = { "${it.code} ${Strings.get(it.labelKey, lang)}" },
                    onSelect = { drAccount = it }
                )
                Spacer(Modifier.height(8.dp))
                PeakDropdownSelector(
                    label = Strings.get("bk_cr", lang),
                    items = UzbekistanNasChart.accounts,
                    selectedItem = crAccount,
                    itemLabel = { "${it.code} ${Strings.get(it.labelKey, lang)}" },
                    onSelect = { crAccount = it }
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = amtInput,
                        onValueChange = { amtInput = it },
                        label = { Text(Strings.get("bk_amt", lang)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("journal_amount_input")
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text(Strings.get("bk_nt", lang)) },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val amt = amtInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                        if (amt > 0.0 && drAccount.code != crAccount.code) {
                            onPostEntry(drAccount.code, crAccount.code, amt, noteInput)
                            amtInput = ""
                            noteInput = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_journal_button")
                ) {
                    Text(Strings.get("bk_post", lang))
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onPayrollAction(true) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("accrue_payroll_button")
                ) {
                    Text("${Strings.get("bk_pay", lang)} · ${Strings.formatNum(payrollFundM, 1)}")
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { onPayrollAction(false) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pay_wages_button")
                ) {
                    Text(Strings.get("bk_paid", lang))
                }
            }
        }

        PeakSectionTitle(Strings.get("bk_jr", lang))
        PeakCard {
            if (state.journalEntries.isEmpty()) {
                Text("—", color = peak.muted)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.journalEntries.take(12).forEach { e ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${Strings.get("bk_dr", lang)} ${e.drAccount} → ${Strings.get("bk_cr", lang)} ${e.crAccount}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${e.timestamp}${if (e.note.isNotBlank()) " · ${e.note}" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = peak.muted
                                )
                            }
                            Text(
                                text = Strings.formatNum(e.amountM, 1),
                                style = TabularSmallStyle,
                                color = peak.navy
                            )
                        }
                        HorizontalDivider(color = peak.border.copy(alpha = 0.4f))
                    }
                }
            }
        }

        PeakSectionTitle(Strings.get("bk_docs", lang))
        PeakCard {
            if (canPost) {
                PeakDropdownSelector(
                    label = Strings.get("bk_docs", lang),
                    items = listOf(0, 1, 2, 3),
                    selectedItem = docKind,
                    itemLabel = { Strings.get("bk_d$it", lang) },
                    onSelect = { docKind = it }
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = docNo,
                        onValueChange = { docNo = it },
                        label = { Text(Strings.get("bk_no", lang)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = docAmt,
                        onValueChange = { docAmt = it },
                        label = { Text(Strings.get("bk_amt", lang)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (docNo.isNotBlank()) {
                            onAddDoc(docKind, docNo, docAmt.replace(',', '.').toDoubleOrNull() ?: 0.0)
                            docNo = ""
                            docAmt = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(Strings.get("bk_add", lang))
                }
                Spacer(Modifier.height(10.dp))
            }

            if (state.financialDocs.isEmpty()) {
                Text("—", color = peak.muted)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.financialDocs.take(12).forEach { d ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${Strings.get("bk_d${d.docKind}", lang)} #${d.docNumber}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = d.timestamp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = peak.muted
                                )
                            }
                            Text(
                                text = Strings.formatNum(d.amountM, 1),
                                style = TabularSmallStyle,
                                color = peak.navy
                            )
                        }
                        HorizontalDivider(color = peak.border.copy(alpha = 0.4f))
                    }
                }
            }
        }
    }
}
