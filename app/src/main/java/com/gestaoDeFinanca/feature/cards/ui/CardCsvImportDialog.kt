package com.gestaoDeFinanca.feature.cards.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.formatMoney
import com.gestaoDeFinanca.core.format.localeFor
import com.gestaoDeFinanca.core.format.monthLabel
import com.gestaoDeFinanca.feature.cards.domain.CardCsvError
import com.gestaoDeFinanca.feature.cards.domain.CardCsvException
import com.gestaoDeFinanca.feature.cards.domain.CARD_PURCHASE_CSV_EXAMPLE
import com.gestaoDeFinanca.feature.cards.domain.CardPurchase
import com.gestaoDeFinanca.feature.cards.domain.CreditCard
import com.gestaoDeFinanca.feature.cards.domain.firstDueMonth
import com.gestaoDeFinanca.feature.cards.domain.parseCardPurchaseCsv
import com.gestaoDeFinanca.feature.cards.domain.purchaseDate
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_CSV_CHARS = 1_000_000
private class CsvTooLargeException : IOException()

private fun readCsv(input: InputStream): String {
    val decoder = StandardCharsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.REPORT)
        .onUnmappableCharacter(CodingErrorAction.REPORT)
    return InputStreamReader(input, decoder).use { reader ->
        val result = StringBuilder()
        val buffer = CharArray(4096)
        while (true) {
            val count = reader.read(buffer)
            if (count < 0) break
            if (result.length + count > MAX_CSV_CHARS) throw CsvTooLargeException()
            result.append(buffer, 0, count)
        }
        result.toString()
    }
}

@Composable
internal fun CardCsvImportDialog(
    card: CreditCard,
    language: AppLanguage,
    copy: (String, String) -> String,
    onDismiss: () -> Unit,
    onImport: (List<CardPurchase>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var purchases by remember { mutableStateOf<List<CardPurchase>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    fun csvError(failure: CardCsvException): String {
        val message = when (failure.error) {
            CardCsvError.EMPTY -> copy("O CSV não contém compras.", "The CSV contains no purchases.")
            CardCsvError.TOO_MANY_ROWS -> copy("O CSV pode conter no máximo 500 compras.", "The CSV can contain at most 500 purchases.")
            CardCsvError.MALFORMED -> copy("CSV inválido: verifique as aspas.", "Invalid CSV: check quotation marks.")
            CardCsvError.COLUMNS -> copy("São necessárias três colunas: compra, vezes e valor_parcela.", "Three columns are required: compra, vezes and valor_parcela.")
            CardCsvError.DESCRIPTION -> copy("Informe a descrição da compra.", "Enter a purchase description.")
            CardCsvError.INSTALLMENTS -> copy("Informe de 1 a 120 parcelas.", "Enter between 1 and 120 installments.")
            CardCsvError.VALUE -> copy("Informe um valor de parcela válido.", "Enter a valid installment value.")
            CardCsvError.TOTAL_TOO_LARGE -> copy("O valor total da compra é muito alto.", "The total purchase value is too large.")
        }
        return failure.line?.let { "${copy("Linha", "Line")} $it: $message" } ?: message
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            purchases = null
            error = null
            status = null
            busy = true
            val date = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())
            scope.launch {
                try {
                    purchases = withContext(Dispatchers.IO) {
                        val stream = context.contentResolver.openInputStream(uri)
                            ?: throw IOException("Unable to open CSV")
                        parseCardPurchaseCsv(readCsv(stream), date)
                    }
                } catch (failure: CardCsvException) {
                    error = csvError(failure)
                } catch (failure: CsvTooLargeException) {
                    error = copy("O arquivo é muito grande (máximo: 1.000.000 caracteres).", "The file is too large (maximum: 1,000,000 characters).")
                } catch (failure: IOException) {
                    error = copy("Não foi possível ler o arquivo. Use um CSV em UTF-8.", "Could not read the file. Use a UTF-8 CSV.")
                } catch (failure: SecurityException) {
                    error = copy("Não foi possível acessar o arquivo selecionado.", "Could not access the selected file.")
                } finally {
                    busy = false
                }
            }
        }
    }

    val exampleSaver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            error = null
            status = null
            busy = true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri)
                            ?: throw IOException("Unable to create CSV")
                        output.use { it.write(CARD_PURCHASE_CSV_EXAMPLE.toByteArray(StandardCharsets.UTF_8)) }
                    }
                    status = copy("Arquivo de exemplo salvo.", "Example file saved.")
                } catch (failure: IOException) {
                    error = copy("Não foi possível salvar o arquivo de exemplo.", "Could not save the example file.")
                } catch (failure: SecurityException) {
                    error = copy("Não foi possível salvar no local selecionado.", "Could not save to the selected location.")
                } finally {
                    busy = false
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("${copy("Importar compras", "Import purchases")} — ${card.name}") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(copy("CSV: compra, vezes, valor_parcela. O valor é por parcela; as compras usarão a data de hoje.",
                    "CSV: compra, vezes, valor_parcela. The value is per installment; purchases will use today's date."))
                Text(copy("Importar o mesmo arquivo novamente duplicará as compras.",
                    "Importing the same file again will duplicate the purchases."), fontSize = 12.sp)
                TextButton(onClick = { picker.launch(arrayOf("text/*", "application/csv", "application/vnd.ms-excel", "application/octet-stream")) }, enabled = !busy) {
                    Text(copy("Selecionar CSV", "Select CSV"))
                }
                TextButton(onClick = { exampleSaver.launch("exemplo_compras_cartao.csv") }, enabled = !busy) {
                    Text(copy("Baixar CSV de exemplo", "Download example CSV"))
                }
                if (busy) Text(copy("Processando arquivo...", "Processing file..."))
                error?.let { Text(it, color = Color(0xFFB3261E)) }
                status?.let { Text(it) }
                purchases?.let { items ->
                    Text("${copy("Compras", "Purchases")}: ${items.size} · ${copy("Data", "Date")}: ${items.first().date}",
                        fontWeight = FontWeight.Bold)
                    val dueMonth = firstDueMonth(card, requireNotNull(purchaseDate(items.first().date)))
                    Text("${copy("Primeiro vencimento", "First due month")}: ${monthLabel(dueMonth, localeFor(language))}")
                    items.forEach { item ->
                        Text("${item.description} · ${item.installments} × ${formatMoney(item.amountCents / item.installments, language)}")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { purchases?.let(onImport) }, enabled = !busy && purchases != null) {
                Text(copy("Importar", "Import"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text(copy("Cancelar", "Cancel")) } }
    )
}
