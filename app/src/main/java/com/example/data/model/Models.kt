package com.example.data.model

enum class AppTab(val route: String) {
    HOME("home"),
    QURAN("quran"),
    PRAYER("prayer"),
    QIBLA("qibla"),
    ADHKAR("adhkar")
}

enum class CalculationMethod(
    val id: String,
    val arabicName: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaIntervalMinutes: Int? = null
) {
    EGYPTIAN(
        id = "egyptian",
        arabicName = "الهيئة المصرية العامة للمساحة",
        fajrAngle = 19.5,
        ishaAngle = 17.5
    ),
    UMM_AL_QURA(
        id = "umm_al_qura",
        arabicName = "أم القرى (مكة المكرمة)",
        fajrAngle = 18.5,
        ishaAngle = null,
        ishaIntervalMinutes = 90
    ),
    MWL(
        id = "mwl",
        arabicName = "رابطة العالم الإسلامي",
        fajrAngle = 18.0,
        ishaAngle = 17.0
    ),
    ISNA(
        id = "isna",
        arabicName = "الجمعية الإسلامية بأمريكا الشمالية",
        fajrAngle = 15.0,
        ishaAngle = 15.0
    ),
    KARACHI(
        id = "karachi",
        arabicName = "جامعة العلوم الإسلامية بكراتشي",
        fajrAngle = 18.0,
        ishaAngle = 18.0
    );

    companion object {
        fun fromId(id: String): CalculationMethod =
            entries.firstOrNull { it.id == id } ?: EGYPTIAN
    }
}

enum class AsrMadhab(val id: String, val arabicName: String, val shadowFactor: Int) {
    SHAFII("shafii", "الشافعي والمالكي والحنبلي", 1),
    HANAFI("hanafi", "الحنفي", 2);

    companion object {
        fun fromId(id: String): AsrMadhab =
            entries.firstOrNull { it.id == id } ?: SHAFII
    }
}

enum class PrayerName(val id: String, val arabicName: String, val isObligatory: Boolean) {
    FAJR("fajr", "الفجر", true),
    SUNRISE("sunrise", "الشروق", false),
    DHUHR("dhuhr", "الظهر", true),
    ASR("asr", "العصر", true),
    MAGHRIB("maghrib", "المغرب", true),
    ISHA("isha", "العشاء", true);

    companion object {
        val obligatoryPrayers: List<PrayerName> = entries.filter { it.isObligatory }
        fun fromId(id: String): PrayerName =
            entries.firstOrNull { it.id == id } ?: FAJR
    }
}

enum class QuranReciter(val editionId: String, val arabicName: String) {
    ALAFASY("ar.alafasy", "مشاري راشد العفاسي"),
    HUSARY("ar.husary", "محمود خليل الحصري"),
    ABDUL_BASIT("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد (مرتل)");

    companion object {
        fun fromId(id: String): QuranReciter =
            entries.firstOrNull { it.editionId == id } ?: ALAFASY
    }
}

data class CityInfo(
    val id: String,
    val arabicName: String,
    val countryArabic: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val defaultMethod: CalculationMethod = CalculationMethod.EGYPTIAN
)

data class PrayerTimeItem(
    val prayer: PrayerName,
    val hour: Int,
    val minute: Int,
    val epochMillis: Long,
    val formatted12h: String,
    val isNext: Boolean = false
)

data class PrayerTimesResult(
    val dateKey: String,
    val cityName: String,
    val method: CalculationMethod,
    val madhab: AsrMadhab,
    val times: List<PrayerTimeItem>,
    val nextPrayer: PrayerTimeItem?,
    val timeZoneId: String
)

data class QuranSurahSummary(
    val number: Int,
    val name: String,
    val englishName: String,
    val revelationType: String,
    val numberOfAyahs: Int
)

data class QuranAyah(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val text: String,
    val juz: Int,
    val page: Int,
    val audioUrl: String? = null
)

data class LastReadState(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val updatedAt: Long
)

data class DhikrCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val items: List<DhikrItem>
)

data class DhikrItem(
    val id: String,
    val text: String,
    val virtue: String,
    val targetCount: Int,
    val reference: String
)

data class TasbihPreset(
    val id: String,
    val arabicText: String,
    val defaultTarget: Int
)

data class UserPreferences(
    val cityId: String = "cairo",
    val cityName: String = "القاهرة",
    val latitude: Double = 30.0444,
    val longitude: Double = 31.2357,
    val timeZoneId: String = "Africa/Cairo",
    val useGpsLocation: Boolean = false,
    val calculationMethod: CalculationMethod = CalculationMethod.EGYPTIAN,
    val asrMadhab: AsrMadhab = AsrMadhab.SHAFII,
    val quranFontSizeSp: Float = 24f,
    val selectedReciter: QuranReciter = QuranReciter.ALAFASY,
    val adhanNotificationsEnabled: Boolean = true,
    val enabledAdhanPrayers: Set<String> = PrayerName.obligatoryPrayers.map { it.id }.toSet(),
    val tasbihTarget: Int = 33,
    val selectedTasbihId: String = "subhanallah"
)

sealed interface LoadState<out T> {
    data object Idle : LoadState<Nothing>
    data object Loading : LoadState<Nothing>
    data class Success<T>(val data: T) : LoadState<T>
    data class Error(val message: String) : LoadState<Nothing>
}
