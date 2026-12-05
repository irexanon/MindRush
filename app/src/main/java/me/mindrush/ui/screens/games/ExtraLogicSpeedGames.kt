package me.mindrush.ui.screens.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import me.mindrush.ui.theme.DarkStageSurfaceBg
import me.mindrush.ui.theme.DisplayFont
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
import me.mindrush.ui.theme.VioletText
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// =====================================================================
// EXTRA CALCULATION, SPEED & JUDGMENT MINI-GAMES (IDs 31..40)
// =====================================================================

// 31. BIGGER SIDE (Math Duel)
private data class BiggerSideProblem(
    val leftExpr: String,
    val rightExpr: String,
    val leftIsBigger: Boolean
)

@Composable
fun BiggerSumGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val problem = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 7919L)
        fun makeExpr(): Pair<String, Int> {
            return when (rng.nextInt(4)) {
                0 -> {
                    val a = rng.nextInt(6, 26)
                    val b = rng.nextInt(4, 19)
                    "$a + $b" to (a + b)
                }
                1 -> {
                    val a = rng.nextInt(18, 45)
                    val b = rng.nextInt(4, 17)
                    "$a − $b" to (a - b)
                }
                2 -> {
                    val a = rng.nextInt(3, 10)
                    val b = rng.nextInt(3, 9)
                    "$a × $b" to (a * b)
                }
                else -> {
                    val a = rng.nextInt(12, 34)
                    val b = rng.nextInt(5, 16)
                    "$a + $b" to (a + b)
                }
            }
        }
        var l = makeExpr()
        var r = makeExpr()
        var tries = 0
        while (l.second == r.second && tries < 10) {
            r = makeExpr()
            tries++
        }
        if (l.second == r.second) {
            r = "${r.second + 3}" to (r.second + 3)
        }
        BiggerSideProblem(l.first, r.first, l.second > r.second)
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
            text = "TAP THE BIGGER RESULT",
            style = MaterialTheme.typography.labelLarge,
            color = CoralHero,
            letterSpacing = 1.2.sp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.contentMaxWidth),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(true to problem.leftExpr, false to problem.rightExpr).forEachIndexed { idx, (isLeft, expr) ->
                Tactile3DButton(
                    onClick = {
                        val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(100L)
                        onAnswer(isLeft == problem.leftIsBigger, rt)
                        qIndex += 1
                        shownAtMs = roundElapsedMs
                    },
                    faceColor = if (isLeft) SkySoftTint else CoralSoftTint,
                    lipColor = if (isLeft) SkyPrimary else CoralHero,
                    cornerRadius = 24.dp,
                    depth = 5.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(stage.buttonHeight1x2Tall)
                        .testTag("bigger_side_btn_$idx")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isLeft) "LEFT" else "RIGHT",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLeft) SkyText else CoralTextDark,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        AdaptiveSingleLineText(
                            text = expr,
                            fontFamily = TelemetryMonoFont,
                            maxFontSize = 28.sp,
                            minFontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

// 32. NEXT IN LINE (Number Sequence)
private data class SequenceProblem(
    val items: List<Int>,
    val answer: Int,
    val options: List<Int>
)

@Composable
fun NumberSequenceGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val problem = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 4327L)
        val patternType = rng.nextInt(4)
        val seq: List<Int>
        val ans: Int
        when (patternType) {
            0 -> { // Arithmetic up
                val start = rng.nextInt(2, 16)
                val step = rng.nextInt(2, 9)
                seq = List(4) { start + it * step }
                ans = start + 4 * step
            }
            1 -> { // Arithmetic down
                val step = rng.nextInt(2, 7)
                val start = rng.nextInt(32, 60)
                seq = List(4) { start - it * step }
                ans = start - 4 * step
            }
            2 -> { // Growing step (+1, +2, +3, +4...)
                val start = rng.nextInt(1, 10)
                val baseStep = rng.nextInt(1, 4)
                val a1 = start + baseStep
                val a2 = a1 + baseStep + 1
                val a3 = a2 + baseStep + 2
                seq = listOf(start, a1, a2, a3)
                ans = a3 + baseStep + 3
            }
            else -> { // Doubling or +step alternating
                val start = rng.nextInt(2, 6)
                seq = listOf(start, start * 2, start * 4, start * 8)
                ans = start * 16
            }
        }
        val distractors = mutableSetOf<Int>()
        val offsets = listOf(-4, -3, -2, -1, 1, 2, 3, 4, 6, -6, 8)
        while (distractors.size < 3) {
            val cand = (ans + offsets[rng.nextInt(offsets.size)]).coerceAtLeast(1)
            if (cand != ans) distractors.add(cand)
        }
        SequenceProblem(seq, ans, (distractors + ans).shuffled(rng))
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
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "WHAT COMES NEXT?",
                    style = MaterialTheme.typography.labelLarge,
                    color = MemoryViolet,
                    letterSpacing = 1.2.sp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    problem.items.forEach { n ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MemoryVioletTint)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$n",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(CoralHero)
                            .padding(horizontal = 13.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "?",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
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
                                .height(stage.buttonHeight2x2)
                                .testTag("seq_opt_${rIdx * 2 + cIdx}")
                        ) {
                            Text(
                                text = "$opt",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 24.sp,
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

// 33. COIN DASH (Exact Change)
@Composable
fun ExactChangeGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }
    var currentSum by remember(roundSeed, qIndex) { mutableIntStateOf(0) }

    val targetAmount = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 3571L)
        rng.nextInt(14, 78)
    }

    val coins = listOf(25 to TrophyGold, 10 to SkyPrimary, 5 to MintSuccess, 1 to CoralHero)

    val stage = LocalAdaptiveStageMetrics.current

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
            cornerRadius = 24.dp,
            lipHeight = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.contentMaxWidth)
                .heightIn(min = stage.promptCardMinHeight)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "BUILD EXACT CHANGE",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldText,
                    letterSpacing = 1.1.sp
                )
                Text(
                    text = "${targetAmount}¢",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (currentSum == 0) StudioSurfaceSoft else TrophyGoldTint
                ) {
                    Text(
                        text = "Current: ${currentSum}¢   ·   Need ${ (targetAmount - currentSum).coerceAtLeast(0) }¢",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            coins.forEach { (value, color) ->
                Tactile3DButton(
                    onClick = {
                        val next = currentSum + value
                        if (next == targetAmount) {
                            val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(100L)
                            onAnswer(true, rt)
                            qIndex += 1
                            shownAtMs = roundElapsedMs
                        } else if (next > targetAmount) {
                            val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(100L)
                            onAnswer(false, rt)
                            qIndex += 1
                            shownAtMs = roundElapsedMs
                        } else {
                            GameSoundEngine.playButtonClick()
                            currentSum = next
                        }
                    },
                    faceColor = color,
                    lipColor = InkPrimary.copy(alpha = 0.25f),
                    cornerRadius = 50.dp,
                    depth = 4.dp,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .testTag("coin_btn_$value")
                ) {
                    Text(
                        text = "${value}¢",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// 34. QUICK CHECK (True or False Math)
private data class TrueFalseMathProblem(
    val equation: String,
    val isTrue: Boolean
)

@Composable
fun TrueOrFalseMathGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val problem = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 6133L)
        val isTrue = rng.nextBoolean()
        val op = rng.nextInt(3)
        val (expr, truth) = when (op) {
            0 -> {
                val a = rng.nextInt(6, 25)
                val b = rng.nextInt(4, 20)
                "$a + $b" to (a + b)
            }
            1 -> {
                val a = rng.nextInt(15, 42)
                val b = rng.nextInt(4, 15)
                "$a − $b" to (a - b)
            }
            else -> {
                val a = rng.nextInt(3, 10)
                val b = rng.nextInt(3, 9)
                "$a × $b" to (a * b)
            }
        }
        val shown = if (isTrue) truth else {
            val delta = listOf(-3, -2, -1, 1, 2, 3)[rng.nextInt(6)]
            (truth + delta).coerceAtLeast(1)
        }
        TrueFalseMathProblem("$expr = $shown", isTrue)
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
        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            borderColor = StudioBorderSoft,
            lipColor = StudioShadowLip,
            cornerRadius = 26.dp,
            lipHeight = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.contentMaxWidth)
                .heightIn(min = stage.promptCardMinHeight)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "IS THIS CORRECT?",
                    style = MaterialTheme.typography.labelLarge,
                    color = CoralHero,
                    letterSpacing = 1.2.sp
                )
                AdaptiveSingleLineText(
                    text = problem.equation,
                    fontFamily = TelemetryMonoFont,
                    maxFontSize = 36.sp,
                    minFontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Tactile3DButton(
                onClick = {
                    val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(100L)
                    onAnswer(problem.isTrue, rt)
                    qIndex += 1
                    shownAtMs = roundElapsedMs
                },
                faceColor = MintSuccess,
                lipColor = MintSuccessDark,
                cornerRadius = 24.dp,
                depth = 5.dp,
                modifier = Modifier.weight(1f).height(stage.buttonHeight1x2).testTag("tf_math_true")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Text("TRUE", fontFamily = DisplayFont, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            }
            Tactile3DButton(
                onClick = {
                    val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(100L)
                    onAnswer(!problem.isTrue, rt)
                    qIndex += 1
                    shownAtMs = roundElapsedMs
                },
                faceColor = CoralHero,
                lipColor = CoralHeroDark,
                cornerRadius = 24.dp,
                depth = 5.dp,
                modifier = Modifier.weight(1f).height(stage.buttonHeight1x2).testTag("tf_math_false")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Text("FALSE", fontFamily = DisplayFont, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            }
        }
    }
}

// 35. BULLSEYE BAR (Stop The Bar)
@Composable
fun StopTheBarGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val speedMs = (1250 - (qIndex * 45)).coerceIn(680, 1250)
    val cursorPos by rememberPauseAwareLoopProgress(durationMs = speedMs, pingPong = true)

    val (zoneStart, zoneWidth) = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 991L)
        val width = (0.26f - qIndex * 0.01f).coerceIn(0.16f, 0.26f)
        val start = rng.nextFloat() * (0.86f - width) + 0.07f
        start to width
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
            text = "STOP INSIDE THE GREEN ZONE",
            style = MaterialTheme.typography.labelLarge,
            color = MintText,
            letterSpacing = 1.2.sp
        )

        val trackBg = StudioSurfaceSoft
        val zoneCol = MintSuccess
        val markerCol = CoralHero

        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            borderColor = StudioBorderSoft,
            lipColor = StudioShadowLip,
            cornerRadius = 24.dp,
            lipHeight = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = stage.contentMaxWidth)
                .heightIn(min = (stage.stageHeight * 0.24f).coerceIn(112.dp, 168.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .padding(horizontal = 18.dp, vertical = 22.dp)
            ) {
                val trackY = size.height * 0.5f
                val trackH = 26.dp.toPx()
                drawRoundRect(
                    color = trackBg,
                    topLeft = Offset(0f, trackY - trackH / 2f),
                    size = Size(size.width, trackH),
                    cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
                )
                drawRoundRect(
                    color = zoneCol,
                    topLeft = Offset(size.width * zoneStart, trackY - trackH / 2f),
                    size = Size(size.width * zoneWidth, trackH),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
                val markerX = (size.width * cursorPos).coerceIn(8.dp.toPx(), size.width - 8.dp.toPx())
                drawRoundRect(
                    color = markerCol,
                    topLeft = Offset(markerX - 6.dp.toPx(), trackY - 26.dp.toPx()),
                    size = Size(12.dp.toPx(), 52.dp.toPx()),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }

        Tactile3DButton(
            onClick = {
                val hit = cursorPos in zoneStart..(zoneStart + zoneWidth)
                val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(100L)
                onAnswer(hit, rt)
                qIndex += 1
                shownAtMs = roundElapsedMs
            },
            faceColor = CoralHero,
            lipColor = CoralHeroDark,
            cornerRadius = 28.dp,
            depth = 5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .height(stage.singleActionCtaHeight)
                .testTag("stop_bar_cta")
        ) {
            Text(
                text = "STOP!",
                fontFamily = DisplayFont,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
    }
}

// 36. FLASH TAP (Whack The Signal)
@Composable
fun WhackTheSignalGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val (targetCell, trapCells) = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 2311L)
        val indices = (0 until 9).shuffled(rng)
        val target = indices[0]
        val traps = indices.drop(1).take(if (qIndex >= 3) 2 else 1).toSet()
        target to traps
    }

    val stage = LocalAdaptiveStageMetrics.current
    val gridWidth = stage.boardSizeWithHeader
    val targetFill = if (colorblindMode) SkyPrimary else MintSuccess
    val targetBorder = if (colorblindMode) SkyPrimaryDark else MintSuccessDark
    val trapFill = if (colorblindMode) TrophyGoldDark else CoralHero
    val trapBorder = if (colorblindMode) GoldText else CoralHeroDark

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = if (colorblindMode) "TAP BOLT (⚡) · AVOID CROSS (✕)" else "TAP GREEN (⚡) · AVOID RED (✕)",
            style = MaterialTheme.typography.labelLarge,
            color = if (colorblindMode) SkyText else MintText,
            letterSpacing = 1.1.sp
        )
        Column(
            modifier = Modifier.size(gridWidth),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val isTarget = idx == targetCell
                        val isTrap = idx in trapCells
                        val bg = when {
                            isTarget -> targetFill
                            isTrap -> trapFill
                            else -> StudioSurfaceSoft
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(18.dp))
                                .background(bg)
                                .border(
                                    2.dp,
                                    if (isTarget) targetBorder else if (isTrap) trapBorder else StudioBorderSoft,
                                    RoundedCornerShape(18.dp)
                                )
                                .clickable {
                                    val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(80L)
                                    onAnswer(isTarget, rt)
                                    qIndex += 1
                                    shownAtMs = roundElapsedMs
                                }
                                .testTag("flash_pad_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isTarget) {
                                Icon(Icons.Filled.Bolt, contentDescription = "Target", tint = Color.White, modifier = Modifier.size(32.dp))
                            } else if (isTrap) {
                                Icon(Icons.Filled.Close, contentDescription = "Trap", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// 37. GREEN LIGHT (Reflex Duel)
@Composable
fun QuickReflexGameCanvas(
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    val isPaused by rememberUpdatedState(LocalRoundPaused.current)
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var lightStage by remember(roundSeed, qIndex) { mutableIntStateOf(0) } // 0=RED, 1=AMBER, 2=GREEN
    var greenAtMs by remember(roundSeed, qIndex) { mutableLongStateOf(0L) }

    LaunchedEffect(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 4999L)
        lightStage = 0
        pauseAwareDelay(rng.nextLong(550L, 1100L)) { isPaused }
        lightStage = 1
        pauseAwareDelay(rng.nextLong(450L, 1050L)) { isPaused }
        lightStage = 2
        greenAtMs = roundElapsedMs
        GameSoundEngine.playButtonClick()
    }

    val stage = LocalAdaptiveStageMetrics.current
    val goColor = if (colorblindMode) SkyPrimary else MintSuccess
    val goLipColor = if (colorblindMode) SkyPrimaryDark else MintSuccessDark

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = when (lightStage) {
                0 -> "HOLD STEADY..."
                1 -> "GET READY..."
                else -> "TAP GO NOW!"
            },
            style = MaterialTheme.typography.labelLarge,
            color = if (lightStage == 2) (if (colorblindMode) SkyText else MintText) else CoralHero,
            letterSpacing = 1.2.sp
        )

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(DarkStageSurfaceBg)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                Triple(0, CoralHero, "STOP"),
                Triple(1, TrophyGold, "SET"),
                Triple(2, goColor, "GO!")
            ).forEach { (s, color, label) ->
                val active = lightStage == s
                Box(
                    modifier = Modifier
                        .size(if (stage.isShort) 54.dp else 64.dp)
                        .clip(CircleShape)
                        .background(if (active) color else color.copy(alpha = 0.22f))
                        .border(2.dp, if (active) Color.White else Color.Transparent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontFamily = TelemetryMonoFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (active) Color.White else Color.White.copy(alpha = 0.35f)
                    )
                }
            }
        }

        Tactile3DButton(
            onClick = {
                if (lightStage == 2) {
                    val rt = (roundElapsedMs - greenAtMs).coerceAtLeast(80L)
                    onAnswer(true, rt)
                } else {
                    onAnswer(false, 500L)
                }
                qIndex += 1
            },
            faceColor = if (lightStage == 2) goColor else StudioSurfaceSoft,
            lipColor = if (lightStage == 2) goLipColor else StudioShadowLip,
            cornerRadius = 28.dp,
            depth = 5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .height(stage.singleActionCtaHeight)
                .testTag("green_light_btn")
        ) {
            Text(
                text = if (lightStage == 2) "GO!" else "WAIT...",
                fontFamily = DisplayFont,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (lightStage == 2) Color.White else InkMuted
            )
        }
    }
}

