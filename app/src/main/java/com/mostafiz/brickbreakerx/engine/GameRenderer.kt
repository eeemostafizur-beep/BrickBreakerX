package com.mostafiz.brickbreakerx.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import com.mostafiz.brickbreakerx.levels.LevelRepository
import com.mostafiz.brickbreakerx.model.BrickType
import com.mostafiz.brickbreakerx.model.Playfield
import com.mostafiz.brickbreakerx.model.PowerUpType
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class GameRenderer {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(26, 15, 23, 42)
        strokeWidth = 2f
    }
    private val brickPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val brickBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.argb(60, 255, 255, 255)
    }
    private val crackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
        color = Color.argb(170, 255, 255, 255)
    }
    private val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        textSize = 24f
        isFakeBoldText = true
    }
    private val paddlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paddleGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ballPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val laserPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EF4444")
    }
    private val shieldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#14B8A6")
        strokeWidth = 10f
    }
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rectF = RectF()

    private var cachedWorldIndex = -1
    private var bgTime = 0f

    var scale: Float = 1f
        private set
    var offsetX: Float = 0f
        private set
    var offsetY: Float = 0f
        private set

    fun screenDeltaToVirtualX(deltaX: Float): Float = deltaX / scale

    fun render(canvas: Canvas, width: Int, height: Int, engine: GameEngine, dt: Float) {
        bgTime += dt

        scale = min(width / Playfield.WIDTH, height / Playfield.HEIGHT)
        offsetX = (width - Playfield.WIDTH * scale) / 2f
        offsetY = (height - Playfield.HEIGHT * scale) / 2f

        val world = LevelRepository.getWorld(engine.worldIndex)
        canvas.drawColor(world.bgBottomArgb.toInt())

        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)

        if (engine.screenShakeTimer > 0f) {
            val mag = engine.screenShakeTimer * 48f
            canvas.translate(
                (Random.nextFloat() - 0.5f) * mag,
                (Random.nextFloat() - 0.5f) * mag
            )
        }

        drawBackground(canvas, engine.worldIndex)
        drawPlayfieldBounds(canvas, engine.shieldActive)
        drawBricks(canvas, engine)
        drawPowerUps(canvas, engine)
        drawLasers(canvas, engine)
        drawPaddle(canvas, engine)
        drawBalls(canvas, engine)
        drawParticles(canvas, engine.particles)

        canvas.restore()
    }

    private fun drawBackground(canvas: Canvas, worldIndex: Int) {
        if (cachedWorldIndex != worldIndex) {
            val world = LevelRepository.getWorld(worldIndex)
            bgPaint.shader = LinearGradient(
                0f, 0f, 0f, Playfield.HEIGHT,
                world.bgTopArgb.toInt(),
                world.bgBottomArgb.toInt(),
                Shader.TileMode.CLAMP
            )
            cachedWorldIndex = worldIndex
        }
        canvas.drawRect(0f, 0f, Playfield.WIDTH, Playfield.HEIGHT, bgPaint)

        val drift = sin(bgTime * 0.6f) * 24f
        val driftY = cos(bgTime * 0.45f) * 18f
        var x = 90f
        while (x < Playfield.WIDTH) {
            canvas.drawLine(x, Playfield.PLAY_TOP, x, Playfield.PLAY_BOTTOM, gridPaint)
            x += 180f
        }
        var y = Playfield.PLAY_TOP + 120f + driftY
        while (y < Playfield.PLAY_BOTTOM) {
            canvas.drawLine(0f, y, Playfield.WIDTH, y + drift * 0.25f, gridPaint)
            y += 180f
        }
    }

    private fun drawPlayfieldBounds(canvas: Canvas, shieldActive: Boolean) {
        gridPaint.strokeWidth = 4f
        canvas.drawLine(0f, Playfield.PLAY_TOP, Playfield.WIDTH, Playfield.PLAY_TOP, gridPaint)
        gridPaint.strokeWidth = 2f

        if (shieldActive) {
            val pulseAlpha = (165 + (sin(bgTime * 8f) * 75f)).toInt().coerceIn(90, 245)
            shieldPaint.alpha = pulseAlpha
            canvas.drawLine(18f, Playfield.PLAY_BOTTOM, Playfield.WIDTH - 18f, Playfield.PLAY_BOTTOM, shieldPaint)
        }
    }

    private fun drawBricks(canvas: Canvas, engine: GameEngine) {
        for (brick in engine.bricks) {
            if (brick.destroyed) continue
            if (brick.type == BrickType.INVISIBLE && !brick.isRevealed) continue

            rectF.set(brick.left, brick.top, brick.right, brick.bottom)
            brickPaint.color = if (brick.hitFlashTimer > 0f) Color.WHITE else brick.colorArgb.toInt()

            paddleGlowPaint.color = Color.argb(30, 15, 23, 42)
            canvas.drawRoundRect(
                brick.left + 2f, brick.top + 4f,
                brick.right + 2f, brick.bottom + 4f,
                10f, 10f, paddleGlowPaint
            )

            canvas.drawRoundRect(rectF, 10f, 10f, brickPaint)
            canvas.drawRoundRect(rectF, 10f, 10f, brickBorderPaint)

            paddleGlowPaint.color = Color.argb(65, 255, 255, 255)
            canvas.drawRoundRect(
                brick.left + 6f, brick.top + 4f,
                brick.right - 6f, brick.top + 12f,
                4f, 4f, paddleGlowPaint
            )

            if (brick.maxHp in 2..10 && brick.hp < brick.maxHp) {
                val cx = brick.centerX
                val cy = brick.centerY
                canvas.drawLine(cx - 16f, cy - 10f, cx, cy, crackPaint)
                canvas.drawLine(cx, cy, cx + 14f, cy + 10f, crackPaint)
                if (brick.hp == 1 && brick.maxHp >= 3) {
                    canvas.drawLine(cx + 10f, cy - 10f, cx - 8f, cy + 10f, crackPaint)
                }
            }

            val label = when (brick.type) {
                BrickType.EXPLOSIVE -> "!"
                BrickType.BONUS -> "?"
                BrickType.METAL -> "M"
                BrickType.UNBREAKABLE -> "X"
                BrickType.MOVING -> "<>"
                else -> null
            }
            if (label != null) {
                canvas.drawText(label, brick.centerX, brick.centerY + 8f, badgeTextPaint)
            }
        }
    }

    private fun drawPowerUps(canvas: Canvas, engine: GameEngine) {
        for (p in engine.powerUps) {
            rectF.set(p.left, p.top, p.right, p.bottom)
            brickPaint.color = p.type.colorArgb.toInt()
            canvas.drawRoundRect(rectF, 21f, 21f, brickPaint)
            canvas.drawRoundRect(rectF, 21f, 21f, brickBorderPaint)
            canvas.drawText(p.type.code, p.x, p.y + 8f, badgeTextPaint)
        }
    }

    private fun drawLasers(canvas: Canvas, engine: GameEngine) {
        for (laser in engine.lasers) {
            rectF.set(
                laser.x - laser.width / 2f,
                laser.y,
                laser.x + laser.width / 2f,
                laser.y + laser.height
            )
            canvas.drawRoundRect(rectF, 5f, 5f, laserPaint)
        }
    }

    private fun drawPaddle(canvas: Canvas, engine: GameEngine) {
        val p = engine.paddle
        val hud = engine.snapshotHud()
        val hasLaser = hud.activePowerUps.any { it.type == PowerUpType.LASER_PADDLE }
        val hasSticky = hud.activePowerUps.any { it.type == PowerUpType.STICKY_PADDLE }

        paddleGlowPaint.color = Color.argb(42, 15, 23, 42)
        canvas.drawRoundRect(p.left, p.top + 6f, p.right, p.bottom + 8f, 18f, 18f, paddleGlowPaint)

        paddlePaint.color = when {
            hasLaser -> Color.parseColor("#DC2626")
            hasSticky -> Color.parseColor("#7C3AED")
            else -> Color.parseColor("#0F172A")
        }
        rectF.set(p.left, p.top, p.right, p.bottom)
        canvas.drawRoundRect(rectF, 17f, 17f, paddlePaint)

        paddleGlowPaint.color = Color.parseColor("#38BDF8")
        canvas.drawRoundRect(
            p.x - p.width * 0.22f, p.top + 8f,
            p.x + p.width * 0.22f, p.bottom - 8f,
            8f, 8f, paddleGlowPaint
        )

        if (hasLaser) {
            paddleGlowPaint.color = Color.parseColor("#FACC15")
            canvas.drawCircle(p.left + 22f, p.top, 8f, paddleGlowPaint)
            canvas.drawCircle(p.right - 22f, p.top, 8f, paddleGlowPaint)
        }
    }

    private fun drawBalls(canvas: Canvas, engine: GameEngine) {
        val hud = engine.snapshotHud()
        val isFire = hud.activePowerUps.any { it.type == PowerUpType.FIRE_BALL }
        val isMega = hud.activePowerUps.any { it.type == PowerUpType.MEGA_BALL }

        val coreColor = when {
            isFire -> Color.parseColor("#F97316")
            isMega -> Color.parseColor("#EAB308")
            else -> Color.parseColor("#0284C7")
        }

        for (ball in engine.balls) {
            val trailSize = ball.trailX.size
            for (i in 0 until trailSize) {
                val idx = (ball.trailHead - i + trailSize) % trailSize
                val ratio = 1f - (i.toFloat() / trailSize)
                trailPaint.color = coreColor
                trailPaint.alpha = (ratio * 85f).toInt()
                canvas.drawCircle(ball.trailX[idx], ball.trailY[idx], ball.radius * ratio * 0.85f, trailPaint)
            }

            ballPaint.color = coreColor
            ballPaint.alpha = 70
            canvas.drawCircle(ball.x, ball.y, ball.radius * 1.35f, ballPaint)

            ballPaint.alpha = 255
            canvas.drawCircle(ball.x, ball.y, ball.radius, ballPaint)

            ballPaint.color = Color.WHITE
            ballPaint.alpha = 210
            canvas.drawCircle(ball.x - ball.radius * 0.3f, ball.y - ball.radius * 0.3f, ball.radius * 0.32f, ballPaint)
        }
    }

    private fun drawParticles(canvas: Canvas, pool: ParticlePool) {
        for (i in 0 until pool.capacity) {
            if (!pool.active[i]) continue
            val alpha = ((pool.life[i] / pool.maxLife[i]) * 255f).toInt().coerceIn(0, 255)
            particlePaint.color = pool.color[i].toInt()
            particlePaint.alpha = alpha
            canvas.drawCircle(pool.x[i], pool.y[i], pool.size[i] * (0.4f + 0.6f * alpha / 255f), particlePaint)
        }
    }
}
