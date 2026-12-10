package com.gestaoDeFinanca.feature.report

import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.OutputStream
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.EntrySchedule
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.finance.entriesForMonth
import com.gestaoDeFinanca.core.finance.monthlySummary
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.format.localized
import com.gestaoDeFinanca.core.format.formatMoney
import com.gestaoDeFinanca.core.format.localeFor
import com.gestaoDeFinanca.core.format.monthLabel

fun writeMonthlyReport(
    output: OutputStream,
    entries: List<FinanceEntry>,
    month: Int,
    language: AppLanguage
) {
    val document = PdfDocument()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 12f
    }
    val pageWidth = 595
    val pageHeight = 842
    val margin = 40f
    val lineHeight = 18f
    var pageNumber = 0
    var page: PdfDocument.Page? = null
    var y = 0f

    fun newPage() {
        page?.let(document::finishPage)
        pageNumber++
        page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        y = margin
    }

    fun line(text: String) {
        var remaining = text
        do {
            if (page == null || y > pageHeight - margin) newPage()
            val count = if (remaining.isEmpty()) 0 else
                paint.breakText(remaining, true, pageWidth - 2 * margin, null).coerceAtLeast(1)
            val safeCount = if (count < remaining.length && count > 0 &&
                Character.isHighSurrogate(remaining[count - 1]) &&
                Character.isLowSurrogate(remaining[count])) count + 1 else count
            page!!.canvas.drawText(remaining.substring(0, safeCount), margin, y, paint)
            remaining = remaining.substring(safeCount)
            y += lineHeight
        } while (remaining.isNotEmpty())
    }

    try {
        val summary = monthlySummary(entries, month)
        fun copy(pt: String, en: String) = localized(language, pt, en)
        line("${copy("Relatório mensal", "Monthly report")} - ${monthLabel(month, localeFor(language))}")
        line("")
        line("${copy("Rendimentos do mês", "Monthly income")}: ${formatMoney(summary.income, language)}")
        line("${copy("Despesas do mês", "Monthly expenses")}: ${formatMoney(summary.expenses, language)}")
        line("${copy("Saldo do mês", "Monthly balance")}: ${formatMoney(summary.monthlyBalance, language)}")
        line("${copy("Saldo acumulado", "Total balance")}: ${formatMoney(summary.totalBalance, language)}")
        line("")
        line(copy("Lançamentos", "Transactions"))
        val monthEntries = entriesForMonth(entries, month)
        if (monthEntries.isEmpty()) {
            line(copy("Nenhuma transação neste mês.", "No transactions this month."))
        } else {
            monthEntries.forEach { entry ->
                val type = if (entry.type == EntryType.INCOME) copy("Rendimento", "Income") else copy("Despesa", "Expense")
                val frequency = when (entry.schedule) {
                    EntrySchedule.ONCE -> copy("Pontual", "One-time")
                    EntrySchedule.REPEATING -> copy("Mensal", "Monthly")
                    EntrySchedule.TERM -> copy("${entry.durationMonths} meses", "${entry.durationMonths} months")
                }
                line("$type - $frequency - ${formatMoney(entry.amountCents, language)}")
                entry.description.split('\n').forEach { line(it) }
                line("")
            }
        }
        page?.let(document::finishPage)
        page = null
        document.writeTo(output)
    } finally {
        page?.let(document::finishPage)
        document.close()
    }
}
