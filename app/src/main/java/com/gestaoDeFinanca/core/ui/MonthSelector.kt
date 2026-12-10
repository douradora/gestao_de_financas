package com.gestaoDeFinanca.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.localeFor
import com.gestaoDeFinanca.core.format.monthLabel

@Composable
internal fun ColumnScope.MonthScreenHeader(
    title: String,
    selectedMonth: Int,
    language: AppLanguage,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    copy: (String, String) -> String
) {
    Text(
        text = title,
        color = Ink,
        fontSize = 29.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 24.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    MonthSelector(selectedMonth, language, onPreviousMonth, onNextMonth, copy)
}

@Composable
internal fun MonthSelector(
    selectedMonth: Int,
    language: AppLanguage,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    copy: (String, String) -> String
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.ChevronLeft,
            contentDescription = copy("Mês anterior", "Previous month"),
            tint = Ink,
            modifier = Modifier.size(36.dp).clickable(onClick = onPreviousMonth)
        )
        Text(
            monthLabel(selectedMonth, localeFor(language)),
            color = Ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
        )
        Icon(
            Icons.Filled.ChevronRight,
            contentDescription = copy("Próximo mês", "Next month"),
            tint = Ink,
            modifier = Modifier.size(36.dp).clickable(onClick = onNextMonth)
        )
    }
}
