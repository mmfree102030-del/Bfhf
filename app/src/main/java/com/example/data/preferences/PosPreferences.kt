package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.posDataStore: DataStore<Preferences> by preferencesDataStore(name = "lucky_pos_prefs")

enum class AppLanguage(val code: String) {
    BN("bn"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code == EN.code) EN else BN
    }
}

enum class HeaderAlignment(val key: String) {
    LEFT("left"),
    CENTER("center"),
    RIGHT("right");

    companion object {
        fun fromKey(key: String?): HeaderAlignment =
            entries.find { it.key == key } ?: CENTER
    }
}

enum class ThermalPaperSize(val key: String, val widthMm: Int) {
    MM_58("58mm", 58),
    MM_78("78mm", 78),
    MM_80("80mm", 80),
    CUSTOM("custom", 80);

    companion object {
        fun fromKey(key: String?): ThermalPaperSize =
            entries.find { it.key == key } ?: MM_80
    }
}

data class InvoiceSettings(
    val shopName: String = "Lucky Cosmetics and Stationery",
    val subtitle: String = "POS • স্টক • বিক্রি ও লাভের হিসাব",
    val invoiceLabel: String = "ইনভয়েস নং / Invoice",
    val dateLabel: String = "তারিখ / Date",
    val customerLabel: String = "ক্রেতা / Customer",
    val totalLabel: String = "সর্বমোট / Grand Total",
    val headerAlignment: HeaderAlignment = HeaderAlignment.CENTER,
    val footerNote: String = "ধন্যবাদ! আবার আসবেন • Thank you for shopping with us!",
    val paperSize: ThermalPaperSize = ThermalPaperSize.MM_80,
    val customPaperWidthMm: Int = 72,
    val showInvoiceNumber: Boolean = true,
    val showDate: Boolean = true,
    val showCustomerName: Boolean = true,
    val showAfterSale: Boolean = true,
) {
    fun effectiveWidthMm(): Int = when (paperSize) {
        ThermalPaperSize.CUSTOM -> customPaperWidthMm.coerceIn(30, 120)
        else -> paperSize.widthMm
    }
}

data class PosAppSettings(
    val language: AppLanguage = AppLanguage.BN,
    val isDarkTheme: Boolean = false,
    val brands: List<String> = DEFAULT_BRANDS,
    val categories: List<String> = DEFAULT_CATEGORIES,
    val invoiceSettings: InvoiceSettings = InvoiceSettings(),
    val isSeeded: Boolean = false,
)

val DEFAULT_BRANDS = listOf(
    "Lakme",
    "Pond's",
    "Garnier",
    "Nivea",
    "Matador",
    "Good Luck",
    "Faber-Castell",
    "Bashundhara",
)

val DEFAULT_CATEGORIES = listOf(
    "Skincare",
    "Lipstick & Makeup",
    "Hair & Body",
    "Perfume & Deo",
    "Pens & Markers",
    "Notebooks & Paper",
    "Art & School Supplies",
)

