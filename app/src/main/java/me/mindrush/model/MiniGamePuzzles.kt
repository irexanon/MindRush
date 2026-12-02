package me.mindrush.model

import kotlin.math.abs
import kotlin.random.Random

// =====================================================================
// DETERMINISTIC PUZZLE MODELS & GENERATORS FOR ALL 30 MINDRUSH GAMES
// =====================================================================

// ID 0: Operations
data class OperationsQuestion(
    val displayPrompt: String,
    val choices: List<String>,
    val correctChoiceIndex: Int
)

// ID 1: Flick Master
enum class FlickDirection(val label: String, val arrowSymbol: String, val degrees: Float) {
    UP("UP", "↑", 0f),
    RIGHT("RIGHT", "→", 90f),
    DOWN("DOWN", "↓", 180f),
    LEFT("LEFT", "←", 270f);

    fun opposite(): FlickDirection = when (this) {
        UP -> DOWN
        RIGHT -> LEFT
        DOWN -> UP
        LEFT -> RIGHT
    }
}

data class FlickQuestion(
    val displayedDirection: FlickDirection,
    val isReverseRed: Boolean
) {
    val expectedDirection: FlickDirection
        get() = if (isReverseRed) displayedDirection.opposite() else displayedDirection
}

// ID 2: Simplicity
data class SimplicityQuestion(
    val expression: String,
    val answer: Int
)

// ID 3: Reverse RPS
enum class RpsHand(val label: String, val emoji: String) {
    ROCK("Rock", "✊"),
    PAPER("Paper", "✋"),
    SCISSORS("Scissors", "✌️");

    fun winnerAgainst(): RpsHand = when (this) {
        ROCK -> PAPER
        PAPER -> SCISSORS
        SCISSORS -> ROCK
    }

    fun loserAgainst(): RpsHand = when (this) {
        ROCK -> SCISSORS
        PAPER -> ROCK
        SCISSORS -> PAPER
    }
}

enum class RpsCondition(val label: String, val marker: String) {
    WIN("WIN AGAINST", "●"),
    LOSE("LOSE AGAINST", "▲"),
    DRAW("DRAW WITH", "◆")
}

data class RpsQuestion(
    val opponentHand: RpsHand,
    val condition: RpsCondition
) {
    val expectedHand: RpsHand
        get() = when (condition) {
            RpsCondition.WIN -> opponentHand.winnerAgainst()
            RpsCondition.LOSE -> opponentHand.loserAgainst()
            RpsCondition.DRAW -> opponentHand
        }
}

// ID 4 & ID 18: Touch The Number & Touch The Number+
data class NumberTileItem(
    val label: String,
    val numericValue: Int
)

data class TouchNumberBoard(
    val gridDim: Int,
    val tiles: List<NumberTileItem>,
    val sortedValues: List<Int>
)

// ID 6: Addition Addiction
data class AdditionAddictionPuzzle(
    val targetSum: Int,
    val tiles: List<Int>
)

// ID 7: Matching
data class MatchingSymbol(
    val symbolId: Int,
    val glyph: String,
    val colorIndex: Int
)

data class MatchingBoard(
    val items: List<MatchingSymbol>,
    val duplicateSymbolId: Int
)

// ID 8: Color of Deception (Stroop)
data class StroopQuestion(
    val wordText: String,
    val inkColorIndex: Int, // 0=Coral/Red, 1=Sky/Blue, 2=Mint/Green, 3=Gold/Yellow
    val isMatch: Boolean
)

// ID 9: Concentration
data class ConcentrationBoard(
    val cols: Int,
    val cards: List<Int> // pair IDs
)

// ID 11: Bird Watching
data class BirdEntity(
    val colorIndex: Int, // 0..3
    val xFraction: Float,
    val yFraction: Float,
    val facingRight: Boolean
)

data class BirdWatchingPuzzle(
    val targetColorIndex: Int,
    val birds: List<BirdEntity>,
    val choices: List<Int>,
    val correctCount: Int
)

