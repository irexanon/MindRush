package me.mindrush.ui.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Stereo Cosmic Synthwave / Chillwave Procedural Soundtrack Synthesizer (100% offline PCM WAV).
 *
 * Inspired by atmospheric space-synthwave mixes (warm analog Juno pads, pulsing 80s Moog
 * basslines, shimmering FM glass arpeggios, gated-reverb retro drums, and stereo ping-pong
 * tape delay).
 *
 * Outputs interleaved 16-bit Stereo PCM (L, R, L, R...) at 22050 Hz with seamless circular
 * loop wrapping for gapless MediaPlayer / AVAudioPlayer looping.
 *
 * Tracks:
 * 1. Hub Track ("Galactic Drift", 96 BPM, D Minor, 8 bars): Lush, dreamy space-synthwave chill.
 * 2. Gameplay Track ("Neon Hyperdrive", 116 BPM, A Minor, 8 bars): Driving, hypnotic outrun
 *    synthwave built to keep players locked in high-speed cognitive flow.
 */
internal object GameMusicSynth {

    const val SAMPLE_RATE = 22050
    const val MUSIC_CHANNELS = 2
    private const val NYQUIST_SAFE = 9400.0

    // Deterministic PRNG for snare/hat/reverb noise without allocations
    private var noiseState = 0x5DEECE66DL
    private fun nextNoise(): Double {
        noiseState = (noiseState * 0x5DEECE66DL + 0xBL) and ((1L shl 48) - 1L)
        return ((noiseState ushr 16).toDouble() / 4294967296.0) * 2.0 - 1.0
    }

