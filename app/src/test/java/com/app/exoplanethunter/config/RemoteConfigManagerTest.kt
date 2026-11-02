package com.app.exoplanethunter.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RemoteConfigManagerTest {

    @Test
    fun `zero or negative interval turns the feature off`() {
        assertNull(RemoteConfigManager.intervalOrOff(0))
        assertNull(RemoteConfigManager.intervalOrOff(-5))
    }

    @Test
    fun `positive interval is used, but never below 12 hours`() {
        assertEquals(24L, RemoteConfigManager.intervalOrOff(24))
        assertEquals(12L, RemoteConfigManager.intervalOrOff(1))
        assertEquals(168L, RemoteConfigManager.intervalOrOff(168))
    }
}
