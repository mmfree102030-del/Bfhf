package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ProductEntity
import com.example.data.preferences.AppLanguage
import com.example.ui.StockSummary
import com.example.ui.components.SummaryMetricCard
import com.example.ui.theme.LocalPosColors
import com.example.util.Formatters
import com.example.util.PosStrings

@Composable
fun StockScreen(
    lang: AppLanguage,
    strings: PosStrings,
    summary: StockSummary,
    products: List<ProductEntity>,
    searchQuery: String,
    lowStockOnly: Boolean,
    addQuantities: Map<Long, String>,
    onSearchChange: (String) -> Unit,
    onToggleLowStock: () -> Unit,
    onAddQtyChange: (Long, String) -> Unit,
    onAddStock: (Long) -> Unit,
) {
    val posColors = LocalPosColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // 4 Summary Metric Cards (2x2 grid)
        item(key = "stock_metrics") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SummaryMetricCard(
                        title = strings.totalProductsCard,
                        value = Formatters.formatNumber(summary.totalProducts, lang),
                        icon = Icons.Filled.Inventory2,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    SummaryMetricCard(
                        title = strings.totalStockUnitsCard,
                        value = Formatters.formatNumber(summary.totalUnits, lang),
                        icon = Icons.Filled.Inventory,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SummaryMetricCard(
                        title = strings.stockCostValueCard,
                        value = Formatters.formatCurrency(summary.totalCostValue, lang),
                        icon = Icons.Filled.AttachMoney,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    SummaryMetricCard(
                        title = strings.lowStockCard,
                        value = Formatters.formatNumber(summary.lowStockCount, lang),
                        icon = Icons.Filled.Warning,
                        containerColor = posColors.warningContainer,
                        contentColor = posColors.warning,
                        isActiveFilter = lowStockOnly,
                        onClick = onToggleLowStock,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("low_stock_filter_card"),
                    )
                }
            }
        }

        // Search & Low Stock Filter Chip
        item(key = "stock_search_bar") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(strings.searchStockHint) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stock_search_input"),
                )

                if (lowStockOnly) {
                    FilterChip(
                        selected = true,
                        onClick = onToggleLowStock,
                        label = { Text(strings.lowStockFilterActive) },
                        trailingIcon = { Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = posColors.warningContainer,
                            selectedLabelColor = posColors.warning,
                        ),
                    )
                }
            }
        }

        // Stock Items List
        items(products, key = { it.id }) { product ->
            val qtyInput = addQuantities[product.id] ?: "1"
            val isLow = product.stock <= 5
            val isOut = product.stock <= 0

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${product.brand} • ${Formatters.formatCurrency(product.costPrice, lang)} / ${Formatters.formatCurrency(product.sellingPrice, lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Surface(
                            color = when {
                                isOut -> MaterialTheme.colorScheme.errorContainer
                                isLow -> posColors.warningContainer
                                else -> posColors.successContainer
                            },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = when {
                                    isOut -> "${strings.outOfStockBadge} (0)"
                                    isLow -> "${strings.lowStockBadge}: ${Formatters.formatNumber(product.stock, lang)}"
                                    else -> "${strings.currentStockLabel}: ${Formatters.formatNumber(product.stock, lang)}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isOut -> MaterialTheme.colorScheme.error
                                    isLow -> posColors.warning
                                    else -> posColors.success
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = qtyInput,
                            onValueChange = { onAddQtyChange(product.id, it) },
                            label = { Text(strings.addQtyLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .width(110.dp)
                                .testTag("stock_qty_input_${product.id}"),
                        )
                        Button(
                            onClick = { onAddStock(product.id) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_stock_button_${product.id}"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.addStockBtn)
                        }
                    }
                }
            }
        }
    }
}
