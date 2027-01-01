package com.example.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.R
import com.example.data.model.PrayerName
import com.example.data.model.UserPreferences
import com.example.domain.PrayerCalculator

object PrayerAlarmScheduler {
    const val CHANNEL_ID = "mihrab_adhan_channel"
    const val EXTRA_PRAYER_ID = "extra_prayer_id"
    const val EXTRA_CITY_NAME = "extra_city_name"
    const val EXTRA_TIME_LABEL = "extra_time_label"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_adhan),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_adhan_desc)
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun scheduleUpcomingPrayers(context: Context, prefs: UserPreferences) {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return

        // Cancel existing scheduled prayers first
        PrayerName.obligatoryPrayers.forEach { prayer ->
            val pi = createPendingIntent(context, prayer, prefs.cityName, "", PendingIntent.FLAG_NO_CREATE)
            if (pi != null) {
                alarmManager.cancel(pi)
                pi.cancel()
            }
        }

        if (!prefs.adhanNotificationsEnabled) return

        val now = System.currentTimeMillis()
        val todayResult = PrayerCalculator.calculateForDate(
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            timeZoneId = prefs.timeZoneId,
            cityName = prefs.cityName,
            method = prefs.calculationMethod,
            madhab = prefs.asrMadhab,
            nowMillis = now,
            targetDateMillis = now
        )
        val tomorrowResult = PrayerCalculator.calculateForDate(
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            timeZoneId = prefs.timeZoneId,
            cityName = prefs.cityName,
            method = prefs.calculationMethod,
            madhab = prefs.asrMadhab,
            nowMillis = now,
            targetDateMillis = now + 24L * 3_600_000L
        )

        PrayerName.obligatoryPrayers
            .filter { it.id in prefs.enabledAdhanPrayers }
            .forEach { prayer ->
                val todayItem = todayResult.times.firstOrNull { it.prayer == prayer }
                val targetItem = if (todayItem != null && todayItem.epochMillis > now + 5_000L) {
                    todayItem
                } else {
                    tomorrowResult.times.firstOrNull { it.prayer == prayer }
                } ?: return@forEach

                val pi = createPendingIntent(
                    context = context,
                    prayer = prayer,
                    cityName = prefs.cityName,
                    timeLabel = targetItem.formatted12h,
                    extraFlags = PendingIntent.FLAG_UPDATE_CURRENT
                ) ?: return@forEach

                try {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        targetItem.epochMillis,
                        pi
                    )
                } catch (_: SecurityException) {
                    // Gracefully skip if system disallows scheduling
                }
            }
    }

    private fun createPendingIntent(
        context: Context,
        prayer: PrayerName,
        cityName: String,
        timeLabel: String,
        extraFlags: Int
    ): PendingIntent? {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_ID, prayer.id)
            putExtra(EXTRA_CITY_NAME, cityName)
            putExtra(EXTRA_TIME_LABEL, timeLabel)
        }
        val flags = extraFlags or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, 1000 + prayer.ordinal, intent, flags)
    }
}
