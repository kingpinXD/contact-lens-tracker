package com.example.contactlenstracker.ui

import java.time.OffsetDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatChangeTest {

    @Test
    fun `formats as weekday, date and 12-hour time`() {
        val millis = OffsetDateTime.parse("2026-12-01T09:14-05:00").toInstant().toEpochMilli()
        assertEquals("Tue 1 Dec, 9:14 AM", formatChange(millis, ZoneId.of("America/Toronto")))
    }
}
