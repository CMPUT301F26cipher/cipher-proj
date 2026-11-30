package com.example.cipherappproject.ui.map
/*
--------------------------------------------------------------------------------------
Program Name: LocationLookup.kt
Date Written: 2026-11-29
Author: Nethmini
Purpose: Device location (Near me) and place name lookup (Find on map).
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini   1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used Anthropic Claude Opus 5.5 heavily for Google Maps and location API interaction, 2026-11-29
 */
import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.coroutines.resume

private const val LOCATION_TIMEOUT_MS = 10_000L

/** True if the app may read the device's approximate location. */
fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

/**
 * The device's approximate location. Falls back to the last known one.
 *
 * @return the location, or null if there is no permission or it can't be found
 */
@SuppressLint("MissingPermission")
suspend fun currentLocation(context: Context): GeoPoint? {
    if (!hasLocationPermission(context)) return null
    val client = LocationServices.getFusedLocationProviderClient(context)
    val cancelToken = CancellationTokenSource()
    val request = CurrentLocationRequest.Builder()
        .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
        .setDurationMillis(LOCATION_TIMEOUT_MS)
        .build()

    return suspendCancellableCoroutine { continuation ->
        continuation.invokeOnCancellation { cancelToken.cancel() }
        client.getCurrentLocation(request, cancelToken.token).addOnCompleteListener { current ->
            val location = if (current.isSuccessful) current.result else null
            if (location != null) {
                continuation.resume(GeoPoint(location.latitude, location.longitude))
            } else {
                client.lastLocation.addOnCompleteListener { last ->
                    val known = if (last.isSuccessful) last.result else null
                    continuation.resume(known?.let { GeoPoint(it.latitude, it.longitude) })
                }
            }
        }
    }
}

/**
 * Looks up a place name, e.g. "Hinton, AB".
 *
 * @return the place's location, or null if it is not found
 * @throws IOException if the lookup service can't be reached
 */
suspend fun findPlace(context: Context, name: String): GeoPoint? {
    if (!Geocoder.isPresent()) throw IOException("No geocoder on this device")
    val geocoder = Geocoder(context)

    val addresses: List<Address> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        suspendCancellableCoroutine { continuation ->
            geocoder.getFromLocationName(name, 1, object : Geocoder.GeocodeListener {
                override fun onGeocode(addresses: MutableList<Address>) {
                    continuation.resume(addresses)
                }

                override fun onError(errorMessage: String?) {
                    continuation.resumeWith(Result.failure(IOException(errorMessage)))
                }
            })
        }
    } else {
        withContext(Dispatchers.IO) {
            @Suppress("DEPRECATION")
            geocoder.getFromLocationName(name, 1).orEmpty()
        }
    }
    return addresses.firstOrNull()?.let { GeoPoint(it.latitude, it.longitude) }
}
