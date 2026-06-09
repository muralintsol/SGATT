package com.sga.timetable.ui.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.sga.timetable.domain.model.Section
import com.sga.timetable.domain.model.TimeSlot
import com.sga.timetable.domain.model.TimetableCell
import com.sga.timetable.domain.model.WeekDays
import java.io.File
import java.io.FileOutputStream

object TimetableExporter {

    fun shareTimetable(
        context: Context,
        section: Section,
        cells: List<TimetableCell>,
        timeSlots: List<TimeSlot>,
        days: List<Int>
    ) {
        val bitmap = renderTimetableBitmap(section, cells, timeSlots, days)
        val cacheDir = File(context.cacheDir, "shared").apply { mkdirs() }
        val imageFile = File(cacheDir, "timetable_${section.code}.png")
        FileOutputStream(imageFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        val pdfFile = File(cacheDir, "timetable_${section.code}.pdf")
        createPdf(section, cells, timeSlots, days, pdfFile)

        val pdfUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val imageUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )

        val pdfIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, pdfUri)
            putExtra(Intent.EXTRA_SUBJECT, "SGA Timetable — ${section.code}")
            putExtra(Intent.EXTRA_TEXT, "Shri Gurukula Academy — ${section.code} (${section.streamFocus})")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val imageIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            putExtra(Intent.EXTRA_SUBJECT, "SGA Timetable — ${section.code}")
            putExtra(Intent.EXTRA_TEXT, "Shri Gurukula Academy — ${section.code} (${section.streamFocus})")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(pdfIntent, "Share timetable").apply {
            putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(imageIntent))
        }
        context.startActivity(chooser)
    }

    private fun renderTimetableBitmap(
        section: Section,
        cells: List<TimetableCell>,
        timeSlots: List<TimeSlot>,
        days: List<Int>
    ): Bitmap {
        val teachingSlots = timeSlots.filter { it.isTeaching }
        val cellW = 140
        val cellH = 80
        val timeW = 100
        val headerH = 100
        val width = timeW + days.size * cellW + 40
        val height = headerH + teachingSlots.size * cellH + 40

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = Color.parseColor("#1B5E20")
        }
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 14f }
        val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 11f }

        canvas.drawText("Shri Gurukula Academy", 20f, 35f, titlePaint)
        canvas.drawText("${section.code} — ${section.streamFocus} | 8:30 AM – 5:30 PM", 20f, 65f, textPaint)

        var y = headerH.toFloat()
        days.forEachIndexed { index, day ->
            val x = timeW + index * cellW + 20f
            canvas.drawText(WeekDays.labels[day - 1], x + 20f, y - 10f, headerPaint)
        }

        teachingSlots.forEach { slot ->
            y += cellH
            canvas.drawText(slot.label, 20f, y - cellH / 2f, smallPaint)
            canvas.drawText(slot.startTime, 20f, y - cellH / 2f + 16f, smallPaint)

            days.forEachIndexed { index, day ->
                val cell = cells.find { it.dayOfWeek == day && it.timeSlot.id == slot.id }
                val x = (timeW + index * cellW + 20).toFloat()
                val rectPaint = Paint().apply {
                    color = cell?.subject?.colorArgb?.toInt()?.let { it or (0x40 shl 24) } ?: Color.LTGRAY
                    style = Paint.Style.FILL
                }
                canvas.drawRect(x, y - cellH + 4, x + cellW - 4, y - 4, rectPaint)
                cell?.subject?.let { canvas.drawText(it.code, x + 8, y - cellH / 2f, textPaint) }
                cell?.teacher?.let { canvas.drawText(it.code, x + 8, y - cellH / 2f + 18f, smallPaint) }
                cell?.entry?.blockType?.takeIf { it.name != "REGULAR" }?.let {
                    canvas.drawText(it.label, x + 8, y - 12f, smallPaint)
                }
            }
        }
        return bitmap
    }

    private fun createPdf(
        section: Section,
        cells: List<TimetableCell>,
        timeSlots: List<TimeSlot>,
        days: List<Int>,
        outputFile: File
    ) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(842, 595, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val bitmap = renderTimetableBitmap(section, cells, timeSlots, days)
        val scale = minOf(800f / bitmap.width, 500f / bitmap.height)
        val matrix = android.graphics.Matrix().apply { setScale(scale, scale) }
        canvas.drawBitmap(bitmap, matrix, null)

        document.finishPage(page)
        FileOutputStream(outputFile).use { document.writeTo(it) }
        document.close()
        bitmap.recycle()
    }
}
