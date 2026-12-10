package com.gestaoDeFinanca.feature.entries.data

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.EntrySchedule
import com.gestaoDeFinanca.core.finance.FinanceEntry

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
            durationMonths = item.getInt("durationMonths")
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
        )
    }
    preferences.edit().putString("finance_entries", array.toString()).apply()
}
