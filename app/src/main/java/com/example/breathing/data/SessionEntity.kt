package com.example.breathing.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "breathing_sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val sessionName: String? = null,
    val inhale: Float,
    val holdIn: Float,
    val exhale: Float,
    val holdOut: Float,
    val totalElapsed: Int,
    val isPanic: Boolean,
    val grade: Int? = null,
    val hrDropDelta: Int? = null,
    val pacingMatch: Int? = null,
    val hrvRmssd: Float? = null,
    val oxyScore: Int? = null,
    val vagalTone: Float? = null,
    val musicCredits: String? = null,
    val apneaContractions: Int? = null,
    val restingHeartRate: Int? = null
)
