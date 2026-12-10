package com.gestaoDeFinanca.feature.entries.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.ui.MonthScreenHeader

@Composable
internal fun ColumnScope.ActivityScreen(
    entries: List<FinanceEntry>,
    selectedMonth: Int,
    language: AppLanguage,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    copy: (String, String) -> String
) {
    MonthScreenHeader(copy("Atividade", "Activity"), selectedMonth, language, onPreviousMonth, onNextMonth, copy)
    Spacer(modifier = Modifier.height(16.dp))
    TransactionList(entries, selectedMonth, language, copy, limit = null)
}