    /**
     * Hub / Menu Track: "Galactic Drift" — 96 BPM, D Minor, 8-bar Cosmic Chillwave / Synthwave.
     * Returns interleaved Stereo 16-bit PCM.
     */
    fun buildHubAmbientLoop(): ShortArray {
        val bpm = 96.0
        val beatsPerBar = 4
        val bars = 8
        val beatSec = 60.0 / bpm
        val frames = (SAMPLE_RATE * bars * beatsPerBar * beatSec).toInt()

        val dryL = DoubleArray(frames)
        val dryR = DoubleArray(frames)
        val padL = DoubleArray(frames)
        val padR = DoubleArray(frames)
        val fxL = DoubleArray(frames)
        val fxR = DoubleArray(frames)

        // 8-bar cosmic synthwave progression in D minor:
        // Dm9 -> Bbmaj7 -> Fmaj7 -> Cadd9 -> Gm9 -> Dm9 -> Bbmaj7 -> A7sus4
        val bassRoots = doubleArrayOf(73.42, 58.27, 87.31, 65.41, 98.00, 73.42, 58.27, 55.00)
        val chords = arrayOf(
            doubleArrayOf(146.83, 174.61, 220.00, 261.63, 329.63), // Dm9
            doubleArrayOf(116.54, 174.61, 220.00, 261.63, 293.66), // Bbmaj9
            doubleArrayOf(174.61, 220.00, 261.63, 329.63),         // Fmaj7
            doubleArrayOf(130.81, 196.00, 246.94, 293.66, 329.63), // Cadd9
            doubleArrayOf(196.00, 233.08, 293.66, 349.23, 440.00), // Gm9
            doubleArrayOf(146.83, 174.61, 220.00, 261.63, 329.63), // Dm9
            doubleArrayOf(116.54, 146.83, 174.61, 220.00, 261.63), // Bbmaj7
            doubleArrayOf(110.00, 164.81, 196.00, 293.66, 329.63)  // A7sus4
        )

        // Shimmering 8-note arp tone sets (high glassy octave)
        val arpSets = arrayOf(
            doubleArrayOf(293.66, 349.23, 440.00, 523.25, 659.25, 523.25, 440.00, 349.23), // Dm9
            doubleArrayOf(233.08, 293.66, 349.23, 440.00, 587.33, 440.00, 349.23, 293.66), // Bbmaj7
            doubleArrayOf(261.63, 349.23, 440.00, 523.25, 659.25, 523.25, 440.00, 349.23), // Fmaj7
            doubleArrayOf(261.63, 329.63, 392.00, 523.25, 587.33, 523.25, 392.00, 329.63), // Cadd9
            doubleArrayOf(293.66, 349.23, 392.00, 466.16, 587.33, 466.16, 392.00, 349.23), // Gm9
            doubleArrayOf(293.66, 349.23, 440.00, 523.25, 659.25, 523.25, 440.00, 349.23), // Dm9
            doubleArrayOf(233.08, 293.66, 349.23, 440.00, 523.25, 440.00, 349.23, 293.66), // Bbmaj7
            doubleArrayOf(220.00, 293.66, 329.63, 392.00, 587.33, 523.25, 440.00, 329.63)  // A7sus4
        )

        // Nostalgic soaring cosmic synth lead (beatOffset, freqHz, durBeats)
        val leadByBar: Array<List<Triple<Double, Double, Double>>> = arrayOf(
            // Bar 1 (Dm9): A4 -> C5 -> D5 (warm rise)
            listOf(Triple(0.0, 440.00, 1.4), Triple(1.5, 523.25, 0.9), Triple(2.5, 587.33, 1.4)),
            // Bar 2 (Bbmaj7): F5 -> E5 -> D5
            listOf(Triple(0.0, 698.46, 1.4), Triple(1.5, 659.25, 0.9), Triple(2.5, 587.33, 1.4)),
            // Bar 3 (Fmaj7): C5 -> A4 -> G4 -> A4
            listOf(Triple(0.0, 523.25, 1.6), Triple(2.0, 440.00, 0.9), Triple(3.0, 392.00, 0.9)),
            // Bar 4 (Cadd9): E5 -> D5 -> C5 (breathe)
            listOf(Triple(0.0, 659.25, 1.4), Triple(1.5, 587.33, 0.9), Triple(2.5, 523.25, 1.3)),
            // Bar 5 (Gm9): G5 -> F5 -> D5
            listOf(Triple(0.0, 783.99, 1.4), Triple(1.5, 698.46, 0.9), Triple(2.5, 587.33, 1.4)),
            // Bar 6 (Dm9): E5 -> F5 -> A5 -> F5
            listOf(Triple(0.0, 659.25, 0.9), Triple(1.0, 698.46, 0.9), Triple(2.0, 880.00, 1.2), Triple(3.25, 698.46, 0.7)),
            // Bar 7 (Bbmaj7): F5 -> D5 -> C5
            listOf(Triple(0.0, 698.46, 1.5), Triple(1.75, 587.33, 1.0), Triple(2.75, 523.25, 1.15)),
            // Bar 8 (A7sus4): E5 -> D5 -> C#5 (resolves smoothly into Bar 1 Dm9)
            listOf(Triple(0.0, 659.25, 1.5), Triple(1.75, 587.33, 1.0), Triple(2.75, 554.37, 1.15))
        )

        val kickTimesSec = ArrayList<Double>()

        for (bar in 0 until bars) {
            val barStartSec = bar * beatsPerBar * beatSec
            val barStart = (barStartSec * SAMPLE_RATE).toInt()
            val barDurSec = beatsPerBar * beatSec

            // 1. Wide Stereo Analog Juno SuperSaw Pad (breathing filter cutoff across bars)
            val sweepNorm = 0.5 - 0.5 * cos(2.0 * PI * bar / bars)
            val padCutoff = 520.0 + 780.0 * sweepNorm
            addJunoStereoPad(
                outL = padL,
                outR = padR,
                startSample = barStart,
                freqs = chords[bar],
                durationSec = barDurSec * 1.04,
                cutoffHz = padCutoff,
                amp = 0.088
            )

            // 2. Hypnotic Rolling 8th-Note Analog Synthwave Bass
            val root = bassRoots[bar]
            for (step in 0 until 8) {
                val pos = barStart + (step * 0.5 * beatSec * SAMPLE_RATE).toInt()
                val isOctaveLift = (step == 7 && bar % 2 == 1) || (step == 6 && bar == 7)
                val freq = if (isOctaveLift) root * 2.0 else root
                val accent = if (step % 2 == 0) 0.23 else 0.175
                addAnalogSynthBass(
                    outL = dryL,
                    outR = dryR,
                    startSample = pos,
                    freqHz = freq,
                    durationSec = beatSec * 0.46,
                    cutoffStartHz = if (step % 2 == 0) 1150.0 else 820.0,
                    cutoffEndHz = 180.0,
                    amp = accent
                )
            }

            // 3. Sparkling Stereo FM Glass Arpeggiator (gentle 16th/8th cosmic shimmer)
            val arpNotes = arpSets[bar]
            for (step in 0 until 8) {
                val pos = barStart + (step * 0.5 * beatSec * SAMPLE_RATE).toInt()
                val pan = if (step % 2 == 0) -0.58 else 0.58
                addCosmicPluck(
                    outL = fxL,
                    outR = fxR,
                    startSample = pos,
                    freqHz = arpNotes[step % arpNotes.size],
                    durationSec = beatSec * 0.58,
                    pan = pan,
                    amp = 0.085,
                    bright = false
                )
            }

            // 4. Dreamy Soaring Analog Synth Lead
            for ((offsetBeat, freq, durBeats) in leadByBar[bar]) {
                val pos = barStart + (offsetBeat * beatSec * SAMPLE_RATE).toInt()
                addSynthwaveLead(
                    outL = fxL,
                    outR = fxR,
                    startSample = pos,
                    freqHz = freq,
                    durationSec = durBeats * beatSec,
                    pan = 0.14,
                    amp = 0.135,
                    cutoffHz = 1850.0
                )
            }

            // 5. Chillwave Retro Drum Kit (warm deep kick + 80s gated snare + soft stereo hats)
            val barKicks = if (bar % 2 == 1) doubleArrayOf(0.0, 2.0, 2.5, 3.5) else doubleArrayOf(0.0, 2.0, 2.5)
            for (kb in barKicks) {
                val pos = barStart + (kb * beatSec * SAMPLE_RATE).toInt()
                addRetroKick(dryL, dryR, pos, amp = if (kb == 0.0 || kb == 2.0) 0.40 else 0.28)
                if (kb == 0.0 || kb == 2.0) {
                    kickTimesSec.add(barStartSec + kb * beatSec)
                }
            }
            addGatedSnare(dryL, dryR, barStart + (1.0 * beatSec * SAMPLE_RATE).toInt(), amp = 0.25, tailSec = 0.20)
            addGatedSnare(dryL, dryR, barStart + (3.0 * beatSec * SAMPLE_RATE).toInt(), amp = 0.27, tailSec = 0.22)

            // Soft 16th cosmic shaker / hi-hat groove
            for (step in 0 until 16) {
                val pos = barStart + (step * 0.25 * beatSec * SAMPLE_RATE).toInt()
                val accent = when {
                    step % 4 == 2 -> 0.068
                    step % 2 == 0 -> 0.042
                    else -> 0.024
                }
                val pan = if (step % 2 == 0) -0.25 else 0.25
                addRetroHiHat(dryL, dryR, pos, durationSec = if (step == 14) 0.075 else 0.028, pan = pan, amp = accent)
            }
        }

        // Apply authentic Synthwave Sidechain Pumping to the lush Juno pads
        applySidechainDucking(padL, padR, kickTimesSec, depth = 0.48, releaseSec = 0.24)

        // Add lush stereo ping-pong tape delay to Arp + Lead fxBus
        addStereoPingPongTapeDelay(
            inL = fxL,
            inR = fxR,
            outL = dryL,
            outR = dryR,
            delaySamplesL = (beatSec * 0.75 * SAMPLE_RATE).toInt(), // Dotted-8th left
            delaySamplesR = (beatSec * 0.50 * SAMPLE_RATE).toInt(), // 8th right
            feedback = 0.44,
            wetGain = 0.48
        )

        // Blend sidechained pads into master mix
        for (i in 0 until frames) {
            dryL[i] += padL[i]
            dryR[i] += padR[i]
        }

        return masterStereoToPcm(dryL, dryR, drive = 1.05)
    }

