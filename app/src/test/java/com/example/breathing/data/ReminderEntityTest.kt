package com.example.breathing.data

import org.junit.Assert.*
import org.junit.Test

class ReminderEntityTest {
    
    @Test
    fun testReminderEntity_creation() {
        val reminder = ReminderEntity(
            id = 1L,
            hour = 10,
            minute = 30,
            daysOfWeek = setOf(1, 3, 5),
            isEnabled = true
        )
        
        assertEquals(1L, reminder.id)
        assertEquals(10, reminder.hour)
        assertEquals(30, reminder.minute)
        assertEquals(setOf(1, 3, 5), reminder.daysOfWeek)
        assertTrue(reminder.isEnabled)
    }
    
    @Test
    fun testReminderEntity_defaultId() {
        val reminder = ReminderEntity(
            hour = 14,
            minute = 0,
            daysOfWeek = setOf(1, 2, 3, 4, 5, 6, 7),
            isEnabled = true
        )
        
        assertEquals(0L, reminder.id)
        assertEquals(14, reminder.hour)
        assertEquals(0, reminder.minute)
    }
    
    @Test
    fun testReminderEntity_disabledReminder() {
        val reminder = ReminderEntity(
            id = 5L,
            hour = 8,
            minute = 15,
            daysOfWeek = setOf(2, 4),
            isEnabled = false
        )
        
        assertFalse(reminder.isEnabled)
    }
    
    @Test
    fun testReminderEntity_emptyDaysOfWeek() {
        val reminder = ReminderEntity(
            id = 10L,
            hour = 12,
            minute = 0,
            daysOfWeek = emptySet(),
            isEnabled = true
        )
        
        assertTrue(reminder.daysOfWeek.isEmpty())
    }
    
    @Test
    fun testReminderEntity_allDaysOfWeek() {
        val allDays = setOf(1, 2, 3, 4, 5, 6, 7)
        val reminder = ReminderEntity(
            id = 3L,
            hour = 9,
            minute = 45,
            daysOfWeek = allDays,
            isEnabled = true
        )
        
        assertEquals(7, reminder.daysOfWeek.size)
        assertEquals(allDays, reminder.daysOfWeek)
    }
    
    @Test
    fun testReminderEntity_validHours() {
        for (hour in 0..23) {
            val reminder = ReminderEntity(
                hour = hour,
                minute = 0,
                daysOfWeek = setOf(1),
                isEnabled = true
            )
            
            assertEquals(hour, reminder.hour)
        }
    }
    
    @Test
    fun testReminderEntity_validMinutes() {
        for (minute in 0..59) {
            val reminder = ReminderEntity(
                hour = 12,
                minute = minute,
                daysOfWeek = setOf(1),
                isEnabled = true
            )
            
            assertEquals(minute, reminder.minute)
        }
    }
    
    @Test
    fun testReminderEntity_equality() {
        val reminder1 = ReminderEntity(
            id = 1L,
            hour = 10,
            minute = 30,
            daysOfWeek = setOf(1, 3, 5),
            isEnabled = true
        )
        
        val reminder2 = ReminderEntity(
            id = 1L,
            hour = 10,
            minute = 30,
            daysOfWeek = setOf(1, 3, 5),
            isEnabled = true
        )
        
        assertEquals(reminder1, reminder2)
    }
    
    @Test
    fun testReminderEntity_differentIds() {
        val reminder1 = ReminderEntity(
            id = 1L,
            hour = 10,
            minute = 30,
            daysOfWeek = setOf(1, 3, 5),
            isEnabled = true
        )
        
        val reminder2 = ReminderEntity(
            id = 2L,
            hour = 10,
            minute = 30,
            daysOfWeek = setOf(1, 3, 5),
            isEnabled = true
        )
        
        assertNotEquals(reminder1, reminder2)
    }
}
