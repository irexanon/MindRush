package me.mindrush.ui.screens.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChangeHistory
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Hexagon
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.AdaptiveSingleLineText
import me.mindrush.ui.components.LocalAdaptiveStageMetrics
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.components.TactileSurfaceCard
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.CoralTextDark
import me.mindrush.ui.theme.DisplayFont
import me.mindrush.ui.theme.GoldText
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.MemoryVioletDark
import me.mindrush.ui.theme.MemoryVioletTint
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
import me.mindrush.ui.theme.TrophyGoldTint
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

// =====================================================================
// EXTRA SPATIAL, OBSERVATION & MEMORY MINI-GAMES (IDs 41..50)
// =====================================================================

private fun mirrorGrid3x3(cells: Set<Int>): Set<Int> {
    return cells.map { idx ->
        val r = idx / 3
        val c = idx % 3
        r * 3 + (2 - c)
    }.toSet()
}

private fun rotateGrid3x3CW(cells: Set<Int>): Set<Int> {
    return cells.map { idx ->
        val r = idx / 3
        val c = idx % 3
        c * 3 + (2 - r)
    }.toSet()
}

@Composable
private fun MiniGrid3x3Preview(
    filledCells: Set<Int>,
    accentCell: Int? = null,
    fillColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        for (r in 0 until 3) {
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (c in 0 until 3) {
                    val idx = r * 3 + c
                    val color = when {
                        idx == accentCell -> CoralHero
                        idx in filledCells -> fillColor
                        else -> StudioSurfaceSoft
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(color)
                    )
                }
            }
        }
    }
}

// 41. MIRROR IMAGE (Horizontal Flip Match)
private data class MirrorProblem(
    val source: Set<Int>,
    val answer: Set<Int>,
    val options: List<Set<Int>>
)

