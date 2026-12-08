package com.shivamsahu.plan.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.DayItem
import com.shivamsahu.plan.domain.DayKind
import com.shivamsahu.plan.domain.PlanDoc
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class NotificationHelper(private val context: Context) {

    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun ensureChannel() {
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Plan Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Evening planning and must-do start reminders"
        }
        manager.createNotificationChannel(channel)
    }

    fun syncAll(doc: PlanDoc) {
        syncEveningReminder(doc.settings.eveningReminder.on, doc.settings.eveningReminder.time)
        syncSlotReminders(doc)
    }

    fun syncEveningReminder(enabled: Boolean, timeStr: String) {
        val intent = Intent(appContext, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_EVENING
            putExtra(ReminderReceiver.EXTRA_TIME_STR, timeStr)
        }
        val pending = PendingIntent.getBroadcast(
            appContext,
            EVENING_REQ_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!enabled) {
            alarmManager?.cancel(pending)
            pending.cancel()
            return
        }

        val time = Dates.parseTime(timeStr) ?: return
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        var trigger = ZonedDateTime.of(LocalDate.now(zone), time, zone)
        if (!trigger.isAfter(now)) {
            trigger = trigger.plusDays(1)
        }
        scheduleExactOrInexact(trigger.toInstant().toEpochMilli(), pending)
    }

    private fun syncSlotReminders(doc: PlanDoc) {
        val previouslyScheduled = prefs.getStringSet(KEY_SLOT_IDS, emptySet())?.toSet() ?: emptySet()
        val nowMillis = System.currentTimeMillis()

        val activeItems = if (doc.settings.slotReminder) {
            doc.dayItems.filter { item ->
                item.kind == DayKind.MUST &&
                    !item.done &&
                    !item.dismissed &&
                    item.slot != null &&
                    (Dates.zonedMillisFor(item.day, item.slot.start) ?: 0L) > nowMillis
            }
        } else {
            emptyList()
        }

        val activeIds = activeItems.map { it.id }.toSet()

        // Cancel any previously scheduled item that is no longer active
        for (oldId in previouslyScheduled) {
            if (oldId !in activeIds) {
                cancelSlotReminder(oldId)
            }
        }

        // Schedule/update all active must-do slot reminders
        for (item in activeItems) {
            scheduleSlotReminder(item)
        }

        prefs.edit().putStringSet(KEY_SLOT_IDS, activeIds).apply()
    }

    private fun scheduleSlotReminder(item: DayItem) {
        val slot = item.slot ?: return
        val triggerAt = Dates.zonedMillisFor(item.day, slot.start) ?: return
        if (triggerAt <= System.currentTimeMillis()) return

        val reqCode = slotRequestCode(item.id)
        val intent = Intent(appContext, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_SLOT
            putExtra(ReminderReceiver.EXTRA_ITEM_ID, item.id)
            putExtra(ReminderReceiver.EXTRA_ITEM_TEXT, item.text)
            putExtra(ReminderReceiver.EXTRA_SLOT_MINUTES, slot.minutes)
            putExtra(ReminderReceiver.EXTRA_NOTIF_ID, reqCode)
        }
        val pending = PendingIntent.getBroadcast(
            appContext,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrInexact(triggerAt, pending)
    }

    private fun cancelSlotReminder(itemId: String) {
        val reqCode = slotRequestCode(itemId)
        val intent = Intent(appContext, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_SLOT
        }
        val pending = PendingIntent.getBroadcast(
            appContext,
            reqCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager?.cancel(pending)
            pending.cancel()
        }
    }

    private fun scheduleExactOrInexact(triggerAtMillis: Long, pending: PendingIntent) {
        val am = alarmManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (am.canScheduleExactAlarms()) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
                }
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        }
    }

    companion object {
        const val CHANNEL_ID = "plan_reminders"
        private const val PREFS_NAME = "plan_notif_state"
        private const val KEY_SLOT_IDS = "scheduled_slot_ids"
        const val EVENING_REQ_CODE = 1001

        fun slotRequestCode(itemId: String): Int =
            2000 + (itemId.hashCode() and 0x0FFFFFFF)
    }
}
