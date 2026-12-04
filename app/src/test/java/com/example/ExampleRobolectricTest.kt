package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import me.mindrush.R
import me.mindrush.model.AnimalGrade
import me.mindrush.model.MiniGameType
import me.mindrush.model.PuzzleGenerator
import me.mindrush.model.ScoringEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read Mind Rush app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Mind Rush", appName)
    }

    @Test
    fun `catalog contains all 30 mini games and 25 animal grades`() {
        assertEquals(30, MiniGameType.entries.size)
        assertEquals(30, MiniGameType.entries.map { it.originalId }.toSet().size)
        assertEquals(25, AnimalGrade.entries.size)

        val battleSet = MiniGameType.drawDiverseBattleSet(42L)
        assertEquals(3, battleSet.size)
        assertEquals(3, battleSet.map { it.primaryAxis }.toSet().size)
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
        assertTrue(PuzzleGenerator.generateReflectionPuzzles(seed, 5).all { it.exitSlot in 0 until 16 })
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
}