@Composable
fun MirrorMatchGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val problem = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 3929L)
        val asymmetricBases = listOf(
            setOf(0, 3, 6, 7),
            setOf(0, 1, 3, 7),
            setOf(0, 4, 6, 7),
            setOf(1, 2, 3, 6),
            setOf(0, 1, 4, 8),
            setOf(2, 4, 6, 7),
            setOf(0, 3, 4, 5),
            setOf(1, 3, 4, 6)
        )
        var base = asymmetricBases[rng.nextInt(asymmetricBases.size)]
        repeat(rng.nextInt(4)) { base = rotateGrid3x3CW(base) }
        val answer = mirrorGrid3x3(base)
        val distractors = mutableListOf<Set<Int>>()
        val candidates = listOf(
            base,
            rotateGrid3x3CW(answer),
            rotateGrid3x3CW(rotateGrid3x3CW(answer)),
            rotateGrid3x3CW(base),
            mirrorGrid3x3(rotateGrid3x3CW(base))
        ).distinct().filter { it != answer }
        distractors.addAll(candidates.take(3))
        while (distractors.size < 3) {
            val alt = (0..8).shuffled(rng).take(4).toSet()
            if (alt != answer && alt !in distractors) distractors.add(alt)
        }
        MirrorProblem(base, answer, (distractors + listOf(answer)).shuffled(rng))
    }

    val stage = LocalAdaptiveStageMetrics.current
    val previewCardSize = (stage.stageHeight * 0.25f).coerceIn(112.dp, 168.dp)
    val optBtnHeight = stage.buttonHeight2x2
    val optPreviewSize = (optBtnHeight * 0.72f).coerceIn(48.dp, 88.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = "TAP THE LEFT ↔ RIGHT MIRROR",
            style = MaterialTheme.typography.labelLarge,
            color = MemoryViolet,
            letterSpacing = 1.1.sp
        )

        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            borderColor = StudioBorderSoft,
            lipColor = StudioShadowLip,
            cornerRadius = 22.dp,
            lipHeight = 4.dp,
            modifier = Modifier.size(previewCardSize)
        ) {
            MiniGrid3x3Preview(
                filledCells = problem.source,
                fillColor = MemoryViolet,
                modifier = Modifier.fillMaxSize().padding(14.dp)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            problem.options.chunked(2).forEachIndexed { rIdx, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEachIndexed { cIdx, opt ->
                        Tactile3DButton(
                            onClick = {
                                val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(100L)
                                onAnswer(opt == problem.answer, rt)
                                qIndex += 1
                                shownAtMs = roundElapsedMs
                            },
                            faceColor = StudioSurfaceWhite,
                            lipColor = StudioShadowLip,
                            cornerRadius = 20.dp,
                            depth = 4.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(optBtnHeight)
                                .testTag("mirror_opt_${rIdx * 2 + cIdx}")
                        ) {
                            MiniGrid3x3Preview(
                                filledCells = opt,
                                fillColor = SkyPrimary,
                                modifier = Modifier.size(optPreviewSize)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 42. SPIN MATCH (90° / 180° Mental Rotation)
private data class RotateProblem(
    val source: Set<Int>,
    val sourceDot: Int,
    val degrees: Int, // 90 or 180
    val answer: Pair<Set<Int>, Int>,
    val options: List<Pair<Set<Int>, Int>>
)

@Composable
fun RotateFitGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    fun rotateCell(idx: Int): Int {
        val r = idx / 3
        val c = idx % 3
        return c * 3 + (2 - r)
    }

    val problem = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 4871L)
        val templates = listOf(
            setOf(0, 3, 6, 7) to 0,
            setOf(1, 4, 7, 8) to 1,
            setOf(0, 1, 4, 7) to 0,
            setOf(0, 1, 2, 3) to 2,
            setOf(1, 3, 4, 5) to 1,
            setOf(0, 3, 4, 8) to 8
        )
        var (cells, dot) = templates[rng.nextInt(templates.size)]
        repeat(rng.nextInt(4)) {
            cells = rotateGrid3x3CW(cells)
            dot = rotateCell(dot)
        }
        val degrees = if (rng.nextBoolean()) 90 else 180
        val turns = if (degrees == 90) 1 else 2
        var ansCells = cells
        var ansDot = dot
        repeat(turns) {
            ansCells = rotateGrid3x3CW(ansCells)
            ansDot = rotateCell(ansDot)
        }
        val ans = ansCells to ansDot
        val allRotations = (0..3).map { t ->
            var c = cells
            var d = dot
            repeat(t) {
                c = rotateGrid3x3CW(c)
                d = rotateCell(d)
            }
            c to d
        }.distinct()
        RotateProblem(cells, dot, degrees, ans, allRotations.shuffled(rng))
    }

    val stage = LocalAdaptiveStageMetrics.current
    val previewCardSize = (stage.stageHeight * 0.25f).coerceIn(112.dp, 168.dp)
    val optBtnHeight = stage.buttonHeight2x2
    val optPreviewSize = (optBtnHeight * 0.72f).coerceIn(48.dp, 88.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = CoralSoftTint
        ) {
            Text(
                text = "ROTATE ${problem.degrees}° CLOCKWISE ↻",
                fontFamily = DisplayFont,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CoralTextDark,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
            )
        }

        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            borderColor = StudioBorderSoft,
            lipColor = StudioShadowLip,
            cornerRadius = 22.dp,
            lipHeight = 4.dp,
            modifier = Modifier.size(previewCardSize)
        ) {
            MiniGrid3x3Preview(
                filledCells = problem.source,
                accentCell = problem.sourceDot,
                fillColor = InkPrimary,
                modifier = Modifier.fillMaxSize().padding(14.dp)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            problem.options.chunked(2).forEachIndexed { rIdx, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEachIndexed { cIdx, opt ->
                        Tactile3DButton(
                            onClick = {
                                val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(100L)
                                onAnswer(opt == problem.answer, rt)
                                qIndex += 1
                                shownAtMs = roundElapsedMs
                            },
                            faceColor = StudioSurfaceWhite,
                            lipColor = StudioShadowLip,
                            cornerRadius = 20.dp,
                            depth = 4.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(optBtnHeight)
                                .testTag("rotate_opt_${rIdx * 2 + cIdx}")
                        ) {
                            MiniGrid3x3Preview(
                                filledCells = opt.first,
                                accentCell = opt.second,
                                fillColor = InkPrimary,
                                modifier = Modifier.size(optPreviewSize)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 43. CENTER DROP (Precision Percentage Gauge)
@Composable
fun PrecisionSliderGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }
    var lastTapPct by remember(roundSeed, qIndex) { mutableStateOf<Int?>(null) }

    val targetPct = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 6553L)
        listOf(15, 20, 25, 30, 35, 40, 50, 60, 65, 70, 75, 80, 85)[rng.nextInt(13)]
    }

    val stage = LocalAdaptiveStageMetrics.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = "TAP THE EXACT SPOT ON THE BAR",
            style = MaterialTheme.typography.labelLarge,
            color = MintText,
            letterSpacing = 1.1.sp
        )

        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            borderColor = StudioBorderSoft,
            lipColor = StudioShadowLip,
            cornerRadius = 24.dp,
            lipHeight = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.contentMaxWidth)
                .heightIn(min = stage.promptCardMinHeight)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "$targetPct%",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CoralHero
                )
                Text(
                    text = "Land within ±9% of $targetPct%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkSecondary
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stage.singleActionCtaHeight)
                    .clip(RoundedCornerShape(22.dp))
                    .background(StudioSurfaceWhite)
                    .border(2.dp, StudioBorderSoft, RoundedCornerShape(22.dp))
                    .pointerInput(roundSeed, qIndex) {
                        detectTapGestures { offset ->
                            val pct = ((offset.x / size.width.coerceAtLeast(1)) * 100f)
                                .roundToInt()
                                .coerceIn(0, 100)
                            lastTapPct = pct
                            val hit = abs(pct - targetPct) <= 9
                            val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(100L)
                            onAnswer(hit, rt)
                            qIndex += 1
                            shownAtMs = roundElapsedMs
                        }
                    }
                    .testTag("precision_bar_tap"),
                contentAlignment = Alignment.Center
            ) {
                val barTrackColor = StudioSurfaceSoft
                val barTickColor = InkMuted.copy(alpha = 0.45f)
                Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
                    val cy = size.height / 2f
                    drawRoundRect(
                        color = barTrackColor,
                        topLeft = Offset(0f, cy - 10.dp.toPx()),
                        size = Size(size.width, 20.dp.toPx()),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                    // Subtle center 50% tick
                    drawLine(
                        color = barTickColor,
                        start = Offset(size.width * 0.5f, cy - 16.dp.toPx()),
                        end = Offset(size.width * 0.5f, cy + 16.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("0%", fontFamily = TelemetryMonoFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkMuted)
                Text("50%", fontFamily = TelemetryMonoFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkMuted)
                Text("100%", fontFamily = TelemetryMonoFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkMuted)
            }
        }
    }
}

// 44. SPOT THE ODD (Odd One Out)
private data class OddTileProblem(
    val gridSize: Int,
    val oddIndex: Int,
    val baseIcon: ImageVector,
    val oddIcon: ImageVector,
    val baseColor: Color,
    val oddColor: Color,
    val oddRotation: Float
)

@Composable
fun OddOneOutGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val coralCol = CoralHero
    val skyCol = SkyPrimary
    val violetCol = MemoryViolet
    val mintCol = MintSuccess
    val goldCol = TrophyGold
    val problem = remember(roundSeed, qIndex, colorblindMode, coralCol, skyCol, violetCol, mintCol, goldCol) {
        val rng = Random(roundSeed + qIndex * 2909L)
        val gridSize = if (qIndex >= 3) 4 else 3
        val total = gridSize * gridSize
        val oddIdx = rng.nextInt(total)
        val icons = listOf(
            Icons.Filled.Star,
            Icons.Filled.Favorite,
            Icons.Filled.Hexagon,
            Icons.Filled.Bolt,
            Icons.Filled.Shield,
            Icons.Filled.WbSunny,
            Icons.Filled.ChangeHistory
        )
        val colors = if (colorblindMode) {
            listOf(skyCol, goldCol, violetCol, Color(0xFFD84315))
        } else {
            listOf(coralCol, skyCol, violetCol, mintCol, goldCol)
        }
        val baseIcon = icons[rng.nextInt(icons.size)]
        val baseColor = colors[rng.nextInt(colors.size)]
        val mode = rng.nextInt(2)
        if (mode == 0) {
            var oddIcon = icons[rng.nextInt(icons.size)]
            while (oddIcon == baseIcon) oddIcon = icons[rng.nextInt(icons.size)]
            OddTileProblem(gridSize, oddIdx, baseIcon, oddIcon, baseColor, baseColor, 0f)
        } else {
            var oddColor = colors[rng.nextInt(colors.size)]
            while (oddColor == baseColor) oddColor = colors[rng.nextInt(colors.size)]
            OddTileProblem(
                gridSize = gridSize,
                oddIndex = oddIdx,
                baseIcon = baseIcon,
                oddIcon = baseIcon,
                baseColor = baseColor,
                oddColor = oddColor,
                oddRotation = if (colorblindMode) 45f else 0f
            )
        }
    }

    val stage = LocalAdaptiveStageMetrics.current
    val boardSize = stage.boardSizeWithHeader

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = "TAP THE ODD ONE OUT",
            style = MaterialTheme.typography.labelLarge,
            color = GoldText,
            letterSpacing = 1.1.sp
        )
        Column(
            modifier = Modifier.size(boardSize),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
                for (r in 0 until problem.gridSize) {
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 0 until problem.gridSize) {
                            val idx = r * problem.gridSize + c
                            val isOdd = idx == problem.oddIndex
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(StudioSurfaceWhite)
                                    .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(16.dp))
                                    .clickable {
                                        val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(90L)
                                        onAnswer(isOdd, rt)
                                        qIndex += 1
                                        shownAtMs = roundElapsedMs
                                    }
                                    .testTag("odd_tile_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isOdd) problem.oddIcon else problem.baseIcon,
                                    contentDescription = null,
                                    tint = if (isOdd) problem.oddColor else problem.baseColor,
                                    modifier = Modifier
                                        .size(if (problem.gridSize == 4) 28.dp else 36.dp)
                                        .rotate(if (isOdd) problem.oddRotation else 0f)
                                )
                            }
                        }
                    }
                }
            }
        }
}

