package com.gestaoDeFinanca.feature.entries.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.EntrySchedule
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.finance.CardBillKind
import com.gestaoDeFinanca.core.finance.entriesForMonth
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.formatMoney
import com.gestaoDeFinanca.core.ui.Ink
import com.gestaoDeFinanca.core.ui.DeepGreen
import com.gestaoDeFinanca.core.ui.LeafGreen
import com.gestaoDeFinanca.core.ui.Canvas
import com.gestaoDeFinanca.core.ui.Muted

@Composable
internal fun TransactionList(
    entries: List<FinanceEntry>,
    selectedMonth: Int,
    language: AppLanguage,
    copy: (String, String) -> String,
    limit: Int? = 5
) {
    val monthEntries = entriesForMonth(entries, selectedMonth)
    val activeEntries = if (limit == null) monthEntries else monthEntries.take(limit)

    if (activeEntries.isEmpty()) {
        Text(
            text = copy("Nenhuma transação neste mês.", "No transactions this month."),
            color = Muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
        )
    } else {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            activeEntries.forEach { entry ->
                TransactionRow(entry = entry, language = language, copy = copy)
            }
        }
    }
}

@Composable
private fun TransactionRow(
    entry: FinanceEntry,
    language: AppLanguage,
    copy: (String, String) -> String
) {
    val positive = entry.type == EntryType.INCOME
    val icon = if (positive) Icons.Filled.AccountBalanceWallet else {
        if (entry.description.contains("café", true) || entry.description.contains("coffee", true)) {
            Icons.Filled.LocalCafe
        } else {
            Icons.Filled.ShoppingCart
        }
    }
    val frequency = when {
        entry.cardBill?.kind == CardBillKind.ACTUAL -> copy("Fatura confirmada", "Confirmed bill")
        entry.cardBill?.kind == CardBillKind.FORECAST -> copy("Previsão de parcelas", "Installment forecast")
        else -> when (entry.schedule) {
        EntrySchedule.ONCE -> copy("Pontual", "One-time")
        EntrySchedule.REPEATING -> copy("Mensal", "Monthly")
        EntrySchedule.TERM -> copy("${entry.durationMonths} meses", "${entry.durationMonths} months")
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Canvas)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (positive) Color(0xFFE2F0E7) else Color(0xFFF1EEE3)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = DeepGreen, modifier = Modifier.size(21.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.description,
                color = Ink,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = frequency, color = Muted, fontSize = 10.sp)
        }
        Text(
            text = "${if (positive) "+" else "−"}${formatMoney(entry.amountCents, language)}",
            color = if (positive) LeafGreen else Ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}
