package com.example.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.local.MusicBookEntity
import com.example.data.local.PracticalSubmissionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AcademyPdfEngine {

    suspend fun exportMusicBookPdf(context: Context, book: MusicBookEntity): File =
        withContext(Dispatchers.IO) {
            val isA5 = book.pageSize.equals("A5", ignoreCase = true)
            val width = if (isA5) 420 else 595
            val height = if (isA5) 595 else 842

            val pdf = PdfDocument()
            val titlePaint = Paint().apply {
                color = Color.rgb(10, 22, 44)
                textSize = if (isA5) 18f else 24f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val accentPaint = Paint().apply {
                color = Color.rgb(197, 155, 39)
                strokeWidth = 3f
                style = Paint.Style.STROKE
            }
            val headingPaint = Paint().apply {
                color = Color.rgb(20, 38, 74)
                textSize = if (isA5) 13f else 16f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(28, 30, 38)
                textSize = if (isA5) 10f else 12f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val monoPaint = Paint().apply {
                color = Color.rgb(18, 45, 85)
                textSize = if (isA5) 9f else 11f
                typeface = Typeface.MONOSPACE
            }

            // Page 1: Cover & Table of Contents
            val p1 = pdf.startPage(PdfDocument.PageInfo.Builder(width, height, 1).create())
            val c1 = p1.canvas
            c1.drawColor(Color.rgb(251, 248, 241))
            c1.drawRect(24f, 24f, width - 24f, height - 24f, accentPaint)

            val margin = 44f
            var y = 80f
            c1.drawText("INTERNATIONAL MUSIC ACADEMY PRESS", margin, y, headingPaint)
            y += 38f
            y = drawWrappedText(c1, book.title, margin, y, width - margin * 2, titlePaint, 28f)
            y += 14f
            c1.drawText("Author: ${book.author}", margin, y, bodyPaint)
            y += 18f
            c1.drawText("Format: ${book.pageSize}  |  Category: ${book.category}  |  Language: ${book.language}", margin, y, bodyPaint)
            y += 28f
            c1.drawLine(margin, y, width - margin, y, accentPaint)
            y += 28f
            c1.drawText("TABLE OF CONTENTS", margin, y, headingPaint)
            y += 22f
            drawWrappedText(c1, book.tableOfContents, margin, y, width - margin * 2, bodyPaint, 18f)
            pdf.finishPage(p1)

            // Page 2: Chapters & Musical Notation
            val p2 = pdf.startPage(PdfDocument.PageInfo.Builder(width, height, 2).create())
            val c2 = p2.canvas
            c2.drawColor(Color.WHITE)
            c2.drawRect(20f, 20f, width - 20f, height - 20f, accentPaint)
            var y2 = 56f
            c2.drawText("LESSONS & CHAPTERS", margin, y2, headingPaint)
            y2 += 24f
            y2 = drawWrappedText(c2, book.chaptersContent, margin, y2, width - margin * 2, bodyPaint, 17f)
            y2 += 22f
            c2.drawText("MUSICAL NOTATION & SCALES", margin, y2, headingPaint)
            y2 += 20f
            drawWrappedText(c2, book.notationSnippet, margin, y2, width - margin * 2, monoPaint, 16f)
            pdf.finishPage(p2)

            // Page 3: Exercises, Q&A & Model Examination Papers
            val p3 = pdf.startPage(PdfDocument.PageInfo.Builder(width, height, 3).create())
            val c3 = p3.canvas
            c3.drawColor(Color.WHITE)
            c3.drawRect(20f, 20f, width - 20f, height - 20f, accentPaint)
            var y3 = 56f
            c3.drawText("PRACTICE WORKSHEETS & EXERCISES", margin, y3, headingPaint)
            y3 += 22f
            y3 = drawWrappedText(c3, book.exercisesAndTheory, margin, y3, width - margin * 2, bodyPaint, 17f)
            y3 += 24f
            c3.drawText("MODEL EXAMINATION PAPERS & Q&A", margin, y3, headingPaint)
            y3 += 22f
            drawWrappedText(c3, book.qaAndModelPapers, margin, y3, width - margin * 2, bodyPaint, 17f)
            pdf.finishPage(p3)

            val dir = File(context.filesDir, "pdfs").apply { mkdirs() }
            val safeName = book.title.replace(Regex("[^A-Za-z0-9]+"), "_").take(32)
            val outFile = File(dir, "Book_${safeName}_${book.pageSize}.pdf")
            FileOutputStream(outFile).use { pdf.writeTo(it) }
            pdf.close()
            outFile
        }

    suspend fun exportAcademyCertificatePdf(
        context: Context,
        submission: PracticalSubmissionEntity
    ): File = withContext(Dispatchers.IO) {
        val width = 842 // A4 Landscape
        val height = 595
        val pdf = PdfDocument()
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(width, height, 1).create())
        val canvas = page.canvas

        canvas.drawColor(Color.rgb(251, 248, 241))
        val borderPaint = Paint().apply {
            color = Color.rgb(197, 155, 39)
            strokeWidth = 6f
            style = Paint.Style.STROKE
        }
        canvas.drawRect(28f, 28f, width - 28f, height - 28f, borderPaint)

        val navyBorder = Paint().apply {
            color = Color.rgb(10, 22, 44)
            strokeWidth = 2f
            style = Paint.Style.STROKE
        }
        canvas.drawRect(40f, 40f, width - 40f, height - 40f, navyBorder)

        val headerPaint = Paint().apply {
            color = Color.rgb(10, 22, 44)
            textSize = 28f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subPaint = Paint().apply {
            color = Color.rgb(197, 155, 39)
            textSize = 15f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(28, 30, 38)
            textSize = 15f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val namePaint = Paint().apply {
            color = Color.rgb(10, 22, 44)
            textSize = 32f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        }

        val cx = width / 2f
        canvas.drawText("INTERNATIONAL MUSIC ACADEMY", cx, 110f, headerPaint)
        canvas.drawText("OFFICIAL ACADEMY EXAMINATION CERTIFICATE", cx, 142f, subPaint)
        canvas.drawText("This is to certify that", cx, 195f, bodyPaint)
        canvas.drawText(submission.studentName, cx, 245f, namePaint)

        val finalScore = submission.examinerFinalScore ?: 0
        val gradeBand = when {
            finalScore >= 88 -> "Distinction"
            finalScore >= 75 -> "Merit"
            else -> "Pass"
        }

        canvas.drawText(
            "has successfully completed the Academy Grade ${submission.grade} Practical Assessment",
            cx, 295f, bodyPaint
        )
        canvas.drawText(
            "Syllabus Pathway: ${submission.boardName}  |  Piece: ${submission.pieceTitle}",
            cx, 325f, bodyPaint
        )
        canvas.drawText(
            "Examiner Approved Final Result: $finalScore / 100 ($gradeBand)",
            cx, 365f, subPaint
        )
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
        canvas.drawText(
            "Certificate ID: ${submission.certificateCode.ifBlank { "IMA-${submission.id}-2026" }}   |   Issued: $dateStr",
            cx, 440f, bodyPaint
        )
        canvas.drawText(
            "Examiner Remarks: ${submission.examinerComments.take(80)}",
            cx, 480f, bodyPaint
        )

        pdf.finishPage(page)

        val dir = File(context.filesDir, "pdfs").apply { mkdirs() }
        val outFile = File(dir, "Certificate_Grade${submission.grade}_${submission.id}.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        outFile
    }

    fun printPdfFile(context: Context, pdfFile: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    private fun drawWrappedText(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        var y = startY
        for (paragraph in text.split("\n")) {
            val words = paragraph.split(" ")
            var line = ""
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                    canvas.drawText(line, x, y, paint)
                    y += lineHeight
                    line = word
                } else {
                    line = candidate
                }
            }
            if (line.isNotEmpty()) {
                canvas.drawText(line, x, y, paint)
                y += lineHeight
            }
        }
        return y
    }
}