// 45. MAJORITY RULE (Most Common Symbol)
private data class MajoritySymbol(val label: String, val icon: ImageVector, val color: Color)

private data class MajorityProblem(
    val board: List<MajoritySymbol>,
    val choices: List<MajoritySymbol>,
    val winnerLabel: String
)

@Composable
fun MostCommonGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val goldCol = TrophyGold
    val coralCol = CoralHero
    val skyCol = SkyPrimary
    val violetCol = MemoryViolet
    val mintCol = MintSuccess
    val problem = remember(roundSeed, qIndex, goldCol, coralCol, skyCol, violetCol, mintCol) {
        val rng = Random(roundSeed + qIndex * 3137L)
        val palette = listOf(
            MajoritySymbol("Star", Icons.Filled.Star, goldCol),
            MajoritySymbol("Heart", Icons.Filled.Favorite, coralCol),
            MajoritySymbol("Bolt", Icons.Filled.Bolt, skyCol),
            MajoritySymbol("Shield", Icons.Filled.Shield, violetCol),
            MajoritySymbol("Sun", Icons.Filled.WbSunny, mintCol)
        ).shuffled(rng).take(3)
        // Counts: 6, 4, 2 => clear unique winner on 12-tile (3x4) board
        val tiles = buildList {
            repeat(6) { add(palette[0]) }
            repeat(4) { add(palette[1]) }
            repeat(2) { add(palette[2]) }
        }.shuffled(rng)
        MajorityProblem(tiles, palette.shuffled(rng), palette[0].label)
    }

    val stage = LocalAdaptiveStageMetrics.current
    val tileSize = (stage.stageHeight * 0.115f).coerceIn(48.dp, 68.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = "WHICH SYMBOL APPEARS MOST?",
            style = MaterialTheme.typography.labelLarge,
            color = MemoryViolet,
            letterSpacing = 1.1.sp
        )

        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            borderColor = StudioBorderSoft,
            lipColor = StudioShadowLip,
            cornerRadius = 22.dp,
            lipHeight = 4.dp,
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                problem.board.chunked(4).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { sym ->
                            Box(
                                modifier = Modifier
                                    .size(tileSize)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(sym.color.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(sym.icon, contentDescription = null, tint = sym.color, modifier = Modifier.size(30.dp))
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            problem.choices.forEachIndexed { idx, sym ->
                Tactile3DButton(
                    onClick = {
                        val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(100L)
                        onAnswer(sym.label == problem.winnerLabel, rt)
                        qIndex += 1
                        shownAtMs = roundElapsedMs
                    },
                    faceColor = StudioSurfaceWhite,
                    lipColor = StudioShadowLip,
                    cornerRadius = 20.dp,
                    depth = 4.dp,
                    modifier = Modifier.weight(1f).height(stage.buttonHeight1x4).testTag("majority_opt_$idx")
                ) {
                    Icon(sym.icon, contentDescription = sym.label, tint = sym.color, modifier = Modifier.size(32.dp))
                }
            }
        }
    }
}

