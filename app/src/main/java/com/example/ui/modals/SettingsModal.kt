package com.example.ui.modals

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.preferences.HeaderAlignment
import com.example.data.preferences.InvoiceSettings
import com.example.data.preferences.ThermalPaperSize
import com.example.ui.components.ConfirmActionDialog
import com.example.util.PosStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsModal(
    strings: PosStrings,
    brands: List<String>,
    categories: List<String>,
    invoiceSettings: InvoiceSettings,
    onAddBrand: (String) -> Unit,
    onRenameBrand: (String, String) -> Unit,
    onDeleteBrand: (String) -> Unit,
    onAddCategory: (String) -> Unit,
    onRenameCategory: (String, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveInvoiceSettings: (InvoiceSettings) -> Unit,
    onResetSampleData: () -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var newBrand by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<Pair<Boolean, String>?>(null) } // true=brand, false=category
    var renameValue by remember { mutableStateOf("") }
    var showResetConfirm by remember { mutableStateOf(false) }

    var draftInvoice by remember(invoiceSettings) { mutableStateOf(invoiceSettings) }
    var customWidthText by remember(invoiceSettings) { mutableStateOf(invoiceSettings.customPaperWidthMm.toString()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(strings.settingsTitle, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_settings_modal"),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = strings.closeBtn)
                        }
                    },
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(strings.catalogSettingsTab) },
                        modifier = Modifier.testTag("settings_catalog_tab"),
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(strings.invoiceSettingsTab) },
                        modifier = Modifier.testTag("settings_invoice_tab"),
                    )
                }

                if (selectedTab == 0) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Brands Section
                        item(key = "brands_card") {
                            CatalogManagementCard(
                                title = strings.brandsSectionTitle,
                                items = brands,
                                inputValue = newBrand,
                                inputHint = strings.addBrandHint,
                                addBtnLabel = strings.addBtn,
                                onInputChange = { newBrand = it },
                                onAdd = {
                                    if (newBrand.isNotBlank()) {
                                        onAddBrand(newBrand)
                                        newBrand = ""
                                    }
                                },
                                onRename = { item ->
                                    renameTarget = true to item
                                    renameValue = item
                                },
                                onDelete = onDeleteBrand,
                                tagPrefix = "brand",
                            )
                        }

                        // Categories Section
                        item(key = "categories_card") {
                            CatalogManagementCard(
                                title = strings.categoriesSectionTitle,
                                items = categories,
                                inputValue = newCategory,
                                inputHint = strings.addCategoryHint,
                                addBtnLabel = strings.addBtn,
                                onInputChange = { newCategory = it },
                                onAdd = {
                                    if (newCategory.isNotBlank()) {
                                        onAddCategory(newCategory)
                                        newCategory = ""
                                    }
                                },
                                onRename = { item ->
                                    renameTarget = false to item
                                    renameValue = item
                                },
                                onDelete = onDeleteCategory,
                                tagPrefix = "category",
                            )
                        }

                        // Sample Data Reset Option
                        item(key = "reset_sample_card") {
                            OutlinedButton(
                                onClick = { showResetConfirm = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("reset_sample_data_button"),
                            ) {
                                Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(strings.resetSampleDataBtn)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item(key = "invoice_fields") {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedTextField(
                                        value = draftInvoice.shopName,
                                        onValueChange = { draftInvoice = draftInvoice.copy(shopName = it) },
                                        label = { Text(strings.shopNameLabel) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    OutlinedTextField(
                                        value = draftInvoice.subtitle,
                                        onValueChange = { draftInvoice = draftInvoice.copy(subtitle = it) },
                                        label = { Text(strings.subtitleLabel) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        OutlinedTextField(
                                            value = draftInvoice.invoiceLabel,
                                            onValueChange = { draftInvoice = draftInvoice.copy(invoiceLabel = it) },
                                            label = { Text(strings.invoiceLabelSetting) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                        OutlinedTextField(
                                            value = draftInvoice.dateLabel,
                                            onValueChange = { draftInvoice = draftInvoice.copy(dateLabel = it) },
                                            label = { Text(strings.dateLabelSetting) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        OutlinedTextField(
                                            value = draftInvoice.customerLabel,
                                            onValueChange = { draftInvoice = draftInvoice.copy(customerLabel = it) },
                                            label = { Text(strings.customerLabelSetting) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                        OutlinedTextField(
                                            value = draftInvoice.totalLabel,
                                            onValueChange = { draftInvoice = draftInvoice.copy(totalLabel = it) },
                                            label = { Text(strings.totalLabelSetting) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }

                                    Text(
                                        text = strings.headerAlignLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(
                                            HeaderAlignment.LEFT to strings.alignLeft,
                                            HeaderAlignment.CENTER to strings.alignCenter,
                                            HeaderAlignment.RIGHT to strings.alignRight,
                                        ).forEach { (align, label) ->
                                            FilterChip(
                                                selected = draftInvoice.headerAlignment == align,
                                                onClick = { draftInvoice = draftInvoice.copy(headerAlignment = align) },
                                                label = { Text(label) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = draftInvoice.footerNote,
                                        onValueChange = { draftInvoice = draftInvoice.copy(footerNote = it) },
                                        label = { Text(strings.footerNoteLabel) },
                                        maxLines = 3,
                                        modifier = Modifier.fillMaxWidth(),
                                    )

                                    HorizontalDivider()

                                    Text(
                                        text = strings.paperSizeLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        listOf(
                                            ThermalPaperSize.MM_58 to "58mm",
                                            ThermalPaperSize.MM_78 to "78mm",
                                            ThermalPaperSize.MM_80 to "80mm",
                                            ThermalPaperSize.CUSTOM to "Custom",
                                        ).forEach { (size, label) ->
                                            FilterChip(
                                                selected = draftInvoice.paperSize == size,
                                                onClick = { draftInvoice = draftInvoice.copy(paperSize = size) },
                                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("paper_size_${size.key}"),
                                            )
                                        }
                                    }

                                    if (draftInvoice.paperSize == ThermalPaperSize.CUSTOM) {
                                        OutlinedTextField(
                                            value = customWidthText,
                                            onValueChange = { raw ->
                                                val digits = raw.filter { it.isDigit() }
                                                customWidthText = digits
                                                val mm = digits.toIntOrNull()
                                                if (mm != null) {
                                                    draftInvoice = draftInvoice.copy(customPaperWidthMm = mm.coerceIn(30, 120))
                                                }
                                            },
                                            label = { Text(strings.customWidthMmLabel) },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("custom_paper_width_input"),
                                        )
                                    }

                                    HorizontalDivider()

                                    SettingsToggleRow(
                                        label = strings.showInvoiceNumberLabel,
                                        checked = draftInvoice.showInvoiceNumber,
                                        onCheckedChange = { draftInvoice = draftInvoice.copy(showInvoiceNumber = it) },
                                    )
                                    SettingsToggleRow(
                                        label = strings.showDateLabel,
                                        checked = draftInvoice.showDate,
                                        onCheckedChange = { draftInvoice = draftInvoice.copy(showDate = it) },
                                    )
                                    SettingsToggleRow(
                                        label = strings.showCustomerNameLabel,
                                        checked = draftInvoice.showCustomerName,
                                        onCheckedChange = { draftInvoice = draftInvoice.copy(showCustomerName = it) },
                                    )
                                    SettingsToggleRow(
                                        label = strings.showAfterSaleLabel,
                                        checked = draftInvoice.showAfterSale,
                                        onCheckedChange = { draftInvoice = draftInvoice.copy(showAfterSale = it) },
                                        testTag = "toggle_show_after_sale",
                                    )

                                    Button(
                                        onClick = {
                                            val clampedCustom = (customWidthText.toIntOrNull() ?: draftInvoice.customPaperWidthMm).coerceIn(30, 120)
                                            onSaveInvoiceSettings(draftInvoice.copy(customPaperWidthMm = clampedCustom))
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("save_invoice_settings_button"),
                                    ) {
                                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.saveInvoiceSettingsBtn)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    renameTarget?.let { (isBrand, oldName) ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("${strings.renameTitle}: $oldName") },
            text = {
                OutlinedTextField(
                    value = renameValue,
                    onValueChange = { renameValue = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isBrand) onRenameBrand(oldName, renameValue) else onRenameCategory(oldName, renameValue)
                        renameTarget = null
                    }
                ) {
                    Text(strings.confirmBtn)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { renameTarget = null }) {
                    Text(strings.cancelBtn)
                }
            },
        )
    }

    if (showResetConfirm) {
        ConfirmActionDialog(
            title = strings.resetSampleDataBtn,
            message = strings.resetSampleConfirmMsg,
            confirmText = strings.confirmBtn,
            cancelText = strings.cancelBtn,
            isDestructive = true,
            onConfirm = {
                showResetConfirm = false
                onResetSampleData()
            },
            onDismiss = { showResetConfirm = false },
        )
    }
}

@Composable
private fun CatalogManagementCard(
    title: String,
    items: List<String>,
    inputValue: String,
    inputHint: String,
    addBtnLabel: String,
    onInputChange: (String) -> Unit,
    onAdd: () -> Unit,
    onRename: (String) -> Unit,
    onDelete: (String) -> Unit,
    tagPrefix: String,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = inputValue,
                    onValueChange = onInputChange,
                    placeholder = { Text(inputHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${tagPrefix}_add_input"),
                )
                Button(
                    onClick = onAdd,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("${tagPrefix}_add_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(addBtnLabel)
                }
            }

            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Row {
                        IconButton(onClick = { onRename(item) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Rename", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDelete(item) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String = "settings_switch",
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
