package com.example.breathing.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuests(quests: List<QuestEntity>)

    @Query("SELECT * FROM quests")
    fun getAllQuests(): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests WHERE category = :category")
    fun getQuestsByCategory(category: String): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests WHERE id = :id")
    suspend fun getQuestById(id: Long): QuestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateProgress(progress: QuestProgressEntity)

    @Query("SELECT * FROM quest_progress")
    fun getAllProgress(): Flow<List<QuestProgressEntity>>

    @Query("SELECT * FROM quest_progress WHERE questId = :questId")
    suspend fun getProgressForQuest(questId: Long): QuestProgressEntity?

    @Query("SELECT * FROM streak_record WHERE id = 1")
    fun getStreakRecord(): Flow<StreakRecordEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateStreakRecord(record: StreakRecordEntity)
    
    @Transaction
    @Query("SELECT * FROM quests")
    fun getQuestsWithProgress(): Flow<List<QuestWithProgress>>
}

data class QuestWithProgress(
    @Embedded val quest: QuestEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "questId"
    )
    val progress: QuestProgressEntity?
)
