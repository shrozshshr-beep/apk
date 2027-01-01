package com.example.sensor

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

data class GpsLocationResult(
    val latitude: Double,
    val longitude: Double,
    val label: String,
    val timeZoneId: String
)

object LocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<GpsLocationResult> {
        if (!hasLocationPermission(context)) {
            return Result.failure(Exception("يرجى منح إذن الموقع الجغرافي لحساب المواقيت واتجاه القبلة بدقة."))
        }
        val manager = context.getSystemService(LocationManager::class.java)
            ?: return Result.failure(Exception("خدمة الموقع غير متوفرة على هذا الجهاز."))

        val gpsEnabled = runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val networkEnabled = runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)

        if (!gpsEnabled && !networkEnabled) {
            return Result.failure(Exception("يرجى تفعيل خدمة الموقع (GPS) على الهاتف ثم إعادة المحاولة."))
        }

        // Try best last known location first
        val lastKnown = listOfNotNull(
            runCatching { manager.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull(),
            runCatching { manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull(),
            runCatching { manager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) }.getOrNull()
        ).maxByOrNull { it.time }

        val fresh = if (lastKnown != null && System.currentTimeMillis() - lastKnown.time < 5 * 60_000L) {
            lastKnown
        } else {
            withTimeoutOrNull(10_000L) {
                requestSingleUpdate(manager, if (gpsEnabled) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER)
            } ?: lastKnown
        }

        if (fresh == null) {
            return Result.failure(Exception("تعذر تحديد الإحداثيات الحالية. يمكنك اختيار المدينة يدويًا من القائمة."))
        }

        val label = resolveArabicCityLabel(context, fresh.latitude, fresh.longitude)
        val tzId = TimeZone.getDefault().id
        return Result.success(
            GpsLocationResult(
                latitude = fresh.latitude,
                longitude = fresh.longitude,
                label = label,
                timeZoneId = tzId
            )
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleUpdate(
        manager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                runCatching { manager.removeUpdates(this) }
                if (cont.isActive) cont.resume(location)
            }

            override fun onProviderDisabled(provider: String) {
                runCatching { manager.removeUpdates(this) }
                if (cont.isActive) cont.resume(null)
            }
        }
        try {
            manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
            cont.invokeOnCancellation {
                runCatching { manager.removeUpdates(listener) }
            }
        } catch (_: Exception) {
            if (cont.isActive) cont.resume(null)
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun resolveArabicCityLabel(context: Context, lat: Double, lon: Double): String =
        withContext(Dispatchers.IO) {
            try {
                if (Geocoder.isPresent()) {
                    val geocoder = Geocoder(context, Locale.forLanguageTag("ar"))
                    val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        suspendCancellableCoroutine { cont ->
                            geocoder.getFromLocation(lat, lon, 1) { list ->
                                if (cont.isActive) cont.resume(list)
                            }
                        }
                    } else {
                        geocoder.getFromLocation(lat, lon, 1)
                    }
                    val first = addresses?.firstOrNull()
                    val city = first?.locality ?: first?.subAdminArea ?: first?.adminArea
                    if (!city.isNullOrBlank()) return@withContext city
                }
            } catch (_: Exception) {
            }
            "موقعي الحالي"
        }
}
