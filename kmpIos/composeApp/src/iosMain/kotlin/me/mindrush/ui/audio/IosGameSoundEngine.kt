package me.mindrush.ui.audio

import android.content.Context
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.AVFAudio.setActive
import platform.Foundation.NSData
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.Foundation.writeToFile
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class MusicScene {
    NONE,
    HUB,
    GAMEPLAY
}

/**
 * iOS Native Procedural Game Audio Engine backed by AVAudioPlayer + GameMusicSynth.
 * Pre-synthesizes harmonic marimba & chime WAV buffers and full 8-bar Rhodes/synth soundtracks
 * into NSTemporaryDirectory(), providing low-latency polyphonic playback on iOS.
 */
object GameSoundEngine {

    private const val SAMPLE_RATE = 22050
    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var initialized = false

    var isMuted: Boolean = false
    var isMusicEnabled: Boolean = true
    var isHapticsEnabled: Boolean = true

    private var desiredMusicScene: MusicScene = MusicScene.NONE
    private var activeMusicScene: MusicScene = MusicScene.NONE
    private var isMusicPausedByGame: Boolean = false
    private var isMusicPausedByLifecycle: Boolean = false

    private var hubMusicPath: String? = null
    private var gameplayMusicPath: String? = null
    private var musicPlayer: AVAudioPlayer? = null

    private var sfxPaths: MutableMap<String, String> = mutableMapOf()
    private val activeSfxPlayers: MutableList<AVAudioPlayer> = mutableListOf()

    private val comboSteps = arrayOf(
        false to 1.000f, // C5
        false to 1.122f, // D5
        false to 1.260f, // E5
        false to 1.498f, // G5
        false to 1.682f, // A5
        true to 1.000f,  // C6
        true to 1.122f,  // D6
        true to 1.260f,  // E6
        true to 1.498f   // G6
    )

    @OptIn(ExperimentalForeignApi::class)
    fun init(context: Context = Context()) {
        if (initialized) return
        initialized = true
        try {
            val session = AVAudioSession.sharedInstance()
            session.setCategory(AVAudioSessionCategoryAmbient, error = null)
            session.setActive(true, error = null)
        } catch (_: Throwable) {
        }

        audioScope.launch {
            try {
                val baseDir = NSTemporaryDirectory()
                fun registerSfx(key: String, generator: () -> ShortArray) {
                    val path = "${baseDir}mindrush_${key}.wav"
                    writeWavFile(path, generator())
                    sfxPaths[key] = path
                }

                registerSfx("click") {
                    synthHarmonic(freqHz = 740.0, overtoneRatio = 2.0, overtoneMix = 0.22, durationMs = 42, volume = 0.55f)
                }
                registerSfx("step") {
                    synthHarmonic(freqHz = 620.0, overtoneRatio = 1.5, overtoneMix = 0.18, durationMs = 36, volume = 0.45f)
                }
                registerSfx("tick") {
                    synthHarmonic(freqHz = 680.0, overtoneRatio = 2.5, overtoneMix = 0.28, durationMs = 28, volume = 0.55f)
                }
                registerSfx("combo_c5") {
                    synthHarmonic(freqHz = 523.25, overtoneRatio = 2.0, overtoneMix = 0.28, durationMs = 105, volume = 0.80f)
                }
                registerSfx("combo_c6") {
                    synthHarmonic(freqHz = 1046.50, overtoneRatio = 1.5, overtoneMix = 0.22, durationMs = 105, volume = 0.78f)
                }
                registerSfx("buzz") {
                    synthSoftBuzz(freqHz = 185.0, durationMs = 145, volume = 0.72f)
                }
                registerSfx("count") {
                    synthHarmonic(freqHz = 523.25, overtoneRatio = 2.0, overtoneMix = 0.20, durationMs = 75, volume = 0.68f)
                }
                registerSfx("go") {
                    concatPcm(
                        synthHarmonic(freqHz = 783.99, overtoneRatio = 2.0, overtoneMix = 0.26, durationMs = 72, volume = 0.75f),
                        synthHarmonic(freqHz = 1046.50, overtoneRatio = 2.0, overtoneMix = 0.30, durationMs = 185, volume = 0.88f)
                    )
                }
                registerSfx("timesup") {
                    concatPcm(
                        synthHarmonic(freqHz = 783.99, overtoneRatio = 2.0, overtoneMix = 0.24, durationMs = 105, volume = 0.76f),
                        synthHarmonic(freqHz = 523.25, overtoneRatio = 1.5, overtoneMix = 0.22, durationMs = 220, volume = 0.82f)
                    )
                }
                registerSfx("match") {
                    concatPcm(
                        synthHarmonic(freqHz = 587.33, overtoneRatio = 2.0, overtoneMix = 0.25, durationMs = 85, volume = 0.70f),
                        synthHarmonic(freqHz = 880.00, overtoneRatio = 2.0, overtoneMix = 0.30, durationMs = 165, volume = 0.80f)
                    )
                }
                registerSfx("victory") {
                    concatPcm(
                        synthHarmonic(freqHz = 523.25, overtoneRatio = 2.0, overtoneMix = 0.30, durationMs = 90, volume = 0.78f),
                        synthHarmonic(freqHz = 659.25, overtoneRatio = 2.0, overtoneMix = 0.30, durationMs = 90, volume = 0.82f),
                        synthHarmonic(freqHz = 783.99, overtoneRatio = 2.0, overtoneMix = 0.30, durationMs = 105, volume = 0.86f),
                        synthHarmonic(freqHz = 1046.50, overtoneRatio = 2.0, overtoneMix = 0.32, durationMs = 250, volume = 0.92f)
                    )
                }

                val hubPath = "${baseDir}mindrush_bgm_hub_v3_synthwave.wav"
                writeWavFile(hubPath, GameMusicSynth.buildHubAmbientLoop(), channels = GameMusicSynth.MUSIC_CHANNELS)
                hubMusicPath = hubPath

                val gamePath = "${baseDir}mindrush_bgm_gameplay_v3_synthwave.wav"
                writeWavFile(gamePath, GameMusicSynth.buildGameplayFlowLoop(), channels = GameMusicSynth.MUSIC_CHANNELS)
                gameplayMusicPath = gamePath

                syncMusicPlayback()
            } catch (_: Throwable) {
            }
        }
    }

