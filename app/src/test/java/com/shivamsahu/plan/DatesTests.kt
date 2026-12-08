package com.shivamsahu.plan

import com.shivamsahu.plan.domain.Dates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class DatesTests {

    @Test
    fun weekKey_handlesMondaySundayAndYearBoundaries() {
        // Tuesday 2026-12-08 -> Monday 2026-12-07
        assertEquals("2026-12-07", Dates.weekKey(LocalDate.of(2026, 12, 8)))
        // Sunday 2026-12-13 -> Monday 2026-12-07
        assertEquals("2026-12-07", Dates.weekKey(LocalDate.of(2026, 12, 13)))
        // Monday 2026-12-14 -> Monday 2026-12-14
        assertEquals("2026-12-14", Dates.weekKey(LocalDate.of(2026, 12, 14)))
        // Friday 2027-01-01 -> Monday 2026-12-28 (crosses year boundary)
        assertEquals("2026-12-28", Dates.weekKey(LocalDate.of(2027, 1, 1)))
    }

    @Test
    fun monthBoundary_andLeapYear_dayArithmetic() {
        assertEquals("2024-02-29", Dates.addDays("2024-03-01", -1))
        assertEquals("2025-02-28", Dates.addDays("2025-03-01", -1))
        assertEquals("2026-11", Dates.prevMonthKey("2026-12"))
        assertEquals("2025-12", Dates.prevMonthKey("2026-01"))
    }

    @Test
    fun isAfterTime_handlesExactBoundaryAndInvalidStrings() {
        assertFalse(Dates.isAfterTime(LocalTime.of(17, 59, 59), "18:00"))
        assertTrue(Dates.isAfterTime(LocalTime.of(18, 0, 0), "18:00"))
        assertTrue(Dates.isAfterTime(LocalTime.of(23, 59, 59), "18:00"))
        assertFalse(Dates.isAfterTime(LocalTime.of(0, 0, 0), "18:00"))
        assertFalse(Dates.isAfterTime(LocalTime.of(20, 0), "invalid"))
        assertNull(Dates.parseTime("25:00"))
    }

    @Test
    fun zonedMillis_handlesDstSpringForwardAndFallBack() {
        val ny = ZoneId.of("America/New_York")
        // Spring forward on 2026-03-08 (2:00 AM skips to 3:00 AM)
        val beforeSpring = Dates.zonedMillisFor("2026-03-08", "01:30", ny)
        val afterSpring = Dates.zonedMillisFor("2026-03-08", "03:30", ny)
        assertNotNull(beforeSpring)
        assertNotNull(afterSpring)
        // Elapsed wall-clock is 2h, actual elapsed UTC is 1h
        assertEquals(60 * 60 * 1000L, afterSpring!! - beforeSpring!!)

        // Fall back on 2026-11-01 (2:00 AM repeats)
        val beforeFall = Dates.zonedMillisFor("2026-11-01", "00:30", ny)
        val afterFall = Dates.zonedMillisFor("2026-11-01", "03:30", ny)
        assertNotNull(beforeFall)
        assertNotNull(afterFall)
        // Elapsed wall-clock is 3h, actual elapsed UTC is 4h
        assertEquals(4 * 60 * 60 * 1000L, afterFall!! - beforeFall!!)
    }

    @Test
    fun weekDays_returnsSevenConsecutiveDaysMondayToSunday() {
        val days = Dates.weekDays("2026-12-28")
        assertEquals(7, days.size)
        assertEquals("2026-12-28", Dates.dayKey(days.first()))
        assertEquals("2027-01-03", Dates.dayKey(days.last()))
    }
}
