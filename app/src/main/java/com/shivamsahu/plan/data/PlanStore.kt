package com.shivamsahu.plan.data

import android.content.Context
import android.content.SharedPreferences
import com.shivamsahu.plan.domain.DayItem
import com.shivamsahu.plan.domain.DayKey
import com.shivamsahu.plan.domain.DayKind
import com.shivamsahu.plan.domain.MonthKey
import com.shivamsahu.plan.domain.PlanDoc
import com.shivamsahu.plan.domain.PlanId
import com.shivamsahu.plan.domain.PlanSerializer
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.domain.Settings
import com.shivamsahu.plan.domain.Slot
import com.shivamsahu.plan.domain.WeekKey
import com.shivamsahu.plan.notifications.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PlanStore(
    context: Context,
    private val notificationHelper: NotificationHelper = NotificationHelper(context.applicationContext)
) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _doc = MutableStateFlow(load())
    val doc: StateFlow<PlanDoc> = _doc.asStateFlow()

    init {
        notificationHelper.ensureChannel()
        notificationHelper.syncAll(_doc.value)
    }

    private fun load(): PlanDoc {
        val raw = prefs.getString(KEY_DOC, null) ?: return PlanDoc()
        return PlanSerializer.fromJson(raw).getOrElse {
            val corruptKey = "$KEY_CORRUPT_PREFIX${System.currentTimeMillis()}"
            prefs.edit().putString(corruptKey, raw).remove(KEY_DOC).apply()
            PlanDoc()
        }
    }

    private fun commit(nextDoc: PlanDoc) {
        if (nextDoc == _doc.value) return
        _doc.value = nextDoc
        prefs.edit().putString(KEY_DOC, PlanSerializer.toJson(nextDoc)).apply()
        notificationHelper.syncAll(nextDoc)
    }

    fun update(transform: (PlanDoc) -> PlanDoc) {
        commit(transform(_doc.value))
    }

    fun addOutcome(month: MonthKey, text: String, carriedFrom: MonthKey? = null) =
        update { Planner.addOutcome(it, month, text, carriedFrom) }

    fun toggleOutcome(id: PlanId) =
        update { Planner.toggleOutcome(it, id) }

    fun updateOutcome(id: PlanId, text: String) =
        update { Planner.updateOutcome(it, id, text) }

    fun deleteOutcome(id: PlanId) =
        update { Planner.deleteOutcome(it, id) }

    fun carryForwardOutcome(id: PlanId, targetMonth: MonthKey) =
        update { Planner.carryForwardOutcome(it, id, targetMonth) }

    fun addWeekTask(week: WeekKey, text: String, outcomeId: PlanId? = null) =
        update { Planner.addWeekTask(it, week, text, outcomeId) }

    fun toggleWeekTask(id: PlanId) =
        update { Planner.toggleWeekTask(it, id) }

    fun updateWeekTask(id: PlanId, text: String, outcomeId: PlanId?) =
        update { Planner.updateWeekTask(it, id, text, outcomeId) }

    fun deleteWeekTask(id: PlanId) =
        update { Planner.deleteWeekTask(it, id) }

    fun carryForwardWeekTask(id: PlanId, targetWeek: WeekKey) =
        update { Planner.carryForwardWeekTask(it, id, targetWeek) }

    fun addDayItem(
        day: DayKey,
        text: String,
        kind: DayKind,
        slot: Slot? = null,
        weekTaskId: PlanId? = null
    ) = update { Planner.addDayItem(it, day, text, kind, slot, weekTaskId) }

    fun setDayPlan(
        day: DayKey,
        mustText: String,
        mustSlot: Slot,
        mustWeekTaskId: PlanId? = null,
        niceTexts: List<String> = emptyList()
    ) = update { Planner.setDayPlan(it, day, mustText, mustSlot, mustWeekTaskId, niceTexts) }

    fun toggleDayItem(id: PlanId) =
        update { Planner.toggleDayItem(it, id) }

    fun updateDayItem(id: PlanId, text: String, slot: Slot? = null) =
        update { Planner.updateDayItem(it, id, text, slot) }

    fun deleteDayItem(id: PlanId) =
        update { Planner.deleteDayItem(it, id) }

    fun moveToDay(itemId: PlanId, targetDay: DayKey) =
        update { Planner.moveToDay(it, itemId, targetDay) }

    fun letGo(itemId: PlanId) =
        update { Planner.letGo(it, itemId) }

    fun updateSettings(settings: Settings) =
        update { Planner.updateSettings(it, settings) }

    fun exportJson(): String = PlanSerializer.toJson(_doc.value)

    fun importJson(json: String): Result<PlanDoc> =
        PlanSerializer.fromJson(json).onSuccess { restored ->
            _doc.value = restored
            prefs.edit().putString(KEY_DOC, PlanSerializer.toJson(restored)).apply()
            notificationHelper.syncAll(restored)
        }

    companion object {
        private const val PREFS_NAME = "plan_storage"
        const val KEY_DOC = "plan:v1"
        const val KEY_CORRUPT_PREFIX = "plan:corrupt:"
    }
}
