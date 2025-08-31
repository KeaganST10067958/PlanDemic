package com.keagan.plandemic.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Environment
import android.widget.Toast
import android.graphics.pdf.PdfDocument
import com.keagan.plandemic.data.local.TaskEntity
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.*

object ExportUtils {

    /* ---------------- CSV ---------------- */

    fun exportToCsv(context: Context, tasks: List<TaskEntity>) {
        try {
            val file = File(downloadsDir(), "plandemic_tasks.csv")
            OutputStreamWriter(FileOutputStream(file), Charsets.UTF_8).use { writer ->
                writer.write("Title,Subject,Due Date,Priority\n")
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                tasks.forEach {
                    val due = it.dueDate?.let { d -> sdf.format(Date(d)) } ?: "-"
                    val pri = when (it.priority) { 2 -> "High"; 1 -> "Medium"; else -> "Low" }
                    val subj = it.subject?.takeIf { s -> s.isNotBlank() } ?: "-"
                    writer.write("${csvEscape(it.title)},${csvEscape(subj)},$due,$pri\n")
                }
            }
            Toast.makeText(context, "Exported CSV to ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "CSV export failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun csvEscape(s: String): String {
        val needsQuotes = s.contains(',') || s.contains('"') || s.contains('\n')
        val escaped = s.replace("\"", "\"\"")
        return if (needsQuotes) "\"$escaped\"" else escaped
    }

    /* ---------------- PDF ---------------- */

    fun exportToPdf(context: Context, tasks: List<TaskEntity>) {
        try {
            val file = File(downloadsDir(), "plandemic_tasks.pdf")

            val pageWidth = 595  // ~A4 at 72dpi
            val pageHeight = 842
            val margin = 32f

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
                textSize = 18f
                color = Color.BLACK
            }
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
                textSize = 12f
                color = Color.BLACK
            }
            val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 12f
                color = Color.BLACK
            }
            val linePaint = Paint().apply {
                color = Color.LTGRAY
                strokeWidth = 1f
            }

            val pdf = PdfDocument()
            var pageNumber = 1
            var y = 0f

            // column widths
            val contentWidth = pageWidth - 2 * margin
            val colTitle = 0.40f * contentWidth
            val colSubject = 0.20f * contentWidth
            val colDue = 0.22f * contentWidth
            val colPri = 0.18f * contentWidth

            fun startNewPage(): PdfDocument.Page {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                val page = pdf.startPage(pageInfo)
                val canvas = page.canvas
                y = margin

                // Title
                canvas.drawText("PlanDemic — Tasks Report", margin, y + 6f, titlePaint)
                y += 24f

                // Headers
                var x = margin
                canvas.drawText("Title", x, y, headerPaint); x += colTitle
                canvas.drawText("Subject", x, y, headerPaint); x += colSubject
                canvas.drawText("Due Date", x, y, headerPaint); x += colDue
                canvas.drawText("Priority", x, y, headerPaint)
                y += 8f
                canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
                y += 14f

                return page
            }

            var currentPage = startNewPage()
            var canvas = currentPage.canvas

            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

            fun drawRow(t: TaskEntity) {
                var x = margin

                val titleLines = breakText(t.title, cellPaint, colTitle)
                val subj = t.subject?.takeIf { it.isNotBlank() } ?: "-"
                val due = t.dueDate?.let { d -> sdf.format(Date(d)) } ?: "-"
                val pri = when (t.priority) { 2 -> "High"; 1 -> "Medium"; else -> "Low" }

                val rows = maxOf(titleLines.size, 1)
                val rowHeight = (rows * (cellPaint.textSize + 4f)) + 6f

                // page break
                if (y + rowHeight + margin > pageHeight) {
                    pdf.finishPage(currentPage)
                    pageNumber++
                    currentPage = startNewPage()
                    canvas = currentPage.canvas
                }

                // title (wrap)
                var yy = y + cellPaint.textSize
                titleLines.forEach { line ->
                    canvas.drawText(line, x, yy, cellPaint)
                    yy += (cellPaint.textSize + 4f)
                }
                x += colTitle

                // other cells
                canvas.drawText(subj, x, y + cellPaint.textSize, cellPaint); x += colSubject
                canvas.drawText(due, x, y + cellPaint.textSize, cellPaint); x += colDue
                canvas.drawText(pri, x, y + cellPaint.textSize, cellPaint)

                y += rowHeight
                canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
                y += 6f
            }

            if (tasks.isEmpty()) {
                canvas.drawText("No tasks yet.", margin, y + cellPaint.textSize, cellPaint)
            } else {
                tasks.forEach { drawRow(it) }
            }

            pdf.finishPage(currentPage)
            FileOutputStream(file).use { out -> pdf.writeTo(out) }
            pdf.close()

            Toast.makeText(context, "Exported PDF to ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "PDF export failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    /* ---------------- helpers ---------------- */

    private fun downloadsDir(): File {
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun breakText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (paint.measureText(text) <= maxWidth) return listOf(text)
        val words = text.split(' ')
        val lines = mutableListOf<String>()
        var line = StringBuilder()
        for (w in words) {
            val candidate = if (line.isEmpty()) w else "${line} $w"
            if (paint.measureText(candidate) <= maxWidth) {
                line.clear(); line.append(candidate)
            } else {
                if (line.isNotEmpty()) lines.add(line.toString())
                line = StringBuilder(w)
            }
        }
        if (line.isNotEmpty()) lines.add(line.toString())
        return lines
    }
}
