package me.mindrush.ui.screens.games

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.mindrush.model.PuzzleGenerator
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.components.TactileSurfaceCard
import me.mindrush.ui.theme.ColorblindAmber
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroBright
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.DarkStageSurfaceBg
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
import me.mindrush.ui.theme.PastelLemonBg
import me.mindrush.ui.theme.SkyPrimary
import me.mindrush.ui.theme.SkyPrimaryBright
import me.mindrush.ui.theme.SkyPrimaryDark
import me.mindrush.ui.theme.SkySoftTint
import me.mindrush.ui.theme.SkyText
import me.mindrush.ui.theme.StudioBorderSoft
import me.mindrush.ui.theme.StudioShadowLip
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.TrophyGoldBright
import me.mindrush.ui.theme.TrophyGoldDark
import me.mindrush.ui.theme.VioletText
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// =====================================================================
// OBSERVATION, ACCURACY & SPEED MINI-GAMES (12 GAMES)
// ID 4: Touch The Number | ID 18: Touch The Number+ | ID 7: Matching
// ID 11: Bird Watching | ID 13: Reflection | ID 16: Rainfall
// ID 17: Path to Safety | ID 20: Quick Eye | ID 23: Drive The Gear
// ID 26: Break The Block | ID 27: Hexa-Chain | ID 30: Missing Pieces
// =====================================================================

@Composable
private fun obsColor(index: Int, colorblindMode: Boolean): Color = when (index % 4) {
    0 -> if (colorblindMode) ColorblindAmber else CoralHero
    1 -> SkyPrimary
    2 -> if (colorblindMode) MemoryViolet else MintSuccess
    else -> TrophyGold
}

private fun obsShape(index: Int): String = when (index % 4) {
    0 -> "▲"
    1 -> "●"
    2 -> "■"
    else -> "◆"
}

