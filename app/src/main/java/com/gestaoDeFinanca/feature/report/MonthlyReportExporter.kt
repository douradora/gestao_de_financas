package com.gestaoDeFinanca.feature.report

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.format.AppLanguage
import java.io.IOException

@Composable
internal fun rememberMonthlyReportExporter(
    entries: List<FinanceEntry>,
    language: AppLanguage,
    copy: (String, String) -> String
): (Int) -> Unit {
    val context = LocalContext.current
    var reportMonth by rememberSaveable { mutableStateOf<Int?>(null) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val month = reportMonth
        if (uri != null && month != null) {
            try {
                val output = context.contentResolver.openOutputStream(uri)
                    ?: throw IOException("Unable to open the selected document")
                output.use { writeMonthlyReport(it, entries, month, language) }
                Toast.makeText(context, copy("Relatório salvo.", "Report saved."), Toast.LENGTH_LONG).show()
            } catch (error: IOException) {
                Toast.makeText(context, copy("Não foi possível salvar o relatório.", "Could not save the report."), Toast.LENGTH_LONG).show()
            } catch (error: SecurityException) {
                Toast.makeText(context, copy("Sem permissão para salvar o relatório.", "No permission to save the report."), Toast.LENGTH_LONG).show()
            }
        }
        reportMonth = null
    }
    return { month ->
        reportMonth = month
        launcher.launch("relatorio-${month / 12}-${(month % 12 + 1).toString().padStart(2, '0')}.pdf")
    }
}
