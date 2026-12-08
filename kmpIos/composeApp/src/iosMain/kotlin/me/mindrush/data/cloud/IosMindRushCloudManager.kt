package me.mindrush.data.cloud

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import me.mindrush.data.MindRushRepository
import me.mindrush.data.local.BattleHistoryEntity
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.model.AnimalGrade
import me.mindrush.model.BotRivalProfile
import me.mindrush.model.CognitiveRadarScores
import me.mindrush.model.MiniGameType
import me.mindrush.model.PlatformTime
import platform.Foundation.NSUserDefaults

data class CloudUserState(
    val isSignedIn: Boolean = false,
    val uid: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val isGuestMode: Boolean = true,
    val isSyncing: Boolean = false,
    val lastSyncedEpochMs: Long = 0L
)

data class LiveMatchRoomState(
    val matchId: String,
    val status: String,
    val hostUid: String,
    val hostName: String,
    val hostAvatar: Int,
    val hostGradeIndex: Int,
    val hostRating: Int,
    val guestUid: String,
    val guestName: String,
    val guestAvatar: Int,
    val guestGradeIndex: Int,
    val guestRating: Int,
    val gameIds: List<Int>,
    val hostRoundScores: List<Int>,
    val guestRoundScores: List<Int>,
    val hostCurrentScore: Int,
    val guestCurrentScore: Int,
    val createdAt: Long
) {
    fun toRivalProfile(forHost: Boolean): BotRivalProfile {
        val name = if (forHost) guestName.ifBlank { "Live Rival" } else hostName.ifBlank { "Live Rival" }
        val gradeIdx = if (forHost) guestGradeIndex else hostGradeIndex
        val rating = if (forHost) guestRating else hostRating
        return BotRivalProfile(
            name = name,
            country = "LIVE",
            grade = AnimalGrade.fromIndex(gradeIdx),
            rating = rating.coerceAtLeast(950),
            winStreak = 1,
            radarScores = CognitiveRadarScores(620, 620, 620, 620, 620, 620),
            greetingStamp = "LIVE"
        )
    }
}

sealed class LiveMatchmakingJoinResult {
    data class JoinedExistingRoom(
        val room: LiveMatchRoomState,
        val isHost: Boolean = false
    ) : LiveMatchmakingJoinResult()

    data class CreatedWaitingRoom(
        val matchId: String,
        val roundGames: List<MiniGameType>
    ) : LiveMatchmakingJoinResult()

    data object CloudUnavailable : LiveMatchmakingJoinResult()
}

class MindRushCloudManager(private val appContext: Context = Context()) {
    private val defaults = NSUserDefaults.standardUserDefaults

    private val _cloudUserState = MutableStateFlow(loadPersistedCloudState())
    val cloudUserState: StateFlow<CloudUserState> = _cloudUserState.asStateFlow()

    suspend fun signInWithGoogleInteractive(
        activityContext: Context,
        repository: MindRushRepository
    ): Result<CloudUserState> {
        val profile = repository.ensureInitialized()
        val displayName = profile.name.takeIf { it.isNotBlank() } ?: "Challenger"
        val signedIn = CloudUserState(
            isSignedIn = true,
            uid = "ios_player_${displayName.lowercase().hashCode()}",
            displayName = displayName,
            email = "${displayName.lowercase().replace(" ", "")}@mindrush.app",
            isGuestMode = false,
            isSyncing = false,
            lastSyncedEpochMs = PlatformTime.currentTimeMillis()
        )
        _cloudUserState.value = signedIn
        savePersistedCloudState(signedIn)
        return Result.success(signedIn)
    }

    suspend fun signOut(activityContext: Context) {
        val signedOut = CloudUserState(isSignedIn = false, isGuestMode = true)
        _cloudUserState.value = signedOut
        savePersistedCloudState(signedOut)
    }

    suspend fun deleteAccount(
        activityContext: Context,
        repository: MindRushRepository
    ): Result<Unit> {
        repository.resetAllProgress()
        signOut(activityContext)
        return Result.success(Unit)
    }

    suspend fun syncWithCloud(repository: MindRushRepository) {
        if (_cloudUserState.value.isSignedIn) {
            _cloudUserState.value = _cloudUserState.value.copy(
                lastSyncedEpochMs = PlatformTime.currentTimeMillis()
            )
        }
    }

    suspend fun pushLocalProfileToCloud(repository: MindRushRepository) {
        syncWithCloud(repository)
    }

    suspend fun pushBattleHistoryToCloud(entry: BattleHistoryEntity) = Unit

    suspend fun joinOrCreateLiveMatchRoom(
        profile: PlayerProfileEntity,
        preferredGames: List<MiniGameType>
    ): LiveMatchmakingJoinResult = LiveMatchmakingJoinResult.CloudUnavailable

    fun observeLiveMatchRoom(matchId: String): Flow<LiveMatchRoomState?> = flowOf(null)

    suspend fun updateLiveRoundScore(
        matchId: String,
        isHost: Boolean,
        roundIndex: Int,
        currentScore: Int,
        completedRoundScores: List<Int>,
        isMatchComplete: Boolean = false
    ) = Unit

    suspend fun cancelWaitingLiveMatch(matchId: String) = Unit

    fun unregister() = Unit

    private fun loadPersistedCloudState(): CloudUserState {
        val isSignedIn = defaults.boolForKey("mindrush_ios_cloud_signed_in")
        if (!isSignedIn) return CloudUserState()
        val name = defaults.stringForKey("mindrush_ios_cloud_name") ?: "Challenger"
        val email = defaults.stringForKey("mindrush_ios_cloud_email") ?: "player@mindrush.app"
        return CloudUserState(
            isSignedIn = true,
            uid = "ios_player",
            displayName = name,
            email = email,
            isGuestMode = false,
            lastSyncedEpochMs = PlatformTime.currentTimeMillis()
        )
    }

    private fun savePersistedCloudState(state: CloudUserState) {
        defaults.setBool(state.isSignedIn, forKey = "mindrush_ios_cloud_signed_in")
        if (state.displayName != null) {
            defaults.setObject(state.displayName, forKey = "mindrush_ios_cloud_name")
        }
        if (state.email != null) {
            defaults.setObject(state.email, forKey = "mindrush_ios_cloud_email")
        }
    }
}
