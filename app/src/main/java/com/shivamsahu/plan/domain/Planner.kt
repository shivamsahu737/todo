package com.shivamsahu.plan.domain

import java.time.LocalDate
import java.util.UUID

object Planner {

    val ACCENT_OPTIONS = listOf(
        "#3B6EF5" to "Blue",
        "#10B981" to "Emerald",
        "#8B5CF6" to "Violet",
        "#F59E0B" to "Amber",
        "#EC4899" to "Rose",
        "#14B8A6" to "Teal",
        "#EF6C45" to "Coral",
        "#64748B" to "Slate"
    )

    fun scopeForTab(tab: PlannerTab): ItemScope = when (tab) {
        PlannerTab.TODAY, PlannerTab.TOMORROW -> ItemScope.DAY
        PlannerTab.WEEK -> ItemScope.WEEK
        PlannerTab.MONTH -> ItemScope.MONTH
    }

    fun periodKeyForTab(
        tab: PlannerTab,
        today: LocalDate = LocalDate.now(),
        weekStartsSunday: Boolean = false
    ): String = when (tab) {
        PlannerTab.TODAY -> Dates.dayKey(today)
        PlannerTab.TOMORROW -> Dates.dayKey(today.plusDays(1))
        PlannerTab.WEEK -> Dates.weekKey(today, weekStartsSunday)
        PlannerTab.MONTH -> Dates.monthKey(today)
    }

    fun quickMoveTargetTab(currentTab: PlannerTab): PlannerTab = when (currentTab) {
        PlannerTab.TODAY -> PlannerTab.TOMORROW
        PlannerTab.TOMORROW, PlannerTab.WEEK, PlannerTab.MONTH -> PlannerTab.TODAY
    }

    fun allItemsForTab(
        doc: PlanDoc,
        tab: PlannerTab,
        today: LocalDate = LocalDate.now()
    ): List<TodoItem> {
        val scope = scopeForTab(tab)
        val key = periodKeyForTab(tab, today, doc.settings.weekStartsSunday)
        return doc.items.filter { !it.dismissed && it.scope == scope && it.periodKey == key }
    }

    fun visibleItemsForTab(
        doc: PlanDoc,
        tab: PlannerTab,
        today: LocalDate = LocalDate.now()
    ): List<TodoItem> {
        val base = allItemsForTab(doc, tab, today).let { list ->
            if (doc.settings.hideCompleted) list.filterNot { it.done } else list
        }
        return if (doc.settings.moveDoneToBottom) {
            base.sortedWith(
                compareBy<TodoItem> { it.done }
                    .thenBy { it.order }
                    .thenBy { it.createdAt }
            )
        } else {
            base.sortedWith(
                compareBy<TodoItem> { it.order }
                    .thenBy { it.createdAt }
            )
        }
    }

    fun addItem(
        doc: PlanDoc,
        tab: PlannerTab,
        text: String,
        subtaskTexts: List<String> = emptyList(),
        today: LocalDate = LocalDate.now(),
        id: String = UUID.randomUUID().toString(),
        nowMillis: Long = System.currentTimeMillis()
    ): PlanDoc {
        val clean = text.trim()
        if (clean.isEmpty()) return doc
        val existing = allItemsForTab(doc, tab, today)
        val nextOrder = (existing.maxOfOrNull { it.order } ?: -1) + 1
        val subtasks = subtaskTexts
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { Subtask(text = it) }
        val item = TodoItem(
            id = id,
            text = clean,
            scope = scopeForTab(tab),
            periodKey = periodKeyForTab(tab, today, doc.settings.weekStartsSunday),
            order = nextOrder,
            subtasks = subtasks,
            done = false,
            doneAt = null,
            createdAt = nowMillis
        )
        return doc.copy(items = doc.items + item)
    }

