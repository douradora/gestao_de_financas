package com.gestaoDeFinanca.feature.cardbill.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.formatMoney
import com.gestaoDeFinanca.core.format.localeFor
import com.gestaoDeFinanca.core.format.monthLabel
import com.gestaoDeFinanca.core.format.parseAmountCents
import com.gestaoDeFinanca.feature.cardbill.data.BillAnalysisException
import com.gestaoDeFinanca.feature.cardbill.data.analyzeBill
import com.gestaoDeFinanca.feature.auth.GoogleAccount
import com.gestaoDeFinanca.feature.auth.GoogleAccountException
import com.google.firebase.FirebaseException
import com.google.firebase.ai.type.FirebaseAIException
import androidx.compose.runtime.DisposableEffect
import com.gestaoDeFinanca.feature.cardbill.domain.BillInstallmentDraft
import com.gestaoDeFinanca.feature.cardbill.domain.Installment
import com.gestaoDeFinanca.feature.cardbill.domain.applyCardBill
import com.gestaoDeFinanca.feature.cardbill.domain.forecastInstallments
import com.gestaoDeFinanca.feature.cardbill.domain.isForecastProtected
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun CardBillImportDialog(
    entries: List<FinanceEntry>,
    selectedMonth: Int,
    language: AppLanguage,
    copy: (String, String) -> String,
    onDismiss: () -> Unit,
    onImport: (List<FinanceEntry>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var month by remember { mutableStateOf(selectedMonth) }
    var cardName by remember { mutableStateOf("") }
    val account = remember(context) { GoogleAccount(context) }
    var signedIn by remember(account) { mutableStateOf(account.auth?.currentUser != null) }
    var accountName by remember(account) { mutableStateOf(account.auth?.currentUser?.displayName) }
    DisposableEffect(account) {
        val listener = com.google.firebase.auth.FirebaseAuth.AuthStateListener {
            signedIn = it.currentUser != null
            accountName = it.currentUser?.displayName
        }
        account.auth?.addAuthStateListener(listener)
        onDispose { account.auth?.removeAuthStateListener(listener) }
    }
    var pdfUri by remember { mutableStateOf<Uri?>(null) }
    var totalText by remember { mutableStateOf("") }
    var installments by remember { mutableStateOf<List<BillInstallmentDraft>>(emptyList()) }
    var warning by remember { mutableStateOf("") }
    var reviewed by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pdfUri = uri
            reviewed = false
            error = null
        }
    }

    fun localizedError(code: String?): String = when (code) {
        "invalid_pdf" -> copy("O arquivo selecionado não é um PDF válido.", "The selected file is not a valid PDF.")
        "pdf_too_large" -> copy("O PDF deve ter no máximo 10 MB.", "The PDF must be at most 10 MB.")
        "not_configured" -> copy("Configure o projeto Firebase e adicione google-services.json ao aplicativo.", "Configure Firebase and add google-services.json to the app.")
        "missing_oauth" -> copy("Configure o login Google no Firebase e atualize google-services.json.", "Configure Google sign-in in Firebase and update google-services.json.")
        "cancelled" -> copy("Login cancelado.", "Sign-in cancelled.")
        "credential_error", "invalid_credential", "firebase_auth" -> copy("Não foi possível entrar com Google. Verifique a configuração Firebase e a conexão.", "Could not sign in with Google. Check Firebase setup and your connection.")
        "clear_credentials" -> copy("A sessão foi encerrada, mas não foi possível limpar as credenciais do dispositivo.", "Signed out, but could not clear credentials from the device.")
        "firebase_ai" -> copy("Não foi possível analisar com Firebase AI. Verifique o acesso, App Check, cota e conexão.", "Firebase AI analysis failed. Check access, App Check, quota and connection.")
        "incomplete", "invalid_response", "too_many_items" -> copy("A IA não retornou uma análise completa. Tente novamente.", "The AI did not return a complete analysis. Try again.")
        else -> copy("Não foi possível ler ou enviar a fatura. Verifique a conexão e tente novamente.", "Could not read or send the bill. Check your connection and try again.")
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(copy("Importar fatura", "Import card bill")) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(copy(
                    "Selecione o mês de vencimento e use sempre o mesmo nome para cada cartão.",
                    "Select the due month and always use the same name for each card."
                ))
                Text(copy(
                    "Faturas importadas são despesas separadas das compras em Gastos Cartão e podem duplicar valores.",
                    "Imported bills are separate from Card spending purchases and may double-count amounts."
                ))
                Row {
                    TextButton(onClick = { month-- }, enabled = !busy) { Text("‹") }
                    Text(monthLabel(month, localeFor(language)), modifier = Modifier.weight(1f))
                    TextButton(onClick = { month++ }, enabled = !busy) { Text("›") }
                }
                OutlinedTextField(
                    value = cardName,
                    onValueChange = { cardName = it },
                    label = { Text(copy("Nome do cartão", "Card name")) },
                    singleLine = true,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                )
                val cards = entries.mapNotNull { it.cardBill?.cardName }.distinctBy { it.lowercase() }
                if (cards.isNotEmpty()) {
                    Text(copy("Cartões já usados:", "Previously used cards:"))
                    cards.forEach { name ->
                        TextButton(onClick = { cardName = name }, enabled = !busy) { Text(name) }
                    }
                }
                if (signedIn) {
                    Text(copy("Conta conectada", "Signed-in account") + (accountName?.let { ": $it" } ?: ""))
                    TextButton(onClick = {
                        busy = true
                        error = null
                        scope.launch {
                            try {
                                account.signOut()
                            } catch (failure: GoogleAccountException) {
                                error = localizedError(failure.code)
                            } finally {
                                busy = false
                            }
                        }
                    }, enabled = !busy) { Text(copy("Sair da conta", "Sign out")) }
                } else {
                    TextButton(onClick = {
                        busy = true
                        error = null
                        scope.launch {
                            try {
                                account.signIn()
                            } catch (failure: GoogleAccountException) {
                                error = localizedError(failure.code)
                            } finally {
                                busy = false
                            }
                        }
                    }, enabled = !busy) { Text(copy("Entrar com Google", "Sign in with Google")) }
                }
                Text(copy(
                    "A fatura completa, incluindo dados pessoais e financeiros, será enviada ao Google pelo Firebase AI Logic. Dependendo do plano, o Google pode usar os dados para melhorar seus produtos. Consulte os termos e custos do projeto.",
                    "The entire bill, including personal and financial data, will be sent to Google via Firebase AI Logic. Depending on your plan, Google may use data to improve its products. Check your project's terms and costs."
                ))
                TextButton(onClick = { picker.launch(arrayOf("application/pdf")) }, enabled = !busy) {
                    Text(if (pdfUri == null) copy("Selecionar PDF", "Select PDF") else copy("PDF selecionado — trocar", "PDF selected — change"))
                }
                TextButton(
                    enabled = !busy && pdfUri != null && signedIn,
                    onClick = {
                        val uri = pdfUri ?: return@TextButton
                        busy = true
                        error = null
                        reviewed = false
                        scope.launch {
                            try {
                                val analysis = withContext(Dispatchers.IO) { analyzeBill(context.contentResolver, uri) }
                                totalText = analysis.totalText
                                installments = analysis.installments
                                warning = analysis.warning
                                reviewed = true
                            } catch (failure: IOException) {
                                error = localizedError((failure as? BillAnalysisException)?.message)
                            } catch (failure: SecurityException) {
                                error = localizedError("file_unavailable")
                            } catch (failure: FirebaseException) {
                                error = localizedError("firebase_ai")
                            } catch (failure: FirebaseAIException) {
                                error = localizedError("firebase_ai")
                            } finally {
                                busy = false
                            }
                        }
                    }
                ) { Text(copy("Autorizar envio e analisar", "Authorize upload and analyze")) }
                if (busy) {
                    CircularProgressIndicator()
                    Text(copy("Analisando fatura…", "Analyzing bill…"))
                }
                if (reviewed) {
                    Text(copy(
                        "Confira o total e cada parcela com o PDF. A IA pode cometer erros. O total atual substitui a previsão deste cartão; previsões futuras anteriores serão recalculadas.",
                        "Check the total and each installment against the PDF. AI can make mistakes. This bill replaces the card's forecast for this month; earlier future forecasts will be recalculated."
                    ))
                    if (warning.isNotBlank()) Text(warning, color = Color(0xFFB3261E))
                    OutlinedTextField(
                        value = totalText, onValueChange = { totalText = it },
                        label = { Text(copy("Total da fatura (R$)", "Bill total (BRL)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    Text(copy("Parcelas identificadas", "Identified installments"))
                    installments.forEachIndexed { index, item ->
                        fun update(updated: BillInstallmentDraft) {
                            installments = installments.toMutableList().also { it[index] = updated }
                        }
                        OutlinedTextField(
                            value = item.description, onValueChange = { update(item.copy(description = it)) },
                            label = { Text(copy("Descrição", "Description")) },
                            singleLine = true, modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = item.amountText, onValueChange = { update(item.copy(amountText = it)) },
                            label = { Text(copy("Valor de cada parcela (R$)", "Amount per installment (BRL)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true, modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = item.currentText, onValueChange = { update(item.copy(currentText = it.filter(Char::isDigit))) },
                                label = { Text(copy("Parcela atual", "Current")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true, modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = item.totalText, onValueChange = { update(item.copy(totalText = it.filter(Char::isDigit))) },
                                label = { Text(copy("Total", "Total")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true, modifier = Modifier.weight(1f)
                            )
                        }
                        TextButton(onClick = { installments = installments.filterIndexed { i, _ -> i != index } }) {
                            Text(copy("Remover parcela", "Remove installment"))
                        }
                    }
                    TextButton(onClick = { installments = installments + BillInstallmentDraft("", "", "", "") }) {
                        Text(copy("Adicionar parcela", "Add installment"))
                    }
                    Text(copy(
                        "Previsões contêm apenas parcelas informadas, não novas compras ou juros. Faturas confirmadas e previsões de faturas mais recentes são preservadas.",
                        "Forecasts include only listed installments, not new purchases or interest. Confirmed bills and forecasts from newer bills are preserved."
                    ))
                    val matching = entries.filter {
                        it.cardBill?.cardName?.trim()?.equals(cardName.trim(), ignoreCase = true) == true &&
                            it.startMonth == month
                    }
                    if (matching.isNotEmpty()) {
                        Text(copy("Já existe um valor para este cartão e mês; ele será substituído.", "An amount already exists for this card and month; it will be replaced."), color = Color(0xFFB3261E))
                    }
                    val parsed = installments.mapNotNull { item ->
                        val cents = parseAmountCents(item.amountText)
                        val current = item.currentText.toIntOrNull()
                        val total = item.totalText.toIntOrNull()
                        if (item.description.isBlank() || cents == null || cents <= 0 ||
                            current == null || total == null || total !in 1..120 || current !in 1..total) null
                        else Installment(item.description.trim(), cents, current, total)
                    }
                    if (parsed.size == installments.size) {
                        val forecasts = try { forecastInstallments(parsed, month) } catch (_: ArithmeticException) { null }
                        forecasts?.forEach { (target, amount) ->
                            val protected = isForecastProtected(entries, cardName, month, target)
                            Text("${monthLabel(target, localeFor(language))}: ${formatMoney(amount, language)}" +
                                if (protected) copy(" (fatura mais recente prevalece)", " (newer bill takes precedence)") else "")
                        }
                    }
                }
                error?.let { Text(it, color = Color(0xFFB3261E)) }
                Spacer(modifier = Modifier.height(4.dp))
            }
        },
        confirmButton = {
            if (reviewed) TextButton(onClick = {
                val total = parseAmountCents(totalText)
                val parsed = installments.mapNotNull { item ->
                    val amount = parseAmountCents(item.amountText)
                    val current = item.currentText.toIntOrNull()
                    val count = item.totalText.toIntOrNull()
                    if (item.description.isBlank() || amount == null || amount <= 0 ||
                        current == null || count == null || count !in 1..120 || current !in 1..count) null
                    else Installment(item.description.trim(), amount, current, count)
                }
                when {
                    cardName.isBlank() -> error = copy("Informe o nome do cartão.", "Enter a card name.")
                    total == null || total <= 0 -> error = copy("Informe um total de fatura válido.", "Enter a valid bill total.")
                    parsed.size != installments.size -> error = copy("Confira descrição, valor e números de todas as parcelas (até 120).", "Check the description, amount and numbers of all installments (up to 120).")
                    else -> try {
                        val forecasts = forecastInstallments(parsed, month)
                        onImport(applyCardBill(entries, cardName, month, total, forecasts))
                    } catch (_: ArithmeticException) {
                        error = copy("Os valores das parcelas são grandes demais.", "Installment amounts are too large.")
                    }
                }
            }) { Text(copy("Confirmar lançamento", "Confirm import")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) { Text(copy("Cancelar", "Cancel")) }
        }
    )
}
