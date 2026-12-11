package me.mindrush.ui.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * High-Energy Stereo Arcade / Electro-Rush Procedural Soundtrack Synthesizer (100% offline PCM WAV).
 *
 * Outputs interleaved 16-bit Stereo PCM (L, R, L, R...) at 22050 Hz with seamless circular
 * loop wrapping for gapless MediaPlayer / AVAudioPlayer looping.
 *
 * Tracks:
 * 1. Hub Track ("Arena Sparks", 124 BPM, F# Minor / A Major, 8 bars):
 *    Upbeat, bouncy electro-arcade groove with catchy bell-synth hooks, octave funk bass,
 *    pumping supersaw stabs, crisp claps, and turnaround fills.
 * 2. Gameplay Track ("Turbo Rush Overdrive", 134 BPM, E Minor, 8 bars):
 *    High-adrenaline esports/arcade rush with 4-on-the-floor power kick, rolling 16th-note
 *    octave bass, sidechained supersaw chords, snare roll risers, and a blazing heroic lead.
 */
internal object GameMusicSynth {

    const val SAMPLE_RATE = 22050
    const val MUSIC_CHANNELS = 2
    private const val NYQUIST_SAFE = 9400.0

    // Deterministic PRNG for snare/hat/clap noise without allocations
    private var noiseState = 0x5DEECE66DL
    private fun nextNoise(): Double {
        noiseState = (noiseState * 0x5DEECE66DL + 0xBL) and ((1L shl 48) - 1L)
        return ((noiseState ushr 16).toDouble() / 4294967296.0) * 2.0 - 1.0
    }

    /**
     * Hub / Menu Track: "Arena Sparks" — 124 BPM, F# Minor / A Major, 8-bar Upbeat Electro-Arcade.
     * Returns interleaved Stereo 16-bit PCM.
     */
    fun buildHubAmbientLoop(): ShortArray {
        val bpm = 124.0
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

        // Uplifting festival / esports arena progression:
        // Bar 0..3: F#m7 -> Dmaj7 -> A -> E
        // Bar 4..7: F#m7 -> Dmaj7 -> Bm7 -> E7
        val bassRoots = doubleArrayOf(
            92.50, 73.42, 110.00, 82.41, // F#2, D2, A2, E2
            92.50, 73.42, 61.74, 82.41   // F#2, D2, B1, E2
        )
        val chords = arrayOf(
            doubleArrayOf(185.00, 220.00, 277.18, 329.63), // F#m7
            doubleArrayOf(146.83, 185.00, 220.00, 277.18), // Dmaj7
            doubleArrayOf(220.00, 277.18, 329.63, 440.00), // A
            doubleArrayOf(164.81, 207.65, 246.94, 329.63), // E
            doubleArrayOf(185.00, 220.00, 277.18, 329.63), // F#m7
            doubleArrayOf(146.83, 185.00, 220.00, 277.18), // Dmaj7
            doubleArrayOf(123.47, 146.83, 185.00, 220.00), // Bm7
            doubleArrayOf(164.81, 207.65, 246.94, 293.66)  // E7
        )

        // Crisp 16th-note sparkle arpeggios
        val arpSets = arrayOf(
            doubleArrayOf(369.99, 440.00, 554.37, 659.25, 739.99, 659.25, 554.37, 440.00),
            doubleArrayOf(293.66, 369.99, 440.00, 554.37, 587.33, 554.37, 440.00, 369.99),
            doubleArrayOf(440.00, 554.37, 659.25, 880.00, 659.25, 554.37, 440.00, 554.37),
            doubleArrayOf(329.63, 415.30, 493.88, 659.25, 493.88, 415.30, 329.63, 493.88),
            doubleArrayOf(369.99, 440.00, 554.37, 659.25, 739.99, 659.25, 554.37, 440.00),
            doubleArrayOf(293.66, 369.99, 440.00, 554.37, 587.33, 554.37, 440.00, 369.99),
            doubleArrayOf(246.94, 293.66, 369.99, 440.00, 493.88, 440.00, 369.99, 293.66),
            doubleArrayOf(329.63, 415.30, 493.88, 587.33, 659.25, 587.33, 493.88, 415.30)
        )

        // Catchy bouncy synth-pop / arcade hook melody (beatOffset, freqHz, durBeats)
        val leadByBar: Array<List<Triple<Double, Double, Double>>> = arrayOf(
            // Bar 0 (F#m7): C#5 -> E5 -> F#5 -> A5 -> F#5
            listOf(
                Triple(0.0, 554.37, 0.45), Triple(0.5, 659.25, 0.45),
                Triple(1.0, 739.99, 0.70), Triple(1.75, 880.00, 0.65),
                Triple(2.5, 739.99, 0.50), Triple(3.25, 659.25, 0.60)
            ),
            // Bar 1 (Dmaj7): F#5 -> E5 -> D5 -> A4 -> D5 -> E5
            listOf(
                Triple(0.0, 739.99, 0.45), Triple(0.5, 659.25, 0.45),
                Triple(1.0, 587.33, 0.85), Triple(2.0, 440.00, 0.45),
                Triple(2.5, 587.33, 0.60), Triple(3.25, 659.25, 0.60)
            ),
            // Bar 2 (A): A5 -> E5 -> C#5 -> E5 -> A5
            listOf(
                Triple(0.0, 880.00, 0.70), Triple(0.75, 659.25, 0.50),
                Triple(1.5, 554.37, 0.65), Triple(2.25, 659.25, 0.65),
                Triple(3.0, 880.00, 0.85)
            ),
            // Bar 3 (E): G#5 -> F#5 -> E5 -> B4 -> E5
            listOf(
                Triple(0.0, 830.61, 0.65), Triple(0.75, 739.99, 0.65),
                Triple(1.5, 659.25, 0.90), Triple(2.75, 493.88, 0.45),
                Triple(3.25, 659.25, 0.60)
            ),
            // Bar 4 (F#m7): A5 -> G#5 -> F#5 -> E5 -> C#5
            listOf(
                Triple(0.0, 880.00, 0.45), Triple(0.5, 830.61, 0.45),
                Triple(1.0, 739.99, 0.65), Triple(1.75, 659.25, 0.65),
                Triple(2.5, 554.37, 0.65), Triple(3.25, 659.25, 0.60)
            ),
            // Bar 5 (Dmaj7): F#5 -> A5 -> D6 -> A5 -> F#5
            listOf(
                Triple(0.0, 739.99, 0.45), Triple(0.5, 880.00, 0.45),
                Triple(1.0, 1174.66, 0.85), Triple(2.0, 880.00, 0.65),
                Triple(2.75, 739.99, 0.55), Triple(3.5, 659.25, 0.45)
            ),
            // Bar 6 (Bm7): D5 -> F#5 -> A5 -> B5 -> A5
            listOf(
                Triple(0.0, 587.33, 0.45), Triple(0.5, 739.99, 0.45),
                Triple(1.0, 880.00, 0.70), Triple(2.0, 987.77, 0.75),
                Triple(3.0, 880.00, 0.80)
            ),
            // Bar 7 (E7): G#5 -> B5 -> E6 (climax turnaround!) -> B5 -> G#5
            listOf(
                Triple(0.0, 830.61, 0.45), Triple(0.5, 987.77, 0.45),
                Triple(1.0, 1318.51, 0.90), Triple(2.25, 987.77, 0.60),
                Triple(3.0, 830.61, 0.75)
            )
        )

        // Syncopated punchy chord stab pattern per bar (beatOffset, durBeats)
        val chordStabs = listOf(
            0.0 to 0.35,
            0.75 to 0.35,
            1.5 to 0.45,
            2.5 to 0.35,
            3.25 to 0.40
        )

        // Bouncy electro-funk bass rhythm (16th step indices out of 16, true = octave up)
        val bassPattern = listOf(
            0 to false, 2 to true, 3 to false,
            4 to false, 6 to true, 7 to false,
            8 to false, 10 to true, 12 to false, 14 to true, 15 to false
        )

        val kickTimesSec = ArrayList<Double>()

        for (bar in 0 until bars) {
            val barStartSec = bar * beatsPerBar * beatSec
            val barStart = (barStartSec * SAMPLE_RATE).toInt()
            val barDurSec = beatsPerBar * beatSec

            // Crash cymbal on Bar 0 and Bar 4 for energetic loop uplift
            if (bar == 0 || bar == 4) {
                addCrashCymbal(dryL, dryR, barStart, amp = 0.14)
            }

            // 1. Warm Stereo Backing Pad (sidechained against 4-on-the-floor kick)
            val sweepNorm = 0.5 - 0.5 * cos(2.0 * PI * bar / bars)
            addJunoStereoPad(
                outL = padL,
                outR = padR,
                startSample = barStart,
                freqs = chords[bar],
                durationSec = barDurSec * 1.03,
                cutoffHz = 920.0 + 950.0 * sweepNorm,
                amp = 0.068
            )

            // 1b. Syncopated Bright Supersaw Stabs for modern arcade energy
            for ((beatOff, durB) in chordStabs) {
                val pos = barStart + (beatOff * beatSec * SAMPLE_RATE).toInt()
                addSupersawStab(
                    outL = padL,
                    outR = padR,
                    startSample = pos,
                    freqs = chords[bar],
                    durationSec = durB * beatSec,
                    cutoffHz = 2800.0,
                    amp = 0.064
                )
            }

            // 2. Bouncy Octave-Jumping Electro Funk Bass
            val root = bassRoots[bar]
            for ((step, octaveUp) in bassPattern) {
                val pos = barStart + (step * 0.25 * beatSec * SAMPLE_RATE).toInt()
                val freq = if (octaveUp) root * 2.0 else root
                val isKickHit = step % 4 == 0
                addAnalogSynthBass(
                    outL = dryL,
                    outR = dryR,
                    startSample = pos,
                    freqHz = freq,
                    durationSec = beatSec * 0.24,
                    cutoffStartHz = if (octaveUp) 1950.0 else 1350.0,
                    cutoffEndHz = 210.0,
                    amp = if (isKickHit) 0.17 else 0.24
                )
            }

            // 3. Sparkling 8th/16th Arcade Pluck Arp
            val arpNotes = arpSets[bar]
            for (step in 0 until 16) {
                if (step % 2 == 1 && bar % 2 == 0) continue // Half-time shimmer on even bars, full 16ths on odd bars
                val pos = barStart + (step * 0.25 * beatSec * SAMPLE_RATE).toInt()
                val pan = if (step % 2 == 0) -0.55 else 0.55
                addCosmicPluck(
                    outL = fxL,
                    outR = fxR,
                    startSample = pos,
                    freqHz = arpNotes[step % arpNotes.size],
                    durationSec = beatSec * 0.34,
                    pan = pan,
                    amp = 0.072,
                    bright = true
                )
            }

            // 4. Catchy Arcade Bell-Saw Lead Hook
            for ((offsetBeat, freq, durBeats) in leadByBar[bar]) {
                val pos = barStart + (offsetBeat * beatSec * SAMPLE_RATE).toInt()
                addArcadeHookLead(
                    outL = fxL,
                    outR = fxR,
                    startSample = pos,
                    freqHz = freq,
                    durationSec = durBeats * beatSec,
                    pan = 0.10,
                    amp = 0.155
                )
            }

            // 5. Punchy 4-on-the-Floor Kick + Crisp Snare/Clap on 2 & 4 + Offbeat Open Hats
            for (beat in 0 until 4) {
                val bPos = barStart + (beat * beatSec * SAMPLE_RATE).toInt()
                addRetroKick(dryL, dryR, bPos, amp = 0.48)
                kickTimesSec.add(barStartSec + beat * beatSec)
                if (beat == 1 || beat == 3) {
                    addGatedSnare(dryL, dryR, bPos, amp = 0.28, tailSec = 0.16)
                    addCrispClap(dryL, dryR, bPos, amp = 0.24)
                }
            }

            // Turnaround fill on Bar 3 & Bar 7
            if (bar == 3) {
                addCrispClap(dryL, dryR, barStart + (3.50 * beatSec * SAMPLE_RATE).toInt(), amp = 0.20)
                addCrispClap(dryL, dryR, barStart + (3.75 * beatSec * SAMPLE_RATE).toInt(), amp = 0.24)
            } else if (bar == 7) {
                addRetroTom(dryL, dryR, barStart + (3.00 * beatSec * SAMPLE_RATE).toInt(), 185.0, pan = -0.45, amp = 0.25)
                addRetroTom(dryL, dryR, barStart + (3.25 * beatSec * SAMPLE_RATE).toInt(), 155.0, pan = -0.15, amp = 0.26)
                addRetroTom(dryL, dryR, barStart + (3.50 * beatSec * SAMPLE_RATE).toInt(), 125.0, pan = 0.15, amp = 0.27)
                addRetroTom(dryL, dryR, barStart + (3.75 * beatSec * SAMPLE_RATE).toInt(), 98.0, pan = 0.45, amp = 0.29)
            }

            // Bouncy 16th hi-hats with crisp off-beat open hat lift
            for (step in 0 until 16) {
                val pos = barStart + (step * 0.25 * beatSec * SAMPLE_RATE).toInt()
                val isOffBeat = (step % 4 == 2)
                val pan = if (step % 2 == 0) -0.25 else 0.25
                addRetroHiHat(
                    outL = dryL,
                    outR = dryR,
                    startSample = pos,
                    durationSec = if (isOffBeat) 0.072 else 0.024,
                    pan = pan,
                    amp = if (isOffBeat) 0.088 else 0.036
                )
            }
        }

        // Sidechain pump pads & stabs cleanly around every kick
        applySidechainDucking(padL, padR, kickTimesSec, depth = 0.62, releaseSec = 0.18)

        // Stereo Ping-Pong Delay on Lead & Pluck bus
        addStereoPingPongTapeDelay(
            inL = fxL,
            inR = fxR,
            outL = dryL,
            outR = dryR,
            delaySamplesL = (beatSec * 0.75 * SAMPLE_RATE).toInt(),
            delaySamplesR = (beatSec * 0.50 * SAMPLE_RATE).toInt(),
            feedback = 0.32,
            wetGain = 0.34
        )

        for (i in 0 until frames) {
            dryL[i] += padL[i]
            dryR[i] += padR[i]
        }

        return masterStereoToPcm(dryL, dryR, drive = 1.12)
    }

    /**
     * Gameplay Track: "Turbo Rush Overdrive" — 134 BPM, E Minor, 8-bar High-Adrenaline Arcade Rush.
     * Returns interleaved Stereo 16-bit PCM.
     */
    fun buildGameplayFlowLoop(): ShortArray {
        val bpm = 134.0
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

        // Urgent, heroic Esports / Arcade progression in E minor:
        // Em -> C -> G -> D -> Em -> C -> Am7 -> B7
        val bassRoots = doubleArrayOf(
            82.41, 65.41, 98.00, 73.42, // E2, C2, G2, D2
            82.41, 65.41, 55.00, 61.74  // E2, C2, A1, B1
        )
        val chords = arrayOf(
            doubleArrayOf(164.81, 196.00, 246.94, 329.63), // Em
            doubleArrayOf(130.81, 164.81, 196.00, 261.63), // C
            doubleArrayOf(196.00, 246.94, 293.66, 392.00), // G
            doubleArrayOf(146.83, 185.00, 220.00, 293.66), // D
            doubleArrayOf(164.81, 196.00, 246.94, 329.63), // Em
            doubleArrayOf(130.81, 164.81, 196.00, 261.63), // C
            doubleArrayOf(110.00, 164.81, 196.00, 261.63), // Am7
            doubleArrayOf(123.47, 155.56, 185.00, 246.94)  // B7
        )

        // Rapid 16th-note hyper-arcade arpeggios
        val arpSets = arrayOf(
            doubleArrayOf(329.63, 392.00, 493.88, 659.25, 783.99, 659.25, 493.88, 392.00), // Em
            doubleArrayOf(261.63, 329.63, 392.00, 523.25, 659.25, 523.25, 392.00, 329.63), // C
            doubleArrayOf(392.00, 493.88, 587.33, 783.99, 587.33, 493.88, 392.00, 493.88), // G
            doubleArrayOf(293.66, 369.99, 440.00, 587.33, 739.99, 587.33, 440.00, 369.99), // D
            doubleArrayOf(329.63, 392.00, 493.88, 659.25, 783.99, 659.25, 493.88, 392.00), // Em
            doubleArrayOf(261.63, 329.63, 392.00, 523.25, 659.25, 523.25, 392.00, 329.63), // C
            doubleArrayOf(220.00, 261.63, 329.63, 440.00, 523.25, 440.00, 329.63, 261.63), // Am
            doubleArrayOf(246.94, 311.13, 369.99, 493.88, 622.25, 493.88, 369.99, 311.13)  // B7
        )

        // Blazing, catchy Chiptune-Meets-EDM Arcade Lead Hook
        val leadByBar: Array<List<Triple<Double, Double, Double>>> = arrayOf(
            // Bar 0 (Em): E5 -> B5 -> G5 -> A5 -> B5 -> E6
            listOf(
                Triple(0.0, 659.25, 0.42), Triple(0.5, 987.77, 0.42),
                Triple(1.0, 783.99, 0.42), Triple(1.5, 880.00, 0.42),
                Triple(2.0, 987.77, 0.70), Triple(2.75, 1318.51, 0.55),
                Triple(3.5, 987.77, 0.45)
            ),
            // Bar 1 (C): C6 -> B5 -> G5 -> E5 -> G5 -> A5
            listOf(
                Triple(0.0, 1046.50, 0.42), Triple(0.5, 987.77, 0.42),
                Triple(1.0, 783.99, 0.65), Triple(1.75, 659.25, 0.50),
                Triple(2.5, 783.99, 0.60), Triple(3.25, 880.00, 0.60)
            ),
            // Bar 2 (G): B5 -> D6 -> B5 -> G5 -> D5 -> G5
            listOf(
                Triple(0.0, 987.77, 0.42), Triple(0.5, 1174.66, 0.65),
                Triple(1.25, 987.77, 0.45), Triple(1.75, 783.99, 0.65),
                Triple(2.5, 587.33, 0.45), Triple(3.0, 783.99, 0.80)
            ),
            // Bar 3 (D): A5 -> F#5 -> D5 -> F#5 -> A5
            listOf(
                Triple(0.0, 880.00, 0.65), Triple(0.75, 739.99, 0.45),
                Triple(1.25, 587.33, 0.65), Triple(2.0, 739.99, 0.65),
                Triple(2.75, 880.00, 0.55), Triple(3.5, 987.77, 0.42)
            ),
            // Bar 4 (Em): E6 -> D6 -> B5 -> G5 -> B5 -> E6
            listOf(
                Triple(0.0, 1318.51, 0.42), Triple(0.5, 1174.66, 0.42),
                Triple(1.0, 987.77, 0.65), Triple(1.75, 783.99, 0.50),
                Triple(2.5, 987.77, 0.65), Triple(3.25, 1318.51, 0.60)
            ),
            // Bar 5 (C): G5 -> C6 -> E6 -> C6 -> B5
            listOf(
                Triple(0.0, 783.99, 0.42), Triple(0.5, 1046.50, 0.42),
                Triple(1.0, 1318.51, 0.85), Triple(2.0, 1046.50, 0.65),
                Triple(2.75, 987.77, 0.55), Triple(3.5, 880.00, 0.42)
            ),
            // Bar 6 (Am7): A5 -> C6 -> E6 -> D6 -> C6 -> A5
            listOf(
                Triple(0.0, 880.00, 0.42), Triple(0.5, 1046.50, 0.42),
                Triple(1.0, 1318.51, 0.65), Triple(1.75, 1174.66, 0.55),
                Triple(2.5, 1046.50, 0.65), Triple(3.25, 880.00, 0.60)
            ),
            // Bar 7 (B7): B5 -> D#6 -> F#6 -> D#6 -> B5 (tension launch into Bar 0!)
            listOf(
                Triple(0.0, 987.77, 0.42), Triple(0.5, 1244.51, 0.42),
                Triple(1.0, 1479.98, 0.80), Triple(2.0, 1244.51, 0.60),
                Triple(2.75, 987.77, 0.55), Triple(3.5, 1244.51, 0.42)
            )
        )

        val kickTimesSec = ArrayList<Double>()

        for (bar in 0 until bars) {
            val barStartSec = bar * beatsPerBar * beatSec
            val barStart = (barStartSec * SAMPLE_RATE).toInt()
            val barDurSec = beatsPerBar * beatSec

            // Crash impact on Bar 0 & Bar 4
            if (bar == 0 || bar == 4) {
                addCrashCymbal(dryL, dryR, barStart, amp = 0.16)
            }

            // 1. Pumping Supersaw Backing Chords
            val sweepNorm = 0.5 - 0.5 * cos(2.0 * PI * bar / bars)
            addJunoStereoPad(
                outL = padL,
                outR = padR,
                startSample = barStart,
                freqs = chords[bar],
                durationSec = barDurSec * 1.03,
                cutoffHz = 1100.0 + 1200.0 * sweepNorm,
                amp = 0.068
            )
            // Driving off-beat supersaw rhythm stabs on every '&' of the beat
            for (beat in 0 until 4) {
                val stabPos = barStart + ((beat + 0.5) * beatSec * SAMPLE_RATE).toInt()
                addSupersawStab(
                    outL = padL,
                    outR = padR,
                    startSample = stabPos,
                    freqs = chords[bar],
                    durationSec = beatSec * 0.38,
                    cutoffHz = 3200.0,
                    amp = 0.068
                )
            }

            // 2. Relentless 16th-Note Rolling Electro-Arcade Bass (octave pump!)
            val root = bassRoots[bar]
            for (step in 0 until 16) {
                val pos = barStart + (step * 0.25 * beatSec * SAMPLE_RATE).toInt()
                val isKickStep = (step % 4 == 0)
                val octaveUp = (step % 4 == 2) || (step == 14) || (step == 15)
                val freq = if (octaveUp) root * 2.0 else root
                val amp = if (isKickStep) 0.15 else if (octaveUp) 0.24 else 0.20
                addAnalogSynthBass(
                    outL = dryL,
                    outR = dryR,
                    startSample = pos,
                    freqHz = freq,
                    durationSec = beatSec * 0.22,
                    cutoffStartHz = if (octaveUp) 2200.0 else 1300.0,
                    cutoffEndHz = 220.0,
                    amp = amp
                )
            }

            // 3. Fast 16th-Note Stereo Arcade Arpeggio
            val arpNotes = arpSets[bar]
            for (step in 0 until 16) {
                val pos = barStart + (step * 0.25 * beatSec * SAMPLE_RATE).toInt()
                val pan = if (step % 2 == 0) -0.55 else 0.55
                addCosmicPluck(
                    outL = fxL,
                    outR = fxR,
                    startSample = pos,
                    freqHz = arpNotes[step % arpNotes.size],
                    durationSec = beatSec * 0.24,
                    pan = pan,
                    amp = 0.066,
                    bright = true
                )
            }

            // 4. Blazing Heroic Arcade Lead Melody
            for ((offsetBeat, freq, durBeats) in leadByBar[bar]) {
                val pos = barStart + (offsetBeat * beatSec * SAMPLE_RATE).toInt()
                addArcadeHookLead(
                    outL = fxL,
                    outR = fxR,
                    startSample = pos,
                    freqHz = freq,
                    durationSec = durBeats * beatSec,
                    pan = -0.08,
                    amp = 0.165
                )
            }

            // 5. Power 4-on-the-Floor Kick + Snappy Layered Snare/Clap on 2 & 4
            for (beat in 0 until 4) {
                val bPos = barStart + (beat * beatSec * SAMPLE_RATE).toInt()
                addRetroKick(dryL, dryR, bPos, amp = 0.50)
                kickTimesSec.add(barStartSec + beat * beatSec)
                if (beat == 1 || beat == 3) {
                    addGatedSnare(dryL, dryR, bPos, amp = 0.30, tailSec = 0.17)
                    addCrispClap(dryL, dryR, bPos, amp = 0.26)
                }
            }

            // Energy turnaround snare & tom roll on Bar 3 and Bar 7
            if (bar == 3) {
                addGatedSnare(dryL, dryR, barStart + (3.50 * beatSec * SAMPLE_RATE).toInt(), amp = 0.22, tailSec = 0.11)
                addGatedSnare(dryL, dryR, barStart + (3.75 * beatSec * SAMPLE_RATE).toInt(), amp = 0.28, tailSec = 0.13)
            } else if (bar == 7) {
                for (fillStep in 8 until 16) {
                    val fPos = barStart + (fillStep * 0.25 * beatSec * SAMPLE_RATE).toInt()
                    val ramp = 0.14 + 0.18 * ((fillStep - 8) / 7.0)
                    addGatedSnare(dryL, dryR, fPos, amp = ramp, tailSec = 0.09)
                    if (fillStep % 2 == 0) {
                        addRetroTom(dryL, dryR, fPos, 170.0 - (fillStep - 8) * 10.0, pan = if (fillStep % 4 == 0) -0.35 else 0.35, amp = ramp * 0.85)
                    }
                }
            }

            // Crisp 16th-note Hi-Hats with open-hat lift on "&"
            for (step in 0 until 16) {
                val pos = barStart + (step * 0.25 * beatSec * SAMPLE_RATE).toInt()
                val isOffBeat = (step % 4 == 2)
                val pan = if (step % 2 == 0) 0.24 else -0.24
                addRetroHiHat(
                    outL = dryL,
                    outR = dryR,
                    startSample = pos,
                    durationSec = if (isOffBeat) 0.068 else 0.022,
                    pan = pan,
                    amp = if (isOffBeat) 0.095 else 0.038
                )
            }
        }

        // Heavy sidechain pump so kick cuts right through every round
        applySidechainDucking(padL, padR, kickTimesSec, depth = 0.68, releaseSec = 0.16)

        // Tight Stereo Delay on Lead + Arp
        addStereoPingPongTapeDelay(
            inL = fxL,
            inR = fxR,
            outL = dryL,
            outR = dryR,
            delaySamplesL = (beatSec * 0.75 * SAMPLE_RATE).toInt(),
            delaySamplesR = (beatSec * 0.50 * SAMPLE_RATE).toInt(),
            feedback = 0.30,
            wetGain = 0.32
        )

        for (i in 0 until frames) {
            dryL[i] += padL[i]
            dryR[i] += padR[i]
        }

        return masterStereoToPcm(dryL, dryR, drive = 1.15)
    }

    /**
     * Band-limited warm analog sawtooth.
     */
    private fun warmSaw(freqHz: Double, t: Double, maxHarmonics: Int = 8): Double {
        var sum = 0.0
        var k = 1
        while (k <= maxHarmonics) {
            val f = freqHz * k
            if (f >= NYQUIST_SAFE) break
            val weight = (1.0 / k) * (1.0 - 0.04 * (k - 1))
            sum += sin(2.0 * PI * f * t) * weight
            k++
        }
        return sum * 0.62
    }

    /**
     * Band-limited crisp arcade pulse/square wave for catchy video-game lead punch.
     */
    private fun crispSquare(freqHz: Double, t: Double, maxHarmonics: Int = 7): Double {
        var sum = 0.0
        var k = 1
        while (k <= maxHarmonics) {
            val f = freqHz * k
            if (f >= NYQUIST_SAFE) break
            sum += sin(2.0 * PI * f * t) / k
            k += 2
        }
        return sum * 0.78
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
        val attackSamples = (0.08 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val releaseSamples = (0.14 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = outL.size

        val detuneL1 = 0.9936
        val detuneL2 = 1.0023
        val detuneR1 = 0.9977
        val detuneR2 = 1.0064

        val alpha = (2.0 * PI * cutoffHz / (2.0 * PI * cutoffHz + SAMPLE_RATE)).coerceIn(0.02, 0.78)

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

                val lfo = 1.0 + 0.0020 * sin(2.0 * PI * 0.55 * t + voiceIdx)
                val rawL = (warmSaw(baseFreq * detuneL1 * lfo, t, 6) + warmSaw(baseFreq * detuneL2, t, 6)) * 0.5
                val rawR = (warmSaw(baseFreq * detuneR1, t, 6) + warmSaw(baseFreq * detuneR2 * lfo, t, 6)) * 0.5

                lpL += alpha * (rawL - lpL)
                lpR += alpha * (rawR - lpR)

                val idx = (startSample + i) % n
                outL[idx] += lpL * env * amp
                outR[idx] += lpR * env * amp
            }
        }
    }

    /**
     * Bright Syncopated SuperSaw Chord Stab for modern electro-pop / arcade drive.
     */
    private fun addSupersawStab(
        outL: DoubleArray,
        outR: DoubleArray,
        startSample: Int,
        freqs: DoubleArray,
        durationSec: Double,
        cutoffHz: Double,
        amp: Double
    ) {
        val len = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val attackSamples = (0.005 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = outL.size

        for ((voiceIdx, baseFreq) in freqs.withIndex()) {
            var lpL = 0.0
            var lpR = 0.0
            val phaseOffset = voiceIdx * 0.21
            for (i in 0 until len) {
                val t = i.toDouble() / SAMPLE_RATE + phaseOffset
                val p = i.toDouble() / len
                val envIn = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val env = envIn * exp(-3.4 * p)

                val rawL = (warmSaw(baseFreq * 0.994, t, 7) + warmSaw(baseFreq * 1.005, t, 7)) * 0.5
                val rawR = (warmSaw(baseFreq * 0.996, t, 7) + warmSaw(baseFreq * 1.007, t, 7)) * 0.5

                val dynCut = cutoffHz * (0.35 + 0.65 * exp(-5.0 * p))
                val alpha = (2.0 * PI * dynCut / (2.0 * PI * dynCut + SAMPLE_RATE)).coerceIn(0.05, 0.85)
                lpL += alpha * (rawL - lpL)
                lpR += alpha * (rawR - lpR)

                val idx = (startSample + i) % n
                outL[idx] += lpL * env * amp
                outR[idx] += lpR * env * amp
            }
        }
    }

    /**
     * Punchy Electro-Funk / Arcade Octave Bass with fat sub sine + bright filter pluck.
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
        val attackSamples = (0.003 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val releaseSamples = (0.014 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = outL.size
        var lp = 0.0

        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len
            val envIn = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val rem = len - i
            val envOut = if (rem < releaseSamples) rem.toDouble() / releaseSamples else 1.0
            val env = envIn * envOut * exp(-1.1 * p)

            val sub = sin(2.0 * PI * freqHz * t) * 0.56
            val saw = (warmSaw(freqHz, t, 8) + warmSaw(freqHz * 1.005, t, 7)) * 0.45

            val cutoff = cutoffEndHz + (cutoffStartHz - cutoffEndHz) * exp(-6.8 * p)
            val alpha = (2.0 * PI * cutoff / (2.0 * PI * cutoff + SAMPLE_RATE)).coerceIn(0.03, 0.88)
            lp += alpha * (saw - lp)

            val sample = (sub + lp) * env * amp
            val idx = (startSample + i) % n
            outL[idx] += sample
            outR[idx] += sample
        }
    }

    /**
     * Shimmering FM Glass / Arcade Pluck Arpeggiator note with stereo panning.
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
        val attackSamples = (0.003 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val n = outL.size
        val gainL = cos((pan + 1.0) * PI * 0.25)
        val gainR = sin((pan + 1.0) * PI * 0.25)

        val fmIndexStart = if (bright) 2.6 else 1.6
        val decayRate = if (bright) 4.8 else 3.5

        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len
            val envIn = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val env = envIn * exp(-decayRate * p)

            val modIndex = fmIndexStart * exp(-8.5 * p)
            val mod = sin(2.0 * PI * (freqHz * 2.0) * t) * modIndex
            val carrier = sin(2.0 * PI * freqHz * t + mod)
            val sparkle = crispSquare(freqHz, t, 5) * 0.22 * exp(-6.0 * p)
            val sample = (carrier * 0.80 + sparkle) * env * amp

            val idx = (startSample + i) % n
            outL[idx] += sample * gainL
            outR[idx] += sample * gainR
        }
    }

    /**
     * Punchy Catchy Arcade Bell-Saw Hook Lead (crisp FM transient + detuned supersaw/square body).
     */
    private fun addArcadeHookLead(
        outL: DoubleArray,
        outR: DoubleArray,
        startSample: Int,
        freqHz: Double,
        durationSec: Double,
        pan: Double,
        amp: Double
    ) {
        val len = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val attackSamples = (0.005 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val releaseSamples = (0.035 * SAMPLE_RATE).toInt().coerceAtLeast(1)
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
            val env = envIn * envOut * (0.58 + 0.42 * exp(-3.2 * p))

            val vibRamp = ((t - 0.08) / 0.15).coerceIn(0.0, 1.0)
            val vib = sin(2.0 * PI * 5.8 * t) * 0.0038 * vibRamp
            val f = freqHz * (1.0 + vib)

            val sawLayer = (warmSaw(f * 0.995, t, 7) + warmSaw(f * 1.005, t, 7)) * 0.42
            val squareLayer = crispSquare(f, t, 6) * 0.36
            val chimeTransient = sin(2.0 * PI * f * 2.0 * t) * exp(-t * 28.0) * 0.24
            val raw = sawLayer + squareLayer + chimeTransient

            val dynCutoff = 3800.0 * (0.52 + 0.48 * exp(-3.0 * p))
            val alpha = (2.0 * PI * dynCutoff / (2.0 * PI * dynCutoff + SAMPLE_RATE)).coerceIn(0.06, 0.88)
            lp += alpha * (raw - lp)

            val sample = lp * env * amp
            val idx = (startSample + i) % n
            outL[idx] += sample * gainL
            outR[idx] += sample * gainR
        }
    }

    /**
     * Deep Punchy Club / Arcade Kick Drum.
     */
    private fun addRetroKick(outL: DoubleArray, outR: DoubleArray, startSample: Int, amp: Double) {
        val len = (0.19 * SAMPLE_RATE).toInt()
        val n = outL.size
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len
            val freq = 48.0 + 135.0 * exp(-t * 42.0)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 15.0) * (1.0 - p * 0.18)
            val click = sin(2.0 * PI * 1450.0 * t) * exp(-t * 240.0) * 0.28
            val sample = tanh((sin(phase) * env * 1.35 + click)) * amp
            val idx = (startSample + i) % n
            outL[idx] += sample
            outR[idx] += sample
        }
    }

    /**
     * Crisp Layered Hand-Clap for infectious groove.
     */
    private fun addCrispClap(outL: DoubleArray, outR: DoubleArray, startSample: Int, amp: Double) {
        val len = (0.13 * SAMPLE_RATE).toInt()
        val n = outL.size
        var prevL = 0.0
        var prevR = 0.0
        val burstOffsets = doubleArrayOf(0.0, 0.011, 0.022, 0.032)
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val nL = nextNoise()
            val nR = nextNoise()
            val bpL = (nL - 0.72 * prevL)
            val bpR = (nR - 0.72 * prevR)
            prevL = nL
            prevR = nR

            var clapEnv = 0.0
            for ((idxBurst, bo) in burstOffsets.withIndex()) {
                val dt = t - bo
                if (dt >= 0.0) {
                    val decay = if (idxBurst == burstOffsets.lastIndex) 24.0 else 130.0
                    clapEnv += exp(-dt * decay) * (if (idxBurst == burstOffsets.lastIndex) 0.85 else 0.45)
                }
            }
            val idx = (startSample + i) % n
            outL[idx] += bpL * clapEnv * amp
            outR[idx] += bpR * clapEnv * amp
        }
    }

    /**
     * Punchy Gated-Reverb Snare Drum.
     */
    private fun addGatedSnare(
        outL: DoubleArray,
        outR: DoubleArray,
        startSample: Int,
        amp: Double,
        tailSec: Double
    ) {
        val len = (tailSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val gateStart = (len * 0.78).toInt()
        val n = outL.size
        var prevL = 0.0
        var prevR = 0.0
        var lpL = 0.0
        var lpR = 0.0

        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / len

            val bodyFreq = 205.0 - 70.0 * (1.0 - exp(-t * 28.0))
            val body = sin(2.0 * PI * bodyFreq * t) * exp(-t * 28.0) * 0.62

            val nL = nextNoise()
            val nR = nextNoise()
            val hpL = nL - 0.55 * prevL
            val hpR = nR - 0.55 * prevR
            prevL = nL
            prevR = nR

            lpL += 0.48 * (hpL - lpL)
            lpR += 0.48 * (hpR - lpR)

            val gateEnv = if (i < gateStart) {
                0.78 + 0.22 * exp(-t * 18.0)
            } else {
                val gProg = (i - gateStart).toDouble() / (len - gateStart).coerceAtLeast(1)
                (1.0 - gProg) * (1.0 - gProg) * 0.78
            }
            val snap = exp(-t * 42.0) * 0.60

            val sL = (body + lpL * (snap + gateEnv * 0.42)) * amp * (1.0 - p * 0.08)
            val sR = (body + lpR * (snap + gateEnv * 0.42)) * amp * (1.0 - p * 0.08)
            val idx = (startSample + i) % n
            outL[idx] += sL
            outR[idx] += sR
        }
    }

    /**
     * Bright Crash Cymbal shimmer for Bar 1 / Bar 5 energy hits.
     */
    private fun addCrashCymbal(outL: DoubleArray, outR: DoubleArray, startSample: Int, amp: Double) {
        val len = (0.75 * SAMPLE_RATE).toInt()
        val n = outL.size
        var prevL = 0.0
        var prevR = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val nL = nextNoise()
            val nR = nextNoise()
            val hpL = nL - 0.88 * prevL
            val hpR = nR - 0.88 * prevR
            prevL = nL
            prevR = nR
            val env = exp(-t * 4.5) * (1.0 - exp(-t * 180.0))
            val idx = (startSample + i) % n
            outL[idx] += hpL * env * amp
            outR[idx] += hpR * env * amp
        }
    }

    /**
     * Punchy Pitch-Drop Tom for turnaround fills.
     */
    private fun addRetroTom(
        outL: DoubleArray,
        outR: DoubleArray,
        startSample: Int,
        startFreqHz: Double,
        pan: Double,
        amp: Double
    ) {
        val len = (0.18 * SAMPLE_RATE).toInt()
        val n = outL.size
        val gainL = cos((pan + 1.0) * PI * 0.25)
        val gainR = sin((pan + 1.0) * PI * 0.25)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = startFreqHz * (0.55 + 0.45 * exp(-t * 15.0))
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 14.0)
            val sample = (sin(phase) + nextNoise() * 0.08 * exp(-t * 35.0)) * env * amp
            val idx = (startSample + i) % n
            outL[idx] += sample * gainL
            outR[idx] += sample * gainR
        }
    }

    /**
     * Crisp Stereo Hi-Hat.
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
            val hp = raw - 0.86 * prev
            prev = raw
            val env = exp(-t / (durationSec * 0.30))
            val sample = hp * env * amp
            val idx = (startSample + i) % n
            outL[idx] += sample * gainL
            outR[idx] += sample * gainR
        }
    }

    /**
     * Sidechain Compressor Ducking triggered by kick drum timestamps.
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
                val gain = (1.0 - depth) + depth * (1.0 - exp(-5.0 * p))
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
     * Stereo Ping-Pong Tape Delay with smooth low-pass feedback damping.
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
        val tapeAlpha = 0.42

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
     * Soft mastering limiter producing punchy interleaved Stereo 16-bit PCM without harsh clipping.
     */
    private fun masterStereoToPcm(bufL: DoubleArray, bufR: DoubleArray, drive: Double): ShortArray {
        val frames = bufL.size
        val interleaved = ShortArray(frames * 2)
        for (i in 0 until frames) {
            val l = tanh(bufL[i] * drive) * Short.MAX_VALUE * 0.93
            val r = tanh(bufR[i] * drive) * Short.MAX_VALUE * 0.93
            interleaved[i * 2] = l.toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            interleaved[i * 2 + 1] = r.toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return interleaved
    }
}
