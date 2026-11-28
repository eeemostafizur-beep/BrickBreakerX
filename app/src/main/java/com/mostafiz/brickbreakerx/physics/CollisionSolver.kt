package com.mostafiz.brickbreakerx.physics

import com.mostafiz.brickbreakerx.model.Ball
import com.mostafiz.brickbreakerx.model.Brick
import com.mostafiz.brickbreakerx.model.Paddle
import com.mostafiz.brickbreakerx.model.Playfield
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin

object CollisionSolver {

    enum class WallHit { NONE, SIDE_OR_TOP, SHIELD_BOUNCE, BOTTOM_LOST }

    fun normalizeBallVelocity(ball: Ball, targetSpeed: Float) {
        val clampedSpeed = targetSpeed.coerceIn(Playfield.MIN_BALL_SPEED, Playfield.MAX_BALL_SPEED)
        var vx = ball.vx
        var vy = ball.vy

        val currentMag = hypot(vx, vy)
        if (currentMag < 0.001f) {
            vx = clampedSpeed * 0.45f
            vy = -clampedSpeed * 0.89f
        } else {
            vx = (vx / currentMag) * clampedSpeed
            vy = (vy / currentMag) * clampedSpeed
        }

        val minVy = clampedSpeed * 0.22f
        if (abs(vy) < minVy) {
            vy = (if (vy >= 0f) 1f else -1f) * minVy
            val remainingX = kotlin.math.sqrt(max(0f, clampedSpeed * clampedSpeed - vy * vy))
            vx = (if (vx >= 0f) 1f else -1f) * remainingX
        }

        ball.vx = vx
        ball.vy = vy
    }

    fun resolveWallCollision(ball: Ball, shieldActive: Boolean): WallHit {
        var hit = WallHit.NONE

        if (ball.x - ball.radius < 0f) {
            ball.x = ball.radius
            ball.vx = abs(ball.vx)
            hit = WallHit.SIDE_OR_TOP
        } else if (ball.x + ball.radius > Playfield.WIDTH) {
            ball.x = Playfield.WIDTH - ball.radius
            ball.vx = -abs(ball.vx)
            hit = WallHit.SIDE_OR_TOP
        }

        if (ball.y - ball.radius < Playfield.PLAY_TOP) {
            ball.y = Playfield.PLAY_TOP + ball.radius
            ball.vy = abs(ball.vy)
            hit = WallHit.SIDE_OR_TOP
        }

        if (ball.y + ball.radius > Playfield.PLAY_BOTTOM) {
            if (shieldActive) {
                ball.y = Playfield.PLAY_BOTTOM - ball.radius - 2f
                ball.vy = -abs(ball.vy)
                return WallHit.SHIELD_BOUNCE
            }
            if (ball.y - ball.radius > Playfield.HEIGHT + 24f) {
                return WallHit.BOTTOM_LOST
            }
        }

        return hit
    }

    fun resolvePaddleCollision(
        ball: Ball,
        paddle: Paddle,
        stickyActive: Boolean,
        targetSpeed: Float
    ): Boolean {
        if (ball.vy <= 0f) return false

        val closestX = ball.x.coerceIn(paddle.left, paddle.right)
        val closestY = ball.y.coerceIn(paddle.top, paddle.bottom)
        val dx = ball.x - closestX
        val dy = ball.y - closestY
        if (dx * dx + dy * dy > ball.radius * ball.radius) return false

        ball.y = paddle.top - ball.radius - 1f

        val hitRatio = ((ball.x - paddle.x) / (paddle.width / 2f)).coerceIn(-0.95f, 0.95f)
        val maxBounceAngleRad = Math.toRadians(64.0).toFloat()
        val angle = hitRatio * maxBounceAngleRad

        ball.vx = sin(angle) * targetSpeed
        ball.vy = -cos(angle) * targetSpeed
        normalizeBallVelocity(ball, targetSpeed)

        if (stickyActive) {
            ball.isStuckToPaddle = true
            ball.stuckOffsetX = (ball.x - paddle.x).coerceIn(-paddle.width * 0.42f, paddle.width * 0.42f)
        }
        return true
    }

    fun resolveBrickCollision(
        ball: Ball,
        brick: Brick,
        pierceThrough: Boolean
    ): Boolean {
        if (brick.destroyed) return false

        val closestX = ball.x.coerceIn(brick.left, brick.right)
        val closestY = ball.y.coerceIn(brick.top, brick.bottom)
        val dx = ball.x - closestX
        val dy = ball.y - closestY
        val distSq = dx * dx + dy * dy
        if (distSq > ball.radius * ball.radius) return false

        if (pierceThrough) return true

        val overlapLeft = (ball.x + ball.radius) - brick.left
        val overlapRight = brick.right - (ball.x - ball.radius)
        val overlapTop = (ball.y + ball.radius) - brick.top
        val overlapBottom = brick.bottom - (ball.y - ball.radius)

        val minOverlapX = min(overlapLeft, overlapRight)
        val minOverlapY = min(overlapTop, overlapBottom)

        if (minOverlapX < minOverlapY) {
            if (overlapLeft < overlapRight) {
                ball.x = brick.left - ball.radius - 0.5f
                ball.vx = -abs(ball.vx)
            } else {
                ball.x = brick.right + ball.radius + 0.5f
                ball.vx = abs(ball.vx)
            }
        } else {
            if (overlapTop < overlapBottom) {
                ball.y = brick.top - ball.radius - 0.5f
                ball.vy = -abs(ball.vy)
            } else {
                ball.y = brick.bottom + ball.radius + 0.5f
                ball.vy = abs(ball.vy)
            }
        }

        if (abs(ball.vx) < 1f) ball.vx = 120f * (if (sign(dx) == 0f) 1f else sign(dx))
        return true
    }
}
