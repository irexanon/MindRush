package me.mindrush.ui.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Rich Procedural Game Soundtrack Synthesizer (100% offline PCM WAV).
 *
 * Builds two full 8-bar musical tracks with real instrument synthesis:
 * - Warm Rhodes electric piano chords (detuned chorus + bell tine attack)
 * - Filtered synth-bass with octave groove
 * - Singing lead synth melody with vibrato & subtle studio echo
 * - Punchy drum kit (pitch-swept kick, noise-layered snare/rim, hi-hats)
 *
 * Tracks:
 * 1. Hub Lounge Groove (102 BPM, 8 bars): Warm, upbeat lo-fi arcade chords & melody.
 * 2. Gameplay Dash Groove (118 BPM, 8 bars): Bouncy, energizing puzzle-arcade rhythm
 *    with catchy call-and-response lead hook to keep players smiling and in flow.
 */
internal object GameMusicSynth {

    private const val SAMPLE_RATE = 22050

    // Deterministic PRNG for crisp snare/hi-hat noise without allocation overhead
    private var noiseState = 0x5DEECE66DL
    private fun nextNoise(): Double {
        noiseState = (noiseState * 0x5DEECE66DL + 0xBL) and ((1L shl 48) - 1L)
        return ((noiseState ushr 16).toDouble() / 4294967296.0) * 2.0 - 1.0
    }

