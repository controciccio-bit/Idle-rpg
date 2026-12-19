package com.aistudio.aethelgard.kxrqzp.ui.feedback

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SfxType {
    NORMAL_HIT,
    CRIT_HIT,
    ENEMY_DEATH,
    BOSS_DEFEATED,
    UPGRADE,
    FORGE,
    ASCENSION
}

object GameAudioHaptics {

    private const val SAMPLE_RATE = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val toneCache: Map<SfxType, ShortArray> by lazy {
        mapOf(
            SfxType.NORMAL_HIT to synthPercussiveHit(durationMs = 55, baseFreq = 210.0, drop = 0.55, noiseMix = 0.35),
            SfxType.CRIT_HIT to synthChord(durationMs = 110, freqs = doubleArrayOf(587.3, 880.0, 1174.7), decay = 9.0),
            SfxType.ENEMY_DEATH to synthSweep(durationMs = 140, startFreq = 420.0, endFreq = 120.0, volume = 0.28),
            SfxType.BOSS_DEFEATED to synthFanfare(freqs = doubleArrayOf(392.0, 523.3, 659.3, 784.0), stepMs = 75),
            SfxType.UPGRADE to synthSweep(durationMs = 110, startFreq = 440.0, endFreq = 784.0, volume = 0.22),
            SfxType.FORGE to synthAnvilRing(),
            SfxType.ASCENSION to synthChord(durationMs = 420, freqs = doubleArrayOf(261.6, 392.0, 523.3, 784.0), decay = 3.2)
        )
    }

    fun playSfx(type: SfxType, enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            try {
                val samples = toneCache[type] ?: return@launch
                val bufferBytes = samples.size * 2
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val format = AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
                val track = AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                try {
                    track.write(samples, 0, samples.size)
                    track.play()
                    val sleepMs = (samples.size * 1000L / SAMPLE_RATE) + 30L
                    Thread.sleep(sleepMs)
                } finally {
                    track.stop()
                    track.release()
                }
            } catch (_: Throwable) {
                // Safe no-op on emulators/JVM tests without audio sink
            }
        }
    }

    fun triggerHaptic(view: View?, heavy: Boolean, enabled: Boolean) {
        if (!enabled || view == null) return
        try {
            val constant = when {
                heavy && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> HapticFeedbackConstants.CONFIRM
                heavy -> HapticFeedbackConstants.LONG_PRESS
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1 -> HapticFeedbackConstants.TEXT_HANDLE_MOVE
                else -> HapticFeedbackConstants.CLOCK_TICK
            }
            view.performHapticFeedback(constant)
        } catch (_: Throwable) {
            // Safe no-op if haptics unavailable
        }
    }

    private fun synthPercussiveHit(durationMs: Int, baseFreq: Double, drop: Double, noiseMix: Double): ShortArray {
        val count = SAMPLE_RATE * durationMs / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 48.0)
            val freq = baseFreq * (1.0 - drop * (i.toDouble() / count))
            val tone = sin(2.0 * PI * freq * t)
            val noise = (Random.nextDouble() * 2.0 - 1.0)
            val sample = ((tone * (1.0 - noiseMix) + noise * noiseMix) * env * 0.30)
            (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthSweep(durationMs: Int, startFreq: Double, endFreq: Double, volume: Double): ShortArray {
        val count = SAMPLE_RATE * durationMs / 1000
        var phase = 0.0
        return ShortArray(count) { i ->
            val progress = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = (1.0 - progress) * (if (progress < 0.08) progress / 0.08 else 1.0)
            val sample = sin(phase) * env * volume
            (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthChord(durationMs: Int, freqs: DoubleArray, decay: Double): ShortArray {
        val count = SAMPLE_RATE * durationMs / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * decay)
            var sum = 0.0
            for (f in freqs) sum += sin(2.0 * PI * f * t)
            val sample = (sum / freqs.size) * env * 0.28
            (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthFanfare(freqs: DoubleArray, stepMs: Int): ShortArray {
        val stepSamples = SAMPLE_RATE * stepMs / 1000
        val tailSamples = SAMPLE_RATE * 220 / 1000
        val total = stepSamples * freqs.size + tailSamples
        return ShortArray(total) { i ->
            val noteIdx = (i / stepSamples).coerceAtMost(freqs.lastIndex)
            val noteStart = noteIdx * stepSamples
            val localT = (i - noteStart).toDouble() / SAMPLE_RATE
            val f = freqs[noteIdx]
            val env = exp(-localT * (if (noteIdx == freqs.lastIndex) 4.5 else 9.0))
            val sample = (sin(2.0 * PI * f * localT) + 0.35 * sin(4.0 * PI * f * localT)) * env * 0.24
            (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthAnvilRing(): ShortArray {
        val count = SAMPLE_RATE * 280 / 1000
        val freqs = doubleArrayOf(920.0, 1480.0, 2260.0)
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val ringEnv = exp(-t * 8.5)
            val strikeNoise = (Random.nextDouble() * 2.0 - 1.0) * exp(-t * 65.0) * 0.3
            var ring = 0.0
            for (f in freqs) ring += sin(2.0 * PI * f * t)
            val sample = ((ring / freqs.size) * ringEnv * 0.26 + strikeNoise)
            (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
    }
}
