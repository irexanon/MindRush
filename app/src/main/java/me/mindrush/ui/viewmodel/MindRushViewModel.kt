package me.mindrush.ui.viewmodel

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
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
import me.mindrush.data.cloud.CloudUserState
import me.mindrush.data.cloud.LiveMatchmakingJoinResult
import me.mindrush.data.cloud.MindRushCloudManager
import me.mindrush.data.network.NetworkMonitor
import me.mindrush.data.local.BattleHistoryEntity
import me.mindrush.data.local.DailyActivityEntity
import me.mindrush.data.local.GameRecordEntity
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.data.local.SoloHistoryEntity
import me.mindrush.model.BotOpponentGenerator
import me.mindrush.model.BotRivalProfile
import me.mindrush.model.ChallengerPace
import me.mindrush.model.CognitiveAxis
import me.mindrush.model.CognitiveRadarScores
import me.mindrush.model.DailyQuest
import me.mindrush.model.DailyQuestEngine
import me.mindrush.model.DailyQuestKind
import me.mindrush.model.MiniGameType
import me.mindrush.model.PlatformTime
import me.mindrush.model.RoundTelemetry
import me.mindrush.model.ScoringEngine
import me.mindrush.ui.ads.AdMobManager
import me.mindrush.ui.audio.GameSoundEngine
import kotlin.math.ceil
import kotlin.math.max

enum class AppThemeMode(val storageKey: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromStorageKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}

enum class SessionMode {
    QUICK_MATCH,
    LIVE_MATCH,
    CUSTOM_MIX,
    DAILY_WORKOUT,
    SOLO_TRAINING,
    FORCE_GRADE_UP_EXAM
}

