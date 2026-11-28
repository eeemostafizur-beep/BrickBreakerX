package com.mostafiz.brickbreakerx.audio

import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

object SoundSynthesizer {
    const val SAMPLE_RATE = 22050

    fun wallHit(): ShortArray = toneSweep(320.0, 240.0, 45, 0.35)
    fun paddleHit(): ShortArray = toneSweep(440.0, 620.0, 60, 0.45)
    fun brickBreak(): ShortArray = toneSweep(560.0, 880.0, 70, 0.48)
    fun metalClink(): ShortArray = toneSweep(1280.0, 960.0, 65, 0.42)
    fun laserShoot(): ShortArray = toneSweep(1150.0, 360.0, 80, 0.32)

    fun explosion(): ShortArray {
        val count = (SAMPLE_RATE * 0.26).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val env = 1.0 - (i.toDouble() / count)
            val noise = (Random.nextDouble() * 2.0 - 1.0)
            val lowBoom = sin(2.0 * PI * 95.0 * i / SAMPLE_RATE)
            val sample = (noise * 0.65 + lowBoom * 0.35) * env * env * 0.65
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    fun powerUp(): ShortArray = arpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.50), 45, 0.45)
    fun extraLife(): ShortArray = arpeggio(doubleArrayOf(587.33, 739.99, 880.0, 1174.66), 65, 0.5)
    fun levelComplete(): ShortArray = arpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51), 85, 0.52)
    fun gameOver(): ShortArray = arpeggio(doubleArrayOf(440.0, 392.0, 349.23, 261.63), 120, 0.5)

    fun backgroundMusicLoop(): ShortArray {
        val melody = doubleArrayOf(
            261.63, 329.63, 392.00, 523.25, 392.00, 329.63, 293.66, 349.23,
            440.00, 523.25, 440.00, 349.23, 392.00, 493.88, 587.33, 493.88
        )
        val noteSamples = (SAMPLE_RATE * 0.22).toInt()
        val out = ShortArray(melody.size * noteSamples)
        var offset = 0
        for (freq in melody) {
            for (i in 0 until noteSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val env = (1.0 - (i.toDouble() / noteSamples) * 0.55)
                val lead = sin(2.0 * PI * freq * t) * 0.14
                val bass = sin(2.0 * PI * (freq * 0.5) * t) * 0.10
                out[offset++] = ((lead + bass) * env * Short.MAX_VALUE).toInt().toShort()
            }
        }
        return out
    }

    private fun toneSweep(startHz: Double, endHz: Double, durationMs: Int, volume: Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs / 1000.0).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = 1.0 - progress
            out[i] = (sin(phase) * env * volume * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun arpeggio(freqs: DoubleArray, noteMs: Int, volume: Double): ShortArray {
        val noteSamples = (SAMPLE_RATE * noteMs / 1000.0).toInt()
        val out = ShortArray(freqs.size * noteSamples)
        var idx = 0
        for (freq in freqs) {
            for (i in 0 until noteSamples) {
                val env = 1.0 - (i.toDouble() / noteSamples) * 0.6
                out[idx++] = (sin(2.0 * PI * freq * i / SAMPLE_RATE) * env * volume * Short.MAX_VALUE).toInt().toShort()
            }
        }
        return out
    }
}
