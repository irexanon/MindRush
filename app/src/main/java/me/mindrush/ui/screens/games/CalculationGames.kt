package me.mindrush.ui.screens.games

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.mindrush.model.PuzzleGenerator
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.AdaptiveSingleLineText
import me.mindrush.ui.components.LocalAdaptiveStageMetrics
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.components.TactileSurfaceCard
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.MemoryVioletDark
import me.mindrush.ui.theme.MemoryVioletTint
import me.mindrush.ui.theme.MintSoftTint
import me.mindrush.ui.theme.MintSuccess
import me.mindrush.ui.theme.MintSuccessDark
import me.mindrush.ui.theme.MintText
import me.mindrush.ui.theme.SkyPrimary
import me.mindrush.ui.theme.SkyPrimaryDark
import me.mindrush.ui.theme.SkySoftTint
import me.mindrush.ui.theme.SkyText
import me.mindrush.ui.theme.StudioBorderSoft
import me.mindrush.ui.theme.StudioShadowLip
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.TrophyGoldDark
import kotlin.math.abs

// =====================================================================
// CALCULATION MINI-GAMES (6 GAMES)
// ID 0: Operations | ID 2: Simplicity | ID 6: Addition Addiction
// ID 12: Addition Link | ID 24: Card Calculations | ID 25: Make10
// =====================================================================

