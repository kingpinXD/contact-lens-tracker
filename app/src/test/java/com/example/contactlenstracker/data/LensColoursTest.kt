package com.example.contactlenstracker.data

import java.time.OffsetDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LensColoursTest {

    private val toronto = ZoneId.of("America/Toronto")

    private fun millis(text: String) = OffsetDateTime.parse(text).toInstant().toEpochMilli()

    // --- dayNumber ---

    @Test
    fun `same day just before midnight is day 0`() {
        assertEquals(0, dayNumber(millis("2026-11-30T09:14-05:00"), millis("2026-11-30T23:59-05:00"), toronto))
    }

    @Test
    fun `one minute past midnight is day 1`() {
        assertEquals(1, dayNumber(millis("2026-11-30T09:14-05:00"), millis("2026-12-01T00:01-05:00"), toronto))
    }

    @Test
    fun `DST change on the same day stays day 0`() {
        // 00:30 EDT is 23:30 the day before if read with the later EST offset.
        assertEquals(0, dayNumber(millis("2026-11-01T00:30-04:00"), millis("2026-11-01T12:00-05:00"), toronto))
    }

    @Test
    fun `tap in the future is day 0`() {
        assertEquals(0, dayNumber(millis("2026-12-05T10:00-05:00"), millis("2026-11-30T10:00-05:00"), toronto))
    }

    @Test
    fun `31 days later is day 31`() {
        assertEquals(31, dayNumber(millis("2026-10-30T10:00-04:00"), millis("2026-11-30T10:00-05:00"), toronto))
    }

    // --- latestFor ---

    @Test
    fun `latestFor skips a newer row of the other eye`() {
        val changes = listOf(
            LensChange(id = 3, changedAt = 3_000, eye = Eye.RIGHT),
            LensChange(id = 2, changedAt = 2_000, eye = Eye.LEFT),
            LensChange(id = 1, changedAt = 1_000, eye = Eye.LEFT),
        )
        assertEquals(2L, latestFor(changes, Eye.LEFT)?.id)
        assertEquals(3L, latestFor(changes, Eye.RIGHT)?.id)
    }

    @Test
    fun `latestFor is null when that eye has no rows`() {
        assertNull(latestFor(listOf(LensChange(changedAt = 1_000, eye = Eye.RIGHT)), Eye.LEFT))
    }

    // --- colourForDay ---

    @Test
    fun `stops are exact`() {
        assertEquals(0xFF2ECC40, colourForDay(0))
        assertEquals(0xFFA8D84E, colourForDay(10))
        assertEquals(0xFFFFD60A, colourForDay(15))
        assertEquals(0xFFFF9F0A, colourForDay(20))
        assertEquals(0xFFFF453A, colourForDay(25))
        assertEquals(0xFF7A0010, colourForDay(30))
    }

    @Test
    fun `day 5 is halfway between the first two stops`() {
        assertEquals(0xFF6BD247, colourForDay(5))
    }

    @Test
    fun `days past 30 are dark red`() {
        assertEquals(0xFF7A0010, colourForDay(31))
        assertEquals(0xFF7A0010, colourForDay(400))
    }

    @Test
    fun `no taps is grey`() {
        assertEquals(0xFF8E8E93, colourForDay(null))
    }

    // --- sharedDay ---

    @Test
    fun `same day for both eyes gives one number`() {
        assertEquals(12, sharedDay(12, 12))
    }

    @Test
    fun `different days give no shared number`() {
        assertNull(sharedDay(12, 3))
    }

    @Test
    fun `an eye with no taps gives no shared number`() {
        assertNull(sharedDay(null, null))
        assertNull(sharedDay(0, null))
    }
}
