package com.gestaoDeFinanca.feature.cards.domain

import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.monthlyTotal
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class CardPurchaseCsvTest {
    private val date = "10/12/2026"

    @Test
    fun parsesQuotedCommaCsvAndSchedulesEachInstallment() {
        val csv = "\uFEFFpurchase,times,value\r\n\"Book, \"\"special\"\"\",3,\"12,34\"\r\nCoffee,1,5.00\r\n"
        val purchases = parseCardPurchaseCsv(csv, date)
        assertEquals(listOf("Book, \"special\"", "Coffee"), purchases.map { it.description })
        assertEquals(listOf(3702L, 500L), purchases.map { it.amountCents })
        assertEquals(listOf(3, 1), purchases.map { it.installments })
        assertEquals(listOf(date, date), purchases.map { it.date })
        val entries = cardEntries(CreditCard("card", "Card", 10, 20, purchases))
        assertEquals(1734L, monthlyTotal(entries, EntryType.EXPENSE, 2026 * 12 + 11))
        assertEquals(1234L, monthlyTotal(entries, EntryType.EXPENSE, 2027 * 12))
        assertEquals(1234L, monthlyTotal(entries, EntryType.EXPENSE, 2027 * 12 + 1))
    }

    @Test
    fun acceptsSemicolonsDecimalCommaAndOptionalHeader() {
        val purchases = parseCardPurchaseCsv("\r\ncompra;parcelas;valor\nPão;2;1,25\n", date)
        assertEquals(250L, purchases.single().amountCents)
        assertEquals(499L, parseCardPurchaseCsv("Tea,1,4.99", date).single().amountCents)
    }

    @Test
    fun exampleAndPortugueseHeadersAreImportable() {
        val example = parseCardPurchaseCsv(CARD_PURCHASE_CSV_EXAMPLE, date)
        assertEquals(listOf("Notebook", "Livro"), example.map { it.description })
        assertEquals(listOf(30150L, 5000L), example.map { it.amountCents })
        val semicolon = parseCardPurchaseCsv("compra;vezes;valor_parcela\nCafé;2;12,34", date)
        assertEquals(2468L, semicolon.single().amountCents)
    }

    @Test
    fun rejectsInvalidRowsWithLineNumbers() {
        assertError("purchase,times,value\nOK,1,2.50\nBroken,0,10", CardCsvError.INSTALLMENTS, 3)
        assertError("purchase,times,value\nBad,2", CardCsvError.COLUMNS, 2)
        assertError("purchase,times,value\nBad,2,0.001", CardCsvError.VALUE, 2)
        assertError("purchase,times,value\nBad,2,92233720368547758.07", CardCsvError.TOTAL_TOO_LARGE, 2)
        assertError("purchase,times,value\n\"Bad,2,10", CardCsvError.MALFORMED, 2)
        assertError("purchase,times,value\n\"Bad\"oops,2,10", CardCsvError.MALFORMED, 2)
        assertError("purchase,times,value\n", CardCsvError.EMPTY, null)
        assertError("purchase,times,value\n,1,1.00", CardCsvError.DESCRIPTION, 2)
        assertError("purchase,times,value\n${"Item,1,1.00\n".repeat(501)}", CardCsvError.TOO_MANY_ROWS, null)
    }

    private fun assertError(csv: String, expected: CardCsvError, line: Int?) {
        try {
            parseCardPurchaseCsv(csv, date)
            fail("Expected $expected")
        } catch (failure: CardCsvException) {
            assertEquals(expected, failure.error)
            assertEquals(line, failure.line)
        }
    }
}