    /**
     * Gameplay Track: "Neon Hyperdrive" — 116 BPM, A Minor, 8-bar Driving Outrun Synthwave.
     * Returns interleaved Stereo 16-bit PCM.
     */
    fun buildGameplayFlowLoop(): ShortArray {
        val bpm = 116.0
        val beatsPerBar = 4
        val bars = 8
        val beatSec = 60.0 / bpm
        val frames = (SAMPLE_RATE * bars * beatsPerBar * beatSec).toInt()

        val dryL = DoubleArray(frames)
        val dryR = DoubleArray(frames)
        val padL = DoubleArray(frames)
        val padR = DoubleArray(frames)
        val fxL = DoubleArray(frames)
        val fxR = DoubleArray(frames)

        // Driving Outrun progression in A minor:
        // Am9 -> Fmaj7 -> Cmaj7 -> G6 -> Am9 -> Fmaj7 -> Dm9 -> E7sus4
        val bassRoots = doubleArrayOf(55.00, 87.31, 65.41, 98.00, 55.00, 87.31, 73.42, 82.41)
        val chords = arrayOf(
            doubleArrayOf(220.00, 261.63, 329.63, 392.00, 493.88), // Am9
            doubleArrayOf(174.61, 220.00, 261.63, 329.63),         // Fmaj7
            doubleArrayOf(196.00, 261.63, 329.63, 493.88),         // Cmaj7
            doubleArrayOf(196.00, 246.94, 293.66, 329.63),         // G6
            doubleArrayOf(220.00, 261.63, 329.63, 392.00, 493.88), // Am9
            doubleArrayOf(174.61, 220.00, 261.63, 329.63),         // Fmaj7
            doubleArrayOf(146.83, 220.00, 261.63, 329.63, 349.23), // Dm9
            doubleArrayOf(164.81, 220.00, 246.94, 293.66, 329.63)  // E7sus4
        )

        // Fast 16th-note cosmic outrun arpeggio
        val arpSets = arrayOf(
            doubleArrayOf(220.00, 261.63, 329.63, 440.00, 523.25, 440.00, 329.63, 261.63), // Am
            doubleArrayOf(174.61, 220.00, 261.63, 349.23, 440.00, 349.23, 261.63, 220.00), // F
            doubleArrayOf(261.63, 329.63, 392.00, 523.25, 659.25, 523.25, 392.00, 329.63), // C
            doubleArrayOf(196.00, 246.94, 293.66, 392.00, 493.88, 392.00, 293.66, 246.94), // G
            doubleArrayOf(220.00, 261.63, 329.63, 440.00, 523.25, 440.00, 329.63, 261.63), // Am
            doubleArrayOf(174.61, 220.00, 261.63, 349.23, 523.25, 440.00, 349.23, 261.63), // Fmaj7
            doubleArrayOf(293.66, 349.23, 440.00, 523.25, 587.33, 523.25, 440.00, 349.23), // Dm9
            doubleArrayOf(246.94, 329.63, 392.00, 493.88, 659.25, 587.33, 493.88, 415.30)  // E7 lift
        )

        // Heroic, catchy Outrun lead hook (stays clean & energizing during 20s rounds)
        val leadByBar: Array<List<Triple<Double, Double, Double>>> = arrayOf(
            // Bar 1 (Am): E5 - G5 - A5 - G5
            listOf(Triple(0.0, 659.25, 0.9), Triple(1.0, 783.99, 0.7), Triple(1.75, 880.00, 1.2), Triple(3.0, 783.99, 0.8)),
            // Bar 2 (F): F5 - E5 - C5 - E5
            listOf(Triple(0.0, 698.46, 0.9), Triple(1.0, 659.25, 0.75), Triple(2.0, 523.25, 0.9), Triple(3.0, 659.25, 0.8)),
            // Bar 3 (C): G5 - E5 - C5 - D5
            listOf(Triple(0.0, 783.99, 1.2), Triple(1.5, 659.25, 0.9), Triple(2.5, 523.25, 0.7), Triple(3.25, 587.33, 0.7)),
            // Bar 4 (G): D5 - E5 - G5
            listOf(Triple(0.0, 587.33, 1.2), Triple(1.5, 659.25, 0.9), Triple(2.5, 783.99, 1.3)),
            // Bar 5 (Am): A5 - G5 - E5 - C5
            listOf(Triple(0.0, 880.00, 0.9), Triple(1.0, 783.99, 0.8), Triple(2.0, 659.25, 0.9), Triple(3.0, 523.25, 0.85)),
            // Bar 6 (F): C6 - A5 - F5 - A5
            listOf(Triple(0.0, 1046.50, 0.9), Triple(1.0, 880.00, 0.85), Triple(2.0, 698.46, 0.9), Triple(3.0, 880.00, 0.85)),
            // Bar 7 (Dm): F5 - E5 - D5 - E5
            listOf(Triple(0.0, 698.46, 0.9), Triple(1.0, 659.25, 0.85), Triple(2.0, 587.33, 0.95), Triple(3.0, 659.25, 0.85)),
            // Bar 8 (E7sus4): E5 - G#5 - B5 -> launches right into Bar 1
            listOf(Triple(0.0, 659.25, 1.1), Triple(1.5, 830.61, 1.0), Triple(2.75, 987.77, 1.15))
        )

        val kickTimesSec = ArrayList<Double>()

        for (bar in 0 until bars) {
            val barStartSec = bar * beatsPerBar * beatSec
            val barStart = (barStartSec * SAMPLE_RATE).toInt()
            val barDurSec = beatsPerBar * beatSec

            // 1. Sidechained Wide Analog Pad Wash
            val sweepNorm = 0.5 - 0.5 * cos(2.0 * PI * bar / bars)
            addJunoStereoPad(
                outL = padL,
                outR = padR,
                startSample = barStart,
                freqs = chords[bar],
                durationSec = barDurSec * 1.03,
                cutoffHz = 620.0 + 900.0 * sweepNorm,
                amp = 0.068
            )

            // 2. Iconic Rolling 16th-Note Outrun Synth Bassline (pumping non-stop!)
            val root = bassRoots[bar]
            for (step in 0 until 16) {
                val pos = barStart + (step * 0.25 * beatSec * SAMPLE_RATE).toInt()
                val isKickStep = (step % 4 == 0)
                val freq = when {
                    step == 14 || step == 15 -> root * 2.0
                    step % 4 == 2 -> root * 2.0
                    else -> root
                }
                // Slight natural duck on kick hits, crisp punch on off-16ths
                val amp = if (isKickStep) 0.14 else if (step % 2 == 0) 0.23 else 0.19
                addAnalogSynthBass(
                    outL = dryL,
                    outR = dryR,
                    startSample = pos,
                    freqHz = freq,
                    durationSec = beatSec * 0.24,
                    cutoffStartHz = if (step % 4 == 2) 1550.0 else 1100.0,
                    cutoffEndHz = 220.0,
                    amp = amp
                )
            }

            // 3. Sparkling 16th-Note Stereo Arp
            val arpNotes = arpSets[bar]
            for (step in 0 until 16) {
                val pos = barStart + (step * 0.25 * beatSec * SAMPLE_RATE).toInt()
                val pan = if (step % 2 == 0) -0.52 else 0.52
                addCosmicPluck(
                    outL = fxL,
                    outR = fxR,
                    startSample = pos,
                    freqHz = arpNotes[step % arpNotes.size],
                    durationSec = beatSec * 0.26,
                    pan = pan,
                    amp = 0.068,
                    bright = true
                )
            }

            // 4. Heroic Synthwave Lead Melody
            for ((offsetBeat, freq, durBeats) in leadByBar[bar]) {
                val pos = barStart + (offsetBeat * beatSec * SAMPLE_RATE).toInt()
                addSynthwaveLead(
                    outL = fxL,
                    outR = fxR,
                    startSample = pos,
                    freqHz = freq,
                    durationSec = durBeats * beatSec,
                    pan = -0.10,
                    amp = 0.135,
                    cutoffHz = 2400.0
                )
            }

            // 5. Punchy 4-on-the-Floor Outrun Kick + Big 80s Gated Snare on 2 & 4
            for (beat in 0 until 4) {
                val bPos = barStart + (beat * beatSec * SAMPLE_RATE).toInt()
                addRetroKick(dryL, dryR, bPos, amp = 0.42)
                kickTimesSec.add(barStartSec + beat * beatSec)
                if (beat == 1 || beat == 3) {
                    addGatedSnare(dryL, dryR, bPos, amp = 0.30, tailSec = 0.21)
                }
            }

            // Classic 80s Synthwave Tom Fill at end of Bar 8
            if (bar == 7) {
                addRetroTom(dryL, dryR, barStart + (3.25 * beatSec * SAMPLE_RATE).toInt(), 165.0, pan = -0.45, amp = 0.25)
                addRetroTom(dryL, dryR, barStart + (3.50 * beatSec * SAMPLE_RATE).toInt(), 132.0, pan = 0.0, amp = 0.27)
                addRetroTom(dryL, dryR, barStart + (3.75 * beatSec * SAMPLE_RATE).toInt(), 98.0, pan = 0.45, amp = 0.29)
            }

            // Driving 16th-note Retro Hi-Hats with open-hat lift on "&"
            for (step in 0 until 16) {
                val pos = barStart + (step * 0.25 * beatSec * SAMPLE_RATE).toInt()
                val isOffBeat = (step % 4 == 2)
                val pan = if (step % 2 == 0) 0.22 else -0.22
                addRetroHiHat(
                    outL = dryL,
                    outR = dryR,
                    startSample = pos,
                    durationSec = if (isOffBeat) 0.065 else 0.025,
                    pan = pan,
                    amp = if (isOffBeat) 0.080 else 0.036
                )
            }
        }

        // Sidechain pump the wide analog pads against the 4-on-the-floor kick
        applySidechainDucking(padL, padR, kickTimesSec, depth = 0.62, releaseSec = 0.19)

        // Stereo Ping-Pong Tape Delay on Arp + Lead
        addStereoPingPongTapeDelay(
            inL = fxL,
            inR = fxR,
            outL = dryL,
            outR = dryR,
            delaySamplesL = (beatSec * 0.75 * SAMPLE_RATE).toInt(),
            delaySamplesR = (beatSec * 0.50 * SAMPLE_RATE).toInt(),
            feedback = 0.36,
            wetGain = 0.40
        )

        for (i in 0 until frames) {
            dryL[i] += padL[i]
            dryR[i] += padR[i]
        }

        return masterStereoToPcm(dryL, dryR, drive = 1.08)
    }

