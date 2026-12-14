package com.lightwritex.app.features.receiver

import android.Manifest
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lightwritex.app.core.permissions.PermissionManager
import com.lightwritex.app.core.permissions.rememberSinglePermissionLauncher
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiverScreen(
    viewModel: ReceiverViewModel
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(PermissionManager.isGranted(context, Manifest.permission.CAMERA))
    }

    val requestCameraPermission = rememberSinglePermissionLauncher(Manifest.permission.CAMERA) { granted ->
        hasCameraPermission = granted
    }

    val cameraManager = remember { CameraManager(context) }

    DisposableEffect(Unit) {
        onDispose {
            cameraManager.shutdown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Optical Receiver") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Threshold Mode Switch (FYP Adaptive vs Fixed comparison)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = state.useAdaptiveThreshold,
                    onClick = { viewModel.toggleAdaptiveThreshold(true) },
                    label = { Text("Adaptive Threshold") }
                )
                FilterChip(
                    selected = !state.useAdaptiveThreshold,
                    onClick = { viewModel.toggleAdaptiveThreshold(false) },
                    label = { Text("Fixed Threshold") }
                )
            }

            // Camera Preview + Target ROI Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                                val analyzer = CameraAnalyzer { luminance, ts ->
                                    viewModel.onBrightnessSample(luminance, ts)
                                }
                                cameraManager.bindCamera(
                                    lifecycleOwner = lifecycleOwner,
                                    previewView = this,
                                    analyzer = analyzer,
                                    onError = viewModel::onCameraError
                                )
                            }
                        }
                    )

                    // Target ROI Reticle
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .border(
                                width = 3.dp,
                                color = if (state.recognition.isLightDetected) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                    )

                    // Top-left live HUD badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        val rec = state.recognition
                        Text(
                            text = String.format(
                                Locale.US,
                                "LUM %.0f | AMB %.0f | THR %.0f",
                                rec.filteredBrightness,
                                rec.ambientBaseline,
                                rec.activeThreshold
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Camera permission is required for optical reception.",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = requestCameraPermission) {
                            Text("Grant Camera Permission")
                        }
                    }
                }
            }

            state.cameraError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            // Real-Time Signal Waveform (Brightness vs Adaptive Threshold)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Signal Intensity vs Threshold", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = if (state.recognition.isLightDetected) "PULSE HIGH" else "DARK / IDLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.recognition.isLightDetected) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    SignalWaveformChart(
                        brightnessPoints = state.brightnessHistory,
                        thresholdPoints = state.thresholdHistory,
                        signalColor = MaterialTheme.colorScheme.primary,
                        thresholdColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                    )
                }
            }

            // Decoded Output Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (state.recognition.isSosDetected) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (state.recognition.isSosDetected) {
                            "EMERGENCY OPTICAL SOS RECEIVED"
                        } else {
                            "Decoded Message"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (state.recognition.isSosDetected) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = state.recognition.decodedText.ifBlank { "Waiting for light pulses..." },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Morse: ${state.recognition.rawMorseBuffer.ifBlank { "—" }}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "Symbol Confidence: %.0f%%  •  %s",
                            state.recognition.confidencePercent,
                            state.statusMessage
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.isScanning) {
                    Button(
                        onClick = viewModel::stopAndSave,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Stop & Save")
                    }
                } else {
                    Button(
                        onClick = viewModel::startScanning,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start Scanning")
                    }
                }

                OutlinedButton(
                    onClick = viewModel::clearDecodedBuffer,
                    modifier = Modifier.weight(0.6f)
                ) {
                    Icon(Icons.Default.Clear, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear")
                }
            }

            OutlinedButton(
                onClick = { viewModel.runDemoSimulation("SOS HELP") },
                enabled = !state.isScanning,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Science, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Simulate Optical Signal (Single-Device / Emulator Test)")
            }
        }
    }
}

@Composable
private fun SignalWaveformChart(
    brightnessPoints: List<Float>,
    thresholdPoints: List<Float>,
    signalColor: Color,
    thresholdColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(8.dp))) {
        val w = size.width
        val h = size.height
        if (brightnessPoints.size < 2) return@Canvas

        val stepX = w / (brightnessPoints.size - 1).coerceAtLeast(1)

        val signalPath = Path()
        brightnessPoints.forEachIndexed { idx, value ->
            val x = idx * stepX
            val y = h - (value.coerceIn(0f, 255f) / 255f) * h
            if (idx == 0) signalPath.moveTo(x, y) else signalPath.lineTo(x, y)
        }
        drawPath(path = signalPath, color = signalColor, style = Stroke(width = 3f))

        if (thresholdPoints.size == brightnessPoints.size) {
            val thrPath = Path()
            thresholdPoints.forEachIndexed { idx, value ->
                val x = idx * stepX
                val y = h - (value.coerceIn(0f, 255f) / 255f) * h
                if (idx == 0) thrPath.moveTo(x, y) else thrPath.lineTo(x, y)
            }
            drawPath(path = thrPath, color = thresholdColor, style = Stroke(width = 2f))
        }

        // Baseline grid line at 50%
        drawLine(
            color = Color.White.copy(alpha = 0.12f),
            start = Offset(0f, h / 2f),
            end = Offset(w, h / 2f),
            strokeWidth = 1f
        )
    }
}
