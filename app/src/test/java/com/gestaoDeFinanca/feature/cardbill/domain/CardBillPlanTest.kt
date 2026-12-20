package com.gestaoDeFinanca.feature.cardbill.domain

import com.gestaoDeFinanca.core.finance.CardBillInfo
import com.gestaoDeFinanca.core.finance.CardBillKind
import com.gestaoDeFinanca.core.finance.EntrySchedule
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.finance.monthlyTotal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CardBillPlanTest {
    @Test
    fun installmentForecastStartsNextMonthAndEndsAtLastInstallment() {
        val result = forecastInstallments(listOf(
            Installment("A", 10_000, 2, 4),
            Installment("B", 5_000, 1, 2),
            Installment("C", 7_000, 3, 3)
        ), 24_000)
        assertEquals(mapOf(24_001 to 15_000L, 24_002 to 10_000L), result)
    }

    @Test
    fun actualBillReplacesForecastWithoutAddingInstallmentTwice() {
        var id = 100L
        val old = applyCardBill(emptyList(), "Card A", 24_000, 100_000, mapOf(24_001 to 30_000, 24_002 to 10_000)) { id++ }
        val otherCard = applyCardBill(old, "Card B", 24_001, 20_000, emptyMap()) { id++ }
        val updated = applyCardBill(otherCard, "card a", 24_001, 80_000, mapOf(24_002 to 30_000)) { id++ }
        assertEquals(100_000L, monthlyTotal(updated, EntryType.EXPENSE, 24_001))
        assertEquals(30_000L, monthlyTotal(updated, EntryType.EXPENSE, 24_002))
        assertEquals(100_000L, monthlyTotal(updated, EntryType.EXPENSE, 24_000))
        assertEquals(1, updated.count { it.cardBill?.kind == CardBillKind.ACTUAL && it.startMonth == 24_001 && it.cardBill?.cardName.equals("card a", true) })
    }

    @Test
    fun earlierBillDoesNotOverwriteLaterBillsOrNewerForecasts() {
        var id = 1L
        val later = applyCardBill(emptyList(), "Card", 24_002, 40_000, mapOf(24_003 to 50_000)) { id++ }
        val updated = applyCardBill(later, "Card", 24_001, 10_000, mapOf(24_002 to 20_000, 24_003 to 20_000, 24_004 to 20_000)) { id++ }
        assertEquals(40_000L, monthlyTotal(updated, EntryType.EXPENSE, 24_002))
        assertEquals(50_000L, monthlyTotal(updated, EntryType.EXPENSE, 24_003))
        assertEquals(0L, monthlyTotal(updated, EntryType.EXPENSE, 24_004))
    }

    @Test
    fun reimportRemovesObsoleteForecastsButPreservesManualExpenses() {
        val manual = FinanceEntry(1, EntryType.EXPENSE, 100, "Manual", 24_002, EntrySchedule.ONCE)
        val forecast = FinanceEntry(2, EntryType.EXPENSE, 200, "Old", 24_002, EntrySchedule.ONCE,
            cardBill = CardBillInfo("Card", CardBillKind.FORECAST, 24_000))
        val updated = applyCardBill(listOf(manual, forecast), "Card", 24_001, 500, emptyMap()) { 3L }
        assertEquals(100L, monthlyTotal(updated, EntryType.EXPENSE, 24_002))
        assertTrue(updated.contains(manual))
    }

    @Test(expected = ArithmeticException::class)
    fun forecastRejectsOverflow() {
        forecastInstallments(listOf(Installment("A", Long.MAX_VALUE, 1, 2), Installment("B", 1, 1, 2)), 24_000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidInstallmentIsRejected() {
        forecastInstallments(listOf(Installment("A", 1, 4, 3)), 24_000)
    }
}
