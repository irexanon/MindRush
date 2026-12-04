package me.mindrush.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.mindrush.model.PlatformTime
import platform.Foundation.NSUserDefaults

data class PlayerProfileEntity(
    val id: Int = 1,
    val name: String = "Challenger",
    val country: String = "US",
    val avatarColorIndex: Int = 0,
    val hasCompletedOnboarding: Boolean = false,
    val gradeIndex: Int = 0,
    val rating: Int = 1000,
    val experience: Int = 0,
    val coins: Int = 50,
    val hearts: Int = 5,
    val maxHearts: Int = 5,
    val lastHeartRefillEpochMs: Long = PlatformTime.currentTimeMillis(),
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val winStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val colorblindMode: Boolean = false,
    val speedScore: Int = 0,
    val judgmentScore: Int = 0,
    val calculationScore: Int = 0,
    val accuracyScore: Int = 0,
    val observationScore: Int = 0,
    val memoryScore: Int = 0,
    val lastDailySeedDay: Long = 0L,
    val bestDailyChallengeScore: Int = 0
)

data class GameRecordEntity(
    val gameId: Int,
    val bestScore: Int = 0,
    val timesPlayed: Int = 0,
    val isFavorite: Boolean = false,
    val isUnlocked: Boolean = false
)

data class DailyActivityEntity(
    val dayEpoch: Long,
    val dayOfWeekIndex: Int,
    val sessionsPlayed: Int = 0,
    val totalScore: Int = 0,
    val expEarned: Int = 0
)

data class SoloHistoryEntity(
    val id: Long = 0,
    val gameId: Int,
    val score: Int,
    val accuracyPercent: Int,
    val avgReactionTimeMs: Long,
    val timestampMs: Long = PlatformTime.currentTimeMillis()
)

data class BattleHistoryEntity(
    val id: Long = 0,
    val timestampMs: Long = PlatformTime.currentTimeMillis(),
    val rivalName: String,
    val rivalCountry: String,
    val rivalGradeIndex: Int,
    val playerTotalScore: Int,
    val rivalTotalScore: Int,
    val round1Summary: String,
    val round2Summary: String,
    val round3Summary: String,
    val outcome: String,
    val ratingDelta: Int,
    val expEarned: Int,
    val avgReactionTimeMs: Long,
    val maxCombo: Int,
    val isRanked: Boolean,
    val isLiveMatch: Boolean = false
)

interface MindRushDao {
    fun observeProfile(): Flow<PlayerProfileEntity?>
    suspend fun getProfileOnce(): PlayerProfileEntity?
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    fun observeGameRecords(): Flow<List<GameRecordEntity>>
    suspend fun getAllGameRecordsOnce(): List<GameRecordEntity>
    suspend fun getGameRecordOnce(gameId: Int): GameRecordEntity?
    suspend fun upsertGameRecord(record: GameRecordEntity)
    suspend fun clearGameRecords()

    fun observeDailyActivity(): Flow<List<DailyActivityEntity>>
    suspend fun getDailyActivityOnce(dayEpoch: Long): DailyActivityEntity?
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)
    suspend fun clearDailyActivity()

    fun observeSoloHistory(): Flow<List<SoloHistoryEntity>>
    suspend fun insertSoloHistory(entry: SoloHistoryEntity)
    suspend fun clearSoloHistory()

    fun observeBattleHistory(): Flow<List<BattleHistoryEntity>>
    suspend fun getBattleHistoryOnce(): List<BattleHistoryEntity>
    suspend fun insertBattleHistory(entry: BattleHistoryEntity)
    suspend fun clearBattleHistory()
}

/**
 * Persistent iOS implementation of [MindRushDao] backed by [NSUserDefaults].
 */
class IosUserDefaultsMindRushDao : MindRushDao {
    private val defaults = NSUserDefaults.standardUserDefaults

    private val _profileFlow = MutableStateFlow<PlayerProfileEntity?>(loadProfileFromDefaults())
    private val _recordsFlow = MutableStateFlow<List<GameRecordEntity>>(loadGameRecordsFromDefaults())
    private val _dailyFlow = MutableStateFlow<List<DailyActivityEntity>>(loadDailyActivityFromDefaults())
    private val _soloFlow = MutableStateFlow<List<SoloHistoryEntity>>(emptyList())
    private val _battleFlow = MutableStateFlow<List<BattleHistoryEntity>>(loadBattleHistoryFromDefaults())

    override fun observeProfile(): Flow<PlayerProfileEntity?> = _profileFlow.asStateFlow()