// ID 12: Addition Link
data class AdditionLinkBoard(
    val gridDim: Int,
    val numbers: List<Int>,
    val targetSum: Int,
    val hintPath: List<Int>
)

// ID 13: Reflection (Laser Mirror Grid)
// Mirror types: 0 = empty, 1 = '/' (SW-NE), 2 = '\' (NW-SE)
// Perimeter slot indices for 4x4 grid (0..15):
// Top: 0..3 (left->right), Right: 4..7 (top->bottom), Bottom: 8..11 (right->left), Left: 12..15 (bottom->top)
data class ReflectionPuzzle(
    val gridDim: Int,
    val mirrors: List<Int>, // size = gridDim * gridDim
    val entrySlot: Int,
    val exitSlot: Int
)

// ID 15: Tap the Color
data class TapColorBoard(
    val targetOrder: List<Int>, // color indices 0..3
    val boardColors: List<Int>  // 9 tiles
)

// ID 17: Path to Safety
data class PathSafetyBoard(
    val gridDim: Int,
    val startIndex: Int,
    val goalIndex: Int,
    val hazards: Set<Int>
)

// ID 19: Rapid Sorting
data class RapidSortCard(
    val value: String,
    val isLeftSide: Boolean
)

data class RapidSortRound(
    val leftAnchors: List<String>,
    val rightAnchors: List<String>,
    val cards: List<RapidSortCard>
)

// ID 20: Quick Eye
data class QuickEyePuzzle(
    val targetSymbol: String,
    val choices: List<String>,
    val speedDurationMs: Int
)

// ID 21: Weathercast
enum class WeatherType(val label: String, val iconChar: String) {
    SUNNY("Sunny", "☀"),
    RAINY("Rain", "☂"),
    CLOUDY("Cloud", "☁"),
    SNOWY("Snow", "❄"),
    STORM("Storm", "⚡")
}

data class WeathercastPuzzle(
    val regionWeathers: List<WeatherType>, // 4 regions (NW, NE, SW, SE)
    val askRegionIndex: Int
)

// ID 22: Spinning Block
data class SpinningBlockPuzzle(
    val gridDim: Int,
    val initialLitCells: Set<Int>,
    val rotations90Cw: Int, // 1, 2, or 3
    val rotatedTargetCells: Set<Int>
)

// ID 23: Drive The Gear
data class GearTrainPuzzle(
    val gearCount: Int,
    val driveClockwise: Boolean,
    val beltLinkAfterIndex: Int?, // if non-null, gear i -> i+1 connected by open belt (same direction) instead of mesh (reverses)
    val targetIsClockwise: Boolean
)

// ID 24: Card Calculations
data class CardCalcPuzzle(
    val slotCount: Int,
    val flippedCards: List<Pair<Int, Int>>, // (slotIndex, value)
    val totalSum: Int,
    val choices: List<Int>
)

// ID 25: Make10
data class Make10Board(
    val tiles: List<Int> // 9 tiles guaranteed to contain multiple sum=10 pairs
)

// ID 27: Hexa-Chain
data class HexaChainPuzzle(
    val hexSymbols: List<Int>, // 7 hex tiles (0=center, 1..6 ring around center)
    val targetChainSymbols: List<Int> // length 3 sequence guaranteed to exist on adjacent hexes
)

// ID 28: Color Switch
data class ColorSwitchPuzzle(
    val targetColorIndex: Int,
    val cycleOrder: List<Int>,
    val stepDurationMs: Int
)

// ID 30: Missing Pieces
data class MissingPiecesPuzzle(
    val cutoutMask: List<Boolean>, // 3x3 binary shape grid (true = cutout cell)
    val options: List<List<Boolean>>, // 4 candidate 3x3 pieces
    val correctOptionIndex: Int
)

object PuzzleGenerator {

