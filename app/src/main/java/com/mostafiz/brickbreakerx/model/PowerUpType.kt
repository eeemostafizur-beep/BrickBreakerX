package com.mostafiz.brickbreakerx.model

enum class PowerUpType(
    val code: String,
    val label: String,
    val durationSec: Float,
    val colorArgb: Long
) {
    MULTI_BALL("M", "Multi Ball", 0f, 0xFF3B82F6),
    FIRE_BALL("F", "Fire Ball", 10f, 0xFFF97316),
    WIDE_PADDLE("W", "Wide Paddle", 14f, 0xFF10B981),
    LASER_PADDLE("L", "Laser Paddle", 12f, 0xFFEF4444),
    SLOW_BALL("S", "Slow Ball", 10f, 0xFF06B6D4),
    EXTRA_LIFE("+1", "Extra Life", 0f, 0xFFEC4899),
    STICKY_PADDLE("G", "Sticky Paddle", 14f, 0xFF8B5CF6),
    SHIELD("SH", "Shield", 0f, 0xFF14B8A6),
    MEGA_BALL("MG", "Mega Ball", 10f, 0xFFEAB308)
}
