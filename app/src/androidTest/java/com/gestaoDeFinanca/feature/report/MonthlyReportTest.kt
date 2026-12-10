package com.gestaoDeFinanca.feature.report

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.gestaoDeFinanca.core.finance.EntrySchedule
import com.gestaoDeFinanca.core.finance.EntryType
import com.gestaoDeFinanca.core.finance.FinanceEntry
import com.gestaoDeFinanca.core.format.AppLanguage
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MonthlyReportTest {
    @Test
    fun emptyMonthCreatesReadableSinglePage() {
        withReport(emptyList()) { pageCount -> assertEquals(1, pageCount) }
    }

    @Test
    fun longReportCreatesReadableMultiplePages() {
        val entries = (1..100).map {
            FinanceEntry(it.toLong(), EntryType.EXPENSE, 100, "Despesa $it", 24_000, EntrySchedule.REPEATING)
        }
        withReport(entries) { pageCount -> assertTrue(pageCount > 1) }
    }

    private fun withReport(entries: List<FinanceEntry>, check: (Int) -> Unit) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File.createTempFile("monthly-report-", ".pdf", context.cacheDir)
        try {
            file.outputStream().use { writeMonthlyReport(it, entries, 24_000, AppLanguage.PORTUGUESE) }
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    check(renderer.pageCount)
                    renderer.openPage(renderer.pageCount - 1).use { page ->
                        assertTrue(page.width > 0 && page.height > 0)
                    }
                }
            }
        } finally {
            file.delete()
        }
    }
}
