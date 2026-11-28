package com.mostafiz.brickbreakerx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mostafiz.brickbreakerx.ui.components.ScreenHeader
import com.mostafiz.brickbreakerx.ui.i18n.LocalStrings

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val s = LocalStrings.current
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC))) {
        ScreenHeader(title = s.aboutTitle, onBack = onBack)
        Surface(modifier = Modifier.fillMaxWidth().padding(16.dp), shape = RoundedCornerShape(18.dp), color = Color.White, shadowElevation = 2.dp) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(s.appTitle, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Text(s.aboutVersion, color = Color(0xFF64748B), fontSize = 13.sp)
                Text(s.aboutBody1, color = Color(0xFF334155))
                Text(s.aboutBody2, color = Color(0xFF334155))
            }
        }
    }
}
