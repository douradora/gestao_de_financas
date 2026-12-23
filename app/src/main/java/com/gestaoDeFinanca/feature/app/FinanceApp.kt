package com.gestaoDeFinanca.feature.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.finance.currentMonthIndex
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.localized
import com.gestaoDeFinanca.feature.entries.data.loadEntries
import com.gestaoDeFinanca.feature.entries.data.saveEntries
import com.gestaoDeFinanca.feature.entries.ui.EntryDialog
import com.gestaoDeFinanca.feature.entries.ui.QuickExpenseDialog
import com.gestaoDeFinanca.feature.entries.ui.ActivityScreen
import com.gestaoDeFinanca.feature.overview.OverviewScreen
import com.gestaoDeFinanca.feature.budget.BudgetScreen
import com.gestaoDeFinanca.feature.navigation.FinanceTab
import com.gestaoDeFinanca.feature.navigation.BottomNavigationBar
import com.gestaoDeFinanca.feature.settings.LanguageDialog
import com.gestaoDeFinanca.feature.report.rememberMonthlyReportExporter
import com.gestaoDeFinanca.feature.cardbill.ui.CardBillImportDialog
import com.gestaoDeFinanca.feature.cards.data.loadCards
import com.gestaoDeFinanca.feature.cards.data.saveCards
import com.gestaoDeFinanca.feature.cards.domain.cardEntries
import com.gestaoDeFinanca.feature.cards.domain.CardPurchase
import com.gestaoDeFinanca.feature.cards.ui.CardsScreen

@Composable
fun FinanceApp() {
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("finance_data", android.content.Context.MODE_PRIVATE)
    }
    var entries by remember { mutableStateOf(loadEntries(preferences)) }
    var cards by remember { mutableStateOf(loadCards(preferences)) }
    val allEntries = remember(entries, cards) { entries + cards.flatMap(::cardEntries) }
    var language by remember {
        mutableStateOf(
            preferences.getString("app_language", AppLanguage.PORTUGUESE.name)
                ?.let(AppLanguage::valueOf) ?: AppLanguage.PORTUGUESE
        )
    }
    var selectedMonth by rememberSaveable { mutableStateOf(currentMonthIndex()) }
    var selectedTab by rememberSaveable { mutableStateOf(FinanceTab.HOME) }
    var showBalance by remember { mutableStateOf(true) }
    var showIncomeDialog by remember { mutableStateOf(false) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showQuickExpenseDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showBillImport by remember { mutableStateOf(false) }

    val copy: (String, String) -> String = { portuguese, english ->
        localized(language, portuguese, english)
    }
    val exportReport = rememberMonthlyReportExporter(allEntries, language, copy)

    fun addEntry(entry: FinanceEntry) {
        val updatedEntries = listOf(entry) + entries
        entries = updatedEntries
        saveEntries(preferences, updatedEntries)
    }

    fun addCardPurchases(cardId: String, purchases: List<CardPurchase>) {
        cards = cards.map { card ->
            if (card.id == cardId) card.copy(purchases = card.purchases + purchases) else card
        }
        saveCards(preferences, cards)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 82.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            if (selectedTab == FinanceTab.HOME) {
                OverviewScreen(
                    entries = allEntries,
                    recentEntries = entries,
                    cards = cards,
                    selectedMonth = selectedMonth,
                    language = language,
                    showBalance = showBalance,
                    onToggleBalance = { showBalance = !showBalance },
                    onAddIncome = { showIncomeDialog = true },
                    onAddExpense = { showExpenseDialog = true },
                    onQuickExpense = { showQuickExpenseDialog = true },
                    onPreviousMonth = { selectedMonth-- },
                    onNextMonth = { selectedMonth++ },
                    onSeeAll = { selectedTab = FinanceTab.ACTIVITY },
                    copy = copy
                )
            } else if (selectedTab == FinanceTab.ACTIVITY) {
                ActivityScreen(
                    entries = allEntries,
                    selectedMonth = selectedMonth,
                    language = language,
                    onPreviousMonth = { selectedMonth-- },
                    onNextMonth = { selectedMonth++ },
                    copy = copy
                )
            } else if (selectedTab == FinanceTab.CARDS) {
                CardsScreen(
                    cards = cards,
                    selectedMonth = selectedMonth,
                    language = language,
                    onPreviousMonth = { selectedMonth-- },
                    onNextMonth = { selectedMonth++ },
                    onAddCard = { card ->
                        cards = cards + card
                        saveCards(preferences, cards)
                    },
                    onAddPurchase = { cardId, purchase ->
                        addCardPurchases(cardId, listOf(purchase))
                    },
                    onImportPurchases = { cardId, purchases ->
                        addCardPurchases(cardId, purchases)
                    },
                    copy = copy
                )
            } else {
                BudgetScreen(
                    entries = allEntries,
                    selectedMonth = selectedMonth,
                    language = language,
                    onPreviousMonth = { selectedMonth-- },
                    onNextMonth = { selectedMonth++ },
                    onExportReport = { exportReport(selectedMonth) },
                    onImportBill = { showBillImport = true },
                    copy = copy
                )
            }
        }

        BottomNavigationBar(
            language = language,
            selectedTab = selectedTab,
            onTabClick = { selectedTab = it },
            onSettingsClick = { showLanguageDialog = true },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showIncomeDialog) {
        EntryDialog(
            type = EntryType.INCOME,
            startMonth = selectedMonth,
            language = language,
            onDismiss = { showIncomeDialog = false },
            onSave = {
                addEntry(it)
                showIncomeDialog = false
            },
            copy = copy
        )
    }
    if (showExpenseDialog) {
        EntryDialog(
            type = EntryType.EXPENSE,
            startMonth = selectedMonth,
            language = language,
            onDismiss = { showExpenseDialog = false },
            onSave = {
                addEntry(it)
                showExpenseDialog = false
            },
            copy = copy
        )
    }
    if (showQuickExpenseDialog) {
        QuickExpenseDialog(
            startMonth = selectedMonth,
            language = language,
            onDismiss = { showQuickExpenseDialog = false },
            onSave = {
                addEntry(it)
                showQuickExpenseDialog = false
            },
            copy = copy
        )
    }
    if (showLanguageDialog) {
        LanguageDialog(
            selectedLanguage = language,
            onSelect = { selected ->
                language = selected
                preferences.edit().putString("app_language", selected.name).apply()
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false },
            copy = copy
        )
    }
    if (showBillImport) {
        CardBillImportDialog(
            entries = entries,
            selectedMonth = selectedMonth,
            language = language,
            copy = copy,
            onDismiss = { showBillImport = false },
            onImport = { updated ->
                saveEntries(preferences, updated)
                entries = updated
                showBillImport = false
            }
        )
    }
}
