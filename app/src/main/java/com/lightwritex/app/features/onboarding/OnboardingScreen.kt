package com.lightwritex.app.features.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lightwritex.app.core.permissions.PermissionManager
import com.lightwritex.app.core.permissions.rememberMultiplePermissionsLauncher

private data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val highlight: String
)

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onCompleted: () -> Unit
) {
    val context = LocalContext.current
    var currentPage by remember { mutableIntStateOf(0) }
    var permissionStatus by remember { mutableStateOf(PermissionManager.getStatus(context)) }

    val requestPermissions = rememberMultiplePermissionsLauncher {
        permissionStatus = PermissionManager.getStatus(context)
    }

    val pages = remember {
        listOf(
            OnboardingPage(
                title = "Offline Optical Communication",
                description = "Send text messages using your phone's flashlight as Morse light pulses and receive them on another phone's camera — without Internet, Wi-Fi, or Bluetooth.",
                icon = Icons.Default.FlashlightOn,
                highlight = "Works completely offline via line-of-sight light signals"
            ),
            OnboardingPage(
                title = "Adaptive Signal Recognition",
                description = "Real-time ambient brightness tracking, noise filtering, and adaptive thresholding keep optical decoding accurate across dim indoor rooms and bright lighting.",
                icon = Icons.Default.CameraAlt,
                highlight = "Compare Adaptive vs Fixed threshold in Performance Lab"
            ),
            OnboardingPage(
                title = "Phone Impact Alert & SOS",
                description = "Monitors accelerometer and gyroscope for severe phone impacts, starts a cancellable 15-second countdown, captures one-time GPS location, sends SMS (or composer fallback), and offers Nearby Optical SOS.",
                icon = Icons.Default.Warning,
                highlight = "Safety note: detects phone impact, not guaranteed body fall detection; remote SMS needs cellular service."
            ),
            OnboardingPage(
                title = "Permissions & Privacy Control",
                description = "All optical processing runs locally on your device. Location is captured once only during SOS (no live tracking). Grant permissions below to unlock full functionality.",
                icon = Icons.Default.Security,
                highlight = "Camera • Location (One-Time) • SMS (Optional) • Notifications"
            )
        )
    }

    val page = pages[currentPage]

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Step ${currentPage + 1} of ${pages.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = { viewModel.completeOnboarding(onCompleted) }) {
                    Text("Skip")
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = page.icon,
                        contentDescription = page.title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Text(
                    text = page.title,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = page.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = page.highlight,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    )
                }

                if (currentPage == pages.lastIndex) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PermissionStatusRow("Camera (Optical Receiver)", permissionStatus.cameraGranted)
                            PermissionStatusRow("Location (One-Time SOS)", permissionStatus.hasAnyLocation)
                            PermissionStatusRow("SMS (Direct SOS)", permissionStatus.sendSmsGranted)
                            PermissionStatusRow("Notifications (Alerts)", permissionStatus.notificationsGranted)
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = requestPermissions,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Grant Permissions Now")
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    pages.indices.forEach { idx ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (idx == currentPage) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx == currentPage) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (currentPage > 0) {
                        OutlinedButton(
                            onClick = { currentPage-- },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Back")
                        }
                    }
                    Button(
                        onClick = {
                            if (currentPage < pages.lastIndex) {
                                currentPage++
                            } else {
                                viewModel.completeOnboarding(onCompleted)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (currentPage < pages.lastIndex) "Next" else "Get Started")
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionStatusRow(label: String, granted: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = if (granted) "Granted" else "Not Granted",
            style = MaterialTheme.typography.labelLarge,
            color = if (granted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
        )
    }
}
