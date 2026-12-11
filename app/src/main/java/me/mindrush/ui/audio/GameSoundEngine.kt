package me.mindrush.ui.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class MusicScene {
    NONE,
    HUB,
    GAMEPLAY
}

/**
 * Low-Latency Polyphonic Procedural Game Audio Engine backed by Android SoundPool.
 * Pre-synthesizes harmonic marimba & chime WAV buffers into app cache once on startup,
 * allowing zero-lag overlapping playback during rapid 5+ taps/sec combo bursts.
 */
object GameSoundEngine {

    private const val SAMPLE_RATE = 22050
    private val initExecutor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "MindRush-SoundInit").apply { isDaemon = true }
    }
    private val musicExecutor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "MindRush-Music").apply { isDaemon = true }
    }
    private val initialized = AtomicBoolean(false)

    @Volatile
    var isMuted: Boolean = false

    @Volatile
    var isMusicEnabled: Boolean = true

    @Volatile
    var isHapticsEnabled: Boolean = true

    @Volatile
    private var soundPool: SoundPool? = null

    @Volatile private var cacheDirPath: File? = null
    @Volatile private var hubMusicFile: File? = null
    @Volatile private var gameplayMusicFile: File? = null
    @Volatile private var musicPlayer: MediaPlayer? = null
    @Volatile private var activeMusicScene: MusicScene = MusicScene.NONE
    @Volatile private var desiredMusicScene: MusicScene = MusicScene.NONE
    @Volatile private var isMusicPausedByGame: Boolean = false
    @Volatile private var isMusicPausedByLifecycle: Boolean = false

    @Volatile private var idClick: Int = 0
    @Volatile private var idSoftStep: Int = 0
    @Volatile private var idRouletteTick: Int = 0
    @Volatile private var idComboBaseC5: Int = 0
    @Volatile private var idComboHighC6: Int = 0
    @Volatile private var idWrongBuzz: Int = 0
    @Volatile private var idCountdownBeat: Int = 0
    @Volatile private var idCountdownGo: Int = 0
    @Volatile private var idTimesUp: Int = 0
    @Volatile private var idMatchChime: Int = 0
    @Volatile private var idVictoryFanfare: Int = 0

    // Pentatonic major ratios relative to C5 (523.25 Hz) and C6 (1046.50 Hz)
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

    fun init(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        initExecutor.execute {
            try {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val pool = SoundPool.Builder()
                    .setMaxStreams(8)
                    .setAudioAttributes(attrs)
                    .build()

                val dir = File(appContext.cacheDir, "mindrush_sfx_v1").apply { mkdirs() }
                cacheDirPath = dir

                idClick = loadSynth(pool, dir, "click.wav") {
                    synthHarmonic(freqHz = 740.0, overtoneRatio = 2.0, overtoneMix = 0.22, durationMs = 42, volume = 0.55f)
                }
                idSoftStep = loadSynth(pool, dir, "step.wav") {
                    synthHarmonic(freqHz = 620.0, overtoneRatio = 1.5, overtoneMix = 0.18, durationMs = 36, volume = 0.45f)
                }
                idRouletteTick = loadSynth(pool, dir, "tick.wav") {
                    synthHarmonic(freqHz = 680.0, overtoneRatio = 2.5, overtoneMix = 0.28, durationMs = 28, volume = 0.55f)
                }
                idComboBaseC5 = loadSynth(pool, dir, "combo_c5.wav") {
                    synthHarmonic(freqHz = 523.25, overtoneRatio = 2.0, overtoneMix = 0.28, durationMs = 105, volume = 0.80f)
                }
                idComboHighC6 = loadSynth(pool, dir, "combo_c6.wav") {
                    synthHarmonic(freqHz = 1046.50, overtoneRatio = 1.5, overtoneMix = 0.22, durationMs = 105, volume = 0.78f)
                }
                idWrongBuzz = loadSynth(pool, dir, "buzz.wav") {
                    synthSoftBuzz(freqHz = 185.0, durationMs = 145, volume = 0.72f)
                }
                idCountdownBeat = loadSynth(pool, dir, "count.wav") {
                    synthHarmonic(freqHz = 523.25, overtoneRatio = 2.0, overtoneMix = 0.20, durationMs = 75, volume = 0.68f)
                }
                idCountdownGo = loadSynth(pool, dir, "go.wav") {
                    concatPcm(
                        synthHarmonic(freqHz = 783.99, overtoneRatio = 2.0, overtoneMix = 0.26, durationMs = 72, volume = 0.75f),
                        synthHarmonic(freqHz = 1046.50, overtoneRatio = 2.0, overtoneMix = 0.30, durationMs = 185, volume = 0.88f)
                    )
                }
                idTimesUp = loadSynth(pool, dir, "timesup.wav") {
                    concatPcm(
                        synthHarmonic(freqHz = 783.99, overtoneRatio = 2.0, overtoneMix = 0.24, durationMs = 105, volume = 0.76f),
                        synthHarmonic(freqHz = 523.25, overtoneRatio = 1.5, overtoneMix = 0.22, durationMs = 220, volume = 0.82f)
                    )
                }
                idMatchChime = loadSynth(pool, dir, "match.wav") {
                    concatPcm(
                        synthHarmonic(freqHz = 587.33, overtoneRatio = 2.0, overtoneMix = 0.25, durationMs = 85, volume = 0.70f),
                        synthHarmonic(freqHz = 880.00, overtoneRatio = 2.0, overtoneMix = 0.30, durationMs = 165, volume = 0.80f)
                    )
                }
                idVictoryFanfare = loadSynth(pool, dir, "victory.wav") {
                    concatPcm(
                        synthHarmonic(freqHz = 523.25, overtoneRatio = 2.0, overtoneMix = 0.30, durationMs = 90, volume = 0.78f),
                        synthHarmonic(freqHz = 659.25, overtoneRatio = 2.0, overtoneMix = 0.30, durationMs = 90, volume = 0.82f),
                        synthHarmonic(freqHz = 783.99, overtoneRatio = 2.0, overtoneMix = 0.30, durationMs = 105, volume = 0.86f),
                        synthHarmonic(freqHz = 1046.50, overtoneRatio = 2.0, overtoneMix = 0.32, durationMs = 250, volume = 0.92f)
                    )
                }

                soundPool = pool

                // Pre-synthesize seamless stereo High-Energy Arcade Synth music tracks in cache (v4)
                File(dir, "bgm_hub_v1.wav").delete()
                File(dir, "bgm_gameplay_v1.wav").delete()
                File(dir, "bgm_hub_v2.wav").delete()
                File(dir, "bgm_gameplay_v2.wav").delete()
                File(dir, "bgm_hub_v3_synthwave.wav").delete()
                File(dir, "bgm_gameplay_v3_synthwave.wav").delete()

                val hubFile = File(dir, "bgm_hub_v4_arcade.wav")
                if (!hubFile.exists() || hubFile.length() < 1024L) {
                    writeWavFile(hubFile, GameMusicSynth.buildHubAmbientLoop(), channels = GameMusicSynth.MUSIC_CHANNELS)
                }
                hubMusicFile = hubFile

                val gameFile = File(dir, "bgm_gameplay_v4_arcade.wav")
                if (!gameFile.exists() || gameFile.length() < 1024L) {
                    writeWavFile(gameFile, GameMusicSynth.buildGameplayFlowLoop(), channels = GameMusicSynth.MUSIC_CHANNELS)
                }
                gameplayMusicFile = gameFile

                syncMusicPlayback()
            } catch (_: Throwable) {
                // Gracefully degrade in headless / test environments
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
        try {
            soundPool?.autoPause()
        } catch (_: Throwable) {
        }
        syncMusicPlayback()
    }

    fun resumeAll() {
        isMusicPausedByLifecycle = false
        try {
            soundPool?.autoResume()
        } catch (_: Throwable) {
        }
        syncMusicPlayback()
    }

    private fun syncMusicPlayback() {
        musicExecutor.execute {
            try {
                val shouldPlay = isMusicEnabled &&
                    !isMusicPausedByLifecycle &&
                    !isMusicPausedByGame &&
                    desiredMusicScene != MusicScene.NONE

                if (!shouldPlay) {
                    musicPlayer?.let { player ->
                        if (player.isPlaying) player.pause()
                    }
                    return@execute
                }

                val targetFile = when (desiredMusicScene) {
                    MusicScene.HUB -> hubMusicFile
                    MusicScene.GAMEPLAY -> gameplayMusicFile
                    MusicScene.NONE -> null
                } ?: return@execute

                val targetVol = when (desiredMusicScene) {
                    MusicScene.HUB -> 0.50f
                    MusicScene.GAMEPLAY -> 0.56f
                    MusicScene.NONE -> 0f
                }

                if (activeMusicScene != desiredMusicScene || musicPlayer == null) {
                    try {
                        musicPlayer?.stop()
                    } catch (_: Throwable) {
                    }
                    try {
                        musicPlayer?.release()
                    } catch (_: Throwable) {
                    }
                    musicPlayer = null
                    activeMusicScene = MusicScene.NONE

                    val attrs = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()

                    val player = MediaPlayer().apply {
                        setAudioAttributes(attrs)
                        setDataSource(targetFile.absolutePath)
                        isLooping = true
                        prepare()
                        setVolume(targetVol, targetVol)
                        start()
                    }
                    musicPlayer = player
                    activeMusicScene = desiredMusicScene
                } else {
                    musicPlayer?.let { player ->
                        player.setVolume(targetVol, targetVol)
                        if (!player.isPlaying) {
                            player.start()
                        }
                    }
                }
            } catch (_: Throwable) {
                // Gracefully ignore in headless / restricted audio environments
            }
        }
    }

    private fun playSample(soundId: Int, volume: Float = 0.45f, rate: Float = 1.0f) {
        if (isMuted || soundId == 0) return
        val pool = soundPool ?: return
        try {
            val vol = volume.coerceIn(0f, 1f)
            pool.play(soundId, vol, vol, 1, 0, rate.coerceIn(0.5f, 2.0f))
        } catch (_: Throwable) {
        }
    }

    fun playButtonClick() = playSample(idClick, volume = 0.32f)

    fun playSoftStep() = playSample(idSoftStep, volume = 0.28f)

    fun playRouletteTick(pitchFactor: Float = 1f) =
        playSample(idRouletteTick, volume = 0.35f, rate = pitchFactor.coerceIn(0.8f, 1.35f))

    fun playMatchFoundChime() = playSample(idMatchChime, volume = 0.48f)

    fun playComboHit(comboCount: Int) {
        val idx = (comboCount - 1).coerceIn(0, comboSteps.lastIndex)
        val (useHigh, rate) = comboSteps[idx]
        val sampleId = if (useHigh) idComboHighC6 else idComboBaseC5
        playSample(sampleId, volume = 0.56f, rate = rate)
        if (comboCount >= 5) {
            playSample(idComboHighC6, volume = 0.26f, rate = (rate * 1.25f).coerceAtMost(2.0f))
        }
    }

    fun playWrongBuzzer() = playSample(idWrongBuzz, volume = 0.46f)

    fun playCountdownTick(isFinalGo: Boolean) {
        if (isFinalGo) {
            playSample(idCountdownGo, volume = 0.56f)
        } else {
            playSample(idCountdownBeat, volume = 0.42f)
        }
    }

    fun playTimesUpChime() = playSample(idTimesUp, volume = 0.54f)

    fun playPadHighlight(stepIndex: Int) {
        val (useHigh, rate) = comboSteps[stepIndex.mod(comboSteps.size)]
        playSample(if (useHigh) idComboHighC6 else idComboBaseC5, volume = 0.45f, rate = rate)
    }

    fun playVictoryFanfare() = playSample(idVictoryFanfare, volume = 0.60f)

    private fun loadSynth(pool: SoundPool, dir: File, fileName: String, generator: () -> ShortArray): Int {
        val file = File(dir, fileName)
        if (!file.exists() || file.length() < 64L) {
            writeWavFile(file, generator())
        }
        return pool.load(file.absolutePath, 1)
    }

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

    private fun writeWavFile(file: File, pcm: ShortArray, channels: Int = 1) {
        val dataSize = pcm.size * 2
        val blockAlign = (channels * 2).toShort()
        val byteRate = SAMPLE_RATE * channels * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM chunk size
            putShort(1) // PCM format
            putShort(channels.toShort()) // Mono (SFX) or Stereo (Music)
            putInt(SAMPLE_RATE)
            putInt(byteRate)
            putShort(blockAlign)
            putShort(16) // Bits per sample
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()

        val pcmBytes = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (sample in pcm) {
            pcmBytes.putShort(sample)
        }

        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(pcmBytes.array())
        }
    }
}