    fun buildHubAmbientLoop(): ShortArray {
        val bpm = 102.0
        val beatsPerBar = 4
        val bars = 8
        val beatSec = 60.0 / bpm
        val totalSamples = (SAMPLE_RATE * bars * beatsPerBar * beatSec).toInt()
        val mix = DoubleArray(totalSamples)
        val fxBus = DoubleArray(totalSamples) // Delay/reverb send for chords & melody

        // 8-bar feel-good neo-arcade progression: Fmaj9 -> G6 -> Em7 -> Am9 -> Dm9 -> G13 -> Cmaj9 -> G7sus4
        val bassRoots = doubleArrayOf(87.31, 98.00, 82.41, 110.00, 73.42, 98.00, 65.41, 98.00)
        val chords = arrayOf(
            doubleArrayOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
            doubleArrayOf(196.00, 246.94, 293.66, 329.63), // G6
            doubleArrayOf(164.81, 196.00, 246.94, 293.66), // Em7
            doubleArrayOf(220.00, 261.63, 329.63, 392.00), // Am7
            doubleArrayOf(146.83, 174.61, 220.00, 261.63), // Dm7
            doubleArrayOf(196.00, 246.94, 293.66, 349.23), // G7
            doubleArrayOf(130.81, 164.81, 196.00, 246.94), // Cmaj7
            doubleArrayOf(196.00, 261.63, 293.66, 349.23)  // G7sus4
        )

        // Catchy 8-bar lounge melody (each event = beatOffsetInBar to Pair(freqHz, durBeats))
        val melodyByBar: Array<List<Triple<Double, Double, Double>>> = arrayOf(
            // Bar 1 (Fmaj7): E5 - G5 - A5 - G5
            listOf(Triple(0.0, 659.25, 0.75), Triple(1.0, 783.99, 0.5), Triple(1.5, 880.00, 1.0), Triple(3.0, 783.99, 0.75)),
            // Bar 2 (G6): D5 - E5 - G5 - E5
            listOf(Triple(0.0, 587.33, 0.75), Triple(1.0, 659.25, 0.5), Triple(1.5, 783.99, 1.25), Triple(3.25, 659.25, 0.5)),
            // Bar 3 (Em7): B4 - D5 - E5 - G5
            listOf(Triple(0.0, 493.88, 0.75), Triple(1.0, 587.33, 0.5), Triple(1.5, 659.25, 1.0), Triple(2.75, 783.99, 0.9)),
            // Bar 4 (Am7): E5 - C5 - A4
            listOf(Triple(0.0, 659.25, 1.2), Triple(1.5, 523.25, 0.75), Triple(2.5, 440.00, 1.2)),
            // Bar 5 (Dm7): F5 - E5 - D5 - C5
            listOf(Triple(0.0, 698.46, 0.75), Triple(1.0, 659.25, 0.75), Triple(2.0, 587.33, 0.75), Triple(3.0, 523.25, 0.75)),
            // Bar 6 (G7): B4 - D5 - G5 - F5
            listOf(Triple(0.0, 493.88, 0.75), Triple(1.0, 587.33, 0.5), Triple(1.5, 783.99, 1.0), Triple(3.0, 698.46, 0.75)),
            // Bar 7 (Cmaj7): E5 - G5 - C6 - G5
            listOf(Triple(0.0, 659.25, 0.75), Triple(1.0, 783.99, 0.75), Triple(2.0, 1046.50, 1.0), Triple(3.25, 783.99, 0.6)),
            // Bar 8 (G7sus4 turnaround): D5 - E5 - G5
            listOf(Triple(0.0, 587.33, 1.0), Triple(1.5, 659.25, 0.75), Triple(2.5, 783.99, 1.1))
        )

        for (bar in 0 until bars) {
            val barStart = (bar * beatsPerBar * beatSec * SAMPLE_RATE).toInt()

            // Rhodes electric piano stabs (beat 1 & syncopated beat 2.5)
            addRhodesChord(fxBus, barStart, chords[bar], durationSec = beatSec * 1.4, amp = 0.085)
            val comp2 = barStart + (2.5 * beatSec * SAMPLE_RATE).toInt()
            addRhodesChord(fxBus, comp2, chords[bar], durationSec = beatSec * 1.2, amp = 0.068)

            // Warm groove bass
            val root = bassRoots[bar]
            addGrooveBass(mix, barStart, root, durationSec = beatSec * 1.35, amp = 0.25)
            addGrooveBass(mix, barStart + (1.5 * beatSec * SAMPLE_RATE).toInt(), root * 2.0, durationSec = beatSec * 0.45, amp = 0.14)
            addGrooveBass(mix, barStart + (2.5 * beatSec * SAMPLE_RATE).toInt(), root, durationSec = beatSec * 0.9, amp = 0.20)

            // Singing Rhodes/Bell melody
            for ((offsetBeat, freq, durBeats) in melodyByBar[bar]) {
                val pos = barStart + (offsetBeat * beatSec * SAMPLE_RATE).toInt()
                addLeadMelodyNote(fxBus, pos, freq, durationSec = durBeats * beatSec, amp = 0.145, bright = false)
            }

            // Laid-back lo-fi drum pocket
            addKick(mix, barStart, amp = 0.34)
            addKick(mix, barStart + (2.5 * beatSec * SAMPLE_RATE).toInt(), amp = 0.27)
            if (bar % 2 == 1) {
                addKick(mix, barStart + (3.5 * beatSec * SAMPLE_RATE).toInt(), amp = 0.22)
            }
            addSnare(mix, barStart + (1.0 * beatSec * SAMPLE_RATE).toInt(), amp = 0.22, crisp = false)
            addSnare(mix, barStart + (3.0 * beatSec * SAMPLE_RATE).toInt(), amp = 0.23, crisp = false)

            // Swung 8th-note hi-hats
            for (step in 0 until 8) {
                val swingOffset = if (step % 2 == 1) 0.04 else 0.0
                val pos = barStart + ((step * 0.5 + swingOffset) * beatSec * SAMPLE_RATE).toInt()
                val accent = if (step % 2 == 0) 0.075 else 0.045
                addHiHat(mix, pos, durationSec = 0.032, amp = accent)
            }
        }

        // Apply musical dotted-8th stereo-style echo to chords & melody bus, then sum
        addEchoToMix(fxBus, mix, delaySamples = (beatSec * 0.75 * SAMPLE_RATE).toInt(), feedback = 0.32, wetGain = 0.38)
        return masterToPcm(mix, targetGain = 0.92)
    }

