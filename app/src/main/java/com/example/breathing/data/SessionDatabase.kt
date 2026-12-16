package com.example.breathing.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Query("SELECT * FROM breathing_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM breathing_sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): SessionEntity?

    @Query("SELECT COUNT(*) FROM breathing_sessions WHERE timestamp >= :oneWeekAgo")
    fun getSessionCountLastWeek(oneWeekAgo: Long): Flow<Int>

    @Query("SELECT * FROM breathing_sessions WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getSessionsInRange(startTime: Long, endTime: Long): List<SessionEntity>

    @Query("UPDATE breathing_sessions SET hrvRmssd = :hrv, oxyScore = :score, vagalTone = :vagal WHERE id = :id")
    suspend fun updateOxyData(id: Long, hrv: Float?, score: Int?, vagal: Float?)
}

@Dao
interface ReminderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: ReminderEntity)

    @Update
    suspend fun update(reminder: ReminderEntity)

    @Delete
    suspend fun delete(reminder: ReminderEntity)

    @Query("SELECT * FROM reminders")
    fun getAllReminders(): Flow<List<ReminderEntity>>
    
    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminderById(id: Long): ReminderEntity?
}

@Database(
    entities = [
        SessionEntity::class, 
        ReminderEntity::class, 
        PresetEntity::class,
        QuestEntity::class,
        QuestProgressEntity::class,
        StreakRecordEntity::class,
        WeeklyReportEntity::class
    ], 
    version = 14, 
    exportSchema = false
)
@TypeConverters(DaysOfWeekConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun reminderDao(): ReminderDao
    abstract fun presetDao(): PresetDao
    abstract fun questDao(): QuestDao
    abstract fun insightDao(): InsightDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "breathing_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
