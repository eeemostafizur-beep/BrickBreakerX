package com.mostafiz.brickbreakerx.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mostafiz.brickbreakerx.model.GameMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "brick_breaker_x_store")

class GameRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val keyData = stringPreferencesKey("saved_game_data_v1")

    val gameDataFlow: Flow<SavedGameData> = context.dataStore.data.map { prefs ->
        decode(prefs[keyData])
    }

    suspend fun updateSettings(transform: (GameSettings) -> GameSettings) {
        context.dataStore.edit { prefs ->
            val current = decode(prefs[keyData])
            prefs[keyData] = json.encodeToString(current.copy(settings = transform(current.settings)))
        }
    }

    suspend fun recordLevelComplete(mode: GameMode, level: Int, score: Int, stars: Int, bricks: Int, powerUps: Int) {
        context.dataStore.edit { prefs ->
            val current = decode(prefs[keyData])
            val s = current.stats
            val updatedStars = s.completedLevelStars.toMutableMap().apply {
                val prev = this[level] ?: 0
                if (stars > prev) this[level] = stars
            }
            val nextUnlocked = if (mode == GameMode.CLASSIC) maxOf(s.highestUnlockedLevel, (level + 1).coerceAtMost(100)) else s.highestUnlockedLevel
            val newBricks = s.totalBricksDestroyed + bricks
            val newPowerUps = s.totalPowerUpsCollected + powerUps
            val updatedStats = s.copy(
                highScoreClassic = if (mode == GameMode.CLASSIC) maxOf(s.highScoreClassic, score) else s.highScoreClassic,
                highScoreTimeAttack = if (mode == GameMode.TIME_ATTACK) maxOf(s.highScoreTimeAttack, score) else s.highScoreTimeAttack,
                highScoreEndless = if (mode == GameMode.ENDLESS) maxOf(s.highScoreEndless, score) else s.highScoreEndless,
                highScoreChallenge = if (mode == GameMode.CHALLENGE) maxOf(s.highScoreChallenge, score) else s.highScoreChallenge,
                highestUnlockedLevel = nextUnlocked,
                lastPlayedLevel = if (mode == GameMode.CLASSIC) (level + 1).coerceAtMost(100) else s.lastPlayedLevel,
                completedLevelStars = updatedStars,
                totalGamesPlayed = s.totalGamesPlayed + 1,
                totalBricksDestroyed = newBricks,
                totalPowerUpsCollected = newPowerUps,
                unlockedAchievements = evaluateAchievements(s.unlockedAchievements, nextUnlocked, score, stars, newBricks, newPowerUps, true)
            )
            prefs[keyData] = json.encodeToString(current.copy(stats = updatedStats))
        }
    }

    suspend fun recordGameOver(mode: GameMode, score: Int, bricks: Int, powerUps: Int) {
        context.dataStore.edit { prefs ->
            val current = decode(prefs[keyData])
            val s = current.stats
            val newBricks = s.totalBricksDestroyed + bricks
            val newPowerUps = s.totalPowerUpsCollected + powerUps
            val updatedStats = s.copy(
                highScoreClassic = if (mode == GameMode.CLASSIC) maxOf(s.highScoreClassic, score) else s.highScoreClassic,
                highScoreTimeAttack = if (mode == GameMode.TIME_ATTACK) maxOf(s.highScoreTimeAttack, score) else s.highScoreTimeAttack,
                highScoreEndless = if (mode == GameMode.ENDLESS) maxOf(s.highScoreEndless, score) else s.highScoreEndless,
                highScoreChallenge = if (mode == GameMode.CHALLENGE) maxOf(s.highScoreChallenge, score) else s.highScoreChallenge,
                totalGamesPlayed = s.totalGamesPlayed + 1,
                totalBricksDestroyed = newBricks,
                totalPowerUpsCollected = newPowerUps,
                unlockedAchievements = evaluateAchievements(s.unlockedAchievements, s.highestUnlockedLevel, score, 0, newBricks, newPowerUps, s.completedLevelStars.isNotEmpty())
            )
            prefs[keyData] = json.encodeToString(current.copy(stats = updatedStats))
        }
    }

    private fun decode(raw: String?): SavedGameData {
        if (raw.isNullOrBlank()) return SavedGameData()
        return runCatching { json.decodeFromString<SavedGameData>(raw) }.getOrDefault(SavedGameData())
    }

    private fun evaluateAchievements(
        existing: Set<String>, highestUnlocked: Int, score: Int, stars: Int,
        totalBricks: Int, totalPowerUps: Int, completedAny: Boolean
    ): Set<String> {
        val set = existing.toMutableSet()
        if (completedAny) set.add("FIRST_CLEAR")
        if (totalBricks >= 500) set.add("BRICK_SMASHER_500")
        if (totalBricks >= 2500) set.add("BRICK_MASTER_2500")
        if (totalPowerUps >= 25) set.add("POWER_COLLECTOR")
        if (highestUnlocked >= 11) set.add("WORLD_CONQUEROR")
        if (score >= 10000) set.add("HIGH_ROLLER")
        if (stars >= 3) set.add("PERFECTIONIST")
        return set
    }
}
