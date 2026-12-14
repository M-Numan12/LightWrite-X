package com.lightwritex.app.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lightwritex.app.core.constants.AppConstants
import com.lightwritex.app.core.constants.EmergencyConstants
import com.lightwritex.app.core.constants.MorseConstants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = AppConstants.PREFERENCES_NAME
)

data class UserSettings(
    val onboardingCompleted: Boolean = false,
    val detectionSensitivity: Float = EmergencyConstants.DEFAULT_SENSITIVITY,
    val countdownDuration: Int = EmergencyConstants.DEFAULT_COUNTDOWN_SECONDS,
    val autoSosEnabled: Boolean = true,
    val impactMonitoringEnabled: Boolean = false,
    val useAdaptiveThreshold: Boolean = true,
    val unitDurationMs: Long = MorseConstants.DEFAULT_UNIT_MS,
    val includeLocationInSos: Boolean = true,
    val enableNearbyOpticalSosFallback: Boolean = true,
    val storeCommunicationHistory: Boolean = true
)

class AppPreferences(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DETECTION_SENSITIVITY = floatPreferencesKey("detection_sensitivity")
        val COUNTDOWN_DURATION = intPreferencesKey("countdown_duration")
        val AUTO_SOS = booleanPreferencesKey("auto_sos")
        val IMPACT_MONITORING = booleanPreferencesKey("impact_monitoring")
        val USE_ADAPTIVE_THRESHOLD = booleanPreferencesKey("use_adaptive_threshold")
        val UNIT_DURATION_MS = longPreferencesKey("unit_duration_ms")
        val INCLUDE_LOCATION_IN_SOS = booleanPreferencesKey("include_location_in_sos")
        val OPTICAL_SOS_FALLBACK = booleanPreferencesKey("optical_sos_fallback")
        val STORE_HISTORY = booleanPreferencesKey("store_history")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            detectionSensitivity = prefs[Keys.DETECTION_SENSITIVITY] ?: EmergencyConstants.DEFAULT_SENSITIVITY,
            countdownDuration = prefs[Keys.COUNTDOWN_DURATION] ?: EmergencyConstants.DEFAULT_COUNTDOWN_SECONDS,
            autoSosEnabled = prefs[Keys.AUTO_SOS] ?: true,
            impactMonitoringEnabled = prefs[Keys.IMPACT_MONITORING] ?: false,
            useAdaptiveThreshold = prefs[Keys.USE_ADAPTIVE_THRESHOLD] ?: true,
            unitDurationMs = prefs[Keys.UNIT_DURATION_MS] ?: MorseConstants.DEFAULT_UNIT_MS,
            includeLocationInSos = prefs[Keys.INCLUDE_LOCATION_IN_SOS] ?: true,
            enableNearbyOpticalSosFallback = prefs[Keys.OPTICAL_SOS_FALLBACK] ?: true,
            storeCommunicationHistory = prefs[Keys.STORE_HISTORY] ?: true
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setDetectionSensitivity(sensitivity: Float) {
        context.dataStore.edit { it[Keys.DETECTION_SENSITIVITY] = sensitivity.coerceIn(0.1f, 1.0f) }
    }

    suspend fun setCountdownDuration(seconds: Int) {
        context.dataStore.edit {
            it[Keys.COUNTDOWN_DURATION] = seconds.coerceIn(
                EmergencyConstants.MIN_COUNTDOWN_SECONDS,
                EmergencyConstants.MAX_COUNTDOWN_SECONDS
            )
        }
    }

    suspend fun setAutoSosEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SOS] = enabled }
    }

    suspend fun setImpactMonitoringEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IMPACT_MONITORING] = enabled }
    }

    suspend fun setUseAdaptiveThreshold(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_ADAPTIVE_THRESHOLD] = enabled }
    }

    suspend fun setUnitDurationMs(durationMs: Long) {
        context.dataStore.edit {
            it[Keys.UNIT_DURATION_MS] = durationMs.coerceIn(
                MorseConstants.MIN_UNIT_MS,
                MorseConstants.MAX_UNIT_MS
            )
        }
    }

    suspend fun setIncludeLocationInSos(enabled: Boolean) {
        context.dataStore.edit { it[Keys.INCLUDE_LOCATION_IN_SOS] = enabled }
    }

    suspend fun setEnableNearbyOpticalSosFallback(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OPTICAL_SOS_FALLBACK] = enabled }
    }

    suspend fun setStoreCommunicationHistory(enabled: Boolean) {
        context.dataStore.edit { it[Keys.STORE_HISTORY] = enabled }
    }
}
