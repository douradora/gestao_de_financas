package com.gestaoDeFinanca.feature.budget

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import com.gestaoDeFinanca.core.finance.CardBillKind
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.finance.entriesForMonth
import com.gestaoDeFinanca.core.finance.monthlySummary
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.formatMoney
import com.gestaoDeFinanca.core.ui.Ink
import com.gestaoDeFinanca.core.ui.Muted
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
    onImportBill: () -> Unit,
    copy: (String, String) -> String
) {
    MonthScreenHeader(copy("Orçamento", "Budget"), selectedMonth, language, onPreviousMonth, onNextMonth, copy)
    Spacer(modifier = Modifier.height(16.dp))
    BudgetSummary(monthlySummary(entries, selectedMonth), language, copy)
    Spacer(modifier = Modifier.height(16.dp))
    val bills = entriesForMonth(entries, selectedMonth).filter { it.cardBill != null }
    if (bills.isNotEmpty()) {
        Text(
            copy("Faturas por cartão", "Bills by card"),
            color = Ink,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        bills.forEach { entry ->
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp)) {
                androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                    Text(entry.cardBill!!.cardName, color = Ink)
                    Text(
                        if (entry.cardBill.kind == CardBillKind.ACTUAL) copy("Fatura confirmada", "Confirmed bill")
                        else copy("Previsão de parcelas", "Installment forecast"),
                        color = Muted
                    )
                }
                Text(formatMoney(entry.amountCents, language), color = Ink, fontWeight = FontWeight.SemiBold)
            }
        }
    }
    TextButton(onClick = onImportBill, modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(copy("Importar fatura com IA", "Import bill with AI"), color = LeafGreen)
    }
    TextButton(onClick = onExportReport, modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(copy("Salvar relatório mensal em PDF", "Save monthly report as PDF"), color = LeafGreen)
    }
}
