package com.example.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.local.SaleWithItems
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.InvoiceSettings
import kotlin.math.roundToInt

object ThermalInvoicePrinter {

    // Hold strong reference while WebView finishes loading before print dialog launches
    private var activeWebView: WebView? = null

    fun buildReceiptHtml(
        saleWithItems: SaleWithItems,
        settings: InvoiceSettings,
        lang: AppLanguage,
        strings: PosStrings,
    ): String {
        val widthMm = settings.effectiveWidthMm()
        val alignCss = settings.headerAlignment.key
        val s = saleWithItems.sale

        val metaRows = buildString {
            if (settings.showInvoiceNumber) {
                append(
                    "<div class='meta-row'><span>${Formatters.escapeHtml(settings.invoiceLabel)}:</span>" +
                        "<span>${Formatters.escapeHtml(s.invoiceNumber)}</span></div>"
                )
            }
            if (settings.showDate) {
                append(
                    "<div class='meta-row'><span>${Formatters.escapeHtml(settings.dateLabel)}:</span>" +
                        "<span>${Formatters.escapeHtml(Formatters.formatDateTime(s.timestamp, lang))}</span></div>"
                )
            }
            if (settings.showCustomerName) {
                val cust = s.customerName.ifBlank { strings.walkInCustomer }
                append(
                    "<div class='meta-row'><span>${Formatters.escapeHtml(settings.customerLabel)}:</span>" +
                        "<span>${Formatters.escapeHtml(cust)}</span></div>"
                )
            }
        }

        val itemRows = buildString {
            for (item in saleWithItems.items) {
                append("<tr>")
                append("<td class='col-name'>${Formatters.escapeHtml(item.productName)}</td>")
                append("<td class='col-num'>${Formatters.escapeHtml(Formatters.formatNumber(item.quantity, lang))}</td>")
                append("<td class='col-num'>${Formatters.escapeHtml(Formatters.formatCurrency(item.unitPrice, lang))}</td>")
                append("<td class='col-num'>${Formatters.escapeHtml(Formatters.formatCurrency(item.lineTotal, lang))}</td>")
                append("</tr>")
            }
        }

        val statusLabel = if (s.paymentStatus == "PAID") strings.statusPaid else strings.statusUnpaid

        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8" />
              <style>
                @page {
                  size: ${widthMm}mm auto;
                  margin: 2mm;
                }
                * { box-sizing: border-box; }
                body {
                  margin: 0;
                  padding: 4px;
                  width: ${widthMm}mm;
                  max-width: 100%;
                  font-family: sans-serif;
                  font-size: 11px;
                  color: #111111;
                  background: #ffffff;
                }
                .header {
                  text-align: $alignCss;
                  margin-bottom: 6px;
                }
                .shop-name {
                  font-size: 14px;
                  font-weight: 700;
                  margin: 0 0 2px 0;
                }
                .subtitle {
                  font-size: 10px;
                  color: #444444;
                  margin: 0;
                }
                .divider {
                  border-top: 1px dashed #333333;
                  margin: 6px 0;
                }
                .meta-row {
                  display: flex;
                  justify-content: space-between;
                  gap: 6px;
                  margin: 2px 0;
                  font-size: 10px;
                }
                table {
                  width: 100%;
                  border-collapse: collapse;
                  font-size: 10px;
                }
                th, td {
                  padding: 3px 2px;
                  vertical-align: top;
                }
                th {
                  border-bottom: 1px solid #333333;
                  text-align: left;
                  font-weight: 700;
                }
                th.col-num, td.col-num {
                  text-align: right;
                  white-space: nowrap;
                }
                .total-row {
                  display: flex;
                  justify-content: space-between;
                  font-size: 13px;
                  font-weight: 700;
                  margin-top: 4px;
                }
                .status-row {
                  display: flex;
                  justify-content: space-between;
                  font-size: 11px;
                  font-weight: 600;
                  margin-top: 4px;
                }
                .footer {
                  text-align: center;
                  font-size: 10px;
                  color: #333333;
                  margin-top: 8px;
                }
              </style>
            </head>
            <body>
              <div class="header">
                <div class="shop-name">${Formatters.escapeHtml(settings.shopName)}</div>
                <div class="subtitle">${Formatters.escapeHtml(settings.subtitle)}</div>
              </div>
              <div class="divider"></div>
              $metaRows
              <div class="divider"></div>
              <table>
                <thead>
                  <tr>
                    <th>${Formatters.escapeHtml(strings.itemCol)}</th>
                    <th class="col-num">${Formatters.escapeHtml(strings.qtyLabel)}</th>
                    <th class="col-num">${Formatters.escapeHtml(strings.priceCol)}</th>
                    <th class="col-num">${Formatters.escapeHtml(strings.totalCol)}</th>
                  </tr>
                </thead>
                <tbody>
                  $itemRows
                </tbody>
              </table>
              <div class="divider"></div>
              <div class="total-row">
                <span>${Formatters.escapeHtml(settings.totalLabel)}</span>
                <span>${Formatters.escapeHtml(Formatters.formatCurrency(s.totalAmount, lang))}</span>
              </div>
              <div class="status-row">
                <span>${Formatters.escapeHtml(strings.paymentStatusLabel)}</span>
                <span>${Formatters.escapeHtml(statusLabel)}</span>
              </div>
              <div class="divider"></div>
              <div class="footer">${Formatters.escapeHtml(settings.footerNote)}</div>
            </body>
            </html>
        """.trimIndent()
    }

    fun printOrSavePdf(
        context: Context,
        saleWithItems: SaleWithItems,
        settings: InvoiceSettings,
        lang: AppLanguage,
        strings: PosStrings,
    ) {
        val webView = WebView(context)
        activeWebView = webView
        val widthMm = settings.effectiveWidthMm()
        val widthMils = (widthMm * 39.3701).roundToInt().coerceAtLeast(1180)
        val heightMils = (210 * 39.3701).roundToInt() // standard roll segment height

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val jobName = "LuckyPOS_${saleWithItems.sale.invoiceNumber}"
                val printAdapter = webView.createPrintDocumentAdapter(jobName)
                val mediaSize = PrintAttributes.MediaSize(
                    "THERMAL_${widthMm}MM",
                    "Thermal ${widthMm}mm",
                    widthMils,
                    heightMils,
                )
                val attributes = PrintAttributes.Builder()
                    .setMediaSize(mediaSize)
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build()
                printManager.print(jobName, printAdapter, attributes)
                activeWebView = null
            }
        }

        val html = buildReceiptHtml(saleWithItems, settings, lang, strings)
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}