    fun generateOperationsList(seed: Long, count: Int = 45): List<OperationsQuestion> {
        val rng = Random(seed)
        val operatorSymbols = listOf("+", "−", "×", "÷")
        return List(count) { idx ->
            val mode = if (idx < 4) 0 else rng.nextInt(3)
            when (mode) {
                0 -> {
                    val opIdx = rng.nextInt(4)
                    val (a, b, c) = when (opIdx) {
                        0 -> {
                            var x = rng.nextInt(2, 16 + idx / 2)
                            var y = rng.nextInt(2, 16 + idx / 2)
                            if (x == 2 && y == 2) x = 3
                            Triple(x, y, x + y)
                        }
                        1 -> {
                            var y = rng.nextInt(2, 14 + idx / 2)
                            var diff = rng.nextInt(2, 15)
                            if (y == 2 && diff == 2) diff = 3
                            Triple(y + diff, y, diff)
                        }
                        2 -> {
                            var x = rng.nextInt(2, 10)
                            var y = rng.nextInt(2, 10)
                            if (x == 2 && y == 2) x = 3
                            Triple(x, y, x * y)
                        }
                        else -> {
                            var y = rng.nextInt(2, 10)
                            var quot = rng.nextInt(2, 10)
                            if (y == 2 && quot == 2) quot = 3
                            Triple(y * quot, y, quot)
                        }
                    }
                    OperationsQuestion("$a  [ ? ]  $b  =  $c", operatorSymbols, opIdx)
                }
                1 -> {
                    val a = rng.nextInt(3, 12)
                    val b = rng.nextInt(2, 9)
                    val c = rng.nextInt(2, 9)
                    val opIdx = rng.nextInt(3)
                    val result = when (opIdx) {
                        0 -> (a + b) + c
                        1 -> (a + b) - c
                        else -> (a + b) * c
                    }
                    val promptPrefix = if (opIdx == 2) "($a + $b)" else "$a + $b"
                    OperationsQuestion("$promptPrefix  [ ? ]  $c  =  $result", operatorSymbols, opIdx)
                }
                else -> {
                    val opIdx = rng.nextInt(3)
                    val (a, b, ans) = when (opIdx) {
                        0 -> {
                            val x = rng.nextInt(4, 24)
                            val y = rng.nextInt(3, 19)
                            Triple(x, y, x + y)
                        }
                        1 -> {
                            val y = rng.nextInt(3, 16)
                            val d = rng.nextInt(2, 18)
                            Triple(y + d, y, d)
                        }
                        else -> {
                            val x = rng.nextInt(2, 10)
                            val y = rng.nextInt(3, 10)
                            Triple(x, y, x * y)
                        }
                    }
                    val opChar = operatorSymbols[opIdx]
                    val distractors = mutableSetOf(ans)
                    while (distractors.size < 4) {
                        distractors.add((ans + rng.nextInt(-5, 6)).coerceAtLeast(1))
                    }
                    val shuffled = distractors.toList().shuffled(rng)
                    OperationsQuestion("$a  $opChar  $b  =  ?", shuffled.map { it.toString() }, shuffled.indexOf(ans))
                }
            }
        }
    }

    fun generateFlickQuestions(seed: Long, count: Int = 60): List<FlickQuestion> {
        val rng = Random(seed)
        val dirs = FlickDirection.entries
        return List(count) { idx ->
            val dir = dirs[rng.nextInt(dirs.size)]
            val isReverse = if (idx < 2) false else rng.nextFloat() < 0.48f
            FlickQuestion(dir, isReverse)
        }
    }

    fun generateSimplicityList(seed: Long, count: Int = 45): List<SimplicityQuestion> {
        val rng = Random(seed)
        return List(count) { idx ->
            val op = if (idx < 5) rng.nextInt(2) else rng.nextInt(3)
            when (op) {
                0 -> {
                    val a = rng.nextInt(1, if (idx < 6) 7 else 15)
                    val b = rng.nextInt(1, if (idx < 6) 6 else 14)
                    SimplicityQuestion("$a + $b", a + b)
                }
                1 -> {
                    val b = rng.nextInt(1, 10)
                    val ans = rng.nextInt(1, if (idx < 6) 9 else 18)
                    SimplicityQuestion("${b + ans} − $b", ans)
                }
                else -> {
                    val a = rng.nextInt(2, 9)
                    val b = rng.nextInt(2, 9)
                    SimplicityQuestion("$a × $b", a * b)
                }
            }
        }
    }

