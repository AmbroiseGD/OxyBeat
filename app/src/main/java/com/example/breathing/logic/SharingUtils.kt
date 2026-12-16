package com.example.breathing.logic

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.core.content.FileProvider
import com.example.breathing.data.SessionEntity
import java.io.File
import java.io.FileOutputStream
import java.text.DateFormat
import java.util.Date
import java.util.Locale

import android.graphics.BitmapFactory
import com.example.breathing.R
import com.example.breathing.data.SessionDao

object SharingUtils {
    /**
     * Generates a branded results card as a Bitmap.
     */
    fun generateResultsCard(context: Context, session: SessionEntity): Bitmap {
        val width = 1080
        val height = 1920
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // Background: Deep Slate (0x0F172A)
        canvas.drawColor(android.graphics.Color.parseColor("#0F172A"))
        
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        
        // Actual Logo
        val logo = BitmapFactory.decodeResource(context.resources, R.drawable.logo_clean)
        if (logo != null) {
            val logoSize = 400
            val scaledLogo = Bitmap.createScaledBitmap(logo, logoSize, logoSize, true)
            canvas.drawBitmap(scaledLogo, (width - logoSize) / 2f, 200f, paint)
        } else {
            // Logo Placeholder (Pulse Ring) if resource fails
            paint.color = android.graphics.Color.parseColor("#38BDF8")
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 20f
            canvas.drawCircle(width / 2f, 400f, 200f, paint)
        }
        
        // Rank (Social Identity)
        paint.style = Paint.Style.FILL
        paint.color = android.graphics.Color.parseColor("#38BDF8")
        paint.textSize = 30f
        paint.textAlign = Paint.Align.CENTER
        // We'd need the full list to calculate rank here, or just a simple label
        canvas.drawText("RESILIENCE LEVEL UNLOCKED", width / 2f, 680f, paint)

        // Title
        paint.color = Color.WHITE
        paint.textSize = 80f
        canvas.drawText("OXYBEAT", width / 2f, 750f, paint)
        
        paint.textSize = 40f
        paint.color = android.graphics.Color.parseColor("#38BDF8")
        canvas.drawText("THE RESONANT PULSE", width / 2f, 820f, paint)
        
        // Session Stats
        paint.color = Color.WHITE
        paint.textSize = 120f
        val date = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(Date(session.timestamp))
        canvas.drawText(date, width / 2f, 1050f, paint)
        
        paint.textSize = 60f
        paint.color = android.graphics.Color.parseColor("#34D399")
        val scoreText = if (session.oxyScore != null) "OXY SCORE: ${session.oxyScore}/100" else "SESSION LOGGED"
        canvas.drawText(scoreText, width / 2f, 1150f, paint)
        
        // HR Drop
        paint.color = android.graphics.Color.parseColor("#38BDF8")
        val hrDrop = if (session.hrDropDelta != null) "-${session.hrDropDelta} BPM" else "--"
        canvas.drawText("HR DROP: $hrDrop", width / 2f, 1300f, paint)
        
        // Pattern
        paint.color = android.graphics.Color.argb(128, 255, 255, 255)
        paint.textSize = 40f
        val pattern = "${session.inhale}-${session.holdIn}-${session.exhale}-${session.holdOut}"
        canvas.drawText("PATTERN: $pattern", width / 2f, 1450f, paint)
        
        // Music Credits
        session.musicCredits?.let {
            paint.textSize = 30f
            paint.color = android.graphics.Color.parseColor("#38BDF8").let { c ->
                android.graphics.Color.argb(180, android.graphics.Color.red(c), android.graphics.Color.green(c), android.graphics.Color.blue(c))
            }
            canvas.drawText(it.uppercase(), width / 2f, 1550f, paint)
        }
        
        // Footer
        paint.color = Color.WHITE
        paint.textSize = 30f
        canvas.drawText("BREATHE. SYNC. THRIVE.", width / 2f, 1800f, paint)
        
        return bitmap
    }

    fun shareSession(context: Context, session: SessionEntity) {
        try {
            val bitmap = generateResultsCard(context, session)
            val cachePath = File(context.cacheDir, "images")
            cachePath.mkdirs()
            val file = File(cachePath, "oxybeat_session.png")
            val stream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()

            val contentUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

            if (contentUri != null) {
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    setDataAndType(contentUri, context.contentResolver.getType(contentUri))
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    type = "image/png"
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share OxyBeat Session"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
