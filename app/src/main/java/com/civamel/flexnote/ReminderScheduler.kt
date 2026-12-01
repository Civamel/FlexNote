package com.civamel.flexnote

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

object ReminderScheduler {
    fun schedule(context: Context, noteId: Long, title: String, body: String, at: Long?) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("noteId", noteId); putExtra("title", title); putExtra("body", body)
        }
        val pending = PendingIntent.getBroadcast(context, noteId.toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (at == null || at <= System.currentTimeMillis()) {
            manager.cancel(pending)
            return
        }

        // Exact alarms require a special user-granted capability on Android 12+.
        // Keep reminders functional with an inexact alarm when that capability is unavailable.
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !manager.canScheduleExactAlarms()) {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            } else {
                manager.setExact(AlarmManager.RTC_WAKEUP, at, pending)
            }
        } catch (_: SecurityException) {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel("note_reminders", tr("Note reminders", context.getSharedPreferences("flexnote_settings", Context.MODE_PRIVATE).getInt("language_choice", 0).coerceIn(0, 19)), NotificationManager.IMPORTANCE_HIGH))
        val title = intent.getStringExtra("title").orEmpty().ifBlank { tr("Flex Note Reminder", context.getSharedPreferences("flexnote_settings", Context.MODE_PRIVATE).getInt("language_choice", 0).coerceIn(0, 19)) }
        val body = intent.getStringExtra("body").orEmpty().ifBlank { tr("It's time to check your note.", context.getSharedPreferences("flexnote_settings", Context.MODE_PRIVATE).getInt("language_choice", 0).coerceIn(0, 19)) }
        val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, "note_reminders")
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title).setContentText(body.take(180))
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(open).setAutoCancel(true).setPriority(NotificationCompat.PRIORITY_HIGH).build()
        manager.notify(intent.getLongExtra("noteId", 0L).toInt(), notification)
    }
}
