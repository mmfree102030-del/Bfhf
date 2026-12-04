package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExpenseEntity
import com.example.data.local.SaleWithItems
import com.example.data.preferences.AppLanguage
import com.example.ui.ReportData
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.SummaryMetricCard
import com.example.ui.theme.LocalPosColors
import com.example.util.Formatters
import com.example.util.PosStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    lang: AppLanguage,
    strings: PosStrings,
    fromDateInput: String,
    toDateInput: String,
    report: ReportData,
    onFromDateChange: (String) -> Unit,
    onToDateChange: (String) -> Unit,
    onShowReport: () -> Unit,
    onViewInvoice: (SaleWithItems) -> Unit,
    onDeleteExpense: (Long) -> Unit,
) {
    val posColors = LocalPosColors.current
    var pickingFromDate by remember { mutableStateOf(false) }
    var pickingToDate by remember { mutableStateOf(false) }
    var pendingDeleteExpense by remember { mutableStateOf<ExpenseEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Date Range Filter Card
        item(key = "date_filter") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DateFieldButton(
                            label = strings.fromDateLabel,
                            dateKey = fromDateInput,
                            lang = lang,
                            onClick = { pickingFromDate = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("report_from_date_button"),
                        )
                        DateFieldButton(
                            label = strings.toDateLabel,
                            dateKey = toDateInput,
                            lang = lang,
                            onClick = { pickingToDate = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("report_to_date_button"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = "${strings.salesCountLabel}: ${Formatters.formatNumber(report.salesCount, lang)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                        Button(
                            onClick = onShowReport,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("show_report_button"),
                        ) {
                            Icon(Icons.Filled.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.showReportBtn)
                        }
                    }
                }
            }
        }

        // 4 Summary Metric Cards
        item(key = "report_summary_cards") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SummaryMetricCard(
                        title = strings.totalSalesCard,
                        value = Formatters.formatCurrency(report.totalSales, lang),
                        icon = Icons.Filled.PointOfSale,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    SummaryMetricCard(
                        title = strings.grossProfitCard,
                        value = Formatters.formatCurrency(report.grossProfit, lang),
                        icon = Icons.Filled.TrendingUp,
                        containerColor = posColors.successContainer,
                        contentColor = posColors.success,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SummaryMetricCard(
                        title = strings.totalExpensesCard,
                        value = Formatters.formatCurrency(report.totalExpenses, lang),
                        icon = Icons.Filled.MoneyOff,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    SummaryMetricCard(
                        title = strings.netProfitCard,
                        value = Formatters.formatCurrency(report.netProfit, lang),
                        icon = Icons.Filled.AccountBalanceWallet,
                        containerColor = if (report.netProfit >= 0) posColors.successContainer else MaterialTheme.colorScheme.errorContainer,
                        contentColor = if (report.netProfit >= 0) posColors.success else MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Table 1: Sales Details
        item(key = "sales_details_header") {
            Text(
                text = "${strings.salesDetailsTitle} (${Formatters.formatNumber(report.sales.size, lang)})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        if (report.sales.isEmpty()) {
            item(key = "empty_sales") {
                EmptyReportCard(text = strings.noSalesInRange)
            }
        } else {
            item(key = "sales_table") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(strings.invoiceCol, fontWeight = FontWeight.Bold, modifier = Modifier.width(130.dp), style = MaterialTheme.typography.labelMedium)
                            Text(strings.customerCol, fontWeight = FontWeight.Bold, modifier = Modifier.width(120.dp), style = MaterialTheme.typography.labelMedium)
                            Text(strings.statusCol, fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp), style = MaterialTheme.typography.labelMedium)
                            Text(strings.amountCol, fontWeight = FontWeight.Bold, modifier = Modifier.width(85.dp), style = MaterialTheme.typography.labelMedium)
                            Text(strings.profitCol, fontWeight = FontWeight.Bold, modifier = Modifier.width(85.dp), style = MaterialTheme.typography.labelMedium)
                            Text("", modifier = Modifier.width(96.dp))
                        }
                        HorizontalDivider()
                        report.sales.forEach { saleWithItems ->
                            val s = saleWithItems.sale
                            val isPaid = s.paymentStatus == "PAID"
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(modifier = Modifier.width(130.dp)) {
                                    Text(s.invoiceNumber, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(Formatters.formatDateTime(s.timestamp, lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                                Text(
                                    text = s.customerName.ifBlank { strings.walkInCustomer },
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(120.dp),
                                )
                                Surface(
                                    color = if (isPaid) posColors.successContainer else posColors.warningContainer,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.width(80.dp),
                                ) {
                                    Text(
                                        text = s.paymentStatus,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPaid) posColors.success else posColors.warning,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    )
                                }
                                Text(
                                    text = Formatters.formatCurrency(s.totalAmount, lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(85.dp),
                                )
                                Text(
                                    text = Formatters.formatCurrency(s.totalProfit, lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = posColors.success,
                                    modifier = Modifier.width(85.dp),
                                )
                                OutlinedButton(
                                    onClick = { onViewInvoice(saleWithItems) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .width(96.dp)
                                        .height(36.dp)
                                        .testTag("view_invoice_${s.id}"),
                                ) {
                                    Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.viewInvoiceBtn, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        }
                    }
                }
            }
        }

        // Table 2: Product Sales
        item(key = "product_sales_header") {
            Text(
                text = "${strings.productSalesTitle} (${Formatters.formatNumber(report.productSales.size, lang)})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        if (report.productSales.isEmpty()) {
            item(key = "empty_product_sales") {
                EmptyReportCard(text = strings.noSalesInRange)
            }
        } else {
            item(key = "product_sales_table") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(strings.productCol, fontWeight = FontWeight.Bold, modifier = Modifier.width(175.dp), style = MaterialTheme.typography.labelMedium)
                            Text(strings.qtySoldCol, fontWeight = FontWeight.Bold, modifier = Modifier.width(70.dp), style = MaterialTheme.typography.labelMedium)
                            Text(strings.revenueCol, fontWeight = FontWeight.Bold, modifier = Modifier.width(95.dp), style = MaterialTheme.typography.labelMedium)
                            Text(strings.profitCol, fontWeight = FontWeight.Bold, modifier = Modifier.width(95.dp), style = MaterialTheme.typography.labelMedium)
                        }
                        HorizontalDivider()
                        report.productSales.forEach { row ->
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(modifier = Modifier.width(175.dp)) {
                                    Text(row.productName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${row.brand} • ${row.category}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(Formatters.formatNumber(row.qtySold, lang), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(70.dp))
                                Text(Formatters.formatCurrency(row.totalRevenue, lang), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(95.dp))
                                Text(Formatters.formatCurrency(row.totalProfit, lang), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = posColors.success, modifier = Modifier.width(95.dp))
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        }
                    }
                }
            }
        }

        // Table 3: Expense Details
        item(key = "expense_details_header") {
            Text(
                text = "${strings.expenseDetailsTitle} (${Formatters.formatNumber(report.expenses.size, lang)})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        if (report.expenses.isEmpty()) {
            item(key = "empty_expenses") {
                EmptyReportCard(text = strings.noExpensesInRange)
            }
        } else {
            items(report.expenses, key = { "rep_exp_${it.id}" }) { exp ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exp.category,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            if (exp.description.isNotBlank()) {
                                Text(
                                    text = exp.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = Formatters.formatDateTime(exp.timestamp, lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = Formatters.formatCurrency(exp.amount, lang),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            IconButton(
                                onClick = { pendingDeleteExpense = exp },
                                modifier = Modifier.testTag("report_delete_expense_${exp.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = strings.deleteBtn,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (pickingFromDate) {
        DatePickerModal(
            initialDateKey = fromDateInput,
            onDateSelected = {
                onFromDateChange(it)
                pickingFromDate = false
            },
            onDismiss = { pickingFromDate = false },
        )
    }

    if (pickingToDate) {
        DatePickerModal(
            initialDateKey = toDateInput,
            onDateSelected = {
                onToDateChange(it)
                pickingToDate = false
            },
            onDismiss = { pickingToDate = false },
        )
    }

    pendingDeleteExpense?.let { target ->
        ConfirmActionDialog(
            title = strings.confirmDeleteExpenseTitle,
            message = "${strings.confirmDeleteExpenseMsg}\n(${target.category}: ${Formatters.formatCurrency(target.amount, lang)})",
            confirmText = strings.deleteBtn,
            cancelText = strings.cancelBtn,
            isDestructive = true,
            onConfirm = {
                onDeleteExpense(target.id)
                pendingDeleteExpense = null
            },
            onDismiss = { pendingDeleteExpense = null },
        )
    }
}

@Composable
private fun DateFieldButton(
    label: String,
    dateKey: String,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.CalendarToday,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = Formatters.formatDisplayDateKey(dateKey, lang),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun EmptyReportCard(text: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerModal(
    initialDateKey: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val initialMillis = remember(initialDateKey) {
        runCatching {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            fmt.parse(initialDateKey)?.time
        }.getOrNull() ?: System.currentTimeMillis()
    }
    val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = state.selectedDateMillis ?: initialMillis
                    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                    onDateSelected(fmt.format(Date(millis)))
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    ) {
        DatePicker(state = state)
    }
}
