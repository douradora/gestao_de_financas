package com.gestaoDeFinanca.feature.budget

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.finance.monthlySummary
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.ui.LeafGreen
import com.gestaoDeFinanca.core.ui.MonthScreenHeader

@Composable
internal fun ColumnScope.BudgetScreen(
    entries: List<FinanceEntry>,
    selectedMonth: Int,
    language: AppLanguage,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onExportReport: () -> Unit,
    copy: (String, String) -> String
) {
    MonthScreenHeader(copy("Orçamento", "Budget"), selectedMonth, language, onPreviousMonth, onNextMonth, copy)
    Spacer(modifier = Modifier.height(16.dp))
    BudgetSummary(monthlySummary(entries, selectedMonth), language, copy)
    Spacer(modifier = Modifier.height(16.dp))
    TextButton(onClick = onExportReport, modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(copy("Salvar relatório mensal em PDF", "Save monthly report as PDF"), color = LeafGreen)
    }
}