    fun generateRpsList(seed: Long, count: Int = 55): List<RpsQuestion> {
        val rng = Random(seed)
        val hands = RpsHand.entries
        return List(count) { idx ->
            val hand = hands[rng.nextInt(hands.size)]
            val cond = when {
                idx < 2 -> RpsCondition.WIN
                idx < 6 -> if (rng.nextBoolean()) RpsCondition.WIN else RpsCondition.LOSE
                else -> RpsCondition.entries[rng.nextInt(3)]
            }
            RpsQuestion(hand, cond)
        }
    }

    fun generateTouchNumberBoards(seed: Long, plusMode: Boolean, count: Int = 15): List<TouchNumberBoard> {
        val rng = Random(seed)
        return List(count) { level ->
            val dim = if (!plusMode && level >= 3) 4 else 3
            val total = dim * dim
            if (!plusMode) {
                val nums = (1..total).toList().shuffled(rng)
                TouchNumberBoard(
                    gridDim = dim,
                    tiles = nums.map { NumberTileItem(it.toString(), it) },
                    sortedValues = (1..total).toList()
                )
            } else {
                // Distinct values including negatives and simple expressions
                val values = mutableSetOf<Int>()
                while (values.size < total) {
                    values.add(rng.nextInt(-6, 18))
                }
                val sorted = values.sorted()
                val tiles = values.toList().shuffled(rng).map { v ->
                    val label = when {
                        v < 0 -> v.toString()
                        rng.nextFloat() < 0.42f && v >= 4 -> {
                            val split = rng.nextInt(1, v)
                            "$split+${v - split}"
                        }
                        rng.nextFloat() < 0.35f && v in 2..12 -> {
                            val add = rng.nextInt(2, 7)
                            "${v + add}−$add"
                        }
                        else -> v.toString()
                    }
                    NumberTileItem(label, v)
                }
                TouchNumberBoard(dim, tiles, sorted)
            }
        }
    }

    fun generateFollowLeaderSequences(seed: Long, count: Int = 20): List<List<Int>> {
        val rng = Random(seed)
        return List(count) { levelIndex ->
            val seqLength = (3 + (levelIndex / 2)).coerceAtMost(7)
            val available = (0 until 9).toMutableList()
            val sequence = mutableListOf<Int>()
            repeat(seqLength) {
                if (available.isEmpty()) available.addAll(0 until 9)
                sequence.add(available.removeAt(rng.nextInt(available.size)))
            }
            sequence
        }
    }

    fun generateAdditionAddictionList(seed: Long, count: Int = 30): List<AdditionAddictionPuzzle> {
        val rng = Random(seed)
        return List(count) { idx ->
            val pickCount = if (idx < 4) 2 else if (rng.nextBoolean()) 2 else 3
            val tiles = MutableList(9) { rng.nextInt(1, 10) }
            val chosenIndices = (0 until 9).shuffled(rng).take(pickCount)
            val target = chosenIndices.sumOf { tiles[it] }
            AdditionAddictionPuzzle(target, tiles)
        }
    }

    fun generateMatchingBoards(seed: Long, count: Int = 30): List<MatchingBoard> {
        val rng = Random(seed)
        val glyphs = listOf("★", "▲", "●", "◆", "✚", "❖", "⬢", "■", "☀", "⚡", "✿", "♥")
        val palette = (0 until 12).map { id -> MatchingSymbol(id, glyphs[id % glyphs.size], id % 4) }
        return List(count) {
            val chosen = palette.shuffled(rng).take(8)
            val dup = chosen.first()
            val full = (chosen + dup).shuffled(rng)
            MatchingBoard(full, dup.symbolId)
        }
    }

