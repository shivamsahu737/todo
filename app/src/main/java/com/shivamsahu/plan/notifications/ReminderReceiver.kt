package com.shivamsahu.plan.notifications

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.shivamsahu.plan.MainActivity
import com.shivamsahu.plan.R

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val helper = NotificationHelper(context)
        helper.ensureChannel()

        when (intent.action) {
            ACTION_EVENING -> {
                showNotification(
                    context = context,
                    notificationId = NotificationHelper.EVENING_REQ_CODE,
                    title = "Plan",
                    body = "2 minutes: plan tomorrow's one thing.",
                    destination = DEST_PLAN_TOMORROW
                )
                val timeStr = intent.getStringExtra(EXTRA_TIME_STR) ?: "21:00"
                helper.syncEveningReminder(enabled = true, timeStr = timeStr)
            }

            ACTION_SLOT -> {
                val text = intent.getStringExtra(EXTRA_ITEM_TEXT) ?: return
                val minutes = intent.getIntExtra(EXTRA_SLOT_MINUTES, 25)
                val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, 2000)
                showNotification(
                    context = context,
                    notificationId = notifId,
                    title = "Plan",
                    body = "Time for: $text ($minutes min).",
                    destination = DEST_TODAY
                )
            }
        }
    }

    private fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        destination: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_DESTINATION, destination)
        }
        val contentPending = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.notify(notificationId, notification)
    }

    companion object {
        const val ACTION_EVENING = "com.shivamsahu.plan.ACTION_EVENING"
        const val ACTION_SLOT = "com.shivamsahu.plan.ACTION_SLOT"
        const val EXTRA_TIME_STR = "extra_time_str"
        const val EXTRA_ITEM_ID = "extra_item_id"
        const val EXTRA_ITEM_TEXT = "extra_item_text"
        const val EXTRA_SLOT_MINUTES = "extra_slot_minutes"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
        const val EXTRA_DESTINATION = "extra_destination"
        const val DEST_PLAN_TOMORROW = "plan_tomorrow"
        const val DEST_TODAY = "today"
    }
}
