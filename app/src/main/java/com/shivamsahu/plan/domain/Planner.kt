package com.shivamsahu.plan.domain

import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

object Limits {
    const val OUTCOMES = 3
    const val WEEK_TASKS = 5
    const val MUST = 1
    const val NICE = 2
}

enum class PlanLevel {
    OUTCOME,
    WEEK_TASK,
    DAY_ITEM
}

object Planner {
    val ALLOWED_SLOT_MINUTES = listOf(15, 25, 45, 60)
    const val DEFAULT_SLOT_MINUTES = 25

    fun sanitizeSlotMinutes(minutes: Int): Int =
        if (minutes in ALLOWED_SLOT_MINUTES) minutes else DEFAULT_SLOT_MINUTES

    fun outcomesForMonth(doc: PlanDoc, month: MonthKey): List<Outcome> =
        doc.outcomes.filter { it.month == month }

    fun weekTasksForWeek(doc: PlanDoc, week: WeekKey): List<WeekTask> =
        doc.weekTasks.filter { it.week == week }

    fun dayItemsForDay(doc: PlanDoc, day: DayKey): List<DayItem> =
        doc.dayItems.filter { it.day == day && !it.dismissed }

    fun mustDoForDay(doc: PlanDoc, day: DayKey): DayItem? =
        dayItemsForDay(doc, day).firstOrNull { it.kind == DayKind.MUST }

    fun niceDosForDay(doc: PlanDoc, day: DayKey): List<DayItem> =
        dayItemsForDay(doc, day).filter { it.kind == DayKind.NICE }

    fun canAdd(doc: PlanDoc, level: PlanLevel, key: String, kind: DayKind? = null): Boolean =
        remaining(doc, level, key, kind) > 0

    fun remaining(doc: PlanDoc, level: PlanLevel, key: String, kind: DayKind? = null): Int =
        when (level) {
            PlanLevel.OUTCOME -> (Limits.OUTCOMES - outcomesForMonth(doc, key).size).coerceAtLeast(0)
            PlanLevel.WEEK_TASK -> (Limits.WEEK_TASKS - weekTasksForWeek(doc, key).size).coerceAtLeast(0)
            PlanLevel.DAY_ITEM -> {
                val targetKind = kind ?: DayKind.NICE
                val limit = if (targetKind == DayKind.MUST) Limits.MUST else Limits.NICE
                val count = dayItemsForDay(doc, key).count { it.kind == targetKind }
                (limit - count).coerceAtLeast(0)
            }
        }

    fun addOutcome(
        doc: PlanDoc,
        month: MonthKey,
        text: String,
        carriedFrom: MonthKey? = null,
        id: PlanId = UUID.randomUUID().toString(),
        nowMillis: Long = System.currentTimeMillis()
    ): PlanDoc {
        val clean = text.trim()
        if (clean.isEmpty() || !canAdd(doc, PlanLevel.OUTCOME, month)) return doc
        val outcome = Outcome(
            id = id,
            month = month,
            text = clean,
            done = false,
            createdAt = nowMillis,
            carriedFrom = carriedFrom
        )
        return doc.copy(outcomes = doc.outcomes + outcome)
    }

    fun toggleOutcome(doc: PlanDoc, outcomeId: PlanId): PlanDoc =
        doc.copy(outcomes = doc.outcomes.map {
            if (it.id == outcomeId) it.copy(done = !it.done) else it
        })

    fun updateOutcome(doc: PlanDoc, outcomeId: PlanId, text: String): PlanDoc {
        val clean = text.trim()
        if (clean.isEmpty()) return doc
        return doc.copy(outcomes = doc.outcomes.map {
            if (it.id == outcomeId) it.copy(text = clean) else it
        })
    }

    fun deleteOutcome(doc: PlanDoc, outcomeId: PlanId): PlanDoc =
        doc.copy(
            outcomes = doc.outcomes.filterNot { it.id == outcomeId },
            weekTasks = doc.weekTasks.map {
                if (it.outcomeId == outcomeId) it.copy(outcomeId = null) else it
            }
        )

    fun addWeekTask(
        doc: PlanDoc,
        week: WeekKey,
        text: String,
        outcomeId: PlanId? = null,
        carriedFrom: WeekKey? = null,
        id: PlanId = UUID.randomUUID().toString(),
        nowMillis: Long = System.currentTimeMillis()
    ): PlanDoc {
        val clean = text.trim()
        if (clean.isEmpty() || !canAdd(doc, PlanLevel.WEEK_TASK, week)) return doc
        val validOutcomeId = outcomeId?.takeIf { idCandidate ->
            doc.outcomes.any { it.id == idCandidate }
        }
        val task = WeekTask(
            id = id,
            week = week,
            text = clean,
            outcomeId = validOutcomeId,
            done = false,
            createdAt = nowMillis,
            carriedFrom = carriedFrom
        )
        return doc.copy(weekTasks = doc.weekTasks + task)
    }

    fun toggleWeekTask(doc: PlanDoc, taskId: PlanId): PlanDoc =
        doc.copy(weekTasks = doc.weekTasks.map {
            if (it.id == taskId) it.copy(done = !it.done) else it
        })

