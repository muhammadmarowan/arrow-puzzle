package com.arrowpuzzle.offline.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * 100% offline procedural audio & haptic engine.
 * Synthesizes clean, tactile PCM sound effects into SoundPool and provides
 * an optional soft ambient pentatonic puzzle loop via AudioTrack.
 */
class SoundEngine(private val context: Context) {

    @Volatile var soundEnabled: Boolean = true
    @Volatile var vibrationEnabled: Boolean = true

    private var soundPool: SoundPool? = null
    private var clickId = 0
    private var clearId = 0
    private var errorId = 0
    private var hintId = 0
    private var completeId = 0
    private var gameOverId = 0

    private var musicTrack: AudioTrack? = null
    private var musicPlaying = false

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(attrs)
                .build()
            soundPool = pool

            val cacheDir = File(context.cacheDir, "sfx_v1").apply { mkdirs() }
            clickId = loadWav(pool, File(cacheDir, "click.wav")) { synthesizeClick() }
            clearId = loadWav(pool, File(cacheDir, "clear.wav")) { synthesizeArrowClear() }
            errorId = loadWav(pool, File(cacheDir, "error.wav")) { synthesizeBlockedError() }
            hintId = loadWav(pool, File(cacheDir, "hint.wav")) { synthesizeHintChime() }
            completeId = loadWav(pool, File(cacheDir, "complete.wav")) { synthesizeLevelComplete() }
            gameOverId = loadWav(pool, File(cacheDir, "gameover.wav")) { synthesizeGameOver() }
        }
    }

    fun playButtonClick() {
        if (soundEnabled && clickId != 0) {
            soundPool?.play(clickId, 0.55f, 0.55f, 1, 0, 1.0f)
        }
        vibrate(14L, 60)
    }

    fun playArrowClear(comboStep: Int = 0) {
        if (soundEnabled && clearId != 0) {
            val pitch = (1.0f + (comboStep % 8) * 0.045f).coerceIn(0.95f, 1.45f)
            soundPool?.play(clearId, 0.78f, 0.78f, 1, 0, pitch)
        }
        vibrate(22L, 95)
    }

    fun playBlockedError() {
        if (soundEnabled && errorId != 0) {
            soundPool?.play(errorId, 0.85f, 0.85f, 1, 0, 1.0f)
        }
        vibrate(55L, 180)
    }

    fun playHint() {
        if (soundEnabled && hintId != 0) {
            soundPool?.play(hintId, 0.75f, 0.75f, 1, 0, 1.0f)
        }
        vibrate(25L, 100)
    }

    fun playLevelComplete() {
        if (soundEnabled && completeId != 0) {
            soundPool?.play(completeId, 0.9f, 0.9f, 2, 0, 1.0f)
        }
        vibratePattern(longArrayOf(0, 30, 50, 40, 50, 65))
    }

    fun playGameOver() {
        if (soundEnabled && gameOverId != 0) {
            soundPool?.play(gameOverId, 0.85f, 0.85f, 2, 0, 1.0f)
        }
        vibratePattern(longArrayOf(0, 80, 60, 110))
    }

    fun setMusicEnabled(enabled: Boolean) {
        if (enabled && !musicPlaying) {
            startAmbientMusic()
        } else if (!enabled && musicPlaying) {
            stopAmbientMusic()
        }
    }

    private fun startAmbientMusic() {
        runCatching {
            val pcm = synthesizeAmbientLoop()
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
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.setLoopPoints(0, pcm.size, -1)
            track.setVolume(0.24f)
            track.play()
            musicTrack = track
            musicPlaying = true
        }
    }

    private fun stopAmbientMusic() {
        runCatching {
            musicTrack?.pause()
            musicTrack?.flush()
            musicTrack?.release()
        }
        musicTrack = null
        musicPlaying = false
    }

    fun pauseAudio() {
        runCatching {
            if (musicPlaying) musicTrack?.pause()
        }
    }

    fun resumeAudio(musicPrefEnabled: Boolean) {
        runCatching {
            if (musicPrefEnabled) {
                if (musicTrack != null && musicPlaying) {
                    musicTrack?.play()
                } else {
                    startAmbientMusic()
                }
            }
        }
    }

    fun release() {
        stopAmbientMusic()
        runCatching { soundPool?.release() }
        soundPool = null
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        if (!vibrationEnabled) return
        runCatching {
            val vib = getVibrator() ?: return
            if (!vib.hasVibrator()) return
            vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
        }
    }

    private fun vibratePattern(timings: LongArray) {
        if (!vibrationEnabled) return
        runCatching {
            val vib = getVibrator() ?: return
            if (!vib.hasVibrator()) return
            vib.vibrate(VibrationEffect.createWaveform(timings, -1))
        }
    }

    @Suppress("DEPRECATION")
    private fun getVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun loadWav(pool: SoundPool, file: File, generator: () -> ShortArray): Int {
        if (!file.exists() || file.length() < 44L) {
            val samples = generator()
            FileOutputStream(file).use { it.write(encodeWav(samples)) }
        }
        return pool.load(file.absolutePath, 1)
    }

    private fun synthesizeClick(): ShortArray {
        val dur = 0.045
        val n = (SAMPLE_RATE * dur).toInt()
        return ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 85.0)
            val wave = sin(2.0 * PI * 760.0 * t) * 0.65 + sin(2.0 * PI * 1520.0 * t) * 0.25
            (wave * env * 22000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeArrowClear(): ShortArray {
        val dur = 0.16
        val n = (SAMPLE_RATE * dur).toInt()
        return ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 420.0 + 520.0 * (t / dur)
            val env = sin(PI * (t / dur).coerceIn(0.0, 1.0)) * exp(-t * 14.0)
            val wave = sin(2.0 * PI * freq * t) * 0.72 + sin(2.0 * PI * freq * 1.5 * t) * 0.28
            (wave * env * 26000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeBlockedError(): ShortArray {
        val dur = 0.17
        val n = (SAMPLE_RATE * dur).toInt()
        return ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 185.0 - 55.0 * (t / dur)
            val env = exp(-t * 22.0)
            val wave = sin(2.0 * PI * freq * t) * 0.7 + sin(2.0 * PI * freq * 1.41 * t) * 0.3
            (wave * env * 26000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeHintChime(): ShortArray {
        val dur = 0.28
        val n = (SAMPLE_RATE * dur).toInt()
        return ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val first = if (t < 0.14) sin(2.0 * PI * 659.25 * t) * exp(-t * 16.0) else 0.0
            val second = if (t >= 0.08) {
                val u = t - 0.08
                sin(2.0 * PI * 987.77 * u) * exp(-u * 12.0)
            } else 0.0
            ((first * 0.6 + second * 0.7) * 23000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeLevelComplete(): ShortArray {
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50) // C5 E5 G5 C6
        val dur = 0.65
        val n = (SAMPLE_RATE * dur).toInt()
        return ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            var acc = 0.0
            notes.forEachIndexed { idx, freq ->
                val start = idx * 0.095
                if (t >= start) {
                    val u = t - start
                    val env = exp(-u * 7.5) * (1.0 - exp(-u * 120.0))
                    acc += (sin(2.0 * PI * freq * u) * 0.75 + sin(2.0 * PI * freq * 2.0 * u) * 0.2) * env
                }
            }
            (acc * 14000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeGameOver(): ShortArray {
        val notes = doubleArrayOf(392.0, 349.23, 293.66) // G4 F4 D4
        val dur = 0.55
        val n = (SAMPLE_RATE * dur).toInt()
        return ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            var acc = 0.0
            notes.forEachIndexed { idx, freq ->
                val start = idx * 0.14
                if (t >= start) {
                    val u = t - start
                    val env = exp(-u * 8.5) * (1.0 - exp(-u * 80.0))
                    acc += sin(2.0 * PI * freq * u) * env
                }
            }
            (acc * 18000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    /** Generates a seamless 8-second calm pentatonic ambient pad loop. */
    private fun synthesizeAmbientLoop(): ShortArray {
        val dur = 8.0
        val n = (SAMPLE_RATE * dur).toInt()
        val chords = arrayOf(
            doubleArrayOf(261.63, 329.63, 392.00), // C maj
            doubleArrayOf(220.00, 261.63, 329.63), // A min
            doubleArrayOf(174.61, 220.00, 261.63), // F maj
            doubleArrayOf(196.00, 246.94, 293.66)  // G maj
        )
        return ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val seg = ((t / 2.0).toInt()).coerceIn(0, 3)
            val local = t - seg * 2.0
            val env = sin(PI * (local / 2.0)).let { it * it }
            val chord = chords[seg]
            var acc = 0.0
            for (f in chord) {
                acc += sin(2.0 * PI * f * t) * 0.33
            }
            // Gentle chime pluck on each chord boundary
            val pluck = sin(2.0 * PI * (chord[2] * 2.0) * local) * exp(-local * 4.5) * 0.25
            ((acc * env + pluck) * 9000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun encodeWav(samples: ShortArray): ByteArray {
        val dataSize = samples.size * 2
        val out = ByteArrayOutputStream(44 + dataSize)
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1) // PCM
            putShort(1) // Mono
            putInt(SAMPLE_RATE)
            putInt(SAMPLE_RATE * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray())
            putInt(dataSize)
        }
        out.write(header.array())
        val body = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (s in samples) body.putShort(s)
        out.write(body.array())
        return out.toByteArray()
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
