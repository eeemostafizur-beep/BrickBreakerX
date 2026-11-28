package com.mostafiz.brickbreakerx.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BrandPrimary = Color(0xFF0284C7)
val BrandSecondary = Color(0xFFF97316)
val BrandSurface = Color(0xFFF8FAFC)
val BrandCard = Color(0xFFFFFFFF)
val BrandInk = Color(0xFF0F172A)
val BrandMuted = Color(0xFF475569)

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    secondary = BrandSecondary,
    onSecondary = Color.White,
    background = BrandSurface,
    onBackground = BrandInk,
    surface = BrandCard,
    onSurface = BrandInk,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = BrandMuted
)

@Composable
fun BrickBreakerXTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColorScheme, content = content)
}
