package me.mindrush.ui.viewmodel

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.mindrush.data.BattleSettlementResult
import me.mindrush.data.ForceGradeUpExamResult
import me.mindrush.data.MindRushRepository
import me.mindrush.data.SoloSettlementResult
import me.mindrush.data.local.BattleHistoryEntity
import me.mindrush.data.local.DailyActivityEntity
import me.mindrush.data.local.GameRecordEntity
import me.mindrush.data.local.MindRushDatabase
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.data.local.SoloHistoryEntity
import me.mindrush.model.BotOpponentGenerator
import me.mindrush.model.BotRivalProfile
import me.mindrush.model.ChallengerPace
import me.mindrush.model.CognitiveAxis
import me.mindrush.model.CognitiveRadarScores
import me.mindrush.model.MiniGameType
import me.mindrush.model.RoundTelemetry
import me.mindrush.model.ScoringEngine
import me.mindrush.ui.audio.GameSoundEngine
import kotlin.math.ceil
import kotlin.math.max

enum class SessionMode {
    QUICK_MATCH,
    CUSTOM_MIX,
    DAILY_WORKOUT,
    SOLO_TRAINING,
    FORCE_GRADE_UP_EXAM
}

enum class BattleStage {
    IDLE,
    MATCH_BRIEFING,
    ROUND_INTERVAL,
    HOW_TO,
    ACTIVE_ROUND,
    BATTLE_RESULT,
    SOLO_RESULT,
    GRADE_EXAM_RESULT
}

data class ActiveSessionState(
    val stage: BattleStage = BattleStage.IDLE,
    val mode: SessionMode = SessionMode.QUICK_MATCH,
    val seed: Long = System.currentTimeMillis(),
    val rival: BotRivalProfile? = null,
    val pace: ChallengerPace = ChallengerPace.BALANCED,
    val focusAxis: CognitiveAxis? = null,
    val featuredFirstGame: MiniGameType? = null,
    val roundGames: List<MiniGameType> = listOf(
        MiniGameType.OPERATIONS,
        MiniGameType.FOLLOW_THE_LEADER,
        MiniGameType.FLICK_MASTER
    ),
    val currentRoundIndex: Int = 0,
    val howToSecondsLeft: Int = ScoringEngine.HOWTO_TIME_LIMIT_SEC,
    val roundTimeRemainingSec: Float = ScoringEngine.TRAINING_TIME_LIMIT_SEC.toFloat(),
    val playerRoundScore: Int = 0,
    val rivalRoundScore: Int = 0,
    val currentCombo: Int = 0,
    val maxComboThisRound: Int = 0,
    val baseScoreAccum: Int = 0,
    val comboBonusAccum: Int = 0,
    val speedBonusAccum: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val totalReactionTimeMs: Long = 0L,
    val answerEventCounter: Int = 0,
    val lastPointPopupText: String? = null,
    val lastAnswerWasCorrect: Boolean? = null,
    val completedRounds: List<RoundTelemetry> = emptyList(),
    val battleSettlement: BattleSettlementResult? = null,
    val soloSettlement: SoloSettlementResult? = null,
    val examSettlement: ForceGradeUpExamResult? = null,
    val isPaused: Boolean = false,
    val activeRoundElapsedMs: Long = 0L,
    val isReadyGoOverlayVisible: Boolean = false,
    val readyGoLabel: String = "READY",
    val isTimesUpOverlayVisible: Boolean = false
) {
    val activeGameType: MiniGameType
        get() = roundGames.getOrElse(currentRoundIndex) { MiniGameType.OPERATIONS }

    val activeRoundSeed: Long
        get() = seed + (currentRoundIndex + 1) * 1009L

    val playerTotalScoreSoFar: Int
        get() = completedRounds.sumOf { it.playerScore } +
            if (stage == BattleStage.ACTIVE_ROUND) playerRoundScore else 0

    val rivalTotalScoreSoFar: Int
        get() = completedRounds.sumOf { it.rivalScore } +
            if (stage == BattleStage.ACTIVE_ROUND) rivalRoundScore else 0
}