    /**
     * Band-limited warm analog sawtooth (zero harsh digital aliasing).
     */
    private fun warmSaw(freqHz: Double, t: Double, maxHarmonics: Int = 7): Double {
        var sum = 0.0
        var k = 1
        while (k <= maxHarmonics) {
            val f = freqHz * k
            if (f >= NYQUIST_SAFE) break
            // Slight rolloff on upper harmonics gives vintage analog warmth
            val weight = (1.0 / k) * (1.0 - 0.05 * (k - 1))
            sum += sin(2.0 * PI * f * t) * weight
            k++
        }
        return sum * 0.62
    }

    /**
     * Wide Stereo Roland Juno-106 style SuperSaw Pad with smooth resonant low-pass filter.
     */
    private fun addJunoStereoPad(
        outL: DoubleArray,
        outR: DoubleArray,
        startSample: Int,
        freqs: DoubleArray,
        durationSec: Double,
        cutoffHz: Double,
        amp: Double
    ) {
        val len = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val attackSamples = (0.14 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val releaseSamples = (0.18 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = outL.size

        // Detuned analog chorus ratios for wide L/R lushness
        val detuneL1 = 0.9936 // -11 cents
        val detuneL2 = 1.0023 // +4 cents
        val detuneR1 = 0.9977 // -4 cents
        val detuneR2 = 1.0064 // +11 cents

        val alpha = (2.0 * PI * cutoffHz / (2.0 * PI * cutoffHz + SAMPLE_RATE)).coerceIn(0.02, 0.72)

        for ((voiceIdx, baseFreq) in freqs.withIndex()) {
            var lpL = 0.0
            var lpR = 0.0
            val phaseOffset = voiceIdx * 0.37
            for (i in 0 until len) {
                val t = i.toDouble() / SAMPLE_RATE + phaseOffset
                val envIn = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val rem = len - i
                val envOut = if (rem < releaseSamples) rem.toDouble() / releaseSamples else 1.0
                val env = envIn * envOut

                // Subtle Juno chorus LFO modulation
                val lfo = 1.0 + 0.0018 * sin(2.0 * PI * 0.45 * t + voiceIdx)
                val rawL = (warmSaw(baseFreq * detuneL1 * lfo, t, 5) + warmSaw(baseFreq * detuneL2, t, 5)) * 0.5
                val rawR = (warmSaw(baseFreq * detuneR1, t, 5) + warmSaw(baseFreq * detuneR2 * lfo, t, 5)) * 0.5

                lpL += alpha * (rawL - lpL)
                lpR += alpha * (rawR - lpR)

                val idx = (startSample + i) % n
                outL[idx] += lpL * env * amp
                outR[idx] += lpR * env * amp
            }
        }
    }

    /**
     * Iconic 80s Moog / Prophet Analog Synthwave Bass with punchy low-pass filter pluck envelope.
     */
    private fun addAnalogSynthBass(
        outL: DoubleArray,
        outR: DoubleArray,
        startSample: Int,
        freqHz: Double,
        durationSec: Double,
        cutoffStartHz: Double,
        cutoffEndHz: Double,
        amp: Double
    ) {
        val len = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val attackSamples = (0.004 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val releaseSamples = (0.018 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = outL.size
        var lp = 0.0

        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len
            val envIn = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val rem = len - i
            val envOut = if (rem < releaseSamples) rem.toDouble() / releaseSamples else 1.0
            val env = envIn * envOut * exp(-1.25 * p)

            // Sub sine foundation + detuned warm analog saw teeth
            val sub = sin(2.0 * PI * freqHz * t) * 0.52
            val saw = (warmSaw(freqHz, t, 8) + warmSaw(freqHz * 1.004, t, 6)) * 0.42

            // Exponential analog filter cutoff pluck
            val cutoff = cutoffEndHz + (cutoffStartHz - cutoffEndHz) * exp(-7.5 * p)
            val alpha = (2.0 * PI * cutoff / (2.0 * PI * cutoff + SAMPLE_RATE)).coerceIn(0.02, 0.85)
            lp += alpha * (saw - lp)

            val sample = (sub + lp) * env * amp
            val idx = (startSample + i) % n
            // Bass centered with subtle analog width
            outL[idx] += sample
            outR[idx] += sample
        }
    }

    /**
     * Shimmering FM Glass / Analog Pluck Arpeggiator note with stereo panning.
     */
    private fun addCosmicPluck(
        outL: DoubleArray,
        outR: DoubleArray,
        startSample: Int,
        freqHz: Double,
        durationSec: Double,
        pan: Double,
        amp: Double,
        bright: Boolean
    ) {
        val len = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val attackSamples = (0.006 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = outL.size
        val gainL = cos((pan + 1.0) * PI * 0.25)
        val gainR = sin((pan + 1.0) * PI * 0.25)

        val fmIndexStart = if (bright) 2.2 else 1.35
        val decayRate = if (bright) 5.2 else 3.8

        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len
            val envIn = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val env = envIn * exp(-decayRate * p)

            // DX7-style FM glass shimmer + warm sine body
            val modIndex = fmIndexStart * exp(-9.0 * p)
            val mod = sin(2.0 * PI * (freqHz * 2.0) * t) * modIndex
            val carrier = sin(2.0 * PI * freqHz * t + mod)
            val subOct = sin(2.0 * PI * (freqHz * 0.5) * t) * 0.18
            val sample = (carrier * 0.82 + subOct) * env * amp

            val idx = (startSample + i) % n
            outL[idx] += sample * gainL
            outR[idx] += sample * gainR
        }
    }

    /**
     * Soaring Emotional Analog Synthwave Lead (warm detuned saw/square + vibrato + LPF).
     */
    private fun addSynthwaveLead(
        outL: DoubleArray,
        outR: DoubleArray,
        startSample: Int,
        freqHz: Double,
        durationSec: Double,
        pan: Double,
        amp: Double,
        cutoffHz: Double
    ) {
        val len = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val attackSamples = (0.022 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val releaseSamples = (0.065 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = outL.size
        val gainL = cos((pan + 1.0) * PI * 0.25)
        val gainR = sin((pan + 1.0) * PI * 0.25)

        var lp = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len
            val envIn = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val rem = len - i
            val envOut = if (rem < releaseSamples) rem.toDouble() / releaseSamples else 1.0
            val env = envIn * envOut * (0.72 + 0.28 * exp(-2.0 * p))

            // Smooth vintage vibrato blooming gently after attack
            val vibRamp = (t / 0.22).coerceIn(0.0, 1.0)
            val vib = sin(2.0 * PI * 5.2 * t) * 0.0042 * vibRamp
            val f = freqHz * (1.0 + vib)

            val raw = (warmSaw(f * 0.996, t, 6) + warmSaw(f * 1.004, t, 6)) * 0.45 +
                sin(2.0 * PI * f * t) * 0.30

            val dynCutoff = cutoffHz * (0.45 + 0.55 * exp(-2.2 * p))
            val alpha = (2.0 * PI * dynCutoff / (2.0 * PI * dynCutoff + SAMPLE_RATE)).coerceIn(0.04, 0.80)
            lp += alpha * (raw - lp)

            val sample = lp * env * amp
            val idx = (startSample + i) % n
            outL[idx] += sample * gainL
            outR[idx] += sample * gainR
        }
    }

    /**
     * Deep Punchy Retro LinnDrum / 808 Hybrid Kick.
     */
    private fun addRetroKick(outL: DoubleArray, outR: DoubleArray, startSample: Int, amp: Double) {
        val len = (0.21 * SAMPLE_RATE).toInt()
        val n = outL.size
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len
            val freq = 44.0 + 115.0 * exp(-t * 34.0)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 13.5) * (1.0 - p * 0.20)
            val beater = sin(2.0 * PI * 1100.0 * t) * exp(-t * 210.0) * 0.20
            val sample = tanh((sin(phase) * env * 1.25 + beater)) * amp
            val idx = (startSample + i) % n
            outL[idx] += sample
            outR[idx] += sample
        }
    }

    /**
     * Authentic 1980s Synthwave Gated-Reverb Snare (stereo diffused wash + sharp gate cutoff).
     */
    private fun addGatedSnare(
        outL: DoubleArray,
        outR: DoubleArray,
        startSample: Int,
        amp: Double,
        tailSec: Double
    ) {
        val len = (tailSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val gateStart = (len * 0.80).toInt()
        val n = outL.size
        var prevL = 0.0
        var prevR = 0.0
        var lpL = 0.0
        var lpR = 0.0

        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len

            // Punchy drum shell body
            val bodyFreq = 195.0 - 65.0 * (1.0 - exp(-t * 25.0))
            val body = sin(2.0 * PI * bodyFreq * t) * exp(-t * 26.0) * 0.58

            // Stereo band-passed noise wash with classic flat-top 80s gate envelope
            val nL = nextNoise()
            val nR = nextNoise()
            val hpL = nL - 0.55 * prevL
            val hpR = nR - 0.55 * prevR
            prevL = nL
            prevR = nR

            // Warm 80s reverb tone shaping (~4.5 kHz LPF)
            lpL += 0.45 * (hpL - lpL)
            lpR += 0.45 * (hpR - lpR)

            val gateEnv = if (i < gateStart) {
                0.78 + 0.22 * exp(-t * 18.0)
            } else {
                val gProg = (i - gateStart).toDouble() / (len - gateStart).coerceAtLeast(1)
                (1.0 - gProg) * (1.0 - gProg) * 0.78
            }
            val snap = exp(-t * 40.0) * 0.55

            val sL = (body + lpL * (snap + gateEnv * 0.44)) * amp * (1.0 - p * 0.08)
            val sR = (body + lpR * (snap + gateEnv * 0.44)) * amp * (1.0 - p * 0.08)
            val idx = (startSample + i) % n
            outL[idx] += sL
            outR[idx] += sR
        }
    }

    /**
     * Retro 80s Simmons / LinnDrum Pitch-Drop Tom for turnaround fills.
     */
    private fun addRetroTom(
        outL: DoubleArray,
        outR: DoubleArray,
        startSample: Int,
        startFreqHz: Double,
        pan: Double,
        amp: Double
    ) {
        val len = (0.20 * SAMPLE_RATE).toInt()
        val n = outL.size
        val gainL = cos((pan + 1.0) * PI * 0.25)
        val gainR = sin((pan + 1.0) * PI * 0.25)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = startFreqHz * (0.55 + 0.45 * exp(-t * 14.0))
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 13.0)
            val sample = (sin(phase) + nextNoise() * 0.08 * exp(-t * 35.0)) * env * amp
            val idx = (startSample + i) % n
            outL[idx] += sample * gainL
            outR[idx] += sample * gainR
        }
    }

