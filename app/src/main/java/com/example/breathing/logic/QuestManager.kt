package com.example.breathing.logic

import android.content.Context
import com.example.breathing.data.*
import com.example.breathing.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class QuestManager(
    private val context: Context,
    private val questDao: QuestDao, 
    private val sessionDao: SessionDao
) {

    private val _completionEvents = MutableSharedFlow<QuestEntity>(extraBufferCapacity = 1)
    val completionEvents = _completionEvents.asSharedFlow()

    private val scope = CoroutineScope(Dispatchers.IO)

    fun initializeQuests() {
        scope.launch {
            val existing = questDao.getAllQuests().firstOrNull()
            if (existing.isNullOrEmpty()) {
                val initialQuests = listOf(
                    QuestEntity(
                        title = "The First Breath",
                        description = "Complete your first ever breathing session.",
                        category = "BEGINNER",
                        goalType = "CONSISTENCY",
                        targetValue = 1f,
                        iconName = "logo_clean"
                    ),
                    QuestEntity(
                        title = "Consistent Start",
                        description = "Maintain a 3-day breathing streak.",
                        category = "BEGINNER",
                        goalType = "STREAK",
                        targetValue = 3f,
                        iconName = "logo_clean"
                    ),
                    QuestEntity(
                        title = "Volume Master",
                        description = "Practice for a total of 100 minutes.",
                        category = "MASTERY",
                        goalType = "VOLUME",
                        targetValue = 100f,
                        iconName = "logo_clean"
                    ),
                    QuestEntity(
                        title = "Biometric Peak",
                        description = "Achieve an OxyScore of 90 or higher.",
                        category = "BIOMETRIC",
                        goalType = "OXYSCORE",
                        targetValue = 90f,
                        iconName = "logo_clean"
                    )
                )
                questDao.insertQuests(initialQuests)
            }
        }
    }

    fun onSessionCompleted(session: SessionEntity) {
        scope.launch {
            updateStreak()
            evaluateQuests(session)
        }
    }

    private suspend fun updateStreak() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = sdf.format(Date())
        val record = questDao.getStreakRecord().firstOrNull() ?: StreakRecordEntity()

        if (record.lastPracticeDate == today) return 

        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = sdf.format(cal.time)
        
        val newStreak = when {
            record.lastPracticeDate == yesterday -> record.currentStreak + 1
            record.lastFreezeDate == yesterday -> record.currentStreak + 1
            else -> 1
        }

        // Give a free freeze to Pro users if they have none
        var freezes = record.freezesAvailable
        if (freezes == 0) freezes = 1 

        questDao.updateStreakRecord(record.copy(
            currentStreak = newStreak,
            lastPracticeDate = today,
            freezesAvailable = freezes
        ))
    }

    private suspend fun evaluateQuests(session: SessionEntity) {
        val allQuests = questDao.getQuestsWithProgress().firstOrNull() ?: return
        
        allQuests.forEach { item ->
            if (item.progress?.isCompleted == true) return@forEach

            val quest = item.quest
            val currentProgress = item.progress ?: QuestProgressEntity(questId = quest.id, currentValue = 0f)
            
            var newValue = currentProgress.currentValue
            var isCompleted = false

            when (quest.goalType) {
                "CONSISTENCY" -> {
                    newValue += 1
                }
                "VOLUME" -> {
                    newValue += session.totalElapsed / 60f
                }
                "OXYSCORE" -> {
                    val score = session.oxyScore ?: session.grade ?: 0
                    if (score.toFloat() >= quest.targetValue) {
                        newValue = score.toFloat()
                        isCompleted = true
                    }
                }
                "STREAK" -> {
                    val streak = questDao.getStreakRecord().firstOrNull()?.currentStreak ?: 0
                    newValue = streak.toFloat()
                }
            }

            if (newValue >= quest.targetValue) {
                isCompleted = true
                _completionEvents.tryEmit(quest)
                NotificationHelper.showQuestCompletion(context, quest.title)
            }

            questDao.updateProgress(currentProgress.copy(
                currentValue = newValue,
                isCompleted = isCompleted,
                lastUpdated = System.currentTimeMillis()
            ))
        }
    }
}