class PosPreferences(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val IS_DARK = booleanPreferencesKey("is_dark_theme")
        val BRANDS = stringPreferencesKey("brands_json")
        val CATEGORIES = stringPreferencesKey("categories_json")
        val SEEDED = booleanPreferencesKey("seeded_v1")

        val INV_SHOP_NAME = stringPreferencesKey("inv_shop_name")
        val INV_SUBTITLE = stringPreferencesKey("inv_subtitle")
        val INV_LABEL = stringPreferencesKey("inv_label")
        val INV_DATE_LABEL = stringPreferencesKey("inv_date_label")
        val INV_CUSTOMER_LABEL = stringPreferencesKey("inv_customer_label")
        val INV_TOTAL_LABEL = stringPreferencesKey("inv_total_label")
        val INV_ALIGNMENT = stringPreferencesKey("inv_alignment")
        val INV_FOOTER = stringPreferencesKey("inv_footer")
        val INV_PAPER_SIZE = stringPreferencesKey("inv_paper_size")
        val INV_CUSTOM_MM = intPreferencesKey("inv_custom_mm")
        val INV_SHOW_NUM = booleanPreferencesKey("inv_show_num")
        val INV_SHOW_DATE = booleanPreferencesKey("inv_show_date")
        val INV_SHOW_CUSTOMER = booleanPreferencesKey("inv_show_customer")
        val INV_SHOW_AFTER_SALE = booleanPreferencesKey("inv_show_after_sale")
    }

    val settingsFlow: Flow<PosAppSettings> = context.posDataStore.data.map { prefs ->
        val brands = decodeStringList(prefs[Keys.BRANDS]) ?: DEFAULT_BRANDS
        val categories = decodeStringList(prefs[Keys.CATEGORIES]) ?: DEFAULT_CATEGORIES
        val invoice = InvoiceSettings(
            shopName = prefs[Keys.INV_SHOP_NAME] ?: "Lucky Cosmetics and Stationery",
            subtitle = prefs[Keys.INV_SUBTITLE] ?: "Cosmetics, Skincare & Stationery Shop",
            invoiceLabel = prefs[Keys.INV_LABEL] ?: "Invoice",
            dateLabel = prefs[Keys.INV_DATE_LABEL] ?: "Date",
            customerLabel = prefs[Keys.INV_CUSTOMER_LABEL] ?: "Customer",
            totalLabel = prefs[Keys.INV_TOTAL_LABEL] ?: "Grand Total",
            headerAlignment = HeaderAlignment.fromKey(prefs[Keys.INV_ALIGNMENT]),
            footerNote = prefs[Keys.INV_FOOTER]
                ?: "ধন্যবাদ! আবার আসবেন • Thank you for shopping with us!",
            paperSize = ThermalPaperSize.fromKey(prefs[Keys.INV_PAPER_SIZE]),
            customPaperWidthMm = (prefs[Keys.INV_CUSTOM_MM] ?: 72).coerceIn(30, 120),
            showInvoiceNumber = prefs[Keys.INV_SHOW_NUM] ?: true,
            showDate = prefs[Keys.INV_SHOW_DATE] ?: true,
            showCustomerName = prefs[Keys.INV_SHOW_CUSTOMER] ?: true,
            showAfterSale = prefs[Keys.INV_SHOW_AFTER_SALE] ?: true,
        )
        PosAppSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            isDarkTheme = prefs[Keys.IS_DARK] ?: false,
            brands = brands,
            categories = categories,
            invoiceSettings = invoice,
            isSeeded = prefs[Keys.SEEDED] ?: false,
        )
    }

    suspend fun getSnapshot(): PosAppSettings = settingsFlow.first()

    suspend fun setLanguage(language: AppLanguage) {
        context.posDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.posDataStore.edit { it[Keys.IS_DARK] = isDark }
    }

    suspend fun setBrands(brands: List<String>) {
        context.posDataStore.edit {
            it[Keys.BRANDS] = encodeStringList(brands.distinct().filter { b -> b.isNotBlank() })
        }
    }

    suspend fun setCategories(categories: List<String>) {
        context.posDataStore.edit {
            it[Keys.CATEGORIES] = encodeStringList(categories.distinct().filter { c -> c.isNotBlank() })
        }
    }

    suspend fun saveInvoiceSettings(settings: InvoiceSettings) {
        context.posDataStore.edit { prefs ->
            prefs[Keys.INV_SHOP_NAME] = settings.shopName
            prefs[Keys.INV_SUBTITLE] = settings.subtitle
            prefs[Keys.INV_LABEL] = settings.invoiceLabel
            prefs[Keys.INV_DATE_LABEL] = settings.dateLabel
            prefs[Keys.INV_CUSTOMER_LABEL] = settings.customerLabel
            prefs[Keys.INV_TOTAL_LABEL] = settings.totalLabel
            prefs[Keys.INV_ALIGNMENT] = settings.headerAlignment.key
            prefs[Keys.INV_FOOTER] = settings.footerNote
            prefs[Keys.INV_PAPER_SIZE] = settings.paperSize.key
            prefs[Keys.INV_CUSTOM_MM] = settings.customPaperWidthMm.coerceIn(30, 120)
            prefs[Keys.INV_SHOW_NUM] = settings.showInvoiceNumber
            prefs[Keys.INV_SHOW_DATE] = settings.showDate
            prefs[Keys.INV_SHOW_CUSTOMER] = settings.showCustomerName
            prefs[Keys.INV_SHOW_AFTER_SALE] = settings.showAfterSale
        }
    }

    suspend fun markSeeded(seeded: Boolean) {
        context.posDataStore.edit { it[Keys.SEEDED] = seeded }
    }

    private fun encodeStringList(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun decodeStringList(raw: String?): List<String>? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val value = arr.optString(i).trim()
                    if (value.isNotEmpty()) add(value)
                }
            }
        }.getOrNull()
    }
}
