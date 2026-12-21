package com.example

import me.mindrush.model.AnimalGrade
import me.mindrush.model.BotOpponentGenerator
import me.mindrush.model.ChallengerPace
import me.mindrush.model.CognitiveAxis
import me.mindrush.model.CognitiveRadarScores
import me.mindrush.model.DailyQuestEngine
import me.mindrush.model.DailyQuestKind
import me.mindrush.model.MiniGameType
import me.mindrush.model.PuzzleGenerator
import me.mindrush.model.ScoringEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `catalog contains all 50 mini games and 25 animal grades`() {
        assertEquals(50, MiniGameType.entries.size)
        assertEquals(50, MiniGameType.entries.map { it.originalId }.toSet().size)
        assertEquals(12, MiniGameType.DEFAULT_UNLOCKED_IDS.size)
        assertEquals(25, AnimalGrade.entries.size)

        val battleSet = MiniGameType.drawDiverseBattleSet(42L)
        assertEquals(3, battleSet.size)
        assertEquals(3, battleSet.map { it.primaryAxis }.toSet().size)
    }

    @Test
    fun `drawBattleSet pins featured game to round 1 and respects focus axis`() {
        val allIds = MiniGameType.entries.map { it.originalId }.toSet()
        val featured = MiniGameType.REFLECTION
        val featuredSet = MiniGameType.drawBattleSet(seed = 99L, featuredFirstGame = featured, unlockedIds = allIds)
        assertEquals(3, featuredSet.size)
        assertEquals(featured, featuredSet.first())
        assertEquals(3, featuredSet.toSet().size)

        val focusedSet = MiniGameType.drawBattleSet(seed = 123L, focusAxis = CognitiveAxis.MEMORY, unlockedIds = allIds)
        assertEquals(3, focusedSet.size)
        assertEquals(3, focusedSet.toSet().size)
        assertTrue(focusedSet.all { it.primaryAxis == CognitiveAxis.MEMORY || it.secondaryAxis == CognitiveAxis.MEMORY })
    }

    @Test
    fun `challenger pace scales rival strength monotonically`() {
        val baseRadar = CognitiveRadarScores(500, 500, 500, 500, 500, 500)
        val chill = BotOpponentGenerator.createRivalForPlayer(10, 1200, baseRadar, seed = 777L, pace = ChallengerPace.CHILL)
        val balanced = BotOpponentGenerator.createRivalForPlayer(10, 1200, baseRadar, seed = 777L, pace = ChallengerPace.BALANCED)
        val sharp = BotOpponentGenerator.createRivalForPlayer(10, 1200, baseRadar, seed = 777L, pace = ChallengerPace.SHARP)

        assertTrue(chill.grade.gradeIndex <= balanced.grade.gradeIndex)
        assertTrue(balanced.grade.gradeIndex <= sharp.grade.gradeIndex)
        assertTrue(chill.radarScores.averageScore() < balanced.radarScores.averageScore())
        assertTrue(balanced.radarScores.averageScore() < sharp.radarScores.averageScore())
    }

    @Test
    fun `scoring engine applies combo speed bonus and clamps wrong penalty at zero`() {
        val factor = MiniGameType.OPERATIONS.factor
        val fastHit = ScoringEngine.calcPlayerPoint(
            factor = factor,
            isCorrect = true,
            currentScore = 0,
            currentCombo = 5,
            reactionTimeMs = 200L
        )
        assertTrue(fastHit.totalPointDelta > factor.basePoint)
        assertEquals(6, fastHit.newComboCount)

        val missAtZero = ScoringEngine.calcPlayerPoint(
            factor = factor,
            isCorrect = false,
            currentScore = 0,
            currentCombo = 6,
            reactionTimeMs = 500L
        )
        assertEquals(0, missAtZero.totalPointDelta)
        assertEquals(0, missAtZero.newComboCount)
    }

    @Test
    fun `scoring engine protects beginners from harsh penalties and grants warm-up speed grace`() {
        val factor = MiniGameType.OPERATIONS.factor
        val grade0Miss = ScoringEngine.calcPlayerPoint(
            factor = factor,
            isCorrect = false,
            currentScore = 100,
            currentCombo = 4,
            reactionTimeMs = 700L,
            playerGradeIndex = 0
        )
        assertEquals(0, grade0Miss.totalPointDelta)
        assertEquals(0, grade0Miss.newComboCount)

        val grade1Miss = ScoringEngine.calcPlayerPoint(
            factor = factor,
            isCorrect = false,
            currentScore = 100,
            currentCombo = 3,
            reactionTimeMs = 700L,
            playerGradeIndex = 1
        )
        assertEquals(0, grade1Miss.totalPointDelta)

        val grade2Miss = ScoringEngine.calcPlayerPoint(
            factor = factor,
            isCorrect = false,
            currentScore = 100,
            currentCombo = 3,
            reactionTimeMs = 700L,
            playerGradeIndex = 2
        )
        assertEquals(-(factor.basePoint / 2).coerceAtLeast(1), grade2Miss.totalPointDelta)

        val grade3Miss = ScoringEngine.calcPlayerPoint(
            factor = factor,
            isCorrect = false,
            currentScore = 100,
            currentCombo = 3,
            reactionTimeMs = 700L,
            playerGradeIndex = 3
        )
        assertEquals(-factor.basePoint, grade3Miss.totalPointDelta)

        val normalHit = ScoringEngine.calcPlayerPoint(
            factor = factor,
            isCorrect = true,
            currentScore = 0,
            currentCombo = 0,
            reactionTimeMs = 950L,
            playerGradeIndex = 0,
            isWarmUpQuestion = false
        )
        val warmUpHit = ScoringEngine.calcPlayerPoint(
            factor = factor,
            isCorrect = true,
            currentScore = 0,
            currentCombo = 0,
            reactionTimeMs = 950L,
            playerGradeIndex = 0,
            isWarmUpQuestion = true
        )
        assertTrue(warmUpHit.speedBonusPoints >= normalHit.speedBonusPoints)
        assertTrue(warmUpHit.totalPointDelta >= normalHit.totalPointDelta)
    }

    @Test
    fun `daily quests rotate featured axis and streak counts consecutive active days`() {
        val day10Quests = DailyQuestEngine.createQuestsForDay(10L)
        val day11Quests = DailyQuestEngine.createQuestsForDay(11L)
        assertEquals(3, day10Quests.size)
        assertEquals(
            setOf(DailyQuestKind.PLAY_ROUNDS, DailyQuestKind.HIT_COMBO, DailyQuestKind.PLAY_AXIS),
            day10Quests.map { it.kind }.toSet()
        )
        val axis10 = day10Quests.first { it.kind == DailyQuestKind.PLAY_AXIS }.targetAxis
        val axis11 = day11Quests.first { it.kind == DailyQuestKind.PLAY_AXIS }.targetAxis
        assertTrue(axis10 != null && axis11 != null && axis10 != axis11)

        assertEquals(0, DailyQuestEngine.computeDailyStreakDays(emptySet(), todayEpoch = 100L))
        assertEquals(3, DailyQuestEngine.computeDailyStreakDays(setOf(98L, 99L, 100L), todayEpoch = 100L))
        // Yesterday grace: player hasn't played today yet, streak from yesterday stays alive
        assertEquals(2, DailyQuestEngine.computeDailyStreakDays(setOf(98L, 99L), todayEpoch = 100L))
        // Gap breaks streak
        assertEquals(1, DailyQuestEngine.computeDailyStreakDays(setOf(97L, 98L, 100L), todayEpoch = 100L))
        // Missed both today and yesterday resets streak
        assertEquals(0, DailyQuestEngine.computeDailyStreakDays(setOf(97L, 98L), todayEpoch = 100L))
    }

    @Test
    fun `all deterministic puzzle generators produce valid playable puzzles`() {
        val seed = 2026L
        assertEquals(PuzzleGenerator.generateOperationsList(seed, 5), PuzzleGenerator.generateOperationsList(seed, 5))
        assertTrue(PuzzleGenerator.generateFlickQuestions(seed, 10).size == 10)
        assertTrue(PuzzleGenerator.generateSimplicityList(seed, 10).all { it.answer > 0 })
        assertTrue(PuzzleGenerator.generateRpsList(seed, 10).size == 10)
        assertTrue(PuzzleGenerator.generateTouchNumberBoards(seed, false, 4).all { it.tiles.size == it.sortedValues.size })
        assertTrue(PuzzleGenerator.generateTouchNumberBoards(seed, true, 4).all { it.tiles.size == it.sortedValues.size })
        assertTrue(PuzzleGenerator.generateFollowLeaderSequences(seed, 5).all { it.size >= 3 })
        assertTrue(PuzzleGenerator.generateAdditionAddictionList(seed, 5).all { it.tiles.size == 9 })
        assertTrue(PuzzleGenerator.generateMatchingBoards(seed, 5).all { it.items.size == 9 })
        assertTrue(PuzzleGenerator.generateStroopList(seed, 5).size == 5)
        assertTrue(PuzzleGenerator.generateConcentrationBoards(seed, 4).all { it.cards.size % 2 == 0 })
        assertTrue(PuzzleGenerator.generateHighLowSequence(seed, 10).size == 10)
        assertTrue(PuzzleGenerator.generateBirdWatchingList(seed, 5).all { it.correctCount in it.choices })
        assertTrue(PuzzleGenerator.generateAdditionLinkBoards(seed, 5).all { it.numbers.size == 9 })
        assertTrue(PuzzleGenerator.generateReflectionPuzzles(seed, 25).all { it.exitSlot in 0 until 16 && it.exitSlot != it.entrySlot })
        assertTrue(PuzzleGenerator.generateTapColorBoards(seed, 5).all { it.boardColors.size == 9 })
        assertTrue(PuzzleGenerator.generateRainfallLanes(seed, 10).all { it in 0..3 })
        assertTrue(PuzzleGenerator.generatePathSafetyBoards(seed, 5).all { 0 !in it.hazards && 15 !in it.hazards })
        assertTrue(PuzzleGenerator.generateRapidSortRound(seed).cards.size == 60)
        assertTrue(PuzzleGenerator.generateQuickEyeList(seed, 5).all { it.targetSymbol in it.choices })
        assertTrue(PuzzleGenerator.generateWeathercastList(seed, 5).all { it.regionWeathers.size == 4 })
        assertTrue(PuzzleGenerator.generateSpinningBlockList(seed, 5).all { it.initialLitCells.size == it.rotatedTargetCells.size })
        assertTrue(PuzzleGenerator.generateGearTrainList(seed, 5).all { it.gearCount >= 3 })
        assertTrue(PuzzleGenerator.generateCardCalcList(seed, 5).all { it.totalSum in it.choices })
        assertTrue(PuzzleGenerator.generateMake10Boards(seed, 5).all { it.tiles.size == 9 })
        assertTrue(PuzzleGenerator.generateBreakBlockTargets(seed, 5).all { it >= 3 })
        assertTrue(PuzzleGenerator.generateHexaChainList(seed, 5).all { it.hexSymbols.size == 7 && it.targetChainSymbols.size == 3 })
        assertTrue(PuzzleGenerator.generateColorSwitchList(seed, 5).all { it.targetColorIndex in it.cycleOrder })
        assertTrue(PuzzleGenerator.generateMissingPiecesList(seed, 5).all { it.options[it.correctOptionIndex] == it.cutoutMask })
    }

    @Test
    fun `competitive ranks span 8 progressive tiers from Bronze to Conqueror`() {
        val tiers = AnimalGrade.entries.map { it.tierGroupName }.distinct()
        assertEquals(
            listOf("Bronze", "Silver", "Gold", "Platinum", "Diamond", "Crown", "Ace", "Conqueror"),
            tiers
        )
        assertEquals(0, AnimalGrade.GRADE0.tierGroupIndex)
        assertEquals("Bronze I", AnimalGrade.GRADE0.animalName)
        assertEquals(7, AnimalGrade.GRADE24.tierGroupIndex)
        assertEquals("Conqueror", AnimalGrade.GRADE24.animalName)
        assertTrue(AnimalGrade.entries.zipWithNext().all { (a, b) ->
            a.tierGroupIndex <= b.tierGroupIndex && a.requiredExp < b.requiredExp
        })
    }
}
