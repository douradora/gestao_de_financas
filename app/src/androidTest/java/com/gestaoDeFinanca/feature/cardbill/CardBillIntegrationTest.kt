package com.gestaoDeFinanca.feature.cardbill

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.gestaoDeFinanca.core.finance.CardBillInfo
import com.gestaoDeFinanca.core.finance.CardBillKind
import com.gestaoDeFinanca.core.finance.EntrySchedule
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.feature.cardbill.data.BillAnalysisException
import com.gestaoDeFinanca.feature.cardbill.data.parseResponse
import com.gestaoDeFinanca.feature.entries.data.loadEntries
import com.gestaoDeFinanca.feature.entries.data.saveEntries
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CardBillIntegrationTest {
    @Test
    fun parsesGeminiResponseWithInstallments() {
        val content = JSONObject().put("total", "150.00")
            .put("installments", JSONArray().put(JSONObject()
                .put("description", "Loja").put("amount", "25.00").put("current", 2).put("total", 5)))
            .put("warning", "")
        val result = parseResponse(content.toString())
        assertEquals("150.00", result.totalText)
        assertEquals("25.00", result.installments.single().amountText)
        assertEquals("2", result.installments.single().currentText)
    }

    @Test(expected = BillAnalysisException::class)
    fun rejectsTruncatedModelResponse() {
        parseResponse("{\"total\":")
    }

    @Test
    fun storageLoadsLegacyRecordsAndPersistsCardMetadata() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "bill-test-${System.nanoTime()}"
        val preferences = context.getSharedPreferences(name, Context.MODE_PRIVATE)
        try {
            val legacy = JSONObject().put("id", 1).put("type", "EXPENSE")
                .put("amountCents", 100).put("description", "Legacy")
                .put("startMonth", 24_000).put("schedule", "ONCE").put("durationMonths", 0)
            preferences.edit().putString("finance_entries", JSONArray().put(legacy).toString()).commit()
            val old = loadEntries(preferences).single()
            assertNull(old.cardBill)
            val bill = FinanceEntry(2, EntryType.EXPENSE, 300, "Card", 24_001,
                EntrySchedule.ONCE, cardBill = CardBillInfo("Card A", CardBillKind.FORECAST, 24_000))
            saveEntries(preferences, listOf(old, bill))
            assertEquals(listOf(old, bill), loadEntries(preferences))
        } finally {
            context.deleteSharedPreferences(name)
        }
    }

}
