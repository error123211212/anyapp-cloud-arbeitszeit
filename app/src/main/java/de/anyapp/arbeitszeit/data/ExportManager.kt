package de.anyapp.arbeitszeit.data

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import de.anyapp.arbeitszeit.domain.WorkDayResult
import org.apache.poi.xssf.usermodel.XSSFWorkbook

object ExportManager {
    fun csv(context: Context, uri: Uri, rows: List<WorkDayResult>): Boolean =
        write(context, uri) { out ->
            out.bufferedWriter().use { writer ->
                writer.appendLine("Datum;Ist-Minuten;Soll-Minuten;Saldo-Minuten;Unvollstaendig;Doppelte Buchung")
                rows.forEach { r ->
                    writer.appendLine("${r.date};${r.workMinutes};${r.targetMinutes};${r.balanceMinutes};${r.incomplete};${r.duplicate}")
                }
            }
        }

    fun xlsx(context: Context, uri: Uri, rows: List<WorkDayResult>): Boolean =
        write(context, uri) { out ->
            XSSFWorkbook().use { workbook ->
                val sheet = workbook.createSheet("Arbeitszeit")
                val headers = listOf("Datum", "Ist-Minuten", "Soll-Minuten", "Saldo-Minuten", "Unvollständig", "Doppelte Buchung")
                val header = sheet.createRow(0)
                headers.forEachIndexed { index, value -> header.createCell(index).setCellValue(value) }
                rows.forEachIndexed { rowIndex, r ->
                    val row = sheet.createRow(rowIndex + 1)
                    row.createCell(0).setCellValue(r.date.toString())
                    row.createCell(1).setCellValue(r.workMinutes.toDouble())
                    row.createCell(2).setCellValue(r.targetMinutes.toDouble())
                    row.createCell(3).setCellValue(r.balanceMinutes.toDouble())
                    row.createCell(4).setCellValue(r.incomplete)
                    row.createCell(5).setCellValue(r.duplicate)
                }
                workbook.write(out)
            }
        }

    fun pdf(context: Context, uri: Uri, rows: List<WorkDayResult>): Boolean =
        write(context, uri) { out ->
            val document = PdfDocument()
            try {
                var rowNumber = 0
                while (rowNumber < rows.size) {
                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, rowNumber / 40 + 1).create()
                    val page = document.startPage(pageInfo)
                    val canvas = page.canvas
                    val paint = Paint().apply { textSize = 10f }
                    canvas.drawText("Arbeitszeitübersicht", 40f, 40f, paint.apply { textSize = 16f })
                    paint.textSize = 10f
                    var y = 70f
                    val end = minOf(rowNumber + 40, rows.size)
                    canvas.drawText("Datum;Ist;Soll;Saldo", 40f, y, paint)
                    y += 18f
                    for (index in rowNumber until end) {
                        val r = rows[index]
                        canvas.drawText("${r.date};${r.workMinutes};${r.targetMinutes};${r.balanceMinutes}", 40f, y, paint)
                        y += 16f
                    }
                    document.finishPage(page)
                    rowNumber = end
                }
                document.writeTo(out)
            } finally {
                document.close()
            }
        }

    private fun write(context: Context, uri: Uri, block: (java.io.OutputStream) -> Unit): Boolean =
        try {
            context.contentResolver.openOutputStream(uri)?.use(block)
            true
        } catch (_: Exception) {
            false
        }
}
