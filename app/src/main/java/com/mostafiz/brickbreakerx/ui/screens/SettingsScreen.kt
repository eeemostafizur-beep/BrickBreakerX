package com.mostafiz.brickbreakerx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mostafiz.brickbreakerx.data.GameSettings
import com.mostafiz.brickbreakerx.model.Difficulty
import com.mostafiz.brickbreakerx.ui.components.ScreenHeader
import com.mostafiz.brickbreakerx.ui.i18n.LocalStrings

@Composable
fun SettingsScreen(settings: GameSettings, onUpdate: ((GameSettings) -> GameSettings) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC))) {
        ScreenHeader(title = s.settingsTitle, onBack = onBack)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SettingsCard {
                Text(s.musicVolume((settings.musicVolume * 100).toInt()), fontWeight = FontWeight.Bold)
                Slider(value = settings.musicVolume, onValueChange = { v -> onUpdate { it.copy(musicVolume = v) } })
                Text(s.sfxVolume((settings.sfxVolume * 100).toInt()), fontWeight = FontWeight.Bold)
                Slider(value = settings.sfxVolume, onValueChange = { v -> onUpdate { it.copy(sfxVolume = v) } })
            }
            SettingsCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(s.vibrationFeedback, fontWeight = FontWeight.Bold)
                    Switch(checked = settings.vibrationEnabled, onCheckedChange = { c -> onUpdate { it.copy(vibrationEnabled = c) } })
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(s.tiltControl, fontWeight = FontWeight.Bold)
                    Switch(checked = settings.tiltControlEnabled, onCheckedChange = { c -> onUpdate { it.copy(tiltControlEnabled = c) } })
                }
                Spacer(Modifier.height(8.dp))
                Text(s.paddleSensitivity("%.1f".format(settings.controlSensitivity)), fontWeight = FontWeight.Bold)
                Slider(value = settings.controlSensitivity, valueRange = 0.6f..1.8f, onValueChange = { v -> onUpdate { it.copy(controlSensitivity = v) } })
            }
            SettingsCard {
                Text(s.difficultyLabel, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Difficulty.entries.forEach { diff ->
                        FilterChip(selected = settings.difficulty == diff, onClick = { onUpdate { it.copy(difficulty = diff) } }, label = { Text(s.difficultyName(diff)) })
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(s.languageLabel, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("EN" to "English", "BN" to "বাংলা").forEach { (code, label) ->
                        FilterChip(selected = settings.languageCode == code, onClick = { onUpdate { it.copy(languageCode = code) } }, label = { Text(label) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}