    override suspend fun getProfileOnce(): PlayerProfileEntity? = _profileFlow.value

    override suspend fun upsertProfile(profile: PlayerProfileEntity) {
        _profileFlow.value = profile
        saveProfileToDefaults(profile)
    }

    override fun observeGameRecords(): Flow<List<GameRecordEntity>> = _recordsFlow.asStateFlow()

    override suspend fun getAllGameRecordsOnce(): List<GameRecordEntity> = _recordsFlow.value

    override suspend fun getGameRecordOnce(gameId: Int): GameRecordEntity? =
        _recordsFlow.value.firstOrNull { it.gameId == gameId }

    override suspend fun upsertGameRecord(record: GameRecordEntity) {
        val next = _recordsFlow.value.filterNot { it.gameId == record.gameId } + record
        _recordsFlow.value = next
        saveGameRecordsToDefaults(next)
    }

    override suspend fun clearGameRecords() {
        _recordsFlow.value = emptyList()
        defaults.removeObjectForKey(KEY_RECORDS)
    }

    override fun observeDailyActivity(): Flow<List<DailyActivityEntity>> = _dailyFlow.asStateFlow()

    override suspend fun getDailyActivityOnce(dayEpoch: Long): DailyActivityEntity? =
        _dailyFlow.value.firstOrNull { it.dayEpoch == dayEpoch }

    override suspend fun upsertDailyActivity(activity: DailyActivityEntity) {
        val next = (_dailyFlow.value.filterNot { it.dayEpoch == activity.dayEpoch } + activity)
            .sortedByDescending { it.dayEpoch }
            .take(14)
        _dailyFlow.value = next
        saveDailyActivityToDefaults(next)
    }

    override suspend fun clearDailyActivity() {
        _dailyFlow.value = emptyList()
        defaults.removeObjectForKey(KEY_DAILY)
    }

    override fun observeSoloHistory(): Flow<List<SoloHistoryEntity>> = _soloFlow.asStateFlow()

