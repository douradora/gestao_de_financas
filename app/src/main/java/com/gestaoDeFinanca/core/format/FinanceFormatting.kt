package com.gestaoDeFinanca.core.format

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class AppLanguage {
    PORTUGUESE,
    ENGLISH
}

internal fun localized(language: AppLanguage, portuguese: String, english: String): String =
    if (language == AppLanguage.PORTUGUESE) portuguese else english

internal fun formatMoney(cents: Long, language: AppLanguage): String {
    return NumberFormat.getCurrencyInstance(localeFor(language)).format(cents / 100.0)
}

internal fun localeFor(language: AppLanguage): Locale =
    if (language == AppLanguage.PORTUGUESE) Locale.forLanguageTag("pt-BR") else Locale.US

internal fun parseAmountCents(input: String): Long? {
    val normalized = input.trim().replace(" ", "").let { value ->
        when {
            value.contains(',') && value.contains('.') -> {
                if (value.lastIndexOf(',') > value.lastIndexOf('.')) {
                    value.replace(".", "").replace(',', '.')
                } else {
                    value.replace(",", "")
                }
            }
            value.contains(',') -> value.replace(',', '.')
            else -> value
        }
    }
    val amount = normalized.toBigDecimalOrNull()?.takeIf { it > BigDecimal.ZERO } ?: return null
    val cents = amount.movePointRight(2).setScale(0, RoundingMode.HALF_UP)
    return cents.takeIf { it <= BigDecimal.valueOf(Long.MAX_VALUE) }?.toLong()
}

internal fun monthCalendar(monthIndex: Int): Calendar {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.YEAR, Math.floorDiv(monthIndex, 12))
    calendar.set(Calendar.MONTH, Math.floorMod(monthIndex, 12))
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    calendar.set(Calendar.HOUR_OF_DAY, 12)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar
}

internal fun monthLabel(monthIndex: Int, locale: Locale): String {
    val label = SimpleDateFormat("MMMM yyyy", locale).format(monthCalendar(monthIndex).time)
    return label.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
}