    fun generateStroopList(seed: Long, count: Int = 55): List<StroopQuestion> {
        val rng = Random(seed)
        val names = listOf("CORAL", "SKY", "MINT", "GOLD")
        return List(count) { idx ->
            val wordIdx = rng.nextInt(4)
            val shouldMatch = if (idx < 2) true else rng.nextBoolean()
            val inkIdx = if (shouldMatch) wordIdx else (wordIdx + rng.nextInt(1, 4)) % 4
            StroopQuestion(names[wordIdx], inkIdx, shouldMatch)
        }
    }

    fun generateConcentrationBoards(seed: Long, count: Int = 12): List<ConcentrationBoard> {
        val rng = Random(seed)
        return List(count) { idx ->
            val pairs = if (idx == 0) 3 else 4
            val cols = if (pairs == 3) 3 else 4
            val cards = ((0 until pairs) + (0 until pairs)).shuffled(rng)
            ConcentrationBoard(cols, cards)
        }
    }

    fun generateHighLowSequence(seed: Long, count: Int = 65): List<Int> {
        val rng = Random(seed)
        val result = mutableListOf(rng.nextInt(10, 45))
        while (result.size < count) {
            val prev = result.last()
            var next = rng.nextInt(1, 60)
            if (next == prev) next = if (prev < 55) prev + 3 else prev - 3
            result.add(next)
        }
        return result
    }

    fun generateBirdWatchingList(seed: Long, count: Int = 30): List<BirdWatchingPuzzle> {
        val rng = Random(seed)
        return List(count) { idx ->
            val totalBirds = (7 + (idx / 3)).coerceAtMost(13)
            val targetColor = rng.nextInt(4)
            val birds = mutableListOf<BirdEntity>()
            val slots = (0 until 16).shuffled(rng).take(totalBirds)
            for (slot in slots) {
                val r = slot / 4
                val c = slot % 4
                val color = if (rng.nextFloat() < 0.36f) targetColor else rng.nextInt(4)
                birds.add(
                    BirdEntity(
                        colorIndex = color,
                        xFraction = (c + 0.5f) / 4f + rng.nextFloat() * 0.08f - 0.04f,
                        yFraction = (r + 0.5f) / 4f + rng.nextFloat() * 0.08f - 0.04f,
                        facingRight = rng.nextBoolean()
                    )
                )
            }
            // Ensure at least 2 target birds
            if (birds.count { it.colorIndex == targetColor } < 2) {
                birds[0] = birds[0].copy(colorIndex = targetColor)
                birds[1] = birds[1].copy(colorIndex = targetColor)
            }
            val correct = birds.count { it.colorIndex == targetColor }
            val choicesSet = mutableSetOf(correct)
            while (choicesSet.size < 4) {
                choicesSet.add((correct + rng.nextInt(-2, 4)).coerceAtLeast(1))
            }
            BirdWatchingPuzzle(targetColor, birds, choicesSet.sorted(), correct)
        }
    }

    fun generateAdditionLinkBoards(seed: Long, count: Int = 25): List<AdditionLinkBoard> {
        val rng = Random(seed)
        val dim = 3
        return List(count) { idx ->
            val nums = List(dim * dim) { rng.nextInt(1, 9) }
            val pathLen = if (idx < 3) 2 else 3
            val path = mutableListOf(rng.nextInt(dim * dim))
            repeat(pathLen - 1) {
                val cur = path.last()
                val r = cur / dim
                val c = cur % dim
                val neighbors = listOfNotNull(
                    if (r > 0) (r - 1) * dim + c else null,
                    if (r < dim - 1) (r + 1) * dim + c else null,
                    if (c > 0) r * dim + (c - 1) else null,
                    if (c < dim - 1) r * dim + (c + 1) else null
                ).filter { it !in path }
                if (neighbors.isNotEmpty()) {
                    path.add(neighbors[rng.nextInt(neighbors.size)])
                }
            }
            AdditionLinkBoard(dim, nums, path.sumOf { nums[it] }, path)
        }
    }

