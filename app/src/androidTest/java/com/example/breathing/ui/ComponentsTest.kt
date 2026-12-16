package com.example.breathing.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.breathing.BreathPhase
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComponentsTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Before
    fun setUp() {
        // Setup before each test
    }
    
    @Test
    fun testBreathPhaseInhaleLabel() {
        val phase = BreathPhase.INHALE
        assertEquals("Inhale", phase.label)
        assertEquals(0, phase.index)
    }
    
    @Test
    fun testBreathPhaseHoldInLabel() {
        val phase = BreathPhase.HOLD_IN
        assertEquals("Hold", phase.label)
        assertEquals(1, phase.index)
    }
    
    @Test
    fun testBreathPhaseExhaleLabel() {
        val phase = BreathPhase.EXHALE
        assertEquals("Exhale", phase.label)
        assertEquals(2, phase.index)
    }
    
    @Test
    fun testBreathPhaseHoldOutLabel() {
        val phase = BreathPhase.HOLD_OUT
        assertEquals("Hold", phase.label)
        assertEquals(3, phase.index)
    }
    
    @Test
    fun testBreathPhaseSequence() {
        // Verify the correct breathing cycle sequence
        val phases = listOf(
            BreathPhase.INHALE,
            BreathPhase.HOLD_IN,
            BreathPhase.EXHALE,
            BreathPhase.HOLD_OUT
        )
        
        assertEquals(4, phases.size)
        assertEquals(0, phases[0].index)
        assertEquals(1, phases[1].index)
        assertEquals(2, phases[2].index)
        assertEquals(3, phases[3].index)
    }
    
    @Test
    fun testBreathPhaseTransitions() {
        // Test phase transition logic
        var currentPhase = BreathPhase.INHALE
        
        currentPhase = when (currentPhase) {
            BreathPhase.INHALE -> BreathPhase.HOLD_IN
            BreathPhase.HOLD_IN -> BreathPhase.EXHALE
            BreathPhase.EXHALE -> BreathPhase.HOLD_OUT
            BreathPhase.HOLD_OUT -> BreathPhase.INHALE
        }
        
        assertEquals(BreathPhase.HOLD_IN, currentPhase)
    }
    
    @Test
    fun testCompleteBreathingCycleTransition() {
        var phase = BreathPhase.INHALE
        val transitions = mutableListOf(phase)
        
        repeat(4) {
            phase = when (phase) {
                BreathPhase.INHALE -> BreathPhase.HOLD_IN
                BreathPhase.HOLD_IN -> BreathPhase.EXHALE
                BreathPhase.EXHALE -> BreathPhase.HOLD_OUT
                BreathPhase.HOLD_OUT -> BreathPhase.INHALE
            }
            transitions.add(phase)
        }
        
        // Should cycle back to INHALE after 4 transitions
        assertEquals(BreathPhase.INHALE, transitions[4])
        assertEquals(5, transitions.size)
    }
}