enum class BattleStage {
    IDLE,
    LIVE_MATCHMAKING,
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
    val seed: Long = PlatformTime.currentTimeMillis(),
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
    val isTimesUpOverlayVisible: Boolean = false,
    // Live Matchmaking state
    val matchmakingSecondsLeft: Int = 8,
    val matchmakingStatusText: String = "Finding an opponent...",
    val liveMatchId: String? = null,
    val isLiveMatchHost: Boolean = true,
    val isLiveRealOpponent: Boolean = false,
    // Daily quests newly completed in this session
    val completedQuestsThisSession: List<DailyQuest> = emptyList()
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
    private val cloudManager: MindRushCloudManager? = null,
    private val prefs: SharedPreferences? = null,
    private val networkMonitor: NetworkMonitor? = null
) : ViewModel() {

    private val _isProfileLoaded = MutableStateFlow(false)
    val isProfileLoaded: StateFlow<Boolean> = _isProfileLoaded.asStateFlow()

    val isOnlineState: StateFlow<Boolean> =
        networkMonitor?.isOnline ?: MutableStateFlow(true).asStateFlow()

    val cloudUserState: StateFlow<CloudUserState> =
        cloudManager?.cloudUserState ?: MutableStateFlow(CloudUserState()).asStateFlow()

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

    val unlockedGameIdsState: StateFlow<Set<Int>> = gameRecordsMap
        .map { map ->
            val rewardUnlocked = map.values.filter { it.isUnlocked }.map { it.gameId }.toSet()
            MiniGameType.DEFAULT_UNLOCKED_IDS + rewardUnlocked
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MiniGameType.DEFAULT_UNLOCKED_IDS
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

    val dailyStreakDaysState: StateFlow<Int> = dailyActivityState
        .map { activities ->
            val (todayEpoch, _) = MindRushRepository.currentLocalDayEpochAndWeekday()
            val activeDays = activities.filter { it.sessionsPlayed > 0 }.map { it.dayEpoch }.toSet()
            DailyQuestEngine.computeDailyStreakDays(activeDays, todayEpoch)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    private val _dailyQuests = MutableStateFlow(loadDailyQuestsForToday())
    val dailyQuestsState: StateFlow<List<DailyQuest>> = _dailyQuests.asStateFlow()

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

    private val _themeMode = MutableStateFlow(
        AppThemeMode.fromStorageKey(prefs?.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.storageKey))
    )
    val themeModeState: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _customAvatarPath = MutableStateFlow(
        prefs?.getString(KEY_CUSTOM_AVATAR_PATH, null)?.takeIf { it.isNotBlank() }
    )
    val customAvatarPathState: StateFlow<String?> = _customAvatarPath.asStateFlow()

    private val _roundTimeRemainingSec = MutableStateFlow(ScoringEngine.TRAINING_TIME_LIMIT_SEC.toFloat())
    val roundTimeRemainingSecState: StateFlow<Float> = _roundTimeRemainingSec.asStateFlow()

    private val _activeRoundElapsedMs = MutableStateFlow(0L)
    val activeRoundElapsedMsState: StateFlow<Long> = _activeRoundElapsedMs.asStateFlow()

    private val _howToProgressFraction = MutableStateFlow(1f)
    val howToProgressFractionState: StateFlow<Float> = _howToProgressFraction.asStateFlow()

    private val _roundIntervalProgress = MutableStateFlow(1f)
    val roundIntervalProgressState: StateFlow<Float> = _roundIntervalProgress.asStateFlow()

    private var stageTimerJob: Job? = null
    private var liveRoomListenerJob: Job? = null
    private var liveScoreFlushJob: Job? = null
    private var lastLiveScoreWriteMs: Long = 0L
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
            if (isOnlineState.value) {
                cloudManager?.syncWithCloud(repository)
            }
        }
        viewModelScope.launch {
            var wasOnline = isOnlineState.value
            isOnlineState.collect { online ->
                if (online && !wasOnline && cloudUserState.value.isSignedIn) {
                    cloudManager?.syncWithCloud(repository)
                }
                wasOnline = online
            }
        }
    }

    override fun onCleared() {
        networkMonitor?.unregister()
        cloudManager?.unregister()
        super.onCleared()
    }

    fun isGameUnlocked(gameType: MiniGameType): Boolean {
        return gameType.isDefaultUnlocked || (gameType.originalId in unlockedGameIdsState.value)
    }

    fun showBannerMessage(message: String) {
        _statusBannerMessage.value = message
    }

    fun unlockGameViaRewardedAd(gameType: MiniGameType) {
        viewModelScope.launch {
            repository.unlockGameLocally(gameType.originalId)
            GameSoundEngine.playVictoryFanfare()
            _statusBannerMessage.value = "${gameType.title} unlocked!"
        }
    }

    fun signInWithGoogle(
        activityContext: Context,
        completeOnboardingOnSuccess: Boolean = false,
        onComplete: ((Boolean) -> Unit)? = null
    ) {
        val onlineNow = networkMonitor?.refreshNow() ?: isOnlineState.value
        if (!onlineNow) {
            _statusBannerMessage.value = "You're offline. Connect to the internet to sign in."
            onComplete?.invoke(false)
            return
        }
        val manager = cloudManager ?: run {
            _statusBannerMessage.value = "Unable to sign in right now"
            onComplete?.invoke(false)
            return
        }
        viewModelScope.launch {
            val res = manager.signInWithGoogleInteractive(activityContext, repository)
            res.onSuccess { state ->
                if (completeOnboardingOnSuccess) {
                    val current = repository.ensureInitialized()
                    val resolvedName = when {
                        current.name.isNotBlank() && current.name != "Challenger" -> current.name
                        !state.displayName.isNullOrBlank() -> state.displayName.trim().take(18)
                        else -> "Player"
                    }
                    repository.completeOnboarding(
                        playerName = resolvedName,
                        avatarColorIndex = current.avatarColorIndex,
                        colorblindMode = current.colorblindMode
                    )
                    manager.pushLocalProfileToCloud(repository)
                }
                _statusBannerMessage.value = "Welcome, ${state.displayName ?: "Player"}!"
                onComplete?.invoke(true)
            }.onFailure { err ->
                val msg = err.message ?: "Sign-in cancelled"
                if (!msg.contains("cancel", ignoreCase = true)) {
                    _statusBannerMessage.value = msg
                }
                onComplete?.invoke(false)
            }
        }
    }

    fun signOutGoogle(activityContext: Context) {
        viewModelScope.launch {
            cloudManager?.signOut(activityContext)
            _statusBannerMessage.value = "Signed out"
        }
    }

    fun deleteAccount(
        activityContext: Context,
        onComplete: ((Boolean) -> Unit)? = null
    ) {
        val onlineNow = networkMonitor?.refreshNow() ?: isOnlineState.value
        if (!onlineNow) {
            _statusBannerMessage.value = "Connect to the internet to delete your cloud account."
            onComplete?.invoke(false)
            return
        }
        val manager = cloudManager ?: run {
            _statusBannerMessage.value = "Unable to delete account right now."
            onComplete?.invoke(false)
            return
        }
        viewModelScope.launch {
            val res = manager.deleteAccount(activityContext, repository)
            res.onSuccess {
                _statusBannerMessage.value = "Account and cloud data permanently deleted."
                onComplete?.invoke(true)
            }.onFailure { err ->
                _statusBannerMessage.value = err.message ?: "Could not delete account right now."
                onComplete?.invoke(false)
            }
        }
    }

    fun showStatusMessage(message: String) {
        _statusBannerMessage.value = message
    }

    fun completeOnboarding(playerName: String, avatarColorIndex: Int, colorblindMode: Boolean) {
        viewModelScope.launch {
            repository.completeOnboarding(playerName, avatarColorIndex, colorblindMode)
            cloudManager?.pushLocalProfileToCloud(repository)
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

    fun setThemeMode(mode: AppThemeMode) {
        if (_themeMode.value == mode) return
        _themeMode.value = mode
        prefs?.edit()?.putString(KEY_THEME_MODE, mode.storageKey)?.apply()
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
            cloudManager?.pushLocalProfileToCloud(repository)
            _statusBannerMessage.value = "Profile saved!"
        }
    }

    fun updateCustomAvatar(photoPath: String) {
        _customAvatarPath.value = photoPath
        prefs?.edit()?.putString(KEY_CUSTOM_AVATAR_PATH, photoPath)?.apply()
        _statusBannerMessage.value = "Profile photo updated!"
    }

    fun clearCustomAvatar() {
        _customAvatarPath.value = null
        prefs?.edit()?.remove(KEY_CUSTOM_AVATAR_PATH)?.apply()
        _statusBannerMessage.value = "Profile photo removed."
    }

    fun resetLocalProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _statusBannerMessage.value = "All scores and history cleared."
        }
    }

    /**
     * Starts an 8-second real-time Live Multiplayer Matchmaking search in Firestore.
     * If a real online player joins within 8 seconds, locks in a synchronized live PvP match;
     * otherwise seamlessly transitions to an adaptive rival so matchmaking never dead-ends.
     */
    fun startLiveMatchSession(featuredFirstGame: MiniGameType? = null) {
        val onlineNow = networkMonitor?.refreshNow() ?: isOnlineState.value
        if (!onlineNow) {
            _statusBannerMessage.value = "You're offline. Connect to the internet for Live Matches."
            return
        }
        if (!cloudUserState.value.isSignedIn) {
            _statusBannerMessage.value = "Sign in with Google to play Live Matches"
            return
        }
        if (isStartingBattleSession) return
        isStartingBattleSession = true
        stageTimerJob?.cancel()
        liveRoomListenerJob?.cancel()

        viewModelScope.launch {
            try {
                val profile = repository.ensureInitialized()
                val unlockedIds = repository.getUnlockedGameIds()
                val seed = PlatformTime.currentTimeMillis()
                val initialGames = MiniGameType.drawBattleSet(
                    seed = seed,
                    featuredFirstGame = featuredFirstGame,
                    unlockedIds = unlockedIds
                )
                val playerRadar = CognitiveRadarScores(
                    speed = profile.speedScore,
                    judgment = profile.judgmentScore,
                    calculation = profile.calculationScore,
                    accuracy = profile.accuracyScore,
                    observation = profile.observationScore,
                    memory = profile.memoryScore
                )
                val fallbackBot = BotOpponentGenerator.createRivalForPlayer(
                    playerGradeIndex = profile.gradeIndex,
                    playerRating = profile.rating,
                    playerRadar = playerRadar,
                    seed = seed,
                    pace = ChallengerPace.BALANCED
                )

                _sessionState.value = ActiveSessionState(
                    stage = BattleStage.LIVE_MATCHMAKING,
                    mode = SessionMode.LIVE_MATCH,
                    seed = seed,
                    rival = null,
                    featuredFirstGame = featuredFirstGame,
                    roundGames = initialGames,
                    currentRoundIndex = 0,
                    matchmakingSecondsLeft = 8,
                    matchmakingStatusText = "Finding an opponent..."
                )
            } finally {
                isStartingBattleSession = false
            }

            runLiveMatchmakingLoop(featuredFirstGame)
        }
    }

    private fun runLiveMatchmakingLoop(featuredFirstGame: MiniGameType?) {
        stageTimerJob?.cancel()
        liveRoomListenerJob?.cancel()

        stageTimerJob = viewModelScope.launch {
            val profile = repository.ensureInitialized()
            val unlockedIds = repository.getUnlockedGameIds()
            val seed = _sessionState.value.seed
            val drawnGames = _sessionState.value.roundGames
            val playerRadar = CognitiveRadarScores(
                speed = profile.speedScore,
                judgment = profile.judgmentScore,
                calculation = profile.calculationScore,
                accuracy = profile.accuracyScore,
                observation = profile.observationScore,
                memory = profile.memoryScore
            )
            val fallbackBot = BotOpponentGenerator.createRivalForPlayer(
                playerGradeIndex = profile.gradeIndex,
                playerRating = profile.rating,
                playerRadar = playerRadar,
                seed = seed,
                pace = ChallengerPace.BALANCED
            )

            var waitingRoomId: String? = null
            val matchedLive = MutableStateFlow(false)

            if (cloudManager != null && cloudUserState.value.isSignedIn) {
                when (val joinResult = cloudManager.joinOrCreateLiveMatchRoom(profile, drawnGames)) {
                    is LiveMatchmakingJoinResult.JoinedExistingRoom -> {
                        val room = joinResult.room
                        val roomGames = room.gameIds.map { MiniGameType.fromOriginalId(it) }
                        val liveRival = room.toRivalProfile(forHost = false)
                        matchedLive.value = true
                        startObservingLiveMatchRoom(room.matchId, isHost = false)
                        _sessionState.update {
                            it.copy(
                                rival = liveRival,
                                roundGames = roomGames,
                                liveMatchId = room.matchId,
                                isLiveMatchHost = false,
                                isLiveRealOpponent = true,
                                matchmakingStatusText = "Opponent found: ${liveRival.name}!"
                            )
                        }
                        GameSoundEngine.playMatchFoundChime()
                        delay(900L)
                        _sessionState.update { it.copy(stage = BattleStage.MATCH_BRIEFING) }
                        return@launch
                    }
                    is LiveMatchmakingJoinResult.CreatedWaitingRoom -> {
                        waitingRoomId = joinResult.matchId
                        _sessionState.update {
                            it.copy(
                                liveMatchId = joinResult.matchId,
                                isLiveMatchHost = true
                            )
                        }
                        liveRoomListenerJob = viewModelScope.launch {
                            cloudManager.observeLiveMatchRoom(joinResult.matchId).collect { room ->
                                if (room != null && room.status == "active" && room.guestUid.isNotEmpty() && matchedLive.compareAndSet(false, true)) {
                                    val liveRival = room.toRivalProfile(forHost = true)
                                    _sessionState.update {
                                        it.copy(
                                            rival = liveRival,
                                            isLiveRealOpponent = true,
                                            matchmakingStatusText = "Opponent found: ${liveRival.name}!"
                                        )
                                    }
                                    GameSoundEngine.playMatchFoundChime()
                                }
                            }
                        }
                    }
                    LiveMatchmakingJoinResult.CloudUnavailable -> Unit
                }
            }

            // 8-second real-time countdown loop
            for (secLeft in 8 downTo 1) {
                if (_sessionState.value.stage != BattleStage.LIVE_MATCHMAKING) return@launch
                if (matchedLive.value || _sessionState.value.isLiveRealOpponent) {
                    delay(750L)
                    if (waitingRoomId != null) {
                        startObservingLiveMatchRoom(waitingRoomId, isHost = true)
                    }
                    _sessionState.update { it.copy(stage = BattleStage.MATCH_BRIEFING) }
                    return@launch
                }
                val statusMsg = when {
                    secLeft >= 6 -> "Finding an opponent..."
                    secLeft >= 3 -> "Matching skill level..."
                    else -> "Almost ready..."
                }
                _sessionState.update {
                    it.copy(
                        matchmakingSecondsLeft = secLeft,
                        matchmakingStatusText = statusMsg
                    )
                }
                GameSoundEngine.playRouletteTick(0.95f + (8 - secLeft) * 0.03f)
                delay(1000L)
            }

            if (_sessionState.value.stage != BattleStage.LIVE_MATCHMAKING) return@launch

            if (matchedLive.value || _sessionState.value.isLiveRealOpponent) {
                if (waitingRoomId != null) {
                    startObservingLiveMatchRoom(waitingRoomId, isHost = true)
                }
                _sessionState.update { it.copy(stage = BattleStage.MATCH_BRIEFING) }
                return@launch
            }

            // 8 seconds elapsed with no human join -> clean up waiting room and fall back to adaptive rival
            liveRoomListenerJob?.cancel()
            if (waitingRoomId != null) {
                viewModelScope.launch {
                    cloudManager?.cancelWaitingLiveMatch(waitingRoomId)
                }
            }

            val finalGames = MiniGameType.drawBattleSet(
                seed = seed,
                featuredFirstGame = featuredFirstGame,
                unlockedIds = unlockedIds
            )
            GameSoundEngine.playMatchFoundChime()
            _sessionState.update {
                it.copy(
                    stage = BattleStage.MATCH_BRIEFING,
                    rival = fallbackBot,
                    roundGames = finalGames,
                    matchmakingSecondsLeft = 0,
                    liveMatchId = null,
                    isLiveRealOpponent = false
                )
            }
        }
    }

    /**
     * Lets impatient players jump into an adaptive rival match immediately after 3s of live searching.
     */
    fun startLiveFallbackImmediately() {
        val current = _sessionState.value
        if (current.stage != BattleStage.LIVE_MATCHMAKING || current.isLiveRealOpponent) return
        stageTimerJob?.cancel()
        liveRoomListenerJob?.cancel()
        val roomId = current.liveMatchId
        if (roomId != null && current.isLiveMatchHost) {
            viewModelScope.launch {
                cloudManager?.cancelWaitingLiveMatch(roomId)
            }
        }
        viewModelScope.launch {
            val profile = repository.ensureInitialized()
            val unlockedIds = repository.getUnlockedGameIds()
            val playerRadar = CognitiveRadarScores(
                speed = profile.speedScore,
                judgment = profile.judgmentScore,
                calculation = profile.calculationScore,
                accuracy = profile.accuracyScore,
                observation = profile.observationScore,
                memory = profile.memoryScore
            )
            val fallbackBot = BotOpponentGenerator.createRivalForPlayer(
                playerGradeIndex = profile.gradeIndex,
                playerRating = profile.rating,
                playerRadar = playerRadar,
                seed = current.seed,
                pace = ChallengerPace.BALANCED
            )
            val finalGames = MiniGameType.drawBattleSet(
                seed = current.seed,
                featuredFirstGame = current.featuredFirstGame,
                unlockedIds = unlockedIds
            )
            GameSoundEngine.playMatchFoundChime()
            _sessionState.update {
                it.copy(
                    stage = BattleStage.MATCH_BRIEFING,
                    rival = fallbackBot,
                    roundGames = finalGames,
                    matchmakingSecondsLeft = 0,
                    liveMatchId = null,
                    isLiveRealOpponent = false
                )
            }
        }
    }

    fun pickNextFunSoloGame(currentGame: MiniGameType): MiniGameType {
        val unlocked = MiniGameType.availablePool(unlockedGameIdsState.value)
        val records = gameRecordsMap.value
        val differentAxis = unlocked.filter {
            it != currentGame && it.primaryAxis != currentGame.primaryAxis
        }
        val pool = if (differentAxis.isNotEmpty()) differentAxis else unlocked.filter { it != currentGame }
        if (pool.isEmpty()) return currentGame
        val sortedByLeastPlayed = pool.sortedBy { records[it.originalId]?.timesPlayed ?: 0 }
        val topCandidates = sortedByLeastPlayed.take(4)
        val pickIdx = ((PlatformTime.currentTimeMillis() / 13L) % topCandidates.size).toInt().coerceIn(0, topCandidates.lastIndex)
        return topCandidates[pickIdx]
    }

    private fun startObservingLiveMatchRoom(matchId: String, isHost: Boolean) {
        liveRoomListenerJob?.cancel()
        val manager = cloudManager ?: return
        liveRoomListenerJob = viewModelScope.launch {
            manager.observeLiveMatchRoom(matchId).collect { room ->
                if (room == null) return@collect
                val remoteLiveScore = if (isHost) room.guestCurrentScore else room.hostCurrentScore
                val remoteRoundScores = if (isHost) room.guestRoundScores else room.hostRoundScores
                _sessionState.update { s ->
                    if (!s.isLiveRealOpponent || s.liveMatchId != matchId) return@update s
                    val currentRoundRemote = remoteRoundScores.getOrElse(s.currentRoundIndex) { remoteLiveScore }
                    val effectiveRemoteScore = max(remoteLiveScore, currentRoundRemote)
                    if (s.stage == BattleStage.ACTIVE_ROUND) {
                        s.copy(rivalRoundScore = effectiveRemoteScore)
                    } else {
                        s
                    }
                }
            }
        }
    }

    fun startBattleSession(
        mode: SessionMode,
        focusAxis: CognitiveAxis? = null,
        pace: ChallengerPace = ChallengerPace.BALANCED,
        featuredFirstGame: MiniGameType? = null
    ) {
        if (mode == SessionMode.LIVE_MATCH) {
            startLiveMatchSession(featuredFirstGame)
            return
        }
        if (isStartingBattleSession) return
        isStartingBattleSession = true
        viewModelScope.launch {
            try {
                val profile = repository.ensureInitialized()
                val unlockedIds = repository.getUnlockedGameIds()

                // Local calendar day seed so Daily Workout stays synchronized with local midnight
                val seed = if (mode == SessionMode.DAILY_WORKOUT) {
                    MindRushRepository.currentLocalDayEpochAndWeekday().first * 987654321L
                } else {
                    PlatformTime.currentTimeMillis()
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
                    featuredFirstGame = featuredFirstGame,
                    unlockedIds = unlockedIds
                )

                stageTimerJob?.cancel()
                liveRoomListenerJob?.cancel()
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
        if (current.isLiveRealOpponent) return // Keep synchronized game order in live PvP rooms
        if (current.roundGames.firstOrNull() == preferredGame) return
        val remaining = current.roundGames.filter { it != preferredGame }
        val newOrder = listOf(preferredGame) + remaining
        GameSoundEngine.playRouletteTick(1.15f)
        _sessionState.update { it.copy(roundGames = newOrder) }
    }

    fun startSoloTraining(gameType: MiniGameType, skipHowTo: Boolean = false) {
        if (isStartingBattleSession) return
        isStartingBattleSession = true
        try {
            stageTimerJob?.cancel()
            liveRoomListenerJob?.cancel()
            liveScoreFlushJob?.cancel()
            val seed = PlatformTime.currentTimeMillis()
            val alreadyPlayed = (gameRecordsMap.value[gameType.originalId]?.timesPlayed ?: 0) > 0
            val shouldSkip = skipHowTo || (_autoSkipHowTo.value && alreadyPlayed)

            _howToProgressFraction.value = 1f
            _roundTimeRemainingSec.value = ScoringEngine.TRAINING_TIME_LIMIT_SEC.toFloat()
            _activeRoundElapsedMs.value = 0L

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
        } finally {
            isStartingBattleSession = false
        }
    }

    fun restartCurrentRound() {
        val current = _sessionState.value
        if (current.isLiveRealOpponent) return
        stageTimerJob?.cancel()
        liveScoreFlushJob?.cancel()
        GameSoundEngine.setMusicPausedByGame(false)
        _howToProgressFraction.value = 1f
        _roundTimeRemainingSec.value = ScoringEngine.TRAINING_TIME_LIMIT_SEC.toFloat()
        _activeRoundElapsedMs.value = 0L
        _sessionState.update {
            it.copy(
                stage = BattleStage.HOW_TO,
                seed = PlatformTime.currentTimeMillis(),
                isPaused = false,
                isReadyGoOverlayVisible = false,
                isTimesUpOverlayVisible = false
            )
        }
        beginActiveGameplayRound()
    }

    fun startForceGradeUpExam() {
        if (isStartingBattleSession) return
        isStartingBattleSession = true
        stageTimerJob?.cancel()
        liveRoomListenerJob?.cancel()
        liveScoreFlushJob?.cancel()
        viewModelScope.launch {
            try {
                val unlockedIds = repository.getUnlockedGameIds()
                val seed = PlatformTime.currentTimeMillis()
                val examGames = MiniGameType.drawDiverseBattleSet(seed, unlockedIds)
                _howToProgressFraction.value = 1f
                _roundTimeRemainingSec.value = ScoringEngine.TRAINING_TIME_LIMIT_SEC.toFloat()
                _activeRoundElapsedMs.value = 0L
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
            } finally {
                isStartingBattleSession = false
            }
        }
    }

    fun startCurrentRound(forceShowGuide: Boolean = false) {
        val st = _sessionState.value.stage
        if (st != BattleStage.MATCH_BRIEFING && st != BattleStage.ROUND_INTERVAL) return
        stageTimerJob?.cancel()
        _howToProgressFraction.value = 1f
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
        _howToProgressFraction.value = 1f
        stageTimerJob = viewModelScope.launch {
            val totalMs = ScoringEngine.HOWTO_TIME_LIMIT_SEC * 1000L
            var elapsedMs = 0L
            var lastSampleMs = PlatformTime.nanoTime() / 1_000_000L

            while (elapsedMs < totalMs) {
                delay(50L)
                val nowMs = PlatformTime.nanoTime() / 1_000_000L
                if (!_sessionState.value.isPaused) {
                    val delta = (nowMs - lastSampleMs).coerceIn(0L, 250L)
                    elapsedMs = (elapsedMs + delta).coerceAtMost(totalMs)
                    val remainingFraction = ((totalMs - elapsedMs).coerceAtLeast(0L).toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
                    _howToProgressFraction.value = remainingFraction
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
        liveScoreFlushJob?.cancel()
        lastLiveScoreWriteMs = 0L
        val state = _sessionState.value
        val gameType = state.activeGameType
        val roundSeed = state.activeRoundSeed

        rivalTimelineEvents = if (state.isLiveRealOpponent) {
            emptyList()
        } else {
            state.rival?.let { rival ->
                BotOpponentGenerator.generateRivalScoreTimeline(
                    gameType = gameType,
                    rivalGrade = rival.grade,
                    rivalRadar = rival.radarScores,
                    seed = roundSeed + 77L
                )
            } ?: emptyList()
        }
        lastAppliedRivalSecond = -1

        _roundTimeRemainingSec.value = ScoringEngine.TRAINING_TIME_LIMIT_SEC.toFloat()
        _activeRoundElapsedMs.value = 0L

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
            var lastSampleMs = PlatformTime.nanoTime() / 1_000_000L
            var lastWholeSecBeeped = ScoringEngine.TRAINING_TIME_LIMIT_SEC + 1

            while (activeElapsedMs < totalDurationMs) {
                delay(50L)
                val nowMs = PlatformTime.nanoTime() / 1_000_000L
                val paused = _sessionState.value.isPaused
                if (!paused) {
                    val delta = (nowMs - lastSampleMs).coerceIn(0L, 250L)
                    activeElapsedMs = (activeElapsedMs + delta).coerceAtMost(totalDurationMs)
                }
                lastSampleMs = nowMs

                val remainingMs = (totalDurationMs - activeElapsedMs).coerceAtLeast(0L)
                val remainingSec = remainingMs / 1000f
                _roundTimeRemainingSec.value = remainingSec
                _activeRoundElapsedMs.value = activeElapsedMs

                val wholeSecLeft = ceil(remainingSec.toDouble()).toInt()
                val shouldUpdateWholeSecond = !paused && wholeSecLeft < lastWholeSecBeeped
                if (shouldUpdateWholeSecond) {
                    lastWholeSecBeeped = wholeSecLeft
                    if (wholeSecLeft in 1..5) {
                        GameSoundEngine.playCountdownTick(isFinalGo = false)
                    }
                }

                val elapsedWholeSec = (activeElapsedMs / 1000L).toInt()
                val rivalDelta = if (!_sessionState.value.isLiveRealOpponent && elapsedWholeSec > lastAppliedRivalSecond) {
                    val prevSec = lastAppliedRivalSecond
                    lastAppliedRivalSecond = elapsedWholeSec
                    rivalTimelineEvents
                        .filter { it.first in (prevSec + 1)..elapsedWholeSec }
                        .sumOf { it.second }
                } else 0

                if (rivalDelta != 0 || shouldUpdateWholeSecond) {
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
            }

            _roundTimeRemainingSec.value = 0f
            _activeRoundElapsedMs.value = totalDurationMs
            _sessionState.update { it.copy(isTimesUpOverlayVisible = true, roundTimeRemainingSec = 0f, activeRoundElapsedMs = totalDurationMs) }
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

        var syncedScoreToPush: Int? = null

        val playerGradeIndex = profileState.value.gradeIndex
        _sessionState.update { s ->
            val isWarmUp = (s.correctCount + s.wrongCount) < 2
            val breakdown = ScoringEngine.calcPlayerPoint(
                factor = s.activeGameType.factor,
                isCorrect = isCorrect,
                currentScore = s.playerRoundScore,
                currentCombo = s.currentCombo,
                reactionTimeMs = clampedReaction,
                playerGradeIndex = playerGradeIndex,
                isWarmUpQuestion = isWarmUp
            )
            if (isCorrect) {
                GameSoundEngine.playComboHit(breakdown.newComboCount)
            } else {
                GameSoundEngine.playWrongBuzzer()
            }
            val newScore = (s.playerRoundScore + breakdown.totalPointDelta).coerceAtLeast(0)
            syncedScoreToPush = newScore
            val popup = if (isCorrect) {
                val hypePrefix = when {
                    breakdown.newComboCount >= 10 -> "★ GENIUS! "
                    breakdown.newComboCount >= 8 -> "⚡ UNSTOPPABLE! "
                    breakdown.newComboCount >= 5 -> "🔥 ON FIRE! "
                    breakdown.newComboCount == 3 -> "NICE! "
                    else -> ""
                }
                buildString {
                    append(hypePrefix)
                    append("+${breakdown.totalPointDelta}")
                    if (breakdown.speedBonusPoints > 0 && breakdown.newComboCount < 5) {
                        append("  Fast +${breakdown.speedBonusPoints}")
                    }
                    if (breakdown.comboBonusPoints > 0 && breakdown.newComboCount < 5) {
                        append("  Streak +${breakdown.comboBonusPoints}")
                    }
                }
            } else {
                if (breakdown.totalPointDelta == 0) "Oops! Keep going" else "${breakdown.totalPointDelta} Miss"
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

        val latest = _sessionState.value
        if (latest.isLiveRealOpponent && latest.liveMatchId != null && syncedScoreToPush != null) {
            val nowMs = PlatformTime.currentTimeMillis()
            val elapsedSinceLastPush = nowMs - lastLiveScoreWriteMs
            val completedScores = latest.completedRounds.map { it.playerScore }
            val matchId = latest.liveMatchId
            val isHost = latest.isLiveMatchHost
            val roundIndex = latest.currentRoundIndex
            val scoreToSend = syncedScoreToPush!!

            liveScoreFlushJob?.cancel()
            if (elapsedSinceLastPush >= 650L) {
                lastLiveScoreWriteMs = nowMs
                viewModelScope.launch {
                    cloudManager?.updateLiveRoundScore(
                        matchId = matchId,
                        isHost = isHost,
                        roundIndex = roundIndex,
                        currentScore = scoreToSend,
                        completedRoundScores = completedScores,
                        isMatchComplete = false
                    )
                }
            } else {
                val waitMs = (650L - elapsedSinceLastPush).coerceIn(100L, 650L)
                liveScoreFlushJob = viewModelScope.launch {
                    delay(waitMs)
                    lastLiveScoreWriteMs = PlatformTime.currentTimeMillis()
                    val cur = _sessionState.value
                    if (cur.isLiveRealOpponent && cur.liveMatchId == matchId) {
                        cloudManager?.updateLiveRoundScore(
                            matchId = matchId,
                            isHost = isHost,
                            roundIndex = cur.currentRoundIndex,
                            currentScore = cur.playerRoundScore,
                            completedRoundScores = cur.completedRounds.map { it.playerScore },
                            isMatchComplete = false
                        )
                    }
                }
            }
        }
    }

    private fun finishCurrentRound() {
        stageTimerJob?.cancel()
        liveScoreFlushJob?.cancel()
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

        if (s.isLiveRealOpponent && s.liveMatchId != null) {
            val isFinalRound = s.currentRoundIndex + 1 >= s.roundGames.size
            viewModelScope.launch {
                cloudManager?.updateLiveRoundScore(
                    matchId = s.liveMatchId,
                    isHost = s.isLiveMatchHost,
                    roundIndex = s.currentRoundIndex,
                    currentScore = s.playerRoundScore,
                    completedRoundScores = updatedRounds.map { it.playerScore },
                    isMatchComplete = isFinalRound
                )
            }
        }

        when (s.mode) {
            SessionMode.SOLO_TRAINING -> {
                viewModelScope.launch {
                    val soloResult = repository.recordSoloTrainingResult(roundTelemetry)
                    val newlyDoneQuests = updateDailyQuestsForRounds(listOf(roundTelemetry))
                    AdMobManager.recordSessionCompleted()
                    if (soloResult.promotedGrade || soloResult.isNewRecord) {
                        GameSoundEngine.playVictoryFanfare()
                    }
                    cloudManager?.pushLocalProfileToCloud(repository)
                    _sessionState.update {
                        it.copy(
                            stage = BattleStage.SOLO_RESULT,
                            completedRounds = updatedRounds,
                            soloSettlement = soloResult,
                            completedQuestsThisSession = newlyDoneQuests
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
                        val newlyDoneQuests = updateDailyQuestsForRounds(updatedRounds)
                        AdMobManager.recordSessionCompleted()
                        cloudManager?.pushLocalProfileToCloud(repository)
                        if (examResult.passed) GameSoundEngine.playVictoryFanfare()
                        _sessionState.update {
                            it.copy(
                                stage = BattleStage.GRADE_EXAM_RESULT,
                                completedRounds = updatedRounds,
                                examSettlement = examResult,
                                completedQuestsThisSession = newlyDoneQuests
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
                    startRoundIntervalAutoAdvance()
                } else {
                    liveRoomListenerJob?.cancel()
                    viewModelScope.launch {
                        val rival = s.rival ?: BotOpponentGenerator.createRivalForPlayer(0, 1000, CognitiveRadarScores())
                        val isLive = (s.mode == SessionMode.LIVE_MATCH)
                        val settlement = repository.recordBattleSettlement(
                            rivalName = rival.name,
                            rivalCountry = if (s.isLiveRealOpponent) "LIVE" else rival.country,
                            rivalGradeIndex = rival.grade.gradeIndex,
                            rounds = updatedRounds,
                            isStandardChallenge = (s.mode == SessionMode.QUICK_MATCH || isLive),
                            isDailySeedChallenge = (s.mode == SessionMode.DAILY_WORKOUT),
                            isLiveMatch = isLive
                        )
                        val newlyDoneQuests = updateDailyQuestsForRounds(updatedRounds)
                        AdMobManager.recordSessionCompleted()
                        if (settlement.outcome == "WIN" || settlement.promotedGrade) {
                            GameSoundEngine.playVictoryFanfare()
                        }
                        settlement.historyEntry?.let { entry ->
                            cloudManager?.pushBattleHistoryToCloud(entry)
                        }
                        cloudManager?.pushLocalProfileToCloud(repository)
                        _sessionState.update {
                            it.copy(
                                stage = BattleStage.BATTLE_RESULT,
                                completedRounds = updatedRounds,
                                battleSettlement = settlement,
                                completedQuestsThisSession = newlyDoneQuests
                            )
                        }
                    }
                }
            }
        }
    }

    private fun startRoundIntervalAutoAdvance() {
        stageTimerJob?.cancel()
        _roundIntervalProgress.value = 1f
        stageTimerJob = viewModelScope.launch {
            val totalMs = 2600L
            var elapsedMs = 0L
            var lastSampleMs = PlatformTime.nanoTime() / 1_000_000L
            while (elapsedMs < totalMs) {
                delay(50L)
                if (_sessionState.value.stage != BattleStage.ROUND_INTERVAL) return@launch
                val nowMs = PlatformTime.nanoTime() / 1_000_000L
                val delta = (nowMs - lastSampleMs).coerceIn(0L, 250L)
                elapsedMs = (elapsedMs + delta).coerceAtMost(totalMs)
                lastSampleMs = nowMs
                _roundIntervalProgress.value = ((totalMs - elapsedMs).toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
            }
            if (_sessionState.value.stage == BattleStage.ROUND_INTERVAL) {
                startCurrentRound()
            }
        }
    }

    private fun loadDailyQuestsForToday(): List<DailyQuest> {
        val (todayEpoch, _) = MindRushRepository.currentLocalDayEpochAndWeekday()
        val base = DailyQuestEngine.createQuestsForDay(todayEpoch)
        val savedDay = prefs?.getLong(KEY_DAILY_QUEST_DAY, -1L) ?: -1L
        if (savedDay != todayEpoch) {
            return base
        }
        return base.map { q ->
            val savedProgress = prefs?.getInt("${KEY_DAILY_QUEST_PROGRESS_PREFIX}${q.id}", 0) ?: 0
            val savedClaimed = prefs?.getBoolean("${KEY_DAILY_QUEST_CLAIMED_PREFIX}${q.id}", false) ?: false
            q.copy(
                progress = savedProgress.coerceIn(0, q.target),
                isClaimed = savedClaimed
            )
        }
    }

    private fun saveDailyQuestsForDay(dayEpoch: Long, quests: List<DailyQuest>) {
        val editor = prefs?.edit() ?: return
        editor.putLong(KEY_DAILY_QUEST_DAY, dayEpoch)
        for (q in quests) {
            editor.putInt("${KEY_DAILY_QUEST_PROGRESS_PREFIX}${q.id}", q.progress)
            editor.putBoolean("${KEY_DAILY_QUEST_CLAIMED_PREFIX}${q.id}", q.isClaimed)
        }
        editor.apply()
    }

    private suspend fun updateDailyQuestsForRounds(rounds: List<RoundTelemetry>): List<DailyQuest> {
        val (todayEpoch, _) = MindRushRepository.currentLocalDayEpochAndWeekday()
        val currentQuests = loadDailyQuestsForToday()
        val maxCombo = rounds.maxOfOrNull { it.maxCombo } ?: 0
        val newlyCompleted = mutableListOf<DailyQuest>()

        val updated = currentQuests.map { q ->
            val nextProgress = when (q.kind) {
                DailyQuestKind.PLAY_ROUNDS -> (q.progress + 1).coerceAtMost(q.target)
                DailyQuestKind.HIT_COMBO -> max(q.progress, maxCombo).coerceAtMost(q.target)
                DailyQuestKind.PLAY_AXIS -> {
                    val hitAxis = q.targetAxis != null && rounds.any {
                        it.gameType.primaryAxis == q.targetAxis || it.gameType.secondaryAxis == q.targetAxis
                    }
                    if (hitAxis) q.target else q.progress
                }
            }
            val updatedQuest = q.copy(progress = nextProgress, isClaimed = q.isClaimed)
            if (!q.isCompleted && updatedQuest.isCompleted && !updatedQuest.isClaimed) {
                newlyCompleted.add(updatedQuest)
            }
            updatedQuest
        }

        saveDailyQuestsForDay(todayEpoch, updated)
        _dailyQuests.value = updated

        if (newlyCompleted.isNotEmpty()) {
            val claimableXp = newlyCompleted.sumOf { it.rewardXp }
            _statusBannerMessage.value = "Quest Complete! Claim +$claimableXp XP on Home"
        }

        return newlyCompleted
    }

    fun claimDailyQuestReward(questId: String) {
        val currentQuests = _dailyQuests.value
        val targetQuest = currentQuests.firstOrNull {
            it.id == questId && it.isCompleted && !it.isClaimed
        } ?: return

        val (todayEpoch, _) = MindRushRepository.currentLocalDayEpochAndWeekday()
        val updated = currentQuests.map { q ->
            if (q.id == questId) q.copy(isClaimed = true) else q
        }
        saveDailyQuestsForDay(todayEpoch, updated)
        _dailyQuests.value = updated
        GameSoundEngine.playVictoryFanfare()

        viewModelScope.launch {
            val bonusRes = repository.awardBonusExp(targetQuest.rewardXp)
            val unlockNote = if (bonusRes.newlyUnlockedGames.isNotEmpty()) {
                " • +${bonusRes.newlyUnlockedGames.size} Games Unlocked!"
            } else ""
            _statusBannerMessage.value = "Claimed +${targetQuest.rewardXp} Bonus XP!$unlockNote"
        }
    }

    fun exitSessionToHub() {
        stageTimerJob?.cancel()
        liveRoomListenerJob?.cancel()
        val current = _sessionState.value
        if (current.stage == BattleStage.LIVE_MATCHMAKING && current.liveMatchId != null && current.isLiveMatchHost) {
            viewModelScope.launch {
                cloudManager?.cancelWaitingLiveMatch(current.liveMatchId)
            }
        }
        GameSoundEngine.setMusicPausedByGame(false)
        _sessionState.value = ActiveSessionState(stage = BattleStage.IDLE)
    }

    companion object {
        const val PREFS_NAME = "mindrush_prefs"
        private const val KEY_SOUND_MUTED = "sound_muted"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
        private const val KEY_AUTO_SKIP_HOWTO = "auto_skip_howto_played"
        private const val KEY_THEME_MODE = "app_theme_mode"
        private const val KEY_CUSTOM_AVATAR_PATH = "custom_avatar_path"
        private const val KEY_DAILY_QUEST_DAY = "daily_quest_day_epoch"
        private const val KEY_DAILY_QUEST_PROGRESS_PREFIX = "daily_quest_prog_"
        private const val KEY_DAILY_QUEST_CLAIMED_PREFIX = "daily_quest_claimed_"
    }
}
