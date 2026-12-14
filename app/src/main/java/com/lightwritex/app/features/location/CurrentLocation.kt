package com.lightwritex.app.features.location

import com.lightwritex.app.data.models.LocationData
import com.lightwritex.app.data.models.LocationSource

data class CurrentLocation(
    val latitude: Double?,
    val longitude: Double?,
    val accuracyMeters: Float? = null,
    val source: LocationSource = LocationSource.UNAVAILABLE,
    val note: String = "Location unavailable"
) {
    fun toLocationData(): LocationData = LocationData(
        latitude = latitude,
        longitude = longitude,
        accuracyMeters = accuracyMeters,
        source = source
    )
}
