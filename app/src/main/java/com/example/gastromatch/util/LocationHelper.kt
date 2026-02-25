package com.example.gastromatch.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Helper to get device location and reverse-geocode to city name.
 */
class LocationHelper(private val context: Context) {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    /**
     * Check if location permission is granted
     */
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Get city name from current GPS location.
     * Returns null if permission denied or location unavailable.
     */
    /**
     * Get current GPS location.
     * Returns null if permission denied or unavailable.
     */
    @Suppress("MissingPermission")
    suspend fun getLastLocation(): android.location.Location? {
        if (!hasLocationPermission()) return null

        return try {
            suspendCancellableCoroutine { cont ->
                val cancellationToken = CancellationTokenSource()
                fusedClient.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    cancellationToken.token
                ).addOnSuccessListener { loc ->
                    cont.resume(loc)
                }.addOnFailureListener {
                    cont.resume(null)
                }

                cont.invokeOnCancellation {
                    cancellationToken.cancel()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get city name from current GPS location.
     * Returns null if permission denied or location unavailable.
     */
    suspend fun getCityName(): String? {
        val location = getLastLocation() ?: return null
        return reverseGeocode(location.latitude, location.longitude)
    }

    private fun reverseGeocode(lat: Double, lon: Double): String? {
        return try {
            @Suppress("DEPRECATION")
            val geocoder = Geocoder(context, Locale("tr", "TR"))
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            addresses?.firstOrNull()?.let { address ->
                // Try subAdminArea (ilçe), then adminArea (şehir)
                address.subAdminArea ?: address.adminArea ?: address.locality
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
