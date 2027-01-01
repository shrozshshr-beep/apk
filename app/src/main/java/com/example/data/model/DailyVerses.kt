package com.example.data.model

import java.util.Calendar
import java.util.TimeZone

data class DailyVerse(
    val text: String,
    val reference: String
)

object DailyVerses {
    val verses: List<DailyVerse> = listOf(
        DailyVerse(
            "﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾",
            "سورة الرعد • الآية 28"
        ),
        DailyVerse(
            "﴿فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا﴾",
            "سورة الشرح • الآيتان 5–6"
        ),
        DailyVerse(
            "﴿وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ﴾",
            "سورة الطلاق • الآية 3"
        ),
        DailyVerse(
            "﴿رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ﴾",
            "سورة البقرة • الآية 201"
        ),
        DailyVerse(
            "﴿لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا﴾",
            "سورة البقرة • الآية 286"
        ),
        DailyVerse(
            "﴿وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ﴾",
            "سورة الضحى • الآية 5"
        ),
        DailyVerse(
            "﴿فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ﴾",
            "سورة البقرة • الآية 152"
        ),
        DailyVerse(
            "﴿إِنَّ اللَّهَ مَعَ الصَّابِرِينَ﴾",
            "سورة البقرة • الآية 153"
        ),
        DailyVerse(
            "﴿وَقُل رَّبِّ زِدْنِي عِلْمًا﴾",
            "سورة طه • الآية 114"
        ),
        DailyVerse(
            "﴿إِنَّ رَحْمَتَ اللَّهِ قَرِيبٌ مِّنَ الْمُحْسِنِينَ﴾",
            "سورة الأعراف • الآية 56"
        )
    )

    fun verseForDate(timeMillis: Long = System.currentTimeMillis(), timeZoneId: String? = null): DailyVerse {
        val tz = if (timeZoneId != null) TimeZone.getTimeZone(timeZoneId) else TimeZone.getDefault()
        val cal = Calendar.getInstance(tz).apply { this.timeInMillis = timeMillis }
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        return verses[dayOfYear % verses.size]
    }
}
