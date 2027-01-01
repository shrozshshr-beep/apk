package com.example.data.repository

import com.example.data.local.AppPreferenceEntity
import com.example.data.local.DhikrProgressDao
import com.example.data.local.DhikrProgressEntity
import com.example.data.local.PrayerLogDao
import com.example.data.local.PrayerLogEntity
import com.example.data.local.PreferenceDao
import com.example.data.local.TasbihCounterEntity
import com.example.data.local.TasbihDao
import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.CityInfo
import com.example.data.model.LastReadState
import com.example.data.model.PrayerName
import com.example.data.model.QuranReciter
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(
    private val preferenceDao: PreferenceDao,
    private val prayerLogDao: PrayerLogDao,
    private val tasbihDao: TasbihDao,
    private val dhikrProgressDao: DhikrProgressDao
) {
    private object Keys {
        const val CITY_ID = "city_id"
        const val CITY_NAME = "city_name"
        const val LATITUDE = "latitude"
        const val LONGITUDE = "longitude"
        const val TIMEZONE_ID = "timezone_id"
        const val USE_GPS = "use_gps"
        const val CALC_METHOD = "calc_method"
        const val ASR_MADHAB = "asr_madhab"
        const val QURAN_FONT_SIZE = "quran_font_size"
        const val RECITER = "reciter"
        const val ADHAN_ENABLED = "adhan_enabled"
        const val ADHAN_PRAYERS = "adhan_prayers"
        const val LAST_READ_SURAH = "last_read_surah"
        const val LAST_READ_SURAH_NAME = "last_read_surah_name"
        const val LAST_READ_AYAH = "last_read_ayah"
        const val LAST_READ_TIME = "last_read_time"
        const val TASBIH_TARGET = "tasbih_target"
        const val TASBIH_SELECTED = "tasbih_selected"
    }

    val preferences: Flow<UserPreferences> = preferenceDao.observeAll().map { rows ->
        val map = rows.associate { it.key to it.value }
        val defaultPrayers = PrayerName.obligatoryPrayers.map { it.id }.toSet()
        UserPreferences(
            cityId = map[Keys.CITY_ID] ?: "cairo",
            cityName = map[Keys.CITY_NAME] ?: "القاهرة",
            latitude = map[Keys.LATITUDE]?.toDoubleOrNull() ?: 30.0444,
            longitude = map[Keys.LONGITUDE]?.toDoubleOrNull() ?: 31.2357,
            timeZoneId = map[Keys.TIMEZONE_ID] ?: "Africa/Cairo",
            useGpsLocation = map[Keys.USE_GPS]?.toBooleanStrictOrNull() ?: false,
            calculationMethod = CalculationMethod.fromId(map[Keys.CALC_METHOD] ?: "egyptian"),
            asrMadhab = AsrMadhab.fromId(map[Keys.ASR_MADHAB] ?: "shafii"),
            quranFontSizeSp = map[Keys.QURAN_FONT_SIZE]?.toFloatOrNull()?.coerceIn(18f, 38f) ?: 24f,
            selectedReciter = QuranReciter.fromId(map[Keys.RECITER] ?: QuranReciter.ALAFASY.editionId),
            adhanNotificationsEnabled = map[Keys.ADHAN_ENABLED]?.toBooleanStrictOrNull() ?: true,
            enabledAdhanPrayers = map[Keys.ADHAN_PRAYERS]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toSet()
                ?: defaultPrayers,
            tasbihTarget = map[Keys.TASBIH_TARGET]?.toIntOrNull() ?: 33,
            selectedTasbihId = map[Keys.TASBIH_SELECTED] ?: "subhanallah"
        )
    }

    val lastRead: Flow<LastReadState?> = preferenceDao.observeAll().map { rows ->
        val map = rows.associate { it.key to it.value }
        val surah = map[Keys.LAST_READ_SURAH]?.toIntOrNull() ?: return@map null
        val name = map[Keys.LAST_READ_SURAH_NAME] ?: return@map null
        val ayah = map[Keys.LAST_READ_AYAH]?.toIntOrNull() ?: 1
        val updatedAt = map[Keys.LAST_READ_TIME]?.toLongOrNull() ?: 0L
        LastReadState(surah, name, ayah, updatedAt)
    }

    val tasbihCounters: Flow<Map<String, TasbihCounterEntity>> =
        tasbihDao.observeAllCounters().map { list -> list.associateBy { it.tasbihId } }

    fun observePrayerLogs(dateKey: String): Flow<Map<String, Boolean>> =
        prayerLogDao.observeLogsForDate(dateKey).map { list ->
            list.associate { it.prayerId to it.completed }
        }

    fun observeRecentPrayerLogs(fromDateKey: String): Flow<List<PrayerLogEntity>> =
        prayerLogDao.observeRecentLogs(fromDateKey)

    fun observeDhikrProgress(dateKey: String): Flow<Map<String, Int>> =
        dhikrProgressDao.observeProgressForDate(dateKey).map { list ->
            list.associate { it.dhikrId to it.currentCount }
        }

    suspend fun selectCity(city: CityInfo) {
        put(Keys.CITY_ID, city.id)
        put(Keys.CITY_NAME, city.arabicName)
        put(Keys.LATITUDE, city.latitude.toString())
        put(Keys.LONGITUDE, city.longitude.toString())
        put(Keys.TIMEZONE_ID, city.timeZoneId)
        put(Keys.USE_GPS, "false")
    }

    suspend fun saveGpsLocation(latitude: Double, longitude: Double, label: String, timeZoneId: String) {
        put(Keys.CITY_ID, "gps")
        put(Keys.CITY_NAME, label)
        put(Keys.LATITUDE, latitude.toString())
        put(Keys.LONGITUDE, longitude.toString())
        put(Keys.TIMEZONE_ID, timeZoneId)
        put(Keys.USE_GPS, "true")
    }

    suspend fun setCalculationMethod(method: CalculationMethod) = put(Keys.CALC_METHOD, method.id)
    suspend fun setAsrMadhab(madhab: AsrMadhab) = put(Keys.ASR_MADHAB, madhab.id)
    suspend fun setQuranFontSize(sizeSp: Float) = put(Keys.QURAN_FONT_SIZE, sizeSp.coerceIn(18f, 38f).toString())
    suspend fun setReciter(reciter: QuranReciter) = put(Keys.RECITER, reciter.editionId)
    suspend fun setAdhanEnabled(enabled: Boolean) = put(Keys.ADHAN_ENABLED, enabled.toString())
    suspend fun setEnabledAdhanPrayers(prayerIds: Set<String>) =
        put(Keys.ADHAN_PRAYERS, prayerIds.joinToString(","))

    suspend fun saveLastRead(surahNumber: Int, surahName: String, ayahNumber: Int) {
        put(Keys.LAST_READ_SURAH, surahNumber.toString())
        put(Keys.LAST_READ_SURAH_NAME, surahName)
        put(Keys.LAST_READ_AYAH, ayahNumber.toString())
        put(Keys.LAST_READ_TIME, System.currentTimeMillis().toString())
    }

    suspend fun setPrayerCompleted(dateKey: String, prayerId: String, completed: Boolean) {
        prayerLogDao.upsertLog(
            PrayerLogEntity(
                dateKey = dateKey,
                prayerId = prayerId,
                completed = completed,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveTasbihSelection(tasbihId: String) = put(Keys.TASBIH_SELECTED, tasbihId)
    suspend fun saveTasbihTarget(target: Int) = put(Keys.TASBIH_TARGET, target.coerceAtLeast(1).toString())

    suspend fun saveTasbihCount(tasbihId: String, currentCount: Int, totalCount: Long) {
        tasbihDao.upsertCounter(
            TasbihCounterEntity(
                tasbihId = tasbihId,
                currentCount = currentCount,
                totalCount = totalCount,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveDhikrProgress(dhikrId: String, dateKey: String, currentCount: Int) {
        dhikrProgressDao.upsertProgress(
            DhikrProgressEntity(
                dhikrId = dhikrId,
                dateKey = dateKey,
                currentCount = currentCount,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetCategoryDhikr(dateKey: String, ids: List<String>) {
        dhikrProgressDao.resetCategory(dateKey, ids)
    }

    suspend fun readSnapshotPreferences(): UserPreferences {
        val defaultPrayers = PrayerName.obligatoryPrayers.map { it.id }.toSet()
        return UserPreferences(
            cityId = preferenceDao.getValue(Keys.CITY_ID) ?: "cairo",
            cityName = preferenceDao.getValue(Keys.CITY_NAME) ?: "القاهرة",
            latitude = preferenceDao.getValue(Keys.LATITUDE)?.toDoubleOrNull() ?: 30.0444,
            longitude = preferenceDao.getValue(Keys.LONGITUDE)?.toDoubleOrNull() ?: 31.2357,
            timeZoneId = preferenceDao.getValue(Keys.TIMEZONE_ID) ?: "Africa/Cairo",
            useGpsLocation = preferenceDao.getValue(Keys.USE_GPS)?.toBooleanStrictOrNull() ?: false,
            calculationMethod = CalculationMethod.fromId(preferenceDao.getValue(Keys.CALC_METHOD) ?: "egyptian"),
            asrMadhab = AsrMadhab.fromId(preferenceDao.getValue(Keys.ASR_MADHAB) ?: "shafii"),
            adhanNotificationsEnabled = preferenceDao.getValue(Keys.ADHAN_ENABLED)?.toBooleanStrictOrNull() ?: true,
            enabledAdhanPrayers = preferenceDao.getValue(Keys.ADHAN_PRAYERS)
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toSet()
                ?: defaultPrayers
        )
    }

    private suspend fun put(key: String, value: String) {
        preferenceDao.put(AppPreferenceEntity(key, value))
    }
}
