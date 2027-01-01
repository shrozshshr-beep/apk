package com.example.data.model

object PresetCities {
    val all: List<CityInfo> = listOf(
        CityInfo("cairo", "القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityInfo("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityInfo("giza", "الجيزة", "مصر", 30.0131, 31.2089, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityInfo("mansoura", "المنصورة", "مصر", 31.0409, 31.3785, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityInfo("aswan", "أسوان", "مصر", 24.0889, 32.8998, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityInfo("makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityInfo("madinah", "المدينة المنورة", "السعودية", 24.4672, 39.6112, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityInfo("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityInfo("jeddah", "جدة", "السعودية", 21.4858, 39.1925, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityInfo("dubai", "دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai", CalculationMethod.UMM_AL_QURA),
        CityInfo("abudhabi", "أبو ظبي", "الإمارات", 24.4539, 54.3773, "Asia/Dubai", CalculationMethod.UMM_AL_QURA),
        CityInfo("doha", "الدوحة", "قطر", 25.2854, 51.5310, "Asia/Qatar", CalculationMethod.UMM_AL_QURA),
        CityInfo("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, "Asia/Kuwait", CalculationMethod.UMM_AL_QURA),
        CityInfo("amman", "عمّان", "الأردن", 31.9454, 35.9284, "Asia/Amman", CalculationMethod.EGYPTIAN),
        CityInfo("jerusalem", "القدس", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem", CalculationMethod.MWL),
        CityInfo("baghdad", "بغداد", "العراق", 33.3152, 44.3661, "Asia/Baghdad", CalculationMethod.MWL),
        CityInfo("beirut", "بيروت", "لبنان", 33.8938, 35.5018, "Asia/Beirut", CalculationMethod.EGYPTIAN),
        CityInfo("damascus", "دمشق", "سوريا", 33.5138, 36.2765, "Asia/Damascus", CalculationMethod.EGYPTIAN),
        CityInfo("khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, "Africa/Khartoum", CalculationMethod.EGYPTIAN),
        CityInfo("casablanca", "الدار البيضاء", "المغرب", 33.5731, -7.5898, "Africa/Casablanca", CalculationMethod.MWL),
        CityInfo("tunis", "تونس", "تونس", 36.8065, 10.1815, "Africa/Tunis", CalculationMethod.MWL),
        CityInfo("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, "Africa/Algiers", CalculationMethod.MWL),
        CityInfo("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul", CalculationMethod.MWL),
        CityInfo("london", "لندن", "المملكة المتحدة", 51.5072, -0.1276, "Europe/London", CalculationMethod.MWL),
        CityInfo("paris", "باريس", "فرنسا", 48.8566, 2.3522, "Europe/Paris", CalculationMethod.MWL),
        CityInfo("kualalumpur", "كوالالمبور", "ماليزيا", 3.1390, 101.6869, "Asia/Kuala_Lumpur", CalculationMethod.MWL),
        CityInfo("jakarta", "جاكرتا", "إندونيسيا", -6.2088, 106.8456, "Asia/Jakarta", CalculationMethod.MWL),
        CityInfo("newyork", "نيويورك", "الولايات المتحدة", 40.7128, -74.0060, "America/New_York", CalculationMethod.ISNA)
    )

    fun findById(id: String): CityInfo = all.firstOrNull { it.id == id } ?: all.first()
}
