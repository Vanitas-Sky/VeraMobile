package com.vera.mobile.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.vera.mobile.data.location.LocationData
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class LocationTracker(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    /**
     * Verifica si se cuentan con los permisos de GPS (Fine o Coarse Location).
     */
    fun hasLocationPermission(): Boolean {
        val finePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return finePermission || coarsePermission
    }

    /**
     * Revisa si los servicios de localización/GPS del dispositivo están activados.
     */
    fun isLocationEnabled(): Boolean {
        if (locationManager == null) return false
        val gpsEnabled = try {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        } catch (e: Exception) {
            false
        }
        val networkEnabled = try {
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        } catch (e: Exception) {
            false
        }
        return gpsEnabled || networkEnabled
    }

    /**
     * Obtiene la ubicación actual desde el sensor GPS del dispositivo.
     */
    suspend fun getCurrentLocation(): LocationData? = suspendCancellableCoroutine { continuation ->
        if (!hasLocationPermission() || locationManager == null) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }

        try {
            // Intentar obtener última ubicación conocida primero
            val lastGpsLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val lastNetworkLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

            val bestLocation = when {
                lastGpsLocation != null && lastNetworkLocation != null -> {
                    if (lastGpsLocation.time > lastNetworkLocation.time) lastGpsLocation else lastNetworkLocation
                }
                lastGpsLocation != null -> lastGpsLocation
                else -> lastNetworkLocation
            }

            if (bestLocation != null && (System.currentTimeMillis() - bestLocation.time) < 60_000) {
                continuation.resume(bestLocation.toLocationData())
                return@suspendCancellableCoroutine
            }

            // Solicitar actualización única si no hay datos recientes
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    locationManager.removeUpdates(this)
                    if (continuation.isActive) {
                        continuation.resume(location.toLocationData())
                    }
                }
                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {}
            }

            val provider = if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                LocationManager.GPS_PROVIDER
            } else {
                LocationManager.NETWORK_PROVIDER
            }

            @Suppress("DEPRECATION")
            locationManager.requestSingleUpdate(provider, listener, null)

            continuation.invokeOnCancellation {
                locationManager.removeUpdates(listener)
            }
        } catch (e: SecurityException) {
            if (continuation.isActive) {
                continuation.resume(null)
            }
        } catch (e: Exception) {
            if (continuation.isActive) {
                continuation.resume(null)
            }
        }
    }

    private fun Location.toLocationData(): LocationData {
        val latStr = String.format(java.util.Locale.US, "%.4f", latitude)
        val lngStr = String.format(java.util.Locale.US, "%.4f", longitude)
        return LocationData(
            latitude = latitude,
            longitude = longitude,
            accuracy = accuracy,
            altitude = altitude,
            provider = provider ?: "GPS",
            timestamp = time,
            addressName = "Coordenadas GPS ($latStr, $lngStr)"
        )
    }
}
