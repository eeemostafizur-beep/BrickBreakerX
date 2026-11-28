package com.mostafiz.brickbreakerx.model

object Playfield {
    const val WIDTH = 1080f
    const val HEIGHT = 1920f
    const val TOP_BAR_HEIGHT = 170f
    const val PLAY_TOP = TOP_BAR_HEIGHT
    const val PLAY_BOTTOM = HEIGHT - 90f
    const val PADDLE_Y = HEIGHT - 240f
    const val PADDLE_HEIGHT = 34f
    const val BASE_PADDLE_WIDTH = 220f
    const val BASE_BALL_RADIUS = 18f
    const val MEGA_BALL_RADIUS = 30f
    const val BASE_BALL_SPEED = 940f
    const val MAX_BALL_SPEED = 1520f
    const val MIN_BALL_SPEED = 560f
}

enum class GameStatus {
    READY,
    PLAYING,
    PAUSED,
    LEVEL_COMPLETE,
    GAME_OVER
}

data class Paddle(
    var x: Float = Playfield.WIDTH / 2f,
    var y: Float = Playfield.PADDLE_Y,
    var width: Float = Playfield.BASE_PADDLE_WIDTH,
    var height: Float = Playfield.PADDLE_HEIGHT,
    var targetX: Float = Playfield.WIDTH / 2f
) {
    val left: Float get() = x - width / 2f
    val right: Float get() = x + width / 2f
    val top: Float get() = y - height / 2f
    val bottom: Float get() = y + height / 2f
}

data class Ball(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float = Playfield.BASE_BALL_RADIUS,
    var isStuckToPaddle: Boolean = false,
    var stuckOffsetX: Float = 0f,
    val trailX: FloatArray = FloatArray(10) { x },
    val trailY: FloatArray = FloatArray(10) { y },
    var trailHead: Int = 0
) {
    fun recordTrail() {
        trailHead = (trailHead + 1) % trailX.size
        trailX[trailHead] = x
        trailY[trailHead] = y
    }
}

data class Brick(
    val id: Int,
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float,
    val type: BrickType,
    var hp: Int,
    val maxHp: Int,
    val colorArgb: Long,
    var moveSpeedX: Float = 0f,
    var moveSpeedY: Float = 0f,
    var moveMinX: Float = 0f,
    var moveMaxX: Float = Playfield.WIDTH,
    var moveMinY: Float = Playfield.PLAY_TOP,
    var moveMaxY: Float = Playfield.PADDLE_Y - 240f,
    var isRevealed: Boolean = type != BrickType.INVISIBLE,
    var hitFlashTimer: Float = 0f,
    var destroyed: Boolean = false
) {
    val left: Float get() = x
    val right: Float get() = x + width
    val top: Float get() = y
    val bottom: Float get() = y + height
    val centerX: Float get() = x + width / 2f
    val centerY: Float get() = y + height / 2f
}

data class FallingPowerUp(
    var x: Float,
    var y: Float,
    val type: PowerUpType,
    val width: Float = 84f,
    val height: Float = 42f,
    val speedY: Float = 360f,
    var active: Boolean = true
) {
    val left: Float get() = x - width / 2f
    val right: Float get() = x + width / 2f
    val top: Float get() = y - height / 2f
    val bottom: Float get() = y + height / 2f
}

data class LaserBeam(
    var x: Float,
    var y: Float,
    val width: Float = 10f,
    val height: Float = 44f,
    val speedY: Float = -1450f,
    var active: Boolean = true
)

data class ActivePowerUp(
    val type: PowerUpType,
    val remainingSec: Float,
    val totalSec: Float
)

data class HudState(
    val status: GameStatus = GameStatus.READY,
    val mode: GameMode = GameMode.CLASSIC,
    val levelNumber: Int = 1,
    val worldName: String = "Neon Dawn",
    val score: Int = 0,
    val highScore: Int = 0,
    val lives: Int = 3,
    val progress: Float = 0f,
    val timeRemainingSec: Float = 0f,
    val starsEarned: Int = 0,
    val comboCount: Int = 0,
    val shieldActive: Boolean = false,
    val activePowerUps: List<ActivePowerUp> = emptyList(),
    val bricksDestroyedSession: Int = 0,
    val powerUpsCollectedSession: Int = 0
)
