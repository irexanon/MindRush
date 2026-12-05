package me.mindrush.ui.screens.games

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.mindrush.model.PuzzleGenerator
import me.mindrush.model.WeatherType
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.AdaptiveSingleLineText
import me.mindrush.ui.components.LocalAdaptiveStageMetrics
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.components.TactileSurfaceCard
import me.mindrush.ui.theme.ColorblindAmber
import me.mindrush.ui.theme.ColorblindAmberDark
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.CoralTextDark
import me.mindrush.ui.theme.GoldText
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
import me.mindrush.ui.theme.PastelLavenderBg
import me.mindrush.ui.theme.PastelLemonBg
import me.mindrush.ui.theme.PastelLimeBg
import me.mindrush.ui.theme.PastelPeachBg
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
import me.mindrush.ui.theme.VioletText

// =====================================================================
// MEMORY MINI-GAMES (6 GAMES)
// ID 5: Follow The Leader | ID 14: Unfollow The Leader
// ID 9: Concentration | ID 10: High or Low
// ID 21: Weathercast | ID 22: Spinning Block
// =====================================================================

@Composable
fun SequenceLeaderGameCanvas(
    roundSeed: Long,
    reverseOrder: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val stage = LocalAdaptiveStageMetrics.current
    val sequences = remember(roundSeed) { PuzzleGenerator.generateFollowLeaderSequences(roundSeed) }
    val isPaused by rememberUpdatedState(LocalRoundPaused.current)
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var levelIdx by remember(roundSeed) { mutableIntStateOf(0) }
    var isDemoPhase by remember(roundSeed) { mutableStateOf(true) }
    var litPadIndex by remember(roundSeed) { mutableIntStateOf(-1) }
    var userStep by remember(roundSeed) { mutableIntStateOf(0) }
    var lastTappedPad by remember(roundSeed) { mutableIntStateOf(-1) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val sequence = sequences[levelIdx % sequences.size]
    val expectedOrder = remember(sequence, reverseOrder) {
        if (reverseOrder) sequence.reversed() else sequence
    }

    LaunchedEffect(roundSeed, levelIdx) {
        isDemoPhase = true
        userStep = 0
        lastTappedPad = -1
        litPadIndex = -1
        pauseAwareDelay(280L) { isPaused }
        sequence.forEachIndexed { step, padIdx ->
            litPadIndex = padIdx
            GameSoundEngine.playPadHighlight(step)
            pauseAwareDelay(430L) { isPaused }
            litPadIndex = -1
            pauseAwareDelay(130L) { isPaused }
        }
        isDemoPhase = false
        shownAtMs = roundElapsedMs
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (isDemoPhase) MemoryVioletTint else if (reverseOrder) CoralSoftTint else MintSoftTint)
                .border(
                    1.5.dp,
                    if (isDemoPhase) MemoryViolet else if (reverseOrder) CoralHero else MintSuccess,
                    RoundedCornerShape(50)
                )
                .padding(horizontal = 20.dp, vertical = 9.dp)
        ) {
            Text(
                text = when {
                    isDemoPhase -> "WATCH PATTERN (${sequence.size} STEPS)"
                    reverseOrder -> "TAP BACKWARDS (${userStep}/${expectedOrder.size})"
                    else -> "TAP SAME ORDER (${userStep}/${expectedOrder.size})"
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (isDemoPhase) VioletText else if (reverseOrder) CoralTextDark else MintText
            )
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
                        val padIdx = r * 3 + c
                        val isLit = (isDemoPhase && litPadIndex == padIdx) || (!isDemoPhase && lastTappedPad == padIdx)
                        val activeColor = if (reverseOrder) CoralHero else MemoryViolet
                        val activeLip = if (reverseOrder) CoralHeroDark else MemoryVioletDark
                        Tactile3DButton(
                            onClick = {
                                if (isDemoPhase) return@Tactile3DButton
                                val expectedPad = expectedOrder.getOrNull(userStep)
                                if (padIdx == expectedPad) {
                                    lastTappedPad = padIdx
                                    val nextStep = userStep + 1
                                    if (nextStep >= expectedOrder.size) {
                                        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                        isDemoPhase = true
                                        onAnswer(true, dt)
                                        levelIdx++
                                    } else {
                                        GameSoundEngine.playPadHighlight(userStep)
                                        userStep = nextStep
                                    }
                                } else {
                                    val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                    onAnswer(false, dt)
                                    userStep = 0
                                    lastTappedPad = -1
                                    shownAtMs = roundElapsedMs
                                }
                            },
                            faceColor = if (isLit) activeColor else StudioSurfaceWhite,
                            lipColor = if (isLit) activeLip else StudioShadowLip,
                            borderColor = if (isLit) activeLip else StudioBorderSoft,
                            cornerRadius = 22.dp,
                            depth = 4.dp,
                            playClickSound = false,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .testTag("leader_pad_$padIdx")
                        ) {
                            Text(
                                text = if (isLit) "●" else "${padIdx + 1}",
                                fontFamily = TelemetryMonoFont,
                                fontSize = if (stage.isTallStage) 26.sp else 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isLit) Color.White else InkMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConcentrationGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val stage = LocalAdaptiveStageMetrics.current
    val boards = remember(roundSeed) { PuzzleGenerator.generateConcentrationBoards(roundSeed) }
    val isPaused by rememberUpdatedState(LocalRoundPaused.current)
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var bIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var isPeeking by remember(roundSeed) { mutableStateOf(true) }
    var matchedIndices by remember(roundSeed) { mutableStateOf(setOf<Int>()) }
    var flippedPair by remember(roundSeed) { mutableStateOf(emptyList<Int>()) }
    var mismatchLock by remember(roundSeed) { mutableStateOf(false) }
    var boardClearLock by remember(roundSeed) { mutableStateOf(false) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val board = boards[bIndex % boards.size]
    val glyphs = listOf("★", "▲", "◆", "●", "✚", "⚡")
    val cardColors = if (colorblindMode) {
        listOf(SkyPrimary, ColorblindAmber, MemoryViolet, Color(0xFF00796B), Color(0xFFD84315), SkyPrimaryDark)
    } else {
        listOf(CoralHero, SkyPrimary, MintSuccess, MemoryViolet, TrophyGold, CoralHeroDark)
    }

    LaunchedEffect(roundSeed, bIndex) {
        isPeeking = true
        matchedIndices = emptySet()
        flippedPair = emptyList()
        mismatchLock = false
        boardClearLock = false
        pauseAwareDelay(1450L) { isPaused }
        isPeeking = false
        shownAtMs = roundElapsedMs
    }

    LaunchedEffect(mismatchLock, flippedPair) {
        if (mismatchLock && flippedPair.size == 2) {
            pauseAwareDelay(380L) { isPaused }
            flippedPair = emptyList()
            mismatchLock = false
        }
    }

    LaunchedEffect(boardClearLock) {
        if (boardClearLock) {
            pauseAwareDelay(200L) { isPaused }
            boardClearLock = false
            bIndex++
        }
    }

    val rows = (board.cards.size / board.cols).coerceAtLeast(1)
    val cardHeight = ((stage.stageHeight * 0.56f) / rows).coerceIn(76.dp, 142.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (isPeeking) PastelLemonBg else MemoryVioletTint)
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text(
                text = if (isPeeking) "MEMORIZE PAIRS!" else "MATCH PAIRS (${matchedIndices.size / 2}/${board.cards.size / 2})",
                style = MaterialTheme.typography.labelLarge,
                color = if (isPeeking) GoldText else VioletText
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth),
            verticalArrangement = Arrangement.spacedBy(stage.gridGap)
        ) {
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(stage.gridGap)
                ) {
                    for (c in 0 until board.cols) {
                        val idx = r * board.cols + c
                        val pairId = board.cards[idx]
                        val isMatched = idx in matchedIndices
                        val isFaceUp = isPeeking || isMatched || idx in flippedPair
                        val accent = cardColors[pairId % cardColors.size]
                        Tactile3DButton(
                            onClick = {
                                if (isPeeking || mismatchLock || boardClearLock || isMatched || idx in flippedPair) return@Tactile3DButton
                                if (flippedPair.isEmpty()) {
                                    GameSoundEngine.playSoftStep()
                                    flippedPair = listOf(idx)
                                } else {
                                    val first = flippedPair.first()
                                    val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                    if (board.cards[first] == pairId) {
                                        onAnswer(true, dt)
                                        val nextMatched = matchedIndices + first + idx
                                        flippedPair = emptyList()
                                        shownAtMs = roundElapsedMs
                                        matchedIndices = nextMatched
                                        if (nextMatched.size >= board.cards.size) {
                                            boardClearLock = true
                                        }
                                    } else {
                                        onAnswer(false, dt)
                                        flippedPair = listOf(first, idx)
                                        mismatchLock = true
                                    }
                                }
                            },
                            faceColor = when {
                                isMatched -> MintSoftTint
                                isFaceUp -> StudioSurfaceWhite
                                else -> MemoryViolet
                            },
                            lipColor = when {
                                isMatched -> MintSuccess
                                isFaceUp -> StudioShadowLip
                                else -> MemoryVioletDark
                            },
                            borderColor = if (isFaceUp) accent else Color.Transparent,
                            cornerRadius = 20.dp,
                            depth = 4.dp,
                            playClickSound = false,
                            modifier = Modifier
                                .weight(1f)
                                .height(cardHeight)
                        ) {
                            Text(
                                text = if (isFaceUp) glyphs[pairId % glyphs.size] else "?",
                                fontFamily = TelemetryMonoFont,
                                fontSize = if (isFaceUp) 36.sp else 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFaceUp) accent else Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HighOrLowGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val stage = LocalAdaptiveStageMetrics.current
    val sequence = remember(roundSeed) { PuzzleGenerator.generateHighLowSequence(roundSeed) }
    val isPaused by rememberUpdatedState(LocalRoundPaused.current)
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var cardIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var introDone by remember(roundSeed) { mutableStateOf(false) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }
    val density = LocalDensity.current
    val swipeThresholdPx = remember(density) { with(density) { 24.dp.toPx() } }

    LaunchedEffect(roundSeed) {
        introDone = false
        pauseAwareDelay(1150L) { isPaused }
        introDone = true
        cardIndex = 1
        shownAtMs = roundElapsedMs
    }

    val currentValue = sequence[cardIndex % sequence.size]
    val prevValue = sequence[(cardIndex - 1).coerceAtLeast(0) % sequence.size]

    fun submitGuess(guessHigher: Boolean) {
        if (!introDone) return
        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
        val isHigher = currentValue > prevValue
        onAnswer(guessHigher == isHigher, dt)
        cardIndex++
        shownAtMs = roundElapsedMs
    }

    val lowerFace = if (colorblindMode) ColorblindAmber else CoralHero
    val lowerLip = if (colorblindMode) ColorblindAmberDark else CoralHeroDark

    var dragY by remember { mutableFloatStateOf(0f) }
    val cardHeight = (stage.stageHeight * 0.30f).coerceIn(148.dp, 236.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(introDone, cardIndex) {
                detectVerticalDragGestures(
                    onDragStart = { dragY = 0f },
                    onVerticalDrag = { _, dy -> dragY += dy },
                    onDragEnd = {
                        if (introDone) {
                            if (dragY < -swipeThresholdPx) submitGuess(true)
                            else if (dragY > swipeThresholdPx) submitGuess(false)
                        }
                        dragY = 0f
                    }
                )
            }
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = if (!introDone) "REMEMBER THIS FIRST CARD!" else "HIGHER OR LOWER THAN LAST CARD?",
            style = MaterialTheme.typography.labelLarge,
            color = if (!introDone) CoralHero else VioletText,
            textAlign = TextAlign.Center
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
        ) {
            if (introDone) {
                TactileSurfaceCard(
                    surfaceColor = MemoryVioletTint,
                    borderColor = MemoryViolet.copy(alpha = 0.4f),
                    cornerRadius = 22.dp,
                    lipHeight = 3.dp,
                    modifier = Modifier
                        .weight(0.38f)
                        .heightIn(min = (cardHeight * 0.78f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("LAST", style = MaterialTheme.typography.labelMedium, color = VioletText)
                        Text(
                            text = "?",
                            fontFamily = TelemetryMonoFont,
                            fontSize = if (stage.isCompactHeight) 30.sp else 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = MemoryViolet
                        )
                    }
                }
            }

            TactileSurfaceCard(
                surfaceColor = StudioSurfaceWhite,
                borderColor = SkyPrimary,
                lipColor = SkyPrimaryDark,
                cornerRadius = 28.dp,
                lipHeight = 5.dp,
                modifier = Modifier
                    .weight(0.62f)
                    .heightIn(min = cardHeight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (!introDone) "START CARD" else "NEW CARD",
                        style = MaterialTheme.typography.labelMedium,
                        color = SkyText
                    )
                    AnimatedContent(
                        targetState = currentValue,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "high_low_card"
                    ) { v ->
                        Text(
                            text = "$v",
                            fontFamily = TelemetryMonoFont,
                            fontSize = if (stage.isCompactHeight) 42.sp else 58.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth),
            horizontalArrangement = Arrangement.spacedBy(stage.gridGap)
        ) {
            Tactile3DButton(
                onClick = { submitGuess(false) },
                enabled = introDone,
                faceColor = lowerFace,
                lipColor = lowerLip,
                cornerRadius = 22.dp,
                depth = 4.dp,
                playClickSound = false,
                modifier = Modifier
                    .weight(1f)
                    .height(stage.buttonHeight1x2)
            ) {
                Text("▼ LOWER", style = MaterialTheme.typography.headlineSmall, color = Color.White)
            }
            Tactile3DButton(
                onClick = { submitGuess(true) },
                enabled = introDone,
                faceColor = SkyPrimary,
                lipColor = SkyPrimaryDark,
                cornerRadius = 22.dp,
                depth = 4.dp,
                playClickSound = false,
                modifier = Modifier
                    .weight(1f)
                    .height(stage.buttonHeight1x2)
            ) {
                Text("▲ HIGHER", style = MaterialTheme.typography.headlineSmall, color = Color.White)
            }
        }
    }
}

@Composable
fun WeathercastGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val stage = LocalAdaptiveStageMetrics.current
    val puzzles = remember(roundSeed) { PuzzleGenerator.generateWeathercastList(roundSeed) }
    val isPaused by rememberUpdatedState(LocalRoundPaused.current)
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var pIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var isMemorizing by remember(roundSeed) { mutableStateOf(true) }
    var answeredLock by remember(roundSeed, pIndex) { mutableStateOf(false) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val puzzle = puzzles[pIndex % puzzles.size]
    val regionNames = listOf("TOP-LEFT", "TOP-RIGHT", "BOTTOM-LEFT", "BOTTOM-RIGHT")
    val regionTints = listOf(PastelPeachBg, PastelLavenderBg, PastelLimeBg, PastelLemonBg)

    LaunchedEffect(roundSeed, pIndex) {
        answeredLock = false
        isMemorizing = true
        pauseAwareDelay(1500L) { isPaused }
        isMemorizing = false
        shownAtMs = roundElapsedMs
    }

    val zoneHeight = (stage.stageHeight * 0.21f).coerceIn(96.dp, 152.dp)
    val weatherBtnHeight = (stage.stageHeight * 0.13f).coerceIn(68.dp, 98.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (isMemorizing) SkySoftTint else CoralSoftTint)
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text(
                text = if (isMemorizing) "REMEMBER THE 4 ZONES!" else "WHAT WAS IN ${regionNames[puzzle.askRegionIndex]}?",
                style = MaterialTheme.typography.labelLarge,
                color = if (isMemorizing) SkyText else CoralTextDark,
                textAlign = TextAlign.Center
            )
        }

        // 2x2 Regional Weather Map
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
                    for (c in 0..1) {
                        val idx = r * 2 + c
                        val weather = puzzle.regionWeathers[idx]
                        val isAsked = !isMemorizing && idx == puzzle.askRegionIndex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(zoneHeight)
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (isAsked) CoralHero else regionTints[idx])
                                .border(
                                    width = if (isAsked) 3.dp else 1.5.dp,
                                    color = if (isAsked) CoralHeroDark else StudioBorderSoft,
                                    shape = RoundedCornerShape(22.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = regionNames[idx],
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isAsked) Color.White else InkSecondary
                                )
                                Text(
                                    text = if (isMemorizing) weather.iconChar else if (isAsked) "?" else "•••",
                                    fontSize = if (stage.isTallStage) 42.sp else 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAsked) Color.White else InkPrimary
                                )
                                if (isMemorizing) {
                                    Text(
                                        text = weather.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5 Weather Answer Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.maxContentWidth),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WeatherType.entries.forEach { w ->
                Tactile3DButton(
                    onClick = {
                        if (isMemorizing || answeredLock) return@Tactile3DButton
                        answeredLock = true
                        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                        val expected = puzzle.regionWeathers[puzzle.askRegionIndex]
                        onAnswer(w == expected, dt)
                        pIndex++
                    },
                    enabled = !isMemorizing && !answeredLock,
                    faceColor = StudioSurfaceWhite,
                    lipColor = StudioShadowLip,
                    borderColor = StudioBorderSoft,
                    cornerRadius = 16.dp,
                    depth = 3.dp,
                    playClickSound = false,
                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(weatherBtnHeight)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(w.iconChar, fontSize = if (stage.isTallStage) 26.sp else 22.sp)
                        Text(
                            text = w.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 10.sp,
                            color = if (isMemorizing) InkMuted else InkPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SpinningBlockGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val stage = LocalAdaptiveStageMetrics.current
    val puzzles = remember(roundSeed) { PuzzleGenerator.generateSpinningBlockList(roundSeed) }
    val isPaused by rememberUpdatedState(LocalRoundPaused.current)
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var pIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var phase by remember(roundSeed) { mutableIntStateOf(0) } // 0=memorize, 1=spinning, 2=input, 3=transition
    var pickedCells by remember(roundSeed) { mutableStateOf(setOf<Int>()) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }
    var rotationDeg by remember(roundSeed) { mutableFloatStateOf(0f) }
    val haptic = LocalHapticFeedback.current

    val puzzle = puzzles[pIndex % puzzles.size]

    LaunchedEffect(roundSeed, pIndex) {
        phase = 0
        pickedCells = emptySet()
        rotationDeg = 0f
        pauseAwareDelay(1150L) { isPaused }
        phase = 1
        GameSoundEngine.playSoftStep()
        val targetDeg = puzzle.rotations90Cw * 90f
        runPauseAwareAnimation(durationMs = 680, isPausedProvider = { isPaused }) { prog ->
            val eased = 1f - (1f - prog) * (1f - prog)
            rotationDeg = eased * targetDeg
        }
        rotationDeg = 0f
        phase = 2
        shownAtMs = roundElapsedMs
    }

    val dim = puzzle.gridDim

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    when (phase) {
                        0 -> SkySoftTint
                        1 -> CoralSoftTint
                        else -> MintSoftTint
                    }
                )
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text(
                text = when (phase) {
                    0 -> "REMEMBER THE LIT SQUARES!"
                    1 -> "TURNING ${puzzle.rotations90Cw * 90}° RIGHT ↻"
                    else -> "AFTER ${puzzle.rotations90Cw * 90}° ↻ • TAP (${pickedCells.size}/${puzzle.rotatedTargetCells.size})"
                },
                style = MaterialTheme.typography.labelLarge,
                color = when (phase) {
                    0 -> SkyText
                    1 -> CoralTextDark
                    else -> MintText
                }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.boardSizeWithHeader)
                .aspectRatio(1f)
                .graphicsLayer { rotationZ = rotationDeg }
                .clip(RoundedCornerShape(24.dp))
                .background(StudioSurfaceWhite)
                .border(2.dp, if (phase == 1) CoralHero else StudioBorderSoft, RoundedCornerShape(24.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0 until dim) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0 until dim) {
                        val idx = r * dim + c
                        val isLitDemo = (phase == 0 && idx in puzzle.initialLitCells)
                        val isPicked = (phase == 2 && idx in pickedCells)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        isLitDemo -> MemoryViolet
                                        isPicked -> MintSuccess
                                        else -> StudioSurfaceSoft
                                    }
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = when {
                                        isLitDemo -> MemoryVioletDark
                                        isPicked -> MintSuccessDark
                                        else -> StudioBorderSoft
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable(enabled = phase == 2 && !isPicked) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                    if (idx in puzzle.rotatedTargetCells) {
                                        val nextPicked = pickedCells + idx
                                        if (nextPicked.size >= puzzle.rotatedTargetCells.size) {
                                            phase = 3
                                            onAnswer(true, dt)
                                            pIndex++
                                        } else {
                                            GameSoundEngine.playPadHighlight(nextPicked.size)
                                            pickedCells = nextPicked
                                        }
                                    } else {
                                        phase = 3
                                        onAnswer(false, dt)
                                        pIndex++
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLitDemo || isPicked) {
                                Text("★", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
