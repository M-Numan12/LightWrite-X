package com.lightwritex.app.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lightwritex.app.core.constants.EmergencyConstants
import com.lightwritex.app.core.permissions.PermissionManager
import com.lightwritex.app.core.permissions.rememberMultiplePermissionsLauncher
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.userSettings.collectAsState()
    val banner by viewModel.statusBanner.collectAsState()
    var permStatus by remember { mutableStateOf(PermissionManager.getStatus(context)) }

    val requestPermissions = rememberMultiplePermissionsLauncher {
        permStatus = PermissionManager.getStatus(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Privacy") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            banner?.let { msg ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Text(
                        text = msg,
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Detection & Countdown Settings
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Detection & Emergency", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Text(
                        text = String.format(
                            Locale.US,
                            "Phone Impact Sensitivity: %.0f%%",
                            settings.detectionSensitivity * 100f
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = settings.detectionSensitivity,
                        onValueChange = viewModel::updateSensitivity,
                        valueRange = 0.1f..1.0f
                    )

                    Text(
                        text = "SOS Countdown Duration: ${settings.countdownDuration} seconds",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = settings.countdownDuration.toFloat(),
                        onValueChange = { viewModel.updateCountdownSeconds(it.toInt()) },
                        valueRange = EmergencyConstants.MIN_COUNTDOWN_SECONDS.toFloat()..EmergencyConstants.MAX_COUNTDOWN_SECONDS.toFloat()
                    )

                    SettingsSwitchRow(
                        title = "Auto-Trigger SOS Countdown on Impact",
                        subtitle = "Starts cancellable countdown when severe impact is detected",
                        checked = settings.autoSosEnabled,
                        onCheckedChange = viewModel::updateAutoSos
                    )

                    SettingsSwitchRow(
                        title = "Adaptive Optical Threshold (Default)",
                        subtitle = "Automatically adjusts for ambient brightness changes",
                        checked = settings.useAdaptiveThreshold,
                        onCheckedChange = viewModel::updateAdaptiveThreshold
                    )
                }
            }

            // Privacy Controls
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Privacy & Safety Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    SettingsSwitchRow(
                        title = "Include One-Time GPS in SOS",
                        subtitle = "Captures location once on SOS trigger (no live tracking)",
                        checked = settings.includeLocationInSos,
                        onCheckedChange = viewModel::updateIncludeLocation
                    )

                    SettingsSwitchRow(
                        title = "Nearby Optical SOS Fallback",
                        subtitle = "Flash Morse SOS when cellular SMS is unavailable",
                        checked = settings.enableNearbyOpticalSosFallback,
                        onCheckedChange = viewModel::updateOpticalSosFallback
                    )

                    SettingsSwitchRow(
                        title = "Store Local Communication History",
                        subtitle = "Saves sent/received Morse messages locally in Room DB",
                        checked = settings.storeCommunicationHistory,
                        onCheckedChange = viewModel::updateStoreHistory
                    )
                }
            }

            // Permissions Status
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Android Permissions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    PermissionLine("Camera", permStatus.cameraGranted)
                    PermissionLine("Fine/Coarse Location", permStatus.hasAnyLocation)
                    PermissionLine("Direct SMS", permStatus.sendSmsGranted)
                    PermissionLine("Notifications", permStatus.notificationsGranted)
                    OutlinedButton(
                        onClick = requestPermissions,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Request / Refresh Permissions")
                    }
                }
            }

            // Platform Limitations Disclosure (Section 9 & 13)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Important Limitations & Safety Notes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "• Remote SOS delivery via SMS requires cellular network service.\n" +
                            "• Nearby Optical SOS only alerts compatible receivers within line of sight.\n" +
                            "• Sensors detect severe phone impact, not guaranteed body falls.\n" +
                            "• Location is captured once per SOS — continuous tracking is never enabled.\n" +
                            "• Battery optimization, force-stop, or revoked permissions may interrupt background monitoring.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = viewModel::clearAllLocalData,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Delete All Local App Data")
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PermissionLine(name: String, granted: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(name, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = if (granted) "Granted" else "Not Granted",
            style = MaterialTheme.typography.labelLarge,
            color = if (granted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
        )
    }
}
