package com.example.breathing.wear

import org.junit.Assert.*
import org.junit.Test

class WearUtilsTest {

    @Test
    fun testComputePulseDuration_normalBpm() {
        assertEquals(1000, WearUtils.computePulseDuration(60))
        assertEquals(500, WearUtils.computePulseDuration(120))
        assertEquals(1500, WearUtils.computePulseDuration(40))
    }

    @Test
    fun testComputePulseDuration_zeroBpm() {
        assertEquals(1000, WearUtils.computePulseDuration(0))
    }

    @Test
    fun testComputePulseDuration_negativeBpm() {
        assertEquals(1000, WearUtils.computePulseDuration(-10))
    }
}
