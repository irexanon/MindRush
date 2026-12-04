package me.mindrush.ui.screens.games

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.mindrush.model.FlickDirection
import me.mindrush.model.PuzzleGenerator
import me.mindrush.model.RpsCondition
import me.mindrush.model.RpsHand
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.components.TactileSurfaceCard
import me.mindrush.ui.theme.ColorblindAmber
import me.mindrush.ui.theme.ColorblindAmberDark
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.MemoryVioletDark
import me.mindrush.ui.theme.MintSoftTint
import me.mindrush.ui.theme.MintSuccess
import me.mindrush.ui.theme.MintSuccessDark
import me.mindrush.ui.theme.PastelLemonBg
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
// JUDGMENT & SPEED MINI-GAMES (6 GAMES)
// ID 1: Flick Master | ID 3: Reverse RPS | ID 8: Color of Deception
// ID 15: Tap the Color | ID 19: Rapid Sorting | ID 28: Color Switch
// =====================================================================

@Composable
private fun chromaColor(index: Int, colorblindMode: Boolean): Color = when (index % 4) {
    0 -> if (colorblindMode) ColorblindAmber else CoralHero
    1 -> SkyPrimary
    2 -> if (colorblindMode) MemoryViolet else MintSuccess
    else -> TrophyGold
}

@Composable
private fun chromaDark(index: Int, colorblindMode: Boolean): Color = when (index % 4) {
    0 -> if (colorblindMode) ColorblindAmberDark else CoralHeroDark
    1 -> SkyPrimaryDark
    2 -> if (colorblindMode) MemoryVioletDark else MintSuccessDark
    else -> TrophyGoldDark
}

private fun chromaShape(index: Int): String = when (index % 4) {
    0 -> "▲"
    1 -> "●"
    2 -> "■"
    else -> "◆"
}

private fun chromaLabel(index: Int): String = when (index % 4) {
    0 -> "CORAL"
    1 -> "SKY"
    2 -> "MINT"
    else -> "GOLD"
}

