package com.gestaoDeFinanca.core.finance



enum class EntryType {
    INCOME,
    EXPENSE
}

enum class EntrySchedule {
    ONCE,
    REPEATING,
    TERM
}

enum class CardBillKind { ACTUAL, FORECAST }

data class CardBillInfo(
    val cardName: String,
    val kind: CardBillKind,
    val sourceMonth: Int
)

data class FinanceEntry(
    val id: Long,
    val type: EntryType,
    val amountCents: Long,
    val description: String,
    val startMonth: Int,
    val schedule: EntrySchedule,
    val durationMonths: Int = 0,
    val cardBill: CardBillInfo? = null
)

fun currentMonthIndex(): Int {
    val calendar = java.util.Calendar.getInstance()
    return calendar.get(java.util.Calendar.YEAR) * 12 + calendar.get(java.util.Calendar.MONTH)
}

fun entryAppliesToMonth(entry: FinanceEntry, month: Int): Boolean {
    if (month < entry.startMonth) return false
    return when (entry.schedule) {
        EntrySchedule.ONCE -> month == entry.startMonth
        EntrySchedule.REPEATING -> true
        EntrySchedule.TERM -> month < entry.startMonth + entry.durationMonths
    }
}

fun monthlyTotal(entries: List<FinanceEntry>, type: EntryType, month: Int): Long =
    entries.asSequence()
        .filter { it.type == type && entryAppliesToMonth(it, month) }
        .sumOf { it.amountCents }

fun entriesForMonth(entries: List<FinanceEntry>, month: Int): List<FinanceEntry> =
    entries.filter { entryAppliesToMonth(it, month) }.sortedByDescending { it.id }

data class MonthlySummary(
    val income: Long,
    val expenses: Long,
    val monthlyBalance: Long,
    val totalBalance: Long
)

fun monthlySummary(entries: List<FinanceEntry>, month: Int): MonthlySummary {
    val income = monthlyTotal(entries, EntryType.INCOME, month)
    val expenses = monthlyTotal(entries, EntryType.EXPENSE, month)
    return MonthlySummary(income, expenses, income - expenses, balanceThroughMonth(entries, month))
}

fun balanceThroughMonth(entries: List<FinanceEntry>, month: Int): Long =
    entries.sumOf { entry ->
        if (month < entry.startMonth) {
            0L
        } else {
            val activeMonths = when (entry.schedule) {
                EntrySchedule.ONCE -> 1
                EntrySchedule.REPEATING -> month - entry.startMonth + 1
                EntrySchedule.TERM -> minOf(entry.durationMonths, month - entry.startMonth + 1)
            }
            val signedAmount = if (entry.type == EntryType.INCOME) entry.amountCents else -entry.amountCents
            signedAmount * activeMonths
        }
    }
