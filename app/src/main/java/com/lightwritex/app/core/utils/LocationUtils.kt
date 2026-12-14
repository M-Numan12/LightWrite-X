package com.lightwritex.app.core.utils

import java.util.Locale

object LocationUtils {
    fun formatCoordinates(latitude: Double?, longitude: Double?): String {
        if (latitude == null || longitude == null) return "Unavailable"
        return String.format(Locale.US, "%.6f, %.6f", latitude, longitude)
    }

    fun buildMapsUrl(latitude: Double, longitude: Double): String {
        return String.format(Locale.US, "https://maps.google.com/?q=%.6f,%.6f", latitude, longitude)
    }

    fun isValidCoordinate(latitude: Double?, longitude: Double?): Boolean {
        if (latitude == null || longitude == null) return false
        return latitude in -90.0..90.0 && longitude in -180.0..180.0
    }
}
