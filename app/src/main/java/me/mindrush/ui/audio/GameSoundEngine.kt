package me.mindrush.ui.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pure Kotlin Procedural Game Audio Engine (Zero external asset latency).
 * Uses warm harmonic marimba-like synthesis (fundamental + soft octave overtone + smooth envelope)
 * for pitch-escalating combo hits, crisp roulette ticks, countdown beats, and lush victory fanfares.
 */
object GameSoundEngine {

    private const val SAMPLE_RATE = 22050
    private val audioExecutor = Executors.newSingleThreadExecutor()

    @Volatile
    var isMuted: Boolean = false

    @Volatile
    var isHapticsEnabled: Boolean = true

    // Pentatonic major scale starting at C5 for joyous escalating combo hits
    private val comboScaleHz = doubleArrayOf(
        523.25, // C5
        587.33, // D5
        659.25, // E5
        783.99, // G5
        880.00, // A5
        1046.50, // C6
        1174.66, // D6
        1318.51, // E6
        1567.98 // G6
    )

    fun playButtonClick() {
        if (isMuted) return
        audioExecutor.execute {
            playHarmonicTone(freqHz = 740.0, overtoneRatio = 2.0, overtoneMix = 0.22, durationMs = 42, volume = 0.20f)
        }
    }

    fun playSoftStep() {
        if (isMuted) return
        audioExecutor.execute {
            playHarmonicTone(freqHz = 620.0, overtoneRatio = 1.5, overtoneMix = 0.18, durationMs = 36, volume = 0.16f)
        }
    }

    fun playRouletteTick(pitchFactor: Float = 1f) {
        if (isMuted) return
        audioExecutor.execute {
            val f = (680.0 * pitchFactor.coerceIn(0.8f, 1.35f))
            playHarmonicTone(freqHz = f, overtoneRatio = 2.5, overtoneMix = 0.28, durationMs = 28, volume = 0.22f)
        }
    }

    fun playMatchFoundChime() {
        if (isMuted) return
        audioExecutor.execute {
            playHarmonicTone(freqHz = 587.33, overtoneRatio = 2.0, overtoneMix = 0.25, durationMs = 90, volume = 0.28f)
            playHarmonicTone(freqHz = 880.00, overtoneRatio = 2.0, overtoneMix = 0.30, durationMs = 170, volume = 0.32f)
        }
    }

    fun playComboHit(comboCount: Int) {
        if (isMuted) return
        val idx = (comboCount - 1).coerceIn(0, comboScaleHz.lastIndex)
        val freq = comboScaleHz[idx]
        audioExecutor.execute {
            playHarmonicTone(freqHz = freq, overtoneRatio = 2.0, overtoneMix = 0.28, durationMs = 95, volume = 0.34f)
            if (comboCount >= 4) {
                playHarmonicTone(freqHz = freq * 1.5, overtoneRatio = 2.0, overtoneMix = 0.20, durationMs = 68, volume = 0.20f)
            }
        }
    }

    fun playWrongBuzzer() {
        if (isMuted) return
        audioExecutor.execute {
            playSoftBuzz(freqHz = 185.0, durationMs = 150, volume = 0.30f)
        }
    }

    fun playCountdownTick(isFinalGo: Boolean) {
        if (isMuted) return
        audioExecutor.execute {
            if (isFinalGo) {
                playHarmonicTone(freqHz = 783.99, overtoneRatio = 2.0, overtoneMix = 0.26, durationMs = 75, volume = 0.30f)
                playHarmonicTone(freqHz = 1046.50, overtoneRatio = 2.0, overtoneMix = 0.32, durationMs = 185, volume = 0.36f)
            } else {
                playHarmonicTone(freqHz = 523.25, overtoneRatio = 2.0, overtoneMix = 0.20, durationMs = 75, volume = 0.26f)
            }
        }
    }

    fun playTimesUpChime() {
        if (isMuted) return
        audioExecutor.execute {
            playHarmonicTone(freqHz = 783.99, overtoneRatio = 2.0, overtoneMix = 0.24, durationMs = 110, volume = 0.32f)
            playHarmonicTone(freqHz = 523.25, overtoneRatio = 1.5, overtoneMix = 0.22, durationMs = 240, volume = 0.34f)
        }
    }

    fun playPadHighlight(stepIndex: Int) {
        if (isMuted) return
        val freq = comboScaleHz[stepIndex % comboScaleHz.size]
        audioExecutor.execute {
            playHarmonicTone(freqHz = freq, overtoneRatio = 2.0, overtoneMix = 0.24, durationMs = 135, volume = 0.28f)
        }
    }

    fun playVictoryFanfare() {
        if (isMuted) return
        audioExecutor.execute {
            val notes = listOf(523.25 to 95, 659.25 to 95, 783.99 to 110, 1046.50 to 260)
            for ((hz, ms) in notes) {
                playHarmonicTone(freqHz = hz, overtoneRatio = 2.0, overtoneMix = 0.32, durationMs = ms, volume = 0.36f)
            }
        }
    }

    private fun playHarmonicTone(
        freqHz: Double,
        overtoneRatio: Double,
        overtoneMix: Double,
        durationMs: Int,
        volume: Float
    ) {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        if (sampleCount <= 0) return
        val pcm = ShortArray(sampleCount)
        val attackSamples = (SAMPLE_RATE * 0.005).toInt().coerceAtLeast(1)

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / sampleCount
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val decay = exp(-3.4 * progress) * (1.0 - progress * 0.25)
            val env = attack * decay
            val fundamental = sin(2.0 * PI * freqHz * t)
            val overtone = sin(2.0 * PI * (freqHz * overtoneRatio) * t) * overtoneMix * exp(-6.0 * progress)
            val sample = (fundamental + overtone) / (1.0 + overtoneMix)
            pcm[i] = (sample * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writePcmBlocking(pcm)
    }

    private fun playSoftBuzz(freqHz: Double, durationMs: Int, volume: Float) {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        if (sampleCount <= 0) return
        val pcm = ShortArray(sampleCount)
        val attackSamples = (SAMPLE_RATE * 0.006).toInt().coerceAtLeast(1)

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / sampleCount
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val env = attack * exp(-3.0 * progress)
            // Soft damped low chord (no harsh sawtooth clipping)
            val wave = 0.65 * sin(2.0 * PI * freqHz * t) + 0.35 * sin(2.0 * PI * (freqHz * 1.41) * t)
            pcm[i] = (wave * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writePcmBlocking(pcm)
    }

    private fun writePcmBlocking(pcm: ShortArray) {
        val byteCount = pcm.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteCount)

        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L / SAMPLE_RATE) + 10L
            Thread.sleep(sleepMs)
        } catch (_: Throwable) {
            // Audio unavailable in headless / muted container environments — degrade gracefully
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
