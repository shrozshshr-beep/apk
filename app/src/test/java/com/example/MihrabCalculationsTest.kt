package com.example

import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerName
import com.example.domain.PrayerCalculator
import com.example.domain.QiblaCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class MihrabCalculationsTest {

    @Test
    fun cairoPrayerTimes_followLogicalOrderAndHanafiAsrLater() {
        val tz = TimeZone.getTimeZone("Africa/Cairo")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.JANUARY, 15, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val shafii = PrayerCalculator.calculateForDate(
            latitude = 30.0444,
            longitude = 31.2357,
            timeZoneId = "Africa/Cairo",
            cityName = "القاهرة",
            method = CalculationMethod.EGYPTIAN,
            madhab = AsrMadhab.SHAFII,
            nowMillis = cal.timeInMillis,
            targetDateMillis = cal.timeInMillis
        )
        val hanafi = PrayerCalculator.calculateForDate(
            latitude = 30.0444,
            longitude = 31.2357,
            timeZoneId = "Africa/Cairo",
            cityName = "القاهرة",
            method = CalculationMethod.EGYPTIAN,
            madhab = AsrMadhab.HANAFI,
            nowMillis = cal.timeInMillis,
            targetDateMillis = cal.timeInMillis
        )

        val times = shafii.times.associateBy { it.prayer }
        val fajr = times[PrayerName.FAJR]!!
        val sunrise = times[PrayerName.SUNRISE]!!
        val dhuhr = times[PrayerName.DHUHR]!!
        val asr = times[PrayerName.ASR]!!
        val maghrib = times[PrayerName.MAGHRIB]!!
        val isha = times[PrayerName.ISHA]!!

        assertTrue(fajr.epochMillis < sunrise.epochMillis)
        assertTrue(sunrise.epochMillis < dhuhr.epochMillis)
        assertTrue(dhuhr.epochMillis < asr.epochMillis)
        assertTrue(asr.epochMillis < maghrib.epochMillis)
        assertTrue(maghrib.epochMillis < isha.epochMillis)

        // Mid-January Cairo sanity window
        assertEquals(5, fajr.hour)
        assertEquals(12, dhuhr.hour)
        assertEquals(17, maghrib.hour)

        // Hanafi Asr must be later than Shafi'i Asr
        val hanafiAsr = hanafi.times.first { it.prayer == PrayerName.ASR }
        assertTrue(hanafiAsr.epochMillis > asr.epochMillis)
    }

    @Test
    fun makkahUmmAlQura_ishaIs90MinutesAfterMaghrib() {
        val tz = TimeZone.getTimeZone("Asia/Riyadh")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.MARCH, 20, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val result = PrayerCalculator.calculateForDate(
            latitude = 21.4225,
            longitude = 39.8262,
            timeZoneId = "Asia/Riyadh",
            cityName = "مكة المكرمة",
            method = CalculationMethod.UMM_AL_QURA,
            madhab = AsrMadhab.SHAFII,
            nowMillis = cal.timeInMillis,
            targetDateMillis = cal.timeInMillis
        )
        val maghrib = result.times.first { it.prayer == PrayerName.MAGHRIB }
        val isha = result.times.first { it.prayer == PrayerName.ISHA }
        val diffMinutes = (isha.epochMillis - maghrib.epochMillis) / 60_000L
        assertEquals(90L, diffMinutes)
    }

    @Test
    fun qiblaBearingAndDistance_forCairoAreAccurate() {
        val info = QiblaCalculator.calculate(latitude = 30.0444, longitude = 31.2357)
        // Cairo Qibla bearing is ~136° SE, distance ~1,287 km
        assertTrue("Expected bearing near 136°, got ${info.bearingFromTrueNorthDeg}", info.bearingFromTrueNorthDeg in 134.0..138.0)
        assertTrue("Expected distance near 1287 km, got ${info.distanceKm}", info.distanceKm in 1260.0..1315.0)
        assertEquals("الجنوب الشرقي", info.cardinalHintArabic)
    }

    @Test
    fun shortestAngleDelta_wrapsAroundNorthCleanly() {
        assertEquals(20.0, QiblaCalculator.shortestAngleDelta(10.0, 350.0), 0.01)
        assertEquals(-20.0, QiblaCalculator.shortestAngleDelta(350.0, 10.0), 0.01)
    }
}
