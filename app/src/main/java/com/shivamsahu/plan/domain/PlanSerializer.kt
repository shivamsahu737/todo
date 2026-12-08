package com.shivamsahu.plan.domain

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser

object PlanSerializer {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    fun toJson(doc: PlanDoc): String = gson.toJson(doc)

    fun fromJson(json: String): Result<PlanDoc> = runCatching {
        val root = JsonParser.parseString(json)
        require(root.isJsonObject) { "Root must be a JSON object" }
        val obj = root.asJsonObject
        require(obj.has("version") && obj.get("version").isJsonPrimitive) {
            "Missing version"
        }
        val parsed = gson.fromJson(obj, PlanDoc::class.java)
            ?: error("Unable to parse PlanDoc")
        require(parsed.version == 1) { "Unsupported version: ${parsed.version}" }

        // Guard against Gson leaving null fields when JSON keys are omitted or null
        @Suppress("USELESS_ELVIS")
        val outcomes = (parsed.outcomes ?: emptyList()).filter {
            !it.id.isNullOrBlank() && !it.month.isNullOrBlank() && !it.text.isNullOrBlank()
        }
        @Suppress("USELESS_ELVIS")
        val weekTasks = (parsed.weekTasks ?: emptyList()).filter {
            !it.id.isNullOrBlank() && !it.week.isNullOrBlank() && !it.text.isNullOrBlank()
        }
        @Suppress("USELESS_ELVIS")
        val dayItems = (parsed.dayItems ?: emptyList()).filter {
            !it.id.isNullOrBlank() && !it.day.isNullOrBlank() && !it.text.isNullOrBlank() && it.kind != null
        }.map { item ->
            if (item.kind == DayKind.MUST && item.slot != null) {
                item.copy(slot = item.slot.copy(minutes = Planner.sanitizeSlotMinutes(item.slot.minutes)))
            } else {
                item
            }
        }
        @Suppress("USELESS_ELVIS")
        val rawSettings = parsed.settings ?: Settings()
        @Suppress("USELESS_ELVIS")
        val safeEvening = rawSettings.eveningReminder ?: EveningReminder()
        @Suppress("USELESS_ELVIS")
        val safeTheme = rawSettings.theme ?: ThemeMode.SYSTEM

        Planner.updateSettings(
            PlanDoc(
                version = 1,
                outcomes = outcomes,
                weekTasks = weekTasks,
                dayItems = dayItems,
                settings = rawSettings.copy(
                    eveningReminder = safeEvening,
                    theme = safeTheme
                )
            ),
            rawSettings.copy(eveningReminder = safeEvening, theme = safeTheme)
        )
    }
}
