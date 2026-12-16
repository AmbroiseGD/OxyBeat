package com.example.breathing.data

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.feature.ExperimentalMindfulnessSessionApi
import androidx.health.connect.client.records.HeartRateVariabilityRmssdRecord
import androidx.health.connect.client.records.MindfulnessSessionRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.records.RestingHeartRateRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.ZoneOffset

class HealthConnectManager(private val context: Context) {
    private val healthConnectClient by lazy { HealthConnectClient.getOrCreate(context) }

    @OptIn(ExperimentalMindfulnessSessionApi::class)
    val permissions = setOf(
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(RestingHeartRateRecord::class),
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(HeartRateVariabilityRmssdRecord::class),
        HealthPermission.getWritePermission(MindfulnessSessionRecord::class)
    )

    suspend fun hasAllPermissions(): Boolean {
        return healthConnectClient.permissionController.getGrantedPermissions().containsAll(permissions)
    }

    suspend fun readLatestHrv(startTime: Instant, endTime: Instant): Double? {
        try {
            val response = healthConnectClient.readRecords(
                ReadRecordsRequest(
                    recordType = HeartRateVariabilityRmssdRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
                )
            )
            return response.records.lastOrNull()?.heartRateVariabilityMillis
        } catch (e: Exception) {
            return null
        }
    }

    suspend fun readHrvAverage(startTime: Instant, endTime: Instant): Double? {
        try {
            val response = healthConnectClient.readRecords(
                ReadRecordsRequest(
                    recordType = HeartRateVariabilityRmssdRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
                )
            )
            if (response.records.isEmpty()) return null
            return response.records.map { it.heartRateVariabilityMillis }.average()
        } catch (e: Exception) {
            return null
        }
    }

    @OptIn(ExperimentalMindfulnessSessionApi::class)
    suspend fun writeMindfulnessSession(startTime: Instant, endTime: Instant) {
        try {
            if (!hasAllPermissions()) return
            
            val record = MindfulnessSessionRecord(
                startTime = startTime,
                startZoneOffset = ZoneOffset.systemDefault().rules.getOffset(startTime),
                endTime = endTime,
                endZoneOffset = ZoneOffset.systemDefault().rules.getOffset(endTime),
                mindfulnessSessionType = MindfulnessSessionRecord.MINDFULNESS_SESSION_TYPE_BREATHING,
                title = "OxyBeat Breathing Session",
                metadata = Metadata.manualEntry()
            )
            healthConnectClient.insertRecords(listOf(record))
            android.util.Log.d("HealthConnect", "Mindfulness session recorded successfully.")
        } catch (e: Exception) {
            android.util.Log.e("HealthConnect", "Error writing mindfulness session: ${e.message}")
        }
    }

    suspend fun readHeartRate(startTime: Instant, endTime: Instant): List<HeartRateRecord> {
        try {
            val response = healthConnectClient.readRecords(
                ReadRecordsRequest(
                    recordType = HeartRateRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
                )
            )
            return response.records
        } catch (e: Exception) {
            return emptyList()
        }
    }

    suspend fun readSteps(startTime: Instant, endTime: Instant): Long {
        try {
            val response = healthConnectClient.readRecords(
                ReadRecordsRequest(
                    recordType = StepsRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
                )
            )
            return response.records.sumOf { it.count }
        } catch (e: Exception) {
            return 0
        }
    }

    suspend fun fetchRestingHeartRate(): Double? {
        try {
            if (!hasAllPermissions()) return null
            
            val response = healthConnectClient.readRecords(
                ReadRecordsRequest(
                    recordType = RestingHeartRateRecord::class,
                    timeRangeFilter = TimeRangeFilter.after(Instant.now().minusSeconds(86400 * 30)) // Last 7 days
                )
            )
            val bpm = response.records.lastOrNull()?.beatsPerMinute?.toDouble()
            android.util.Log.d("HealthConnect", "Fetched resting HR: $bpm")
            return bpm
        } catch (e: Exception) {
            android.util.Log.e("HealthConnect", "Error fetching resting HR: ${e.message}")
        }
        return null
    }
}
