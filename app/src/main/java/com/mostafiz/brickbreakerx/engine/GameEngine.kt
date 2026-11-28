package com.mostafiz.brickbreakerx.engine

import com.mostafiz.brickbreakerx.levels.LevelRepository
import com.mostafiz.brickbreakerx.model.*
import com.mostafiz.brickbreakerx.physics.CollisionSolver
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

interface GameEventListener {
    fun onWallHit()
    fun onPaddleHit()
    fun onBrickBreak(isMetal: Boolean)
    fun onExplosion()
    fun onPowerUpCollect()
    fun onExtraLife()
    fun onLevelComplete(level: Int, score: Int, stars: Int, bricks: Int, powerUps: Int)
    fun onGameOver(score: Int, bricks: Int, powerUps: Int)
    fun onLaserShoot()
}

class GameEngine(
    private val listener: GameEventListener
) {
    val paddle = Paddle()
    val balls = mutableListOf<Ball>()
    val bricks = mutableListOf<Brick>()
    val powerUps = mutableListOf<FallingPowerUp>()
    val lasers = mutableListOf<LaserBeam>()
    val particles = ParticlePool(300)

    private val activeTimers = mutableMapOf<PowerUpType, Float>()
    var shieldActive: Boolean = false
        private set

    var status: GameStatus = GameStatus.READY
        private set
    var mode: GameMode = GameMode.CLASSIC
        private set
    var difficulty: Difficulty = Difficulty.NORMAL
        private set
    var currentLevel: Int = 1
        private set
    var worldIndex: Int = 0
        private set
    var worldName: String = "Neon Dawn"
        private set

    var score: Int = 0
        private set
    var highScore: Int = 0
    var lives: Int = 3
        private set
    var timeRemainingSec: Float = 120f
        private set
    var comboCount: Int = 0
        private set
    var screenShakeTimer: Float = 0f
        private set

    private var totalRequiredBricks: Int = 1
    private var bricksDestroyedSession: Int = 0
    private var powerUpsCollectedSession: Int = 0
    private var laserCooldown: Float = 0f
    private var endlessWaveTimer: Float = 0f
    private var endlessWaveCount: Int = 1
    private var nextBrickId: Int = 10000
    private var levelElapsedSec: Float = 0f
    private var controlSensitivity: Float = 1.0f

    fun configure(difficulty: Difficulty, sensitivity: Float, savedHighScore: Int) {
        this.difficulty = difficulty
        this.controlSensitivity = sensitivity.coerceIn(0.6f, 1.8f)
        this.highScore = savedHighScore
    }

    fun startLevel(levelNumber: Int, gameMode: GameMode, resetScore: Boolean = false) {
        mode = gameMode
        currentLevel = levelNumber.coerceIn(1, 100)
        if (resetScore) {
            score = 0
            lives = difficulty.startingLives
            bricksDestroyedSession = 0
            powerUpsCollectedSession = 0
        }

        activeTimers.clear()
        shieldActive = false
        powerUps.clear()
        lasers.clear()
        particles.clear()
        comboCount = 0
        levelElapsedSec = 0f
        laserCooldown = 0f
        endlessWaveTimer = 0f
        endlessWaveCount = 1

        val blueprint = when (mode) {
            GameMode.CLASSIC -> LevelRepository.getLevel(currentLevel)
            GameMode.CHALLENGE -> LevelRepository.getChallengeLevel(currentLevel)
            GameMode.TIME_ATTACK -> {
                timeRemainingSec = 120f
                LevelRepository.getLevel(((currentLevel - 1) % 100) + 1)
            }
            GameMode.ENDLESS -> LevelRepository.getEndlessInitialWave()
        }

        worldIndex = blueprint.worldIndex
        worldName = blueprint.worldName

        bricks.clear()
        bricks.addAll(blueprint.bricks.map { it.copy() })
        totalRequiredBricks = max(1, bricks.count { it.type.requiredToClear })

        resetPaddleAndBall()
        status = GameStatus.READY
    }

    private fun resetPaddleAndBall() {
        paddle.width = Playfield.BASE_PADDLE_WIDTH * difficulty.paddleWidthMultiplier
        paddle.x = Playfield.WIDTH / 2f
        paddle.targetX = paddle.x

        balls.clear()
        val speed = currentTargetBallSpeed()
        balls.add(
            Ball(
                x = paddle.x,
                y = paddle.top - Playfield.BASE_BALL_RADIUS - 2f,
                vx = speed * 0.42f,
                vy = -speed * 0.90f,
                radius = Playfield.BASE_BALL_RADIUS,
                isStuckToPaddle = true,
                stuckOffsetX = 0f
            )
        )
    }

    fun movePaddleByDelta(deltaVirtualX: Float) {
        if (status == GameStatus.PAUSED || status == GameStatus.GAME_OVER || status == GameStatus.LEVEL_COMPLETE) return
        val halfW = paddle.width / 2f
        paddle.targetX = (paddle.targetX + deltaVirtualX * controlSensitivity)
            .coerceIn(halfW + 8f, Playfield.WIDTH - halfW - 8f)
    }

    fun launchBall() {
        if (status == GameStatus.READY) {
            status = GameStatus.PLAYING
        }
        if (status != GameStatus.PLAYING) return

        val speed = currentTargetBallSpeed()
        for (ball in balls) {
            if (ball.isStuckToPaddle) {
                ball.isStuckToPaddle = false
                val ratio = (ball.stuckOffsetX / (paddle.width / 2f)).coerceIn(-0.75f, 0.75f)
                ball.vx = speed * (ratio * 0.65f + if (abs(ratio) < 0.1f) 0.35f else 0f)
                ball.vy = -speed * 0.88f
                CollisionSolver.normalizeBallVelocity(ball, speed)
            }
        }
    }

    fun pause() {
        if (status == GameStatus.PLAYING) status = GameStatus.PAUSED
    }

    fun resume() {
        if (status == GameStatus.PAUSED) status = GameStatus.PLAYING
    }

    fun update(dt: Float) {
        val clampedDt = dt.coerceIn(0.001f, 0.033f)
        particles.update(clampedDt)
        if (screenShakeTimer > 0f) screenShakeTimer = max(0f, screenShakeTimer - clampedDt)

        val halfW = paddle.width / 2f
        paddle.x += (paddle.targetX - paddle.x) * min(1f, clampedDt * 28f)
        paddle.x = paddle.x.coerceIn(halfW + 8f, Playfield.WIDTH - halfW - 8f)

        if (status == GameStatus.READY) {
            for (ball in balls) {
                ball.x = paddle.x + ball.stuckOffsetX
                ball.y = paddle.top - ball.radius - 2f
            }
            return
        }

        if (status != GameStatus.PLAYING) return

        levelElapsedSec += clampedDt
        updatePowerUpTimers(clampedDt)
        updateMovingBricks(clampedDt)
        updateLasers(clampedDt)
        updateBalls(clampedDt)
        updateFallingPowerUps(clampedDt)
        updateModeRules(clampedDt)
    }

    private fun currentTargetBallSpeed(): Float {
        val levelRamp = 1f + min(0.42f, (currentLevel - 1) * 0.0045f)
        val slowMult = if (activeTimers.containsKey(PowerUpType.SLOW_BALL)) 0.68f else 1f
        val endlessMult = if (mode == GameMode.ENDLESS) 1f + endlessWaveCount * 0.03f else 1f
        return (Playfield.BASE_BALL_SPEED * difficulty.speedMultiplier * levelRamp * slowMult * endlessMult)
            .coerceIn(Playfield.MIN_BALL_SPEED, Playfield.MAX_BALL_SPEED)
    }

    private fun updatePowerUpTimers(dt: Float) {
        val iterator = activeTimers.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            val remaining = entry.value - dt
            if (remaining <= 0f) {
                iterator.remove()
            } else {
                entry.setValue(remaining)
            }
        }

        val wideMult = if (activeTimers.containsKey(PowerUpType.WIDE_PADDLE)) 1.48f else 1f
        paddle.width = (Playfield.BASE_PADDLE_WIDTH * difficulty.paddleWidthMultiplier * wideMult)
            .coerceAtMost(Playfield.WIDTH * 0.45f)

        val targetRadius = if (activeTimers.containsKey(PowerUpType.MEGA_BALL)) {
            Playfield.MEGA_BALL_RADIUS
        } else {
            Playfield.BASE_BALL_RADIUS
        }
        for (b in balls) b.radius = targetRadius

        if (activeTimers.containsKey(PowerUpType.LASER_PADDLE)) {
            laserCooldown -= dt
            if (laserCooldown <= 0f) {
                laserCooldown = 0.42f
                lasers.add(LaserBeam(paddle.left + 22f, paddle.top - 18f))
                lasers.add(LaserBeam(paddle.right - 22f, paddle.top - 18f))
                listener.onLaserShoot()
            }
        }
    }

    private fun updateMovingBricks(dt: Float) {
        for (brick in bricks) {
            if (brick.destroyed) continue
            if (brick.hitFlashTimer > 0f) brick.hitFlashTimer = max(0f, brick.hitFlashTimer - dt)

            if (brick.type == BrickType.MOVING) {
                brick.x += brick.moveSpeedX * dt
                brick.y += brick.moveSpeedY * dt
                if (brick.x < brick.moveMinX) {
                    brick.x = brick.moveMinX
                    brick.moveSpeedX = abs(brick.moveSpeedX)
                } else if (brick.x + brick.width > brick.moveMaxX) {
                    brick.x = brick.moveMaxX - brick.width
                    brick.moveSpeedX = -abs(brick.moveSpeedX)
                }
                if (brick.y < brick.moveMinY) {
                    brick.y = brick.moveMinY
                    brick.moveSpeedY = abs(brick.moveSpeedY)
                } else if (brick.y + brick.height > brick.moveMaxY) {
                    brick.y = brick.moveMaxY - brick.height
                    brick.moveSpeedY = -abs(brick.moveSpeedY)
                }
            }
        }
    }

    private fun updateBalls(dt: Float) {
        val subSteps = 3
        val subDt = dt / subSteps
        val targetSpeed = currentTargetBallSpeed()
        val fireActive = activeTimers.containsKey(PowerUpType.FIRE_BALL)
        val megaActive = activeTimers.containsKey(PowerUpType.MEGA_BALL)
        val stickyActive = activeTimers.containsKey(PowerUpType.STICKY_PADDLE)

        val ballsToRemove = mutableListOf<Ball>()

        for (ball in balls) {
            if (ball.isStuckToPaddle) {
                ball.x = (paddle.x + ball.stuckOffsetX).coerceIn(ball.radius, Playfield.WIDTH - ball.radius)
                ball.y = paddle.top - ball.radius - 2f
                continue
            }

            ball.recordTrail()

            repeat(subSteps) {
                ball.x += ball.vx * subDt
                ball.y += ball.vy * subDt

                when (CollisionSolver.resolveWallCollision(ball, shieldActive)) {
                    CollisionSolver.WallHit.SIDE_OR_TOP -> listener.onWallHit()
                    CollisionSolver.WallHit.SHIELD_BOUNCE -> {
                        shieldActive = false
                        particles.spawnBurst(ball.x, Playfield.PLAY_BOTTOM, 0xFF14B8A6, count = 18)
                        listener.onPaddleHit()
                    }
                    CollisionSolver.WallHit.BOTTOM_LOST -> {
                        ballsToRemove.add(ball)
                        return@repeat
                    }
                    CollisionSolver.WallHit.NONE -> Unit
                }

                if (CollisionSolver.resolvePaddleCollision(ball, paddle, stickyActive, targetSpeed)) {
                    comboCount = 0
                    listener.onPaddleHit()
                }

                for (brick in bricks) {
                    if (brick.destroyed) continue
                    val canPierce = fireActive && brick.type != BrickType.UNBREAKABLE
                    if (CollisionSolver.resolveBrickCollision(ball, brick, canPierce)) {
                        val damage = if (fireActive || megaActive) 99 else 1
                        damageBrick(brick, damage, canBreakMetal = fireActive || megaActive)
                        if (!canPierce) {
                            CollisionSolver.normalizeBallVelocity(ball, targetSpeed)
                            break
                        }
                    }
                }
            }
        }

        if (ballsToRemove.isNotEmpty()) {
            balls.removeAll(ballsToRemove)
        }

        if (balls.isEmpty()) {
            lives--
            comboCount = 0
            if (lives <= 0) {
                triggerGameOver()
            } else {
                activeTimers.clear()
                resetPaddleAndBall()
                status = GameStatus.READY
            }
        }
    }

    private fun updateLasers(dt: Float) {
        val iterator = lasers.iterator()
        while (iterator.hasNext()) {
            val laser = iterator.next()
            laser.y += laser.speedY * dt
            if (laser.y + laser.height < Playfield.PLAY_TOP) {
                iterator.remove()
                continue
            }

            var hitSomething = false
            for (brick in bricks) {
                if (brick.destroyed) continue
                if (laser.x + laser.width / 2f >= brick.left &&
                    laser.x - laser.width / 2f <= brick.right &&
                    laser.y <= brick.bottom &&
                    laser.y + laser.height >= brick.top
                ) {
                    damageBrick(brick, damage = 1, canBreakMetal = true)
                    hitSomething = true
                    break
                }
            }
            if (hitSomething) iterator.remove()
        }
    }

    private fun damageBrick(brick: Brick, damage: Int, canBreakMetal: Boolean) {
        if (brick.destroyed) return
        brick.hitFlashTimer = 0.12f

        if (brick.type == BrickType.UNBREAKABLE) {
            listener.onBrickBreak(isMetal = true)
            particles.spawnBurst(brick.centerX, brick.centerY, 0xFF94A3B8, count = 6, baseSize = 7f)
            return
        }

        if (brick.type == BrickType.INVISIBLE && !brick.isRevealed) {
            brick.isRevealed = true
            brick.hp = max(1, brick.hp - 1)
            listener.onBrickBreak(isMetal = false)
            particles.spawnBurst(brick.centerX, brick.centerY, 0xFF38BDF8, count = 10)
            return
        }

        if (brick.type == BrickType.METAL && !canBreakMetal) {
            listener.onBrickBreak(isMetal = true)
            particles.spawnBurst(brick.centerX, brick.centerY, 0xFFCBD5E1, count = 8, baseSize = 7f)
            return
        }

        brick.hp -= damage
        if (brick.hp <= 0) {
            destroyBrick(brick)
        } else {
            listener.onBrickBreak(isMetal = brick.type == BrickType.METAL)
            particles.spawnBurst(brick.centerX, brick.centerY, brick.colorArgb, count = 7, baseSize = 8f)
        }
    }

    private fun destroyBrick(brick: Brick) {
        if (brick.destroyed) return
        brick.destroyed = true
        bricksDestroyedSession++
        comboCount++

        val comboBonus = 1f + min(1.5f, comboCount * 0.08f)
        score += (brick.type.baseScore * difficulty.scoreMultiplier * comboBonus).toInt()
        if (score > highScore) highScore = score

        if (brick.type == BrickType.EXPLOSIVE) {
            screenShakeTimer = 0.22f
            particles.spawnExplosion(brick.centerX, brick.centerY)
            listener.onExplosion()
            triggerExplosionAround(brick)
        } else {
            particles.spawnBurst(brick.centerX, brick.centerY, brick.colorArgb, count = 14)
            listener.onBrickBreak(isMetal = brick.type == BrickType.METAL)
        }

        val shouldDrop = brick.type == BrickType.BONUS || Random.nextFloat() < 0.18f
        if (shouldDrop) {
            val type = PowerUpType.entries.random()
            powerUps.add(FallingPowerUp(brick.centerX, brick.centerY, type))
        }
    }

    private fun triggerExplosionAround(source: Brick) {
        val blastRadius = 215f
        for (other in bricks) {
            if (other.destroyed || other.id == source.id || other.type == BrickType.UNBREAKABLE) continue
            val dist = hypot(other.centerX - source.centerX, other.centerY - source.centerY)
            if (dist <= blastRadius) {
                damageBrick(other, damage = 99, canBreakMetal = true)
            }
        }
    }

    private fun updateFallingPowerUps(dt: Float) {
        val iterator = powerUps.iterator()
        while (iterator.hasNext()) {
            val item = iterator.next()
            item.y += item.speedY * dt

            if (item.top > Playfield.HEIGHT) {
                iterator.remove()
                continue
            }

            if (item.right >= paddle.left && item.left <= paddle.right &&
                item.bottom >= paddle.top && item.top <= paddle.bottom
            ) {
                applyPowerUp(item.type)
                particles.spawnBurst(item.x, item.y, item.type.colorArgb, count = 16)
                iterator.remove()
            }
        }
    }

    private fun applyPowerUp(type: PowerUpType) {
        powerUpsCollectedSession++
        score += (75 * difficulty.scoreMultiplier).toInt()
        if (score > highScore) highScore = score

        when (type) {
            PowerUpType.MULTI_BALL -> {
                listener.onPowerUpCollect()
                val source = balls.firstOrNull() ?: return
                val speed = currentTargetBallSpeed()
                val angles = listOf(-0.45f, 0.45f)
                for (deltaAngle in angles) {
                    if (balls.size >= 6) break
                    val newBall = Ball(
                        x = source.x,
                        y = source.y,
                        vx = source.vx * kotlin.math.cos(deltaAngle) - source.vy * kotlin.math.sin(deltaAngle),
                        vy = source.vx * kotlin.math.sin(deltaAngle) + source.vy * kotlin.math.cos(deltaAngle),
                        radius = source.radius
                    )
                    CollisionSolver.normalizeBallVelocity(newBall, speed)
                    balls.add(newBall)
                }
            }
            PowerUpType.EXTRA_LIFE -> {
                lives = min(7, lives + 1)
                listener.onExtraLife()
            }
            PowerUpType.SHIELD -> {
                shieldActive = true
                listener.onPowerUpCollect()
            }
            else -> {
                activeTimers[type] = type.durationSec
                listener.onPowerUpCollect()
            }
        }
    }

    private fun updateModeRules(dt: Float) {
        val remainingRequired = bricks.count { !it.destroyed && it.type.requiredToClear }

        when (mode) {
            GameMode.CLASSIC, GameMode.CHALLENGE -> {
                if (remainingRequired == 0) {
                    status = GameStatus.LEVEL_COMPLETE
                    val stars = calculateStars()
                    listener.onLevelComplete(
                        level = currentLevel,
                        score = score,
                        stars = stars,
                        bricks = bricksDestroyedSession,
                        powerUps = powerUpsCollectedSession
                    )
                }
            }
            GameMode.TIME_ATTACK -> {
                timeRemainingSec -= dt
                if (remainingRequired == 0) {
                    currentLevel = (currentLevel % 100) + 1
                    timeRemainingSec += 15f
                    val nextBoard = LevelRepository.getLevel(currentLevel)
                    bricks.clear()
                    bricks.addAll(nextBoard.bricks.map { it.copy() })
                    totalRequiredBricks = max(1, bricks.count { it.type.requiredToClear })
                }
                if (timeRemainingSec <= 0f) {
                    timeRemainingSec = 0f
                    triggerGameOver()
                }
            }
            GameMode.ENDLESS -> {
                endlessWaveTimer += dt
                if (endlessWaveTimer >= 16f || remainingRequired == 0) {
                    endlessWaveTimer = 0f
                    endlessWaveCount++
                    spawnEndlessWaveRow()
                }
            }
        }
    }

    private fun spawnEndlessWaveRow() {
        for (brick in bricks) {
            if (!brick.destroyed) {
                brick.y += 58f
                if (brick.bottom >= paddle.top - 24f) {
                    triggerGameOver()
                    return
                }
            }
        }
        val newRow = LevelRepository.generateEndlessRow(endlessWaveCount, nextBrickId)
        nextBrickId += newRow.size
        bricks.addAll(newRow)
    }

    private fun calculateStars(): Int {
        return when {
            lives >= difficulty.startingLives && levelElapsedSec < 95f -> 3
            lives >= 2 -> 2
            else -> 1
        }
    }

    private fun triggerGameOver() {
        status = GameStatus.GAME_OVER
        listener.onGameOver(score, bricksDestroyedSession, powerUpsCollectedSession)
    }

    fun snapshotHud(): HudState {
        val remaining = bricks.count { !it.destroyed && it.type.requiredToClear }
        val progress = (1f - remaining.toFloat() / totalRequiredBricks.toFloat()).coerceIn(0f, 1f)
        val activeList = activeTimers.map { (type, rem) ->
            ActivePowerUp(type, rem, type.durationSec)
        }
        return HudState(
            status = status,
            mode = mode,
            levelNumber = currentLevel,
            worldName = worldName,
            score = score,
            highScore = highScore,
            lives = lives,
            progress = progress,
            timeRemainingSec = timeRemainingSec,
            starsEarned = if (status == GameStatus.LEVEL_COMPLETE) calculateStars() else 0,
            comboCount = comboCount,
            shieldActive = shieldActive,
            activePowerUps = activeList,
            bricksDestroyedSession = bricksDestroyedSession,
            powerUpsCollectedSession = powerUpsCollectedSession
        )
    }
}
