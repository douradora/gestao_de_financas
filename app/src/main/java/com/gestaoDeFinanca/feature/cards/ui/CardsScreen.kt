package com.gestaoDeFinanca.feature.cards.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.monthlyTotal
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.formatMoney
import com.gestaoDeFinanca.core.format.parseAmountCents
import com.gestaoDeFinanca.core.ui.Ink
import com.gestaoDeFinanca.core.ui.LeafGreen
import com.gestaoDeFinanca.core.ui.Muted
import com.gestaoDeFinanca.core.ui.MonthSelector
import com.gestaoDeFinanca.feature.cards.domain.CardPurchase
import com.gestaoDeFinanca.feature.cards.domain.CreditCard
import com.gestaoDeFinanca.feature.cards.domain.cardEntries
import com.gestaoDeFinanca.feature.cards.domain.purchaseDate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
internal fun CardsScreen(
    cards: List<CreditCard>,
    selectedMonth: Int,
    language: AppLanguage,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddCard: (CreditCard) -> Unit,
    onAddPurchase: (String, CardPurchase) -> Unit,
    onImportPurchases: (String, List<CardPurchase>) -> Unit,
    copy: (String, String) -> String
) {
    var addingCard by remember { mutableStateOf(false) }
    var purchaseCard by remember { mutableStateOf<CreditCard?>(null) }
    var csvCardId by rememberSaveable { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Text(copy("Gastos Cartão", "Card spending"), color = Ink, fontSize = 29.sp, fontWeight = FontWeight.Bold)
        MonthSelector(selectedMonth, language, onPreviousMonth, onNextMonth, copy)
        TextButton(onClick = { addingCard = true }) { Text(copy("+ Adicionar cartão", "+ Add card"), color = LeafGreen) }
        if (cards.isEmpty()) Text(copy("Nenhum cartão cadastrado.", "No cards added."), color = Muted)
        cards.forEach { card ->
            Spacer(Modifier.height(12.dp))
            Text(card.name, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(
                "${copy("Fechamento", "Closing")}: ${card.closingDay} · ${copy("Vencimento", "Due")}: ${card.dueDay}",
                color = Muted, fontSize = 12.sp
            )
            Text(
                "${copy("Total no mês", "Total for month")}: ${formatMoney(monthlyTotal(cardEntries(card), EntryType.EXPENSE, selectedMonth), language)}",
                color = Ink
            )
            TextButton(onClick = { purchaseCard = card }) { Text(copy("+ Adicionar compra", "+ Add purchase"), color = LeafGreen) }
            TextButton(onClick = { csvCardId = card.id }) { Text(copy("Importar compras CSV", "Import CSV purchases"), color = LeafGreen) }
            card.purchases.sortedByDescending { purchaseDate(it.date)?.timeInMillis }.forEach { purchase ->
                Text(purchase.description, color = Ink, fontWeight = FontWeight.Medium)
                Text(
                    "${purchase.date} · ${formatMoney(purchase.amountCents, language)} · ${purchase.installments}x",
                    color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            copy("Faturas importadas são despesas separadas. Não importe uma fatura já registrada aqui para evitar duplicação.",
                "Imported bills are separate expenses. Do not import a bill already recorded here to avoid double counting."),
            color = Muted, fontSize = 12.sp
        )
    }
    if (addingCard) CardDialog(copy, onDismiss = { addingCard = false }, onSave = { onAddCard(it); addingCard = false })
    purchaseCard?.let { card ->
        PurchaseDialog(card, copy, onDismiss = { purchaseCard = null }, onSave = {
            onAddPurchase(card.id, it)
            purchaseCard = null
        })
    }
    cards.firstOrNull { it.id == csvCardId }?.let { card ->
        CardCsvImportDialog(card, language, copy, onDismiss = { csvCardId = null }, onImport = { purchases ->
            onImportPurchases(card.id, purchases)
            csvCardId = null
        })
    }
}

@Composable
private fun CardDialog(copy: (String, String) -> String, onDismiss: () -> Unit, onSave: (CreditCard) -> Unit) {
    var name by remember { mutableStateOf("") }
    var closing by remember { mutableStateOf("") }
    var due by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(copy("Adicionar cartão", "Add card")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(copy("Nome do cartão", "Card name")) }, singleLine = true)
                OutlinedTextField(closing, { closing = it.filter(Char::isDigit) }, label = { Text(copy("Dia de fechamento", "Closing day")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(due, { due = it.filter(Char::isDigit) }, label = { Text(copy("Dia de vencimento", "Due day")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Text(copy("Compras no dia do fechamento entram na fatura que fecha nesse dia.",
                    "Purchases on the closing day belong to that statement."), color = Muted, fontSize = 12.sp)
                error?.let { Text(it, color = Color(0xFFB3261E)) }
            }
        },
        confirmButton = { TextButton(onClick = {
            val closeDay = closing.toIntOrNull()
            val dueDay = due.toIntOrNull()
            if (name.isBlank() || closeDay !in 1..31 || dueDay !in 1..31) {
                error = copy("Informe um nome e dias entre 1 e 31.", "Enter a name and days between 1 and 31.")
            } else {
                onSave(CreditCard(UUID.randomUUID().toString(), name.trim(), closeDay!!, dueDay!!))
            }
        }) { Text(copy("Salvar", "Save")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(copy("Cancelar", "Cancel")) } }
    )
}

@Composable
private fun PurchaseDialog(card: CreditCard, copy: (String, String) -> String, onDismiss: () -> Unit, onSave: (CardPurchase) -> Unit) {
    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())) }
    var installments by remember { mutableStateOf("1") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${copy("Nova compra", "New purchase")} — ${card.name}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(description, { description = it }, label = { Text(copy("Descrição", "Description")) }, singleLine = true)
                OutlinedTextField(amount, { amount = it }, label = { Text(copy("Valor total", "Total amount")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(date, { date = it }, label = { Text(copy("Data da compra (dd/mm/aaaa)", "Purchase date (dd/mm/yyyy)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text), singleLine = true)
                OutlinedTextField(installments, { installments = it.filter(Char::isDigit) }, label = { Text(copy("Número de parcelas", "Number of installments")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Text(copy("O valor total será dividido entre as parcelas.", "The total amount will be divided among installments."),
                    color = Muted, fontSize = 12.sp)
                error?.let { Text(it, color = Color(0xFFB3261E)) }
            }
        },
        confirmButton = { TextButton(onClick = {
            val cents = parseAmountCents(amount)
            val count = installments.toIntOrNull()
            if (description.isBlank() || cents == null || cents <= 0 || purchaseDate(date) == null || count !in 1..120) {
                error = copy("Informe descrição, valor, data válida e 1 a 120 parcelas.", "Enter a description, amount, valid date and 1 to 120 installments.")
            } else {
                onSave(CardPurchase(UUID.randomUUID().toString(), description.trim(), cents!!, date, count!!))
            }
        }) { Text(copy("Salvar", "Save")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(copy("Cancelar", "Cancel")) } }
    )
}
