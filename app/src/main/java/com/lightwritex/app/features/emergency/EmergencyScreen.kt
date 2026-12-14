package com.lightwritex.app.features.emergency

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lightwritex.app.features.fall_detection.FallViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(
    emergencyViewModel: EmergencyViewModel,
    fallViewModel: FallViewModel,
    onOpenContacts: () -> Unit,
    onOpenSosStatus: () -> Unit
) {
    val state by emergencyViewModel.emergencyState.collectAsState()
    val contacts by emergencyViewModel.trustedContacts.collectAsState()
    val isMonitoring by fallViewModel.isMonitoring.collectAsState()
    val telemetry by fallViewModel.telemetry.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Emergency SOS") }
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
            when (state.phase) {
                EmergencyPhase.COUNTDOWN_ACTIVE -> {
                    EmergencyCountdownCard(
                        remainingSeconds = state.remainingSeconds,
                        totalSeconds = state.totalCountdownSeconds,
                        triggerReason = state.triggerReason,
                        onCancel = emergencyViewModel::cancelCountdown,
                        onSendImmediately = emergencyViewModel::sendImmediately
                    )
                }

                EmergencyPhase.EXECUTING_SOS -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.error)
                            Text(
                                text = "Capturing One-Time GPS & Sending SOS...",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                else -> {
                    // Main Manual SOS Trigger Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Emergency SOS Workflow",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Starts a cancellable countdown, captures your current GPS coordinates once, dispatches SMS to ${contacts.size} trusted contact(s), and activates Nearby Optical SOS if cellular is unavailable.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Button(
                                onClick = { emergencyViewModel.startEmergencyCountdown("Manual Emergency SOS Trigger") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Trigger Emergency SOS Countdown", fontWeight = FontWeight.Bold)
                            }

                            if (state.phase == EmergencyPhase.CANCELLED) {
                                Text(
                                    text = "Previous SOS alert was safely cancelled — no message was sent.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }

            // Latest SOS Execution Status Banner
            state.lastReport?.let { report ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Latest SOS Status",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = report.statusSummary, style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (report.smsResult.requiresComposerFallback && report.recipientPhones.isNotEmpty()) {
                                Button(
                                    onClick = { emergencyViewModel.openSmsComposerFallback() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Sms, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Open SMS Fallback")
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenSosStatus,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Full SOS Report")
                            }
                        }
                    }
                }
            }

            // Nearby Optical SOS Flashlight Beacon
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Nearby Optical SOS Beacon (Offline)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Flashes Morse SOS (... --- ...) continuously so a nearby compatible camera within line of sight can detect your emergency when cellular service is unavailable.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (state.isOpticalBeaconActive) {
                        Button(
                            onClick = emergencyViewModel::stopNearbyOpticalSosBeacon,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Stop Optical SOS Beacon")
                        }
                    } else {
                        OutlinedButton(
                            onClick = emergencyViewModel::startNearbyOpticalSosBeacon,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.FlashlightOn, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Start Nearby Optical SOS Beacon")
                        }
                    }
                }
            }

            // Phone Impact Detection Sensor Control
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Sensors, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Phone Impact Detection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (isMonitoring) "Foreground service active" else "Tap switch to enable",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isMonitoring,
                            onCheckedChange = { fallViewModel.toggleMonitoring(it) }
                        )
                    }

                    Text(
                        text = String.format(
                            Locale.US,
                            "Live Sensors — Accel: %.2f m/s²  |  Gyro: %.2f rad/s",
                            telemetry.accelerationMs2,
                            telemetry.gyroscopeRadS
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = fallViewModel::simulateSevereImpact,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Simulate Impact")
                        }
                        OutlinedButton(
                            onClick = onOpenContacts,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Contacts, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Contacts (${contacts.size})")
                        }
                    }

                    Text(
                        text = "Safety Note: Sensor monitoring detects severe phone impact, not guaranteed body falls. Remote SMS requires cellular signal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