@Composable
fun TouchTheNumberGameCanvas(
    roundSeed: Long,
    plusMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val boards = remember(roundSeed, plusMode) { PuzzleGenerator.generateTouchNumberBoards(roundSeed, plusMode) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var bIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var nextStep by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val board = boards[bIndex % boards.size]
    val dim = board.gridDim
    val expectedValue = board.sortedValues.getOrNull(nextStep) ?: 0

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxGridWidth = minOf(340.dp, (maxHeight - 84.dp).coerceAtLeast(180.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SkySoftTint)
                    .border(1.5.dp, SkyPrimary, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 7.dp)
            ) {
                Text(
                    text = if (plusMode) {
                        "TAP SMALLEST → BIGGEST (${nextStep}/${board.sortedValues.size})"
                    } else {
                        "TAP NEXT: $expectedValue  (${nextStep}/${board.sortedValues.size})"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyText
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxGridWidth),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            for (r in 0 until dim) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (c in 0 until dim) {
                        val idx = r * dim + c
                        val item = board.tiles[idx]
                        val isCleared = item.numericValue < expectedValue
                        if (isCleared) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MintSoftTint.copy(alpha = 0.6f))
                                    .border(1.dp, MintSuccess.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✓", color = MintSuccess, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Tactile3DButton(
                                onClick = {
                                    val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                    val ok = item.numericValue == expectedValue
                                    onAnswer(ok, dt)
                                    shownAtMs = roundElapsedMs
                                    if (ok) {
                                        if (nextStep + 1 >= board.sortedValues.size) {
                                            nextStep = 0
                                            bIndex++
                                        } else {
                                            nextStep++
                                        }
                                    }
                                },
                                faceColor = StudioSurfaceWhite,
                                lipColor = StudioShadowLip,
                                borderColor = StudioBorderSoft,
                                cornerRadius = 16.dp,
                                depth = 3.dp,
                                playClickSound = false,
                                contentPadding = PaddingValues(2.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            ) {
                                Text(
                                    text = item.label,
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = if (item.label.length > 3) 16.sp else if (dim == 4) 20.sp else 26.sp,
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
    }
}

@Composable
fun MatchingGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val boards = remember(roundSeed) { PuzzleGenerator.generateMatchingBoards(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var bIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var firstIndex by remember(roundSeed) { mutableIntStateOf(-1) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val board = boards[bIndex % boards.size]

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxGridWidth = minOf(330.dp, (maxHeight - 84.dp).coerceAtLeast(180.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = "FIND THE 2 MATCHING SYMBOLS!",
                style = MaterialTheme.typography.labelLarge,
                color = CoralHero
            )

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
                        val sym = board.items[idx]
                        val isSelected = idx == firstIndex
                        val tint = obsColor(sym.colorIndex, colorblindMode)
                        Tactile3DButton(
                            onClick = {
                                when {
                                    firstIndex == idx -> firstIndex = -1
                                    firstIndex == -1 -> {
                                        GameSoundEngine.playSoftStep()
                                        firstIndex = idx
                                    }
                                    else -> {
                                        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                        val firstSym = board.items[firstIndex]
                                        val isTwin = firstSym.symbolId == sym.symbolId
                                        onAnswer(isTwin, dt)
                                        firstIndex = -1
                                        if (isTwin) {
                                            bIndex++
                                            shownAtMs = roundElapsedMs
                                        }
                                    }
                                }
                            },
                            faceColor = if (isSelected) tint else StudioSurfaceWhite,
                            lipColor = if (isSelected) InkPrimary else StudioShadowLip,
                            borderColor = if (isSelected) InkPrimary else tint.copy(alpha = 0.45f),
                            cornerRadius = 18.dp,
                            depth = 4.dp,
                            playClickSound = false,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.06f)
                        ) {
                            Text(
                                text = sym.glyph,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else tint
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
fun BirdWatchingGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val puzzles = remember(roundSeed) { PuzzleGenerator.generateBirdWatchingList(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var pIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val puzzle = puzzles[pIndex % puzzles.size]
    val targetColor = obsColor(puzzle.targetColorIndex, colorblindMode)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(StudioSurfaceWhite)
                .border(2.dp, targetColor, RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("COUNT THESE BIRDS:", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(targetColor),
                contentAlignment = Alignment.Center
            ) {
                Text(obsShape(puzzle.targetColorIndex), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Flock Sky Canvas
        val borderSoft = StudioBorderSoft
        val birdColors = List(4) { i -> obsColor(i, colorblindMode) }
        val trophyGold = TrophyGold
        val birdEyePupil = Color(0xFF1E1B2E)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 10.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(SkySoftTint, StudioSurfaceWhite)))
                .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(24.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Perch wire lines positioned beneath each of the 4 bird rows without clipping bottom birds
                listOf(0.18f, 0.43f, 0.68f, 0.93f).forEach { yFrac ->
                    drawLine(
                        color = borderSoft,
                        start = Offset(0f, size.height * yFrac),
                        end = Offset(size.width, size.height * yFrac),
                        strokeWidth = 2.dp.toPx()
                    )
                }
                val padX = 24.dp.toPx()
                val padY = 20.dp.toPx()
                puzzle.birds.forEach { bird ->
                    val bx = (bird.xFraction * size.width).coerceIn(padX, (size.width - padX).coerceAtLeast(padX))
                    val by = (bird.yFraction * size.height).coerceIn(padY, (size.height - padY).coerceAtLeast(padY))
                    val c = birdColors[bird.colorIndex % 4]
                    val dir = if (bird.facingRight) 1f else -1f
                    // Body
                    drawCircle(color = c, radius = 15.dp.toPx(), center = Offset(bx, by))
                    // Wing highlight
                    drawCircle(color = Color.White.copy(alpha = 0.35f), radius = 7.dp.toPx(), center = Offset(bx - dir * 3.dp.toPx(), by + 2.dp.toPx()))
                    // Beak
                    val beak = Path().apply {
                        moveTo(bx + dir * 13.dp.toPx(), by - 3.dp.toPx())
                        lineTo(bx + dir * 21.dp.toPx(), by)
                        lineTo(bx + dir * 13.dp.toPx(), by + 4.dp.toPx())
                        close()
                    }
                    drawPath(beak, trophyGold)
                    // Eye
                    drawCircle(Color.White, radius = 3.2.dp.toPx(), center = Offset(bx + dir * 6.dp.toPx(), by - 4.dp.toPx()))
                    drawCircle(birdEyePupil, radius = 1.6.dp.toPx(), center = Offset(bx + dir * 6.8.dp.toPx(), by - 4.dp.toPx()))
                    // Colorblind-safe shape emblem drawn on ALL birds when enabled
                    if (colorblindMode) {
                        val sx = bx - dir * 4.dp.toPx()
                        val sy = by + 3.dp.toPx()
                        val rShape = 4.2.dp.toPx()
                        when (bird.colorIndex % 4) {
                            0 -> { // Triangle ▲
                                val tri = Path().apply {
                                    moveTo(sx, sy - rShape)
                                    lineTo(sx - rShape, sy + rShape)
                                    lineTo(sx + rShape, sy + rShape)
                                    close()
                                }
                                drawPath(tri, Color.White)
                            }
                            1 -> { // Circle ●
                                drawCircle(Color.White, radius = rShape * 0.9f, center = Offset(sx, sy))
                            }
                            2 -> { // Square ■
                                drawRect(
                                    color = Color.White,
                                    topLeft = Offset(sx - rShape * 0.85f, sy - rShape * 0.85f),
                                    size = Size(rShape * 1.7f, rShape * 1.7f)
                                )
                            }
                            else -> { // Diamond ◆
                                val dia = Path().apply {
                                    moveTo(sx, sy - rShape)
                                    lineTo(sx + rShape, sy)
                                    lineTo(sx, sy + rShape)
                                    lineTo(sx - rShape, sy)
                                    close()
                                }
                                drawPath(dia, Color.White)
                            }
                        }
                    }
                }
            }
        }

        // 4 Count Choices
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            puzzle.choices.forEach { countVal ->
                Tactile3DButton(
                    onClick = {
                        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                        onAnswer(countVal == puzzle.correctCount, dt)
                        pIndex++
                        shownAtMs = roundElapsedMs
                    },
                    faceColor = StudioSurfaceWhite,
                    lipColor = StudioShadowLip,
                    borderColor = StudioBorderSoft,
                    cornerRadius = 18.dp,
                    depth = 4.dp,
                    playClickSound = false,
                    modifier = Modifier
                        .weight(1f)
                        .height(66.dp)
                ) {
                    Text(
                        text = "$countVal",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun ReflectionGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val puzzles = remember(roundSeed) { PuzzleGenerator.generateReflectionPuzzles(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var pIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }
    val haptic = LocalHapticFeedback.current

    val puzzle = puzzles[pIndex % puzzles.size]
    val dim = puzzle.gridDim // 4

    fun onSlotTap(slot: Int) {
        if (slot == puzzle.entrySlot) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
        onAnswer(slot == puzzle.exitSlot, dt)
        pIndex++
        shownAtMs = roundElapsedMs
    }

    @Composable
    fun SlotChip(slot: Int, entryArrow: String, modifier: Modifier = Modifier) {
        val isEntry = slot == puzzle.entrySlot
        Box(
            modifier = modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = !isEntry) { onSlotTap(slot) },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isEntry) CoralHero else SkySoftTint)
                    .border(1.5.dp, if (isEntry) CoralHeroDark else SkyPrimary, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isEntry) entryArrow else "•",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isEntry) Color.White else SkyText
                )
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val boardSize = minOf(maxWidth - 104.dp, maxHeight - 136.dp).coerceIn(140.dp, 224.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = "WHERE DOES THE LASER COME OUT?",
                style = MaterialTheme.typography.labelLarge,
                color = CoralHero
            )

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Top Slots: 0..3
                Row(
                    modifier = Modifier.width(boardSize),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (c in 0 until dim) SlotChip(slot = c, entryArrow = "▼")
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Left Slots: 15 down to 12 (top->bottom)
                    Column(
                        modifier = Modifier.height(boardSize),
                        verticalArrangement = Arrangement.SpaceAround
                    ) {
                        for (r in 0 until dim) SlotChip(slot = 15 - r, entryArrow = "▶")
                    }

                    // 4x4 Mirror Box
                    val mirrorGridColor = StudioBorderSoft
                    val slashViolet = MemoryViolet
                    val backslashSky = SkyPrimary
                    Canvas(
                        modifier = Modifier
                            .size(boardSize)
                            .clip(RoundedCornerShape(18.dp))
                            .background(StudioSurfaceWhite)
                            .border(2.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                    ) {
                        val cell = size.width / dim
                        for (i in 1 until dim) {
                            drawLine(mirrorGridColor, Offset(cell * i, 0f), Offset(cell * i, size.height), strokeWidth = 1.dp.toPx())
                            drawLine(mirrorGridColor, Offset(0f, cell * i), Offset(size.width, cell * i), strokeWidth = 1.dp.toPx())
                        }
                        for (r in 0 until dim) {
                            for (c in 0 until dim) {
                                val m = puzzle.mirrors[r * dim + c]
                                if (m != 0) {
                                    val pad = cell * 0.22f
                                    val x0 = c * cell + pad
                                    val x1 = (c + 1) * cell - pad
                                    val y0 = r * cell + pad
                                    val y1 = (r + 1) * cell - pad
                                    if (m == 1) { // '/'
                                        drawLine(slashViolet, Offset(x0, y1), Offset(x1, y0), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
                                    } else { // '\'
                                        drawLine(backslashSky, Offset(x0, y0), Offset(x1, y1), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
                                    }
                                }
                            }
                        }
                    }

                    // Right Slots: 4..7 (top->bottom)
                    Column(
                        modifier = Modifier.height(boardSize),
                        verticalArrangement = Arrangement.SpaceAround
                    ) {
                        for (r in 0 until dim) SlotChip(slot = 4 + r, entryArrow = "◀")
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Bottom Slots: 11 down to 8 (left->right)
                Row(
                    modifier = Modifier.width(boardSize),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (c in 0 until dim) SlotChip(slot = 11 - c, entryArrow = "▲")
                }
            }
        }
        }
    }
}

@Composable
fun RainfallGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val lanes = remember(roundSeed) { PuzzleGenerator.generateRainfallLanes(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var headIdx by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val expectedLane = lanes[headIdx % lanes.size]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "TAP THE LANE WITH THE LOWEST DROP!",
            style = MaterialTheme.typography.labelLarge,
            color = SkyText
        )

        // 4-Row Falling Queue across 4 Lanes
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(StudioSurfaceWhite)
                .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(22.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (rowOffset in 3 downTo 0) {
                val dropLane = lanes[(headIdx + rowOffset) % lanes.size]
                val isTargetRow = rowOffset == 0
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (lane in 0 until 4) {
                        val hasDrop = lane == dropLane
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        hasDrop && isTargetRow -> SkyPrimary
                                        hasDrop -> SkyPrimaryBright.copy(alpha = 0.45f)
                                        isTargetRow -> CoralSoftTint.copy(alpha = 0.55f)
                                        else -> StudioSurfaceSoft.copy(alpha = 0.5f)
                                    }
                                )
                                .border(
                                    width = if (hasDrop && isTargetRow) 2.5.dp else 1.dp,
                                    color = if (hasDrop && isTargetRow) SkyPrimaryDark else StudioBorderSoft,
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (hasDrop) {
                                if (isTargetRow) {
                                    val dropHighlight = SkyPrimaryBright.copy(alpha = 0.55f)
                                    Canvas(modifier = Modifier.size(24.dp)) {
                                        val w = size.width
                                        val h = size.height
                                        val drop = Path().apply {
                                            moveTo(w * 0.5f, h * 0.08f)
                                            cubicTo(w * 0.88f, h * 0.48f, w * 0.88f, h * 0.92f, w * 0.5f, h * 0.92f)
                                            cubicTo(w * 0.12f, h * 0.92f, w * 0.12f, h * 0.48f, w * 0.5f, h * 0.08f)
                                            close()
                                        }
                                        drawPath(drop, Color.White)
                                        drawCircle(
                                            color = dropHighlight,
                                            radius = w * 0.11f,
                                            center = Offset(w * 0.42f, h * 0.62f)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.9f))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4 Lane Bumpers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (lane in 0 until 4) {
                Tactile3DButton(
                    onClick = {
                        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                        val ok = lane == expectedLane
                        onAnswer(ok, dt)
                        shownAtMs = roundElapsedMs
                        if (ok) headIdx++
                    },
                    faceColor = SkyPrimary,
                    lipColor = SkyPrimaryDark,
                    cornerRadius = 18.dp,
                    depth = 4.dp,
                    playClickSound = false,
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp)
                ) {
                    Text(
                        text = "${lane + 1}",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun PathToSafetyGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val boards = remember(roundSeed) { PuzzleGenerator.generatePathSafetyBoards(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var bIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var runnerCell by remember(roundSeed) { mutableIntStateOf(0) }
    var visited by remember(roundSeed) { mutableStateOf(setOf(0)) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }
    val haptic = LocalHapticFeedback.current

    val board = boards[bIndex % boards.size]
    val dim = board.gridDim

    fun isAdjacent(a: Int, b: Int): Boolean {
        val ra = a / dim; val ca = a % dim
        val rb = b / dim; val cb = b % dim
        return abs(ra - rb) + abs(ca - cb) == 1
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxBoardSize = minOf(320.dp, (maxHeight - 84.dp).coerceAtLeast(180.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = "TAP SAFE SQUARES TO REACH ★!",
                style = MaterialTheme.typography.labelLarge,
                color = MintText
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxBoardSize)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(StudioSurfaceWhite)
                    .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(22.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            for (r in 0 until dim) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (c in 0 until dim) {
                        val idx = r * dim + c
                        val isRunner = idx == runnerCell
                        val isGoal = idx == board.goalIndex
                        val isHazard = idx in board.hazards
                        val isVisited = idx in visited
                        val canStep = isAdjacent(runnerCell, idx)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        isRunner -> SkyPrimary
                                        isGoal -> MintSuccess
                                        isHazard -> CoralSoftTint
                                        isVisited -> SkySoftTint
                                        else -> StudioSurfaceSoft
                                    }
                                )
                                .border(
                                    width = if (canStep && !isHazard) 2.dp else 1.dp,
                                    color = when {
                                        isRunner -> SkyPrimaryDark
                                        isGoal -> MintSuccessDark
                                        isHazard -> CoralHero.copy(alpha = 0.45f)
                                        canStep -> SkyPrimary
                                        else -> StudioBorderSoft
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = canStep) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                    when {
                                        isHazard -> {
                                            onAnswer(false, dt)
                                            runnerCell = board.startIndex
                                            visited = setOf(board.startIndex)
                                        }
                                        isGoal -> {
                                            onAnswer(true, dt)
                                            bIndex++
                                            runnerCell = 0
                                            visited = setOf(0)
                                            shownAtMs = roundElapsedMs
                                        }
                                        else -> {
                                            GameSoundEngine.playSoftStep()
                                            runnerCell = idx
                                            visited = visited + idx
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when {
                                    isRunner -> "●"
                                    isGoal -> "★"
                                    isHazard -> "✕"
                                    else -> ""
                                },
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isRunner || isGoal -> Color.White
                                    isHazard -> CoralHero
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
}

@Composable
fun QuickEyeGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val puzzles = remember(roundSeed) { PuzzleGenerator.generateQuickEyeList(roundSeed) }
    val isPaused by rememberUpdatedState(LocalRoundPaused.current)
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var pIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var replayCount by remember(roundSeed) { mutableIntStateOf(0) }
    var answeredLock by remember(roundSeed, pIndex) { mutableStateOf(false) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }
    var dashProgress by remember(roundSeed) { mutableFloatStateOf(0f) }

    val puzzle = puzzles[pIndex % puzzles.size]

    LaunchedEffect(roundSeed, pIndex, replayCount) {
        answeredLock = false
        dashProgress = 0f
        pauseAwareDelay(200L) { isPaused }
        shownAtMs = roundElapsedMs
        runPauseAwareAnimation(
            durationMs = puzzle.speedDurationMs,
            isPausedProvider = { isPaused }
        ) { progress ->
            dashProgress = progress
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("WHICH SYMBOL FLASHED BY?", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(CoralSoftTint)
                    .border(1.dp, CoralHero, RoundedCornerShape(50))
                    .clickable { replayCount++ }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Replay", style = MaterialTheme.typography.labelMedium, color = CoralHero)
            }
        }

        // High-Speed Viewport Slit
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DarkStageSurfaceBg)
                .border(3.dp, CoralHero, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.CenterStart
        ) {
            val glyphSize = 72.dp
            val xOffset = -glyphSize + (maxWidth + glyphSize) * dashProgress
            Box(
                modifier = Modifier
                    .offset(x = xOffset)
                    .size(glyphSize),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = puzzle.targetSymbol,
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Bold,
                    color = TrophyGoldBright
                )
            }
        }

        // 4 Symbol Choices
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            puzzle.choices.forEach { sym ->
                Tactile3DButton(
                    onClick = {
                        if (answeredLock) return@Tactile3DButton
                        answeredLock = true
                        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                        onAnswer(sym == puzzle.targetSymbol, dt)
                        pIndex++
                    },
                    enabled = !answeredLock,
                    faceColor = StudioSurfaceWhite,
                    lipColor = StudioShadowLip,
                    borderColor = StudioBorderSoft,
                    cornerRadius = 18.dp,
                    depth = 4.dp,
                    playClickSound = false,
                    modifier = Modifier
                        .weight(1f)
                        .height(74.dp)
                ) {
                    Text(sym, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                }
            }
        }
    }
}

@Composable
fun DriveTheGearGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val puzzles = remember(roundSeed) { PuzzleGenerator.generateGearTrainList(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var pIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val puzzle = puzzles[pIndex % puzzles.size]

    val spinProgress by rememberPauseAwareLoopProgress(durationMs = 2600, pingPong = false)
    val baseAngle = spinProgress * 360f

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val gearCardHeight = if (maxHeight < 420.dp) 148.dp else 210.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = "WHICH WAY DOES THE RED GEAR SPIN?",
                style = MaterialTheme.typography.labelLarge,
                color = InkSecondary,
                textAlign = TextAlign.Center
            )

            TactileSurfaceCard(
                surfaceColor = StudioSurfaceWhite,
                cornerRadius = 24.dp,
                lipHeight = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(gearCardHeight)
            ) {
            val gearBeltColor = TrophyGold
            val gearSky = SkyPrimary
            val gearCoral = CoralHero
            val gearViolet = MemoryViolet
            val gearHubBg = StudioSurfaceWhite
            val gearQuestionColor = CoralHeroDark
            Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                val n = puzzle.gearCount
                val stepX = size.width / (n + 0.4f)
                val radius = (stepX * 0.48f).coerceAtMost(36.dp.toPx())
                val cy = size.height * 0.52f
                val startX = (size.width - stepX * (n - 1)) / 2f

                // Draw open belt bridge if present
                puzzle.beltLinkAfterIndex?.let { bIdx ->
                    val x1 = startX + bIdx * stepX
                    val x2 = startX + (bIdx + 1) * stepX
                    drawLine(gearBeltColor, Offset(x1, cy - radius * 0.85f), Offset(x2, cy - radius * 0.85f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(gearBeltColor, Offset(x1, cy + radius * 0.85f), Offset(x2, cy + radius * 0.85f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                }

                for (i in 0 until n) {
                    val cx = startX + i * stepX
                    val isDrive = i == 0
                    val isTarget = i == n - 1
                    val gearColor = when {
                        isDrive -> gearSky
                        isTarget -> gearCoral
                        else -> gearViolet
                    }
                    val spinAngle = if (isDrive) {
                        if (puzzle.driveClockwise) baseAngle else -baseAngle
                    } else 0f

                    rotate(degrees = spinAngle, pivot = Offset(cx, cy)) {
                        for (tooth in 0 until 8) {
                            val rad = (tooth * 45.0) * (PI / 180.0)
                            val sx = cx + (radius * 0.72f * cos(rad)).toFloat()
                            val sy = cy + (radius * 0.72f * sin(rad)).toFloat()
                            val ex = cx + (radius * 1.12f * cos(rad)).toFloat()
                            val ey = cy + (radius * 1.12f * sin(rad)).toFloat()
                            drawLine(gearColor, Offset(sx, sy), Offset(ex, ey), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                        }
                        drawCircle(color = gearColor, radius = radius * 0.82f, center = Offset(cx, cy))
                        drawCircle(color = gearHubBg, radius = radius * 0.34f, center = Offset(cx, cy))
                    }

                    if (isTarget) {
                        // Draw crisp vector '?' inside stationary red target gear hub
                        val qW = radius * 0.16f
                        val qTop = cy - radius * 0.18f
                        val qPath = Path().apply {
                            moveTo(cx - qW, qTop + qW * 0.3f)
                            cubicTo(cx - qW, qTop - qW * 0.6f, cx + qW, qTop - qW * 0.6f, cx + qW, qTop + qW * 0.2f)
                            cubicTo(cx + qW, qTop + qW * 0.9f, cx, qTop + qW * 0.85f, cx, cy + radius * 0.04f)
                        }
                        drawPath(qPath, gearQuestionColor, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
                        drawCircle(gearQuestionColor, radius = 1.6.dp.toPx(), center = Offset(cx, cy + radius * 0.16f))
                    }
                }
            }

            // Drive & Target labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (puzzle.driveClockwise) "START: ↻ RIGHT" else "START: ↺ LEFT",
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyText
                )
                if (puzzle.beltLinkAfterIndex != null) {
                    Text("GOLD BELT = SAME WAY", style = MaterialTheme.typography.labelMedium, color = GoldText)
                }
                Text("RED GEAR: ?", style = MaterialTheme.typography.labelLarge, color = CoralHero)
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
                    onAnswer(!puzzle.targetIsClockwise, dt)
                    pIndex++
                    shownAtMs = roundElapsedMs
                },
                faceColor = MemoryViolet,
                lipColor = MemoryVioletDark,
                cornerRadius = 20.dp,
                depth = 4.dp,
                playClickSound = false,
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
            ) {
                Text("↺ LEFT (CCW)", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Tactile3DButton(
                onClick = {
                    val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                    onAnswer(puzzle.targetIsClockwise, dt)
                    pIndex++
                    shownAtMs = roundElapsedMs
                },
                faceColor = SkyPrimary,
                lipColor = SkyPrimaryDark,
                cornerRadius = 20.dp,
                depth = 4.dp,
                playClickSound = false,
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
            ) {
                Text("↻ RIGHT (CW)", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
        }
        }
    }
}

@Composable
fun BreakTheBlockGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val targets = remember(roundSeed) { PuzzleGenerator.generateBreakBlockTargets(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var bIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var hitsRemaining by remember(roundSeed) { mutableIntStateOf(targets.first()) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }
    val blockScale = remember { Animatable(1f) }
    val haptic = LocalHapticFeedback.current

    val initialTarget = targets[bIndex % targets.size]
    val crackFraction = 1f - (hitsRemaining.toFloat() / initialTarget.toFloat().coerceAtLeast(1f))

    LaunchedEffect(hitsRemaining, bIndex) {
        blockScale.snapTo(0.91f)
        blockScale.animateTo(1f, spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.5f))
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val blockSize = minOf(230.dp, (maxHeight * 0.56f).coerceIn(140.dp, 230.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = "TAP FAST TO BREAK THE BLOCK!",
                style = MaterialTheme.typography.labelLarge,
                color = CoralHero
            )

            Box(
                modifier = Modifier
                    .size(blockSize)
                    .scale(blockScale.value)
                    .clip(RoundedCornerShape(34.dp))
                .background(Brush.verticalGradient(listOf(CoralHeroBright, CoralHero)))
                .border(4.dp, CoralHeroDark, RoundedCornerShape(34.dp))
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (hitsRemaining <= 1) {
                        val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                        onAnswer(true, dt)
                        val nextIdx = bIndex + 1
                        bIndex = nextIdx
                        hitsRemaining = targets[nextIdx % targets.size]
                        shownAtMs = roundElapsedMs
                    } else {
                        GameSoundEngine.playSoftStep()
                        hitsRemaining--
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val crackCount = (crackFraction * 7f).toInt()
                for (i in 0 until crackCount) {
                    val angle = (i * 52.0 + 18.0) * (PI / 180.0)
                    val len = size.minDimension * (0.28f + 0.18f * crackFraction)
                    drawLine(
                        color = Color.White.copy(alpha = 0.75f),
                        start = Offset(cx, cy),
                        end = Offset(cx + (len * cos(angle)).toFloat(), cy + (len * sin(angle)).toFloat()),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$hitsRemaining",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text("HITS LEFT", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.88f))
            }
        }
        }
    }
}

@Composable
fun HexaChainGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val puzzles = remember(roundSeed) { PuzzleGenerator.generateHexaChainList(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var pIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var selectedChain by remember(roundSeed) { mutableStateOf(emptyList<Int>()) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }
    val haptic = LocalHapticFeedback.current

    val puzzle = puzzles[pIndex % puzzles.size]

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxArenaSize = minOf(286.dp, (maxHeight - 92.dp).coerceAtLeast(176.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            // Target 3-symbol Chain Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("ORDER:", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
                puzzle.targetChainSymbols.forEachIndexed { idx, symId ->
                    val done = idx < selectedChain.size
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (done) StudioSurfaceSoft else obsColor(symId, colorblindMode))
                            .border(2.dp, if (idx == selectedChain.size) InkPrimary else StudioBorderSoft, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (done) "✓" else obsShape(symId),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (done) MintSuccess else Color.White
                        )
                    }
                    if (idx < 2) Text("→", color = InkMuted, fontWeight = FontWeight.Bold)
                }
            }

            // 7-Hex Honeycomb Arena
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxArenaSize)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(StudioSurfaceWhite)
                    .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(28.dp))
            ) {
            val hexSize = maxWidth * 0.252f
            val centerX = (maxWidth - hexSize) / 2f
            val centerY = (maxHeight - hexSize) / 2f
            val ringR = maxWidth * 0.294f

            for (hexIdx in 0 until 7) {
                val (dx, dy) = if (hexIdx == 0) {
                    0.dp to 0.dp
                } else {
                    val angle = ((hexIdx - 1) * 60.0 - 90.0) * (PI / 180.0)
                    (ringR * cos(angle).toFloat()) to (ringR * sin(angle).toFloat())
                }
                val symId = puzzle.hexSymbols[hexIdx]
                val isSelected = hexIdx in selectedChain
                val accent = obsColor(symId, colorblindMode)

                Box(
                    modifier = Modifier
                        .offset(x = centerX + dx, y = centerY + dy)
                        .size(hexSize)
                        .clip(CircleShape)
                        .background(if (isSelected) DarkStageSurfaceBg else accent)
                        .border(3.dp, if (isSelected) TrophyGoldBright else Color.White, CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (selectedChain.lastOrNull() == hexIdx) {
                                GameSoundEngine.playSoftStep()
                                selectedChain = selectedChain.dropLast(1)
                                return@clickable
                            }
                            val expectedSym = puzzle.targetChainSymbols[selectedChain.size]
                            val isValidAdj = selectedChain.isEmpty() ||
                                (hexIdx !in selectedChain && hexIdx in PuzzleGenerator.hexNeighbors(selectedChain.last()))
                            if (isValidAdj && symId == expectedSym) {
                                val nextChain = selectedChain + hexIdx
                                if (nextChain.size >= 3) {
                                    val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                    onAnswer(true, dt)
                                    selectedChain = emptyList()
                                    pIndex++
                                    shownAtMs = roundElapsedMs
                                } else {
                                    GameSoundEngine.playPadHighlight(nextChain.size)
                                    selectedChain = nextChain
                                }
                            } else {
                                val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                onAnswer(false, dt)
                                selectedChain = emptyList()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = obsShape(symId),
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

@Composable
fun MissingPiecesGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val puzzles = remember(roundSeed) { PuzzleGenerator.generateMissingPiecesList(roundSeed) }
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var pIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val puzzle = puzzles[pIndex % puzzles.size]

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isShort = maxHeight < 440.dp
        val boardSize = if (isShort) 124.dp else 168.dp
        val optionHeight = if (isShort) 74.dp else 98.dp
        val optionCanvasSize = if (isShort) 48.dp else 64.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = "WHICH PIECE FITS THE HOLE?",
                style = MaterialTheme.typography.labelLarge,
                color = VioletText
            )

            // Blueprint Cutout Board
            val cutoutBg = StudioSurfaceWhite
            val filledCellBg = MemoryViolet
            TactileSurfaceCard(
                surfaceColor = MemoryVioletTint,
                borderColor = MemoryViolet,
                lipColor = MemoryVioletDark,
                cornerRadius = 24.dp,
                lipHeight = 4.dp,
                modifier = Modifier.size(boardSize)
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(if (isShort) 12.dp else 18.dp)) {
                    val cell = size.width / 3f
                    val gap = 4.dp.toPx()
                    for (i in 0 until 9) {
                        val r = i / 3; val c = i % 3
                        val isCutout = puzzle.cutoutMask[i]
                        drawRoundRect(
                            color = if (isCutout) cutoutBg else filledCellBg,
                            topLeft = Offset(c * cell + gap / 2f, r * cell + gap / 2f),
                            size = Size(cell - gap, cell - gap),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }
                }
            }

            // 4 Candidate Shards (2x2)
            val candidateColor = CoralHero
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 340.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (row in 0..1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (col in 0..1) {
                            val optIdx = row * 2 + col
                            val mask = puzzle.options[optIdx]
                            Tactile3DButton(
                                onClick = {
                                    val dt = (roundElapsedMs - shownAtMs).coerceAtLeast(0L)
                                    onAnswer(optIdx == puzzle.correctOptionIndex, dt)
                                    pIndex++
                                    shownAtMs = roundElapsedMs
                                },
                                faceColor = StudioSurfaceWhite,
                                lipColor = StudioShadowLip,
                                borderColor = StudioBorderSoft,
                                cornerRadius = 18.dp,
                                depth = 4.dp,
                                playClickSound = false,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(optionHeight)
                            ) {
                                Canvas(modifier = Modifier.size(optionCanvasSize)) {
                                    val cell = size.width / 3f
                                    val gap = 3.dp.toPx()
                                    for (i in 0 until 9) {
                                        if (mask[i]) {
                                            val r = i / 3; val c = i % 3
                                            drawRoundRect(
                                                color = candidateColor,
                                                topLeft = Offset(c * cell + gap / 2f, r * cell + gap / 2f),
                                                size = Size(cell - gap, cell - gap),
                                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
