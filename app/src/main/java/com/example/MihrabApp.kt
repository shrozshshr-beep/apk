package com.example

import android.app.Application
import android.content.Context
import com.example.alarm.PrayerAlarmScheduler
import com.example.audio.QuranAudioPlayer
import com.example.data.local.MihrabDatabase
import com.example.data.remote.QuranApiService
import com.example.data.repository.QuranRepository
import com.example.data.repository.SettingsRepository
import com.example.sensor.QiblaSensorController

class AppContainer(context: Context) {
    private val database = MihrabDatabase.getInstance(context)
    private val quranApi = QuranApiService.create()

    val quranRepository = QuranRepository(database.quranDao(), quranApi)
    val settingsRepository = SettingsRepository(
        preferenceDao = database.preferenceDao(),
        prayerLogDao = database.prayerLogDao(),
        tasbihDao = database.tasbihDao(),
        dhikrProgressDao = database.dhikrProgressDao()
    )
    val audioPlayer = QuranAudioPlayer()
    val qiblaSensorController = QiblaSensorController(context)
}

class MihrabApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        PrayerAlarmScheduler.ensureNotificationChannel(this)
    }
}
