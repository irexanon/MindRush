package me.mindrush.data.cloud

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import me.mindrush.R
import me.mindrush.data.MindRushRepository
import me.mindrush.data.local.BattleHistoryEntity
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.model.AnimalGrade
import me.mindrush.model.BotRivalProfile
import me.mindrush.model.CognitiveRadarScores
import me.mindrush.model.MiniGameType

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
    val status: String, // "waiting", "active", "completed"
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

class MindRushCloudManager(private val appContext: Context) {

    private val auth: FirebaseAuth? = try {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }
        FirebaseAuth.getInstance()
    } catch (e: Exception) {
        Log.w(TAG, "FirebaseAuth not available in current environment: ${e.message}")
        null
    }

    private val firestore: FirebaseFirestore? = try {
        val dbId = appContext.getString(R.string.firestore_database_id)
        FirebaseFirestore.getInstance(dbId)
    } catch (e: Exception) {
        Log.w(TAG, "FirebaseFirestore not available in current environment: ${e.message}")
        null
    }

    private val _cloudUserState = MutableStateFlow(buildUserState(auth?.currentUser))
    val cloudUserState: StateFlow<CloudUserState> = _cloudUserState.asStateFlow()

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        _cloudUserState.value = buildUserState(firebaseAuth.currentUser)
    }

    init {
        auth?.addAuthStateListener(authStateListener)
    }

    fun unregister() {
        try {
            auth?.removeAuthStateListener(authStateListener)
        } catch (_: Exception) {
        }
    }

    private fun buildUserState(user: FirebaseUser?): CloudUserState {
        return if (user != null) {
            CloudUserState(
                isSignedIn = true,
                uid = user.uid,
                displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Challenger",
                email = user.email,
                isGuestMode = false
            )
        } else {
            CloudUserState(
                isSignedIn = false,
                uid = null,
                displayName = null,
                email = null,
                isGuestMode = true
            )
        }
    }

    private fun resolveWebClientId(context: Context): String? {
        return try {
            context.getString(R.string.default_web_client_id).takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            Log.w(TAG, "default_web_client_id not found: ${e.message}")
            null
        }
    }

    /**
     * Interactive Google Sign-In button handler using GetSignInWithGoogleOption.
     */
    suspend fun signInWithGoogleInteractive(
        activityContext: Context,
        repository: MindRushRepository
    ): Result<CloudUserState> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException("Firebase Auth not initialized"))
        val webClientId = resolveWebClientId(activityContext)
            ?: return Result.failure(IllegalStateException("Missing default_web_client_id in resources"))

        return try {
            _cloudUserState.value = _cloudUserState.value.copy(isSyncing = true)
            val credentialManager = CredentialManager.create(activityContext)
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = activityContext
            )

            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                val authResult = firebaseAuth.signInWithCredential(firebaseCredential).await()
                val user = authResult.user
                if (user != null) {
                    val googleName = user.displayName?.trim().orEmpty()
                    val currentProfile = repository.ensureInitialized()
                    if (googleName.isNotEmpty() && (currentProfile.name == "Challenger" || currentProfile.name.isBlank())) {
                        repository.updatePlayerIdentity(
                            name = googleName.take(18),
                            avatarColorIndex = currentProfile.avatarColorIndex,
                            colorblindMode = currentProfile.colorblindMode
                        )
                    }
                    syncWithCloud(repository)
                }
                val newState = buildUserState(firebaseAuth.currentUser).copy(
                    isSyncing = false,
                    lastSyncedEpochMs = System.currentTimeMillis()
                )
                _cloudUserState.value = newState
                Result.success(newState)
            } else {
                _cloudUserState.value = _cloudUserState.value.copy(isSyncing = false)
                Result.failure(IllegalStateException("Unexpected credential type received"))
            }
        } catch (e: GetCredentialCancellationException) {
            _cloudUserState.value = _cloudUserState.value.copy(isSyncing = false)
            Result.failure(e)
        } catch (e: NoCredentialException) {
            _cloudUserState.value = _cloudUserState.value.copy(isSyncing = false)
            Result.failure(IllegalStateException("No Google Account found on this device. Add a Google account in device settings or continue in Guest Mode."))
        } catch (e: GetCredentialException) {
            _cloudUserState.value = _cloudUserState.value.copy(isSyncing = false)
            Result.failure(IllegalStateException(e.errorMessage?.toString() ?: "Google Sign-In could not complete"))
        } catch (e: Exception) {
            _cloudUserState.value = _cloudUserState.value.copy(isSyncing = false)
            Result.failure(e)
        }
    }

    /**
     * Silent credential check on startup for returning Google users.
     */
    suspend fun trySilentRestoreIfNeeded(activityContext: Context, repository: MindRushRepository) {
        val firebaseAuth = auth ?: return
        if (firebaseAuth.currentUser != null) {
            syncWithCloud(repository)
            return
        }
        val webClientId = resolveWebClientId(activityContext) ?: return
        try {
            val credentialManager = CredentialManager.create(activityContext)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                firebaseAuth.signInWithCredential(firebaseCredential).await()
                syncWithCloud(repository)
            }
        } catch (_: Exception) {
            // Silent auto-login is best-effort; stay in Guest mode if no authorized credential is cached
        }
    }

    suspend fun signOut(activityContext: Context) {
        try {
            auth?.signOut()
            val credentialManager = CredentialManager.create(activityContext)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w(TAG, "Sign out warning: ${e.message}")
        } finally {
            _cloudUserState.value = buildUserState(null)
        }
    }

    /**
     * Permanently deletes the signed-in user's Firestore cloud profile, match history,
     * Firebase Auth account, and resets local progress (Google Play Data Safety compliance).
     */
    suspend fun deleteAccount(
        activityContext: Context,
        repository: MindRushRepository
    ): Result<Unit> {
        val firebaseAuth = auth ?: return Result.failure(IllegalStateException("Firebase Auth not initialized"))
        val user = firebaseAuth.currentUser
            ?: return Result.failure(IllegalStateException("No signed-in account to delete"))
        val uid = user.uid
        val db = firestore

        return try {
            _cloudUserState.value = _cloudUserState.value.copy(isSyncing = true)

            // 1. Delete cloud profile & history documents in Firestore first while authenticated
            if (db != null) {
                val userDocRef = db.collection("users").document(uid)
                val historyDocs = userDocRef.collection("history").get().await().documents
                if (historyDocs.isNotEmpty()) {
                    val batch = db.batch()
                    historyDocs.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }
                userDocRef.delete().await()
            }

            // 2. Delete Firebase Authentication account (re-authenticate via Google if session is stale)
            try {
                user.delete().await()
            } catch (_: FirebaseAuthRecentLoginRequiredException) {
                val webClientId = resolveWebClientId(activityContext)
                    ?: throw IllegalStateException("Please sign in again to confirm account deletion.")
                val credentialManager = CredentialManager.create(activityContext)
                val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId).build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(signInWithGoogleOption)
                    .build()
                val credResult = credentialManager.getCredential(request = request, context = activityContext)
                val credential = credResult.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
                    user.reauthenticate(firebaseCred).await()
                    user.delete().await()
                } else {
                    throw IllegalStateException("Re-authentication cancelled.")
                }
            }

            // 3. Clear local progress & cached credentials
            repository.resetAllProgress()
            try {
                firebaseAuth.signOut()
                CredentialManager.create(activityContext).clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) {
            }
            _cloudUserState.value = buildUserState(null)
            Result.success(Unit)
        } catch (e: GetCredentialCancellationException) {
            _cloudUserState.value = _cloudUserState.value.copy(isSyncing = false)
            Result.failure(IllegalStateException("Account deletion cancelled."))
        } catch (e: Exception) {
            Log.e(TAG, "Account deletion failed: ${e.message}", e)
            _cloudUserState.value = _cloudUserState.value.copy(isSyncing = false)
            Result.failure(IllegalStateException(e.message ?: "Could not delete account right now."))
        }
    }

    /**
     * Bidirectional merge between local Room database and Firestore `/users/{uid}` + `/users/{uid}/history`.
     */
    suspend fun syncWithCloud(repository: MindRushRepository) {
        val user = auth?.currentUser ?: return
        val db = firestore ?: return
        val uid = user.uid

        try {
            _cloudUserState.value = _cloudUserState.value.copy(isSyncing = true)
            val userDocRef = db.collection("users").document(uid)
            val snapshot = userDocRef.get().await()

            val historySnap = userDocRef.collection("history")
                .orderBy("timestampMs", Query.Direction.DESCENDING)
                .limit(35)
                .get()
                .await()

            val remoteHistory = historySnap.documents.mapNotNull { doc ->
                try {
                    BattleHistoryEntity(
                        timestampMs = doc.getLong("timestampMs") ?: return@mapNotNull null,
                        rivalName = doc.getString("rivalName") ?: "Challenger",
                        rivalCountry = doc.getString("rivalCountry") ?: "",
                        rivalGradeIndex = (doc.getLong("rivalGradeIndex") ?: 0L).toInt().coerceIn(0, 24),
                        playerTotalScore = (doc.getLong("playerTotalScore") ?: 0L).toInt(),
                        rivalTotalScore = (doc.getLong("rivalTotalScore") ?: 0L).toInt(),
                        round1Summary = doc.getString("round1Summary") ?: "",
                        round2Summary = doc.getString("round2Summary") ?: "",
                        round3Summary = doc.getString("round3Summary") ?: "",
                        outcome = doc.getString("outcome") ?: "WIN",
                        ratingDelta = (doc.getLong("ratingDelta") ?: 0L).toInt(),
                        expEarned = (doc.getLong("expEarned") ?: 0L).toInt(),
                        avgReactionTimeMs = doc.getLong("avgReactionTimeMs") ?: 0L,
                        maxCombo = (doc.getLong("maxCombo") ?: 0L).toInt(),
                        isRanked = doc.getBoolean("isRanked") ?: true,
                        isLiveMatch = doc.getBoolean("isLiveMatch") ?: false
                    )
                } catch (_: Exception) {
                    null
                }
            }

            if (snapshot.exists()) {
                val rawScoresMap = (snapshot.get("gameBestScores") as? Map<*, *>)
                    ?.mapNotNull { (k, v) ->
                        val gameId = k?.toString()?.toIntOrNull()
                        val score = (v as? Number)?.toInt()
                        if (gameId != null && score != null) gameId to score else null
                    }
                    ?.toMap()
                    .orEmpty()

                repository.mergeCloudSnapshot(
                    cloudName = snapshot.getString("name"),
                    cloudAvatarIndex = (snapshot.getLong("avatarColorIndex"))?.toInt()?.coerceIn(0, 4),
                    cloudGradeIndex = (snapshot.getLong("gradeIndex") ?: 0L).toInt(),
                    cloudRating = (snapshot.getLong("rating") ?: 1000L).toInt(),
                    cloudExperience = (snapshot.getLong("experience") ?: 0L).toInt(),
                    cloudWins = (snapshot.getLong("wins") ?: 0L).toInt(),
                    cloudLosses = (snapshot.getLong("losses") ?: 0L).toInt(),
                    cloudDraws = (snapshot.getLong("draws") ?: 0L).toInt(),
                    cloudWinStreak = (snapshot.getLong("winStreak") ?: 0L).toInt(),
                    cloudBestWinStreak = (snapshot.getLong("bestWinStreak") ?: 0L).toInt(),
                    cloudSpeedScore = (snapshot.getLong("speedScore") ?: 0L).toInt(),
                    cloudJudgmentScore = (snapshot.getLong("judgmentScore") ?: 0L).toInt(),
                    cloudCalculationScore = (snapshot.getLong("calculationScore") ?: 0L).toInt(),
                    cloudAccuracyScore = (snapshot.getLong("accuracyScore") ?: 0L).toInt(),
                    cloudObservationScore = (snapshot.getLong("observationScore") ?: 0L).toInt(),
                    cloudMemoryScore = (snapshot.getLong("memoryScore") ?: 0L).toInt(),
                    cloudBestScores = rawScoresMap,
                    cloudHistory = remoteHistory
                )
            }

            // Now push the merged local state back to Firestore so cloud is completely up to date
            pushLocalProfileToCloud(repository)
        } catch (e: Exception) {
            Log.w(TAG, "Cloud sync failed: ${e.message}")
        } finally {
            _cloudUserState.value = _cloudUserState.value.copy(
                isSyncing = false,
                lastSyncedEpochMs = System.currentTimeMillis()
            )
        }
    }

    suspend fun pushLocalProfileToCloud(repository: MindRushRepository) {
        val user = auth?.currentUser ?: return
        val db = firestore ?: return
        val uid = user.uid

        try {
            val profile = repository.ensureInitialized()
            val records = repository.getAllGameRecordsOnce()
            val bestScoresMap = records
                .filter { it.bestScore > 0 }
                .associate { it.gameId.toString() to it.bestScore }

            val payload = mapOf(
                "uid" to uid,
                "name" to profile.name.take(24),
                "avatarColorIndex" to profile.avatarColorIndex.coerceIn(0, 4),
                "gradeIndex" to profile.gradeIndex.coerceIn(0, 24),
                "rating" to profile.rating,
                "experience" to profile.experience,
                "wins" to profile.wins,
                "losses" to profile.losses,
                "draws" to profile.draws,
                "winStreak" to profile.winStreak,
                "bestWinStreak" to profile.bestWinStreak,
                "speedScore" to profile.speedScore,
                "judgmentScore" to profile.judgmentScore,
                "calculationScore" to profile.calculationScore,
                "accuracyScore" to profile.accuracyScore,
                "observationScore" to profile.observationScore,
                "memoryScore" to profile.memoryScore,
                "gameBestScores" to bestScoresMap,
                "updatedAt" to System.currentTimeMillis()
            )

            db.collection("users").document(uid)
                .set(payload, SetOptions.merge())
                .await()
        } catch (e: Exception) {
            Log.w(TAG, "pushLocalProfileToCloud warning: ${e.message}")
        }
    }

    suspend fun pushBattleHistoryToCloud(entry: BattleHistoryEntity) {
        val user = auth?.currentUser ?: return
        val db = firestore ?: return
        val uid = user.uid

        try {
            val docId = "match_${entry.timestampMs}"
            val payload = mapOf(
                "uid" to uid,
                "timestampMs" to entry.timestampMs,
                "rivalName" to entry.rivalName.take(24),
                "rivalCountry" to entry.rivalCountry.take(8),
                "rivalGradeIndex" to entry.rivalGradeIndex.coerceIn(0, 24),
                "playerTotalScore" to entry.playerTotalScore,
                "rivalTotalScore" to entry.rivalTotalScore,
                "round1Summary" to entry.round1Summary.take(80),
                "round2Summary" to entry.round2Summary.take(80),
                "round3Summary" to entry.round3Summary.take(80),
                "outcome" to entry.outcome,
                "ratingDelta" to entry.ratingDelta,
                "expEarned" to entry.expEarned,
                "avgReactionTimeMs" to entry.avgReactionTimeMs,
                "maxCombo" to entry.maxCombo,
                "isRanked" to entry.isRanked,
                "isLiveMatch" to entry.isLiveMatch
            )
            db.collection("users").document(uid)
                .collection("history").document(docId)
                .set(payload)
                .await()
        } catch (e: Exception) {
            Log.w(TAG, "pushBattleHistoryToCloud warning: ${e.message}")
        }
    }

    // =========================================================================
    // LIVE MULTIPLAYER MATCHMAKING (8-SECOND QUEUE + REAL-TIME ROUND SCORE SYNC)
    // =========================================================================

    suspend fun joinOrCreateLiveMatchRoom(
        profile: PlayerProfileEntity,
        preferredGames: List<MiniGameType>
    ): LiveMatchmakingJoinResult {
        val user = auth?.currentUser ?: return LiveMatchmakingJoinResult.CloudUnavailable
        val db = firestore ?: return LiveMatchmakingJoinResult.CloudUnavailable
        val uid = user.uid
        val nowMs = System.currentTimeMillis()
        val freshnessCutoffMs = nowMs - 20_000L

        return try {
            val waitingSnap = db.collection("live_matches")
                .whereEqualTo("status", "waiting")
                .limit(8)
                .get()
                .await()

            val candidateDoc = waitingSnap.documents.firstOrNull { doc ->
                val hostUid = doc.getString("hostUid") ?: ""
                val createdAt = doc.getLong("createdAt") ?: 0L
                val guestUid = doc.getString("guestUid") ?: ""
                hostUid.isNotEmpty() && hostUid != uid && guestUid.isEmpty() && createdAt >= freshnessCutoffMs
            }

            if (candidateDoc != null) {
                val matchId = candidateDoc.id
                val claimUpdates = mapOf(
                    "status" to "active",
                    "guestUid" to uid,
                    "guestName" to profile.name.take(18),
                    "guestAvatar" to profile.avatarColorIndex.coerceIn(0, 4),
                    "guestGradeIndex" to profile.gradeIndex.coerceIn(0, 24),
                    "guestRating" to profile.rating,
                    "updatedAt" to nowMs
                )
                db.collection("live_matches").document(matchId)
                    .update(claimUpdates)
                    .await()

                val updatedDoc = db.collection("live_matches").document(matchId).get().await()
                val room = parseLiveMatchRoom(updatedDoc.id, updatedDoc.data.orEmpty())
                if (room != null) {
                    return LiveMatchmakingJoinResult.JoinedExistingRoom(room = room, isHost = false)
                }
            }

            // Create a new waiting room as host
            val newDocRef = db.collection("live_matches").document()
            val gameIds = preferredGames.map { it.originalId }
            val newRoomPayload = mapOf(
                "status" to "waiting",
                "hostUid" to uid,
                "hostName" to profile.name.take(18),
                "hostAvatar" to profile.avatarColorIndex.coerceIn(0, 4),
                "hostGradeIndex" to profile.gradeIndex.coerceIn(0, 24),
                "hostRating" to profile.rating,
                "guestUid" to "",
                "guestName" to "",
                "guestAvatar" to 0,
                "guestGradeIndex" to 0,
                "guestRating" to 1000,
                "gameIds" to gameIds,
                "hostRoundScores" to listOf(0, 0, 0),
                "guestRoundScores" to listOf(0, 0, 0),
                "hostCurrentScore" to 0,
                "guestCurrentScore" to 0,
                "createdAt" to nowMs,
                "updatedAt" to nowMs
            )
            newDocRef.set(newRoomPayload).await()
            LiveMatchmakingJoinResult.CreatedWaitingRoom(
                matchId = newDocRef.id,
                roundGames = preferredGames
            )
        } catch (e: Exception) {
            Log.w(TAG, "joinOrCreateLiveMatchRoom fallback to bot: ${e.message}")
            LiveMatchmakingJoinResult.CloudUnavailable
        }
    }

    fun observeLiveMatchRoom(matchId: String): Flow<LiveMatchRoomState?> = callbackFlow {
        val db = firestore
        if (db == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val registration = db.collection("live_matches").document(matchId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Live match listener error: ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(parseLiveMatchRoom(snapshot.id, snapshot.data.orEmpty()))
                } else {
                    trySend(null)
                }
            }
        awaitClose { registration.remove() }
    }

    suspend fun updateLiveRoundScore(
        matchId: String,
        isHost: Boolean,
        roundIndex: Int,
        currentScore: Int,
        completedRoundScores: List<Int>,
        isMatchComplete: Boolean = false
    ) {
        val db = firestore ?: return
        try {
            val paddedScores = List(3) { idx ->
                when {
                    idx < completedRoundScores.size -> completedRoundScores[idx]
                    idx == roundIndex -> currentScore
                    else -> 0
                }
            }
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to System.currentTimeMillis()
            )
            if (isHost) {
                updates["hostCurrentScore"] = currentScore
                updates["hostRoundScores"] = paddedScores
            } else {
                updates["guestCurrentScore"] = currentScore
                updates["guestRoundScores"] = paddedScores
            }
            if (isMatchComplete) {
                updates["status"] = "completed"
            }
            db.collection("live_matches").document(matchId).update(updates).await()
        } catch (e: Exception) {
            Log.w(TAG, "updateLiveRoundScore warning: ${e.message}")
        }
    }

    suspend fun cancelWaitingLiveMatch(matchId: String) {
        val db = firestore ?: return
        try {
            db.collection("live_matches").document(matchId)
                .update(
                    mapOf(
                        "status" to "completed",
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
        } catch (_: Exception) {
        }
    }

    private fun parseLiveMatchRoom(matchId: String, data: Map<String, Any>): LiveMatchRoomState? {
        val hostUid = data["hostUid"] as? String ?: return null
        val gameIds = (data["gameIds"] as? List<*>)
            ?.mapNotNull { (it as? Number)?.toInt() }
            ?.ifEmpty { listOf(0, 5, 1) }
            ?: listOf(0, 5, 1)
        val hostRoundScores = (data["hostRoundScores"] as? List<*>)
            ?.mapNotNull { (it as? Number)?.toInt() }
            ?: listOf(0, 0, 0)
        val guestRoundScores = (data["guestRoundScores"] as? List<*>)
            ?.mapNotNull { (it as? Number)?.toInt() }
            ?: listOf(0, 0, 0)

        return LiveMatchRoomState(
            matchId = matchId,
            status = data["status"] as? String ?: "waiting",
            hostUid = hostUid,
            hostName = data["hostName"] as? String ?: "Challenger",
            hostAvatar = (data["hostAvatar"] as? Number)?.toInt() ?: 0,
            hostGradeIndex = (data["hostGradeIndex"] as? Number)?.toInt() ?: 0,
            hostRating = (data["hostRating"] as? Number)?.toInt() ?: 1000,
            guestUid = data["guestUid"] as? String ?: "",
            guestName = data["guestName"] as? String ?: "",
            guestAvatar = (data["guestAvatar"] as? Number)?.toInt() ?: 0,
            guestGradeIndex = (data["guestGradeIndex"] as? Number)?.toInt() ?: 0,
            guestRating = (data["guestRating"] as? Number)?.toInt() ?: 1000,
            gameIds = gameIds,
            hostRoundScores = hostRoundScores,
            guestRoundScores = guestRoundScores,
            hostCurrentScore = (data["hostCurrentScore"] as? Number)?.toInt() ?: 0,
            guestCurrentScore = (data["guestCurrentScore"] as? Number)?.toInt() ?: 0,
            createdAt = (data["createdAt"] as? Number)?.toLong() ?: 0L
        )
    }

    companion object {
        private const val TAG = "MindRushCloud"
    }
}
