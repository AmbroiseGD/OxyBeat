package com.example.breathing.wear.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "standalone_sessions")
data class StandaloneSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val durationSeconds: Int,
    val avgBpm: Int?,
    val isSynced: Boolean = false
)

@Dao
interface StandaloneSessionDao {
    @Insert
    suspend fun insert(session: StandaloneSessionEntity)

    @Query("SELECT * FROM standalone_sessions WHERE isSynced = 0")
    suspend fun getUnsyncedSessions(): List<StandaloneSessionEntity>

    @Query("UPDATE standalone_sessions SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: Long)

    @Query("DELETE FROM standalone_sessions WHERE isSynced = 1")
    suspend fun deleteSyncedSessions()
}