    fun toggleItem(
        doc: PlanDoc,
        itemId: String,
        nowMillis: Long = System.currentTimeMillis()
    ): PlanDoc = doc.copy(
        items = doc.items.map {
            if (it.id == itemId) {
                val nextDone = !it.done
                it.copy(done = nextDone, doneAt = if (nextDone) nowMillis else null)
            } else it
        }
    )

    fun updateItemText(doc: PlanDoc, itemId: String, text: String): PlanDoc {
        val clean = text.trim()
        if (clean.isEmpty()) return doc
        return doc.copy(
            items = doc.items.map {
                if (it.id == itemId) it.copy(text = clean) else it
            }
        )
    }

    fun addSubtask(
        doc: PlanDoc,
        itemId: String,
        text: String,
        subtaskId: String = UUID.randomUUID().toString()
    ): PlanDoc {
        val clean = text.trim()
        if (clean.isEmpty()) return doc
        return doc.copy(
            items = doc.items.map { item ->
                if (item.id == itemId) {
                    val nextSubtasks = item.subtasks + Subtask(id = subtaskId, text = clean, done = false)
                    item.copy(
                        subtasks = nextSubtasks,
                        done = false,
                        doneAt = null
                    )
                } else item
            }
        )
    }

    fun toggleSubtask(
        doc: PlanDoc,
        itemId: String,
        subtaskId: String,
        nowMillis: Long = System.currentTimeMillis()
    ): PlanDoc = doc.copy(
        items = doc.items.map { item ->
            if (item.id == itemId) {
                val nextSubtasks = item.subtasks.map { sub ->
                    if (sub.id == subtaskId) sub.copy(done = !sub.done) else sub
                }
                val allDone = nextSubtasks.isNotEmpty() && nextSubtasks.all { it.done }
                item.copy(
                    subtasks = nextSubtasks,
                    done = allDone,
                    doneAt = if (allDone) (item.doneAt ?: nowMillis) else null
                )
            } else item
        }
    )

    fun updateSubtaskText(
        doc: PlanDoc,
        itemId: String,
        subtaskId: String,
        text: String
    ): PlanDoc {
        val clean = text.trim()
        if (clean.isEmpty()) return doc
        return doc.copy(
            items = doc.items.map { item ->
                if (item.id == itemId) {
                    item.copy(subtasks = item.subtasks.map { sub ->
                        if (sub.id == subtaskId) sub.copy(text = clean) else sub
                    })
                } else item
            }
        )
    }

    fun deleteSubtask(
        doc: PlanDoc,
        itemId: String,
        subtaskId: String,
        nowMillis: Long = System.currentTimeMillis()
    ): PlanDoc = doc.copy(
        items = doc.items.map { item ->
            if (item.id == itemId) {
                val nextSubtasks = item.subtasks.filterNot { it.id == subtaskId }
                val nextDone = if (nextSubtasks.isEmpty()) item.done else nextSubtasks.all { it.done }
                item.copy(
                    subtasks = nextSubtasks,
                    done = nextDone,
                    doneAt = if (nextDone) (item.doneAt ?: nowMillis) else null
                )
            } else item
        }
    )

    fun moveItemToTab(
        doc: PlanDoc,
        itemId: String,
        targetTab: PlannerTab,
        today: LocalDate = LocalDate.now()
    ): PlanDoc {
        val targetScope = scopeForTab(targetTab)
        val targetKey = periodKeyForTab(targetTab, today, doc.settings.weekStartsSunday)
        val nextOrder = (allItemsForTab(doc, targetTab, today).maxOfOrNull { it.order } ?: -1) + 1
        return doc.copy(
            items = doc.items.map {
                if (it.id == itemId) {
                    it.copy(
                        scope = targetScope,
                        periodKey = targetKey,
                        order = nextOrder,
                        dismissed = false
                    )
                } else it
            }
        )
    }

