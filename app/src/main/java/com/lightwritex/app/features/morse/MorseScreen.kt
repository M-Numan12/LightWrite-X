package com.lightwritex.app.features.morse

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MorseScreen(
    viewModel: MorseViewModel,
    onBack: () -> Unit,
    onOpenHistory: () -> Unit,
    onSendViaFlashlight: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Morse Code Lab") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenHistory) {
                        Icon(Icons.Default.History, contentDescription = "Morse History")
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
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = state.isEncodeMode,
                    onClick = { viewModel.onModeChanged(true) },
                    label = { Text("Text → Morse") }
                )
                FilterChip(
                    selected = !state.isEncodeMode,
                    onClick = { viewModel.onModeChanged(false) },
                    label = { Text("Morse → Text") }
                )
            }

            if (state.isEncodeMode) {
                OutlinedTextField(
                    value = state.plainText,
                    onValueChange = viewModel::onPlainTextChanged,
                    label = { Text("Enter Plain Text") },
                    placeholder = { Text("e.g., SOS HELP NEEDED") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Encoded Morse Code", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = state.morseText.ifBlank { "Morse output appears here..." },
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    value = state.morseText,
                    onValueChange = viewModel::onMorseTextChanged,
                    label = { Text("Enter Morse Code (. - space /)") },
                    placeholder = { Text("e.g., ... --- ... / .... . .-.. .--.") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Decoded Text", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = state.plainText.ifBlank { "Decoded text appears here..." },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            state.errorMessage?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            state.infoMessage?.let {
                Text(text = it, color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodyMedium)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (state.plainText.isNotBlank()) {
                            onSendViaFlashlight(state.plainText)
                        }
                    },
                    enabled = state.plainText.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.FlashlightOn, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Transmit")
                }

                OutlinedButton(
                    onClick = viewModel::saveConversionToHistory,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save")
                }
            }

            Text(
                text = "International Morse Alphabet Reference",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MorseAlphabet.charToMorse.entries.take(36).forEach { (ch, code) ->
                    AssistChip(
                        onClick = {
                            if (state.isEncodeMode) {
                                viewModel.onPlainTextChanged(state.plainText + ch)
                            } else {
                                val sep = if (state.morseText.isBlank()) "" else " "
                                viewModel.onMorseTextChanged(state.morseText + sep + code)
                            }
                        },
                        label = { Text("$ch  $code", fontFamily = FontFamily.Monospace) }
                    )
                }
            }
        }
    }
}
