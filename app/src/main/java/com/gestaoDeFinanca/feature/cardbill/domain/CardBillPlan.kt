package com.gestaoDeFinanca.feature.cardbill.domain

import com.gestaoDeFinanca.core.finance.CardBillInfo
import com.gestaoDeFinanca.core.finance.CardBillKind
import com.gestaoDeFinanca.core.finance.EntrySchedule
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.FinanceEntry
import java.util.UUID

data class Installment(
    val description: String,
    val amountCents: Long,
    val current: Int,
    val total: Int
)

data class BillAnalysis(
    val totalText: String,
    val installments: List<BillInstallmentDraft>,
    val warning: String
)

data class BillInstallmentDraft(
    val description: String,
    val amountText: String,
    val currentText: String,
    val totalText: String
)

fun forecastInstallments(installments: List<Installment>, month: Int): Map<Int, Long> {
    val result = sortedMapOf<Int, Long>()
    installments.forEach { item ->
        require(item.amountCents > 0 && item.current in 1..item.total && item.total <= 120)
        for (offset in 1..(item.total - item.current)) {
            val target = Math.addExact(month, offset)
            result[target] = Math.addExact(result[target] ?: 0L, item.amountCents)
        }
    }
    return result
}

fun isForecastProtected(entries: List<FinanceEntry>, cardName: String, sourceMonth: Int, targetMonth: Int): Boolean =
    entries.any { entry ->
        val info = entry.cardBill
        info != null && info.cardName.trim().equals(cardName.trim(), ignoreCase = true) &&
            ((entry.startMonth == targetMonth &&
                (info.kind == CardBillKind.ACTUAL || info.sourceMonth > sourceMonth)) ||
                (info.kind == CardBillKind.ACTUAL && entry.startMonth > sourceMonth && entry.startMonth < targetMonth))
    }

fun applyCardBill(
    entries: List<FinanceEntry>,
    cardName: String,
    month: Int,
    totalCents: Long,
    forecasts: Map<Int, Long>,
    nextId: () -> Long = { UUID.randomUUID().mostSignificantBits and Long.MAX_VALUE }
): List<FinanceEntry> {
    require(cardName.isNotBlank() && totalCents > 0)
    require(forecasts.all { (target, amount) -> target > month && amount > 0 })
    val sameCard: (FinanceEntry) -> Boolean = {
        it.cardBill?.cardName?.trim()?.equals(cardName.trim(), ignoreCase = true) == true
    }
    val retained = entries.filterNot { entry ->
        val info = entry.cardBill
        sameCard(entry) && info != null && (
            entry.startMonth == month ||
                (entry.startMonth > month && info.kind == CardBillKind.FORECAST && info.sourceMonth <= month)
            )
    }
    val usedIds = retained.mapTo(mutableSetOf()) { it.id }
    fun create(amount: Long, target: Int, kind: CardBillKind): FinanceEntry {
        var id = nextId()
        while (!usedIds.add(id)) id = nextId()
        val label = if (kind == CardBillKind.ACTUAL) "Fatura" else "Previsão de parcelas"
        return FinanceEntry(
            id, EntryType.EXPENSE, amount, "$label - ${cardName.trim()}",
            target, EntrySchedule.ONCE, cardBill = CardBillInfo(cardName.trim(), kind, month)
        )
    }
    val newEntries = mutableListOf(create(totalCents, month, CardBillKind.ACTUAL))
    forecasts.forEach { (target, amount) ->
        if (!isForecastProtected(retained, cardName, month, target)) {
            newEntries.add(create(amount, target, CardBillKind.FORECAST))
        }
    }
    return newEntries + retained
}