// 46. LETTER SPOT (Hidden Look-Alike Letter)
private data class LetterSpotProblem(
    val commonChar: Char,
    val hiddenChar: Char,
    val hiddenIndex: Int
)

@Composable
fun WordHuntGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val problem = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 4099L)
        val pairs = listOf(
            'O' to 'Q', 'M' to 'N', 'E' to 'F', 'B' to 'R',
            'C' to 'G', 'P' to 'R', 'V' to 'W', 'I' to 'L',
            '8' to 'B', '6' to 'G', 'D' to 'O', 'U' to 'V'
        )
        val (a, b) = pairs[rng.nextInt(pairs.size)]
        val swap = rng.nextBoolean()
        LetterSpotProblem(
            commonChar = if (swap) b else a,
            hiddenChar = if (swap) a else b,
            hiddenIndex = rng.nextInt(16)
        )
    }

    val stage = LocalAdaptiveStageMetrics.current
    val boardSize = stage.boardSizeWithHeader

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = "FIND THE HIDDEN '${problem.hiddenChar}'",
            style = MaterialTheme.typography.labelLarge,
            color = CoralHero,
            letterSpacing = 1.1.sp
        )
        Column(
            modifier = Modifier.size(boardSize),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (r in 0 until 4) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (c in 0 until 4) {
                        val idx = r * 4 + c
                        val isHidden = idx == problem.hiddenIndex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(14.dp))
                                .background(StudioSurfaceWhite)
                                .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(14.dp))
                                .clickable {
                                    val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(90L)
                                    onAnswer(isHidden, rt)
                                    qIndex += 1
                                    shownAtMs = roundElapsedMs
                                }
                                .testTag("letter_spot_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${if (isHidden) problem.hiddenChar else problem.commonChar}",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

// 47. SHADOW PAIR (Silhouette Match)
private data class ShadowItem(val name: String, val icon: ImageVector, val color: Color)

private data class ShadowProblem(
    val target: ShadowItem,
    val rotationDeg: Float,
    val options: List<ShadowItem>
)

@Composable
fun ShadowMatchGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val goldCol = TrophyGold
    val skyCol = SkyPrimary
    val coralCol = CoralHero
    val violetCol = MemoryViolet
    val skyTextCol = SkyText
    val mintCol = MintSuccess
    val goldTextCol = GoldText
    val coralTextCol = CoralTextDark

    val problem = remember(roundSeed, qIndex, goldCol, skyCol, coralCol, violetCol, skyTextCol, mintCol, goldTextCol, coralTextCol) {
        val rng = Random(roundSeed + qIndex * 6011L)
        val pool = listOf(
            ShadowItem("Star", Icons.Filled.Star, goldCol),
            ShadowItem("Bolt", Icons.Filled.Bolt, skyCol),
            ShadowItem("Heart", Icons.Filled.Favorite, coralCol),
            ShadowItem("Hex", Icons.Filled.Hexagon, violetCol),
            ShadowItem("Moon", Icons.Filled.NightlightRound, skyTextCol),
            ShadowItem("Shield", Icons.Filled.Shield, mintCol),
            ShadowItem("Sun", Icons.Filled.WbSunny, goldTextCol),
            ShadowItem("Triangle", Icons.Filled.ChangeHistory, coralTextCol)
        ).shuffled(rng)
        val target = pool[0]
        val opts = pool.take(4).shuffled(rng)
        val rot = listOf(0f, 15f, -15f, 30f, -30f)[rng.nextInt(5)]
        ShadowProblem(target, rot, opts)
    }

    val stage = LocalAdaptiveStageMetrics.current
    val targetCardSize = (stage.stageHeight * 0.25f).coerceIn(112.dp, 168.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = "TAP THE MATCHING SHADOW",
            style = MaterialTheme.typography.labelLarge,
            color = MemoryViolet,
            letterSpacing = 1.1.sp
        )

        TactileSurfaceCard(
            surfaceColor = problem.target.color.copy(alpha = 0.14f),
            borderColor = problem.target.color.copy(alpha = 0.45f),
            lipColor = problem.target.color.copy(alpha = 0.30f),
            cornerRadius = 26.dp,
            lipHeight = 4.dp,
            modifier = Modifier.size(targetCardSize)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = problem.target.icon,
                    contentDescription = problem.target.name,
                    tint = problem.target.color,
                    modifier = Modifier.size(66.dp).rotate(problem.rotationDeg)
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            problem.options.chunked(2).forEachIndexed { rIdx, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEachIndexed { cIdx, opt ->
                        Tactile3DButton(
                            onClick = {
                                val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(100L)
                                onAnswer(opt.name == problem.target.name, rt)
                                qIndex += 1
                                shownAtMs = roundElapsedMs
                            },
                            faceColor = StudioSurfaceWhite,
                            lipColor = StudioShadowLip,
                            cornerRadius = 20.dp,
                            depth = 4.dp,
                            modifier = Modifier.weight(1f).height(stage.buttonHeight2x2).testTag("shadow_opt_${rIdx * 2 + cIdx}")
                        ) {
                            Icon(
                                imageVector = opt.icon,
                                contentDescription = opt.name,
                                tint = InkPrimary,
                                modifier = Modifier.size(44.dp).rotate(problem.rotationDeg)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 48. DIGIT FLASH (Code Recall)
@Composable
fun NumberFlashGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val isPaused by rememberUpdatedState(LocalRoundPaused.current)
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var isPeeking by remember(roundSeed, qIndex) { mutableStateOf(true) }
    var entered by remember(roundSeed, qIndex) { mutableStateOf("") }
    var readyAtMs by remember(roundSeed, qIndex) { mutableLongStateOf(0L) }

    val codeLength = (3 + (qIndex / 2)).coerceAtMost(5)
    val secretCode = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 8111L)
        buildString {
            repeat(codeLength) { append(rng.nextInt(1, 10)) }
        }
    }

    LaunchedEffect(roundSeed, qIndex) {
        isPeeking = true
        entered = ""
        pauseAwareDelay(1100L + codeLength * 120L) { isPaused }
        isPeeking = false
        readyAtMs = roundElapsedMs
    }

    val stage = LocalAdaptiveStageMetrics.current
    val keyHeight = (stage.stageHeight * 0.125f).coerceIn(52.dp, 74.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = if (isPeeking) "MEMORIZE THE CODE!" else "ENTER THE CODE",
            style = MaterialTheme.typography.labelLarge,
            color = if (isPeeking) CoralHero else MemoryViolet,
            letterSpacing = 1.2.sp
        )

        TactileSurfaceCard(
            surfaceColor = if (isPeeking) MemoryVioletTint else StudioSurfaceWhite,
            borderColor = if (isPeeking) MemoryViolet else StudioBorderSoft,
            lipColor = StudioShadowLip,
            cornerRadius = 22.dp,
            lipHeight = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.contentMaxWidth)
                .heightIn(min = (stage.stageHeight * 0.17f).coerceIn(84.dp, 128.dp))
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp, horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                val displayText = if (isPeeking) {
                    secretCode.toList().joinToString("  ")
                } else {
                    (0 until codeLength).joinToString("  ") { i ->
                        entered.getOrNull(i)?.toString() ?: "•"
                    }
                }
                AdaptiveSingleLineText(
                    text = displayText,
                    fontFamily = TelemetryMonoFont,
                    maxFontSize = 34.sp,
                    minFontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { digit ->
                        Tactile3DButton(
                            onClick = {
                                if (isPeeking) return@Tactile3DButton
                                val next = entered + digit.toString()
                                val expectedPrefix = secretCode.take(next.length)
                                if (next != expectedPrefix) {
                                    val rt = (roundElapsedMs - readyAtMs).coerceAtLeast(100L)
                                    onAnswer(false, rt)
                                    qIndex += 1
                                } else if (next.length == secretCode.length) {
                                    val rt = (roundElapsedMs - readyAtMs).coerceAtLeast(100L)
                                    onAnswer(true, rt)
                                    qIndex += 1
                                } else {
                                    GameSoundEngine.playButtonClick()
                                    entered = next
                                }
                            },
                            faceColor = if (isPeeking) StudioSurfaceSoft else StudioSurfaceWhite,
                            lipColor = StudioShadowLip,
                            cornerRadius = 16.dp,
                            depth = 3.dp,
                            modifier = Modifier.weight(1f).height(keyHeight).testTag("digit_flash_key_$digit")
                        ) {
                            Text(
                                text = "$digit",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPeeking) InkMuted else InkPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

// 49. TILE FLASH (Spatial Grid Memory)
@Composable
fun GridMemoryGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val isPaused by rememberUpdatedState(LocalRoundPaused.current)
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var isPeeking by remember(roundSeed, qIndex) { mutableStateOf(true) }
    var tappedCells by remember(roundSeed, qIndex) { mutableStateOf(setOf<Int>()) }
    var readyAtMs by remember(roundSeed, qIndex) { mutableLongStateOf(0L) }

    val tileCount = (3 + (qIndex / 2)).coerceAtMost(5)
    val targetCells = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 9103L)
        (0 until 9).shuffled(rng).take(tileCount).toSet()
    }

    LaunchedEffect(roundSeed, qIndex) {
        isPeeking = true
        tappedCells = emptySet()
        pauseAwareDelay(1050L) { isPaused }
        isPeeking = false
        readyAtMs = roundElapsedMs
    }

    val stage = LocalAdaptiveStageMetrics.current
    val boardSize = stage.boardSizeWithHeader

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = if (isPeeking) "WATCH THE GLOWING TILES!" else "TAP ALL $tileCount TILES (${tappedCells.size}/$tileCount)",
            style = MaterialTheme.typography.labelLarge,
            color = if (isPeeking) CoralHero else MemoryViolet,
            letterSpacing = 1.1.sp
        )
        Column(
            modifier = Modifier.size(boardSize),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val lit = (isPeeking && idx in targetCells) || (!isPeeking && idx in tappedCells)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (lit) MemoryViolet else StudioSurfaceWhite)
                                .border(
                                    2.dp,
                                    if (lit) MemoryVioletDark else StudioBorderSoft,
                                    RoundedCornerShape(18.dp)
                                )
                                .clickable(enabled = !isPeeking && idx !in tappedCells) {
                                    if (idx !in targetCells) {
                                        val rt = (roundElapsedMs - readyAtMs).coerceAtLeast(100L)
                                        onAnswer(false, rt)
                                        qIndex += 1
                                    } else {
                                        val updated = tappedCells + idx
                                        if (updated.size == targetCells.size) {
                                            val rt = (roundElapsedMs - readyAtMs).coerceAtLeast(100L)
                                            onAnswer(true, rt)
                                            qIndex += 1
                                        } else {
                                            GameSoundEngine.playButtonClick()
                                            tappedCells = updated
                                        }
                                    }
                                }
                                .testTag("grid_mem_tile_$idx")
                        )
                    }
                }
            }
        }
    }
}

