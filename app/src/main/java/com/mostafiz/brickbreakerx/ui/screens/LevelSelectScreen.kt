package com.mostafiz.brickbreakerx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mostafiz.brickbreakerx.data.GameStats
import com.mostafiz.brickbreakerx.levels.LevelRepository
import com.mostafiz.brickbreakerx.ui.components.ScreenHeader
import com.mostafiz.brickbreakerx.ui.i18n.LocalStrings

@Composable
fun LevelSelectScreen(stats: GameStats, onSelectLevel: (Int) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC))) {
        ScreenHeader(title = s.selectLevelTitle, onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(LevelRepository.worlds) { world ->
                Surface(shape = RoundedCornerShape(18.dp), color = Color.White, shadowElevation = 2.dp) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(s.worldHeader(world.index + 1, world.name), fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color(world.accentArgb))
                        Text(world.subtitle, fontSize = 12.sp, color = Color(0xFF64748B))
                        Spacer(Modifier.height(10.dp))
                        for (row in 0..1) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (col in 0..4) {
                                    val lvl = world.index * 10 + row * 5 + col + 1
                                    val unlocked = lvl <= stats.highestUnlockedLevel
                                    val stars = stats.completedLevelStars[lvl] ?: 0
                                    Surface(
                                        modifier = Modifier.weight(1f).height(58.dp).clickable(enabled = unlocked) { onSelectLevel(lvl) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (unlocked) Color(world.bgBottomArgb) else Color(0xFFE2E8F0)
                                    ) {
                                        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                            if (unlocked) {
                                                Text("$lvl", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                                Row {
                                                    repeat(3) { starIdx ->
                                                        Icon(Icons.Default.Star, null, tint = if (starIdx < stars) Color(0xFFF59E0B) else Color(0xFFCBD5E1), modifier = Modifier.size(11.dp))
                                                    }
                                                }
                                            } else {
                                                Icon(Icons.Default.Lock, contentDescription = s.locked, tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            if (row == 0) Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}
