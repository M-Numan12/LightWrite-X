package com.lightwritex.app.features.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.lightwritex.app.core.navigation.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("LightWrite X", fontWeight = FontWeight.Bold)
                        Text(
                            "Optical Comms & Offline SOS",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigate(Routes.SETTINGS) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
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
            // System Status Overview Card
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Phone Impact Monitoring",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (state.isImpactMonitoringActive) {
                                    "Active — ${state.countdownSeconds}s SOS countdown ready"
                                } else {
                                    "Inactive — toggle to monitor severe phone impacts"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.isImpactMonitoringActive,
                            onCheckedChange = { viewModel.toggleImpactMonitoring(it) }
                        )
                    }

                    StatusPillRow(
                        title = "Optical Recognition Mode",
                        value = if (state.useAdaptiveThreshold) "Adaptive Threshold" else "Fixed Threshold",
                        highlightColor = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Stats Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadgeCard(
                    label = "Contacts",
                    value = state.trustedContactsCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatBadgeCard(
                    label = "Messages",
                    value = state.messagesCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatBadgeCard(
                    label = "SOS Logs",
                    value = state.emergencyEventsCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "Optical Communication",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardActionCard(
                    title = "Send Light",
                    subtitle = "Flashlight Morse transmitter",
                    icon = Icons.Default.FlashlightOn,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onClick = { onNavigate(Routes.SENDER) },
                    modifier = Modifier.weight(1f)
                )
                DashboardActionCard(
                    title = "Receive Light",
                    subtitle = "Camera adaptive decoder",
                    icon = Icons.Default.CameraAlt,
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = { onNavigate(Routes.RECEIVER) },
                    modifier = Modifier.weight(1f)
                )
            }

            DashboardActionCard(
                title = "Morse Code Translator & Reference",
                subtitle = "Encode text to Morse, decode symbols, and inspect the alphabet",
                icon = Icons.Default.Translate,
                accentColor = MaterialTheme.colorScheme.tertiary,
                onClick = { onNavigate(Routes.MORSE) }
            )

            Text(
                text = "Emergency & Evaluation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardActionCard(
                    title = "Emergency SOS",
                    subtitle = "15s countdown, GPS & Optical SOS",
                    icon = Icons.Default.Warning,
                    accentColor = MaterialTheme.colorScheme.error,
                    onClick = { onNavigate(Routes.EMERGENCY) },
                    modifier = Modifier.weight(1f)
                )
                DashboardActionCard(
                    title = "Trusted Contacts",
                    subtitle = "Manage SOS SMS recipients",
                    icon = Icons.Default.Contacts,
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = { onNavigate(Routes.CONTACTS) },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardActionCard(
                    title = "Performance Lab",
                    subtitle = "Adaptive vs Fixed accuracy",
                    icon = Icons.Default.Analytics,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onClick = { onNavigate(Routes.PERFORMANCE) },
                    modifier = Modifier.weight(1f)
                )
                DashboardActionCard(
                    title = "History",
                    subtitle = "Messages & SOS audit log",
                    icon = Icons.Default.History,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    onClick = { onNavigate(Routes.HISTORY) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
