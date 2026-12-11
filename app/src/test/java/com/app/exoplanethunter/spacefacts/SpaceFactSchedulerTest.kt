package com.app.exoplanethunter.spacefacts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpaceFactSchedulerTest {

    private val hour = 60 * 60 * 1000L
    private val now = 1_000_000 * hour

    @Test
    fun `first schedule ever waits the short first-run delay`() {
        assertEquals(3 * hour, SpaceFactScheduler.initialDelayMillis(now, 0L, 24))
    }

    @Test
    fun `restarted schedule waits out the rest of the interval since the last fact`() {
        // Last fact 6 hours ago: the next one is due 18 hours from now, not 3.
        assertEquals(18 * hour, SpaceFactScheduler.initialDelayMillis(now, now - 6 * hour, 24))
    }

    @Test
    fun `restarted schedule long after the last fact still waits the short delay`() {
        assertEquals(3 * hour, SpaceFactScheduler.initialDelayMillis(now, now - 30 * hour, 24))
    }

    @Test
    fun `a second fact within the same day is too soon`() {
        assertTrue(SpaceFactScheduler.isTooSoon(now, now - 5 * hour, 24))
        assertTrue(SpaceFactScheduler.isTooSoon(now, now - 19 * hour, 24))
    }

    @Test
    fun `a run slightly early or late is allowed`() {
        assertFalse(SpaceFactScheduler.isTooSoon(now, now - 21 * hour, 24))
        assertFalse(SpaceFactScheduler.isTooSoon(now, now - 30 * hour, 24))
    }

    @Test
    fun `never shown or clock moved back never blocks`() {
        assertFalse(SpaceFactScheduler.isTooSoon(now, 0L, 24))
        assertFalse(SpaceFactScheduler.isTooSoon(now, now + 2 * hour, 24))
    }

    @Test
    fun `slack scales with a shorter remote interval`() {
        // 12h interval: anything under 8h is too soon.
        assertTrue(SpaceFactScheduler.isTooSoon(now, now - 7 * hour, 12))
        assertFalse(SpaceFactScheduler.isTooSoon(now, now - 9 * hour, 12))
    }
}
