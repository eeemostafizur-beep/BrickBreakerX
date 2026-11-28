package com.mostafiz.brickbreakerx.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

enum class SfxType {
    WALL, PADDLE, BRICK, METAL, EXPLOSION, POWER_UP, EXTRA_LIFE, LASER, LEVEL_COMPLETE, GAME_OVER
}

class SoundManager(context: Context) {

    private val sfxExecutor = Executors.newFixedThreadPool(2)
    private val sfxBank: Map<SfxType, ShortArray> = mapOf(
        SfxType.WALL to SoundSynthesizer.wallHit(),
        SfxType.PADDLE to SoundSynthesizer.paddleHit(),
        SfxType.BRICK to SoundSynthesizer.brickBreak(),
        SfxType.METAL to SoundSynthesizer.metalClink(),
        SfxType.EXPLOSION to SoundSynthesizer.explosion(),
        SfxType.POWER_UP to SoundSynthesizer.powerUp(),
        SfxType.EXTRA_LIFE to SoundSynthesizer.extraLife(),
        SfxType.LASER to SoundSynthesizer.laserShoot(),
        SfxType.LEVEL_COMPLETE to SoundSynthesizer.levelComplete(),
        SfxType.GAME_OVER to SoundSynthesizer.gameOver()
    )
    private val bgmData: ShortArray = SoundSynthesizer.backgroundMusicLoop()

    @Volatile var sfxVolume: Float = 0.8f
    @Volatile var musicVolume: Float = 0.45f
    @Volatile var vibrationEnabled: Boolean = true

    private val musicPlaying = AtomicBoolean(false)
    private var musicThread: Thread? = null
    private var musicTrack: AudioTrack? = null

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun playSfx(type: SfxType) {
        val vol = sfxVolume
        if (vol <= 0.01f) return
        val pcm = sfxBank[type] ?: return

        sfxExecutor.execute {
            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SoundSynthesizer.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.setVolume(vol.coerceIn(0f, 1f))
                track.play()
                val durationMs = (pcm.size * 1000L / SoundSynthesizer.SAMPLE_RATE) + 30L
                Thread.sleep(durationMs)
                track.stop()
                track.release()
            } catch (_: Throwable) {}
        }
    }

    fun startMusic() {
        if (musicVolume <= 0.01f || musicPlaying.get()) return
        musicPlaying.set(true)
        musicThread = Thread {
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    SoundSynthesizer.SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SoundSynthesizer.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, bgmData.size * 2))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                musicTrack = track
                track.setVolume(musicVolume.coerceIn(0f, 1f))
                track.play()

                while (musicPlaying.get()) {
                    track.setVolume(musicVolume.coerceIn(0f, 1f))
                    if (musicVolume <= 0.01f) {
                        Thread.sleep(150)
                        continue
                    }
                    track.write(bgmData, 0, bgmData.size)
                }
                track.stop()
                track.release()
            } catch (_: Throwable) {}
        }.apply {
            isDaemon = true
            start()
        }
    }

    fun pauseMusic() {
        musicPlaying.set(false)
        try { musicTrack?.pause() } catch (_: Throwable) {}
    }

    fun resumeMusic() {
        if (musicVolume > 0.01f && !musicPlaying.get()) startMusic()
    }

    fun updateMusicVolume(volume: Float) {
        musicVolume = volume.coerceIn(0f, 1f)
        if (musicVolume <= 0.01f) pauseMusic()
        else if (!musicPlaying.get()) startMusic()
        else try { musicTrack?.setVolume(musicVolume) } catch (_: Throwable) {}
    }

    fun vibrate(durationMs: Long = 22L) {
        if (!vibrationEnabled) return
        try {
            vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (_: Throwable) {}
    }

    fun release() {
        pauseMusic()
        sfxExecutor.shutdownNow()
    }
}
