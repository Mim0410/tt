package com.example.takatracker.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "DAILY_REMINDER" -> {
                NotificationHelper.showNotification(
                    context,
                    NotificationHelper.DAILY_REMINDER_ID,
                    "💰 Log Your Expenses!",
                    "Don't forget to record today's transactions in TakaTracker."
                )
                // Reschedule for next day
                NotificationHelper.scheduleDailyReminder(context, true)
            }
            "WEEKLY_SUMMARY" -> {
                NotificationHelper.showNotification(
                    context,
                    NotificationHelper.WEEKLY_SUMMARY_ID,
                    "📊 Weekly Summary",
                    "Check your weekly spending report in TakaTracker."
                )
            }
            Intent.ACTION_BOOT_COMPLETED -> {
                // Restore alarms after phone restart
                val prefs = context.getSharedPreferences(
                    "notification_prefs", Context.MODE_PRIVATE
                )
                if (prefs.getBoolean("daily_reminder", true)) {
                    NotificationHelper.scheduleDailyReminder(context, true)
                }
                if (prefs.getBoolean("weekly_summary", true)) {
                    NotificationHelper.scheduleWeeklySummary(context, true)
                }
            }
        }
    }
}