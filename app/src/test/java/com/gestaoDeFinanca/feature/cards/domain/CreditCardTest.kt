package com.gestaoDeFinanca.feature.cards.domain

import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.balanceThroughMonth
import com.gestaoDeFinanca.core.finance.monthlyTotal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CreditCardTest {
    private val card = CreditCard("card", "Card", 10, 20)
    private fun month(year: Int, month: Int) = year * 12 + month - 1

    @Test
    fun closingDayAndDueDayDetermineFirstDueMonth() {
        assertEquals(month(2026, 12), firstDueMonth(card, purchaseDate("10/12/2026")!!))
        assertEquals(month(2027, 1), firstDueMonth(card, purchaseDate("11/12/2026")!!))
        assertEquals(month(2027, 1), firstDueMonth(card.copy(dueDay = 5), purchaseDate("10/12/2026")!!))
        assertEquals(month(2027, 2), firstDueMonth(card.copy(dueDay = 5), purchaseDate("11/12/2026")!!))
        assertEquals(month(2027, 1), firstDueMonth(card.copy(dueDay = 10), purchaseDate("10/12/2026")!!))
    }

    @Test
    fun closingDaysAreClampedInShortMonths() {
        val shortMonthCard = card.copy(closingDay = 30, dueDay = 5)
        assertEquals(month(2027, 3), firstDueMonth(shortMonthCard, purchaseDate("28/02/2027")!!))
        assertEquals(month(2028, 3), firstDueMonth(shortMonthCard, purchaseDate("29/02/2028")!!))
        assertEquals(month(2027, 3), firstDueMonth(shortMonthCard, purchaseDate("31/01/2027")!!))
        assertNull(purchaseDate("29/02/2027"))
        assertNull(purchaseDate("1/02/2027"))
    }

    @Test
    fun installmentsPreserveEveryCentAndContributeToBalances() {
        val purchase = CardPurchase("purchase", "Laptop", 10001, "11/12/2026", 3)
        val entries = cardEntries(card.copy(purchases = listOf(purchase)))
        assertEquals(listOf(3334L, 3334L, 3333L), entries.map { it.amountCents })
        assertEquals(0L, monthlyTotal(entries, EntryType.EXPENSE, month(2026, 12)))
        assertEquals(3334L, monthlyTotal(entries, EntryType.EXPENSE, month(2027, 1)))
        assertEquals(3333L, monthlyTotal(entries, EntryType.EXPENSE, month(2027, 3)))
        assertEquals(0L, monthlyTotal(entries, EntryType.EXPENSE, month(2027, 4)))
        assertEquals(-10001L, balanceThroughMonth(entries, month(2027, 3)))
    }
}
