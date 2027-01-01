package com.example.domain

import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerName
import com.example.data.model.PrayerTimeItem
import com.example.data.model.PrayerTimesResult
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object PrayerCalculator {

    fun calculateForDate(
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        cityName: String,
        method: CalculationMethod,
        madhab: AsrMadhab,
        nowMillis: Long = System.currentTimeMillis(),
        targetDateMillis: Long = nowMillis
    ): PrayerTimesResult {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            timeInMillis = targetDateMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

        // Compute timezone offset at local noon to handle DST transition days cleanly.
        val noonMillis = cal.timeInMillis + 12L * 3_600_000L
        val tzOffsetHours = tz.getOffset(noonMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val (declRad, eqTimeHours) = sunPosition(jd)

        val dhuhrHours = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqTimeHours)
        val sunriseHours = dhuhrHours - hourAngle(latitude, declRad, -0.8333)
        val sunsetHours = dhuhrHours + hourAngle(latitude, declRad, -0.8333)

        val nightDuration = fixHour(sunriseHours + 24.0 - sunsetHours)

        val rawFajrAngle = -method.fajrAngle
        val fajrDelta = hourAngleOrNull(latitude, declRad, rawFajrAngle)
        val fajrHours = if (fajrDelta != null) {
            dhuhrHours - fajrDelta
        } else {
            // Angle-based high-latitude fallback
            sunriseHours - (method.fajrAngle / 60.0) * nightDuration
        }

        val asrAltDeg = asrAltitudeDeg(latitude, declRad, madhab.shadowFactor)
        val asrHours = dhuhrHours + hourAngle(latitude, declRad, asrAltDeg)

        val maghribHours = sunsetHours
        val ishaHours = if (method.ishaIntervalMinutes != null) {
            maghribHours + method.ishaIntervalMinutes / 60.0
        } else {
            val angle = method.ishaAngle ?: 17.0
            val ishaDelta = hourAngleOrNull(latitude, declRad, -angle)
            if (ishaDelta != null) {
                dhuhrHours + ishaDelta
            } else {
                maghribHours + (angle / 60.0) * nightDuration
            }
        }

        // Standard slight safety rounding: +1 min for Dhuhr so sun has passed zenith
        val rawMap = listOf(
            PrayerName.FAJR to fajrHours,
            PrayerName.SUNRISE to sunriseHours,
            PrayerName.DHUHR to dhuhrHours + (1.0 / 60.0),
            PrayerName.ASR to asrHours,
            PrayerName.MAGHRIB to maghribHours,
            PrayerName.ISHA to ishaHours
        )

        val baseItems = rawMap.map { (prayer, decimalHours) ->
            val totalMinutes = (fixHour(decimalHours) * 60.0).roundToInt().coerceIn(0, 23 * 60 + 59)
            val hour = totalMinutes / 60
            val minute = totalMinutes % 60
            val itemCal = Calendar.getInstance(tz).apply {
                timeInMillis = cal.timeInMillis
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            PrayerTimeItem(
                prayer = prayer,
                hour = hour,
                minute = minute,
                epochMillis = itemCal.timeInMillis,
                formatted12h = formatArabic12Hour(hour, minute)
            )
        }

        val nextObligatory = baseItems
            .firstOrNull { it.prayer.isObligatory && it.epochMillis > nowMillis }

        val itemsWithNext = baseItems.map { item ->
            item.copy(isNext = nextObligatory != null && item.prayer == nextObligatory.prayer)
        }

        val resolvedNext = nextObligatory ?: run {
            // All obligatory prayers passed today -> next is tomorrow's Fajr
            val tomorrowMillis = cal.timeInMillis + 24L * 3_600_000L
            val tomorrowCal = Calendar.getInstance(tz).apply {
                timeInMillis = tomorrowMillis
            }
            val tYear = tomorrowCal.get(Calendar.YEAR)
            val tMonth = tomorrowCal.get(Calendar.MONTH) + 1
            val tDay = tomorrowCal.get(Calendar.DAY_OF_MONTH)
            val tTzHours = tz.getOffset(tomorrowMillis + 12L * 3_600_000L) / 3_600_000.0
            val tJd = julianDate(tYear, tMonth, tDay) - longitude / (15.0 * 24.0)
            val (tDecl, tEqT) = sunPosition(tJd)
            val tDhuhr = fixHour(12.0 + tTzHours - longitude / 15.0 - tEqT)
            val tSunrise = tDhuhr - hourAngle(latitude, tDecl, -0.8333)
            val tSunset = tDhuhr + hourAngle(latitude, tDecl, -0.8333)
            val tNight = fixHour(tSunrise + 24.0 - tSunset)
            val tFajrDelta = hourAngleOrNull(latitude, tDecl, -method.fajrAngle)
            val tFajr = if (tFajrDelta != null) tDhuhr - tFajrDelta else tSunrise - (method.fajrAngle / 60.0) * tNight
            val totalMinutes = (fixHour(tFajr) * 60.0).roundToInt().coerceIn(0, 23 * 60 + 59)
            val h = totalMinutes / 60
            val m = totalMinutes % 60
            tomorrowCal.set(Calendar.HOUR_OF_DAY, h)
            tomorrowCal.set(Calendar.MINUTE, m)
            tomorrowCal.set(Calendar.SECOND, 0)
            tomorrowCal.set(Calendar.MILLISECOND, 0)
            PrayerTimeItem(
                prayer = PrayerName.FAJR,
                hour = h,
                minute = m,
                epochMillis = tomorrowCal.timeInMillis,
                formatted12h = formatArabic12Hour(h, m),
                isNext = true
            )
        }

        return PrayerTimesResult(
            dateKey = dateKey,
            cityName = cityName,
            method = method,
            madhab = madhab,
            times = itemsWithNext,
            nextPrayer = resolvedNext,
            timeZoneId = timeZoneId
        )
    }

    fun formatArabic12Hour(hour24: Int, minute: Int): String {
        val period = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, minute, period)
    }

    fun formatCountdown(millisRemaining: Long): String {
        val safe = millisRemaining.coerceAtLeast(0L)
        val totalSeconds = safe / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = Math.toRadians(fixAngle(357.529 + 0.98560028 * d))
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = Math.toRadians(fixAngle(q + 1.915 * sin(g) + 0.020 * sin(2.0 * g)))
        val e = Math.toRadians(23.439 - 0.00000036 * d)

        val raDeg = Math.toDegrees(atan2(cos(e) * sin(l), cos(l)))
        val raHours = fixHour(raDeg / 15.0)
        val eqTimeHours = fixDeltaHour(q / 15.0 - raHours)
        val declRad = asin(sin(e) * sin(l))
        return declRad to eqTimeHours
    }

    private fun hourAngleOrNull(latDeg: Double, declRad: Double, altitudeDeg: Double): Double? {
        val latRad = Math.toRadians(latDeg)
        val altRad = Math.toRadians(altitudeDeg)
        val numerator = sin(altRad) - sin(latRad) * sin(declRad)
        val denominator = cos(latRad) * cos(declRad)
        if (abs(denominator) < 1e-9) return null
        val cosH = numerator / denominator
        if (cosH < -1.0 || cosH > 1.0) return null
        return Math.toDegrees(acos(cosH)) / 15.0
    }

    private fun hourAngle(latDeg: Double, declRad: Double, altitudeDeg: Double): Double {
        val latRad = Math.toRadians(latDeg)
        val altRad = Math.toRadians(altitudeDeg)
        val cosH = ((sin(altRad) - sin(latRad) * sin(declRad)) /
            (cos(latRad) * cos(declRad))).coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(cosH)) / 15.0
    }

    private fun asrAltitudeDeg(latDeg: Double, declRad: Double, shadowFactor: Int): Double {
        val latRad = Math.toRadians(latDeg)
        val angleDiff = abs(latRad - declRad)
        val cotAlt = shadowFactor.toDouble() + tan(angleDiff)
        return Math.toDegrees(atan(1.0 / cotAlt))
    }

    private fun fixAngle(deg: Double): Double {
        var a = deg % 360.0
        if (a < 0) a += 360.0
        return a
    }

    private fun fixHour(h: Double): Double {
        var r = h % 24.0
        if (r < 0) r += 24.0
        return r
    }

    private fun fixDeltaHour(h: Double): Double {
        var r = h
        while (r < -12.0) r += 24.0
        while (r > 12.0) r -= 24.0
        return r
    }
}
