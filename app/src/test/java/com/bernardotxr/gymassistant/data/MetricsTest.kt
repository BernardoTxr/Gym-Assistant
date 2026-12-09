package com.bernardotxr.gymassistant.data

import org.junit.Assert.*
import org.junit.Test

class MetricsTest {
    @Test fun paceUsesTotalTimeOverDistance() {
        assertEquals("5:00", Metrics.pace(1800, 6000))
        assertEquals("5:40", Metrics.pace(3400, 10000))
    }
    @Test fun decimalAndInvalidInput() {
        assertEquals(82350L, Metrics.weightGrams("82,35"))
        assertEquals(5000L, Metrics.distanceMeters("5"))
        assertNull(Metrics.distanceMeters("0"))
        assertNull(Metrics.number("NaN"))
    }
    @Test fun distanceAndDurations() {
        assertEquals("1:01:01", Metrics.duration(3661))
        assertEquals("5.25", Metrics.km(5250))
        assertEquals("10.0", Metrics.speed(1800, 5000))
    }
}
