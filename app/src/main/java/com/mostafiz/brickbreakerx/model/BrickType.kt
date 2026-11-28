package com.mostafiz.brickbreakerx.model

enum class BrickType(
    val baseHp: Int,
    val baseScore: Int,
    val requiredToClear: Boolean
) {
    NORMAL(baseHp = 1, baseScore = 50, requiredToClear = true),
    STRONG(baseHp = 3, baseScore = 120, requiredToClear = true),
    UNBREAKABLE(baseHp = Int.MAX_VALUE, baseScore = 0, requiredToClear = false),
    EXPLOSIVE(baseHp = 1, baseScore = 150, requiredToClear = true),
    BONUS(baseHp = 1, baseScore = 100, requiredToClear = true),
    MOVING(baseHp = 2, baseScore = 140, requiredToClear = true),
    INVISIBLE(baseHp = 2, baseScore = 160, requiredToClear = true),
    METAL(baseHp = 2, baseScore = 200, requiredToClear = true)
}