// 38. SPLIT SORT (Even/Odd & Low/High Rule Switch)
private data class SplitSortProblem(
    val number: Int,
    val isEvenOddRule: Boolean
)

@Composable
fun EvenOrOddGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val problem = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 3187L)
        val isEvenOdd = (qIndex / 3) % 2 == 0
        val number = rng.nextInt(10, 99)
        SplitSortProblem(number, isEvenOdd)
    }

    val leftLabel = if (problem.isEvenOddRule) "EVEN" else "LOW (≤50)"
    val rightLabel = if (problem.isEvenOddRule) "ODD" else "HIGH (>50)"
    val isLeftCorrect = if (problem.isEvenOddRule) (problem.number % 2 == 0) else (problem.number <= 50)

    val stage = LocalAdaptiveStageMetrics.current
    val numberCardSize = (stage.stageHeight * 0.30f).coerceIn(132.dp, 188.dp)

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
            color = if (problem.isEvenOddRule) MemoryVioletTint else TrophyGoldTint
        ) {
            Text(
                text = if (problem.isEvenOddRule) "RULE: EVEN vs ODD" else "RULE: LOW (≤50) vs HIGH (>50)",
                fontFamily = DisplayFont,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (problem.isEvenOddRule) VioletText else GoldText,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            borderColor = StudioBorderSoft,
            lipColor = StudioShadowLip,
            cornerRadius = 26.dp,
            lipHeight = 4.dp,
            modifier = Modifier.size(numberCardSize)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "${problem.number}",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Tactile3DButton(
                onClick = {
                    val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(90L)
                    onAnswer(isLeftCorrect, rt)
                    qIndex += 1
                    shownAtMs = roundElapsedMs
                },
                faceColor = SkyPrimary,
                lipColor = SkyPrimaryDark,
                cornerRadius = 22.dp,
                depth = 5.dp,
                modifier = Modifier.weight(1f).height(stage.buttonHeight1x2).testTag("split_sort_left")
            ) {
                Text(leftLabel, fontFamily = DisplayFont, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
            Tactile3DButton(
                onClick = {
                    val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(90L)
                    onAnswer(!isLeftCorrect, rt)
                    qIndex += 1
                    shownAtMs = roundElapsedMs
                },
                faceColor = CoralHero,
                lipColor = CoralHeroDark,
                cornerRadius = 22.dp,
                depth = 5.dp,
                modifier = Modifier.weight(1f).height(stage.buttonHeight1x2).testTag("split_sort_right")
            ) {
                Text(rightLabel, fontFamily = DisplayFont, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
        }
    }
}

// 39. A TO Z RACE (Alphabet Order)
private data class AlphabetProblem(
    val leftChar: Char,
    val rightChar: Char,
    val ascending: Boolean // true = A->Z (pick earlier), false = Z->A (pick later)
)

@Composable
fun AlphabetOrderGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val problem = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 5231L)
        val first = 'A' + rng.nextInt(26)
        var second = 'A' + rng.nextInt(26)
        while (second == first) {
            second = 'A' + rng.nextInt(26)
        }
        val ascending = rng.nextInt(3) != 0 // 2/3 A->Z, 1/3 Z->A flip
        AlphabetProblem(first, second, ascending)
    }

    val leftWins = if (problem.ascending) problem.leftChar < problem.rightChar else problem.leftChar > problem.rightChar

    val stage = LocalAdaptiveStageMetrics.current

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
            color = if (problem.ascending) SkySoftTint else CoralSoftTint
        ) {
            Text(
                text = if (problem.ascending) "TAP EARLIER (A → Z)" else "TAP LATER (Z → A)",
                fontFamily = DisplayFont,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (problem.ascending) SkyText else CoralTextDark,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = stage.contentMaxWidth),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            listOf(true to problem.leftChar, false to problem.rightChar).forEachIndexed { idx, (isLeft, ch) ->
                Tactile3DButton(
                    onClick = {
                        val rt = (roundElapsedMs - shownAtMs).coerceAtLeast(90L)
                        onAnswer(isLeft == leftWins, rt)
                        qIndex += 1
                        shownAtMs = roundElapsedMs
                    },
                    faceColor = StudioSurfaceWhite,
                    lipColor = StudioShadowLip,
                    cornerRadius = 26.dp,
                    depth = 5.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(stage.buttonHeight1x2Tall)
                        .testTag("alpha_btn_$idx")
                ) {
                    Text(
                        text = "$ch",
                        fontFamily = DisplayFont,
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Black,
                        color = InkPrimary
                    )
                }
            }
        }
    }
}

