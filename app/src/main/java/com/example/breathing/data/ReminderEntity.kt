package com.example.breathing.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val daysOfWeek: Set<Int>, // 1 = Sunday, 7 = Saturday
    val isEnabled: Boolean = true
)

class DaysOfWeekConverter {
    @TypeConverter
    fun fromSet(set: Set<Int>): String {
        return set.joinToString(",")
    }

    @TypeConverter
    fun toSet(value: String): Set<Int> {
        if (value.isEmpty()) return emptySet()
        return value.split(",").map { it.toInt() }.toSet()
    }
}