    fun generateReflectionPuzzles(seed: Long, count: Int = 25): List<ReflectionPuzzle> {
        val rng = Random(seed)
        val dim = 4
        return List(count) { idx ->
            val mirrorCount = (2 + idx / 4).coerceAtMost(5)
            val mirrors = MutableList(dim * dim) { 0 }
            val positions = (0 until dim * dim).shuffled(rng).take(mirrorCount)
            for (pos in positions) {
                mirrors[pos] = if (rng.nextBoolean()) 1 else 2 // 1 = '/', 2 = '\'
            }
            var entrySlot = rng.nextInt(dim * 4)
            var exitSlot = traceLaserExit(dim, mirrors, entrySlot)
            var retries = 0
            while (exitSlot == entrySlot && retries < 16) {
                entrySlot = (entrySlot + 1) % (dim * 4)
                exitSlot = traceLaserExit(dim, mirrors, entrySlot)
                retries++
            }
            ReflectionPuzzle(dim, mirrors, entrySlot, exitSlot)
        }
    }

    fun traceLaserExit(dim: Int, mirrors: List<Int>, entrySlot: Int): Int {
        // Direction: 0=Down, 1=Left, 2=Up, 3=Right
        var r: Int
        var c: Int
        var dir: Int
        when (entrySlot / dim) {
            0 -> { r = 0; c = entrySlot % dim; dir = 0 } // Top -> Down
            1 -> { r = entrySlot % dim; c = dim - 1; dir = 1 } // Right -> Left
            2 -> { r = dim - 1; c = dim - 1 - (entrySlot % dim); dir = 2 } // Bottom -> Up
            else -> { r = dim - 1 - (entrySlot % dim); c = 0; dir = 3 } // Left -> Right
        }
        var guard = 0
        while (r in 0 until dim && c in 0 until dim && guard < 40) {
            guard++
            when (mirrors[r * dim + c]) {
                1 -> { // '/' mirror
                    dir = when (dir) {
                        0 -> 1 // Down -> Left
                        1 -> 0 // Left -> Down
                        2 -> 3 // Up -> Right
                        else -> 2 // Right -> Up
                    }
                }
                2 -> { // '\' mirror
                    dir = when (dir) {
                        0 -> 3 // Down -> Right
                        3 -> 0 // Right -> Down
                        2 -> 1 // Up -> Left
                        else -> 2 // Left -> Up
                    }
                }
            }
            when (dir) {
                0 -> r++
                1 -> c--
                2 -> r--
                3 -> c++
            }
        }
        return when {
            r < 0 -> c.coerceIn(0, dim - 1) // Top
            c >= dim -> dim + r.coerceIn(0, dim - 1) // Right
            r >= dim -> dim * 2 + (dim - 1 - c.coerceIn(0, dim - 1)) // Bottom
            else -> dim * 3 + (dim - 1 - r.coerceIn(0, dim - 1)) // Left
        }
    }

    fun generateTapColorBoards(seed: Long, count: Int = 25): List<TapColorBoard> {
        val rng = Random(seed)
        return List(count) { idx ->
            val orderLen = (3 + idx / 4).coerceAtMost(5)
            // Guarantee all 4 colors appear on board
            val board = mutableListOf(0, 1, 2, 3)
            while (board.size < 9) board.add(rng.nextInt(4))
            val shuffledBoard = board.shuffled(rng)
            val order = List(orderLen) { rng.nextInt(4) }
            TapColorBoard(order, shuffledBoard)
        }
    }

    fun generateRainfallLanes(seed: Long, count: Int = 80): List<Int> {
        val rng = Random(seed)
        return List(count) { rng.nextInt(4) }
    }

