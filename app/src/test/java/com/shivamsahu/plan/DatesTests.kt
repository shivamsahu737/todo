package com.shivamsahu.plan

import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.PlannerTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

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

    @Test
    fun timeProgress_calculatesDailyTomorrowWeeklyAndMonthly() {
        val zone = ZoneId.of("UTC")
        // Tuesday 2026-12-08 at 18:00 UTC
        val now = ZonedDateTime.of(2026, 12, 8, 18, 0, 0, 0, zone)

        val today = Dates.timeProgressForTab(PlannerTab.TODAY, now)
        assertEquals(0.75f, today.fraction, 0.001f)
        assertEquals("18h gone · 6h left", today.label)

        val tomorrow = Dates.timeProgressForTab(PlannerTab.TOMORROW, now)
        assertEquals(0f, tomorrow.fraction, 0.001f)
        assertEquals("Starts in 6h", tomorrow.label)

        val week = Dates.timeProgressForTab(PlannerTab.WEEK, now, weekStartsSunday = false)
        // Monday 00:00 -> Tuesday 18:00 = 1d 18h gone, 5d 6h left
        assertEquals(42f / 168f, week.fraction, 0.001f)
        assertEquals("1d 18h gone · 5d 6h left", week.label)

        val month = Dates.timeProgressForTab(PlannerTab.MONTH, now)
        // Dec 1 00:00 -> Dec 8 18:00 = 7d 18h gone, 23d 6h left
        assertEquals("7d 18h gone · 23d 6h left", month.label)
    }
}
