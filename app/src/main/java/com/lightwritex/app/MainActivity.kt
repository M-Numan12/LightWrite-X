package com.lightwritex.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import com.lightwritex.app.core.constants.AppConstants
import com.lightwritex.app.core.navigation.AppNavigation
import com.lightwritex.app.core.theme.LightWriteXTheme

class MainActivity : ComponentActivity() {

    private val openEmergencyTrigger = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIncomingIntent(intent)

        val container = (application as LightWriteXApplication).container

        setContent {
            LightWriteXTheme {
                AppNavigation(
                    container = container,
                    openEmergencyImmediately = openEmergencyTrigger.value,
                    onEmergencyDeepLinkConsumed = { openEmergencyTrigger.value = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == AppConstants.ACTION_OPEN_EMERGENCY_COUNTDOWN) {
            openEmergencyTrigger.value = true
        }
    }
}
