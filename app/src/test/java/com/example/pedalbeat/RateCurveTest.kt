package com.example.pedalbeat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RateCurveTest {
    @Test
    fun endpointsAndPeriod() {
        assertEquals(1.05, oscillatingRate(0.0), 1e-9)
        assertEquals(2.0, oscillatingRate(2.5), 1e-9)
        assertEquals(0.1, oscillatingRate(7.5), 1e-9)
        assertEquals(1.05, oscillatingRate(10.0), 1e-9)
        assertEquals(2.0, oscillatingRate(12.5), 1e-9)
    }

    @Test
    fun staysWithinRange() {
        for (i in 0..1000) {
            val rate = oscillatingRate(i * 0.1)
            assertTrue(rate >= MIN_RATE - 1e-9 && rate <= MAX_RATE + 1e-9)
        }
    }
}
