package com.example.takatracker.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.takatracker.MainActivity
import java.util.Calendar

object NotificationHelper {

    const val CHANNEL_ID = "takatracker_main"
    const val CHANNEL_NAME = "TakaTracker"

    const val DAILY_REMINDER_ID = 1001
    const val BUDGET_ALERT_ID = 1002
    const val GOAL_PROGRESS_ID = 1003
    const val WEEKLY_SUMMARY_ID = 1004

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "TakaTracker expense tracking notifications"
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun showNotification(
        context: Context,
        id: Int,
        title: String,
        message: String
    ) {
        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager
            manager.notify(id, notification)
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }

    fun scheduleDailyReminder(context: Context, enabled: Boolean) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE)
                as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = "DAILY_REMINDER"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_REMINDER_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (enabled) {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 20) // 8 PM
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
            } catch (e: Exception) {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
            showNotification(
                context,
                DAILY_REMINDER_ID,
                "✅ Daily Reminder Set",
                "You'll be reminded every day at 8 PM to log your expenses."
            )
        } else {
            alarmManager.cancel(pendingIntent)
            showNotification(
                context,
                DAILY_REMINDER_ID,
                "🔕 Daily Reminder Disabled",
                "You won't receive daily expense reminders."
            )
        }
    }

    fun scheduleWeeklySummary(context: Context, enabled: Boolean) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE)
                as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = "WEEKLY_SUMMARY"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            WEEKLY_SUMMARY_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (enabled) {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
                set(Calendar.HOUR_OF_DAY, 9) // 9 AM Sunday
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.WEEK_OF_YEAR, 1)
                }
            }
            try {
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    AlarmManager.INTERVAL_DAY * 7,
                    pendingIntent
                )
            } catch (e: Exception) {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
            showNotification(
                context,
                WEEKLY_SUMMARY_ID,
                "✅ Weekly Summary Set",
                "You'll receive a spending summary every Sunday at 9 AM."
            )
        } else {
            alarmManager.cancel(pendingIntent)
            showNotification(
                context,
                WEEKLY_SUMMARY_ID,
                "🔕 Weekly Summary Disabled",
                "You won't receive weekly spending summaries."
            )
        }
    }

    fun toggleBudgetAlert(context: Context, enabled: Boolean) {
        showNotification(
            context,
            BUDGET_ALERT_ID,
            if (enabled) "✅ Budget Alerts Enabled"
            else "🔕 Budget Alerts Disabled",
            if (enabled) "You'll be warned when spending reaches 80% of your budget."
            else "Budget limit alerts have been turned off."
        )
    }

    fun toggleGoalProgress(context: Context, enabled: Boolean) {
        showNotification(
            context,
            GOAL_PROGRESS_ID,
            if (enabled) "✅ Goal Notifications Enabled"
            else "🔕 Goal Notifications Disabled",
            if (enabled) "You'll be notified about your savings goal milestones."
            else "Goal progress notifications have been turned off."
        )
    }

    fun checkBudgetAlert(
        context: Context,
        totalExpense: Double,
        budgetLimit: Double
    ) {
        if (budgetLimit <= 0) return
        val prefs = context.getSharedPreferences(
            "notification_prefs", Context.MODE_PRIVATE
        )
        if (!prefs.getBoolean("budget_alert", true)) return

        val percentage = (totalExpense / budgetLimit) * 100
        when {
            percentage >= 100 -> showNotification(
                context, BUDGET_ALERT_ID,
                "🚨 Budget Exceeded!",
                "You've exceeded your monthly budget of ৳${budgetLimit.toInt()}!"
            )
            percentage >= 80 -> showNotification(
                context, BUDGET_ALERT_ID,
                "⚠️ 80% Budget Used",
                "You've spent ৳${totalExpense.toInt()} of your ৳${budgetLimit.toInt()} budget."
            )
        }
    }

    fun notifyGoalAchieved(context: Context, goalTitle: String) {
        val prefs = context.getSharedPreferences(
            "notification_prefs", Context.MODE_PRIVATE
        )
        if (!prefs.getBoolean("goal_progress", false)) return

        showNotification(
            context, GOAL_PROGRESS_ID,
            "🎉 Goal Achieved!",
            "Congratulations! You've completed your savings goal: $goalTitle"
        )
    }
}