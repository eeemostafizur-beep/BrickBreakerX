package com.mostafiz.brickbreakerx.model

import kotlinx.serialization.Serializable

@Serializable
enum class GameMode(val title: String, val subtitle: String) {
    CLASSIC("Classic", "Clear all 100 handcrafted levels across 10 worlds"),
    TIME_ATTACK("Time Attack", "Smash as many bricks as possible in 2 minutes"),
    ENDLESS("Endless", "Survive infinite descending waves with rising speed"),
    CHALLENGE("Challenge", "Precision stages with hazards, lasers & metal fortresses")
}

@Serializable
enum class Difficulty(
    val label: String,
    val speedMultiplier: Float,
    val paddleWidthMultiplier: Float,
    val startingLives: Int,
    val scoreMultiplier: Float
) {
    EASY("Easy", 0.85f, 1.18f, 5, 0.85f),
    NORMAL("Normal", 1.0f, 1.0f, 3, 1.0f),
    HARD("Hard", 1.18f, 0.86f, 2, 1.35f)
}
