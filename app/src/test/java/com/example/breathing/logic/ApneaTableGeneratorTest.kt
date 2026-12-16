package com.example.breathing.logic

import org.junit.Assert.*
import org.junit.Test

class ApneaTableGeneratorTest {

    @Test
    fun testGenerateTable_CO2Tolerance() {
        val rounds = 4
        val baseHold = 60
        val baseRest = 60
        val step = 10
        
        val table = ApneaTableGenerator.generateTable(
            ApneaType.CO2_TOLERANCE,
            rounds,
            baseHold,
            baseRest,
            step
        )
        
        assertEquals(rounds, table.size)
        
        // Fixed hold, decreasing rest
        assertEquals(60, table[0].holdSeconds)
        assertEquals(60, table[0].restSeconds)
        
        assertEquals(60, table[1].holdSeconds)
        assertEquals(50, table[1].restSeconds)
        
        assertEquals(60, table[3].holdSeconds)
        assertEquals(30, table[3].restSeconds)
    }

    @Test
    fun testGenerateTable_CO2Tolerance_minRest() {
        val rounds = 10
        val baseHold = 60
        val baseRest = 30
        val step = 10
        
        val table = ApneaTableGenerator.generateTable(
            ApneaType.CO2_TOLERANCE,
            rounds,
            baseHold,
            baseRest,
            step
        )
        
        // Rest should be coerced at least to 15
        assertTrue(table.all { it.restSeconds >= 15 })
    }

    @Test
    fun testGenerateTable_O2Efficiency() {
        val rounds = 4
        val baseHold = 60
        val baseRest = 120
        val step = 15
        
        val table = ApneaTableGenerator.generateTable(
            ApneaType.O2_EFFICIENCY,
            rounds,
            baseHold,
            baseRest,
            step
        )
        
        assertEquals(rounds, table.size)
        
        // Increasing hold, fixed rest
        assertEquals(60, table[0].holdSeconds)
        assertEquals(120, table[0].restSeconds)
        
        assertEquals(75, table[1].holdSeconds)
        assertEquals(120, table[1].restSeconds)
        
        assertEquals(105, table[3].holdSeconds)
        assertEquals(120, table[3].restSeconds)
    }

    @Test
    fun testGenerateTable_MaxHold() {
        val rounds = 1
        val baseHold = 180
        
        val table = ApneaTableGenerator.generateTable(
            ApneaType.MAX_HOLD,
            rounds,
            baseHold,
            0,
            0
        )
        
        assertEquals(1, table.size)
        assertEquals(180, table[0].holdSeconds)
        assertEquals(0, table[0].restSeconds)
    }

    @Test
    fun testGenerateTable_EmptyRounds() {
        val table = ApneaTableGenerator.generateTable(
            ApneaType.CO2_TOLERANCE,
            0,
            60,
            60,
            10
        )
        assertTrue(table.isEmpty())
    }
}
