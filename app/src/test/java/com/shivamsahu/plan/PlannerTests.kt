package com.shivamsahu.plan

import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.DayKind
import com.shivamsahu.plan.domain.PlanDoc
import com.shivamsahu.plan.domain.PlanLevel
import com.shivamsahu.plan.domain.PlanSerializer
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.domain.Settings
import com.shivamsahu.plan.domain.Slot
import com.shivamsahu.plan.domain.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class PlannerTests {

    @Test
    fun hardLimits_enforcedAcrossAllThreeLevels() {
        var doc = PlanDoc()
        val month = "2026-12"
        val week = "2026-12-07"
        val day = "2026-12-08"

        // Month outcomes: max 3
        repeat(4) { i ->
            doc = Planner.addOutcome(doc, month, "Outcome $i")
        }
        assertEquals(3, Planner.outcomesForMonth(doc, month).size)
        assertFalse(Planner.canAdd(doc, PlanLevel.OUTCOME, month))
        assertEquals(0, Planner.remaining(doc, PlanLevel.OUTCOME, month))

        // Week tasks: max 5
        repeat(6) { i ->
            doc = Planner.addWeekTask(doc, week, "Week task $i")
        }
        assertEquals(5, Planner.weekTasksForWeek(doc, week).size)
        assertFalse(Planner.canAdd(doc, PlanLevel.WEEK_TASK, week))
        assertEquals(0, Planner.remaining(doc, PlanLevel.WEEK_TASK, week))

        // Must-do: max 1
        doc = Planner.addDayItem(doc, day, "First must", DayKind.MUST, Slot("10:00", 25))
        doc = Planner.addDayItem(doc, day, "Second must", DayKind.MUST, Slot("11:00", 25))
        assertEquals(1, doc.dayItems.count { it.day == day && it.kind == DayKind.MUST })
        assertFalse(Planner.canAdd(doc, PlanLevel.DAY_ITEM, day, DayKind.MUST))

        // Nice-to-do: max 2
        doc = Planner.addDayItem(doc, day, "Nice 1", DayKind.NICE)
        assertEquals(1, Planner.remaining(doc, PlanLevel.DAY_ITEM, day, DayKind.NICE))
        doc = Planner.addDayItem(doc, day, "Nice 2", DayKind.NICE)
        doc = Planner.addDayItem(doc, day, "Nice 3", DayKind.NICE)
        assertEquals(2, doc.dayItems.count { it.day == day && it.kind == DayKind.NICE })
        assertFalse(Planner.canAdd(doc, PlanLevel.DAY_ITEM, day, DayKind.NICE))
    }

    @Test
    fun carryOver_moveToDayRespectsLimits_andLetGoDismisses() {
        val yesterday = "2026-12-07"
        val today = "2026-12-08"
        val tomorrow = "2026-12-09"

        var doc = PlanDoc()
        doc = Planner.addDayItem(doc, yesterday, "Old must", DayKind.MUST, Slot("09:00", 25), id = "m1")
        doc = Planner.addDayItem(doc, yesterday, "Old nice", DayKind.NICE, id = "n1")
        doc = Planner.addDayItem(doc, today, "Today must", DayKind.MUST, Slot("10:00", 25), id = "m2")

        val pending = Planner.pendingCarryOver(doc, today)
        assertEquals(2, pending.size)

        // Today already has a must-do -> moving m1 to today fails cleanly (unchanged)
        val afterBlockedMove = Planner.moveToDay(doc, "m1", today)
        assertEquals(yesterday, afterBlockedMove.dayItems.first { it.id == "m1" }.day)

        // Moving m1 to tomorrow succeeds and sets movedFrom
        doc = Planner.moveToDay(doc, "m1", tomorrow)
        val movedM1 = doc.dayItems.first { it.id == "m1" }
        assertEquals(tomorrow, movedM1.day)
        assertEquals(yesterday, movedM1.movedFrom)

        // Letting go n1 hides it from pending and day items, while keeping history
        doc = Planner.letGo(doc, "n1")
        assertTrue(doc.dayItems.first { it.id == "n1" }.dismissed)
        assertTrue(Planner.pendingCarryOver(doc, today).isEmpty())
        assertTrue(Planner.canAdd(doc, PlanLevel.DAY_ITEM, yesterday, DayKind.NICE))
    }

    @Test
    fun winsAndFreshStart_dependOnlyOnMustDo() {
        val mon = "2026-12-07"
        val tue = "2026-12-08"
        val week = "2026-12-07"

        var doc = PlanDoc()
        doc = Planner.addDayItem(doc, mon, "Mon must", DayKind.MUST, Slot("09:00", 25), id = "mon_m")
        doc = Planner.addDayItem(doc, mon, "Mon nice", DayKind.NICE, id = "mon_n")
        // Complete nice-to-do only -> NOT a win, and Tuesday needs fresh start
        doc = Planner.toggleDayItem(doc, "mon_n")
        assertFalse(Planner.isWin(doc, mon))
        assertTrue(Planner.needsFreshStart(doc, tue))

        // Complete must-do -> IS a win, and Tuesday does NOT need fresh start
        doc = Planner.toggleDayItem(doc, "mon_m")
        assertTrue(Planner.isWin(doc, mon))
        assertFalse(Planner.needsFreshStart(doc, tue))

        val wins = Planner.winsInWeek(doc, week)
        assertEquals(listOf(true, false, false, false, false, false, false), wins)

        // Wednesday (day after Tuesday which had no must-do at all) -> no fresh start needed
        assertFalse(Planner.needsFreshStart(doc, "2026-12-09"))
    }

    @Test
    fun monthStart_andWeeklyResetDue_behaveCorrectly() {
        var doc = PlanDoc()
        val sunday = LocalDate.of(2026, 12, 13)
        val monday = LocalDate.of(2026, 12, 14)

        assertTrue(Planner.needsMonthStart(doc, Dates.dayKey(sunday)))
        doc = Planner.addOutcome(doc, "2026-11", "Unfinished Nov", id = "nov_1")
        assertEquals(1, Planner.lastMonthUnfinishedOutcomes(doc, "2026-12-01").size)
        doc = Planner.carryForwardOutcome(doc, "nov_1", "2026-12")
        assertFalse(Planner.needsMonthStart(doc, "2026-12-01"))
        assertTrue(Planner.lastMonthUnfinishedOutcomes(doc, "2026-12-01").isEmpty())

        // On Sunday with default resetDay = 0 and next week empty -> weeklyResetDue is true
        assertTrue(Planner.weeklyResetDue(doc, sunday))
        assertFalse(Planner.weeklyResetDue(doc, monday))

        // Once next week has a task, weeklyResetDue is false
        doc = Planner.addWeekTask(doc, Dates.nextWeekKey(sunday), "Next week task")
        assertFalse(Planner.weeklyResetDue(doc, sunday))
    }

    @Test
    fun showPlanTomorrow_respectsThreshold() {
        val settings = Settings(planTomorrowAfter = "18:00")
        assertFalse(Planner.showPlanTomorrow(LocalTime.of(17, 59), settings))
        assertTrue(Planner.showPlanTomorrow(LocalTime.of(18, 0), settings))
    }

    @Test
    fun serializer_roundTripsExactly_andRejectsCorruptJson() {
        var doc = PlanDoc(
            settings = Settings(
                slotReminder = true,
                resetDay = 1,
                planTomorrowAfter = "19:30",
                theme = ThemeMode.DARK
            )
        )
        doc = Planner.addOutcome(doc, "2026-12", "Ship Plan", id = "o1", nowMillis = 100L)
        doc = Planner.addWeekTask(doc, "2026-12-07", "Build tests", outcomeId = "o1", id = "w1", nowMillis = 200L)
        doc = Planner.addDayItem(doc, "2026-12-08", "Write core", DayKind.MUST, Slot("10:00", 45), weekTaskId = "w1", id = "d1")

        val json = PlanSerializer.toJson(doc)
        val restored = PlanSerializer.fromJson(json).getOrThrow()
        assertEquals(doc, restored)

        assertTrue(PlanSerializer.fromJson("{not valid json").isFailure)
        assertTrue(PlanSerializer.fromJson("{\"version\": 99}").isFailure)
        assertTrue(PlanSerializer.fromJson("[]").isFailure)
    }
}
