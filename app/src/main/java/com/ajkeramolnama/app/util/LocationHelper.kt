package com.ajkeramolnama.app.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

sealed class LocationResult {
    data class Success(val latitude: Double, val longitude: Double, val placeName: String) : LocationResult()
    data object PermissionDenied : LocationResult()
    data class Error(val message: String) : LocationResult()
}

class LocationHelper(private val context: Context) {

    fun hasLocationPermission(): Boolean {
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
    suspend fun fetchCurrentLocation(): LocationResult {
        if (!hasLocationPermission()) {
            return LocationResult.PermissionDenied
        }
        return try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            val location = client.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                cts.token
            ).await() ?: client.lastLocation.await()

            if (location == null) {
                LocationResult.Error("GPS signal unavailable. Please enable device location.")
            } else {
                val placeName = reverseGeocode(location.latitude, location.longitude)
                LocationResult.Success(location.latitude, location.longitude, placeName)
            }
        } catch (e: Exception) {
            LocationResult.Error(e.localizedMessage ?: "Failed to obtain GPS coordinates")
        }
    }

    private suspend fun reverseGeocode(lat: Double, lng: Double): String = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCoroutine { cont ->
                    geocoder.getFromLocation(lat, lng, 1) { addresses ->
                        val addr = addresses.firstOrNull()
                        val label = listOfNotNull(
                            addr?.locality ?: addr?.subAdminArea,
                            addr?.countryName
                        ).joinToString(", ")
                        cont.resume(label.ifBlank { "%.3f, %.3f".format(lat, lng) })
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lng, 1)
                val addr = addresses?.firstOrNull()
                val label = listOfNotNull(
                    addr?.locality ?: addr?.subAdminArea,
                    addr?.countryName
                ).joinToString(", ")
                label.ifBlank { "%.3f, %.3f".format(lat, lng) }
            }
        } catch (_: Exception) {
            "%.3f, %.3f".format(lat, lng)
        }
    }
}
