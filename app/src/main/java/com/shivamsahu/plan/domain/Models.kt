package com.shivamsahu.plan.domain

import com.google.gson.annotations.SerializedName
import java.util.UUID

enum class ItemScope {
    @SerializedName("day")
    DAY,

    @SerializedName("week")
    WEEK,

    @SerializedName("month")
    MONTH
}

enum class PlannerTab(val label: String, val shortLabel: String) {
    @SerializedName("today")
    TODAY("Today", "Today"),

    @SerializedName("tomorrow")
    TOMORROW("Tomorrow", "Tomorrow"),

    @SerializedName("week")
    WEEK("This Week", "Week"),

    @SerializedName("month")
    MONTH("This Month", "Month")
}

enum class ThemeMode {
    @SerializedName("system")
    SYSTEM,

    @SerializedName("light")
    LIGHT,

    @SerializedName("dark")
    DARK,

    @SerializedName("black")
    BLACK
}

enum class CheckboxStyle {
    @SerializedName("circle")
    CIRCLE,

    @SerializedName("square")
    SQUARE
}

enum class ListDensity {
    @SerializedName("comfortable")
    COMFORTABLE,

    @SerializedName("compact")
    COMPACT
}

enum class TextSize {
    @SerializedName("small")
    SMALL,

    @SerializedName("medium")
    MEDIUM,

    @SerializedName("large")
    LARGE
}

data class Subtask(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val done: Boolean = false
)

data class TodoItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val scope: ItemScope,
    val periodKey: String,
    val order: Int = 0,
    val subtasks: List<Subtask> = emptyList(),
    val done: Boolean = false,
    val doneAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val dismissed: Boolean = false
)

data class Settings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val accentHex: String = "#3B6EF5",
    val checkboxStyle: CheckboxStyle = CheckboxStyle.CIRCLE,
    val density: ListDensity = ListDensity.COMFORTABLE,
    val textSize: TextSize = TextSize.MEDIUM,
    val weekStartsSunday: Boolean = false,
    val defaultTab: PlannerTab = PlannerTab.TODAY,
    val moveDoneToBottom: Boolean = true,
    val hideCompleted: Boolean = false,
    val strikethroughDone: Boolean = true,
    val showProgress: Boolean = true,
    val reminderOn: Boolean = false,
    val reminderTime: String = "21:00"
)

data class PlanDoc(
    val version: Int = 2,
    val items: List<TodoItem> = emptyList(),
    val settings: Settings = Settings()
)