    fun generatePathSafetyBoards(seed: Long, count: Int = 20): List<PathSafetyBoard> {
        val rng = Random(seed)
        val dim = 4
        return List(count) {
            val start = 0
            val goal = dim * dim - 1
            // Build guaranteed monotonic safe path from top-left to bottom-right
            val safePath = mutableSetOf(start)
            var r = 0
            var c = 0
            while (r < dim - 1 || c < dim - 1) {
                if (r < dim - 1 && (c == dim - 1 || rng.nextBoolean())) r++ else c++
                safePath.add(r * dim + c)
            }
            val candidates = (0 until dim * dim).filter { it !in safePath }.shuffled(rng)
            val hazards = candidates.take(4).toSet()
            PathSafetyBoard(dim, start, goal, hazards)
        }
    }

    fun generateRapidSortRound(seed: Long): RapidSortRound {
        val rng = Random(seed)
        val pool = listOf("2", "5", "7", "9", "★", "▲", "◆", "●").shuffled(rng)
        val leftAnchors = pool.take(2)
        val rightAnchors = pool.drop(2).take(2)
        val cards = List(60) {
            val isLeft = rng.nextBoolean()
            val value = if (isLeft) leftAnchors[rng.nextInt(leftAnchors.size)] else rightAnchors[rng.nextInt(rightAnchors.size)]
            RapidSortCard(value, isLeft)
        }
        return RapidSortRound(leftAnchors, rightAnchors, cards)
    }

    fun generateQuickEyeList(seed: Long, count: Int = 25): List<QuickEyePuzzle> {
        val rng = Random(seed)
        val symbols = listOf("★", "⚡", "☀", "✿", "▲", "◆", "7", "9", "3", "⬢")
        return List(count) { idx ->
            val picked = symbols.shuffled(rng).take(4)
            val target = picked.first()
            val duration = (540 - idx * 20).coerceAtLeast(260)
            QuickEyePuzzle(target, picked.shuffled(rng), duration)
        }
    }

    fun generateWeathercastList(seed: Long, count: Int = 20): List<WeathercastPuzzle> {
        val rng = Random(seed)
        val all = WeatherType.entries
        return List(count) {
            val regions = all.shuffled(rng).take(4)
            WeathercastPuzzle(regions, rng.nextInt(4))
        }
    }

    fun generateSpinningBlockList(seed: Long, count: Int = 18): List<SpinningBlockPuzzle> {
        val rng = Random(seed)
        return List(count) { idx ->
            val dim = if (idx < 3) 3 else 4
            val litCount = if (dim == 3) 3 else (4 + (idx % 2))
            val rotations = if (idx < 2) 1 else rng.nextInt(1, 4)
            val initial = (0 until dim * dim).shuffled(rng).take(litCount).toSet()
            val rotated = initial.map { cell ->
                var r = cell / dim
                var c = cell % dim
                repeat(rotations) {
                    val nr = c
                    val nc = dim - 1 - r
                    r = nr
                    c = nc
                }
                r * dim + c
            }.toSet()
            SpinningBlockPuzzle(dim, initial, rotations, rotated)
        }
    }

    fun generateGearTrainList(seed: Long, count: Int = 30): List<GearTrainPuzzle> {
        val rng = Random(seed)
        return List(count) { idx ->
            val gearCount = (3 + (idx / 3)).coerceAtMost(6)
            val driveCw = rng.nextBoolean()
            val beltAfter = if (idx >= 3 && rng.nextFloat() < 0.45f) rng.nextInt(0, gearCount - 1) else null
            var curCw = driveCw
            for (i in 0 until gearCount - 1) {
                if (beltAfter != i) {
                    curCw = !curCw // Meshed gears reverse spin
                }
            }
            GearTrainPuzzle(gearCount, driveCw, beltAfter, curCw)
        }
    }

