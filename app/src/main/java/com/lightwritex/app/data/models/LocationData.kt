package com.lightwritex.app.data.models

enum class LocationSource {
    FRESH_GPS,
    LAST_KNOWN,
    UNAVAILABLE
}

data class LocationData(
    val latitude: Double?,
    val longitude: Double?,
    val accuracyMeters: Float? = null,
    val source: LocationSource = LocationSource.UNAVAILABLE,
    val timestamp: Long = System.currentTimeMillis()
) {
    val isAvailable: Boolean get() = latitude != null && longitude != null
}
