package com.gestaoDeFinanca.feature.overview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.finance.balanceThroughMonth
import com.gestaoDeFinanca.core.finance.monthlyTotal
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.formatMoney
import com.gestaoDeFinanca.core.ui.Ink
import com.gestaoDeFinanca.core.ui.LeafGreen
import com.gestaoDeFinanca.core.ui.Mint
import com.gestaoDeFinanca.feature.entries.ui.TransactionList
import com.gestaoDeFinanca.feature.cards.domain.CreditCard
import com.gestaoDeFinanca.feature.cards.domain.cardEntries

@Composable
internal fun ColumnScope.OverviewScreen(
    entries: List<FinanceEntry>,
    recentEntries: List<FinanceEntry>,
    cards: List<CreditCard>,
    selectedMonth: Int,
    language: AppLanguage,
    showBalance: Boolean,
    onToggleBalance: () -> Unit,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onQuickExpense: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSeeAll: () -> Unit,
    copy: (String, String) -> String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = copy("Visão geral", "Overview"),
                color = Ink,
                fontSize = 29.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Box {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = copy("Notificações", "Notifications"),
                tint = Ink,
                modifier = Modifier.size(25.dp)
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .align(Alignment.TopEnd)
                    .background(LeafGreen, CircleShape)
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    BalanceCard(
        balance = balanceThroughMonth(entries, selectedMonth),
        income = monthlyTotal(entries, EntryType.INCOME, selectedMonth),
        expenses = monthlyTotal(entries, EntryType.EXPENSE, selectedMonth),
        language = language,
        showBalance = showBalance,
        onToggleBalance = onToggleBalance,
        copy = copy
    )

    Spacer(modifier = Modifier.height(16.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ActionButton(
            text = copy("Rendimento", "Income"),
            icon = Icons.Filled.Add,
            background = Mint,
            modifier = Modifier.weight(1f),
            onClick = onAddIncome
        )
        ActionButton(
            text = copy("Gasto", "Expense"),
            icon = Icons.Filled.SwapHoriz,
            background = Color(0xFFF0F3F1),
            modifier = Modifier.weight(1f),
            onClick = onAddExpense
        )
        ActionButton(
            text = copy("Rápido", "Quick"),
            icon = Icons.Filled.MoreHoriz,
            background = Color(0xFFF0F3F1),
            modifier = Modifier.weight(0.82f),
            onClick = onQuickExpense
        )
    }

    Spacer(modifier = Modifier.height(18.dp))
    SpendingCard(
        entries = entries,
        selectedMonth = selectedMonth,
        language = language,
        onPreviousMonth = onPreviousMonth,
        onNextMonth = onNextMonth,
        copy = copy
    )

    if (cards.isNotEmpty()) {
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = copy("Cartões no mês", "Cards this month"),
            color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        cards.forEach { card ->
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp)) {
                Text(card.name, color = Ink, modifier = Modifier.weight(1f))
                Text(formatMoney(monthlyTotal(cardEntries(card), EntryType.EXPENSE, selectedMonth), language), color = Ink)
            }
        }
    }

    Spacer(modifier = Modifier.height(18.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = copy("Transações recentes", "Recent transactions"),
            color = Ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = copy("Ver tudo", "See all"),
            color = LeafGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable(onClick = onSeeAll)
        )
    }

    Spacer(modifier = Modifier.height(8.dp))
    TransactionList(
        entries = recentEntries,
        selectedMonth = selectedMonth,
        language = language,
        copy = copy
    )
}
