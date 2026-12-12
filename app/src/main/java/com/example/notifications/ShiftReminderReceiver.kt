package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.JumysDatabase
import com.example.data.ShiftRepository
import com.example.model.AppDate
import com.example.model.ShiftKind
import com.example.model.ShiftTypeTimeConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ShiftReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = JumysDatabase.getInstance(context)
                val repo = ShiftRepository(db.shiftDao())
                val settings = repo.settings.first()
                if (!settings.reminderEnabled) return@launch

                val profile = repo.activeProfile.first() ?: return@launch
                val overrides = repo.observeOverrides(profile.id).first()
                val configs: Map<ShiftKind, ShiftTypeTimeConfig> = repo.shiftTypeConfigs.first()

                val tomorrow = AppDate.today().plusDays(1)
                val resolvedTomorrow = ShiftRepository.resolveDay(tomorrow, profile, overrides, configs)

                val title = if (resolvedTomorrow.effectiveKind.isWorking) {
                    "Ертең ауысым: ${resolvedTomorrow.effectiveKind.titleKk}"
                } else {
                    "Ертеңгі күн: ${resolvedTomorrow.effectiveKind.titleKk}"
                }

                val text = buildString {
                    append("${tomorrow.formatFullKk()} — ${resolvedTomorrow.timeRangeTextKk}")
                    if (resolvedTomorrow.note.isNotBlank()) {
                        append("\nЕскертпе: ${resolvedTomorrow.note}")
                    }
                }

                showNotification(context, title, text)
                ShiftReminderScheduler.scheduleDailyReminder(
                    context = context,
                    hour = settings.reminderHour,
                    minute = settings.reminderMinute,
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(context: Context, title: String, content: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.reminder_channel_desc)
            }
            manager.createNotificationChannel(channel)
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapPending = PendingIntent.getActivity(
            context,
            101,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setContentIntent(tapPending)
            .setAutoCancel(true)
            .build()

        manager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "shift_reminders_channel"
        const val NOTIFICATION_ID = 7001
    }
}
