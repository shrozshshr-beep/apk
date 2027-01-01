package com.example.domain

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class QiblaInfo(
    val bearingFromTrueNorthDeg: Double,
    val distanceKm: Double,
    val cardinalHintArabic: String
)

object QiblaCalculator {
    const val KAABA_LATITUDE = 21.422487
    const val KAABA_LONGITUDE = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    fun calculate(latitude: Double, longitude: Double): QiblaInfo {
        val phi1 = Math.toRadians(latitude)
        val phi2 = Math.toRadians(KAABA_LATITUDE)
        val deltaLambda = Math.toRadians(KAABA_LONGITUDE - longitude)

        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        val bearing = ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0)

        val deltaPhi = Math.toRadians(KAABA_LATITUDE - latitude)
        val a = sin(deltaPhi / 2) * sin(deltaPhi / 2) +
            cos(phi1) * cos(phi2) * sin(deltaLambda / 2) * sin(deltaLambda / 2)
        val c = 2 * atan2(sqrt(a), sqrt((1 - a).coerceAtLeast(0.0)))
        val distanceKm = EARTH_RADIUS_KM * c

        val cardinal = when {
            bearing >= 337.5 || bearing < 22.5 -> "الشمال"
            bearing < 67.5 -> "الشمال الشرقي"
            bearing < 112.5 -> "الشرق"
            bearing < 157.5 -> "الجنوب الشرقي"
            bearing < 202.5 -> "الجنوب"
            bearing < 247.5 -> "الجنوب الغربي"
            bearing < 292.5 -> "الغرب"
            else -> "الشمال الغربي"
        }

        return QiblaInfo(
            bearingFromTrueNorthDeg = bearing,
            distanceKm = distanceKm,
            cardinalHintArabic = cardinal
        )
    }

    /**
     * Shortest signed angle delta (-180..+180) between device heading and Qibla bearing.
     */
    fun shortestAngleDelta(targetDeg: Double, currentHeadingDeg: Double): Double {
        var delta = (targetDeg - currentHeadingDeg) % 360.0
        if (delta > 180.0) delta -= 360.0
        if (delta < -180.0) delta += 360.0
        return delta
    }
}
