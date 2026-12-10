package com.gestaoDeFinanca.feature.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gestaoDeFinanca.core.finance.MonthlySummary
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.formatMoney
import com.gestaoDeFinanca.core.ui.Ink
import com.gestaoDeFinanca.core.ui.Canvas

@Composable
internal fun BudgetSummary(
    summary: MonthlySummary,
    language: AppLanguage,
    copy: (String, String) -> String
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(18.dp)).background(Canvas).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        listOf(
            copy("Rendimentos do mês", "Monthly income") to summary.income,
            copy("Despesas do mês", "Monthly expenses") to summary.expenses,
            copy("Saldo do mês", "Monthly balance") to summary.monthlyBalance,
            copy("Saldo acumulado", "Total balance") to summary.totalBalance
        ).forEach { (label, amount) ->
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = Ink, modifier = Modifier.weight(1f))
                Text(formatMoney(amount, language), color = Ink, fontWeight = FontWeight.Bold)
            }
        }
    }
}