    fun buildGameplayFlowLoop(): ShortArray {
        val bpm = 118.0
        val beatsPerBar = 4
        val bars = 8
        val beatSec = 60.0 / bpm
        val totalSamples = (SAMPLE_RATE * bars * beatsPerBar * beatSec).toInt()
        val mix = DoubleArray(totalSamples)
        val fxBus = DoubleArray(totalSamples)

        // Bright, upbeat 8-bar pop-arcade progression: C -> G -> Am -> Em -> F -> C/E -> Dm7 -> G7
        val bassRoots = doubleArrayOf(65.41, 98.00, 110.00, 82.41, 87.31, 82.41, 73.42, 98.00)
        val chords = arrayOf(
            doubleArrayOf(261.63, 329.63, 392.00), // C
            doubleArrayOf(246.94, 293.66, 392.00), // G/B
            doubleArrayOf(220.00, 261.63, 329.63), // Am
            doubleArrayOf(246.94, 329.63, 392.00), // Em
            doubleArrayOf(220.00, 261.63, 349.23), // F
            doubleArrayOf(261.63, 329.63, 392.00), // C
            doubleArrayOf(220.00, 261.63, 293.66), // Dm7
            doubleArrayOf(246.94, 293.66, 349.23)  // G7
        )

        // Upbeat catchy arcade-puzzle melody (staccato + singing peaks, stays clear & joyful!)
        val melodyByBar: Array<List<Triple<Double, Double, Double>>> = arrayOf(
            // Bar 1 (C): C5 - E5 - G5 - E5 - G5
            listOf(
                Triple(0.0, 523.25, 0.45), Triple(0.5, 659.25, 0.45),
                Triple(1.0, 783.99, 0.85), Triple(2.0, 659.25, 0.45), Triple(2.5, 783.99, 0.90)
            ),
            // Bar 2 (G): A5 - G5 - D5 - E5 - D5
            listOf(
                Triple(0.0, 880.00, 0.45), Triple(0.5, 783.99, 0.45),
                Triple(1.0, 587.33, 0.85), Triple(2.0, 659.25, 0.45), Triple(2.5, 587.33, 0.90)
            ),
            // Bar 3 (Am): C5 - D5 - E5 - A5 - G5
            listOf(
                Triple(0.0, 523.25, 0.45), Triple(0.5, 587.33, 0.45),
                Triple(1.0, 659.25, 0.85), Triple(2.0, 880.00, 0.70), Triple(3.0, 783.99, 0.75)
            ),
            // Bar 4 (Em): E5 - D5 - B4 - G4
            listOf(
                Triple(0.0, 659.25, 0.75), Triple(1.0, 587.33, 0.75),
                Triple(2.0, 493.88, 0.85), Triple(3.0, 392.00, 0.80)
            ),
            // Bar 5 (F): F5 - E5 - F5 - A5 - G5
            listOf(
                Triple(0.0, 698.46, 0.45), Triple(0.5, 659.25, 0.45),
                Triple(1.0, 698.46, 0.80), Triple(2.0, 880.00, 0.75), Triple(3.0, 783.99, 0.75)
            ),
            // Bar 6 (C): E5 - C5 - G4 - C5 - E5
            listOf(
                Triple(0.0, 659.25, 0.45), Triple(0.5, 523.25, 0.45),
                Triple(1.0, 392.00, 0.75), Triple(2.0, 523.25, 0.45), Triple(2.5, 659.25, 0.95)
            ),
            // Bar 7 (Dm7): F5 - E5 - D5 - C5 - D5
            listOf(
                Triple(0.0, 698.46, 0.45), Triple(0.5, 659.25, 0.45),
                Triple(1.0, 587.33, 0.75), Triple(2.0, 523.25, 0.45), Triple(2.5, 587.33, 0.95)
            ),
            // Bar 8 (G7 fill -> resolves cleanly to Bar 1 C5): G5 - A5 - B5 - G5
            listOf(
                Triple(0.0, 783.99, 0.65), Triple(1.0, 880.00, 0.65),
                Triple(2.0, 987.77, 0.75), Triple(3.0, 783.99, 0.80)
            )
        )

        for (bar in 0 until bars) {
            val barStart = (bar * beatsPerBar * beatSec * SAMPLE_RATE).toInt()

            // Bouncy off-beat synth-key stabs ("& of 1", "& of 2", "& of 3", "& of 4")
            for (beat in 0 until 4) {
                val offBeatPos = barStart + ((beat + 0.5) * beatSec * SAMPLE_RATE).toInt()
                addRhodesChord(fxBus, offBeatPos, chords[bar], durationSec = beatSec * 0.42, amp = 0.068)
            }

            // Punchy octave bassline (root on beat, octave on "&")
            val root = bassRoots[bar]
            val bassPattern = arrayOf(
                0.0 to root,
                0.5 to root * 2.0,
                1.0 to root,
                1.5 to root * 2.0,
                2.0 to root,
                2.5 to root * 2.0,
                3.0 to root * 1.5, // fifth walk-up
                3.5 to root * 2.0
            )
            for ((bOff, freq) in bassPattern) {
                val pos = barStart + (bOff * beatSec * SAMPLE_RATE).toInt()
                addGrooveBass(mix, pos, freq, durationSec = beatSec * 0.42, amp = 0.22)
            }

            // Catchy lead synth hook
            for ((offsetBeat, freq, durBeats) in melodyByBar[bar]) {
                val pos = barStart + (offsetBeat * beatSec * SAMPLE_RATE).toInt()
                addLeadMelodyNote(fxBus, pos, freq, durationSec = durBeats * beatSec, amp = 0.16, bright = true)
            }

            // Driving arcade-pop drum groove: 4-on-the-floor kick + snappy snare on 2 & 4 + 16th/8th hats
            for (beat in 0 until 4) {
                val bPos = barStart + (beat * beatSec * SAMPLE_RATE).toInt()
                addKick(mix, bPos, amp = 0.36)
                if (beat == 1 || beat == 3) {
                    addSnare(mix, bPos, amp = 0.27, crisp = true)
                }
            }
            // Extra snare ghost / turnaround fill on bar 8
            if (bar == 7) {
                addSnare(mix, barStart + (3.5 * beatSec * SAMPLE_RATE).toInt(), amp = 0.20, crisp = true)
            }

            // Crisp 8th-note hi-hat groove with slight open-hat lift on beat 4.5
            for (step in 0 until 8) {
                val pos = barStart + (step * 0.5 * beatSec * SAMPLE_RATE).toInt()
                val isOpenAccent = (step == 7 && bar % 2 == 1)
                addHiHat(
                    mix = mix,
                    startSample = pos,
                    durationSec = if (isOpenAccent) 0.095 else 0.030,
                    amp = if (step % 2 == 1) 0.085 else 0.050
                )
            }
        }

        addEchoToMix(fxBus, mix, delaySamples = (beatSec * 0.5 * SAMPLE_RATE).toInt(), feedback = 0.28, wetGain = 0.35)
        return masterToPcm(mix, targetGain = 0.95)
    }

