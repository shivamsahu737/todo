package com.shivamsahu.plan.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.Settings
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class NotificationHelper(context: Context) {

    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun ensureChannel() {
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Daily Reminder",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily check-in reminder for your lists"
        }
        manager.createNotificationChannel(channel)
    }

    fun syncReminder(settings: Settings) {
        syncDailyReminder(settings.reminderOn, settings.reminderTime)
    }

    fun syncDailyReminder(enabled: Boolean, timeStr: String) {
        val intent = Intent(appContext, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_DAILY
            putExtra(ReminderReceiver.EXTRA_TIME_STR, timeStr)
        }
        val pending = PendingIntent.getBroadcast(
            appContext,
            DAILY_REQ_CODE,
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
        const val DAILY_REQ_CODE = 1001
    }
}
