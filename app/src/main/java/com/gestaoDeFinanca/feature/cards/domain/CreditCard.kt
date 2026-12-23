package com.gestaoDeFinanca.feature.cards.domain

import com.gestaoDeFinanca.core.finance.EntrySchedule
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.FinanceEntry
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

data class CreditCard(
    val id: String,
    val name: String,
    val closingDay: Int,
    val dueDay: Int,
    val purchases: List<CardPurchase> = emptyList()
)

data class CardPurchase(
    val id: String,
    val description: String,
    val amountCents: Long,
    val date: String,
    val installments: Int
)

fun purchaseDate(value: String): Calendar? {
    val format = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply { isLenient = false }
    val position = ParsePosition(0)
    val date = format.parse(value, position) ?: return null
    if (position.index != value.length || format.format(date) != value) return null
    return Calendar.getInstance().apply { time = date }
}

fun firstDueMonth(card: CreditCard, date: Calendar): Int {
    val closing = date.clone() as Calendar
    val closingDay = minOf(card.closingDay, closing.getActualMaximum(Calendar.DAY_OF_MONTH))
    if (date.get(Calendar.DAY_OF_MONTH) > closingDay) closing.add(Calendar.MONTH, 1)
    val effectiveClosing = minOf(card.closingDay, closing.getActualMaximum(Calendar.DAY_OF_MONTH))
    val effectiveDue = minOf(card.dueDay, closing.getActualMaximum(Calendar.DAY_OF_MONTH))
    val month = closing.get(Calendar.YEAR) * 12 + closing.get(Calendar.MONTH)
    return month + if (effectiveDue <= effectiveClosing) 1 else 0
}

fun cardEntries(card: CreditCard): List<FinanceEntry> = card.purchases.flatMap { purchase ->
    val date = requireNotNull(purchaseDate(purchase.date)) { "Invalid purchase date" }
    require(purchase.installments in 1..120 && purchase.amountCents > 0)
    val firstMonth = firstDueMonth(card, date)
    val base = purchase.amountCents / purchase.installments
    val remainder = purchase.amountCents % purchase.installments
    (0 until purchase.installments).map { offset ->
        FinanceEntry(
            id = UUID.nameUUIDFromBytes("${purchase.id}:$offset".toByteArray(Charsets.UTF_8)).mostSignificantBits,
            type = EntryType.EXPENSE,
            amountCents = base + if (offset.toLong() < remainder) 1 else 0,
            description = "${card.name} - ${purchase.description} (${offset + 1}/${purchase.installments})",
            startMonth = firstMonth + offset,
            schedule = EntrySchedule.ONCE
        )
    }
}
