package com.example.domain

import android.icu.util.IslamicCalendar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object HijriDateFormatter {
    private val arabicHijriMonths = arrayOf(
        "محرّم",
        "صفر",
        "ربيع الأول",
        "ربيع الآخر",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب",
        "شعبان",
        "رمضان",
        "شوّال",
        "ذو القعدة",
        "ذو الحجة"
    )

    fun formatHijriArabic(timeMillis: Long = System.currentTimeMillis(), timeZoneId: String? = null): String {
        return try {
            val islamic = IslamicCalendar()
            if (timeZoneId != null) {
                islamic.timeZone = android.icu.util.TimeZone.getTimeZone(timeZoneId)
            }
            islamic.timeInMillis = timeMillis
            val day = islamic.get(IslamicCalendar.DAY_OF_MONTH)
            val monthIndex = islamic.get(IslamicCalendar.MONTH).coerceIn(0, 11)
            val year = islamic.get(IslamicCalendar.YEAR)
            "$day ${arabicHijriMonths[monthIndex]} $year هـ"
        } catch (_: Exception) {
            ""
        }
    }

    fun formatGregorianArabic(timeMillis: Long = System.currentTimeMillis(), timeZoneId: String? = null): String {
        val formatter = SimpleDateFormat("EEEE، d MMMM yyyy", Locale.forLanguageTag("ar"))
        if (timeZoneId != null) {
            formatter.timeZone = TimeZone.getTimeZone(timeZoneId)
        }
        return formatter.format(Date(timeMillis))
    }

    fun todayDateKey(timeZoneId: String? = null, offsetDays: Int = 0): String {
        val cal = java.util.Calendar.getInstance(
            if (timeZoneId != null) TimeZone.getTimeZone(timeZoneId) else TimeZone.getDefault()
        )
        if (offsetDays != 0) cal.add(java.util.Calendar.DAY_OF_YEAR, offsetDays)
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(java.util.Calendar.YEAR),
            cal.get(java.util.Calendar.MONTH) + 1,
            cal.get(java.util.Calendar.DAY_OF_MONTH)
        )
    }
}