// 40. CLOCK READ (Analog to Digital Time)
private data class ClockProblem(
    val hour: Int,
    val minute: Int,
    val options: List<String>
) {
    val answerText: String get() = "$hour:${minute.toString().padStart(2, '0')}"
}

@Composable
fun ClockFlipGameCanvas(
    roundSeed: Long,
    onAnswer: (Boolean, Long) -> Unit
) {
    val roundElapsedMs by rememberUpdatedState(LocalRoundElapsedMs.current)
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var shownAtMs by remember(roundSeed) { mutableLongStateOf(0L) }

    val problem = remember(roundSeed, qIndex) {
        val rng = Random(roundSeed + qIndex * 7411L)
        val hour = rng.nextInt(1, 13)
        val minute = listOf(0, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55)[rng.nextInt(12)]
        val answer = "$hour:${minute.toString().padStart(2, '0')}"
        val opts = mutableSetOf(answer)
        while (opts.size < 4) {
            val h = if (rng.nextBoolean()) hour else ((hour + rng.nextInt(1, 5) - 1) % 12) + 1
            val m = listOf(0, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55)[rng.nextInt(12)]
            opts.add("$h:${m.toString().padStart(2, '0')}")
        }
        ClockProblem(hour, minute, opts.shuffled(rng))
    }

    val stage = LocalAdaptiveStageMetrics.current
    val clockSize = (stage.stageHeight * 0.30f).coerceIn(136.dp, 204.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = stage.horizontalPadding, vertical = stage.verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = "WHAT TIME IS IT?",
            style = MaterialTheme.typography.labelLarge,
            color = CoralHero,
            letterSpacing = 1.2.sp
        )

        val clockBg = StudioSurfaceWhite
        val clockRingCol = InkPrimary.copy(alpha = 0.14f)
        val tickMajorCol = InkPrimary
        val tickMinorCol = InkMuted
        val minuteHandCol = SkyPrimary
        val hourHandCol = CoralHero

        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            borderColor = StudioBorderSoft,
            lipColor = StudioShadowLip,
            cornerRadius = 110.dp,
            lipHeight = 4.dp,
            modifier = Modifier.size(clockSize)
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val radius = size.minDimension / 2f

                drawCircle(color = clockBg, radius = radius, center = Offset(cx, cy))
                drawCircle(
                    color = clockRingCol,
                    radius = radius - 2.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.dp.toPx())
                )

                // 12 hour ticks
                for (i in 0 until 12) {
                    val angle = (i * 30.0 - 90.0) * PI / 180.0
                    val isCardinal = i % 3 == 0
                    val innerR = radius * (if (isCardinal) 0.74f else 0.83f)
                    val outerR = radius * 0.92f
                    drawLine(
                        color = if (isCardinal) tickMajorCol else tickMinorCol,
                        start = Offset(cx + (cos(angle) * innerR).toFloat(), cy + (sin(angle) * innerR).toFloat()),
                        end = Offset(cx + (cos(angle) * outerR).toFloat(), cy + (sin(angle) * outerR).toFloat()),
                        strokeWidth = if (isCardinal) 3.5.dp.toPx() else 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Minute hand (long, SkyPrimary)
                val minAngle = (problem.minute * 6.0 - 90.0) * PI / 180.0
                drawLine(
                    color = minuteHandCol,
                    start = Offset(cx, cy),
                    end = Offset(
                        cx + (cos(minAngle) * radius * 0.72f).toFloat(),
                        cy + (sin(minAngle) * radius * 0.72f).toFloat()
                    ),
                    strokeWidth = 4.5.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Hour hand (short, CoralHero)
                val hourAngle = (((problem.hour % 12) + problem.minute / 60.0) * 30.0 - 90.0) * PI / 180.0
                drawLine(
                    color = hourHandCol,
                    start = Offset(cx, cy),
                    end = Offset(
                        cx + (cos(hourAngle) * radius * 0.48f).toFloat(),
                        cy + (sin(hourAngle) * radius * 0.48f).toFloat()
                    ),
                    strokeWidth = 6.dp.toPx(),
                    cap = StrokeCap.Round
                )

                drawCircle(color = tickMajorCol, radius = 5.5.dp.toPx(), center = Offset(cx, cy))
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
                                onAnswer(opt == problem.answerText, rt)
                                qIndex += 1
                                shownAtMs = roundElapsedMs
                            },
                            faceColor = StudioSurfaceWhite,
                            lipColor = StudioShadowLip,
                            cornerRadius = 18.dp,
                            depth = 4.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(stage.buttonHeight2x2)
                                .testTag("clock_opt_${rIdx * 2 + cIdx}")
                        ) {
                            Text(
                                text = opt,
                                fontFamily = TelemetryMonoFont,
                                fontSize = 22.sp,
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
