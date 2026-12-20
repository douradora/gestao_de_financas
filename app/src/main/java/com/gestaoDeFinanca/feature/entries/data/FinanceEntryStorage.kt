package com.gestaoDeFinanca.feature.entries.data

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.EntrySchedule
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.finance.CardBillInfo
import com.gestaoDeFinanca.core.finance.CardBillKind

fun loadEntries(preferences: SharedPreferences): List<FinanceEntry> {
    val array = JSONArray(preferences.getString("finance_entries", "[]"))
    return List(array.length()) { index ->
        val item = array.getJSONObject(index)
        FinanceEntry(
            id = item.getLong("id"),
            type = EntryType.valueOf(item.getString("type")),
            amountCents = item.getLong("amountCents"),
            description = item.getString("description"),
            startMonth = item.getInt("startMonth"),
            schedule = EntrySchedule.valueOf(item.getString("schedule")),
            durationMonths = item.getInt("durationMonths"),
            cardBill = item.optJSONObject("cardBill")?.let { bill ->
                CardBillInfo(
                    cardName = bill.getString("cardName"),
                    kind = CardBillKind.valueOf(bill.getString("kind")),
                    sourceMonth = bill.getInt("sourceMonth")
                )
            }
        )
    }
}

fun saveEntries(preferences: SharedPreferences, entries: List<FinanceEntry>) {
    val array = JSONArray()
    entries.forEach { entry ->
        array.put(
            JSONObject()
                .put("id", entry.id)
                .put("type", entry.type.name)
                .put("amountCents", entry.amountCents)
                .put("description", entry.description)
                .put("startMonth", entry.startMonth)
                .put("schedule", entry.schedule.name)
                .put("durationMonths", entry.durationMonths)
                .apply {
                    entry.cardBill?.let { bill ->
                        put("cardBill", JSONObject()
                            .put("cardName", bill.cardName)
                            .put("kind", bill.kind.name)
                            .put("sourceMonth", bill.sourceMonth))
                    }
                }
        )
    }
    preferences.edit().putString("finance_entries", array.toString()).apply()
}
