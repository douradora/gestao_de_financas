package com.gestaoDeFinanca.feature.entries.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.EntrySchedule
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.localeFor
import com.gestaoDeFinanca.core.format.parseAmountCents
import com.gestaoDeFinanca.core.format.monthLabel
import com.gestaoDeFinanca.core.ui.Ink
import com.gestaoDeFinanca.core.ui.LeafGreen
import com.gestaoDeFinanca.core.ui.Muted
import com.gestaoDeFinanca.core.ui.ScheduleChip

@Composable
internal fun EntryDialog(
    type: EntryType,
    startMonth: Int,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (FinanceEntry) -> Unit,
    copy: (String, String) -> String
) {
    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var schedule by remember { mutableStateOf(EntrySchedule.ONCE) }
    var durationText by remember { mutableStateOf("3") }
    var validationError by remember { mutableStateOf<String?>(null) }
    val isIncome = type == EntryType.INCOME

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isIncome) copy("Adicionar rendimento", "Add income") else copy("Adicionar gasto", "Add expense"),
                color = Ink,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${copy("Mês de início", "Starting month")}: ${
                        monthLabel(startMonth, localeFor(language))
                    }",
                    color = Muted,
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; validationError = null },
                    label = { Text(copy("Valor", "Amount")) },
                    prefix = { Text(if (language == AppLanguage.PORTUGUESE) "R$ " else "$ ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; validationError = null },
                    label = { Text(copy("Descrição", "Description")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = copy("Frequência", "Frequency"),
                    color = Ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ScheduleChip(
                        label = copy("Pontual", "One-time"),
                        selected = schedule == EntrySchedule.ONCE,
                        onClick = { schedule = EntrySchedule.ONCE }
                    )
                    ScheduleChip(
                        label = copy("Mensal", "Monthly"),
                        selected = schedule == EntrySchedule.REPEATING,
                        onClick = { schedule = EntrySchedule.REPEATING }
                    )
                    if (!isIncome) {
                        ScheduleChip(
                            label = copy("Prazo", "Term"),
                            selected = schedule == EntrySchedule.TERM,
                            onClick = { schedule = EntrySchedule.TERM }
                        )
                    }
                }
                if (schedule == EntrySchedule.TERM) {
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter(Char::isDigit); validationError = null },
                        label = { Text(copy("Duração em meses", "Duration in months")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = copy(
                            "O valor será lançado em cada mês do prazo, incluindo o mês inicial.",
                            "The amount is applied in every month of the term, including the start month."
                        ),
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
                validationError?.let { Text(it, color = Color(0xFFB3261E), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cents = parseAmountCents(amountText)
                    val duration = if (schedule == EntrySchedule.TERM) durationText.toIntOrNull() else 0
                    when {
                        cents == null -> validationError = copy("Informe um valor válido.", "Enter a valid amount.")
                        description.isBlank() -> validationError = copy("Informe uma descrição.", "Enter a description.")
                        schedule == EntrySchedule.TERM && (duration == null || duration < 1) ->
                            validationError = copy("Informe um prazo de pelo menos 1 mês.", "Enter a term of at least 1 month.")
                        else -> onSave(
                            FinanceEntry(
                                id = System.currentTimeMillis(),
                                type = type,
                                amountCents = cents,
                                description = description.trim(),
                                startMonth = startMonth,
                                schedule = schedule,
                                durationMonths = duration ?: 0
                            )
                        )
                    }
                }
            ) {
                Text(copy("Salvar", "Save"), color = LeafGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(copy("Cancelar", "Cancel"), color = Muted) }
        },
        containerColor = Color.White,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
internal fun QuickExpenseDialog(
    startMonth: Int,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (FinanceEntry) -> Unit,
    copy: (String, String) -> String
) {
    var amountText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("coffee") }
    var customDescription by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val description = when (selectedCategory) {
        "coffee" -> copy("Café", "Coffee")
        "lunch" -> copy("Almoço", "Lunch")
        "snack" -> copy("Lanche", "Snack")
        else -> customDescription.trim()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = copy("Gasto rápido", "Quick expense"),
                color = Ink,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${copy("Mês", "Month")}: ${monthLabel(startMonth, localeFor(language))}",
                    color = Muted,
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; validationError = null },
                    label = { Text(copy("Valor", "Amount")) },
                    prefix = { Text(if (language == AppLanguage.PORTUGUESE) "R$ " else "$ ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(copy("Descrição", "Description"), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    ScheduleChip(copy("Café", "Coffee"), selectedCategory == "coffee") { selectedCategory = "coffee" }
                    ScheduleChip(copy("Almoço", "Lunch"), selectedCategory == "lunch") { selectedCategory = "lunch" }
                    ScheduleChip(copy("Lanche", "Snack"), selectedCategory == "snack") { selectedCategory = "snack" }
                }
                ScheduleChip(copy("Outro", "Other"), selectedCategory == "other") { selectedCategory = "other" }
                if (selectedCategory == "other") {
                    OutlinedTextField(
                        value = customDescription,
                        onValueChange = { customDescription = it; validationError = null },
                        label = { Text(copy("Descrição livre", "Custom description")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                validationError?.let { Text(it, color = Color(0xFFB3261E), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cents = parseAmountCents(amountText)
                    when {
                        cents == null -> validationError = copy("Informe um valor válido.", "Enter a valid amount.")
                        description.isBlank() -> validationError = copy("Informe uma descrição.", "Enter a description.")
                        else -> onSave(
                            FinanceEntry(
                                id = System.currentTimeMillis(),
                                type = EntryType.EXPENSE,
                                amountCents = cents,
                                description = description,
                                startMonth = startMonth,
                                schedule = EntrySchedule.ONCE
                            )
                        )
                    }
                }
            ) {
                Text(copy("Adicionar", "Add"), color = LeafGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(copy("Cancelar", "Cancel"), color = Muted) }
        },
        containerColor = Color.White
    )
}