    fun generateCardCalcList(seed: Long, count: Int = 20): List<CardCalcPuzzle> {
        val rng = Random(seed)
        return List(count) { idx ->
            val cardCount = (2 + idx / 3).coerceAtMost(5)
            val slotCount = 6
            val slots = (0 until slotCount).shuffled(rng).take(cardCount)
            val pairs = slots.map { it to rng.nextInt(2, 10) }
            val sum = pairs.sumOf { it.second }
            val choiceSet = mutableSetOf(sum)
            while (choiceSet.size < 4) {
                choiceSet.add((sum + rng.nextInt(-4, 5)).coerceAtLeast(2))
            }
            CardCalcPuzzle(slotCount, pairs, sum, choiceSet.sorted())
        }
    }

    fun generateMake10Boards(seed: Long, count: Int = 20): List<Make10Board> {
        val rng = Random(seed)
        return List(count) {
            val nums = mutableListOf<Int>()
            repeat(4) {
                val a = rng.nextInt(1, 10)
                nums.add(a)
                nums.add(10 - a)
            }
            nums.add(rng.nextInt(1, 10))
            Make10Board(nums.shuffled(rng))
        }
    }

    fun generateBreakBlockTargets(seed: Long, count: Int = 20): List<Int> {
        val base = listOf(3, 5, 6, 7, 8, 9, 10, 12, 14, 15)
        val rng = Random(seed)
        return List(count) { idx ->
            base.getOrElse(idx) { rng.nextInt(10, 18) }
        }
    }

    fun generateHexaChainList(seed: Long, count: Int = 25): List<HexaChainPuzzle> {
        val rng = Random(seed)
        // 7 hexes: 0=center, 1..6 ring (0 touches all 1..6; ring i touches (i%6)+1)
        return List(count) {
            val symbols = List(7) { rng.nextInt(4) }
            val start = rng.nextInt(7)
            val n1 = hexNeighbors(start)[rng.nextInt(hexNeighbors(start).size)]
            val n2Candidates = hexNeighbors(n1).filter { it != start }
            val n2 = n2Candidates[rng.nextInt(n2Candidates.size)]
            HexaChainPuzzle(
                hexSymbols = symbols,
                targetChainSymbols = listOf(symbols[start], symbols[n1], symbols[n2])
            )
        }
    }

    fun hexNeighbors(index: Int): List<Int> = when (index) {
        0 -> listOf(1, 2, 3, 4, 5, 6)
        1 -> listOf(0, 6, 2)
        2 -> listOf(0, 1, 3)
        3 -> listOf(0, 2, 4)
        4 -> listOf(0, 3, 5)
        5 -> listOf(0, 4, 6)
        else -> listOf(0, 5, 1)
    }

    fun generateColorSwitchList(seed: Long, count: Int = 30): List<ColorSwitchPuzzle> {
        val rng = Random(seed)
        return List(count) { idx ->
            val target = rng.nextInt(4)
            val cycle = (0..3).toList().shuffled(rng)
            val stepMs = (560 - idx * 14).coerceAtLeast(310)
            ColorSwitchPuzzle(target, cycle, stepMs)
        }
    }

    fun generateMissingPiecesList(seed: Long, count: Int = 25): List<MissingPiecesPuzzle> {
        val rng = Random(seed)
        val shapes = listOf(
            listOf(true, true, false, true, false, false, true, false, false),  // L
            listOf(true, true, true, false, true, false, false, false, false),  // T
            listOf(true, true, false, false, true, true, false, false, false),  // Z
            listOf(false, true, true, true, true, false, false, false, false),  // S
            listOf(true, false, true, true, true, true, false, false, false),   // U
            listOf(true, true, false, true, true, false, false, false, false),  // O-corner
            listOf(false, true, false, true, true, true, false, true, false),   // Plus
            listOf(true, false, false, true, true, false, false, true, true)    // Stair
        )
        return List(count) {
            val picked = shapes.shuffled(rng).take(4)
            val target = picked.first()
            val shuffled = picked.shuffled(rng)
            MissingPiecesPuzzle(target, shuffled, shuffled.indexOf(target))
        }
    }
}