    /**
     * Crisp Stereo Retro Hi-Hat.
     */
    private fun addRetroHiHat(
        outL: DoubleArray,
        outR: DoubleArray,
        startSample: Int,
        durationSec: Double,
        pan: Double,
        amp: Double
    ) {
        val len = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = outL.size
        val gainL = cos((pan + 1.0) * PI * 0.25)
        val gainR = sin((pan + 1.0) * PI * 0.25)
        var prev = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val raw = nextNoise()
            val hp = raw - 0.85 * prev
            prev = raw
            val env = exp(-t / (durationSec * 0.32))
            val sample = hp * env * amp
            val idx = (startSample + i) % n
            outL[idx] += sample * gainL
            outR[idx] += sample * gainR
        }
    }

    /**
     * Authentic Synthwave Sidechain Compressor Ducking triggered by kick drum timestamps.
     */
    private fun applySidechainDucking(
        bufL: DoubleArray,
        bufR: DoubleArray,
        kickTimesSec: List<Double>,
        depth: Double,
        releaseSec: Double
    ) {
        val n = bufL.size
        val releaseSamples = (releaseSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val duckGain = DoubleArray(n) { 1.0 }

        for (kt in kickTimesSec) {
            val start = (kt * SAMPLE_RATE).toInt()
            for (i in 0 until releaseSamples) {
                val p = i.toDouble() / releaseSamples
                // Fast duck down, smooth exponential curve back up to 1.0
                val gain = (1.0 - depth) + depth * (1.0 - exp(-4.8 * p))
                val idx = (start + i) % n
                if (gain < duckGain[idx]) {
                    duckGain[idx] = gain
                }
            }
        }
        for (i in 0 until n) {
            bufL[i] *= duckGain[i]
            bufR[i] *= duckGain[i]
        }
    }

    /**
     * Vintage Stereo Ping-Pong Tape Delay with warm analog low-pass feedback damping.
     */
    private fun addStereoPingPongTapeDelay(
        inL: DoubleArray,
        inR: DoubleArray,
        outL: DoubleArray,
        outR: DoubleArray,
        delaySamplesL: Int,
        delaySamplesR: Int,
        feedback: Double,
        wetGain: Double
    ) {
        val n = inL.size
        val delL = DoubleArray(n)
        val delR = DoubleArray(n)
        var filtL = 0.0
        var filtR = 0.0
        val tapeAlpha = 0.38 // Warm analog tape rolloff on each echo repeat

        // Two circular passes give seamless loop-tail continuity across bar 8 -> bar 1
        for (pass in 0 until 2) {
            for (i in 0 until n) {
                val srcL = (i - delaySamplesL + n) % n
                val srcR = (i - delaySamplesR + n) % n

                val rawTapL = inL[srcL] + delR[srcL] * feedback
                val rawTapR = inR[srcR] + delL[srcR] * feedback

                filtL += tapeAlpha * (rawTapL - filtL)
                filtR += tapeAlpha * (rawTapR - filtR)

                delL[i] = filtL
                delR[i] = filtR
            }
        }
        for (i in 0 until n) {
            outL[i] += inL[i] + delL[i] * wetGain
            outR[i] += inR[i] + delR[i] * wetGain
        }
    }

    /**
     * Soft analog tape-warmth mastering limiter producing interleaved Stereo 16-bit PCM.
     */
    private fun masterStereoToPcm(bufL: DoubleArray, bufR: DoubleArray, drive: Double): ShortArray {
        val frames = bufL.size
        val interleaved = ShortArray(frames * 2)
        for (i in 0 until frames) {
            val l = tanh(bufL[i] * drive) * Short.MAX_VALUE * 0.92
            val r = tanh(bufR[i] * drive) * Short.MAX_VALUE * 0.92
            interleaved[i * 2] = l.toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            interleaved[i * 2 + 1] = r.toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return interleaved
    }
}
