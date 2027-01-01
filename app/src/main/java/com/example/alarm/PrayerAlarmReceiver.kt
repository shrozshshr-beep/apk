package com.example.alarm

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.MihrabApp
import com.example.R
import com.example.data.model.PrayerName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerId = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_ID) ?: return
        val cityName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_CITY_NAME).orEmpty()
        val timeLabel = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_TIME_LABEL).orEmpty()
        val prayer = PrayerName.fromId(prayerId)

        PrayerAlarmScheduler.ensureNotificationChannel(context)

        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        if (canNotify) {
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPendingIntent = PendingIntent.getActivity(
                context,
                prayer.ordinal,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val contentText = buildString {
                append("حان الآن موعد صلاة ")
                append(prayer.arabicName)
                if (cityName.isNotBlank()) {
                    append(" في ")
                    append(cityName)
                }
                if (timeLabel.isNotBlank()) {
                    append(" (")
                    append(timeLabel)
                    append(")")
                }
            }

            val notification = NotificationCompat.Builder(context, PrayerAlarmScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("مِحراب النور • أذان ${prayer.arabicName}")
                .setContentText(contentText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(openPendingIntent)
                .build()

            try {
                NotificationManagerCompat.from(context).notify(2000 + prayer.ordinal, notification)
            } catch (_: SecurityException) {
            }
        }

        // Reschedule next day's alarm automatically
        val app = context.applicationContext as? MihrabApp ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = app.container.settingsRepository.readSnapshotPreferences()
                PrayerAlarmScheduler.scheduleUpcomingPrayers(context, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
