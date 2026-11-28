package com.mostafiz.brickbreakerx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mostafiz.brickbreakerx.data.GameStats
import com.mostafiz.brickbreakerx.ui.components.ArcadeButton
import com.mostafiz.brickbreakerx.ui.i18n.LocalStrings
import com.mostafiz.brickbreakerx.ui.theme.BrandPrimary
import com.mostafiz.brickbreakerx.ui.theme.BrandSecondary

@Composable
fun MainMenuScreen(
    stats: GameStats,
    onPlayNew: () -> Unit,
    onContinue: () -> Unit,
    onLevels: () -> Unit,
    onModes: () -> Unit,
    onHighScores: () -> Unit,
    onSettings: () -> Unit,
    onAbout: () -> Unit
) {
    val s = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFE0F2FE))))
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.size(28.dp, 12.dp).background(Color(0xFF0284C7), RoundedCornerShape(4.dp)))
                    Box(Modifier.size(28.dp, 12.dp).background(Color(0xFFF97316), RoundedCornerShape(4.dp)))
                    Box(Modifier.size(28.dp, 12.dp).background(Color(0xFF10B981), RoundedCornerShape(4.dp)))
                    Box(Modifier.size(28.dp, 12.dp).background(Color(0xFF6366F1), RoundedCornerShape(4.dp)))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(s.appTitle, fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A), letterSpacing = 1.2.sp)
            Text(s.appTagline, fontSize = 14.sp, color = Color(0xFF475569), fontWeight = FontWeight.Medium)
        }

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (stats.lastPlayedLevel > 1) {
                ArcadeButton(s.continueLevel(stats.lastPlayedLevel), onContinue, Modifier.fillMaxWidth(), BrandPrimary)
                ArcadeButton(s.newGame, onPlayNew, Modifier.fillMaxWidth(), BrandSecondary)
            } else {
                ArcadeButton(s.play, onPlayNew, Modifier.fillMaxWidth(), BrandPrimary)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ArcadeButton(s.levels, onLevels, Modifier.weight(1f), Color(0xFF0F172A))
                ArcadeButton(s.modes, onModes, Modifier.weight(1f), Color(0xFF4F46E5))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onHighScores, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(14.dp)) {
                    Text(s.scores, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onSettings, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(14.dp)) {
                    Text(s.settings, fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(s.bestScore(stats.highScoreClassic), fontWeight = FontWeight.Bold, color = Color(0xFF334155))
            TextButton(onClick = onAbout) { Text(s.about, fontWeight = FontWeight.SemiBold) }
        }
    }
}