// 50. COLOR RECALL (Color Echo)
private data class EchoColor(val name: String, val symbol: String, val color: Color)

private data class ColorEchoProblem(
    val sequence: List<EchoColor>,
    val askPosition: Int // 0-based
)

@Composable
fun ColorEchoGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val isPaused by rememberUpdatedState(LocalRoundPaused.current)
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var isPeeking by remember(roundSeed, qIndex) { mutableStateOf(true) }
    var readyAtMs by remember(roundSeed, qIndex) { mutableLongStateOf(0L) }

    val coralCol = CoralHero
    val skyCol = SkyPrimary
    val goldCol = TrophyGold
    val mintCol = MintSuccess
    val palette = remember(coralCol, skyCol, goldCol, mintCol) {
        listOf(
            EchoColor("Coral", "●", coralCol),
            EchoColor("Sky", "▲", skyCol),
            EchoColor("Gold", "◆", goldCol),
            EchoColor("Mint", "■", mintCol)
        )
    }

    val problem = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 7717L)
        val seq = palette.shuffled(rng).take(3)
        val askPos = rng.nextInt(3)
        ColorEchoProblem(seq, askPos)
    }

    LaunchedEffect(roundSeed, qIndex) {
        isPeeking = true
        pauseAwareDelay(1200L) { isPaused }
        isPeeking = false
        readyAtMs = roundElapsedMs
    }

    val stage = LocalAdaptiveStageMetrics.current
    val slotHeight = (stage.stageHeight * 0.20f).coerceIn(84.dp, 132.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = if (isPeeking) {
                "MEMORIZE THE 3 COLORS"
            } else {
                "WHAT WAS COLOR #${problem.askPosition + 1}?"
            },
            style = MaterialTheme.typography.labelLarge,
            color = if (isPeeking) CoralHero else MemoryViolet,
            letterSpacing = 1.2.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            problem.sequence.forEachIndexed { idx, ec ->
                val highlightSlot = !isPeeking && idx == problem.askPosition
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(slotHeight)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            when {
                                isPeeking -> ec.color
                                highlightSlot -> CoralSoftTint
                                else -> StudioSurfaceSoft
                            }
                        )
                        .border(
                            width = if (highlightSlot) 3.dp else 1.5.dp,
                            color = if (highlightSlot) CoralHero else StudioBorderSoft,
                            shape = RoundedCornerShape(20.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPeeking) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "#${idx + 1}",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = if (colorblindMode) "${ec.symbol} ${ec.name}" else ec.name,
                                fontFamily = DisplayFont,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    } else {
                        Text(
                            text = if (highlightSlot) "?" else "#${idx + 1}",
                            fontFamily = TelemetryMonoFont,
                            fontSize = if (highlightSlot) 34.sp else 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (highlightSlot) CoralHero else InkMuted
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            palette.chunked(2).forEachIndexed { rIdx, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEachIndexed { cIdx, choice ->
                        Tactile3DButton(
                            onClick = {
                                if (isPeeking) return@Tactile3DButton
                                val correct = choice.name == problem.sequence[problem.askPosition].name
                                val rt = (roundElapsedMs - readyAtMs).coerceAtLeast(100L)
                                onAnswer(correct, rt)
                                qIndex += 1
                            },
                            faceColor = if (isPeeking) StudioSurfaceSoft else choice.color,
                            lipColor = InkPrimary.copy(alpha = 0.20f),
                            cornerRadius = 20.dp,
                            depth = 4.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(stage.buttonHeight2x2)
                                .testTag("color_echo_opt_${rIdx * 2 + cIdx}")
                        ) {
                            Text(
                                text = if (colorblindMode) "${choice.symbol} ${choice.name}" else choice.name,
                                fontFamily = DisplayFont,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isPeeking) InkMuted else Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
