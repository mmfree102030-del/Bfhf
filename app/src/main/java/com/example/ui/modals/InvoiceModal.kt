package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.SaleWithItems
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.HeaderAlignment
import com.example.data.preferences.InvoiceSettings
import com.example.util.Formatters
import com.example.util.PosStrings
import com.example.util.ThermalInvoicePrinter

@Composable
fun InvoiceModal(
    saleWithItems: SaleWithItems,
    settings: InvoiceSettings,
    lang: AppLanguage,
    strings: PosStrings,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val s = saleWithItems.sale
    val widthMm = settings.effectiveWidthMm()
    // Scale paper preview width visually on screen (58mm ~ 260dp, 80mm ~ 340dp, up to 440dp)
    val previewMaxWidth = (widthMm * 4.2f).dp.coerceIn(250.dp, 460.dp)

    val textAlign = when (settings.headerAlignment) {
        HeaderAlignment.LEFT -> TextAlign.Start
        HeaderAlignment.CENTER -> TextAlign.Center
        HeaderAlignment.RIGHT -> TextAlign.End
    }
    val horizontalAlign = when (settings.headerAlignment) {
        HeaderAlignment.LEFT -> Alignment.Start
        HeaderAlignment.CENTER -> Alignment.CenterHorizontally
        HeaderAlignment.RIGHT -> Alignment.End
    }

    val receiptInk = Color(0xFF121619)
    val receiptMuted = Color(0xFF525D66)
    val receiptPaper = Color(0xFFFFFFFF)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = strings.invoicePreviewTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${widthMm}mm Thermal Roll",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Surface(
                        color = if (s.paymentStatus == "PAID") Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = if (s.paymentStatus == "PAID") strings.statusPaid else strings.statusUnpaid,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (s.paymentStatus == "PAID") Color(0xFF15803D) else Color(0xFFB45309),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                // Thermal Paper Preview Card
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = receiptPaper,
                    border = BorderStroke(1.dp, Color(0xFFD5D9DD)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .widthIn(max = previewMaxWidth)
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .background(receiptPaper)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = horizontalAlign,
                        ) {
                            Text(
                                text = settings.shopName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = receiptInk,
                                textAlign = textAlign,
                            )
                            Text(
                                text = settings.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = receiptMuted,
                                textAlign = textAlign,
                            )
                        }

                        HorizontalDivider(color = receiptMuted.copy(alpha = 0.5f))

                        if (settings.showInvoiceNumber) {
                            ReceiptMetaLine(settings.invoiceLabel, s.invoiceNumber, receiptInk, receiptMuted)
                        }
                        if (settings.showDate) {
                            ReceiptMetaLine(settings.dateLabel, Formatters.formatDateTime(s.timestamp, lang), receiptInk, receiptMuted)
                        }
                        if (settings.showCustomerName) {
                            ReceiptMetaLine(settings.customerLabel, s.customerName.ifBlank { strings.walkInCustomer }, receiptInk, receiptMuted)
                        }

                        HorizontalDivider(color = receiptMuted.copy(alpha = 0.5f))

                        // Table Header
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(strings.itemCol, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = receiptInk, modifier = Modifier.weight(1.8f))
                            Text(strings.qtyLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = receiptInk, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
                            Text(strings.priceCol, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = receiptInk, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                            Text(strings.totalCol, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = receiptInk, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        }

                        HorizontalDivider(color = receiptMuted.copy(alpha = 0.35f))

                        saleWithItems.items.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                            ) {
                                Text(item.productName, style = MaterialTheme.typography.bodySmall, color = receiptInk, modifier = Modifier.weight(1.8f))
                                Text(Formatters.formatNumber(item.quantity, lang), style = MaterialTheme.typography.bodySmall, color = receiptInk, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
                                Text(Formatters.formatCurrency(item.unitPrice, lang), style = MaterialTheme.typography.bodySmall, color = receiptInk, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                                Text(Formatters.formatCurrency(item.lineTotal, lang), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = receiptInk, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                            }
                        }

                        HorizontalDivider(color = receiptMuted.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = settings.totalLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = receiptInk,
                            )
                            Text(
                                text = Formatters.formatCurrency(s.totalAmount, lang),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = receiptInk,
                            )
                        }

                        HorizontalDivider(color = receiptMuted.copy(alpha = 0.5f))

                        Text(
                            text = settings.footerNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = receiptMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                        )
                    }
                }

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("close_invoice_button"),
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.closeBtn)
                    }
                    Button(
                        onClick = {
                            ThermalInvoicePrinter.printOrSavePdf(
                                context = context,
                                saleWithItems = saleWithItems,
                                settings = settings,
                                lang = lang,
                                strings = strings,
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("print_invoice_button"),
                    ) {
                        Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.printPdfBtn)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptMetaLine(
    label: String,
    value: String,
    ink: Color,
    muted: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = muted)
        Spacer(Modifier.width(8.dp))
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = ink)
    }
}
