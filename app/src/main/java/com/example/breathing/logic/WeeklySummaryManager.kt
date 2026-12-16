package com.example.breathing.logic

import com.example.breathing.data.*
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeeklySummaryManager @Inject constructor(
    private val sessionDao: SessionDao,
    private val insightDao: InsightDao
) {
    suspend fun generateWeeklyReportIfNecessary() {
        val cal = Calendar.getInstance()
        
        // We generate report for PREVIOUS week
        cal.add(Calendar.WEEK_OF_YEAR, -1)
        val prevWeek = cal.get(Calendar.WEEK_OF_YEAR)
        val prevYear = cal.get(Calendar.YEAR)

        val existing = insightDao.getReportForWeek(prevWeek, prevYear)
        if (existing != null) return

        // Calculate ranges for prev week and the week before that (for comparison)
        val (prevWeekStart, prevWeekEnd) = getWeekRange(prevWeek, prevYear)
        
        val olderCal = Calendar.getInstance()
        olderCal.timeInMillis = prevWeekStart
        olderCal.add(Calendar.WEEK_OF_YEAR, -1)
        val olderWeek = olderCal.get(Calendar.WEEK_OF_YEAR)
        val olderYear = olderCal.get(Calendar.YEAR)
        val (olderWeekStart, olderWeekEnd) = getWeekRange(olderWeek, olderYear)

        val prevSessions = sessionDao.getSessionsInRange(prevWeekStart, prevWeekEnd)
        val olderSessions = sessionDao.getSessionsInRange(olderWeekStart, olderWeekEnd)

        if (prevSessions.isEmpty()) return

        val report = calculateReport(prevWeek, prevYear, prevSessions, olderSessions)
        insightDao.insertReport(report)
    }

    private fun getWeekRange(week: Int, year: Int): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.WEEK_OF_YEAR, week)
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, 7)
        val end = cal.timeInMillis - 1
        return Pair(start, end)
    }

    private fun calculateReport(
        week: Int, 
        year: Int, 
        current: List<SessionEntity>, 
        older: List<SessionEntity>
    ): WeeklyReportEntity {
        val currentMins = current.sumOf { it.totalElapsed } / 60
        val olderMins = older.sumOf { it.totalElapsed } / 60
        val minsChange = if (olderMins > 0) (currentMins - olderMins).toFloat() / olderMins else 0f

        val currentOxy = current.mapNotNull { it.oxyScore }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
        val olderOxy = older.mapNotNull { it.oxyScore }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
        val oxyChange = if (olderOxy > 0) (currentOxy - olderOxy).toFloat() / olderOxy else 0f

        val currentVagal = current.mapNotNull { it.vagalTone }.average().takeIf { !it.isNaN() }?.toFloat() ?: 0f
        val olderVagal = older.mapNotNull { it.vagalTone }.average().takeIf { !it.isNaN() }?.toFloat() ?: 0f
        val vagalChange = currentVagal - olderVagal

        val topPattern = current.groupBy { "${it.inhale}-${it.holdIn}-${it.exhale}-${it.holdOut}" }
            .maxByOrNull { it.value.size }?.key ?: "4-4-4-4"

        return WeeklyReportEntity(
            weekNumber = week,
            year = year,
            totalMinutes = currentMins,
            minutesChange = minsChange,
            avgOxyScore = currentOxy,
            oxyScoreChange = oxyChange,
            avgVagalTone = currentVagal,
            vagalChange = vagalChange,
            sessionCount = current.size,
            topPattern = topPattern
        )
    }
}