    private fun addRhodesChord(
        mix: DoubleArray,
        startSample: Int,
        freqs: DoubleArray,
        durationSec: Double,
        amp: Double
    ) {
        val len = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val attackSamples = (0.010 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = mix.size

        for (tone in freqs) {
            for (i in 0 until len) {
                val t = i.toDouble() / SAMPLE_RATE
                val p = i.toDouble() / len
                val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val decay = exp(-2.6 * p) * (1.0 - 0.15 * p)
                // Chorus-detuned Rhodes voice + warm bell tine ping
                val warm = sin(2.0 * PI * tone * t) * 0.68 +
                    sin(2.0 * PI * (tone * 1.003) * t) * 0.22 +
                    sin(2.0 * PI * (tone * 2.0) * t) * 0.16 * exp(-5.0 * p) +
                    sin(2.0 * PI * (tone * 5.0) * t) * 0.06 * exp(-18.0 * p)
                val idx = (startSample + i) % n
                mix[idx] += warm * attack * decay * amp
            }
        }
    }

    private fun addLeadMelodyNote(
        mix: DoubleArray,
        startSample: Int,
        freqHz: Double,
        durationSec: Double,
        amp: Double,
        bright: Boolean
    ) {
        val len = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val attackSamples = (0.014 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val releaseSamples = (0.045 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = mix.size

        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len
            val envIn = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val rem = len - i
            val envOut = if (rem < releaseSamples) rem.toDouble() / releaseSamples else 1.0
            val sustain = if (bright) exp(-1.8 * p) else exp(-2.3 * p)
            val env = envIn * envOut * sustain

            // Subtle expressive vibrato after attack
            val vib = if (t > 0.08) sin(2.0 * PI * 5.5 * t) * 0.0035 else 0.0
            val f = freqHz * (1.0 + vib)

            // Rich pluck-synth waveform (warm fundamental + 2nd + 3rd harmonic)
            val h2Weight = if (bright) 0.34 else 0.24
            val h3Weight = if (bright) 0.16 * exp(-3.0 * p) else 0.08 * exp(-4.0 * p)
            val wave = sin(2.0 * PI * f * t) +
                sin(2.0 * PI * (f * 2.0) * t) * h2Weight +
                sin(2.0 * PI * (f * 3.0) * t) * h3Weight
            val idx = (startSample + i) % n
            mix[idx] += (wave / (1.0 + h2Weight + h3Weight)) * env * amp
        }
    }

    private fun addGrooveBass(
        mix: DoubleArray,
        startSample: Int,
        freqHz: Double,
        durationSec: Double,
        amp: Double
    ) {
        val len = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val attackSamples = (0.008 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val releaseSamples = (0.025 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = mix.size

        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len
            val envIn = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val rem = len - i
            val envOut = if (rem < releaseSamples) rem.toDouble() / releaseSamples else 1.0
            val filterDecay = exp(-3.5 * p)
            // Warm filtered synth bass (sub + punchy mid harmonics on attack)
            val wave = sin(2.0 * PI * freqHz * t) * 0.65 +
                sin(2.0 * PI * (freqHz * 2.0) * t) * (0.30 * filterDecay + 0.12) +
                sin(2.0 * PI * (freqHz * 3.0) * t) * (0.16 * filterDecay)
            val idx = (startSample + i) % n
            mix[idx] += wave * envIn * envOut * exp(-1.6 * p) * amp
        }
    }

    private fun addKick(mix: DoubleArray, startSample: Int, amp: Double) {
        val len = (0.17 * SAMPLE_RATE).toInt()
        val n = mix.size
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len
            val freq = 46.0 + 108.0 * exp(-t * 36.0)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 16.0) * (1.0 - p * 0.25)
            val click = sin(2.0 * PI * 900.0 * t) * exp(-t * 220.0) * 0.22
            val idx = (startSample + i) % n
            mix[idx] += (sin(phase) * env + click) * amp
        }
    }

    private fun addSnare(mix: DoubleArray, startSample: Int, amp: Double, crisp: Boolean) {
        val len = ((if (crisp) 0.115 else 0.085) * SAMPLE_RATE).toInt()
        val n = mix.size
        var lastNoise = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val bodyFreq = if (crisp) 185.0 else 210.0
            val body = sin(2.0 * PI * (bodyFreq - 55.0 * (i.toDouble() / len)) * t) * exp(-t * 28.0) * 0.55
            // Simple 1-pole high-pass noise for snappy wire/clap sound
            val raw = nextNoise()
            val hpNoise = raw - 0.55 * lastNoise
            lastNoise = raw
            val noiseEnv = exp(-t * (if (crisp) 24.0 else 36.0))
            val idx = (startSample + i) % n
            mix[idx] += (body + hpNoise * noiseEnv * 0.65) * amp
        }
    }

