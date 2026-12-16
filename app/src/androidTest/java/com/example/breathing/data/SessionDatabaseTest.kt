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
class SessionDatabaseTest {
    
    private lateinit var database: AppDatabase
    private lateinit var sessionDao: SessionDao
    
    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        sessionDao = database.sessionDao()
    }
    
    @After
    fun tearDown() {
        database.close()
    }
    
    @Test
    fun insertAndRetrieveSession() = runBlocking {
        val session = SessionEntity(
            timestamp = System.currentTimeMillis(),
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false,
            grade = 85
        )
        
        sessionDao.insert(session)
        val retrieved = sessionDao.getSessionById(1L)
        
        assertNotNull(retrieved)
        assertEquals(300, retrieved?.totalElapsed)
        assertEquals(85, retrieved?.grade)
        assertFalse(retrieved?.isPanic ?: true)
    }
    
    @Test
    fun getAllSessionsOrderedByTimestamp() = runBlocking {
        val now = System.currentTimeMillis()
        
        val session1 = SessionEntity(
            timestamp = now + 10000,
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false
        )
        val session2 = SessionEntity(
            timestamp = now,
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false
        )
        
        sessionDao.insert(session1)
        sessionDao.insert(session2)
        
        val allSessions = sessionDao.getAllSessions()
        allSessions.collect { sessions ->
            assertEquals(2, sessions.size)
            // Sessions should be ordered by timestamp (descending - newest first)
            assertTrue(sessions[0].timestamp >= sessions[1].timestamp)
        }
    }
    
    @Test
    fun panicSessionTracking() = runBlocking {
        val normalSession = SessionEntity(
            timestamp = System.currentTimeMillis(),
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false
        )
        val panicSession = SessionEntity(
            timestamp = System.currentTimeMillis(),
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 120,
            isPanic = true
        )
        
        sessionDao.insert(normalSession)
        sessionDao.insert(panicSession)
        
        val allSessions = sessionDao.getAllSessions()
        allSessions.collect { sessions ->
            assertEquals(2, sessions.size)
            assertTrue(sessions.any { it.isPanic })
            assertTrue(sessions.any { !it.isPanic })
        }
    }
    
    @Test
    fun sessionWithMetrics() = runBlocking {
        val session = SessionEntity(
            timestamp = System.currentTimeMillis(),
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false,
            grade = 88,
            hrDropDelta = 12,
            pacingMatch = 92
        )
        
        sessionDao.insert(session)
        val retrieved = sessionDao.getSessionById(1L)
        
        assertEquals(88, retrieved?.grade)
        assertEquals(12, retrieved?.hrDropDelta)
        assertEquals(92, retrieved?.pacingMatch)
    }
    
    @Test
    fun sessionWithoutMetrics() = runBlocking {
        val session = SessionEntity(
            timestamp = System.currentTimeMillis(),
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false
        )
        
        sessionDao.insert(session)
        val retrieved = sessionDao.getSessionById(1L)
        
        assertNull(retrieved?.grade)
        assertNull(retrieved?.hrDropDelta)
        assertNull(retrieved?.pacingMatch)
    }
    
    @Test
    fun multipleSessionsIntegration() = runBlocking {
        val sessions = listOf(
            SessionEntity(timestamp = System.currentTimeMillis(), inhale = 4f, holdIn = 4f, exhale = 4f, holdOut = 4f, totalElapsed = 300, isPanic = false, grade = 85),
            SessionEntity(timestamp = System.currentTimeMillis() + 1000, inhale = 5f, holdIn = 5f, exhale = 5f, holdOut = 5f, totalElapsed = 600, isPanic = false, grade = 90),
            SessionEntity(timestamp = System.currentTimeMillis() + 2000, inhale = 6f, holdIn = 3f, exhale = 6f, holdOut = 3f, totalElapsed = 120, isPanic = true)
        )
        
        for (session in sessions) {
            sessionDao.insert(session)
        }
        
        val allSessions = sessionDao.getAllSessions()
        allSessions.collect { retrieved ->
            assertEquals(3, retrieved.size)
        }
    }
}
