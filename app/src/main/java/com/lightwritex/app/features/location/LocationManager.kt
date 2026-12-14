package com.lightwritex.app.features.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.lightwritex.app.data.models.LocationSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Captures the device's GPS location ONCE on demand for emergency SOS.
 * Does NOT perform continuous background or live tracking.
 */
class LocationManager(private val context: Context) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun captureOneTimeLocation(timeoutMs: Long = 6000L): CurrentLocation {
        if (!LocationPermission.hasAnyLocationPermission(context)) {
            return CurrentLocation(
                latitude = null,
                longitude = null,
                source = LocationSource.UNAVAILABLE,
                note = "Location permission not granted."
            )
        }

        val priority = if (LocationPermission.hasFineLocation(context)) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val freshLocation = withTimeoutOrNull(timeoutMs) {
            fetchCurrentFix(priority)
        }

        if (freshLocation != null) {
            return CurrentLocation(
                latitude = freshLocation.latitude,
                longitude = freshLocation.longitude,
                accuracyMeters = freshLocation.accuracy,
                source = LocationSource.FRESH_GPS,
                note = "Fresh one-time GPS fix captured."
            )
        }

        val lastKnown = withTimeoutOrNull(2000L) {
            fetchLastKnownLocation()
        }

        if (lastKnown != null) {
            return CurrentLocation(
                latitude = lastKnown.latitude,
                longitude = lastKnown.longitude,
                accuracyMeters = lastKnown.accuracy,
                source = LocationSource.LAST_KNOWN,
                note = "Fresh GPS unavailable; using last-known location."
            )
        }

        return CurrentLocation(
            latitude = null,
            longitude = null,
            source = LocationSource.UNAVAILABLE,
            note = "GPS location unavailable (no satellite fix)."
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchCurrentFix(priority: Int): Location? = suspendCancellableCoroutine { cont ->
        val tokenSource = CancellationTokenSource()
        cont.invokeOnCancellation { tokenSource.cancel() }

        fusedClient.getCurrentLocation(priority, tokenSource.token)
            .addOnSuccessListener { location ->
                if (cont.isActive) cont.resume(location)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(null)
            }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchLastKnownLocation(): Location? = suspendCancellableCoroutine { cont ->
        fusedClient.lastLocation
            .addOnSuccessListener { location ->
                if (cont.isActive) cont.resume(location)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(null)
            }
    }
}
