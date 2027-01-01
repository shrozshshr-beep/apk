package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MihrabApp
import com.example.alarm.PrayerAlarmScheduler
import com.example.audio.AudioPlaybackState
import com.example.data.local.BookmarkEntity
import com.example.data.local.TasbihCounterEntity
import com.example.data.model.AdhkarData
import com.example.data.model.AppTab
import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.CityInfo
import com.example.data.model.LastReadState
import com.example.data.model.LoadState
import com.example.data.model.PrayerName
import com.example.data.model.PrayerTimesResult
import com.example.data.model.QuranAyah
import com.example.data.model.QuranReciter
import com.example.data.model.QuranSurahSummary
import com.example.data.model.UserPreferences
import com.example.domain.HijriDateFormatter
import com.example.domain.PrayerCalculator
import com.example.domain.QiblaCalculator
import com.example.domain.QiblaInfo
import com.example.sensor.CompassReading
import com.example.sensor.LocationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DailyPrayerSummary(
    val dateKey: String,
    val dayLabel: String,
    val completedCount: Int
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MihrabViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as MihrabApp
    private val quranRepo = app.container.quranRepository
    private val settingsRepo = app.container.settingsRepository
    private val audioPlayer = app.container.audioPlayer
    private val qiblaSensor = app.container.qiblaSensorController

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    val preferences: StateFlow<UserPreferences> = settingsRepo.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val lastRead: StateFlow<LastReadState?> = settingsRepo.lastRead
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val surahs: StateFlow<List<QuranSurahSummary>> = quranRepo.surahs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = quranRepo.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    val compassReading: StateFlow<CompassReading> = qiblaSensor.reading

    val tasbihCounters: StateFlow<Map<String, TasbihCounterEntity>> = settingsRepo.tasbihCounters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val _surahIndexState = MutableStateFlow<LoadState<Unit>>(LoadState.Idle)
    val surahIndexState: StateFlow<LoadState<Unit>> = _surahIndexState.asStateFlow()

    private val _selectedSurah = MutableStateFlow<QuranSurahSummary?>(null)
    val selectedSurah: StateFlow<QuranSurahSummary?> = _selectedSurah.asStateFlow()

    private val _surahAyahsState = MutableStateFlow<LoadState<List<QuranAyah>>>(LoadState.Idle)
    val surahAyahsState: StateFlow<LoadState<List<QuranAyah>>> = _surahAyahsState.asStateFlow()

    private val _highlightAyahNumber = MutableStateFlow<Int?>(null)
    val highlightAyahNumber: StateFlow<Int?> = _highlightAyahNumber.asStateFlow()

    private val _audioUrlsCache = mutableMapOf<Pair<Int, String>, Map<Int, String>>()
    private val _audioLoading = MutableStateFlow(false)
    val audioLoading: StateFlow<Boolean> = _audioLoading.asStateFlow()

    private val _audioFetchError = MutableStateFlow<String?>(null)
    val audioFetchError: StateFlow<String?> = _audioFetchError.asStateFlow()

    private val _gpsLoading = MutableStateFlow(false)
    val gpsLoading: StateFlow<Boolean> = _gpsLoading.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _selectedDhikrCategoryId = MutableStateFlow<String?>(null)
    val selectedDhikrCategoryId: StateFlow<String?> = _selectedDhikrCategoryId.asStateFlow()

    val prayerTimes: StateFlow<PrayerTimesResult> = combine(preferences, _nowMillis) { prefs, now ->
        PrayerCalculator.calculateForDate(
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            timeZoneId = prefs.timeZoneId,
            cityName = prefs.cityName,
            method = prefs.calculationMethod,
            madhab = prefs.asrMadhab,
            nowMillis = now,
            targetDateMillis = now
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        PrayerCalculator.calculateForDate(
            latitude = 30.0444,
            longitude = 31.2357,
            timeZoneId = "Africa/Cairo",
            cityName = "القاهرة",
            method = CalculationMethod.EGYPTIAN,
            madhab = AsrMadhab.SHAFII
        )
    )

    val qiblaInfo: StateFlow<QiblaInfo> = combine(preferences) { array ->
        val prefs = array[0]
        QiblaCalculator.calculate(prefs.latitude, prefs.longitude)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        QiblaCalculator.calculate(30.0444, 31.2357)
    )

    val todayPrayerLogs: StateFlow<Map<String, Boolean>> = prayerTimes
        .flatMapLatest { result -> settingsRepo.observePrayerLogs(result.dateKey) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val weeklyPrayerSummary: StateFlow<List<DailyPrayerSummary>> = preferences
        .flatMapLatest { prefs ->
            val fromKey = HijriDateFormatter.todayDateKey(prefs.timeZoneId, offsetDays = -6)
            settingsRepo.observeRecentPrayerLogs(fromKey).combine(preferences) { logs, p ->
                val byDate = logs.filter { it.completed }.groupBy { it.dateKey }
                (-6..0).map { offset ->
                    val key = HijriDateFormatter.todayDateKey(p.timeZoneId, offsetDays = offset)
                    val label = if (offset == 0) "اليوم" else key.takeLast(2)
                    DailyPrayerSummary(
                        dateKey = key,
                        dayLabel = label,
                        completedCount = byDate[key]?.size?.coerceAtMost(5) ?: 0
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayDhikrProgress: StateFlow<Map<String, Int>> = preferences
        .flatMapLatest { prefs ->
            val dateKey = HijriDateFormatter.todayDateKey(prefs.timeZoneId)
            settingsRepo.observeDhikrProgress(dateKey)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        // Live 1-second clock for next prayer countdown
        viewModelScope.launch {
            while (true) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1_000L)
            }
        }

        // Keep Qibla sensor coordinates & prayer alarms synced with preferences
        viewModelScope.launch {
            preferences.collect { prefs ->
                qiblaSensor.updateCoordinates(prefs.latitude, prefs.longitude)
                PrayerAlarmScheduler.scheduleUpcomingPrayers(app, prefs)
            }
        }

        loadSurahIndex()
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun clearStatusBanner() {
        _statusBannerMessage.value = null
    }

    fun loadSurahIndex() {
        viewModelScope.launch {
            _surahIndexState.value = LoadState.Loading
            val res = quranRepo.ensureSurahIndexLoaded()
            _surahIndexState.value = res.fold(
                onSuccess = { LoadState.Success(Unit) },
                onFailure = { LoadState.Error(it.message ?: "تعذر تحميل قائمة السور") }
            )
        }
    }

    fun openSurah(surah: QuranSurahSummary, targetAyah: Int? = null) {
        _selectedSurah.value = surah
        _highlightAyahNumber.value = targetAyah
        _audioFetchError.value = null
        _currentTab.value = AppTab.QURAN
        viewModelScope.launch {
            _surahAyahsState.value = LoadState.Loading
            val result = quranRepo.loadSurahAyahs(surah.number)
            _surahAyahsState.value = result.fold(
                onSuccess = { ayahs ->
                    val saveAyah = targetAyah?.coerceIn(1, ayahs.size.coerceAtLeast(1)) ?: 1
                    settingsRepo.saveLastRead(surah.number, surah.name, saveAyah)
                    LoadState.Success(ayahs)
                },
                onFailure = { LoadState.Error(it.message ?: "تعذر تحميل آيات السورة") }
            )
        }
    }

    fun openSurahByNumber(surahNumber: Int, targetAyah: Int? = null) {
        val found = surahs.value.firstOrNull { it.number == surahNumber }
        if (found != null) {
            openSurah(found, targetAyah)
        } else {
            _currentTab.value = AppTab.QURAN
            viewModelScope.launch {
                val res = quranRepo.ensureSurahIndexLoaded()
                if (res.isSuccess) {
                    surahs.value.firstOrNull { it.number == surahNumber }?.let {
                        openSurah(it, targetAyah)
                    }
                }
            }
        }
    }

    fun closeSurahReader() {
        audioPlayer.stop()
        _selectedSurah.value = null
        _surahAyahsState.value = LoadState.Idle
        _highlightAyahNumber.value = null
        _audioFetchError.value = null
    }

    fun markLastRead(surah: QuranSurahSummary, ayahNumber: Int) {
        _highlightAyahNumber.value = ayahNumber
        viewModelScope.launch {
            settingsRepo.saveLastRead(surah.number, surah.name, ayahNumber)
        }
    }

    fun toggleBookmark(surah: QuranSurahSummary, ayah: QuranAyah) {
        val isBookmarked = bookmarks.value.any { it.id == "${surah.number}:${ayah.numberInSurah}" }
        viewModelScope.launch {
            quranRepo.toggleBookmark(
                surahNumber = surah.number,
                surahName = surah.name,
                ayahNumber = ayah.numberInSurah,
                ayahText = ayah.text,
                isCurrentlyBookmarked = isBookmarked
            )
            _statusBannerMessage.value = if (isBookmarked) {
                "تمت إزالة العلامة المرجعية"
            } else {
                "تم حفظ العلامة المرجعية عند الآية ${ayah.numberInSurah}"
            }
        }
    }

    fun removeBookmark(id: String) {
        viewModelScope.launch { quranRepo.removeBookmark(id) }
    }

    fun updateFontSize(sizeSp: Float) {
        viewModelScope.launch { settingsRepo.setQuranFontSize(sizeSp) }
    }

    fun selectReciter(reciter: QuranReciter) {
        viewModelScope.launch { settingsRepo.setReciter(reciter) }
        val activeSurah = audioState.value.surahNumber
        val activeAyah = audioState.value.ayahNumber
        if (activeSurah != null && activeAyah != null && (audioState.value.isPlaying || audioState.value.isBuffering)) {
            playAyah(activeSurah, activeAyah, reciterOverride = reciter)
        }
    }

    fun playAyah(
        surahNumber: Int,
        ayahNumber: Int,
        reciterOverride: QuranReciter? = null
    ) {
        val reciter = reciterOverride ?: preferences.value.selectedReciter
        _audioFetchError.value = null
        viewModelScope.launch {
            val cacheKey = surahNumber to reciter.editionId
            val urls = _audioUrlsCache[cacheKey] ?: run {
                _audioLoading.value = true
                val fetched = quranRepo.fetchSurahAudioUrls(surahNumber, reciter)
                _audioLoading.value = false
                fetched.getOrElse { err ->
                    _audioFetchError.value = err.message ?: "تعذر تحميل التلاوة الصوتية"
                    return@launch
                }.also { _audioUrlsCache[cacheKey] = it }
            }

            val url = urls[ayahNumber]
            if (url == null) {
                _audioFetchError.value = "لم يتوفر صوت لهذه الآية حاليًا."
                return@launch
            }

            audioPlayer.play(url, surahNumber, ayahNumber) {
                // Auto-advance to next ayah in the same surah
                val nextAyah = ayahNumber + 1
                if (urls.containsKey(nextAyah)) {
                    playAyah(surahNumber, nextAyah, reciter)
                }
            }
        }
    }

    fun toggleAudioPlayPause() = audioPlayer.togglePlayPause()

    fun stopAudio() {
        audioPlayer.stop()
        _audioFetchError.value = null
    }

    fun clearAudioError() {
        audioPlayer.clearError()
        _audioFetchError.value = null
    }

    fun selectCity(city: CityInfo) {
        viewModelScope.launch {
            settingsRepo.selectCity(city)
            _statusBannerMessage.value = "تم تحديث المدينة إلى ${city.arabicName}"
        }
    }

    fun fetchAndSaveGpsLocation() {
        viewModelScope.launch {
            _gpsLoading.value = true
            val result = LocationHelper.fetchCurrentLocation(app)
            _gpsLoading.value = false
            result.fold(
                onSuccess = { gps ->
                    settingsRepo.saveGpsLocation(gps.latitude, gps.longitude, gps.label, gps.timeZoneId)
                    _statusBannerMessage.value = "تم تحديد الموقع بنجاح: ${gps.label}"
                },
                onFailure = { err ->
                    _statusBannerMessage.value = err.message ?: "تعذر تحديد الموقع الجغرافي"
                }
            )
        }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch { settingsRepo.setCalculationMethod(method) }
    }

    fun setAsrMadhab(madhab: AsrMadhab) {
        viewModelScope.launch { settingsRepo.setAsrMadhab(madhab) }
    }

    fun setAdhanEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setAdhanEnabled(enabled)
            _statusBannerMessage.value = if (enabled) {
                "تم تفعيل تنبيهات الأذان ومواقيت الصلاة"
            } else {
                "تم إيقاف تنبيهات الأذان"
            }
        }
    }

    fun togglePrayerNotification(prayer: PrayerName) {
        val current = preferences.value.enabledAdhanPrayers.toMutableSet()
        if (prayer.id in current) current.remove(prayer.id) else current.add(prayer.id)
        viewModelScope.launch { settingsRepo.setEnabledAdhanPrayers(current) }
    }

    fun togglePrayerCompleted(prayer: PrayerName) {
        if (!prayer.isObligatory) return
        val dateKey = prayerTimes.value.dateKey
        val current = todayPrayerLogs.value[prayer.id] == true
        viewModelScope.launch {
            settingsRepo.setPrayerCompleted(dateKey, prayer.id, !current)
        }
    }

    fun startQiblaSensor() = qiblaSensor.start()
    fun stopQiblaSensor() = qiblaSensor.stop()

    fun openDhikrCategory(categoryId: String) {
        _selectedDhikrCategoryId.value = categoryId
    }

    fun closeDhikrCategory() {
        _selectedDhikrCategoryId.value = null
    }

    fun incrementDhikr(dhikrId: String, target: Int) {
        val dateKey = HijriDateFormatter.todayDateKey(preferences.value.timeZoneId)
        val current = todayDhikrProgress.value[dhikrId] ?: 0
        if (current >= target) return
        viewModelScope.launch {
            settingsRepo.saveDhikrProgress(dhikrId, dateKey, current + 1)
        }
    }

    fun resetDhikrCategory(categoryId: String) {
        val category = AdhkarData.categories.firstOrNull { it.id == categoryId } ?: return
        val dateKey = HijriDateFormatter.todayDateKey(preferences.value.timeZoneId)
        viewModelScope.launch {
            settingsRepo.resetCategoryDhikr(dateKey, category.items.map { it.id })
        }
    }

    fun selectTasbihPreset(tasbihId: String, defaultTarget: Int) {
        viewModelScope.launch {
            settingsRepo.saveTasbihSelection(tasbihId)
            settingsRepo.saveTasbihTarget(defaultTarget)
        }
    }

    fun setTasbihTarget(target: Int) {
        viewModelScope.launch { settingsRepo.saveTasbihTarget(target) }
    }

    fun incrementTasbih(tasbihId: String) {
        val existing = tasbihCounters.value[tasbihId]
        val current = (existing?.currentCount ?: 0) + 1
        val total = (existing?.totalCount ?: 0L) + 1L
        viewModelScope.launch {
            settingsRepo.saveTasbihCount(tasbihId, current, total)
        }
    }

    fun resetTasbihCurrent(tasbihId: String) {
        val existing = tasbihCounters.value[tasbihId]
        viewModelScope.launch {
            settingsRepo.saveTasbihCount(tasbihId, 0, existing?.totalCount ?: 0L)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.stop()
        qiblaSensor.stop()
    }
}