    override suspend fun insertSoloHistory(entry: SoloHistoryEntity) {
        val nextId = (_soloFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        val next = (listOf(entry.copy(id = nextId)) + _soloFlow.value).take(120)
        _soloFlow.value = next
    }

    override suspend fun clearSoloHistory() {
        _soloFlow.value = emptyList()
    }

    override fun observeBattleHistory(): Flow<List<BattleHistoryEntity>> = _battleFlow.asStateFlow()

    override suspend fun getBattleHistoryOnce(): List<BattleHistoryEntity> = _battleFlow.value

    override suspend fun insertBattleHistory(entry: BattleHistoryEntity) {
        val nextId = (_battleFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        val next = (listOf(entry.copy(id = nextId)) + _battleFlow.value).take(50)
        _battleFlow.value = next
        saveBattleHistoryToDefaults(next)
    }

    override suspend fun clearBattleHistory() {
        _battleFlow.value = emptyList()
        defaults.removeObjectForKey(KEY_BATTLES)
    }

    private fun saveProfileToDefaults(p: PlayerProfileEntity) {
        val raw = listOf(
            p.name.replace("|", " "),
            p.country,
            p.avatarColorIndex,
            if (p.hasCompletedOnboarding) 1 else 0,
            p.gradeIndex,
            p.rating,
            p.experience,
            p.wins,
            p.losses,
            p.draws,
            p.winStreak,
            p.bestWinStreak,
            if (p.colorblindMode) 1 else 0,
            p.speedScore,
            p.judgmentScore,
            p.calculationScore,
            p.accuracyScore,
            p.observationScore,
            p.memoryScore,
            p.lastDailySeedDay,
            p.bestDailyChallengeScore
        ).joinToString("|")
        defaults.setObject(raw, forKey = KEY_PROFILE)
    }

    private fun loadProfileFromDefaults(): PlayerProfileEntity? {
        val raw = defaults.stringForKey(KEY_PROFILE) ?: return null
        val parts = raw.split("|")
        if (parts.size < 21) return null
        return try {
            PlayerProfileEntity(
                name = parts[0],
                country = parts[1],
                avatarColorIndex = parts[2].toInt(),
                hasCompletedOnboarding = parts[3].toInt() == 1,
                gradeIndex = parts[4].toInt(),
                rating = parts[5].toInt(),
                experience = parts[6].toInt(),
                wins = parts[7].toInt(),
                losses = parts[8].toInt(),
                draws = parts[9].toInt(),
                winStreak = parts[10].toInt(),
                bestWinStreak = parts[11].toInt(),
                colorblindMode = parts[12].toInt() == 1,
                speedScore = parts[13].toInt(),
                judgmentScore = parts[14].toInt(),
                calculationScore = parts[15].toInt(),
                accuracyScore = parts[16].toInt(),
                observationScore = parts[17].toInt(),
                memoryScore = parts[18].toInt(),
                lastDailySeedDay = parts[19].toLong(),
                bestDailyChallengeScore = parts[20].toInt()
            )
        } catch (_: Throwable) {
            null
        }
    }

    private fun saveGameRecordsToDefaults(list: List<GameRecordEntity>) {
        val raw = list.joinToString(";") { r ->
            "${r.gameId},${r.bestScore},${r.timesPlayed},${if (r.isFavorite) 1 else 0},${if (r.isUnlocked) 1 else 0}"
        }
        defaults.setObject(raw, forKey = KEY_RECORDS)
    }

    private fun loadGameRecordsFromDefaults(): List<GameRecordEntity> {
        val raw = defaults.stringForKey(KEY_RECORDS) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { item ->
            val p = item.split(",")
            if (p.size < 5) null else try {
                GameRecordEntity(
                    gameId = p[0].toInt(),
                    bestScore = p[1].toInt(),
                    timesPlayed = p[2].toInt(),
                    isFavorite = p[3].toInt() == 1,
                    isUnlocked = p[4].toInt() == 1
                )
            } catch (_: Throwable) {
                null
            }
        }
    }

    private fun saveDailyActivityToDefaults(list: List<DailyActivityEntity>) {
        val raw = list.joinToString(";") { d ->
            "${d.dayEpoch},${d.dayOfWeekIndex},${d.sessionsPlayed},${d.totalScore},${d.expEarned}"
        }
        defaults.setObject(raw, forKey = KEY_DAILY)
    }

    private fun loadDailyActivityFromDefaults(): List<DailyActivityEntity> {
        val raw = defaults.stringForKey(KEY_DAILY) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { item ->
            val p = item.split(",")
            if (p.size < 5) null else try {
                DailyActivityEntity(
                    dayEpoch = p[0].toLong(),
                    dayOfWeekIndex = p[1].toInt(),
                    sessionsPlayed = p[2].toInt(),
                    totalScore = p[3].toInt(),
                    expEarned = p[4].toInt()
                )
            } catch (_: Throwable) {
                null
            }
        }
    }

    private fun saveBattleHistoryToDefaults(list: List<BattleHistoryEntity>) {
        val raw = list.joinToString("\n") { b ->
            listOf(
                b.id,
                b.timestampMs,
                b.rivalName.replace("\t", " "),
                b.rivalCountry,
                b.rivalGradeIndex,
                b.playerTotalScore,
                b.rivalTotalScore,
                b.round1Summary.replace("\t", " "),
                b.round2Summary.replace("\t", " "),
                b.round3Summary.replace("\t", " "),
                b.outcome,
                b.ratingDelta,
                b.expEarned,
                b.avgReactionTimeMs,
                b.maxCombo,
                if (b.isRanked) 1 else 0,
                if (b.isLiveMatch) 1 else 0
            ).joinToString("\t")
        }
        defaults.setObject(raw, forKey = KEY_BATTLES)
    }

    private fun loadBattleHistoryFromDefaults(): List<BattleHistoryEntity> {
        val raw = defaults.stringForKey(KEY_BATTLES) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val p = line.split("\t")
            if (p.size < 17) null else try {
                BattleHistoryEntity(
                    id = p[0].toLong(),
                    timestampMs = p[1].toLong(),
                    rivalName = p[2],
                    rivalCountry = p[3],
                    rivalGradeIndex = p[4].toInt(),
                    playerTotalScore = p[5].toInt(),
                    rivalTotalScore = p[6].toInt(),
                    round1Summary = p[7],
                    round2Summary = p[8],
                    round3Summary = p[9],
                    outcome = p[10],
                    ratingDelta = p[11].toInt(),
                    expEarned = p[12].toInt(),
                    avgReactionTimeMs = p[13].toLong(),
                    maxCombo = p[14].toInt(),
                    isRanked = p[15].toInt() == 1,
                    isLiveMatch = p[16].toInt() == 1
                )
            } catch (_: Throwable) {
                null
            }
        }
    }

    companion object {
        private const val KEY_PROFILE = "mindrush_kmp_profile_v1"
        private const val KEY_RECORDS = "mindrush_kmp_records_v1"
        private const val KEY_DAILY = "mindrush_kmp_daily_v1"
        private const val KEY_BATTLES = "mindrush_kmp_battles_v1"
    }
}
