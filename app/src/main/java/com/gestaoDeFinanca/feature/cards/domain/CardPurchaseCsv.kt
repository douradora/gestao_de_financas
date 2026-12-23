package com.gestaoDeFinanca.feature.cards.domain

import com.gestaoDeFinanca.core.format.parseAmountCents
import java.util.UUID

internal const val CARD_PURCHASE_CSV_EXAMPLE =
    "compra,vezes,valor_parcela\r\nNotebook,3,100.50\r\nLivro,2,25.00\r\n"

internal enum class CardCsvError {
    EMPTY, TOO_MANY_ROWS, MALFORMED, COLUMNS, DESCRIPTION, INSTALLMENTS, VALUE, TOTAL_TOO_LARGE
}

internal class CardCsvException(val error: CardCsvError, val line: Int? = null) : Exception()

private data class CsvRow(val line: Int, val fields: List<String>)

internal fun parseCardPurchaseCsv(text: String, date: String): List<CardPurchase> {
    require(purchaseDate(date) != null)
    val input = text.removePrefix("\uFEFF")
    val delimiter = detectDelimiter(input)
    val rows = parseRows(input, delimiter).filterNot { row -> row.fields.all { it.isBlank() } }
    if (rows.isEmpty()) throw CardCsvException(CardCsvError.EMPTY)
    val first = rows.first().fields.map { it.trim().lowercase() }
    val hasHeader = first.size == 3 &&
        first[0] in setOf("purchase", "purchases", "purchanse", "compra") &&
        first[1] in setOf("vezes", "times", "installments", "parcelas") &&
        first[2] in setOf("valor_parcela", "value", "valor")
    val data = if (hasHeader) rows.drop(1) else rows
    if (data.isEmpty()) throw CardCsvException(CardCsvError.EMPTY)
    if (data.size > 500) throw CardCsvException(CardCsvError.TOO_MANY_ROWS)
    return data.map { row ->
        if (row.fields.size != 3) throw CardCsvException(CardCsvError.COLUMNS, row.line)
        val description = row.fields[0].trim()
        if (description.isEmpty()) throw CardCsvException(CardCsvError.DESCRIPTION, row.line)
        val installments = row.fields[1].trim().toIntOrNull()
        if (installments !in 1..120) throw CardCsvException(CardCsvError.INSTALLMENTS, row.line)
        val installmentValue = parseAmountCents(row.fields[2])
        if (installmentValue == null || installmentValue <= 0) throw CardCsvException(CardCsvError.VALUE, row.line)
        if (installmentValue > Long.MAX_VALUE / installments!!) throw CardCsvException(CardCsvError.TOTAL_TOO_LARGE, row.line)
        CardPurchase(UUID.randomUUID().toString(), description, installmentValue * installments, date, installments)
    }
}

private fun detectDelimiter(text: String): Char {
    var quoted = false
    var index = 0
    var commas = 0
    var semicolons = 0
    var hasContent = false
    while (index < text.length) {
        val char = text[index]
        if (char == '"') {
            hasContent = true
            if (quoted && index + 1 < text.length && text[index + 1] == '"') index++
            else quoted = !quoted
        } else if (!quoted && (char == '\r' || char == '\n')) {
            if (hasContent) break
        } else if (!quoted && char == ';') {
            semicolons++
            hasContent = true
        } else if (!quoted && char == ',') {
            commas++
            hasContent = true
        } else if (!char.isWhitespace()) {
            hasContent = true
        }
        index++
    }
    return if (semicolons >= 2 && commas != 2) ';' else ','
}

private fun parseRows(text: String, delimiter: Char): List<CsvRow> {
    val rows = mutableListOf<CsvRow>()
    val fields = mutableListOf<String>()
    val field = StringBuilder()
    var line = 1
    var rowLine = 1
    var quoted = false
    var closedQuote = false
    var index = 0
    fun endField() {
        fields.add(field.toString())
        field.clear()
        closedQuote = false
    }
    fun endRow() {
        endField()
        rows.add(CsvRow(rowLine, fields.toList()))
        fields.clear()
    }
    while (index < text.length) {
        val char = text[index]
        when {
            quoted && char == '"' && index + 1 < text.length && text[index + 1] == '"' -> {
                field.append('"')
                index++
            }
            quoted && char == '"' -> { quoted = false; closedQuote = true }
            quoted -> {
                field.append(char)
                if (char == '\n' || (char == '\r' && (index + 1 == text.length || text[index + 1] != '\n'))) line++
            }
            char == delimiter -> endField()
            char == '\r' || char == '\n' -> {
                endRow()
                if (char == '\r' && index + 1 < text.length && text[index + 1] == '\n') index++
                line++
                rowLine = line
            }
            closedQuote && char.isWhitespace() -> Unit
            closedQuote -> throw CardCsvException(CardCsvError.MALFORMED, line)
            char == '"' && field.isBlank() -> { field.clear(); quoted = true }
            char == '"' -> throw CardCsvException(CardCsvError.MALFORMED, line)
            else -> field.append(char)
        }
        index++
    }
    if (quoted) throw CardCsvException(CardCsvError.MALFORMED, rowLine)
    if (field.isNotEmpty() || fields.isNotEmpty() || closedQuote) endRow()
    return rows
}
