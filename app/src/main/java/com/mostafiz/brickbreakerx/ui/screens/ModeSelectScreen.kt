package com.mostafiz.brickbreakerx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mostafiz.brickbreakerx.model.GameMode
import com.mostafiz.brickbreakerx.ui.components.ScreenHeader
import com.mostafiz.brickbreakerx.ui.i18n.LocalStrings

@Composable
fun ModeSelectScreen(onSelectMode: (GameMode) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC))) {
        ScreenHeader(title = s.gameModesTitle, onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            GameMode.entries.forEach { mode ->
                Surface(modifier = Modifier.fillMaxWidth().clickable { onSelectMode(mode) }, shape = RoundedCornerShape(18.dp), color = Color.White, shadowElevation = 3.dp) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(s.modeTitle(mode), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0284C7))
                        Spacer(Modifier.height(4.dp))
                        Text(s.modeSubtitle(mode), fontSize = 14.sp, color = Color(0xFF475569))
                    }
                }
            }
        }
    }
}