class MindRushViewModel(
    private val repository: MindRushRepository,
    private val prefs: SharedPreferences? = null
) : ViewModel() {

    private val _isProfileLoaded = MutableStateFlow(false)
    val isProfileLoaded: StateFlow<Boolean> = _isProfileLoaded.asStateFlow()

    val profileState: StateFlow<PlayerProfileEntity> = repository.playerProfileFlow
        .map { it ?: PlayerProfileEntity() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlayerProfileEntity()
        )

    val gameRecordsMap: StateFlow<Map<Int, GameRecordEntity>> = repository.gameRecordsFlow
        .map { list -> list.associateBy { it.gameId } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val battleHistoryState: StateFlow<List<BattleHistoryEntity>> = repository.battleHistoryFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val dailyActivityState: StateFlow<List<DailyActivityEntity>> = repository.dailyActivityFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val soloHistoryState: StateFlow<List<SoloHistoryEntity>> = repository.soloHistoryFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _sessionState = MutableStateFlow(ActiveSessionState())
    val sessionState: StateFlow<ActiveSessionState> = _sessionState.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _soundMuted = MutableStateFlow(
        prefs?.getBoolean(KEY_SOUND_MUTED, GameSoundEngine.isMuted) ?: GameSoundEngine.isMuted
    )
    val soundMutedState: StateFlow<Boolean> = _soundMuted.asStateFlow()

    private val _musicEnabled = MutableStateFlow(
        prefs?.getBoolean(KEY_MUSIC_ENABLED, GameSoundEngine.isMusicEnabled) ?: GameSoundEngine.isMusicEnabled
    )
    val musicEnabledState: StateFlow<Boolean> = _musicEnabled.asStateFlow()

    private val _hapticsEnabled = MutableStateFlow(
        prefs?.getBoolean(KEY_HAPTICS_ENABLED, GameSoundEngine.isHapticsEnabled) ?: GameSoundEngine.isHapticsEnabled
    )
    val hapticsEnabledState: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    private val _autoSkipHowTo = MutableStateFlow(
        prefs?.getBoolean(KEY_AUTO_SKIP_HOWTO, true) ?: true
    )
    val autoSkipHowToState: StateFlow<Boolean> = _autoSkipHowTo.asStateFlow()

    private var stageTimerJob: Job? = null
    private var isStartingBattleSession: Boolean = false
    private var rivalTimelineEvents: List<Pair<Int, Int>> = emptyList()
    private var lastAppliedRivalSecond: Int = -1

    init {
        GameSoundEngine.isMuted = _soundMuted.value
        GameSoundEngine.setMusicEnabledState(_musicEnabled.value)
        GameSoundEngine.isHapticsEnabled = _hapticsEnabled.value
        viewModelScope.launch {
            repository.ensureInitialized()
            _isProfileLoaded.value = true
        }
    }

    fun completeOnboarding(playerName: String, avatarColorIndex: Int, colorblindMode: Boolean) {
        viewModelScope.launch {
            repository.completeOnboarding(playerName, avatarColorIndex, colorblindMode)
        }
    }

    fun toggleFavorite(gameId: Int) {
        viewModelScope.launch {
            val favorited = repository.toggleGameFavorite(gameId)
            _statusBannerMessage.value = if (favorited) "Pinned to Favorites" else "Removed from Favorites"
        }
    }

    fun dismissBannerMessage() {
        _statusBannerMessage.value = null
    }

    fun toggleSoundMuted() {
        val nextMuted = !_soundMuted.value
        GameSoundEngine.isMuted = nextMuted
        _soundMuted.value = nextMuted
        prefs?.edit()?.putBoolean(KEY_SOUND_MUTED, nextMuted)?.apply()
        if (!nextMuted) GameSoundEngine.playButtonClick()
    }

    fun toggleMusicEnabled() {
        val nextEnabled = !_musicEnabled.value
        _musicEnabled.value = nextEnabled
        GameSoundEngine.setMusicEnabledState(nextEnabled)
        prefs?.edit()?.putBoolean(KEY_MUSIC_ENABLED, nextEnabled)?.apply()
        GameSoundEngine.playButtonClick()
    }

    fun toggleHapticsEnabled() {
        val nextEnabled = !_hapticsEnabled.value
        GameSoundEngine.isHapticsEnabled = nextEnabled
        _hapticsEnabled.value = nextEnabled
        prefs?.edit()?.putBoolean(KEY_HAPTICS_ENABLED, nextEnabled)?.apply()
        GameSoundEngine.playButtonClick()
    }

    fun toggleAutoSkipHowTo() {
        val next = !_autoSkipHowTo.value
        _autoSkipHowTo.value = next
        prefs?.edit()?.putBoolean(KEY_AUTO_SKIP_HOWTO, next)?.apply()
        GameSoundEngine.playButtonClick()
    }

    fun pauseRound() {
        val st = _sessionState.value.stage
        if (st == BattleStage.ACTIVE_ROUND || st == BattleStage.HOW_TO) {
            _sessionState.update { it.copy(isPaused = true) }
            if (st == BattleStage.ACTIVE_ROUND) {
                GameSoundEngine.setMusicPausedByGame(true)
            }
        }
    }

    fun resumeRound() {
        _sessionState.update { it.copy(isPaused = false) }
        GameSoundEngine.setMusicPausedByGame(false)
    }

    fun toggleColorblindMode() {
        viewModelScope.launch {
            val enabled = repository.toggleColorblindMode()
            _statusBannerMessage.value = if (enabled) {
                "Colorblind Mode turned ON"
            } else {
                "Colorblind Mode turned OFF"
            }
        }
    }

    fun updateIdentity(name: String, avatarColorIndex: Int, colorblindMode: Boolean) {
        viewModelScope.launch {
            repository.updatePlayerIdentity(name, avatarColorIndex, colorblindMode)
            _statusBannerMessage.value = "Profile saved!"
        }
    }

    fun resetLocalProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _statusBannerMessage.value = "All scores and history cleared."
        }
    }

    fun startBattleSession(
        mode: SessionMode,
        focusAxis: CognitiveAxis? = null,
        pace: ChallengerPace = ChallengerPace.BALANCED,
        featuredFirstGame: MiniGameType? = null
    ) {
        if (isStartingBattleSession) return
        isStartingBattleSession = true
        viewModelScope.launch {
            try {
                val profile = repository.ensureInitialized()

                // Local calendar day seed so Daily Workout stays synchronized with local midnight
                val seed = if (mode == SessionMode.DAILY_WORKOUT) {
                    MindRushRepository.currentLocalDayEpochAndWeekday().first * 987654321L
                } else {
                    System.currentTimeMillis()
                }

                val playerRadar = CognitiveRadarScores(
                    speed = profile.speedScore,
                    judgment = profile.judgmentScore,
                    calculation = profile.calculationScore,
                    accuracy = profile.accuracyScore,
                    observation = profile.observationScore,
                    memory = profile.memoryScore
                )
                val rival = BotOpponentGenerator.createRivalForPlayer(
                    playerGradeIndex = profile.gradeIndex,
                    playerRating = profile.rating,
                    playerRadar = playerRadar,
                    seed = seed,
                    pace = pace
                )

                val initialGames = MiniGameType.drawBattleSet(
                    seed = seed,
                    focusAxis = focusAxis,
                    featuredFirstGame = featuredFirstGame
                )

                stageTimerJob?.cancel()
                GameSoundEngine.playMatchFoundChime()
                _sessionState.value = ActiveSessionState(
                    stage = BattleStage.MATCH_BRIEFING,
                    mode = mode,
                    seed = seed,
                    rival = rival,
                    pace = pace,
                    focusAxis = focusAxis,
                    featuredFirstGame = featuredFirstGame,
                    roundGames = initialGames,
                    currentRoundIndex = 0
                )
            } finally {
                isStartingBattleSession = false
            }
        }
    }

    fun startFeaturedDuel(gameType: MiniGameType) {
        startBattleSession(
            mode = SessionMode.QUICK_MATCH,
            featuredFirstGame = gameType
        )
    }

    fun startCustomBattle(focusAxis: CognitiveAxis?, pace: ChallengerPace) {
        startBattleSession(
            mode = SessionMode.CUSTOM_MIX,
            focusAxis = focusAxis,
            pace = pace
        )
    }

    fun setRoundOneGame(preferredGame: MiniGameType) {
        val current = _sessionState.value
        if (current.stage != BattleStage.MATCH_BRIEFING) return
        if (current.roundGames.firstOrNull() == preferredGame) return
        val remaining = current.roundGames.filter { it != preferredGame }
        val newOrder = listOf(preferredGame) + remaining
        GameSoundEngine.playRouletteTick(1.15f)
        _sessionState.update { it.copy(roundGames = newOrder) }
    }

    fun startSoloTraining(gameType: MiniGameType, skipHowTo: Boolean = false) {
        stageTimerJob?.cancel()
        val seed = System.currentTimeMillis()
        val alreadyPlayed = (gameRecordsMap.value[gameType.originalId]?.timesPlayed ?: 0) > 0
        val shouldSkip = skipHowTo || (_autoSkipHowTo.value && alreadyPlayed)

        _sessionState.value = ActiveSessionState(
            stage = BattleStage.HOW_TO,
            mode = SessionMode.SOLO_TRAINING,
            seed = seed,
            rival = null,
            roundGames = listOf(gameType),
            currentRoundIndex = 0,
            howToSecondsLeft = ScoringEngine.HOWTO_TIME_LIMIT_SEC,
            isPaused = false
        )
        if (shouldSkip) {
            beginActiveGameplayRound()
        } else {
            startHowToCountdown()
        }
    }

    fun startForceGradeUpExam() {
        stageTimerJob?.cancel()
        val seed = System.currentTimeMillis()
        val examGames = MiniGameType.drawDiverseBattleSet(seed)
        _sessionState.value = ActiveSessionState(
            stage = BattleStage.HOW_TO,
            mode = SessionMode.FORCE_GRADE_UP_EXAM,
            seed = seed,
            rival = null,
            roundGames = examGames,
            currentRoundIndex = 0,
            howToSecondsLeft = ScoringEngine.HOWTO_TIME_LIMIT_SEC
        )
        launchRoundWithSmartHowTo()
    }

    fun startCurrentRound(forceShowGuide: Boolean = false) {
        val st = _sessionState.value.stage
        if (st != BattleStage.MATCH_BRIEFING && st != BattleStage.ROUND_INTERVAL) return
        stageTimerJob?.cancel()
        _sessionState.update {
            it.copy(
                stage = BattleStage.HOW_TO,
                howToSecondsLeft = ScoringEngine.HOWTO_TIME_LIMIT_SEC
            )
        }
        if (forceShowGuide) {
            startHowToCountdown()
        } else {
            launchRoundWithSmartHowTo()
        }
    }

    private fun launchRoundWithSmartHowTo() {
        val activeGame = _sessionState.value.activeGameType
        val alreadyPlayed = (gameRecordsMap.value[activeGame.originalId]?.timesPlayed ?: 0) > 0
        if (_autoSkipHowTo.value && alreadyPlayed) {
            beginActiveGameplayRound()
        } else {
            startHowToCountdown()
        }
    }

    private fun startHowToCountdown() {
        stageTimerJob?.cancel()
        stageTimerJob = viewModelScope.launch {
            val totalMs = ScoringEngine.HOWTO_TIME_LIMIT_SEC * 1000L
            var elapsedMs = 0L
            var lastSampleMs = System.nanoTime() / 1_000_000L

            while (elapsedMs < totalMs) {
                delay(50L)
                val nowMs = System.nanoTime() / 1_000_000L
                if (!_sessionState.value.isPaused) {
                    val delta = (nowMs - lastSampleMs).coerceIn(0L, 250L)
                    elapsedMs = (elapsedMs + delta).coerceAtMost(totalMs)
                    val secLeft = ceil(((totalMs - elapsedMs).coerceAtLeast(0L)) / 1000.0).toInt().coerceAtLeast(1)
                    if (secLeft != _sessionState.value.howToSecondsLeft) {
                        _sessionState.update { it.copy(howToSecondsLeft = secLeft) }
                    }
                }
                lastSampleMs = nowMs
            }
            if (_sessionState.value.stage == BattleStage.HOW_TO) {
                beginActiveGameplayRound()
            }
        }
    }

    fun beginActiveGameplayRound() {
        if (_sessionState.value.stage != BattleStage.HOW_TO) return
        stageTimerJob?.cancel()
        val state = _sessionState.value
        val gameType = state.activeGameType
        val roundSeed = state.activeRoundSeed

        rivalTimelineEvents = state.rival?.let { rival ->
            BotOpponentGenerator.generateRivalScoreTimeline(
                gameType = gameType,
                rivalGrade = rival.grade,
                rivalRadar = rival.radarScores,
                seed = roundSeed + 77L
            )
        } ?: emptyList()
        lastAppliedRivalSecond = -1

        _sessionState.update {
            it.copy(
                stage = BattleStage.ACTIVE_ROUND,
                roundTimeRemainingSec = ScoringEngine.TRAINING_TIME_LIMIT_SEC.toFloat(),
                activeRoundElapsedMs = 0L,
                playerRoundScore = 0,
                rivalRoundScore = 0,
                currentCombo = 0,
                maxComboThisRound = 0,
                baseScoreAccum = 0,
                comboBonusAccum = 0,
                speedBonusAccum = 0,
                correctCount = 0,
                wrongCount = 0,
                totalReactionTimeMs = 0L,
                answerEventCounter = 0,
                lastPointPopupText = null,
                lastAnswerWasCorrect = null,
                isPaused = false,
                isReadyGoOverlayVisible = true,
                readyGoLabel = "READY",
                isTimesUpOverlayVisible = false
            )
        }

        // Snappy 3-Beat Round Pacing: 0.62s READY -> GO! burst -> 20.0s monotonic live clock -> TIME'S UP!
        stageTimerJob = viewModelScope.launch {
            GameSoundEngine.playCountdownTick(isFinalGo = false)
            delay(300L)
            _sessionState.update { it.copy(readyGoLabel = "GO!") }
            GameSoundEngine.playCountdownTick(isFinalGo = true)
            delay(320L)
            _sessionState.update { it.copy(isReadyGoOverlayVisible = false) }

            val totalDurationMs = ScoringEngine.TRAINING_TIME_LIMIT_SEC * 1000L
            var activeElapsedMs = 0L
            var lastSampleMs = System.nanoTime() / 1_000_000L
            var lastWholeSecBeeped = ScoringEngine.TRAINING_TIME_LIMIT_SEC + 1

            while (activeElapsedMs < totalDurationMs) {
                delay(50L)
                val nowMs = System.nanoTime() / 1_000_000L
                val paused = _sessionState.value.isPaused
                if (!paused) {
                    val delta = (nowMs - lastSampleMs).coerceIn(0L, 250L)
                    activeElapsedMs = (activeElapsedMs + delta).coerceAtMost(totalDurationMs)
                }
                lastSampleMs = nowMs

                val remainingMs = (totalDurationMs - activeElapsedMs).coerceAtLeast(0L)
                val remainingSec = remainingMs / 1000f
                val wholeSecLeft = ceil(remainingSec.toDouble()).toInt()
                if (!paused && wholeSecLeft < lastWholeSecBeeped) {
                    lastWholeSecBeeped = wholeSecLeft
                    if (wholeSecLeft in 1..5) {
                        GameSoundEngine.playCountdownTick(isFinalGo = false)
                    }
                }

                val elapsedWholeSec = (activeElapsedMs / 1000L).toInt()
                val rivalDelta = if (elapsedWholeSec > lastAppliedRivalSecond) {
                    val prevSec = lastAppliedRivalSecond
                    lastAppliedRivalSecond = elapsedWholeSec
                    rivalTimelineEvents
                        .filter { it.first in (prevSec + 1)..elapsedWholeSec }
                        .sumOf { it.second }
                } else 0

                _sessionState.update { s ->
                    s.copy(
                        roundTimeRemainingSec = remainingSec,
                        activeRoundElapsedMs = activeElapsedMs,
                        rivalRoundScore = if (rivalDelta != 0) {
                            (s.rivalRoundScore + rivalDelta).coerceAtLeast(0)
                        } else {
                            s.rivalRoundScore
                        }
                    )
                }
            }

            _sessionState.update { it.copy(isTimesUpOverlayVisible = true, roundTimeRemainingSec = 0f) }
            GameSoundEngine.playTimesUpChime()
            delay(680L)
            _sessionState.update { it.copy(isTimesUpOverlayVisible = false) }
            finishCurrentRound()
        }
    }

    fun recordGameAction(isCorrect: Boolean, reactionTimeMs: Long) {
        val current = _sessionState.value
        if (current.stage != BattleStage.ACTIVE_ROUND ||
            current.isPaused ||
            current.isReadyGoOverlayVisible ||
            current.isTimesUpOverlayVisible
        ) return
        val clampedReaction = reactionTimeMs.coerceIn(110L, 8000L)

        _sessionState.update { s ->
            val breakdown = ScoringEngine.calcPlayerPoint(
                factor = s.activeGameType.factor,
                isCorrect = isCorrect,
                currentScore = s.playerRoundScore,
                currentCombo = s.currentCombo,
                reactionTimeMs = clampedReaction
            )
            if (isCorrect) {
                GameSoundEngine.playComboHit(breakdown.newComboCount)
            } else {
                GameSoundEngine.playWrongBuzzer()
            }
            val newScore = (s.playerRoundScore + breakdown.totalPointDelta).coerceAtLeast(0)
            val popup = if (isCorrect) {
                buildString {
                    append("+${breakdown.totalPointDelta}")
                    if (breakdown.speedBonusPoints > 0) append("  Fast +${breakdown.speedBonusPoints}")
                    if (breakdown.comboBonusPoints > 0) append("  Streak +${breakdown.comboBonusPoints}")
                }
            } else {
                "${breakdown.totalPointDelta} Miss"
            }

            s.copy(
                playerRoundScore = newScore,
                currentCombo = breakdown.newComboCount,
                maxComboThisRound = max(s.maxComboThisRound, breakdown.newComboCount),
                baseScoreAccum = s.baseScoreAccum + max(0, breakdown.basePoints),
                comboBonusAccum = s.comboBonusAccum + breakdown.comboBonusPoints,
                speedBonusAccum = s.speedBonusAccum + breakdown.speedBonusPoints,
                correctCount = s.correctCount + if (isCorrect) 1 else 0,
                wrongCount = s.wrongCount + if (isCorrect) 0 else 1,
                totalReactionTimeMs = s.totalReactionTimeMs + clampedReaction,
                answerEventCounter = s.answerEventCounter + 1,
                lastPointPopupText = popup,
                lastAnswerWasCorrect = isCorrect
            )
        }
    }

    private fun finishCurrentRound() {
        stageTimerJob?.cancel()
        val s = _sessionState.value
        val totalAnswers = s.correctCount + s.wrongCount
        val avgReaction = if (totalAnswers > 0) s.totalReactionTimeMs / totalAnswers else 0L

        val roundTelemetry = RoundTelemetry(
            roundNumber = s.currentRoundIndex + 1,
            gameType = s.activeGameType,
            playerScore = s.playerRoundScore,
            rivalScore = s.rivalRoundScore,
            baseScoreTotal = s.baseScoreAccum,
            comboBonusTotal = s.comboBonusAccum,
            speedBonusTotal = s.speedBonusAccum,
            correctCount = s.correctCount,
            wrongCount = s.wrongCount,
            maxCombo = s.maxComboThisRound,
            avgReactionTimeMs = avgReaction
        )

        val updatedRounds = s.completedRounds + roundTelemetry

        when (s.mode) {
            SessionMode.SOLO_TRAINING -> {
                viewModelScope.launch {
                    val soloResult = repository.recordSoloTrainingResult(roundTelemetry)
                    _sessionState.update {
                        it.copy(
                            stage = BattleStage.SOLO_RESULT,
                            completedRounds = updatedRounds,
                            soloSettlement = soloResult
                        )
                    }
                }
            }
            SessionMode.FORCE_GRADE_UP_EXAM -> {
                if (s.currentRoundIndex + 1 < s.roundGames.size) {
                    _sessionState.update {
                        it.copy(
                            currentRoundIndex = s.currentRoundIndex + 1,
                            completedRounds = updatedRounds,
                            stage = BattleStage.HOW_TO,
                            howToSecondsLeft = ScoringEngine.HOWTO_TIME_LIMIT_SEC
                        )
                    }
                    launchRoundWithSmartHowTo()
                } else {
                    viewModelScope.launch {
                        val examResult = repository.evaluateForceGradeUpExam(updatedRounds)
                        if (examResult.passed) GameSoundEngine.playVictoryFanfare()
                        _sessionState.update {
                            it.copy(
                                stage = BattleStage.GRADE_EXAM_RESULT,
                                completedRounds = updatedRounds,
                                examSettlement = examResult
                            )
                        }
                    }
                }
            }
            else -> {
                if (s.currentRoundIndex + 1 < s.roundGames.size) {
                    _sessionState.update {
                        it.copy(
                            currentRoundIndex = s.currentRoundIndex + 1,
                            completedRounds = updatedRounds,
                            stage = BattleStage.ROUND_INTERVAL
                        )
                    }
                } else {
                    viewModelScope.launch {
                        val rival = s.rival ?: BotOpponentGenerator.createRivalForPlayer(0, 1000, CognitiveRadarScores())
                        val settlement = repository.recordBattleSettlement(
                            rivalName = rival.name,
                            rivalCountry = rival.country,
                            rivalGradeIndex = rival.grade.gradeIndex,
                            rounds = updatedRounds,
                            isStandardChallenge = (s.mode == SessionMode.QUICK_MATCH),
                            isDailySeedChallenge = (s.mode == SessionMode.DAILY_WORKOUT)
                        )
                        if (settlement.outcome == "WIN") {
                            GameSoundEngine.playVictoryFanfare()
                        }
                        _sessionState.update {
                            it.copy(
                                stage = BattleStage.BATTLE_RESULT,
                                completedRounds = updatedRounds,
                                battleSettlement = settlement
                            )
                        }
                    }
                }
            }
        }
    }

    fun exitSessionToHub() {
        stageTimerJob?.cancel()
        GameSoundEngine.setMusicPausedByGame(false)
        _sessionState.value = ActiveSessionState(stage = BattleStage.IDLE)
    }

    companion object {
        private const val PREFS_NAME = "mindrush_prefs"
        private const val KEY_SOUND_MUTED = "sound_muted"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
        private const val KEY_AUTO_SKIP_HOWTO = "auto_skip_howto_played"
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appCtx = context.applicationContext
            val db = MindRushDatabase.getInstance(appCtx)
            val repo = MindRushRepository(db.mindRushDao())
            val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return MindRushViewModel(repo, prefs) as T
        }
    }
}