    private fun addHiHat(mix: DoubleArray, startSample: Int, durationSec: Double, amp: Double) {
        val len = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = mix.size
        var prev = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val raw = nextNoise()
            val hp = raw - 0.82 * prev
            prev = raw
            val env = exp(-t / (durationSec * 0.34))
            val idx = (startSample + i) % n
            mix[idx] += hp * env * amp
        }
    }

    private fun addEchoToMix(
        fxBus: DoubleArray,
        outMix: DoubleArray,
        delaySamples: Int,
        feedback: Double,
        wetGain: Double
    ) {
        val n = fxBus.size
        val delayed = DoubleArray(n)
        // Two-pass circular echo produces smooth ping-pong-like groove tail across loop boundary
        for (pass in 0 until 2) {
            for (i in 0 until n) {
                val srcIdx = (i - delaySamples + n) % n
                val tap = fxBus[srcIdx] + delayed[srcIdx] * feedback
                delayed[i] = tap
            }
        }
        for (i in 0 until n) {
            outMix[i] += fxBus[i] + delayed[i] * wetGain
        }
    }

    private fun masterToPcm(mix: DoubleArray, targetGain: Double): ShortArray {
        val out = ShortArray(mix.size)
        for (i in mix.indices) {
            val soft = tanh(mix[i] * targetGain)
            out[i] = (soft * Short.MAX_VALUE * 0.94)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }
}
