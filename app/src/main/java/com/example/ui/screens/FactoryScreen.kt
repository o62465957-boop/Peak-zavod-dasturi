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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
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
import com.example.domain.PeakCatalog
import com.example.domain.UserRole
import com.example.ui.MainUiState
import com.example.ui.components.PeakCard
import com.example.ui.components.PeakDropdownSelector
import com.example.ui.components.PeakProgressBar
import com.example.ui.components.PeakSectionTitle
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalPeakColors
import com.example.ui.theme.TabularSmallStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FactoryScreen(
    state: MainUiState,
    onOpenBatch: (productIdx: Int, line: String, qty: Int, rejects: Int) -> Unit,
    onRestock: (itemId: Int, amount: Double) -> Unit
) {
    val lang = state.lang
    val peak = LocalPeakColors.current
    val role = state.currentRole ?: UserRole.EMPLOYEE
    val canManage = role.canManageFactory
    val isEmployeeShopFloor = role == UserRole.EMPLOYEE
    val hasLowStock = state.inventory.any { it.onHand < it.minimum }

    var selectedProd by remember { mutableStateOf(PeakCatalog.products.first()) }
    var selectedLine by remember { mutableStateOf("2") }
    var qtyInput by remember { mutableStateOf("5000") }
    var rejInput by remember { mutableStateOf("0") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (isEmployeeShopFloor) {
                "${Strings.get("factory", lang)} · ${Strings.get("shop_floor", lang)}"
            } else {
                Strings.get("factory", lang)
            },
            style = MaterialTheme.typography.headlineMedium,
            color = peak.navy
        )

        if (isEmployeeShopFloor) {
            // Line 1 & Line 2 Live Shop-Floor Status
            PeakSectionTitle(Strings.get("line_status", lang))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("1", "2").forEach { ln ->
                    val lineOrders = state.orders.filter { it.line == ln }
                    PeakCard(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Factory, contentDescription = null, tint = peak.navy)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${Strings.get("line", lang)} $ln",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        StatusPill(text = Strings.get("line_running", lang), tone = PillTone.OK)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${lineOrders.size} ${Strings.get("order", lang)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = peak.muted
                        )
                    }
                }
            }
        }

        if (!isEmployeeShopFloor && hasLowStock) {
            PeakCard(borderColor = peak.bad) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = peak.bad)
                    Text(
                        text = Strings.get("lowWarn", lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = peak.bad
                    )
                }
            }
        }

        if (canManage) {
            PeakCard {
                Text(
                    text = Strings.get("newb", lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = peak.navy
                )
                Spacer(Modifier.height(10.dp))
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
                        modifier = Modifier
                            .weight(1f)
                            .testTag("batch_qty_input")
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

                // Live BOM deduction preview
                val qty = (qtyInput.toIntOrNull() ?: 0).coerceAtLeast(100)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = Strings.get("bom_preview", lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = peak.muted
                )
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectedProd.bomPer1000.forEachIndexed { idx, per1k ->
                        val needed = per1k * qty / 1000.0
                        if (needed > 0.0) {
                            val available = state.inventory.firstOrNull { it.id == idx }?.onHand ?: 0.0
                            val enough = available >= needed
                            StatusPill(
                                text = "${Strings.get("n$idx", lang)}: ${Strings.formatNum(needed, 1)}",
                                tone = if (enough) PillTone.NEUTRAL else PillTone.BAD
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        val q = qtyInput.toIntOrNull() ?: 5000
                        val r = rejInput.toIntOrNull() ?: 0
                        onOpenBatch(selectedProd.index, selectedLine, q, r)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_batch_button")
                ) {
                    Text(Strings.get("openb", lang))
                }
            }
        }

        // Production Orders
        PeakSectionTitle(Strings.get("order", lang))
        PeakCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.orders.forEachIndexed { idx, order ->
                    val pct = if (order.plannedQty > 0) {
                        ((order.actualQty.toDouble() / order.plannedQty) * 100.0).roundToInt()
                    } else 0
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${order.orderCode} · ${order.productName}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f)
                            )
                            StatusPill(
                                text = "${Strings.get("line", lang)} ${order.line}",
                                tone = PillTone.NEUTRAL
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${Strings.get("planned", lang)}: ${Strings.formatIntSpaced(order.plannedQty)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = peak.muted
                            )
                            Text(
                                text = "${Strings.get("actual", lang)}: ${Strings.formatIntSpaced(order.actualQty)} ($pct%)",
                                style = TabularSmallStyle
                            )
                        }
                        PeakProgressBar(
                            progress = (order.actualQty.toFloat() / order.plannedQty.coerceAtLeast(1)),
                            color = if (pct >= 100) peak.ok else peak.ice
                        )
                    }
                    if (idx < state.orders.lastIndex) {
                        HorizontalDivider(color = peak.border.copy(alpha = 0.5f))
                    }
                }
            }
        }

        // Raw Material Warehouse Inventory (hidden from shop-floor employee)
        if (!isEmployeeShopFloor) {
            PeakSectionTitle(Strings.get("item", lang))
            PeakCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.inventory.forEachIndexed { idx, item ->
                        var addAmount by remember(item.id) { mutableStateOf("") }
                        val low = item.onHand < item.minimum
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = Strings.get("n${item.id}", lang),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${Strings.get("have", lang)}: ${Strings.formatIntSpaced(item.onHand)} · ${Strings.get("min", lang)}: ${Strings.formatIntSpaced(item.minimum)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = peak.muted
                                    )
                                }
                                StatusPill(
                                    text = Strings.get(if (low) "lowS" else "okS", lang),
                                    tone = if (low) PillTone.BAD else PillTone.OK
                                )
                            }
                            if (canManage) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = addAmount,
                                        onValueChange = { addAmount = it },
                                        placeholder = { Text(Strings.get("restock", lang)) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("restock_input_${item.id}")
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val amt = addAmount.replace(',', '.').toDoubleOrNull() ?: 0.0
                                            if (amt > 0.0) {
                                                onRestock(item.id, amt)
                                                addAmount = ""
                                            }
                                        },
                                        modifier = Modifier.testTag("restock_btn_${item.id}")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = Strings.get("restock", lang))
                                    }
                                }
                            }
                        }
                        if (idx < state.inventory.lastIndex) {
                            HorizontalDivider(color = peak.border.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}