    fun updateWeekTask(
        doc: PlanDoc,
        taskId: PlanId,
        text: String,
        outcomeId: PlanId?
    ): PlanDoc {
        val clean = text.trim()
        if (clean.isEmpty()) return doc
        val validOutcomeId = outcomeId?.takeIf { idCandidate ->
            doc.outcomes.any { it.id == idCandidate }
        }
        return doc.copy(weekTasks = doc.weekTasks.map {
            if (it.id == taskId) it.copy(text = clean, outcomeId = validOutcomeId) else it
        })
    }

    fun deleteWeekTask(doc: PlanDoc, taskId: PlanId): PlanDoc =
        doc.copy(
            weekTasks = doc.weekTasks.filterNot { it.id == taskId },
            dayItems = doc.dayItems.map {
                if (it.weekTaskId == taskId) it.copy(weekTaskId = null) else it
            }
        )

    fun addDayItem(
        doc: PlanDoc,
        day: DayKey,
        text: String,
        kind: DayKind,
        slot: Slot? = null,
        weekTaskId: PlanId? = null,
        id: PlanId = UUID.randomUUID().toString()
    ): PlanDoc {
        val clean = text.trim()
        if (clean.isEmpty() || !canAdd(doc, PlanLevel.DAY_ITEM, day, kind)) return doc
        val normalizedSlot = if (kind == DayKind.MUST && slot != null) {
            Slot(start = slot.start, minutes = sanitizeSlotMinutes(slot.minutes))
        } else {
            null
        }
        val item = DayItem(
            id = id,
            day = day,
            text = clean,
            kind = kind,
            slot = normalizedSlot,
            weekTaskId = weekTaskId,
            done = false,
            doneAt = null,
            dismissed = false
        )
        return doc.copy(dayItems = doc.dayItems + item)
    }

    /**
     * Replaces or creates the must-do for [day] (used by Plan Tomorrow).
     * Also preserves existing non-dismissed nice-dos or replaces nice-dos when explicitly provided.
     */
    fun setDayPlan(
        doc: PlanDoc,
        day: DayKey,
        mustText: String,
        mustSlot: Slot,
        mustWeekTaskId: PlanId? = null,
        niceTexts: List<String> = emptyList()
    ): PlanDoc {
        val cleanMust = mustText.trim()
        if (cleanMust.isEmpty()) return doc

        val existingMust = mustDoForDay(doc, day)
        val sanitizedSlot = Slot(
            start = mustSlot.start,
            minutes = sanitizeSlotMinutes(mustSlot.minutes)
        )
        var nextDoc = if (existingMust != null) {
            doc.copy(dayItems = doc.dayItems.map {
                if (it.id == existingMust.id) {
                    it.copy(
                        text = cleanMust,
                        slot = sanitizedSlot,
                        weekTaskId = mustWeekTaskId,
                        done = false,
                        doneAt = null
                    )
                } else it
            })
        } else {
            addDayItem(
                doc = doc,
                day = day,
                text = cleanMust,
                kind = DayKind.MUST,
                slot = sanitizedSlot,
                weekTaskId = mustWeekTaskId
            )
        }

        for (nice in niceTexts) {
            val cleanNice = nice.trim()
            if (cleanNice.isNotEmpty() && canAdd(nextDoc, PlanLevel.DAY_ITEM, day, DayKind.NICE)) {
                nextDoc = addDayItem(
                    doc = nextDoc,
                    day = day,
                    text = cleanNice,
                    kind = DayKind.NICE
                )
            }
        }
        return nextDoc
    }

    fun toggleDayItem(
        doc: PlanDoc,
        itemId: PlanId,
        nowMillis: Long = System.currentTimeMillis()
    ): PlanDoc =
        doc.copy(dayItems = doc.dayItems.map {
            if (it.id == itemId) {
                val nextDone = !it.done
                it.copy(done = nextDone, doneAt = if (nextDone) nowMillis else null)
            } else it
        })

    fun updateDayItem(
        doc: PlanDoc,
        itemId: PlanId,
        text: String,
        slot: Slot? = null
    ): PlanDoc {
        val clean = text.trim()
        if (clean.isEmpty()) return doc
        return doc.copy(dayItems = doc.dayItems.map { item ->
            if (item.id == itemId) {
                val nextSlot = if (item.kind == DayKind.MUST && slot != null) {
                    Slot(slot.start, sanitizeSlotMinutes(slot.minutes))
                } else {
                    item.slot
                }
                item.copy(text = clean, slot = nextSlot)
            } else item
        })
    }

    fun deleteDayItem(doc: PlanDoc, itemId: PlanId): PlanDoc =
        doc.copy(dayItems = doc.dayItems.filterNot { it.id == itemId })

    fun pendingCarryOver(doc: PlanDoc, today: DayKey): List<DayItem> =
        doc.dayItems
            .filter { it.day < today && !it.done && !it.dismissed }
            .sortedWith(
                compareByDescending<DayItem> { it.day }
                    .thenBy { if (it.kind == DayKind.MUST) 0 else 1 }
            )

