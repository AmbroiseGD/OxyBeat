package com.example.breathing.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weekly_reports")
data class WeeklyReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weekNumber: Int,
    val year: Int,
    val totalMinutes: Int,
    val minutesChange: Float,
    val avgOxyScore: Int,
    val oxyScoreChange: Float,
    val avgVagalTone: Float,
    val vagalChange: Float,
    val sessionCount: Int,
    val topPattern: String,
    val generatedTimestamp: Long = System.currentTimeMillis()
)