@Composable
fun FlickMasterGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val questions = remember(roundSeed) { PuzzleGenerator.generateFlickQuestions(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }
    val density = LocalDensity.current
    val swipeThresholdPx = remember(density) { with(density) { 24.dp.toPx() } }

    val question = questions[qIndex % questions.size]
    val reverseColor = if (colorblindMode) ColorblindAmber else CoralHero
    val reverseLip = if (colorblindMode) ColorblindAmberDark else CoralHeroDark
    val cardColor = if (question.isReverseRed) reverseColor else SkyPrimary
    val cardLip = if (question.isReverseRed) reverseLip else SkyPrimaryDark

    fun submitDir(dir: FlickDirection) {
        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
        onAnswer(dir == question.expectedDirection, dt)
        qIndex++
        shownAtMs = roundElapsedMs
    }

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isShort = maxHeight < 420.dp
        val cardSize = minOf(182.dp, (maxHeight * 0.36f).coerceIn(112.dp, 182.dp))
        val btnHeight = if (isShort) 44.dp else 52.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(qIndex) {
                    detectDragGestures(
                        onDragStart = { dragX = 0f; dragY = 0f },
                        onDrag = { _, dragAmount ->
                            dragX += dragAmount.x
                            dragY += dragAmount.y
                        },
                        onDragEnd = {
                            if (abs(dragX) > swipeThresholdPx || abs(dragY) > swipeThresholdPx) {
                                val dir = if (abs(dragX) > abs(dragY)) {
                                    if (dragX > 0) FlickDirection.RIGHT else FlickDirection.LEFT
                                } else {
                                    if (dragY > 0) FlickDirection.DOWN else FlickDirection.UP
                                }
                                submitDir(dir)
                            }
                            dragX = 0f; dragY = 0f
                        }
                    )
                }
                .padding(horizontal = 18.dp, vertical = if (isShort) 6.dp else 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(cardColor.copy(alpha = 0.14f))
                    .border(1.5.dp, cardColor, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 7.dp)
            ) {
                Text(
                    text = if (question.isReverseRed) "▲ OPPOSITE DIRECTION!" else "● SAME DIRECTION!",
                    style = MaterialTheme.typography.labelLarge,
                    color = cardLip
                )
            }

            // Swipeable Hero Arrow Card
            TactileSurfaceCard(
                surfaceColor = cardColor,
                lipColor = cardLip,
                borderColor = cardLip,
                cornerRadius = 30.dp,
                lipHeight = 6.dp,
                modifier = Modifier.size(cardSize)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (question.isReverseRed) "▲" else "●",
                        fontSize = 18.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                    )
                    AnimatedContent(
                        targetState = question.displayedDirection,
                        transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.85f)) togetherWith fadeOut() },
                        label = "flick_arrow"
                    ) { dir ->
                        Text(
                            text = dir.arrowSymbol,
                            fontSize = if (isShort) 56.sp else 84.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Dual Input Tactile D-Pad (Swipe OR Tap)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Tactile3DButton(
                    onClick = { submitDir(FlickDirection.UP) },
                    faceColor = StudioSurfaceWhite,
                    lipColor = StudioShadowLip,
                    borderColor = StudioBorderSoft,
                    cornerRadius = 16.dp,
                    depth = 3.dp,
                    playClickSound = false,
                    modifier = Modifier
                        .size(width = 88.dp, height = btnHeight)
                        .testTag("flick_up_btn")
                ) {
                    Text("↑", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Tactile3DButton(
                        onClick = { submitDir(FlickDirection.LEFT) },
                        faceColor = StudioSurfaceWhite,
                        lipColor = StudioShadowLip,
                        borderColor = StudioBorderSoft,
                        cornerRadius = 16.dp,
                        depth = 3.dp,
                        playClickSound = false,
                        modifier = Modifier
                            .size(width = 88.dp, height = btnHeight)
                            .testTag("flick_left_btn")
                    ) {
                        Text("←", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                    }
                    Tactile3DButton(
                        onClick = { submitDir(FlickDirection.DOWN) },
                        faceColor = StudioSurfaceWhite,
                        lipColor = StudioShadowLip,
                        borderColor = StudioBorderSoft,
                        cornerRadius = 16.dp,
                        depth = 3.dp,
                        playClickSound = false,
                        modifier = Modifier
                            .size(width = 88.dp, height = btnHeight)
                            .testTag("flick_down_btn")
                    ) {
                        Text("↓", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                    }
                    Tactile3DButton(
                        onClick = { submitDir(FlickDirection.RIGHT) },
                        faceColor = StudioSurfaceWhite,
                        lipColor = StudioShadowLip,
                        borderColor = StudioBorderSoft,
                        cornerRadius = 16.dp,
                        depth = 3.dp,
                        playClickSound = false,
                        modifier = Modifier
                            .size(width = 88.dp, height = btnHeight)
                            .testTag("flick_right_btn")
                    ) {
                        Text("→", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun ReverseRpsGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val questions = remember(roundSeed) { PuzzleGenerator.generateRpsList(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val question = questions[qIndex % questions.size]
    val (badgeColor, badgeLip) = when (question.condition) {
        RpsCondition.WIN -> SkyPrimary to SkyPrimaryDark
        RpsCondition.LOSE -> (if (colorblindMode) ColorblindAmber else CoralHero) to (if (colorblindMode) ColorblindAmberDark else CoralHeroDark)
        RpsCondition.DRAW -> TrophyGold to TrophyGoldDark
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(badgeColor)
                .padding(horizontal = 22.dp, vertical = 10.dp)
        ) {
            Text(
                text = "${question.condition.marker}  ${question.condition.label}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            borderColor = badgeColor,
            lipColor = badgeLip,
            cornerRadius = 28.dp,
            lipHeight = 5.dp,
            modifier = Modifier.size(180.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("THEIR HAND", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                Text(text = question.opponentHand.emoji, fontSize = 68.sp)
                Text(
                    text = question.opponentHand.label.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RpsHand.entries.forEach { hand ->
                Tactile3DButton(
                    onClick = {
                        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                        onAnswer(hand == question.expectedHand, dt)
                        qIndex++
                        shownAtMs = roundElapsedMs
                    },
                    faceColor = StudioSurfaceWhite,
                    lipColor = StudioShadowLip,
                    borderColor = StudioBorderSoft,
                    cornerRadius = 20.dp,
                    depth = 4.dp,
                    playClickSound = false,
                    modifier = Modifier
                        .weight(1f)
                        .height(92.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(hand.emoji, fontSize = 34.sp)
                        Text(hand.label, style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun ColorOfDeceptionGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val questions = remember(roundSeed) { PuzzleGenerator.generateStroopList(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val question = questions[qIndex % questions.size]
    val inkColor = chromaColor(question.inkColorIndex, colorblindMode)
    val inkShape = chromaShape(question.inkColorIndex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = "DOES THE WORD MATCH ITS COLOR?",
            style = MaterialTheme.typography.labelLarge,
            color = InkSecondary,
            textAlign = TextAlign.Center
        )

        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            borderColor = inkColor.copy(alpha = 0.45f),
            lipColor = StudioShadowLip,
            cornerRadius = 28.dp,
            lipHeight = 5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 42.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = question.wordText,
                    fontFamily = TelemetryMonoFont,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    color = inkColor
                )
                if (colorblindMode) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(inkColor.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "COLOR: $inkShape ${chromaLabel(question.inkColorIndex)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = inkColor
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Tactile3DButton(
                onClick = {
                    val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                    onAnswer(!question.isMatch, dt)
                    qIndex++
                    shownAtMs = roundElapsedMs
                },
                faceColor = if (colorblindMode) ColorblindAmber else CoralHero,
                lipColor = if (colorblindMode) ColorblindAmberDark else CoralHeroDark,
                cornerRadius = 20.dp,
                depth = 4.dp,
                playClickSound = false,
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
            ) {
                Text("✕ NO", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
            Tactile3DButton(
                onClick = {
                    val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                    onAnswer(question.isMatch, dt)
                    qIndex++
                    shownAtMs = roundElapsedMs
                },
                faceColor = MintSuccess,
                lipColor = MintSuccessDark,
                cornerRadius = 20.dp,
                depth = 4.dp,
                playClickSound = false,
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
            ) {
                Text("✓ YES", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
    }
}

@Composable
fun TapTheColorGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val boards = remember(roundSeed) { PuzzleGenerator.generateTapColorBoards(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var bIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var stepIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val board = boards[bIndex % boards.size]
    val expectedColorIdx = board.targetOrder[stepIndex % board.targetOrder.size]

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxGridWidth = minOf(330.dp, (maxHeight - 108.dp).coerceAtLeast(180.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            // Sequence Bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("TAP IN ORDER", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    board.targetOrder.forEachIndexed { i, cIdx ->
                        val isDone = i < stepIndex
                        val isCurrent = i == stepIndex
                        Box(
                            modifier = Modifier
                                .size(if (isCurrent) 48.dp else 40.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isDone) StudioSurfaceSoft else chromaColor(cIdx, colorblindMode))
                                .border(
                                    width = if (isCurrent) 3.dp else 1.dp,
                                    color = if (isCurrent) InkPrimary else StudioBorderSoft,
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isDone) "✓" else chromaShape(cIdx),
                                fontSize = if (isCurrent) 22.sp else 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDone) MintSuccess else Color.White
                            )
                        }
                    }
                }
            }

            // 3x3 Color+Shape Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxGridWidth),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (r in 0..2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (c in 0..2) {
                            val idx = r * 3 + c
                            val tileColorIdx = board.boardColors[idx]
                            Tactile3DButton(
                                onClick = {
                                    val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                    val isRight = tileColorIdx == expectedColorIdx
                                    onAnswer(isRight, dt)
                                    shownAtMs = roundElapsedMs
                                    if (isRight) {
                                        if (stepIndex + 1 >= board.targetOrder.size) {
                                            stepIndex = 0
                                            bIndex++
                                        } else {
                                            stepIndex++
                                        }
                                    }
                                },
                                faceColor = chromaColor(tileColorIdx, colorblindMode),
                                lipColor = chromaDark(tileColorIdx, colorblindMode),
                                cornerRadius = 18.dp,
                                depth = 4.dp,
                                playClickSound = false,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.08f)
                            ) {
                                Text(
                                    text = chromaShape(tileColorIdx),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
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
fun RapidSortingGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val round = remember(roundSeed) { PuzzleGenerator.generateRapidSortRound(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var cardIdx by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }
    val density = LocalDensity.current
    val swipeThresholdPx = remember(density) { with(density) { 24.dp.toPx() } }

    val currentCard = round.cards[cardIdx % round.cards.size]
    val nextCard = round.cards[(cardIdx + 1) % round.cards.size]

    fun submitSide(isLeftChoice: Boolean) {
        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
        onAnswer(isLeftChoice == currentCard.isLeftSide, dt)
        cardIdx++
        shownAtMs = roundElapsedMs
    }

    val rightFace = if (colorblindMode) ColorblindAmber else CoralHero
    val rightLip = if (colorblindMode) ColorblindAmberDark else CoralHeroDark
    var dragX by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isShort = maxHeight < 420.dp
        val cardSize = minOf(164.dp, (maxHeight * 0.34f).coerceIn(108.dp, 164.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(cardIdx) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragX = 0f },
                        onHorizontalDrag = { _, dx -> dragX += dx },
                        onDragEnd = {
                            if (dragX < -swipeThresholdPx) submitSide(true)
                            else if (dragX > swipeThresholdPx) submitSide(false)
                            dragX = 0f
                        }
                    )
                }
                .padding(horizontal = 18.dp, vertical = if (isShort) 6.dp else 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // Left & Right Anchor Bins
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TactileSurfaceCard(
                    surfaceColor = SkySoftTint,
                    borderColor = SkyPrimary,
                    cornerRadius = 18.dp,
                    lipHeight = 2.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = if (isShort) 8.dp else 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("◀ LEFT", style = MaterialTheme.typography.labelMedium, color = SkyText)
                        Text(
                            text = round.leftAnchors.joinToString("   "),
                            fontFamily = TelemetryMonoFont,
                            fontSize = if (isShort) 20.sp else 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }
                }
                TactileSurfaceCard(
                    surfaceColor = CoralSoftTint,
                    borderColor = rightFace,
                    cornerRadius = 18.dp,
                    lipHeight = 2.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = if (isShort) 8.dp else 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("RIGHT ▶", style = MaterialTheme.typography.labelMedium, color = rightLip)
                        Text(
                            text = round.rightAnchors.joinToString("   "),
                            fontFamily = TelemetryMonoFont,
                            fontSize = if (isShort) 20.sp else 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }
                }
            }

            // Stacked Cards (Peek + Front)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(StudioSurfaceSoft)
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "NEXT: ${nextCard.value}",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkMuted
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                TactileSurfaceCard(
                    surfaceColor = StudioSurfaceWhite,
                    borderColor = StudioBorderSoft,
                    lipColor = StudioShadowLip,
                    cornerRadius = 26.dp,
                    lipHeight = 5.dp,
                    modifier = Modifier.size(cardSize)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = currentCard.value,
                            fontFamily = TelemetryMonoFont,
                            fontSize = if (isShort) 44.sp else 62.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Tactile3DButton(
                    onClick = { submitSide(true) },
                    faceColor = SkyPrimary,
                    lipColor = SkyPrimaryDark,
                    cornerRadius = 20.dp,
                    depth = 4.dp,
                    playClickSound = false,
                    modifier = Modifier
                        .weight(1f)
                        .height(if (isShort) 52.dp else 68.dp)
                ) {
                    Text("◀ LEFT", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
                Tactile3DButton(
                    onClick = { submitSide(false) },
                    faceColor = rightFace,
                    lipColor = rightLip,
                    cornerRadius = 20.dp,
                    depth = 4.dp,
                    playClickSound = false,
                    modifier = Modifier
                        .weight(1f)
                        .height(if (isShort) 52.dp else 68.dp)
                ) {
                    Text("RIGHT ▶", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun ColorSwitchGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val puzzles = remember(roundSeed) { PuzzleGenerator.generateColorSwitchList(roundSeed) }
    val isPaused by rememberUpdatedState(LocalRoundPaused.current)
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var pIndex by remember(roundSeed) { mutableIntStateOf(0) }
    val puzzle = puzzles[pIndex % puzzles.size]
    val initialNonTargetStep = remember(puzzle) {
        val targetPos = puzzle.cycleOrder.indexOf(puzzle.targetColorIndex)
        if (targetPos >= 0 && puzzle.cycleOrder.size > 1) {
            (targetPos + 1) % puzzle.cycleOrder.size
        } else {
            0
        }
    }
    var cycleStep by remember(roundSeed) { mutableIntStateOf(initialNonTargetStep) }
    var catchLocked by remember(roundSeed, pIndex) { mutableStateOf(false) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val activeColorIdx = puzzle.cycleOrder[cycleStep % puzzle.cycleOrder.size]

    LaunchedEffect(roundSeed, pIndex) {
        catchLocked = false
        cycleStep = initialNonTargetStep
        shownAtMs = roundElapsedMs
        while (true) {
            pauseAwareDelay(puzzle.stepDurationMs.toLong()) { isPaused }
            val nextStep = (cycleStep + 1) % puzzle.cycleOrder.size
            cycleStep = nextStep
            if (puzzle.cycleOrder[nextStep] == puzzle.targetColorIndex) {
                shownAtMs = roundElapsedMs
            }
        }
    }

    val orbSlide by rememberPauseAwareLoopProgress(durationMs = 1400, pingPong = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
    ) {
        // Target Orb Badge
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(StudioSurfaceWhite)
                .border(2.dp, chromaColor(puzzle.targetColorIndex, colorblindMode), RoundedCornerShape(20.dp))
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("TARGET:", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(chromaColor(puzzle.targetColorIndex, colorblindMode)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = chromaShape(puzzle.targetColorIndex),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Text(
                text = chromaLabel(puzzle.targetColorIndex),
                fontFamily = TelemetryMonoFont,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = chromaColor(puzzle.targetColorIndex, colorblindMode)
            )
        }

        // Moving Kinetic Track
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(55.dp))
                .background(StudioSurfaceSoft)
                .border(2.dp, StudioBorderSoft, RoundedCornerShape(55.dp))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            val orbSize = 84.dp
            val maxOffset = (maxWidth - orbSize).coerceAtLeast(0.dp)
            Box(
                modifier = Modifier
                    .offset(x = maxOffset * orbSlide)
                    .size(orbSize)
                    .clip(CircleShape)
                    .background(chromaColor(activeColorIdx, colorblindMode))
                    .border(3.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = chromaShape(activeColorIdx),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Tactile3DButton(
            onClick = {
                if (catchLocked) return@Tactile3DButton
                val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                val matched = activeColorIdx == puzzle.targetColorIndex
                onAnswer(matched, dt)
                if (matched) {
                    catchLocked = true
                    pIndex++
                }
            },
            faceColor = SkyPrimary,
            lipColor = SkyPrimaryDark,
            cornerRadius = 22.dp,
            depth = 5.dp,
            playClickSound = false,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .height(74.dp)
        ) {
            Text("CATCH NOW!", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        }
    }
}
