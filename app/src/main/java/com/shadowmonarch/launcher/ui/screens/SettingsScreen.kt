package com.shadowmonarch.launcher.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shadowmonarch.launcher.ui.LauncherUiState
import com.shadowmonarch.launcher.ui.theme.CardBlack
import com.shadowmonarch.launcher.ui.theme.DeepViolet
import com.shadowmonarch.launcher.ui.theme.ElectricViolet
import com.shadowmonarch.launcher.ui.theme.MidnightBlue
import com.shadowmonarch.launcher.ui.theme.Obsidian

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onNicknameChange: (String) -> Unit,
    onRamChange: (Int) -> Unit,
    onPresetChange: (String) -> Unit,
    onResolutionChange: (String) -> Unit
) {
    var nickname by remember(state.settings.nickname) {
        mutableStateOf(state.settings.nickname)
    }

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(MidnightBlue, DeepViolet, Obsidian))
        )
    ) {
        Column(
            Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Settings", style = MaterialTheme.typography.headlineSmall)
            }

            SettingsCard(title = "Offline player") {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = {
                        nickname = it
                        onNicknameChange(it)
                    },
                    isError = state.nicknameError != null,
                    supportingText = {
                        Text(state.nicknameError ?: "Offline profile; Microsoft authentication is not used.")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Minecraft Java username") }
                )
            }

            SettingsCard(title = "Memory allocation") {
                val ramGb = state.settings.ramMb / 1024f
                Text(
                    "${"%.1f".format(ramGb)} GB",
                    style = MaterialTheme.typography.titleLarge,
                    color = ElectricViolet
                )
                Slider(
                    value = state.settings.ramMb.toFloat(),
                    onValueChange = { onRamChange(it.toInt()) },
                    valueRange = 1024f..3072f,
                    steps = 7,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Recommended for 4 GB RAM: 1–2 GB. The launcher reserves memory for Android.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFAFA0CA)
                )
            }

            SettingsCard(title = "Graphics preset") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Low", "Balanced", "High", "Custom").forEach { preset ->
                        FilterChip(
                            selected = state.settings.graphicsPreset == preset,
                            onClick = { onPresetChange(preset) },
                            label = { Text(preset) }
                        )
                    }
                }
            }

            SettingsCard(title = "Resolution") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Native", "1080p", "720p").forEach { resolution ->
                        FilterChip(
                            selected = state.settings.resolution == resolution,
                            onClick = { onResolutionChange(resolution) },
                            label = { Text(resolution) }
                        )
                    }
                }
            }

            SettingsCard(title = "Stage status") {
                Text("Version catalog: planned for Stage 2")
                Spacer(Modifier.height(4.dp))
                Text("Java runtime: not integrated")
                Spacer(Modifier.height(4.dp))
                Text("PLAY: deliberately unavailable until a real launch runtime exists")
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBlack)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
