package com.shivamsahu.plan

import com.shivamsahu.plan.domain.Dates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class DatesTests {

    @Test
    fun weekKey_supportsMondayAndSundayStart() {
        val tuesday = LocalDate.of(2026, 12, 8)
        assertEquals("2026-12-07", Dates.weekKey(tuesday, weekStartsSunday = false))
        assertEquals("2026-12-06", Dates.weekKey(tuesday, weekStartsSunday = true))

        val sunday = LocalDate.of(2026, 12, 13)
        assertEquals("2026-12-07", Dates.weekKey(sunday, weekStartsSunday = false))
        assertEquals("2026-12-13", Dates.weekKey(sunday, weekStartsSunday = true))
    }

    @Test
    fun monthAndYearBoundaries_handledCorrectly() {
        assertEquals("2024-02-29", Dates.addDays("2024-03-01", -1))
        assertEquals("2025-02-28", Dates.addDays("2025-03-01", -1))
        assertEquals("2026-12", Dates.monthKey(LocalDate.of(2026, 12, 31)))
        assertEquals("2027-01", Dates.monthKey(LocalDate.of(2027, 1, 1)))
    }

    @Test
    fun parseTime_validatesRange() {
        assertNotNull(Dates.parseTime("09:05"))
        assertNull(Dates.parseTime("25:00"))
        assertNull(Dates.parseTime("invalid"))
    }

    @Test
    fun zonedMillis_handlesDstTransitions() {
        val ny = ZoneId.of("America/New_York")
        val beforeSpring = Dates.zonedMillisFor("2026-03-08", "01:30", ny)
        val afterSpring = Dates.zonedMillisFor("2026-03-08", "03:30", ny)
        assertEquals(60 * 60 * 1000L, afterSpring!! - beforeSpring!!)
    }
}
