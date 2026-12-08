package com.shivamsahu.plan.data

import android.content.Context
import android.content.SharedPreferences
import com.shivamsahu.plan.domain.PlanDoc
import com.shivamsahu.plan.domain.PlanSerializer
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.domain.PlannerTab
import com.shivamsahu.plan.domain.Settings
import com.shivamsahu.plan.domain.TodoItem
import com.shivamsahu.plan.notifications.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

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
        notificationHelper.syncReminder(_doc.value.settings)
    }

    private fun load(): PlanDoc {
        val raw = prefs.getString(KEY_DOC_V2, null)
            ?: prefs.getString(KEY_DOC_V1, null)
            ?: return PlanDoc()
        return PlanSerializer.fromJson(raw).getOrElse {
            val corruptKey = "$KEY_CORRUPT_PREFIX${System.currentTimeMillis()}"
            prefs.edit()
                .putString(corruptKey, raw)
                .remove(KEY_DOC_V2)
                .remove(KEY_DOC_V1)
                .apply()
            PlanDoc()
        }
    }

    private fun commit(nextDoc: PlanDoc) {
        if (nextDoc == _doc.value) return
        _doc.value = nextDoc
        prefs.edit().putString(KEY_DOC_V2, PlanSerializer.toJson(nextDoc)).apply()
        notificationHelper.syncReminder(nextDoc.settings)
    }

    fun update(transform: (PlanDoc) -> PlanDoc) {
        commit(transform(_doc.value))
    }

    fun addItem(
        tab: PlannerTab,
        text: String,
        subtaskTexts: List<String> = emptyList(),
        today: LocalDate = LocalDate.now()
    ) = update { Planner.addItem(it, tab, text, subtaskTexts, today) }

    fun toggleItem(id: String) =
        update { Planner.toggleItem(it, id) }

    fun updateItemText(id: String, text: String) =
        update { Planner.updateItemText(it, id, text) }

    fun addSubtask(itemId: String, text: String) =
        update { Planner.addSubtask(it, itemId, text) }

    fun toggleSubtask(itemId: String, subtaskId: String) =
        update { Planner.toggleSubtask(it, itemId, subtaskId) }

    fun updateSubtaskText(itemId: String, subtaskId: String, text: String) =
        update { Planner.updateSubtaskText(it, itemId, subtaskId, text) }

    fun deleteSubtask(itemId: String, subtaskId: String) =
        update { Planner.deleteSubtask(it, itemId, subtaskId) }

    fun moveItemToTab(id: String, targetTab: PlannerTab, today: LocalDate = LocalDate.now()) =
        update { Planner.moveItemToTab(it, id, targetTab, today) }

    fun reorderVisibleItems(tab: PlannerTab, orderedIds: List<String>, today: LocalDate = LocalDate.now()) =
        update { Planner.reorderVisibleItems(it, tab, orderedIds, today) }

    fun shiftItemOrder(tab: PlannerTab, id: String, delta: Int, today: LocalDate = LocalDate.now()) =
        update { Planner.shiftItemOrder(it, tab, id, delta, today) }

    fun restoreItem(item: TodoItem) =
        update { Planner.restoreItem(it, item) }

    fun deleteItem(id: String) =
        update { Planner.deleteItem(it, id) }

    fun clearDone(tab: PlannerTab, today: LocalDate = LocalDate.now()) =
        update { Planner.clearDone(it, tab, today) }

    fun bringYesterdayToToday(today: LocalDate = LocalDate.now()) =
        update { Planner.bringYesterdayToToday(it, today) }

    fun dismissYesterday(today: LocalDate = LocalDate.now()) =
        update { Planner.dismissYesterday(it, today) }

    fun updateSettings(settings: Settings) =
        update { Planner.updateSettings(it, settings) }

    fun exportJson(): String = PlanSerializer.toJson(_doc.value)

    fun importJson(json: String): Result<PlanDoc> =
        PlanSerializer.fromJson(json).onSuccess { restored ->
            _doc.value = restored
            prefs.edit().putString(KEY_DOC_V2, PlanSerializer.toJson(restored)).apply()
            notificationHelper.syncReminder(restored.settings)
        }

    companion object {
        private const val PREFS_NAME = "plan_storage"
        const val KEY_DOC_V1 = "plan:v1"
        const val KEY_DOC_V2 = "plan:v2"
        const val KEY_CORRUPT_PREFIX = "plan:corrupt:"
    }
}
