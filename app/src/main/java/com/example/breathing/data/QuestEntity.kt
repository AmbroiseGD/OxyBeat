package com.example.breathing.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String, // BEGINNER, MASTERY, BIOMETRIC
    val goalType: String, // CONSISTENCY, OXYSCORE, VOLUME
    val targetValue: Float,
    val iconName: String
)

@Entity(
    tableName = "quest_progress",
    foreignKeys = [
        ForeignKey(
            entity = QuestEntity::class,
            parentColumns = ["id"],
            childColumns = ["questId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class QuestProgressEntity(
    @PrimaryKey val questId: Long,
    val currentValue: Float,
    val isCompleted: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "streak_record")
data class StreakRecordEntity(
    @PrimaryKey val id: Int = 1,
    val currentStreak: Int = 0,
    val lastPracticeDate: String = "", // yyyy-MM-dd
    val freezesAvailable: Int = 0,
    val lastFreezeDate: String = ""
)
