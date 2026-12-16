package com.example.breathing.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "breathing_presets")
data class PresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val inhale: Float,
    val holdIn: Float,
    val exhale: Float,
    val holdOut: Float,
    val durationSeconds: Int,
    val pacerStyle: Int = 0,
    val backgroundSoundType: Int = 0
)

@Dao
interface PresetDao {
    @Insert
    suspend fun insert(preset: PresetEntity)

    @Update
    suspend fun update(preset: PresetEntity)

    @Delete
    suspend fun delete(preset: PresetEntity)

    @Query("SELECT * FROM breathing_presets ORDER BY name ASC")
    fun getAllPresets(): Flow<List<PresetEntity>>
    
    @Query("SELECT * FROM breathing_presets WHERE id = :id")
    suspend fun getPresetById(id: Long): PresetEntity?
}