    fun moveToDay(doc: PlanDoc, itemId: PlanId, targetDay: DayKey): PlanDoc {
        val item = doc.dayItems.firstOrNull { it.id == itemId && !it.dismissed } ?: return doc
        if (item.day == targetDay) return doc
        if (!canAdd(doc, PlanLevel.DAY_ITEM, targetDay, item.kind)) return doc
        return doc.copy(dayItems = doc.dayItems.map {
            if (it.id == itemId) {
                it.copy(
                    day = targetDay,
                    movedFrom = it.movedFrom ?: it.day,
                    dismissed = false
                )
            } else it
        })
    }

    fun letGo(doc: PlanDoc, itemId: PlanId): PlanDoc =
        doc.copy(dayItems = doc.dayItems.map {
            if (it.id == itemId) it.copy(dismissed = true) else it
        })

    fun isWin(doc: PlanDoc, day: DayKey): Boolean =
        doc.dayItems.any { it.day == day && it.kind == DayKind.MUST && !it.dismissed && it.done }

    fun winsInWeek(doc: PlanDoc, week: WeekKey): List<Boolean> =
        Dates.weekDays(week).map { isWin(doc, Dates.dayKey(it)) }

    fun needsFreshStart(doc: PlanDoc, today: DayKey): Boolean {
        val yesterday = Dates.addDays(today, -1)
        val yesterdayHadMust = doc.dayItems.any {
            it.day == yesterday && it.kind == DayKind.MUST && !it.dismissed
        }
        return yesterdayHadMust && !isWin(doc, yesterday)
    }

    fun needsMonthStart(doc: PlanDoc, today: DayKey): Boolean {
        val currentMonth = Dates.monthKeyFromDay(today)
        return doc.outcomes.none { it.month == currentMonth }
    }

    fun lastMonthUnfinishedOutcomes(doc: PlanDoc, today: DayKey): List<Outcome> {
        val currentMonth = Dates.monthKeyFromDay(today)
        val prevMonth = Dates.prevMonthKey(currentMonth)
        val alreadyCarriedTexts = outcomesForMonth(doc, currentMonth)
            .filter { it.carriedFrom == prevMonth }
            .map { it.text }
            .toSet()
        return outcomesForMonth(doc, prevMonth)
            .filter { !it.done && it.text !in alreadyCarriedTexts }
    }

    fun carryForwardOutcome(doc: PlanDoc, outcomeId: PlanId, targetMonth: MonthKey): PlanDoc {
        val source = doc.outcomes.firstOrNull { it.id == outcomeId } ?: return doc
        return addOutcome(doc, targetMonth, source.text, carriedFrom = source.month)
    }

    fun resetTargetWeekKey(today: LocalDate, resetDay: Int): WeekKey {
        // Sunday (0) or Saturday (6) plans the upcoming week starting Monday;
        // Monday..Friday plans the current week.
        return if (resetDay == 0 || resetDay == 6) {
            Dates.nextWeekKey(today)
        } else {
            Dates.weekKey(today)
        }
    }

    fun weeklyResetDue(doc: PlanDoc, today: LocalDate): Boolean {
        if (Dates.dayOfWeekIndex(today) != doc.settings.resetDay) return false
        val targetWeek = resetTargetWeekKey(today, doc.settings.resetDay)
        return weekTasksForWeek(doc, targetWeek).isEmpty()
    }

    fun lastWeekUnfinishedTasks(doc: PlanDoc, targetWeek: WeekKey): List<WeekTask> {
        val prevWeek = Dates.prevWeekKey(targetWeek)
        val alreadyCarriedTexts = weekTasksForWeek(doc, targetWeek)
            .filter { it.carriedFrom == prevWeek }
            .map { it.text }
            .toSet()
        return weekTasksForWeek(doc, prevWeek)
            .filter { !it.done && it.text !in alreadyCarriedTexts }
    }

    fun carryForwardWeekTask(doc: PlanDoc, taskId: PlanId, targetWeek: WeekKey): PlanDoc {
        val source = doc.weekTasks.firstOrNull { it.id == taskId } ?: return doc
        return addWeekTask(
            doc = doc,
            week = targetWeek,
            text = source.text,
            outcomeId = source.outcomeId,
            carriedFrom = source.week
        )
    }

    fun showPlanTomorrow(now: LocalTime, settings: Settings): Boolean =
        Dates.isAfterTime(now, settings.planTomorrowAfter)

    fun updateSettings(doc: PlanDoc, settings: Settings): PlanDoc {
        val cleanReset = settings.resetDay.coerceIn(0, 6)
        val cleanEveningTime = if (Dates.parseTime(settings.eveningReminder.time) != null) {
            settings.eveningReminder.time
        } else {
            "21:00"
        }
        val cleanPlanAfter = if (Dates.parseTime(settings.planTomorrowAfter) != null) {
            settings.planTomorrowAfter
        } else {
            "18:00"
        }
        return doc.copy(
            settings = settings.copy(
                eveningReminder = settings.eveningReminder.copy(time = cleanEveningTime),
                resetDay = cleanReset,
                planTomorrowAfter = cleanPlanAfter
            )
        )
    }
}
