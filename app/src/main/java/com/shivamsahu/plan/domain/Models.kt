package com.shivamsahu.plan.domain

import com.google.gson.annotations.SerializedName
import java.util.UUID

typealias PlanId = String
typealias DayKey = String
typealias WeekKey = String
typealias MonthKey = String

enum class DayKind {
    @SerializedName("must")
    MUST,

    @SerializedName("nice")
    NICE
}

enum class ThemeMode {
    @SerializedName("system")
    SYSTEM,

    @SerializedName("light")
    LIGHT,

    @SerializedName("dark")
    DARK
}

data class Slot(
    val start: String,
    val minutes: Int = 25
)

data class Outcome(
    val id: PlanId = UUID.randomUUID().toString(),
    val month: MonthKey,
    val text: String,
    val done: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val carriedFrom: MonthKey? = null
)

data class WeekTask(
    val id: PlanId = UUID.randomUUID().toString(),
    val week: WeekKey,
    val text: String,
    val outcomeId: PlanId? = null,
    val done: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val carriedFrom: WeekKey? = null
)

data class DayItem(
    val id: PlanId = UUID.randomUUID().toString(),
    val day: DayKey,
    val text: String,
    val kind: DayKind,
    val slot: Slot? = null,
    val weekTaskId: PlanId? = null,
    val done: Boolean = false,
    val doneAt: Long? = null,
    val dismissed: Boolean = false,
    val movedFrom: DayKey? = null
)

data class EveningReminder(
    val on: Boolean = false,
    val time: String = "21:00"
)

data class Settings(
    val eveningReminder: EveningReminder = EveningReminder(),
    val slotReminder: Boolean = false,
    val resetDay: Int = 0, // 0 = Sunday .. 6 = Saturday
    val planTomorrowAfter: String = "18:00",
    val theme: ThemeMode = ThemeMode.SYSTEM
)

data class PlanDoc(
    val version: Int = 1,
    val outcomes: List<Outcome> = emptyList(),
    val weekTasks: List<WeekTask> = emptyList(),
    val dayItems: List<DayItem> = emptyList(),
    val settings: Settings = Settings()
)
