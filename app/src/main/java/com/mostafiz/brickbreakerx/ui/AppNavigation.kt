package com.mostafiz.brickbreakerx.ui

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mostafiz.brickbreakerx.audio.SoundManager
import com.mostafiz.brickbreakerx.data.GameRepository
import com.mostafiz.brickbreakerx.data.SavedGameData
import com.mostafiz.brickbreakerx.model.GameMode
import com.mostafiz.brickbreakerx.ui.i18n.LocalStrings
import com.mostafiz.brickbreakerx.ui.i18n.stringsFor
import com.mostafiz.brickbreakerx.ui.screens.*
import kotlinx.coroutines.launch

private sealed interface Screen {
    data object MainMenu : Screen
    data class Gameplay(val mode: GameMode, val level: Int) : Screen
    data object LevelSelect : Screen
    data object ModeSelect : Screen
    data object Settings : Screen
    data object HighScores : Screen
    data object About : Screen
}

@Composable
fun AppNavigation(repository: GameRepository, soundManager: SoundManager) {
    val savedData by repository.gameDataFlow.collectAsStateWithLifecycle(initialValue = SavedGameData())
    val scope = rememberCoroutineScope()
    var currentScreen by remember { mutableStateOf<Screen>(Screen.MainMenu) }
    var previousScreen by remember { mutableStateOf<Screen>(Screen.MainMenu) }

    LaunchedEffect(savedData.settings) {
        soundManager.sfxVolume = savedData.settings.sfxVolume
        soundManager.vibrationEnabled = savedData.settings.vibrationEnabled
        soundManager.updateMusicVolume(savedData.settings.musicVolume)
    }

    CompositionLocalProvider(LocalStrings provides stringsFor(savedData.settings.languageCode)) {
        when (val screen = currentScreen) {
            Screen.MainMenu -> MainMenuScreen(
                stats = savedData.stats,
                onPlayNew = { currentScreen = Screen.Gameplay(GameMode.CLASSIC, 1) },
                onContinue = { currentScreen = Screen.Gameplay(GameMode.CLASSIC, savedData.stats.lastPlayedLevel) },
                onLevels = { currentScreen = Screen.LevelSelect },
                onModes = { currentScreen = Screen.ModeSelect },
                onHighScores = { currentScreen = Screen.HighScores },
                onSettings = {
                    previousScreen = Screen.MainMenu
                    currentScreen = Screen.Settings
                },
                onAbout = { currentScreen = Screen.About }
            )
            is Screen.Gameplay -> GamePlayScreen(
                mode = screen.mode,
                startLevel = screen.level,
                savedData = savedData,
                repository = repository,
                soundManager = soundManager,
                onExitToMenu = { currentScreen = Screen.MainMenu },
                onOpenSettings = {
                    previousScreen = screen
                    currentScreen = Screen.Settings
                }
            )
            Screen.LevelSelect -> LevelSelectScreen(
                stats = savedData.stats,
                onSelectLevel = { lvl -> currentScreen = Screen.Gameplay(GameMode.CLASSIC, lvl) },
                onBack = { currentScreen = Screen.MainMenu }
            )
            Screen.ModeSelect -> ModeSelectScreen(
                onSelectMode = { mode -> currentScreen = Screen.Gameplay(mode, 1) },
                onBack = { currentScreen = Screen.MainMenu }
            )
            Screen.Settings -> SettingsScreen(
                settings = savedData.settings,
                onUpdate = { transform -> scope.launch { repository.updateSettings(transform) } },
                onBack = { currentScreen = previousScreen }
            )
            Screen.HighScores -> HighScoresScreen(
                stats = savedData.stats,
                onBack = { currentScreen = Screen.MainMenu }
            )
            Screen.About -> AboutScreen(onBack = { currentScreen = Screen.MainMenu })
        }
    }
}