@Composable
fun OperationsGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val stage = LocalAdaptiveStageMetrics.current
    val questions = remember(roundSeed) { PuzzleGenerator.generateOperationsList(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val question = questions[qIndex % questions.size]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            borderColor = StudioBorderSoft,
            lipColor = StudioShadowLip,
            cornerRadius = 26.dp,
            lipHeight = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth)
                .heightIn(min = stage.promptCardMinHeight)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = stage.promptCardVerticalPad),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                Text(
                    text = "SOLVE THE MATH",
                    style = MaterialTheme.typography.labelLarge,
                    color = CoralHero,
                    letterSpacing = 1.2.sp
                )
                AnimatedContent(
                    targetState = question.displayPrompt,
                    transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.94f)) togetherWith fadeOut() },
                    label = "ops_prompt"
                ) { prompt ->
                    AdaptiveSingleLineText(
                        text = prompt,
                        fontFamily = TelemetryMonoFont,
                        maxFontSize = if (stage.isTallStage) 36.sp else 30.sp,
                        minFontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth),
            verticalArrangement = Arrangement.spacedBy(stage.gridGap)
        ) {
            for (row in 0..1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(stage.gridGap)
                ) {
                    for (col in 0..1) {
                        val idx = row * 2 + col
                        val choiceText = question.choices.getOrElse(idx) { "?" }
                        Tactile3DButton(
                            onClick = {
                                val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                onAnswer(idx == question.correctChoiceIndex, dt)
                                qIndex++
                                shownAtMs = roundElapsedMs
                            },
                            faceColor = StudioSurfaceWhite,
                            lipColor = StudioShadowLip,
                            borderColor = StudioBorderSoft,
                            cornerRadius = 22.dp,
                            depth = 4.dp,
                            playClickSound = false,
                            modifier = Modifier
                                .weight(1f)
                                .height(stage.buttonHeight2x2)
                                .testTag("ops_choice_$idx")
                        ) {
                            AdaptiveSingleLineText(
                                text = choiceText,
                                fontFamily = TelemetryMonoFont,
                                maxFontSize = if (stage.isTallStage) 34.sp else 28.sp,
                                minFontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SimplicityGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val stage = LocalAdaptiveStageMetrics.current
    val questions = remember(roundSeed) { PuzzleGenerator.generateSimplicityList(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var typed by remember(roundSeed) { mutableStateOf("") }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val question = questions[qIndex % questions.size]
    val expectedStr = question.answer.toString()

    fun submitDigit(digit: String) {
        if (typed.length >= 3) return
        val next = typed + digit
        if (next.length == expectedStr.length) {
            val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
            onAnswer(next == expectedStr, dt)
            typed = ""
            qIndex++
            shownAtMs = roundElapsedMs
        } else {
            GameSoundEngine.playSoftStep()
            typed = next
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            cornerRadius = 24.dp,
            lipHeight = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth)
                .heightIn(min = stage.promptCardCompactHeight)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdaptiveSingleLineText(
                    text = "${question.expression} =",
                    fontFamily = TelemetryMonoFont,
                    maxFontSize = if (stage.isTallStage) 36.sp else 30.sp,
                    minFontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(SkySoftTint)
                        .border(2.dp, SkyPrimary, RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = typed.ifEmpty { "?" },
                        fontFamily = TelemetryMonoFont,
                        fontSize = if (stage.isTallStage) 32.sp else 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (typed.isEmpty()) InkMuted else SkyText
                    )
                }
            }
        }

        // 3x4 Tactile Keypad
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth),
            verticalArrangement = Arrangement.spacedBy(stage.gridGap)
        ) {
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("CLR", "0", "⌫")
            )
            rows.forEach { rowKeys ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(stage.gridGap)
                ) {
                    rowKeys.forEach { key ->
                        val isClear = key == "CLR"
                        val isBack = key == "⌫"
                        Tactile3DButton(
                            onClick = {
                                when {
                                    isClear -> {
                                        GameSoundEngine.playSoftStep()
                                        typed = ""
                                    }
                                    isBack -> {
                                        if (typed.isNotEmpty()) {
                                            GameSoundEngine.playSoftStep()
                                            typed = typed.dropLast(1)
                                        }
                                    }
                                    else -> submitDigit(key)
                                }
                            },
                            faceColor = when {
                                isClear -> CoralSoftTint
                                isBack -> SkySoftTint
                                else -> StudioSurfaceWhite
                            },
                            lipColor = when {
                                isClear -> CoralHero.copy(alpha = 0.45f)
                                isBack -> SkyPrimary.copy(alpha = 0.45f)
                                else -> StudioShadowLip
                            },
                            borderColor = when {
                                isBack -> SkyPrimary.copy(alpha = 0.5f)
                                else -> StudioBorderSoft
                            },
                            cornerRadius = 18.dp,
                            depth = 3.dp,
                            playClickSound = false,
                            modifier = Modifier
                                .weight(1f)
                                .height(stage.keypadKeyHeight4Rows)
                                .testTag("simplicity_key_$key")
                        ) {
                            Text(
                                text = key,
                                fontFamily = TelemetryMonoFont,
                                fontSize = if (key.length > 1) 16.sp else 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isClear -> CoralHero
                                    isBack -> SkyText
                                    else -> InkPrimary
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdditionAddictionGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val stage = LocalAdaptiveStageMetrics.current
    val puzzles = remember(roundSeed) { PuzzleGenerator.generateAdditionAddictionList(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var pIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var selected by remember(roundSeed) { mutableStateOf(setOf<Int>()) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val puzzle = puzzles[pIndex % puzzles.size]
    val currentSum = selected.sumOf { puzzle.tiles[it] }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth),
            horizontalArrangement = Arrangement.spacedBy(stage.gridGap)
        ) {
            TactileSurfaceCard(
                surfaceColor = CoralSoftTint,
                borderColor = CoralHero.copy(alpha = 0.35f),
                cornerRadius = 20.dp,
                lipHeight = 3.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = if (stage.isTallStage) 16.dp else 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("TARGET SUM", style = MaterialTheme.typography.labelMedium, color = CoralHero)
                    Text(
                        text = "${puzzle.targetSum}",
                        fontFamily = TelemetryMonoFont,
                        fontSize = if (stage.isTallStage) 34.sp else 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                }
            }

            TactileSurfaceCard(
                surfaceColor = SkySoftTint,
                borderColor = SkyPrimary.copy(alpha = 0.35f),
                cornerRadius = 20.dp,
                lipHeight = 3.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = if (stage.isTallStage) 16.dp else 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("SELECTED", style = MaterialTheme.typography.labelMedium, color = SkyText)
                    Text(
                        text = "$currentSum",
                        fontFamily = TelemetryMonoFont,
                        fontSize = if (stage.isTallStage) 34.sp else 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = SkyText
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.boardSizeWithHeader),
            verticalArrangement = Arrangement.spacedBy(stage.gridGap)
        ) {
            for (r in 0..2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(stage.gridGap)
                ) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val value = puzzle.tiles[idx]
                        val isSelected = idx in selected
                        Tactile3DButton(
                            onClick = {
                                val nextSel = if (isSelected) selected - idx else selected + idx
                                val nextSum = nextSel.sumOf { puzzle.tiles[it] }
                                when {
                                    nextSum == puzzle.targetSum && nextSel.size >= 2 -> {
                                        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                        onAnswer(true, dt)
                                        selected = emptySet()
                                        pIndex++
                                        shownAtMs = roundElapsedMs
                                    }
                                    nextSum > puzzle.targetSum -> {
                                        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                        onAnswer(false, dt)
                                        selected = emptySet()
                                    }
                                    else -> {
                                        GameSoundEngine.playSoftStep()
                                        selected = nextSel
                                    }
                                }
                            },
                            faceColor = if (isSelected) SkyPrimary else StudioSurfaceWhite,
                            lipColor = if (isSelected) SkyPrimaryDark else StudioShadowLip,
                            borderColor = if (isSelected) SkyPrimaryDark else StudioBorderSoft,
                            cornerRadius = 20.dp,
                            depth = 4.dp,
                            playClickSound = false,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.06f)
                        ) {
                            Text(
                                text = "$value",
                                fontFamily = TelemetryMonoFont,
                                fontSize = if (stage.isTallStage) 30.sp else 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else InkPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdditionLinkGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val stage = LocalAdaptiveStageMetrics.current
    val boards = remember(roundSeed) { PuzzleGenerator.generateAdditionLinkBoards(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var bIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var path by remember(roundSeed) { mutableStateOf(emptyList<Int>()) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }
    val haptic = LocalHapticFeedback.current

    val board = boards[bIndex % boards.size]
    val dim = board.gridDim
    val currentSum = path.sumOf { board.numbers[it] }

    fun isOrthogonalNeighbor(a: Int, b: Int): Boolean {
        val ra = a / dim; val ca = a % dim
        val rb = b / dim; val cb = b % dim
        return abs(ra - rb) + abs(ca - cb) == 1
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("CONNECT NEIGHBOR NUMBERS", style = MaterialTheme.typography.labelLarge, color = CoralHero)
                Text(
                    text = "Total: $currentSum / ${board.targetSum}",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkSecondary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(CoralHero)
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "${board.targetSum}",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        val linkLineColor = SkyPrimary
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.boardSizeWithHeader)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(StudioSurfaceWhite)
                .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(24.dp))
                .padding(14.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (path.size >= 2) {
                    val cellW = size.width / dim
                    val cellH = size.height / dim
                    for (i in 0 until path.lastIndex) {
                        val a = path[i]
                        val b = path[i + 1]
                        val start = Offset((a % dim + 0.5f) * cellW, (a / dim + 0.5f) * cellH)
                        val end = Offset((b % dim + 0.5f) * cellW, (b / dim + 0.5f) * cellH)
                        drawLine(
                            color = linkLineColor,
                            start = start,
                            end = end,
                            strokeWidth = 10.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (r in 0 until dim) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (c in 0 until dim) {
                            val idx = r * dim + c
                            val posInPath = path.indexOf(idx)
                            val isSelected = posInPath >= 0
                            val canExtend = path.isEmpty() || (!isSelected && isOrthogonalNeighbor(path.last(), idx))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        when {
                                            isSelected -> SkyPrimary
                                            canExtend && path.isNotEmpty() -> SkySoftTint
                                            else -> StudioSurfaceSoft
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.5.dp,
                                        color = if (isSelected) SkyPrimaryDark else StudioBorderSoft,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val nextPath = when {
                                            path.lastOrNull() == idx -> path.dropLast(1)
                                            isSelected -> listOf(idx)
                                            path.isEmpty() || isOrthogonalNeighbor(path.last(), idx) -> path + idx
                                            else -> listOf(idx)
                                        }
                                        val nextSum = nextPath.sumOf { board.numbers[it] }
                                        when {
                                            nextSum == board.targetSum && nextPath.size >= 2 -> {
                                                val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                                onAnswer(true, dt)
                                                path = emptyList()
                                                bIndex++
                                                shownAtMs = roundElapsedMs
                                            }
                                            nextSum > board.targetSum -> {
                                                val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                                onAnswer(false, dt)
                                                path = emptyList()
                                            }
                                            else -> {
                                                GameSoundEngine.playSoftStep()
                                                path = nextPath
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${board.numbers[idx]}",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else InkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardCalculationsGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val stage = LocalAdaptiveStageMetrics.current
    val puzzles = remember(roundSeed) { PuzzleGenerator.generateCardCalcList(roundSeed) }
    val isPaused by rememberUpdatedState(LocalRoundPaused.current)
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var pIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var activeRevealIdx by remember(roundSeed) { mutableIntStateOf(-1) }
    var isReadyForAnswer by remember(roundSeed) { mutableStateOf(false) }
    var replayNonce by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val puzzle = puzzles[pIndex % puzzles.size]

    LaunchedEffect(roundSeed, pIndex, replayNonce) {
        isReadyForAnswer = false
        activeRevealIdx = -1
        pauseAwareDelay(260L) { isPaused }
        puzzle.flippedCards.forEachIndexed { step, _ ->
            activeRevealIdx = step
            GameSoundEngine.playPadHighlight(step)
            pauseAwareDelay(650L) { isPaused }
        }
        activeRevealIdx = -1
        isReadyForAnswer = true
        shownAtMs = roundElapsedMs
    }

    val revealedSlotValue: Pair<Int, Int>? =
        if (activeRevealIdx in puzzle.flippedCards.indices) puzzle.flippedCards[activeRevealIdx] else null

    val cardCellHeight = (stage.stageHeight * 0.16f).coerceIn(84.dp, 128.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isReadyForAnswer) "TAP THE TOTAL!" else "ADD EACH CARD AS IT FLIPS...",
                style = MaterialTheme.typography.labelLarge,
                color = if (isReadyForAnswer) MintText else CoralHero
            )
            if (isReadyForAnswer) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(StudioSurfaceSoft)
                        .border(1.dp, StudioBorderSoft, RoundedCornerShape(50))
                        .clickable {
                            isReadyForAnswer = false
                            replayNonce++
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("Replay", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                }
            }
        }

        // 2x3 Card Tray
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth),
            verticalArrangement = Arrangement.spacedBy(stage.gridGap)
        ) {
            for (r in 0..1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(stage.gridGap)
                ) {
                    for (c in 0..2) {
                        val slot = r * 3 + c
                        val isFlipped = revealedSlotValue?.first == slot
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(cardCellHeight)
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isFlipped) CoralHero else MemoryVioletTint)
                                .border(
                                    width = 2.dp,
                                    color = if (isFlipped) CoralHeroDark else MemoryViolet.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(20.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isFlipped) "+${revealedSlotValue?.second}" else "?",
                                fontFamily = TelemetryMonoFont,
                                fontSize = if (isFlipped) 32.sp else 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFlipped) Color.White else MemoryViolet
                            )
                        }
                    }
                }
            }
        }

        // 4 Sum Choice Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth),
            horizontalArrangement = Arrangement.spacedBy(stage.gridGap)
        ) {
            puzzle.choices.forEach { choice ->
                Tactile3DButton(
                    onClick = {
                        if (!isReadyForAnswer) return@Tactile3DButton
                        isReadyForAnswer = false
                        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                        onAnswer(choice == puzzle.totalSum, dt)
                        pIndex++
                    },
                    enabled = isReadyForAnswer,
                    faceColor = StudioSurfaceWhite,
                    lipColor = StudioShadowLip,
                    borderColor = StudioBorderSoft,
                    cornerRadius = 20.dp,
                    depth = 4.dp,
                    playClickSound = false,
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(stage.buttonHeight1x4)
                ) {
                    AdaptiveSingleLineText(
                        text = "$choice",
                        fontFamily = TelemetryMonoFont,
                        maxFontSize = 26.sp,
                        minFontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isReadyForAnswer) InkPrimary else InkMuted
                    )
                }
            }
        }
    }
}

@Composable
fun Make10GameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val stage = LocalAdaptiveStageMetrics.current
    val boards = remember(roundSeed) { PuzzleGenerator.generateMake10Boards(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var bIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var cleared by remember(roundSeed) { mutableStateOf(setOf<Int>()) }
    var selected by remember(roundSeed) { mutableStateOf(setOf<Int>()) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val board = boards[bIndex % boards.size]
    val selectedSum = selected.sumOf { board.tiles[it] }

    fun hasRemainingMake10(clearedSet: Set<Int>): Boolean {
        val rem = board.tiles.indices.filter { it !in clearedSet }.map { board.tiles[it] }
        if (rem.size < 2) return false
        for (i in rem.indices) {
            for (j in i + 1 until rem.size) {
                if (rem[i] + rem[j] == 10) return true
                for (k in j + 1 until rem.size) {
                    if (rem[i] + rem[j] + rem[k] == 10) return true
                }
            }
        }
        return false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("TAP NUMBERS THAT ADD TO 10", style = MaterialTheme.typography.labelLarge, color = CoralHero)
                Text(
                    text = "Selected: $selectedSum / 10",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkSecondary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(MintSoftTint)
                    .border(1.dp, MintSuccess, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "= 10",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MintText
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.boardSizeWithHeader),
            verticalArrangement = Arrangement.spacedBy(stage.gridGap)
        ) {
            for (r in 0..2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(stage.gridGap)
                ) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val isCleared = idx in cleared
                        val isSelected = idx in selected
                        val num = board.tiles[idx]
                        if (isCleared) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.06f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(StudioSurfaceSoft.copy(alpha = 0.5f))
                                    .border(1.dp, StudioBorderSoft, RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✓", color = MintSuccess, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Tactile3DButton(
                                onClick = {
                                    val nextSel = if (isSelected) selected - idx else selected + idx
                                    val nextSum = nextSel.sumOf { board.tiles[it] }
                                    when {
                                        nextSum == 10 -> {
                                            val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                            onAnswer(true, dt)
                                            val nextCleared = cleared + nextSel
                                            selected = emptySet()
                                            shownAtMs = roundElapsedMs
                                            if (!hasRemainingMake10(nextCleared)) {
                                                cleared = emptySet()
                                                bIndex++
                                            } else {
                                                cleared = nextCleared
                                            }
                                        }
                                        nextSum > 10 -> {
                                            val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                            onAnswer(false, dt)
                                            selected = emptySet()
                                        }
                                        else -> {
                                            GameSoundEngine.playSoftStep()
                                            selected = nextSel
                                        }
                                    }
                                },
                                faceColor = if (isSelected) TrophyGold else StudioSurfaceWhite,
                                lipColor = if (isSelected) TrophyGoldDark else StudioShadowLip,
                                borderColor = if (isSelected) TrophyGoldDark else StudioBorderSoft,
                                cornerRadius = 20.dp,
                                depth = 4.dp,
                                playClickSound = false,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.06f)
                            ) {
                                Text(
                                    text = "$num",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = if (stage.isTallStage) 30.sp else 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else InkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
