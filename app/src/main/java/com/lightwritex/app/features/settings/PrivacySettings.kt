package com.lightwritex.app.features.settings

data class PrivacySettings(
    val includeLocationInSos: Boolean = true,
    val enableNearbyOpticalSosFallback: Boolean = true,
    val storeCommunicationHistory: Boolean = true
)
