package com.mostafiz.brickbreakerx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mostafiz.brickbreakerx.data.Achievements
import com.mostafiz.brickbreakerx.data.GameStats
import com.mostafiz.brickbreakerx.model.GameMode
import com.mostafiz.brickbreakerx.ui.components.ScreenHeader
import com.mostafiz.brickbreakerx.ui.i18n.LocalStrings

@Composable
fun HighScoresScreen(stats: GameStats, onBack: () -> Unit) {
    val s = LocalStrings.current
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC))) {
        ScreenHeader(title = s.highScoresTitle, onBack = onBack)
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.modeRecords, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    StatRow(s.modeTitle(GameMode.CLASSIC), "${stats.highScoreClassic}")
                    StatRow(s.modeTitle(GameMode.TIME_ATTACK), "${stats.highScoreTimeAttack}")
                    StatRow(s.modeTitle(GameMode.ENDLESS), "${stats.highScoreEndless}")
                    StatRow(s.modeTitle(GameMode.CHALLENGE), "${stats.highScoreChallenge}")
                }
            }
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.careerStats, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    StatRow(s.levelsUnlocked, "${stats.highestUnlockedLevel} / 100")
                    StatRow(s.totalGamesPlayed, "${stats.totalGamesPlayed}")
                    StatRow(s.bricksDestroyed, "${stats.totalBricksDestroyed}")
                    StatRow(s.powerUpsCollected, "${stats.totalPowerUpsCollected}")
                }
            }
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.achievementsTitle, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Achievements.allIds.forEach { id ->
                        val unlocked = stats.unlockedAchievements.contains(id)
                        Text(
                            text = (if (unlocked) s.unlockedTag else s.lockedTag) + s.achievementDesc(id),
                            color = if (unlocked) Color(0xFF059669) else Color(0xFF94A3B8),
                            fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color(0xFF475569))
        Text(value, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
    }
}
