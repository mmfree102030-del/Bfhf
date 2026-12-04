package com.example.util

import com.example.data.preferences.AppLanguage
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

object Formatters {
    private val bnLocale: Locale = Locale.forLanguageTag("bn-BD")
    private val enLocale: Locale = Locale.forLanguageTag("en-GB")

    fun localeFor(lang: AppLanguage): Locale =
        if (lang == AppLanguage.BN) bnLocale else enLocale

    fun formatCurrency(amount: Double, lang: AppLanguage): String {
        val safe = if (amount.isNaN() || amount.isInfinite()) 0.0 else amount
        val nf = NumberFormat.getNumberInstance(localeFor(lang)).apply {
            val isWhole = kotlin.math.abs(safe - safe.roundToLong()) < 0.005
            minimumFractionDigits = if (isWhole) 0 else 2
            maximumFractionDigits = 2
        }
        return "৳${nf.format(safe)}"
    }

    fun formatNumber(value: Number, lang: AppLanguage): String {
        val nf = NumberFormat.getNumberInstance(localeFor(lang)).apply {
            maximumFractionDigits = 2
        }
        return nf.format(value)
    }

    fun formatHeaderDate(millis: Long, lang: AppLanguage): String {
        val pattern = if (lang == AppLanguage.BN) "EEE, d MMM yyyy" else "EEE, dd MMM yyyy"
        return SimpleDateFormat(pattern, localeFor(lang)).format(Date(millis))
    }

    fun formatDateTime(millis: Long, lang: AppLanguage): String {
        val pattern = if (lang == AppLanguage.BN) "d MMM yyyy, hh:mm a" else "dd MMM yyyy, HH:mm"
        return SimpleDateFormat(pattern, localeFor(lang)).format(Date(millis))
    }

    fun formatDateKey(millis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    }

    fun formatDisplayDateKey(dateKey: String, lang: AppLanguage): String {
        return runCatching {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey)
            if (parsed != null) {
                SimpleDateFormat("dd MMM yyyy", localeFor(lang)).format(parsed)
            } else dateKey
        }.getOrDefault(dateKey)
    }

    fun safeDouble(input: String): Double =
        input.trim().toDoubleOrNull()?.takeIf { !it.isNaN() && !it.isInfinite() } ?: 0.0

    fun safeInt(input: String): Int =
        input.trim().toIntOrNull() ?: 0

    fun escapeHtml(raw: String): String {
        return buildString(raw.length) {
            for (ch in raw) {
                when (ch) {
                    '&' -> append("&amp;")
                    '<' -> append("&lt;")
                    '>' -> append("&gt;")
                    '"' -> append("&quot;")
                    '\'' -> append("&#39;")
                    else -> append(ch)
                }
            }
        }
    }
}
