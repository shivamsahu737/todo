package com.shivamsahu.plan.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object Dates {
    private val DAY_FMT: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val MONTH_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM", Locale.US)

    fun dayKey(date: LocalDate = LocalDate.now()): String = date.format(DAY_FMT)

    fun parseDayKey(key: String): LocalDate = LocalDate.parse(key, DAY_FMT)

    fun weekKey(date: LocalDate = LocalDate.now(), weekStartsSunday: Boolean = false): String {
        val startDay = if (weekStartsSunday) DayOfWeek.SUNDAY else DayOfWeek.MONDAY
        val firstDay = date.with(TemporalAdjusters.previousOrSame(startDay))
        return dayKey(firstDay)
    }

    fun monthKey(date: LocalDate = LocalDate.now()): String = YearMonth.from(date).format(MONTH_FMT)

    fun addDays(dayKey: String, delta: Long): String = dayKey(parseDayKey(dayKey).plusDays(delta))

    fun parseTime(hhMm: String): LocalTime? {
        val parts = hhMm.trim().split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null
        return LocalTime.of(hour, minute)
    }

    fun formatTime(hour: Int, minute: Int): String =
        String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

    fun zonedMillisFor(
        dayKey: String,
        hhMm: String,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long? {
        val date = runCatching { parseDayKey(dayKey) }.getOrNull() ?: return null
        val time = parseTime(hhMm) ?: return null
        return ZonedDateTime.of(date, time, zoneId).toInstant().toEpochMilli()
    }

    fun formatDaySubtitle(date: LocalDate): String =
        date.format(DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.getDefault()))

    fun formatWeekRange(weekKey: String): String {
        val start = parseDayKey(weekKey)
        val end = start.plusDays(6)
        val locale = Locale.getDefault()
        val endMonth = end.month.getDisplayName(TextStyle.SHORT, locale)
        return if (start.month == end.month) {
            "${start.dayOfMonth}–${end.dayOfMonth} $endMonth"
        } else {
            val startMonth = start.month.getDisplayName(TextStyle.SHORT, locale)
            "${start.dayOfMonth} $startMonth–${end.dayOfMonth} $endMonth"
        }
    }

    fun formatMonthTitle(monthKey: String, referenceDate: LocalDate = LocalDate.now()): String {
        val ym = YearMonth.parse(monthKey, MONTH_FMT)
        val name = ym.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
        return if (ym.year == referenceDate.year) name else "$name ${ym.year}"
    }
}
