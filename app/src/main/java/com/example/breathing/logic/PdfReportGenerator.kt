package com.example.breathing.logic

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.breathing.data.SessionEntity
import java.text.DateFormat
import java.util.*

object PdfReportGenerator {
    fun generateHealthReport(context: Context, uri: Uri, sessions: List<SessionEntity>) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Header Background
        paint.color = Color.parseColor("#0F172A") // OxyDeepSlate
        canvas.drawRect(0f, 0f, 595f, 100f, paint)

        // Title
        paint.color = Color.WHITE
        paint.textSize = 28f
        paint.isFakeBoldText = true
        canvas.drawText("OXYBEAT HEALTH REPORT", 50f, 60f, paint)

        paint.textSize = 10f
        paint.isFakeBoldText = false
        val dateStr = DateFormat.getDateInstance(DateFormat.LONG).format(Date())
        canvas.drawText("GENERATED ON $dateStr", 50f, 85f, paint)

        // Section: Summary
        paint.color = Color.BLACK
        paint.textSize = 14f
        paint.isFakeBoldText = true
        canvas.drawText("BIOMETRIC SUMMARY", 50f, 140f, paint)
        
        paint.textSize = 11f
        paint.isFakeBoldText = false
        val totalMins = sessions.sumOf { it.totalElapsed } / 60
        val avgOxy = sessions.mapNotNull { it.oxyScore }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
        val avgVagal = sessions.mapNotNull { it.vagalTone }.average().takeIf { !it.isNaN() }?.toFloat() ?: 0f
        
        canvas.drawText("• Total Practice Time: $totalMins minutes", 60f, 170f, paint)
        canvas.drawText("• Average Resilience (OxyScore): $avgOxy", 60f, 190f, paint)
        canvas.drawText("• Average Vagal Tone Index: %.2f".format(avgVagal), 60f, 210f, paint)

        // Section: History Table
        paint.textSize = 14f
        paint.isFakeBoldText = true
        canvas.drawText("SESSION LOGS (LATEST 25)", 50f, 260f, paint)

        // Table Header
        paint.textSize = 10f
        paint.color = Color.DKGRAY
        canvas.drawText("DATE & TIME", 50f, 290f, paint)
        canvas.drawText("SCORE", 250f, 290f, paint)
        canvas.drawText("DURATION", 350f, 290f, paint)
        canvas.drawText("PATTERN", 450f, 290f, paint)
        
        canvas.drawLine(50f, 295f, 545f, 295f, paint)

        // Rows
        paint.color = Color.BLACK
        var y = 315f
        sessions.take(25).forEach { s ->
            if (y > 800) return@forEach
            val sDate = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(s.timestamp))
            canvas.drawText(sDate, 50f, y, paint)
            canvas.drawText("${s.oxyScore ?: "--"}", 250f, y, paint)
            canvas.drawText("${s.totalElapsed}s", 350f, y, paint)
            val pattern = "${s.inhale.toInt()}-${s.holdIn.toInt()}-${s.exhale.toInt()}-${s.holdOut.toInt()}"
            canvas.drawText(pattern, 450f, y, paint)
            y += 20f
        }

        // Footer
        paint.color = Color.GRAY
        paint.textSize = 8f
        canvas.drawText("OxyBeat is a wellness tool and not a medical device. Consult a physician for health concerns.", 50f, 820f, paint)

        document.finishPage(page)

        try {
            context.contentResolver.openOutputStream(uri)?.use { 
                document.writeTo(it)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            document.close()
        }
    }
}
