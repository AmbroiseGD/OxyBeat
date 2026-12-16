package com.example.breathing.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InsightDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: WeeklyReportEntity)

    @Query("SELECT * FROM weekly_reports ORDER BY generatedTimestamp DESC")
    fun getAllReports(): Flow<List<WeeklyReportEntity>>

    @Query("SELECT * FROM weekly_reports ORDER BY generatedTimestamp DESC LIMIT 1")
    suspend fun getLatestReport(): WeeklyReportEntity?
    
    @Query("SELECT * FROM weekly_reports WHERE weekNumber = :week AND year = :year LIMIT 1")
    suspend fun getReportForWeek(week: Int, year: Int): WeeklyReportEntity?
}
