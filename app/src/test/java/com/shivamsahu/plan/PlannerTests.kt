package com.shivamsahu.plan

import com.shivamsahu.plan.domain.CheckboxStyle
import com.shivamsahu.plan.domain.ListDensity
import com.shivamsahu.plan.domain.PlanDoc
import com.shivamsahu.plan.domain.PlanSerializer
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.domain.PlannerTab
import com.shivamsahu.plan.domain.Settings
import com.shivamsahu.plan.domain.TextSize
import com.shivamsahu.plan.domain.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PlannerTests {

    private val today = LocalDate.of(2026, 12, 8)

    @Test
    fun unlimitedCheckboxes_canBeAddedAcrossAllFourTabs() {
        var doc = PlanDoc()
        repeat(10) { i -> doc = Planner.addItem(doc, PlannerTab.TODAY, "Today $i", today = today) }
        repeat(6) { i -> doc = Planner.addItem(doc, PlannerTab.TOMORROW, "Tomorrow $i", today = today) }
        repeat(8) { i -> doc = Planner.addItem(doc, PlannerTab.WEEK, "Week $i", today = today) }
        repeat(7) { i -> doc = Planner.addItem(doc, PlannerTab.MONTH, "Month $i", today = today) }

        assertEquals(10, Planner.visibleItemsForTab(doc, PlannerTab.TODAY, today).size)
        assertEquals(6, Planner.visibleItemsForTab(doc, PlannerTab.TOMORROW, today).size)
        assertEquals(8, Planner.visibleItemsForTab(doc, PlannerTab.WEEK, today).size)
        assertEquals(7, Planner.visibleItemsForTab(doc, PlannerTab.MONTH, today).size)
    }

    @Test
    fun tomorrowBecomesToday_nextDay() {
        var doc = PlanDoc()
        doc = Planner.addItem(doc, PlannerTab.TOMORROW, "Call Alex", today = today, id = "t1")
        assertEquals(0, Planner.visibleItemsForTab(doc, PlannerTab.TODAY, today).size)
        assertEquals(1, Planner.visibleItemsForTab(doc, PlannerTab.TOMORROW, today).size)

        val nextDay = today.plusDays(1)
        val nextDayItems = Planner.visibleItemsForTab(doc, PlannerTab.TODAY, nextDay)
        assertEquals(1, nextDayItems.size)
        assertEquals("Call Alex", nextDayItems.first().text)
    }

    @Test
    fun reorderAndShiftOrder_updatesItemOrder() {
        var doc = PlanDoc()
        doc = Planner.addItem(doc, PlannerTab.TODAY, "First", today = today, id = "1")
        doc = Planner.addItem(doc, PlannerTab.TODAY, "Second", today = today, id = "2")
        doc = Planner.addItem(doc, PlannerTab.TODAY, "Third", today = today, id = "3")

        assertEquals(listOf("1", "2", "3"), Planner.visibleItemsForTab(doc, PlannerTab.TODAY, today).map { it.id })

        doc = Planner.shiftItemOrder(doc, PlannerTab.TODAY, "3", -1, today)
        assertEquals(listOf("1", "3", "2"), Planner.visibleItemsForTab(doc, PlannerTab.TODAY, today).map { it.id })

        doc = Planner.reorderVisibleItems(doc, PlannerTab.TODAY, listOf("2", "1", "3"), today)
        assertEquals(listOf("2", "1", "3"), Planner.visibleItemsForTab(doc, PlannerTab.TODAY, today).map { it.id })
    }

    @Test
    fun sorting_doneBottom_andHideCompletedRespected() {
        var doc = PlanDoc()
        doc = Planner.addItem(doc, PlannerTab.TODAY, "First", today = today, id = "1", nowMillis = 10L)
        doc = Planner.addItem(doc, PlannerTab.TODAY, "Second", today = today, id = "2", nowMillis = 20L)
        doc = Planner.addItem(doc, PlannerTab.TODAY, "Third", today = today, id = "3", nowMillis = 30L)
        doc = Planner.toggleItem(doc, "1")

        val sorted = Planner.visibleItemsForTab(doc, PlannerTab.TODAY, today)
        assertEquals(listOf("2", "3", "1"), sorted.map { it.id })

        doc = Planner.updateSettings(doc, doc.settings.copy(hideCompleted = true))
        val hiddenDone = Planner.visibleItemsForTab(doc, PlannerTab.TODAY, today)
        assertEquals(listOf("2", "3"), hiddenDone.map { it.id })
    }

    @Test
    fun moveBetweenBuckets_andYesterdayCarryOver() {
        val yesterday = today.minusDays(1)
        var doc = PlanDoc()
        doc = Planner.addItem(doc, PlannerTab.TODAY, "Yesterday task", today = yesterday, id = "y1")
        doc = Planner.addItem(doc, PlannerTab.TOMORROW, "Move me", today = today, id = "m1")

        assertEquals(1, Planner.yesterdayUnchecked(doc, today).size)
        doc = Planner.bringYesterdayToToday(doc, today)
        assertEquals(0, Planner.yesterdayUnchecked(doc, today).size)
        assertTrue(Planner.visibleItemsForTab(doc, PlannerTab.TODAY, today).any { it.id == "y1" })

        doc = Planner.moveItemToTab(doc, "m1", PlannerTab.MONTH, today)
        assertFalse(Planner.visibleItemsForTab(doc, PlannerTab.TOMORROW, today).any { it.id == "m1" })
        assertTrue(Planner.visibleItemsForTab(doc, PlannerTab.MONTH, today).any { it.id == "m1" })
    }

    @Test
    fun serializer_roundTripsV2_andMigratesV1() {
        var doc = PlanDoc(
            settings = Settings(
                theme = ThemeMode.BLACK,
                accentHex = "#10B981",
                checkboxStyle = CheckboxStyle.SQUARE,
                density = ListDensity.COMPACT,
                textSize = TextSize.LARGE,
                weekStartsSunday = true,
                defaultTab = PlannerTab.WEEK,
                moveDoneToBottom = false,
                hideCompleted = true,
                strikethroughDone = false,
                showProgress = false,
                reminderOn = true,
                reminderTime = "20:30"
            )
        )
        doc = Planner.addItem(doc, PlannerTab.TODAY, "Write code", today = today, id = "i1", nowMillis = 123L)
        doc = Planner.addSubtask(doc, "i1", "Tests", subtaskId = "s1")
        val restored = PlanSerializer.fromJson(PlanSerializer.toJson(doc)).getOrThrow()
        assertEquals(doc, restored)

        // Ensure v2 JSON without "subtasks" field deserializes safely to emptyList()
        val legacyV2 = """
            {
              "version": 2,
              "items": [{"id": "x1", "text": "Legacy v2", "scope": "day", "periodKey": "2026-12-08", "done": false}]
            }
        """.trimIndent()
        val parsedLegacy = PlanSerializer.fromJson(legacyV2).getOrThrow()
        assertEquals(0, parsedLegacy.items.first().subtasks.size)

        val v1Json = """
            {
              "version": 1,
              "outcomes": [{"id": "o1", "month": "2026-12", "text": "Finish app", "done": false, "createdAt": 1}],
              "weekTasks": [{"id": "w1", "week": "2026-12-07", "text": "Ship APK", "done": true, "createdAt": 2}],
              "dayItems": [{"id": "d1", "day": "2026-12-08", "text": "Test on phone", "kind": "must", "done": false}]
            }
        """.trimIndent()
        val migrated = PlanSerializer.fromJson(v1Json).getOrThrow()
        assertEquals(2, migrated.version)
        assertEquals(3, migrated.items.size)
        assertTrue(PlanSerializer.fromJson("{bad").isFailure)
    }

    @Test
    fun subtasks_autoCompleteParentWhenAllDone_andUncompleteWhenUnchecked() {
        var doc = PlanDoc()
        doc = Planner.addItem(
            doc = doc,
            tab = PlannerTab.TODAY,
            text = "Ship release",
            subtaskTexts = listOf("Write code", "Run tests"),
            today = today,
            id = "p1"
        )
        val created = doc.items.first()
        assertEquals(2, created.subtasks.size)
        assertFalse(created.done)

        val s1 = created.subtasks[0].id
        val s2 = created.subtasks[1].id

        doc = Planner.toggleSubtask(doc, "p1", s1)
        assertFalse(doc.items.first().done)

        // Checking the last subtask auto-completes parent
        doc = Planner.toggleSubtask(doc, "p1", s2)
        assertTrue(doc.items.first().done)

        // Unchecking a subtask un-completes parent
        doc = Planner.toggleSubtask(doc, "p1", s1)
        assertFalse(doc.items.first().done)

        // Adding a new subtask while done also keeps parent open
        doc = Planner.toggleSubtask(doc, "p1", s1)
        assertTrue(doc.items.first().done)
        doc = Planner.addSubtask(doc, "p1", "Verify APK", subtaskId = "s3")
        assertFalse(doc.items.first().done)

        // Deleting the only unchecked subtask auto-completes parent again
        doc = Planner.deleteSubtask(doc, "p1", "s3")
        assertTrue(doc.items.first().done)
    }
}