    fun setMusicScene(scene: MusicScene) {
        if (desiredMusicScene == scene) return
        desiredMusicScene = scene
        syncMusicPlayback()
    }

    fun setMusicPausedByGame(paused: Boolean) {
        if (isMusicPausedByGame == paused) return
        isMusicPausedByGame = paused
        syncMusicPlayback()
    }

    fun setMusicEnabledState(enabled: Boolean) {
        isMusicEnabled = enabled
        syncMusicPlayback()
    }

    fun pauseAll() {
        isMusicPausedByLifecycle = true
        syncMusicPlayback()
    }

    fun resumeAll() {
        isMusicPausedByLifecycle = false
        syncMusicPlayback()
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun syncMusicPlayback() {
        audioScope.launch(Dispatchers.Main) {
            try {
                val shouldPlay = isMusicEnabled &&
                    !isMusicPausedByLifecycle &&
                    !isMusicPausedByGame &&
                    desiredMusicScene != MusicScene.NONE

                if (!shouldPlay) {
                    musicPlayer?.pause()
                    return@launch
                }

                val targetPath = when (desiredMusicScene) {
                    MusicScene.HUB -> hubMusicPath
                    MusicScene.GAMEPLAY -> gameplayMusicPath
                    MusicScene.NONE -> null
                } ?: return@launch

                val targetVol = when (desiredMusicScene) {
                    MusicScene.HUB -> 0.34f
                    MusicScene.GAMEPLAY -> 0.40f
                    MusicScene.NONE -> 0f
                }

                if (activeMusicScene != desiredMusicScene || musicPlayer == null) {
                    musicPlayer?.stop()
                    musicPlayer = null
                    val url = NSURL.fileURLWithPath(targetPath)
                    val player = AVAudioPlayer(contentsOfURL = url, error = null)
                    player.numberOfLoops = -1
                    player.volume = targetVol
                    player.prepareToPlay()
                    player.play()
                    musicPlayer = player
                    activeMusicScene = desiredMusicScene
                } else {
                    musicPlayer?.let { player ->
                        player.volume = targetVol
                        if (!player.playing) {
                            player.play()
                        }
                    }
                }
            } catch (_: Throwable) {
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun playSample(key: String, volume: Float = 0.45f, rate: Float = 1.0f) {
        if (isMuted) return
        val path = sfxPaths[key] ?: return
        audioScope.launch(Dispatchers.Main) {
            try {
                activeSfxPlayers.removeAll { !it.playing }
                val url = NSURL.fileURLWithPath(path)
                val player = AVAudioPlayer(contentsOfURL = url, error = null)
                player.enableRate = true
                player.rate = rate.coerceIn(0.5f, 2.0f)
                player.volume = volume.coerceIn(0f, 1f)
                player.prepareToPlay()
                player.play()
                activeSfxPlayers.add(player)
                if (activeSfxPlayers.size > 12) {
                    activeSfxPlayers.removeAt(0)
                }
            } catch (_: Throwable) {
            }
        }
    }

    fun playButtonClick() = playSample("click", volume = 0.32f)
    fun playSoftStep() = playSample("step", volume = 0.28f)
    fun playRouletteTick(pitchFactor: Float = 1f) =
        playSample("tick", volume = 0.35f, rate = pitchFactor.coerceIn(0.8f, 1.35f))
    fun playMatchFoundChime() = playSample("match", volume = 0.48f)

    fun playComboHit(comboCount: Int) {
        val idx = (comboCount - 1).coerceIn(0, comboSteps.lastIndex)
        val (useHigh, rate) = comboSteps[idx]
        val key = if (useHigh) "combo_c6" else "combo_c5"
        playSample(key, volume = 0.56f, rate = rate)
        if (comboCount >= 5) {
            playSample("combo_c6", volume = 0.26f, rate = (rate * 1.25f).coerceAtMost(2.0f))
        }
    }

    fun playWrongBuzzer() = playSample("buzz", volume = 0.46f)

    fun playCountdownTick(isFinalGo: Boolean) {
        if (isFinalGo) {
            playSample("go", volume = 0.56f)
        } else {
            playSample("count", volume = 0.42f)
        }
    }

    fun playTimesUpChime() = playSample("timesup", volume = 0.54f)

    fun playPadHighlight(stepIndex: Int) {
        val (useHigh, rate) = comboSteps[stepIndex.mod(comboSteps.size)]
        playSample(if (useHigh) "combo_c6" else "combo_c5", volume = 0.45f, rate = rate)
    }

    fun playVictoryFanfare() = playSample("victory", volume = 0.60f)

    private fun synthHarmonic(
        freqHz: Double,
        overtoneRatio: Double,
        overtoneMix: Double,
        durationMs: Int,
        volume: Float
    ): ShortArray {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        if (sampleCount <= 0) return ShortArray(0)
        val pcm = ShortArray(sampleCount)
        val attackSamples = (SAMPLE_RATE * 0.004).toInt().coerceAtLeast(1)

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / sampleCount
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val decay = exp(-3.4 * progress) * (1.0 - progress * 0.22)
            val env = attack * decay
            val fundamental = sin(2.0 * PI * freqHz * t)
            val overtone = sin(2.0 * PI * (freqHz * overtoneRatio) * t) * overtoneMix * exp(-6.0 * progress)
            val sample = (fundamental + overtone) / (1.0 + overtoneMix)
            pcm[i] = (sample * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return pcm
    }

    private fun synthSoftBuzz(freqHz: Double, durationMs: Int, volume: Float): ShortArray {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        if (sampleCount <= 0) return ShortArray(0)
        val pcm = ShortArray(sampleCount)
        val attackSamples = (SAMPLE_RATE * 0.005).toInt().coerceAtLeast(1)

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / sampleCount
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val env = attack * exp(-3.0 * progress)
            val wave = 0.65 * sin(2.0 * PI * freqHz * t) + 0.35 * sin(2.0 * PI * (freqHz * 1.41) * t)
            pcm[i] = (wave * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return pcm
    }

    private fun concatPcm(vararg chunks: ShortArray): ShortArray {
        val total = chunks.sumOf { it.size }
        val result = ShortArray(total)
        var offset = 0
        for (chunk in chunks) {
            chunk.copyInto(result, offset)
            offset += chunk.size
        }
        return result
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun writeWavFile(filePath: String, pcm: ShortArray, channels: Int = 1) {
        val dataSize = pcm.size * 2
        val byteRate = SAMPLE_RATE * channels * 2
        val totalSize = 44 + dataSize
        val bytes = ByteArray(totalSize)

        fun putAscii(offset: Int, s: String) {
            for (i in s.indices) {
                bytes[offset + i] = s[i].code.toByte()
            }
        }
        fun putIntLE(offset: Int, v: Int) {
            bytes[offset] = (v and 0xFF).toByte()
            bytes[offset + 1] = ((v ushr 8) and 0xFF).toByte()
            bytes[offset + 2] = ((v ushr 16) and 0xFF).toByte()
            bytes[offset + 3] = ((v ushr 24) and 0xFF).toByte()
        }
        fun putShortLE(offset: Int, v: Int) {
            bytes[offset] = (v and 0xFF).toByte()
            bytes[offset + 1] = ((v ushr 8) and 0xFF).toByte()
        }

        putAscii(0, "RIFF")
        putIntLE(4, 36 + dataSize)
        putAscii(8, "WAVE")
        putAscii(12, "fmt ")
        putIntLE(16, 16)
        putShortLE(20, 1)
        putShortLE(22, channels)
        putIntLE(24, SAMPLE_RATE)
        putIntLE(28, byteRate)
        putShortLE(32, channels * 2)
        putShortLE(34, 16)
        putAscii(36, "data")
        putIntLE(40, dataSize)

        var pos = 44
        for (sample in pcm) {
            val s = sample.toInt()
            bytes[pos] = (s and 0xFF).toByte()
            bytes[pos + 1] = ((s ushr 8) and 0xFF).toByte()
            pos += 2
        }

        bytes.usePinned { pinned ->
            val nsData = NSData.create(bytes = pinned.addressOf(0), length = totalSize.toULong())
            nsData.writeToFile(filePath, atomically = true)
        }
    }
}
