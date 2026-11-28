package com.mostafiz.brickbreakerx.engine

import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class ParticlePool(val capacity: Int = 280) {
    val x = FloatArray(capacity)
    val y = FloatArray(capacity)
    val vx = FloatArray(capacity)
    val vy = FloatArray(capacity)
    val size = FloatArray(capacity)
    val life = FloatArray(capacity)
    val maxLife = FloatArray(capacity)
    val color = LongArray(capacity)
    val active = BooleanArray(capacity)

    private var cursor = 0

    fun clear() {
        active.fill(false)
    }

    fun spawnBurst(
        originX: Float,
        originY: Float,
        colorArgb: Long,
        count: Int = 14,
        speedMin: Float = 140f,
        speedMax: Float = 520f,
        baseSize: Float = 10f,
        duration: Float = 0.55f
    ) {
        repeat(count) {
            val idx = nextSlot()
            val angle = Random.nextFloat() * (Math.PI * 2.0).toFloat()
            val speed = speedMin + Random.nextFloat() * (speedMax - speedMin)
            x[idx] = originX
            y[idx] = originY
            vx[idx] = cos(angle) * speed
            vy[idx] = sin(angle) * speed
            size[idx] = baseSize * (0.6f + Random.nextFloat() * 0.8f)
            maxLife[idx] = duration * (0.7f + Random.nextFloat() * 0.5f)
            life[idx] = maxLife[idx]
            color[idx] = colorArgb
            active[idx] = true
        }
    }

    fun spawnExplosion(originX: Float, originY: Float) {
        spawnBurst(originX, originY, 0xFFF97316, count = 24, speedMin = 180f, speedMax = 760f, baseSize = 15f, duration = 0.7f)
        spawnBurst(originX, originY, 0xFFFACC15, count = 14, speedMin = 90f, speedMax = 440f, baseSize = 12f, duration = 0.5f)
    }

    fun update(dt: Float) {
        for (i in 0 until capacity) {
            if (!active[i]) continue
            life[i] -= dt
            if (life[i] <= 0f) {
                active[i] = false
                continue
            }
            x[i] += vx[i] * dt
            y[i] += vy[i] * dt
            vy[i] += 620f * dt
            vx[i] *= 0.985f
        }
    }

    private fun nextSlot(): Int {
        val idx = cursor
        cursor = (cursor + 1) % capacity
        return idx
    }
}