    fun reorderVisibleItems(
        doc: PlanDoc,
        tab: PlannerTab,
        orderedIds: List<String>,
        today: LocalDate = LocalDate.now()
    ): PlanDoc {
        val orderMap = orderedIds.withIndex().associate { (index, id) -> id to index }
        val scope = scopeForTab(tab)
        val key = periodKeyForTab(tab, today, doc.settings.weekStartsSunday)
        return doc.copy(
            items = doc.items.map { item ->
                if (item.scope == scope && item.periodKey == key && item.id in orderMap) {
                    item.copy(order = orderMap.getValue(item.id))
                } else {
                    item
                }
            }
        )
    }

    fun shiftItemOrder(
        doc: PlanDoc,
        tab: PlannerTab,
        itemId: String,
        delta: Int,
        today: LocalDate = LocalDate.now()
    ): PlanDoc {
        val visible = visibleItemsForTab(doc, tab, today)
        val idx = visible.indexOfFirst { it.id == itemId }
        if (idx == -1) return doc
        val targetIdx = (idx + delta).coerceIn(0, visible.lastIndex)
        if (idx == targetIdx) return doc

        val reordered = visible.toMutableList()
        val moved = reordered.removeAt(idx)
        reordered.add(targetIdx, moved)
        return reorderVisibleItems(doc, tab, reordered.map { it.id }, today)
    }

    fun restoreItem(doc: PlanDoc, item: TodoItem): PlanDoc {
        if (doc.items.any { it.id == item.id }) return doc
        return doc.copy(items = doc.items + item)
    }

    fun deleteItem(doc: PlanDoc, itemId: String): PlanDoc =
        doc.copy(items = doc.items.filterNot { it.id == itemId })

    fun clearDone(
        doc: PlanDoc,
        tab: PlannerTab,
        today: LocalDate = LocalDate.now()
    ): PlanDoc {
        val scope = scopeForTab(tab)
        val key = periodKeyForTab(tab, today, doc.settings.weekStartsSunday)
        return doc.copy(
            items = doc.items.filterNot { it.scope == scope && it.periodKey == key && it.done }
        )
    }

    fun yesterdayUnchecked(
        doc: PlanDoc,
        today: LocalDate = LocalDate.now()
    ): List<TodoItem> {
        val yesterdayKey = Dates.dayKey(today.minusDays(1))
        return doc.items.filter {
            !it.dismissed && !it.done && it.scope == ItemScope.DAY && it.periodKey == yesterdayKey
        }.sortedWith(compareBy<TodoItem> { it.order }.thenBy { it.createdAt })
    }

    fun bringYesterdayToToday(
        doc: PlanDoc,
        today: LocalDate = LocalDate.now()
    ): PlanDoc {
        val yesterdayKey = Dates.dayKey(today.minusDays(1))
        val todayKey = Dates.dayKey(today)
        var nextOrder = (allItemsForTab(doc, PlannerTab.TODAY, today).maxOfOrNull { it.order } ?: -1) + 1
        return doc.copy(
            items = doc.items.map {
                if (!it.dismissed && !it.done && it.scope == ItemScope.DAY && it.periodKey == yesterdayKey) {
                    it.copy(periodKey = todayKey, order = nextOrder++)
                } else it
            }
        )
    }

    fun dismissYesterday(
        doc: PlanDoc,
        today: LocalDate = LocalDate.now()
    ): PlanDoc {
        val yesterdayKey = Dates.dayKey(today.minusDays(1))
        return doc.copy(
            items = doc.items.map {
                if (!it.done && it.scope == ItemScope.DAY && it.periodKey == yesterdayKey) {
                    it.copy(dismissed = true)
                } else it
            }
        )
    }

    fun updateSettings(doc: PlanDoc, settings: Settings): PlanDoc {
        val cleanTime = if (Dates.parseTime(settings.reminderTime) != null) {
            settings.reminderTime
        } else {
            "21:00"
        }
        val cleanAccent = ACCENT_OPTIONS.firstOrNull {
            it.first.equals(settings.accentHex, ignoreCase = true)
        }?.first ?: "#3B6EF5"
        return doc.copy(
            settings = settings.copy(
                reminderTime = cleanTime,
                accentHex = cleanAccent
            )
        )
    }
}
