package com.gestaoDeFinanca.feature.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.localized
import com.gestaoDeFinanca.core.ui.Ink
import com.gestaoDeFinanca.core.ui.LeafGreen
import com.gestaoDeFinanca.core.ui.Muted

internal enum class FinanceTab { HOME, ACTIVITY, CARDS, BUDGET }

@Composable
internal fun BottomNavigationBar(
    language: AppLanguage,
    selectedTab: FinanceTab,
    onTabClick: (FinanceTab) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomItem(Icons.Filled.Home, localized(language, "Início", "Home"), selectedTab == FinanceTab.HOME) { onTabClick(FinanceTab.HOME) }
            BottomItem(Icons.Filled.BarChart, localized(language, "Atividade", "Activity"), selectedTab == FinanceTab.ACTIVITY) { onTabClick(FinanceTab.ACTIVITY) }
            BottomItem(Icons.Filled.CreditCard, localized(language, "Gastos Cartão", "Card spending"), selectedTab == FinanceTab.CARDS) { onTabClick(FinanceTab.CARDS) }
            BottomItem(Icons.Filled.PieChart, localized(language, "Orçamento", "Budget"), selectedTab == FinanceTab.BUDGET) { onTabClick(FinanceTab.BUDGET) }
            BottomItem(Icons.Filled.Settings, localized(language, "Ajustes", "Settings"), false, onSettingsClick)
        }
    }
}

@Composable
private fun RowScope.BottomItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) LeafGreen else Muted,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            color = if (selected) Ink else Muted,
            fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}
