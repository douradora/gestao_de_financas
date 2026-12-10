package com.gestaoDeFinanca.core.finance

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FinanceEntryTest {
    @Test
    fun termExpenseAppliesFromStartThroughFinalMonth() {
        val expense = FinanceEntry(
            id = 1,
            type = EntryType.EXPENSE,
            amountCents = 12_500,
            description = "Installment",
            startMonth = 24_000,
            schedule = EntrySchedule.TERM,
            durationMonths = 3
        )

        assertFalse(entryAppliesToMonth(expense, 23_999))
        assertTrue(entryAppliesToMonth(expense, 24_000))
        assertTrue(entryAppliesToMonth(expense, 24_001))
        assertTrue(entryAppliesToMonth(expense, 24_002))
        assertFalse(entryAppliesToMonth(expense, 24_003))
    }

    @Test
    fun oneTimeAndRepeatingEntriesApplyToExpectedMonths() {
        val oneTime = FinanceEntry(
            id = 1,
            type = EntryType.EXPENSE,
            amountCents = 1_000,
            description = "One time",
            startMonth = 24_000,
            schedule = EntrySchedule.ONCE
        )
        val monthly = oneTime.copy(id = 2, schedule = EntrySchedule.REPEATING)

        assertTrue(entryAppliesToMonth(oneTime, 24_000))
        assertFalse(entryAppliesToMonth(oneTime, 24_001))
        assertTrue(entryAppliesToMonth(monthly, 24_001))
    }

    @Test
    fun monthlyTotalsAndBalanceIncludeRecurringMonths() {
        val entries = listOf(
            FinanceEntry(
                id = 1,
                type = EntryType.INCOME,
                amountCents = 200_000,
                description = "Salary",
                startMonth = 24_000,
                schedule = EntrySchedule.REPEATING
            ),
            FinanceEntry(
                id = 2,
                type = EntryType.EXPENSE,
                amountCents = 50_000,
                description = "Installment",
                startMonth = 24_000,
                schedule = EntrySchedule.TERM,
                durationMonths = 2
            )
        )

        assertEquals(200_000L, monthlyTotal(entries, EntryType.INCOME, 24_001))
        assertEquals(50_000L, monthlyTotal(entries, EntryType.EXPENSE, 24_001))
        assertEquals(300_000L, balanceThroughMonth(entries, 24_001))
        assertEquals(500_000L, balanceThroughMonth(entries, 24_002))
    }

    @Test
    fun monthlySummaryDistinguishesMonthlyAndAccumulatedBalance() {
        val entries = listOf(
            FinanceEntry(1, EntryType.INCOME, 100_000, "Salary", 24_000, EntrySchedule.REPEATING),
            FinanceEntry(2, EntryType.EXPENSE, 30_000, "Rent", 24_000, EntrySchedule.REPEATING),
            FinanceEntry(3, EntryType.EXPENSE, 10_000, "One-time", 24_001, EntrySchedule.ONCE),
            FinanceEntry(4, EntryType.INCOME, 20_000, "Future", 24_002, EntrySchedule.ONCE)
        )

        assertEquals(MonthlySummary(100_000, 40_000, 60_000, 130_000), monthlySummary(entries, 24_001))
        assertEquals(listOf(3L, 2L, 1L), entriesForMonth(entries, 24_001).map { it.id })
        assertEquals(MonthlySummary(120_000, 30_000, 90_000, 220_000), monthlySummary(entries, 24_002))
    }

    @Test
    fun noTransactionsBeforeStartingMonth() {
        val entries = listOf(
            FinanceEntry(1, EntryType.EXPENSE, 100, "Expense", 24_000, EntrySchedule.REPEATING)
        )
        assertEquals(MonthlySummary(0, 0, 0, 0), monthlySummary(entries, 23_999))
        assertTrue(entriesForMonth(entries, 23_999).isEmpty())
    }
}
