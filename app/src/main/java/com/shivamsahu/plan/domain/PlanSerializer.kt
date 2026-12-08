package com.shivamsahu.plan.domain

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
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
        val version = obj.get("version").asInt
        when (version) {
            1 -> migrateFromV1(obj)
            2 -> parseV2(obj)
            else -> throw IllegalArgumentException("Unsupported version: $version")
        }
    }

    private fun parseV2(obj: JsonObject): PlanDoc {
        val parsed = gson.fromJson(obj, PlanDoc::class.java)
            ?: error("Unable to parse PlanDoc")

        @Suppress("USELESS_ELVIS")
        val items = (parsed.items ?: emptyList()).filter {
            !it.id.isNullOrBlank() &&
                !it.text.isNullOrBlank() &&
                !it.periodKey.isNullOrBlank() &&
                it.scope != null
        }.map { item ->
            @Suppress("USELESS_ELVIS")
            val cleanSubtasks = (item.subtasks ?: emptyList()).filter { sub ->
                !sub.id.isNullOrBlank() && !sub.text.isNullOrBlank()
            }
            item.copy(subtasks = cleanSubtasks)
        }

        @Suppress("USELESS_ELVIS")
        val rawSettings = parsed.settings ?: Settings()
        @Suppress("USELESS_ELVIS")
        val safeSettings = rawSettings.copy(
            theme = rawSettings.theme ?: ThemeMode.SYSTEM,
            accentHex = rawSettings.accentHex ?: "#3B6EF5",
            checkboxStyle = rawSettings.checkboxStyle ?: CheckboxStyle.CIRCLE,
            density = rawSettings.density ?: ListDensity.COMFORTABLE,
            textSize = rawSettings.textSize ?: TextSize.MEDIUM,
            defaultTab = rawSettings.defaultTab ?: PlannerTab.TODAY,
            reminderTime = rawSettings.reminderTime ?: "21:00"
        )

        return Planner.updateSettings(
            PlanDoc(version = 2, items = items, settings = safeSettings),
            safeSettings
        )
    }

    private fun migrateFromV1(obj: JsonObject): PlanDoc {
        val migrated = mutableListOf<TodoItem>()
        var idx = 0

        obj.getAsJsonArray("dayItems")?.forEach { el ->
            val item = el.asJsonObject
            val id = item.get("id")?.asString ?: return@forEach
            val text = item.get("text")?.asString ?: return@forEach
            val day = item.get("day")?.asString ?: return@forEach
            val done = item.get("done")?.asBoolean ?: false
            val dismissed = item.get("dismissed")?.asBoolean ?: false
            val doneAt = if (item.has("doneAt") && !item.get("doneAt").isJsonNull) item.get("doneAt").asLong else null
            migrated.add(
                TodoItem(
                    id = id,
                    text = text,
                    scope = ItemScope.DAY,
                    periodKey = day,
                    order = idx++,
                    done = done,
                    doneAt = doneAt,
                    dismissed = dismissed
                )
            )
        }

        obj.getAsJsonArray("weekTasks")?.forEach { el ->
            val item = el.asJsonObject
            val id = item.get("id")?.asString ?: return@forEach
            val text = item.get("text")?.asString ?: return@forEach
            val week = item.get("week")?.asString ?: return@forEach
            val done = item.get("done")?.asBoolean ?: false
            val createdAt = item.get("createdAt")?.asLong ?: System.currentTimeMillis()
            migrated.add(
                TodoItem(
                    id = id,
                    text = text,
                    scope = ItemScope.WEEK,
                    periodKey = week,
                    order = idx++,
                    done = done,
                    createdAt = createdAt
                )
            )
        }

        obj.getAsJsonArray("outcomes")?.forEach { el ->
            val item = el.asJsonObject
            val id = item.get("id")?.asString ?: return@forEach
            val text = item.get("text")?.asString ?: return@forEach
            val month = item.get("month")?.asString ?: return@forEach
            val done = item.get("done")?.asBoolean ?: false
            val createdAt = item.get("createdAt")?.asLong ?: System.currentTimeMillis()
            migrated.add(
                TodoItem(
                    id = id,
                    text = text,
                    scope = ItemScope.MONTH,
                    periodKey = month,
                    order = idx++,
                    done = done,
                    createdAt = createdAt
                )
            )
        }

        return PlanDoc(version = 2, items = migrated, settings = Settings())
    }
}
