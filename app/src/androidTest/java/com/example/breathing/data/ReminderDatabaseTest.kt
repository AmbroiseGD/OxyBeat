package com.example.breathing.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReminderDatabaseTest {
    
    private lateinit var database: AppDatabase
    private lateinit var reminderDao: ReminderDao
    
    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        reminderDao = database.reminderDao()
    }
    
    @After
    fun tearDown() {
        database.close()
    }
    
    @Test
    fun insertAndRetrieveReminder() = runBlocking {
        val reminder = ReminderEntity(
            hour = 10,
            minute = 30,
            daysOfWeek = setOf(1, 3, 5),
            isEnabled = true
        )
        
        reminderDao.insert(reminder)
        val retrieved = reminderDao.getReminderById(1L)
        
        assertNotNull(retrieved)
        assertEquals(10, retrieved?.hour)
        assertEquals(30, retrieved?.minute)
        assertEquals(setOf(1, 3, 5), retrieved?.daysOfWeek)
        assertTrue(retrieved?.isEnabled ?: false)
    }
    
    @Test
    fun updateReminder() = runBlocking {
        val reminder = ReminderEntity(
            id = 1L,
            hour = 8,
            minute = 0,
            daysOfWeek = setOf(2, 4),
            isEnabled = true
        )
        
        reminderDao.insert(reminder)
        
        val updated = reminder.copy(hour = 14, isEnabled = false)
        reminderDao.update(updated)
        
        val retrieved = reminderDao.getReminderById(1L)
        assertEquals(14, retrieved?.hour)
        assertFalse(retrieved?.isEnabled ?: true)
    }
    
    @Test
    fun deleteReminder() = runBlocking {
        val reminder = ReminderEntity(
            hour = 12,
            minute = 0,
            daysOfWeek = setOf(1, 2, 3),
            isEnabled = true
        )
        
        reminderDao.insert(reminder)
        reminderDao.delete(reminder.copy(id = 1L))
        
        val retrieved = reminderDao.getReminderById(1L)
        assertNull(retrieved)
    }
    
    @Test
    fun getAllRemindersOrderedByTime() = runBlocking {
        val reminder1 = ReminderEntity(
            hour = 14,
            minute = 30,
            daysOfWeek = setOf(1),
            isEnabled = true
        )
        val reminder2 = ReminderEntity(
            hour = 8,
            minute = 0,
            daysOfWeek = setOf(2),
            isEnabled = true
        )
        
        reminderDao.insert(reminder1)
        reminderDao.insert(reminder2)
        
        val allReminders = reminderDao.getAllReminders()
        allReminders.collect { reminders ->
            assertEquals(2, reminders.size)
            assertTrue(reminders[0].hour <= reminders[1].hour)
        }
    }
    
    @Test
    fun multipleRemindersIntegration() = runBlocking {
        val reminders = listOf(
            ReminderEntity(hour = 6, minute = 0, daysOfWeek = setOf(1, 2, 3, 4, 5), isEnabled = true),
            ReminderEntity(hour = 12, minute = 30, daysOfWeek = setOf(1, 3, 5), isEnabled = true),
            ReminderEntity(hour = 20, minute = 0, daysOfWeek = setOf(6, 7), isEnabled = false)
        )
        
        for (reminder in reminders) {
            reminderDao.insert(reminder)
        }
        
        val allReminders = reminderDao.getAllReminders()
        allReminders.collect { retrieved ->
            assertEquals(3, retrieved.size)
        }
    }
    
    @Test
    fun reminderWithAllDaysOfWeek() = runBlocking {
        val reminder = ReminderEntity(
            hour = 9,
            minute = 0,
            daysOfWeek = setOf(1, 2, 3, 4, 5, 6, 7),
            isEnabled = true
        )
        
        reminderDao.insert(reminder)
        val retrieved = reminderDao.getReminderById(1L)
        
        assertEquals(7, retrieved?.daysOfWeek?.size)
    }
    
    @Test
    fun reminderWithNoDays() = runBlocking {
        val reminder = ReminderEntity(
            hour = 10,
            minute = 0,
            daysOfWeek = emptySet(),
            isEnabled = true
        )
        
        reminderDao.insert(reminder)
        val retrieved = reminderDao.getReminderById(1L)
        
        assertTrue(retrieved?.daysOfWeek?.isEmpty() ?: false)
    }
}
