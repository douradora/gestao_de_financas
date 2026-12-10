package com.gestaoDeFinanca.feature.overview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Locale
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.finance.monthlyTotal
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.localized
import com.gestaoDeFinanca.core.format.formatMoney
import com.gestaoDeFinanca.core.format.monthCalendar
import com.gestaoDeFinanca.core.format.monthLabel
import com.gestaoDeFinanca.core.ui.Ink
import com.gestaoDeFinanca.core.ui.DeepGreen
import com.gestaoDeFinanca.core.ui.LeafGreen
import com.gestaoDeFinanca.core.ui.Mint
import com.gestaoDeFinanca.core.ui.Canvas
import com.gestaoDeFinanca.core.ui.Muted

@Composable
internal fun BalanceCard(
    balance: Long,
    income: Long,
    expenses: Long,
    language: AppLanguage,
    showBalance: Boolean,
    onToggleBalance: () -> Unit,
    copy: (String, String) -> String
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(DeepGreen)
            .padding(horizontal = 21.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = copy("Saldo total", "Total balance"),
                color = Color(0xFFDCE9E3),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = if (showBalance) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                contentDescription = copy("Mostrar ou ocultar saldo", "Show or hide balance"),
                tint = Color(0xFFDCE9E3),
                modifier = Modifier
                    .size(19.dp)
                    .clickable(onClick = onToggleBalance)
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = if (showBalance) formatMoney(balance, language) else "••••••",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF28594A))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = copy("Resumo mensal", "Monthly summary"),
                color = Mint,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Row(modifier = Modifier.fillMaxWidth()) {
            SummaryAmount(
                title = copy("Rendimentos", "Income"),
                amount = income,
                language = language,
                icon = Icons.Filled.ArrowDownward,
                modifier = Modifier.weight(1f)
            )
            SummaryAmount(
                title = copy("Gastos", "Expenses"),
                amount = expenses,
                language = language,
                icon = Icons.Filled.ArrowUpward,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryAmount(
    title: String,
    amount: Long,
    language: AppLanguage,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFC9D9D2),
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(text = title, color = Color(0xFFC9D9D2), fontSize = 11.sp)
        }
        Text(
            text = formatMoney(amount, language),
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
internal fun ActionButton(
    text: String,
    icon: ImageVector,
    background: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Ink,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            color = Ink,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
internal fun SpendingCard(
    entries: List<FinanceEntry>,
    selectedMonth: Int,
    language: AppLanguage,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    copy: (String, String) -> String
) {
    val currentSpending = monthlyTotal(entries, EntryType.EXPENSE, selectedMonth)
    val previousSpending = monthlyTotal(entries, EntryType.EXPENSE, selectedMonth - 1)
    val monthValues = (6 downTo 0).map { selectedMonth - it }
        .map { monthlyTotal(entries, EntryType.EXPENSE, it) }
    val maxAmount = monthValues.maxOrNull()?.coerceAtLeast(1L) ?: 1L
    val locale = if (language == AppLanguage.PORTUGUESE) Locale.forLanguageTag("pt-BR") else Locale.US

    Row(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Canvas)
            .padding(start = 19.dp, end = 14.dp, top = 14.dp, bottom = 13.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = copy("Gastos", "Spending"),
                    color = Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Filled.ChevronLeft,
                    contentDescription = copy("Mês anterior", "Previous month"),
                    tint = Muted,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onPreviousMonth)
                )
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = copy("Próximo mês", "Next month"),
                    tint = Muted,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onNextMonth)
                )
            }
            Text(
                text = monthLabel(selectedMonth, locale),
                color = Muted,
                fontSize = 10.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatMoney(currentSpending, language),
                color = Ink,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (currentSpending <= previousSpending) {
                        Icons.Filled.ArrowDownward
                    } else {
                        Icons.Filled.ArrowUpward
                    },
                    contentDescription = null,
                    tint = LeafGreen,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = spendingChange(currentSpending, previousSpending, language),
                    color = LeafGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = copy("Visão mensal dos gastos", "Monthly spending"),
                color = Muted,
                fontSize = 10.sp,
                maxLines = 1
            )
        }

        Column(
            modifier = Modifier
                .width(92.dp)
                .padding(top = 54.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.height(63.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                monthValues.forEachIndexed { index, amount ->
                    val barHeight = if (amount == 0L) 4.dp else {
                        (6 + (amount.toDouble() / maxAmount * 43).toInt()).dp
                    }
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height(barHeight)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (index == monthValues.lastIndex) DeepGreen else Color(0xFFDCE5DC))
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                monthValues.indices.forEach { index ->
                    val month = selectedMonth - (6 - index)
                    Text(
                        text = SimpleDateFormat("M", locale).format(monthCalendar(month).time),
                        color = Muted,
                        fontSize = 8.sp
                    )
                }
            }
        }
    }
}

private fun spendingChange(current: Long, previous: Long, language: AppLanguage): String {
    if (previous == 0L) {
        return if (current == 0L) localized(language, "Igual ao mês passado", "Same as last month")
        else localized(language, "Sem comparação", "No comparison")
    }
    val percentage = ((current - previous).toDouble() / previous * 100).toInt()
    val direction = if (percentage <= 0) "↓" else "↑"
    return "$direction ${kotlin.math.abs(percentage)}% ${localized(language, "vs. mês anterior", "vs. last month")}"
}
