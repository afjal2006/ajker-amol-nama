package com.ajkeramolnama.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.ajkeramolnama.app.data.local.DailyAmalEntity
import java.io.File
import java.io.FileOutputStream

object PdfReportExporter {

    fun exportAndShareReport(
        context: Context,
        title: String,
        subtitle: String,
        records: List<DailyAmalEntity>,
        fileName: String
    ): Result<File> {
        return runCatching {
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val pdfFile = File(dir, fileName)

            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            var page = doc.startPage(pageInfo)
            var canvas = page.canvas

            val headerPaint = Paint().apply {
                color = Color.rgb(11, 79, 58)
                style = Paint.Style.FILL
            }
            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 20f
                isFakeBoldText = true
                isAntiAlias = true
            }
            val subPaint = Paint().apply {
                color = Color.rgb(209, 250, 229)
                textSize = 12f
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(15, 41, 32)
                textSize = 12f
                isAntiAlias = true
            }
            val boldBodyPaint = Paint().apply {
                color = Color.rgb(11, 79, 58)
                textSize = 13f
                isFakeBoldText = true
                isAntiAlias = true
            }
            val dividerPaint = Paint().apply {
                color = Color.rgb(207, 230, 220)
                strokeWidth = 1f
            }

            // Header Banner
            canvas.drawRect(0f, 0f, 595f, 95f, headerPaint)
            canvas.drawText(title, 36f, 45f, titlePaint)
            canvas.drawText(subtitle, 36f, 70f, subPaint)

            var y = 130f
            val totalPrayers = records.sumOf { it.completedFardCount }
            val maxPrayers = (records.size * 5).coerceAtLeast(1)
            val totalQuranPages = records.sumOf { it.quranPages }
            val totalTasbih = records.sumOf { it.tasbihCount }

            canvas.drawText("Summary (${records.size} days)", 36f, y, boldBodyPaint)
            y += 22f
            canvas.drawText(
                "Fard Prayers: $totalPrayers / $maxPrayers (${(totalPrayers * 100) / maxPrayers}%)",
                36f,
                y,
                bodyPaint
            )
            y += 18f
            canvas.drawText("Quran Pages Read: $totalQuranPages  |  Total Tasbih: $totalTasbih", 36f, y, bodyPaint)
            y += 18f
            canvas.drawLine(36f, y, 559f, y, dividerPaint)
            y += 24f

            canvas.drawText("Date", 36f, y, boldBodyPaint)
            canvas.drawText("Prayers", 150f, y, boldBodyPaint)
            canvas.drawText("Tahajjud", 230f, y, boldBodyPaint)
            canvas.drawText("Quran", 320f, y, boldBodyPaint)
            canvas.drawText("Tasbih", 390f, y, boldBodyPaint)
            canvas.drawText("Dhikr/Deeds", 460f, y, boldBodyPaint)
            y += 12f
            canvas.drawLine(36f, y, 559f, y, dividerPaint)
            y += 20f

            for (row in records) {
                if (y > 790f) {
                    doc.finishPage(page)
                    page = doc.startPage(pageInfo)
                    canvas = page.canvas
                    y = 50f
                }
                canvas.drawText(row.dateKey, 36f, y, bodyPaint)
                canvas.drawText("${row.completedFardCount}/5 (${row.prayerPercentage}%)", 150f, y, bodyPaint)
                canvas.drawText(if (row.tahajjud) "Yes" else "No", 230f, y, bodyPaint)
                canvas.drawText("${row.quranPages} p", 320f, y, bodyPaint)
                canvas.drawText("${row.tasbihCount}", 390f, y, bodyPaint)
                val deedsCount = listOf(
                    row.morningEveningDhikr,
                    row.charityOrKindness,
                    row.parentsRespect,
                    row.istighfar100,
                    row.durood100,
                    row.fasting
                ).count { it }
                canvas.drawText("$deedsCount/6", 460f, y, bodyPaint)
                y += 20f
            }

            doc.finishPage(page)
            FileOutputStream(pdfFile).use { out ->
                doc.writeTo(out)
            }
            doc.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share Amal PDF Report").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)

            pdfFile
        }
    }
}
