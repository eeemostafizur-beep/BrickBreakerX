package com.mostafiz.brickbreakerx.data

import com.mostafiz.brickbreakerx.model.Difficulty
import com.mostafiz.brickbreakerx.model.GameMode
import kotlinx.serialization.Serializable

@Serializable
data class GameSettings(
    val musicVolume: Float = 0.45f,
    val sfxVolume: Float = 0.85f,
    val vibrationEnabled: Boolean = true,
    val controlSensitivity: Float = 1.0f,
    val tiltControlEnabled: Boolean = false,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val languageCode: String = "EN"
)

@Serializable
data class GameStats(
    val highScoreClassic: Int = 0,
    val highScoreTimeAttack: Int = 0,
    val highScoreEndless: Int = 0,
    val highScoreChallenge: Int = 0,
    val highestUnlockedLevel: Int = 1,
    val lastPlayedLevel: Int = 1,
    val completedLevelStars: Map<Int, Int> = emptyMap(),
    val totalGamesPlayed: Int = 0,
    val totalBricksDestroyed: Int = 0,
    val totalPowerUpsCollected: Int = 0,
    val unlockedAchievements: Set<String> = emptySet()
) {
    fun highScoreFor(mode: GameMode): Int = when (mode) {
        GameMode.CLASSIC -> highScoreClassic
        GameMode.TIME_ATTACK -> highScoreTimeAttack
        GameMode.ENDLESS -> highScoreEndless
        GameMode.CHALLENGE -> highScoreChallenge
    }
}

@Serializable
data class SavedGameData(
    val settings: GameSettings = GameSettings(),
    val stats: GameStats = GameStats()
)

object Achievements {
    val allIds = listOf(
        "FIRST_CLEAR",
        "BRICK_SMASHER_500",
        "BRICK_MASTER_2500",
        "POWER_COLLECTOR",
        "WORLD_CONQUEROR",
        "HIGH_ROLLER",
        "PERFECTIONIST"
    )
}
