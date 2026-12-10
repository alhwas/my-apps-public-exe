package com.athir.androidplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InventoryVersionTest {
    @Test fun comparesNumericSegmentsRatherThanText() {
        assertTrue(compareInventoryVersions("1.0.10", "1.0.9") > 0)
        assertTrue(compareInventoryVersions("1.0.87", "1.0.86") > 0)
        assertTrue(compareInventoryVersions("1.0.9", "1.0.10") < 0)
    }

    @Test fun treatsMissingTrailingSegmentsAsZero() {
        assertEquals(0, compareInventoryVersions("1.0.86", "1.0.86.0"))
        assertEquals(0, compareInventoryVersions("1.2", "1.2.0"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMalformedVersions() {
        compareInventoryVersions("1.0.beta", "1.0.1")
    }
}
