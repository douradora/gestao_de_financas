package com.gestaoDeFinanca.feature.cards.data

import android.content.SharedPreferences
import com.gestaoDeFinanca.feature.cards.domain.CardPurchase
import com.gestaoDeFinanca.feature.cards.domain.CreditCard
import org.json.JSONArray
import org.json.JSONObject

fun loadCards(preferences: SharedPreferences): List<CreditCard> {
    val array = JSONArray(preferences.getString("credit_cards", "[]"))
    return List(array.length()) { index ->
        val card = array.getJSONObject(index)
        val purchases = card.getJSONArray("purchases")
        CreditCard(
            card.getString("id"), card.getString("name"), card.getInt("closingDay"), card.getInt("dueDay"),
            List(purchases.length()) { i ->
                val item = purchases.getJSONObject(i)
                CardPurchase(item.getString("id"), item.getString("description"), item.getLong("amountCents"),
                    item.getString("date"), item.getInt("installments"))
            }
        )
    }
}

fun saveCards(preferences: SharedPreferences, cards: List<CreditCard>) {
    val array = JSONArray()
    cards.forEach { card ->
        val purchases = JSONArray()
        card.purchases.forEach { item ->
            purchases.put(JSONObject().put("id", item.id).put("description", item.description)
                .put("amountCents", item.amountCents).put("date", item.date).put("installments", item.installments))
        }
        array.put(JSONObject().put("id", card.id).put("name", card.name)
            .put("closingDay", card.closingDay).put("dueDay", card.dueDay).put("purchases", purchases))
    }
    preferences.edit().putString("credit_cards", array.toString()).apply()
}
