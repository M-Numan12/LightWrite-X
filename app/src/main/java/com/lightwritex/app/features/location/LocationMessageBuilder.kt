package com.lightwritex.app.features.location

import com.lightwritex.app.core.utils.DateTimeUtils
import com.lightwritex.app.core.utils.LocationUtils
import com.lightwritex.app.data.models.LocationSource

object LocationMessageBuilder {
    fun buildEmergencyText(
        triggerReason: String,
        location: CurrentLocation?,
        includeLocation: Boolean = true,
        timestampMs: Long = System.currentTimeMillis()
    ): String {
        val timeText = DateTimeUtils.formatTimestamp(timestampMs)
        val header = "EMERGENCY SOS (LightWrite X): $triggerReason at $timeText."
        if (!includeLocation || location == null) {
            return "$header Location sharing disabled or unavailable."
        }

        return when {
            location.latitude != null && location.longitude != null -> {
                val coords = LocationUtils.formatCoordinates(location.latitude, location.longitude)
                val mapUrl = LocationUtils.buildMapsUrl(location.latitude, location.longitude)
                val label = when (location.source) {
                    LocationSource.FRESH_GPS -> "One-time GPS"
                    LocationSource.LAST_KNOWN -> "Last-known location (fresh GPS unavailable)"
                    LocationSource.UNAVAILABLE -> "Location unavailable"
                }
                "$header $label: $coords ($mapUrl)"
            }
            else -> "$header GPS location unavailable."
        }
    }
}
