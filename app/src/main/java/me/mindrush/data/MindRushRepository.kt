package me.mindrush.data

import kotlinx.coroutines.flow.Flow
import me.mindrush.data.local.BattleHistoryEntity
import me.mindrush.data.local.DailyActivityEntity
import me.mindrush.data.local.GameRecordEntity
import me.mindrush.data.local.MindRushDao
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.data.local.SoloHistoryEntity
import me.mindrush.model.AnimalGrade
import me.mindrush.model.CognitiveAxis
import me.mindrush.model.MiniGameType
import me.mindrush.model.RoundTelemetry
import java.util.Calendar
import kotlin.math.max

class MindRushRepository(private val dao: MindRushDao) {

    companion object {
        const val DAILY_COMPLETION_BONUS_XP = 150

        fun currentLocalDayEpochAndWeekday(): Pair<Long, Int> {
            val cal = Calendar.getInstance()
            val dayEpoch = (cal.timeInMillis + cal.timeZone.getOffset(cal.timeInMillis)) / (24L * 60L * 60L * 1000L)
            // Calendar.MONDAY = 2 .. Calendar.SATURDAY = 7, Calendar.SUNDAY = 1 -> map to 0=Mon .. 6=Sun
            val dow = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                else -> 6
            }
            return dayEpoch to dow
        }
    }

    val playerProfileFlow: Flow<PlayerProfileEntity?> = dao.observeProfile()
    val gameRecordsFlow: Flow<List<GameRecordEntity>> = dao.observeGameRecords()
    val dailyActivityFlow: Flow<List<DailyActivityEntity>> = dao.observeDailyActivity()
    val soloHistoryFlow: Flow<List<SoloHistoryEntity>> = dao.observeSoloHistory()
    val battleHistoryFlow: Flow<List<BattleHistoryEntity>> = dao.observeBattleHistory()

    suspend fun ensureInitialized(): PlayerProfileEntity {
        val existing = dao.getProfileOnce()
        if (existing != null) return existing
        val initial = PlayerProfileEntity()
        dao.upsertProfile(initial)
        return initial
    }

    suspend fun resetAllProgress() {
        val current = dao.getProfileOnce()
        dao.clearGameRecords()
        dao.clearDailyActivity()
        dao.clearSoloHistory()
        dao.clearBattleHistory()
        dao.upsertProfile(
            PlayerProfileEntity(
                name = current?.name ?: "Challenger",
                avatarColorIndex = current?.avatarColorIndex ?: 0,
                hasCompletedOnboarding = true,
                colorblindMode = current?.colorblindMode ?: false
            )
        )
    }

    suspend fun completeOnboarding(
        playerName: String,
        avatarColorIndex: Int,
        colorblindMode: Boolean
    ) {
        val current = ensureInitialized()
        dao.upsertProfile(
            current.copy(
                name = playerName.trim().ifEmpty { "Challenger" },
                avatarColorIndex = avatarColorIndex.coerceIn(0, 4),
                colorblindMode = colorblindMode,
                hasCompletedOnboarding = true
            )
        )
    }

    suspend fun toggleGameFavorite(gameId: Int): Boolean {
        val existing = dao.getGameRecordOnce(gameId) ?: GameRecordEntity(gameId = gameId)
        val next = !existing.isFavorite
        dao.upsertGameRecord(existing.copy(isFavorite = next))
        return next
    }

    suspend fun updatePlayerIdentity(
        name: String,
        avatarColorIndex: Int,
        colorblindMode: Boolean
    ) {
        val current = ensureInitialized()
        dao.upsertProfile(
            current.copy(
                name = name.trim().ifEmpty { "Challenger" },
                avatarColorIndex = avatarColorIndex.coerceIn(0, 4),
                colorblindMode = colorblindMode
            )
        )
    }

    suspend fun toggleColorblindMode(): Boolean {
        val current = ensureInitialized()
        val next = !current.colorblindMode
        dao.upsertProfile(current.copy(colorblindMode = next))
        return next
    }

    private suspend fun logDailyActivity(scoreDelta: Int, expDelta: Int) {
        val (dayEpoch, dow) = currentLocalDayEpochAndWeekday()
        val existing = dao.getDailyActivityOnce(dayEpoch)
            ?: DailyActivityEntity(dayEpoch = dayEpoch, dayOfWeekIndex = dow)
        dao.upsertDailyActivity(
            existing.copy(
                sessionsPlayed = existing.sessionsPlayed + 1,
                totalScore = existing.totalScore + scoreDelta,
                expEarned = existing.expEarned + expDelta
            )
        )
    }

    private fun blendAxis(oldVal: Int, target: Int, weight: Float = 0.24f): Int {
        if (oldVal <= 0) return target.coerceIn(220, 999)
        return ((oldVal * (1f - weight)) + (target * weight)).toInt().coerceIn(220, 999)
    }

    private fun applyRoundToRadar(
        profile: PlayerProfileEntity,
        round: RoundTelemetry
    ): PlayerProfileEntity {
        val perfTarget = (280 + round.playerScore * 2.4f + round.speedBonusTotal * 4f)
            .toInt().coerceIn(240, 995)
        val accTarget = (260 + round.accuracyPercent * 7.0f).toInt().coerceIn(240, 999)

        var spd = profile.speedScore
        var jdg = profile.judgmentScore
        var calc = profile.calculationScore
        var acc = profile.accuracyScore
        var obs = profile.observationScore
        var mem = profile.memoryScore

        fun boost(axis: CognitiveAxis, target: Int, weight: Float) {
            when (axis) {
                CognitiveAxis.SPEED -> spd = blendAxis(spd, target, weight)
                CognitiveAxis.JUDGMENT -> jdg = blendAxis(jdg, target, weight)
                CognitiveAxis.CALCULATION -> calc = blendAxis(calc, target, weight)
                CognitiveAxis.ACCURACY -> acc = blendAxis(acc, target, weight)
                CognitiveAxis.OBSERVATION -> obs = blendAxis(obs, target, weight)
                CognitiveAxis.MEMORY -> mem = blendAxis(mem, target, weight)
            }
        }

        boost(round.gameType.primaryAxis, perfTarget, 0.26f)
        boost(round.gameType.secondaryAxis, perfTarget, 0.16f)
        acc = blendAxis(acc, accTarget, 0.15f)

        return profile.copy(
            speedScore = spd,
            judgmentScore = jdg,
            calculationScore = calc,
            accuracyScore = acc,
            observationScore = obs,
            memoryScore = mem
        )
    }

    private suspend fun recordGameScore(round: RoundTelemetry): Int {
        val gameId = round.gameType.originalId
        val existing = dao.getGameRecordOnce(gameId) ?: GameRecordEntity(gameId = gameId)
        val prevBest = existing.bestScore
        dao.upsertGameRecord(
            existing.copy(
                bestScore = max(prevBest, round.playerScore),
                timesPlayed = existing.timesPlayed + 1
            )
        )
        dao.insertSoloHistory(
            SoloHistoryEntity(
                gameId = gameId,
                score = round.playerScore,
                accuracyPercent = round.accuracyPercent,
                avgReactionTimeMs = round.avgReactionTimeMs
            )
        )
        return prevBest
    }

    suspend fun recordBattleSettlement(
        rivalName: String,
        rivalCountry: String,
        rivalGradeIndex: Int,
        rounds: List<RoundTelemetry>,
        isStandardChallenge: Boolean,
        isDailySeedChallenge: Boolean = false
    ): BattleSettlementResult {
        var current = ensureInitialized()
        val playerTotal = rounds.sumOf { it.playerScore }
        val rivalTotal = rounds.sumOf { it.rivalScore }

        val outcome = when {
            playerTotal > rivalTotal -> "WIN"
            playerTotal < rivalTotal -> "LOSE"
            else -> "DRAW"
        }

        // Local calendar day epoch (fixes UTC mismatch bug for players outside UTC)
        val (todayLocalDay, _) = currentLocalDayEpochAndWeekday()
        val isFirstDailyCompletionToday = isDailySeedChallenge && current.lastDailySeedDay != todayLocalDay

        val baseExp = when (outcome) {
            "WIN" -> if (isStandardChallenge) 130 else 90
            "DRAW" -> if (isStandardChallenge) 75 else 55
            else -> if (isStandardChallenge) 45 else 35
        }
        val dailyBonusXp = if (isFirstDailyCompletionToday) DAILY_COMPLETION_BONUS_XP else 0
        val expEarned = baseExp + dailyBonusXp

        val newExp = current.experience + expEarned
        var targetGradeIndex = current.gradeIndex
        for (grade in AnimalGrade.entries) {
            if (grade.gradeIndex > targetGradeIndex && newExp >= grade.requiredExp) {
                targetGradeIndex = grade.gradeIndex
            }
        }
        val promotedGrade = targetGradeIndex > current.gradeIndex
        val oldGrade = AnimalGrade.fromIndex(current.gradeIndex)

        for (r in rounds) {
            current = applyRoundToRadar(current, r)
            recordGameScore(r)
        }

        val nextWinStreak = when (outcome) {
            "WIN" -> current.winStreak + 1
            "LOSE" -> 0
            else -> current.winStreak
        }

        val updatedProfile = current.copy(
            gradeIndex = targetGradeIndex,
            experience = newExp,
            wins = current.wins + if (outcome == "WIN") 1 else 0,
            losses = current.losses + if (outcome == "LOSE") 1 else 0,
            draws = current.draws + if (outcome == "DRAW") 1 else 0,
            winStreak = nextWinStreak,
            bestWinStreak = max(current.bestWinStreak, nextWinStreak),
            lastDailySeedDay = if (isDailySeedChallenge) todayLocalDay else current.lastDailySeedDay,
            bestDailyChallengeScore = if (isDailySeedChallenge) {
                if (current.lastDailySeedDay == todayLocalDay) {
                    max(current.bestDailyChallengeScore, playerTotal)
                } else {
                    playerTotal
                }
            } else {
                current.bestDailyChallengeScore
            }
        )
        dao.upsertProfile(updatedProfile)
        logDailyActivity(scoreDelta = playerTotal, expDelta = expEarned)

        val avgReaction = rounds.map { it.avgReactionTimeMs }.filter { it > 0 }.average().let {
            if (it.isNaN()) 0L else it.toLong()
        }
        val maxCombo = rounds.maxOfOrNull { it.maxCombo } ?: 0

        dao.insertBattleHistory(
            BattleHistoryEntity(
                rivalName = rivalName,
                rivalCountry = rivalCountry,
                rivalGradeIndex = rivalGradeIndex,
                playerTotalScore = playerTotal,
                rivalTotalScore = rivalTotal,
                round1Summary = rounds.getOrNull(0)?.let { "${it.gameType.title}: ${it.playerScore} vs ${it.rivalScore}" } ?: "",
                round2Summary = rounds.getOrNull(1)?.let { "${it.gameType.title}: ${it.playerScore} vs ${it.rivalScore}" } ?: "",
                round3Summary = rounds.getOrNull(2)?.let { "${it.gameType.title}: ${it.playerScore} vs ${it.rivalScore}" } ?: "",
                outcome = outcome,
                ratingDelta = 0,
                expEarned = expEarned,
                avgReactionTimeMs = avgReaction,
                maxCombo = maxCombo,
                isRanked = isStandardChallenge
            )
        )

        return BattleSettlementResult(
            outcome = outcome,
            playerTotalScore = playerTotal,
            rivalTotalScore = rivalTotal,
            expEarned = expEarned,
            dailyBonusXp = dailyBonusXp,
            oldGrade = oldGrade,
            newGrade = AnimalGrade.fromIndex(targetGradeIndex),
            promotedGrade = promotedGrade,
            avgReactionTimeMs = avgReaction,
            maxCombo = maxCombo
        )
    }

    suspend fun recordSoloTrainingResult(telemetry: RoundTelemetry): SoloSettlementResult {
        var current = ensureInitialized()
        val oldBest = recordGameScore(telemetry)
        val isNewRecord = telemetry.playerScore > oldBest
        val tierBonus = when {
            telemetry.playerScore >= 220 -> 50
            telemetry.playerScore >= 175 -> 40
            telemetry.playerScore >= 130 -> 30
            telemetry.playerScore >= 85 -> 20
            else -> 10
        }
        val expGain = 35 + tierBonus

        current = applyRoundToRadar(current, telemetry)
        val newExp = current.experience + expGain
        var targetGradeIndex = current.gradeIndex
        for (grade in AnimalGrade.entries) {
            if (grade.gradeIndex > targetGradeIndex && newExp >= grade.requiredExp) {
                targetGradeIndex = grade.gradeIndex
            }
        }

        dao.upsertProfile(
            current.copy(
                gradeIndex = targetGradeIndex,
                experience = newExp
            )
        )
        logDailyActivity(scoreDelta = telemetry.playerScore, expDelta = expGain)

        return SoloSettlementResult(
            gameType = telemetry.gameType,
            score = telemetry.playerScore,
            previousBest = oldBest,
            isNewRecord = isNewRecord,
            expEarned = expGain
        )
    }

    suspend fun evaluateForceGradeUpExam(rounds: List<RoundTelemetry>): ForceGradeUpExamResult {
        var current = ensureInitialized()
        val nextGradeIndex = (current.gradeIndex + 1).coerceAtMost(AnimalGrade.entries.lastIndex)
        val nextGrade = AnimalGrade.fromIndex(nextGradeIndex)
        val totalScore = rounds.sumOf { it.playerScore }
        val targetScore = nextGrade.examTargetTotalScore
        val passed = totalScore >= targetScore

        for (r in rounds) {
            current = applyRoundToRadar(current, r)
            recordGameScore(r)
        }

        val expEarned = if (passed && current.gradeIndex < AnimalGrade.entries.lastIndex) 200 else 50
        if (passed && current.gradeIndex < AnimalGrade.entries.lastIndex) {
            val newExp = max(current.experience + expEarned, nextGrade.requiredExp)
            dao.upsertProfile(
                current.copy(
                    gradeIndex = nextGradeIndex,
                    experience = newExp
                )
            )
        } else {
            dao.upsertProfile(
                current.copy(
                    experience = current.experience + expEarned
                )
            )
        }
        logDailyActivity(scoreDelta = totalScore, expDelta = expEarned)

        return ForceGradeUpExamResult(
            passed = passed,
            totalScore = totalScore,
            requiredScore = targetScore,
            oldGrade = AnimalGrade.fromIndex(current.gradeIndex),
            targetGrade = nextGrade,
            expEarned = expEarned
        )
    }
}

data class BattleSettlementResult(
    val outcome: String,
    val playerTotalScore: Int,
    val rivalTotalScore: Int,
    val expEarned: Int,
    val dailyBonusXp: Int,
    val oldGrade: AnimalGrade,
    val newGrade: AnimalGrade,
    val promotedGrade: Boolean,
    val avgReactionTimeMs: Long,
    val maxCombo: Int
)

data class SoloSettlementResult(
    val gameType: MiniGameType,
    val score: Int,
    val previousBest: Int,
    val isNewRecord: Boolean,
    val expEarned: Int
)

data class ForceGradeUpExamResult(
    val passed: Boolean,
    val totalScore: Int,
    val requiredScore: Int,
    val oldGrade: AnimalGrade,
    val targetGrade: AnimalGrade,
    val expEarned: Int
)
