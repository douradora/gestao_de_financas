package com.gestaoDeFinanca.feature.cards

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gestaoDeFinanca.feature.cards.data.loadCards
import com.gestaoDeFinanca.feature.cards.data.saveCards
import com.gestaoDeFinanca.feature.cards.domain.CardPurchase
import com.gestaoDeFinanca.feature.cards.domain.CreditCard
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CreditCardStorageTest {
    @Test
    fun cardsAndPurchasesSurviveReload() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("card_storage_test", Context.MODE_PRIVATE)
        try {
            preferences.edit().clear().commit()
            assertEquals(emptyList<CreditCard>(), loadCards(preferences))
            val cards = listOf(
                CreditCard("1", "Card", 31, 5, listOf(CardPurchase("2", "Purchase", 10001, "31/01/2027", 3))),
                CreditCard("3", "Other", 10, 20)
            )
            saveCards(preferences, cards)
            assertEquals(cards, loadCards(preferences))
        } finally {
            preferences.edit().clear().commit()
        }
    }
}
