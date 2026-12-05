package me.mindrush.ui.screens.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import me.mindrush.model.MiniGameType
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.DarkStageSurfaceBg
import me.mindrush.ui.theme.GoldText
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.MemoryViolet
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
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.TrophyGoldDark
import me.mindrush.ui.theme.TrophyGoldTint

/**
 * Pause-aware round clock locals injected by `ActiveRoundStage` so all 30 mini-games
 * freeze timers/animations on Pause and measure reaction time without pause inflation.
 */
val LocalRoundPaused = compositionLocalOf { false }
val LocalRoundElapsedMs = compositionLocalOf { 0L }

suspend fun pauseAwareDelay(durationMs: Long, isPausedProvider: () -> Boolean) {
    var remaining = durationMs
    var lastMs = me.mindrush.model.PlatformTime.nanoTime() / 1_000_000L
    while (remaining > 0L) {
        delay(remaining.coerceAtMost(35L))
        val nowMs = me.mindrush.model.PlatformTime.nanoTime() / 1_000_000L
        if (!isPausedProvider()) {
            remaining -= (nowMs - lastMs).coerceAtLeast(0L)
        }
        lastMs = nowMs
    }
}

suspend fun runPauseAwareAnimation(
    durationMs: Int,
    isPausedProvider: () -> Boolean,
    onProgress: suspend (Float) -> Unit
) {
    val totalMs = durationMs.coerceAtLeast(1).toFloat()
    var elapsedMs = 0f
    var lastNs = -1L
    onProgress(0f)
    while (elapsedMs < totalMs) {
        withFrameNanos { frameNs ->
            val dtMs = if (lastNs < 0L) 0f else ((frameNs - lastNs) / 1_000_000f).coerceIn(0f, 64f)
            lastNs = frameNs
            if (!isPausedProvider()) {
                elapsedMs = (elapsedMs + dtMs).coerceAtMost(totalMs)
            }
        }
        onProgress((elapsedMs / totalMs).coerceIn(0f, 1f))
    }
}

@Composable
fun rememberPauseAwareLoopProgress(
    durationMs: Int,
    pingPong: Boolean = false
): State<Float> {
    val pausedState by rememberUpdatedState(LocalRoundPaused.current)
    val progress = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(durationMs, pingPong) {
        val period = durationMs.coerceAtLeast(1).toFloat()
        var elapsed = 0f
        var lastNs = -1L
        while (true) {
            withFrameNanos { frameNs ->
                val dtMs = if (lastNs < 0L) 0f else ((frameNs - lastNs) / 1_000_000f).coerceIn(0f, 64f)
                lastNs = frameNs
                if (!pausedState) {
                    elapsed += dtMs
                }
            }
            val cyclePos = (elapsed / period)
            progress.floatValue = if (pingPong) {
                val mod2 = cyclePos % 2f
                if (mod2 <= 1f) mod2 else 2f - mod2
            } else {
                cyclePos % 1f
            }
        }
    }
    return progress
}

/**
 * Unified Stage Dispatcher routing all 30 playable MindRush mini-games (`ID 0`..`28`, `ID 30`).
 */
@Composable
fun MiniGameStageDispatcher(
    gameType: MiniGameType,
    roundSeed: Long,
    colorblindMode: Boolean,
    onAnswer: (Boolean, Long) -> Unit
) {
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val metrics = remember(maxWidth, maxHeight) {
            me.mindrush.ui.components.AdaptiveStageMetrics(
                stageWidth = if (maxWidth.value < 3000f && maxWidth.value > 100f) maxWidth else 360.dp,
                stageHeight = if (maxHeight.value < 3000f && maxHeight.value > 150f) maxHeight else 640.dp
            )
        }
        androidx.compose.runtime.CompositionLocalProvider(
            me.mindrush.ui.components.LocalAdaptiveStageMetrics provides metrics
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (metrics.isTabletWidth) ((metrics.stageWidth - metrics.maxContentWidth) / 2f).coerceAtLeast(0.dp) else 0.dp),
                contentAlignment = Alignment.Center
            ) {
                when (gameType) {
                    // Calculation (6)
                    MiniGameType.OPERATIONS -> OperationsGameCanvas(roundSeed, onAnswer)
                    MiniGameType.SIMPLICITY -> SimplicityGameCanvas(roundSeed, onAnswer)
                    MiniGameType.ADDITION_ADDICTION -> AdditionAddictionGameCanvas(roundSeed, onAnswer)
                    MiniGameType.ADDITION_LINK -> AdditionLinkGameCanvas(roundSeed, onAnswer)
                    MiniGameType.CARD_CALCULATIONS -> CardCalculationsGameCanvas(roundSeed, onAnswer)
                    MiniGameType.MAKE_10 -> Make10GameCanvas(roundSeed, onAnswer)

                    // Memory (6)
                    MiniGameType.FOLLOW_THE_LEADER -> SequenceLeaderGameCanvas(roundSeed, reverseOrder = false, onAnswer = onAnswer)
                    MiniGameType.UNFOLLOW_THE_LEADER -> SequenceLeaderGameCanvas(roundSeed, reverseOrder = true, onAnswer = onAnswer)
                    MiniGameType.CONCENTRATION -> ConcentrationGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.HIGH_OR_LOW -> HighOrLowGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.WEATHERCAST -> WeathercastGameCanvas(roundSeed, onAnswer)
                    MiniGameType.SPINNING_BLOCK -> SpinningBlockGameCanvas(roundSeed, onAnswer)

                    // Judgment & Speed (6)
                    MiniGameType.FLICK_MASTER -> FlickMasterGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.REVERSE_RPS -> ReverseRpsGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.COLOR_OF_DECEPTION -> ColorOfDeceptionGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.TAP_THE_COLOR -> TapTheColorGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.RAPID_SORTING -> RapidSortingGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.COLOR_SWITCH -> ColorSwitchGameCanvas(roundSeed, colorblindMode, onAnswer)

                    // Observation, Accuracy & Speed (12)
                    MiniGameType.TOUCH_THE_NUMBER -> TouchTheNumberGameCanvas(roundSeed, plusMode = false, onAnswer = onAnswer)
                    MiniGameType.TOUCH_THE_NUMBER_PLUS -> TouchTheNumberGameCanvas(roundSeed, plusMode = true, onAnswer = onAnswer)
                    MiniGameType.MATCHING -> MatchingGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.BIRD_WATCHING -> BirdWatchingGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.REFLECTION -> ReflectionGameCanvas(roundSeed, onAnswer)
                    MiniGameType.RAINFALL -> RainfallGameCanvas(roundSeed, onAnswer)
                    MiniGameType.PATH_TO_SAFETY -> PathToSafetyGameCanvas(roundSeed, onAnswer)
                    MiniGameType.QUICK_EYE -> QuickEyeGameCanvas(roundSeed, onAnswer)
                    MiniGameType.DRIVE_THE_GEAR -> DriveTheGearGameCanvas(roundSeed, onAnswer)
                    MiniGameType.BREAK_THE_BLOCK -> BreakTheBlockGameCanvas(roundSeed, onAnswer)
                    MiniGameType.HEXA_CHAIN -> HexaChainGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.MISSING_PIECES -> MissingPiecesGameCanvas(roundSeed, onAnswer)

                    // Expanded Collection (20 New Games: IDs 31..50)
                    MiniGameType.BIGGER_SUM -> BiggerSumGameCanvas(roundSeed, onAnswer)
                    MiniGameType.NUMBER_SEQUENCE -> NumberSequenceGameCanvas(roundSeed, onAnswer)
                    MiniGameType.EXACT_CHANGE -> ExactChangeGameCanvas(roundSeed, onAnswer)
                    MiniGameType.TRUE_OR_FALSE_MATH -> TrueOrFalseMathGameCanvas(roundSeed, onAnswer)
                    MiniGameType.STOP_THE_BAR -> StopTheBarGameCanvas(roundSeed, onAnswer)
                    MiniGameType.WHACK_THE_SIGNAL -> WhackTheSignalGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.QUICK_REFLEX -> QuickReflexGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.EVEN_OR_ODD -> EvenOrOddGameCanvas(roundSeed, onAnswer)
                    MiniGameType.ALPHABET_ORDER -> AlphabetOrderGameCanvas(roundSeed, onAnswer)
                    MiniGameType.CLOCK_FLIP -> ClockFlipGameCanvas(roundSeed, onAnswer)
                    MiniGameType.MIRROR_MATCH -> MirrorMatchGameCanvas(roundSeed, onAnswer)
                    MiniGameType.ROTATE_FIT -> RotateFitGameCanvas(roundSeed, onAnswer)
                    MiniGameType.PRECISION_SLIDER -> PrecisionSliderGameCanvas(roundSeed, onAnswer)
                    MiniGameType.ODD_ONE_OUT -> OddOneOutGameCanvas(roundSeed, colorblindMode, onAnswer)
                    MiniGameType.MOST_COMMON -> MostCommonGameCanvas(roundSeed, onAnswer)
                    MiniGameType.WORD_HUNT -> WordHuntGameCanvas(roundSeed, onAnswer)
                    MiniGameType.SHADOW_MATCH -> ShadowMatchGameCanvas(roundSeed, onAnswer)
                    MiniGameType.NUMBER_FLASH -> NumberFlashGameCanvas(roundSeed, onAnswer)
                    MiniGameType.GRID_MEMORY -> GridMemoryGameCanvas(roundSeed, onAnswer)
                    MiniGameType.COLOR_ECHO -> ColorEchoGameCanvas(roundSeed, colorblindMode, onAnswer)
                }
            }
        }
    }
}

/**
 * Interactive Teach-by-Doing Visual Guide tailored specifically to every single one of the
 * 30 MindRush mini-games. Shows realistic miniature game controls and a clear step cue badge.
 */
@Composable
fun MiniGameHowToDemo(
    gameType: MiniGameType,
    demoStep: Int
) {
    val isAlt = demoStep % 2 == 1
    val step3 = demoStep % 3

    when (gameType) {
        // 1. Operations
        MiniGameType.OPERATIONS -> {
            GuideStageColumn(cue = if (isAlt) "8 + 3 = 11  →  Tap +" else "Pick the missing math sign") {
                Text(
                    text = if (isAlt) "8  [ + ]  3  =  11" else "8  [ ? ]  3  =  11",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("+", "−", "×", "÷").forEachIndexed { idx, op ->
                        GuideOptionBox(label = op, highlighted = isAlt && idx == 0)
                    }
                }
            }
        }

        // 2. Simplicity
        MiniGameType.SIMPLICITY -> {
            GuideStageColumn(cue = "Solve single-digit answer (1–9)") {
                Text(
                    text = if (isAlt) "12 − 5  =  [ 7 ]" else "12 − 5  =  [ ? ]",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("5", "6", "7", "8").forEach { num ->
                        GuideOptionBox(label = num, highlighted = isAlt && num == "7")
                    }
                }
            }
        }

        // 3. Addition Addiction
        MiniGameType.ADDITION_ADDICTION -> {
            GuideStageColumn(cue = "Tap tiles that add up to Target 11") {
                GuideTargetBadge(text = "TARGET SUM: 11", color = CoralHero)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("6" to true, "5" to isAlt, "8" to false).forEach { (num, lit) ->
                        GuideOptionBox(label = num, highlighted = lit, highlightColor = SkyPrimary)
                    }
                }
            }
        }

        // 4. Addition Link
        MiniGameType.ADDITION_LINK -> {
            GuideStageColumn(cue = "Drag across adjacent numbers to hit Target 9") {
                GuideTargetBadge(text = "TARGET: 9", color = SkyText)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GuideOptionBox(label = "4", highlighted = true, highlightColor = MintSuccess)
                    Text("→", fontWeight = FontWeight.Bold, color = MintText)
                    GuideOptionBox(label = "5", highlighted = isAlt, highlightColor = MintSuccess)
                    Text("·", fontWeight = FontWeight.Bold, color = InkSecondary)
                    GuideOptionBox(label = "2", highlighted = false)
                }
            }
        }

        // 5. Card Calculations
        MiniGameType.CARD_CALCULATIONS -> {
            val cardText = when (step3) {
                0 -> "Card 1:  +4"
                1 -> "Card 2:  +6"
                else -> "Total  =  10"
            }
            GuideStageColumn(cue = "Remember each card, then pick the final total") {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(StudioSurfaceWhite)
                        .border(2.dp, if (step3 == 2) MintSuccess else SkyPrimary, RoundedCornerShape(14.dp))
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(cardText, fontFamily = TelemetryMonoFont, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("8", "10", "12").forEach { choice ->
                        GuideOptionBox(label = choice, highlighted = step3 == 2 && choice == "10", size = 38.dp)
                    }
                }
            }
        }

        // 6. Make 10
        MiniGameType.MAKE_10 -> {
            GuideStageColumn(cue = "Pair two tiles that equal 10 (7 + 3 = 10)") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("7" to true, "3" to isAlt, "6" to false, "4" to false).forEach { (num, lit) ->
                        GuideOptionBox(label = num, highlighted = lit, highlightColor = MintSuccess)
                    }
                }
            }
        }

        // 7 & 8. Follow / Unfollow the Leader
        MiniGameType.FOLLOW_THE_LEADER, MiniGameType.UNFOLLOW_THE_LEADER -> {
            val reverse = gameType == MiniGameType.UNFOLLOW_THE_LEADER
            val order = if (reverse) listOf(2, 1, 0) else listOf(0, 1, 2)
            val activePos = order[step3]
            GuideStageColumn(
                cue = if (reverse) "Tap in REVERSE order (3 → 2 → 1)" else "Tap in the SAME order (1 → 2 → 3)"
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (i in 0..2) {
                        val lit = i == activePos
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (lit) (if (reverse) CoralHero else MemoryViolet) else StudioSurfaceWhite)
                                .border(1.5.dp, if (lit) MemoryViolet else StudioBorderSoft, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${i + 1}",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (lit) Color.White else InkPrimary
                            )
                        }
                    }
                }
            }
        }

        // 9. Concentration
        MiniGameType.CONCENTRATION -> {
            GuideStageColumn(cue = "Flip two cards at a time to match pairs") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val cards = listOf("★" to true, "?" to false, "★" to isAlt, "?" to false)
                    cards.forEach { (sym, flipped) ->
                        GuideOptionBox(
                            label = if (flipped) sym else "?",
                            highlighted = flipped,
                            highlightColor = if (isAlt && flipped) MintSuccess else MemoryViolet
                        )
                    }
                }
            }
        }

        // 10. High or Low
        MiniGameType.HIGH_OR_LOW -> {
            GuideStageColumn(cue = "Compare the new card to the previous card") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("PREV", fontFamily = TelemetryMonoFont, fontSize = 9.sp, color = InkSecondary)
                        GuideOptionBox(label = "24", highlighted = false)
                    }
                    Text("→", fontWeight = FontWeight.Bold, color = InkSecondary)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("NOW", fontFamily = TelemetryMonoFont, fontSize = 9.sp, color = SkyText)
                        GuideOptionBox(label = if (isAlt) "15" else "42", highlighted = true, highlightColor = SkyPrimary)
                    }
                    GuidePillChoice(
                        label = if (isAlt) "▼ LOWER" else "▲ HIGHER",
                        active = true,
                        color = if (isAlt) CoralHero else MintSuccess
                    )
                }
            }
        }

        // 11. Weathercast
        MiniGameType.WEATHERCAST -> {
            GuideStageColumn(cue = if (isAlt) "Recall which region had Sunny weather" else "Memorize the weather in each region") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val items = listOf(
                        Triple(Icons.Filled.WbSunny, GoldText, true),
                        Triple(Icons.Filled.WaterDrop, SkyText, false),
                        Triple(Icons.Filled.Bolt, CoralHero, false),
                        Triple(Icons.Filled.AcUnit, MemoryViolet, false)
                    )
                    items.forEach { (iconVec, tintCol, target) ->
                        if (isAlt && !target) {
                            GuideOptionBox(label = "?", highlighted = false)
                        } else {
                            GuideIconOptionBox(
                                icon = iconVec,
                                iconTint = tintCol,
                                highlighted = isAlt && target,
                                highlightColor = MintSuccess
                            )
                        }
                    }
                }
            }
        }

        // 12. Spinning Block
        MiniGameType.SPINNING_BLOCK -> {
            GuideStageColumn(cue = "Rotate the pattern 90° in your head & pick the match") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Mini2x2Pattern(litCells = setOf(0, 1), accent = MemoryViolet)
                    Text("↻ 90° CW", fontFamily = TelemetryMonoFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CoralHero)
                    Mini2x2Pattern(litCells = setOf(1, 3), accent = if (isAlt) MintSuccess else SkyPrimary)
                }
            }
        }

        // 13. Flick Master
        MiniGameType.FLICK_MASTER -> {
            val isRedOpposite = isAlt
            val badgeCol = if (isRedOpposite) CoralHero else SkyPrimary
            GuideStageColumn(
                cue = if (isRedOpposite) "▲ Red Card: Swipe OPPOSITE (←)" else "● Blue Card: Swipe SAME way (→)"
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(badgeCol),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("→", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    GuidePillChoice(
                        label = if (isRedOpposite) "Swipe ←" else "Swipe →",
                        active = true,
                        color = badgeCol
                    )
                }
            }
        }

        // 14. Reverse RPS
        MiniGameType.REVERSE_RPS -> {
            val loseRule = isAlt
            val col = if (loseRule) CoralHero else SkyPrimary
            GuideStageColumn(
                cue = if (loseRule) "Coral LOSE rule: Rock beats Scissors" else "Blue WIN rule: Paper beats Rock"
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GuideTargetBadge(text = if (loseRule) "LOSE VS ROCK" else "WIN VS ROCK", color = col)
                    Text("→", fontWeight = FontWeight.Bold, color = InkPrimary)
                    GuideIconOptionBox(
                        icon = if (loseRule) Icons.Filled.ContentCut else Icons.Filled.PanTool,
                        iconTint = Color.White,
                        highlighted = true,
                        highlightColor = col
                    )
                }
            }
        }

        // 15. Color of Deception
        MiniGameType.COLOR_OF_DECEPTION -> {
            val mismatch = isAlt
            GuideStageColumn(
                cue = if (mismatch) "Word 'BLUE' in Coral ink  →  Tap NO" else "Word 'BLUE' in Blue ink  →  Tap YES"
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BLUE",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (mismatch) CoralHero else SkyPrimary
                    )
                    GuidePillChoice(
                        label = if (mismatch) "✕ NO" else "✓ YES",
                        active = true,
                        color = if (mismatch) CoralHero else MintSuccess
                    )
                }
            }
        }

        // 16. Tap the Color
        MiniGameType.TAP_THE_COLOR -> {
            GuideStageColumn(cue = "Tap colored tiles in the order shown at the top") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Order:", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    GuideColorDot(symbol = "1 ●", color = SkyPrimary)
                    Text("→", fontSize = 11.sp, color = InkSecondary)
                    GuideColorDot(symbol = "2 ▲", color = CoralHero)
                    Text("→", fontSize = 11.sp, color = InkSecondary)
                    GuideColorDot(symbol = "3 ■", color = MintSuccess)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val cols = listOf(SkyPrimary to "●", CoralHero to "▲", MintSuccess to "■")
                    cols.forEachIndexed { idx, (c, s) ->
                        val active = idx == step3
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(c)
                                .border(if (active) 3.dp else 1.dp, if (active) InkPrimary else Color.White, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(s, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 17. Rapid Sorting
        MiniGameType.RAPID_SORTING -> {
            GuideStageColumn(cue = if (isAlt) "▲ Coral shape  →  Tap Right Gate" else "● Blue shape  →  Tap Left Gate") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GuidePillChoice(label = "← ● Left", active = !isAlt, color = SkyPrimary)
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isAlt) CoralHero else SkyPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (isAlt) "▲" else "●", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    GuidePillChoice(label = "▲ Right →", active = isAlt, color = CoralHero)
                }
            }
        }

        // 18. Color Switch
        MiniGameType.COLOR_SWITCH -> {
            val cols = listOf(SkyPrimary to "●", CoralHero to "▲", MintSuccess to "■")
            val (curCol, curSym) = cols[step3]
            val matched = step3 == 0
            GuideStageColumn(cue = if (matched) "Orb matches Target (● Blue)  →  CATCH!" else "Wait until the orb turns ● Blue...") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GuideTargetBadge(text = "TARGET: ●", color = SkyPrimary)
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(curCol)
                            .border(2.5.dp, if (matched) TrophyGold else Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(curSym, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    GuidePillChoice(label = if (matched) "CATCH!" else "Wait...", active = matched, color = MintSuccess)
                }
            }
        }

        // 19 & 20. Touch the Number / Plus
        MiniGameType.TOUCH_THE_NUMBER, MiniGameType.TOUCH_THE_NUMBER_PLUS -> {
            val plus = gameType == MiniGameType.TOUCH_THE_NUMBER_PLUS
            val items = if (plus) listOf("-2", "1+2", "7") else listOf("1", "2", "3")
            GuideStageColumn(
                cue = if (plus) "Solve & tap from lowest to highest (-2 → 3 → 7)" else "Tap numbers in order from 1 up to 9"
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items.forEachIndexed { idx, lbl ->
                        GuideOptionBox(
                            label = lbl,
                            highlighted = idx == step3,
                            highlightColor = SkyPrimary,
                            size = 46.dp
                        )
                    }
                }
            }
        }

        // 21. Matching
        MiniGameType.MATCHING -> {
            GuideStageColumn(cue = "Find and tap the two identical symbol tiles") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("●" to true, "▲" to false, "●" to isAlt, "■" to false).forEach { (sym, match) ->
                        GuideOptionBox(label = sym, highlighted = match, highlightColor = MintSuccess)
                    }
                }
            }
        }

        // 22. Bird Watching
        MiniGameType.BIRD_WATCHING -> {
            GuideStageColumn(cue = "Count the target birds on the wires (3 Blue birds)") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(SkyPrimary, CoralHero, SkyPrimary, SkyPrimary).forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(c),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(16.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    // Crisp vector bird silhouette
                                    drawCircle(Color.White, w * 0.25f, Offset(w * 0.44f, h * 0.54f))
                                    val beak = Path().apply {
                                        moveTo(w * 0.68f, h * 0.44f)
                                        lineTo(w * 0.92f, h * 0.52f)
                                        lineTo(w * 0.66f, h * 0.62f)
                                        close()
                                    }
                                    drawPath(beak, Color.White)
                                    val tail = Path().apply {
                                        moveTo(w * 0.24f, h * 0.52f)
                                        lineTo(w * 0.06f, h * 0.36f)
                                        lineTo(w * 0.12f, h * 0.66f)
                                        close()
                                    }
                                    drawPath(tail, Color.White)
                                }
                            }
                        }
                    }
                    Text("→", fontWeight = FontWeight.Bold, color = InkSecondary)
                    GuideOptionBox(label = "3", highlighted = isAlt, highlightColor = MintSuccess, size = 38.dp)
                }
            }
        }

        // 23. Reflection
        MiniGameType.REFLECTION -> {
            GuideStageColumn(cue = "Trace the laser bounce off ╱ mirrors to its exit port") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GuideTargetBadge(text = "LASER IN ↓", color = CoralHero)
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioSurfaceWhite)
                            .border(1.5.dp, SkyPrimary, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("╱", fontFamily = TelemetryMonoFont, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SkyText)
                    }
                    GuidePillChoice(label = "EXIT R1 →", active = isAlt, color = MintSuccess)
                }
            }
        }

        // 24. Rainfall
        MiniGameType.RAINFALL -> {
            GuideStageColumn(cue = "Watch the falling drops and tap the matching lane (1–4)") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("L1", "L2", "L3", "L4").forEachIndexed { idx, lbl ->
                        if (idx == 1) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SkyPrimary)
                                    .border(2.dp, SkyPrimary, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                    Text(lbl, fontFamily = TelemetryMonoFont, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        } else {
                            GuideOptionBox(
                                label = lbl,
                                highlighted = false,
                                highlightColor = SkyPrimary,
                                size = 46.dp
                            )
                        }
                    }
                }
            }
        }

        // 25. Path to Safety
        MiniGameType.PATH_TO_SAFETY -> {
            GuideStageColumn(cue = "Tap adjacent safe tiles to guide the runner to Goal ★") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GuideIconOptionBox(
                        icon = Icons.Filled.DirectionsRun,
                        iconTint = if (!isAlt) Color.White else SkyText,
                        highlighted = !isAlt,
                        highlightColor = SkyPrimary,
                        size = 38.dp
                    )
                    Text("→", fontWeight = FontWeight.Bold, color = MintText)
                    GuideOptionBox(label = "✓", highlighted = isAlt, highlightColor = MintSuccess, size = 38.dp)
                    Text("→", fontWeight = FontWeight.Bold, color = MintText)
                    GuideOptionBox(label = "★", highlighted = true, highlightColor = TrophyGold, size = 38.dp)
                }
            }
        }

        // 26. Quick Eye
        MiniGameType.QUICK_EYE -> {
            GuideStageColumn(cue = "Spot the symbol that flashes across the stage") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GuideTargetBadge(text = if (isAlt) "FLASH: ★" else "→ → ★ → →", color = MemoryViolet)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("◆", "★", "●").forEach { sym ->
                            GuideOptionBox(label = sym, highlighted = isAlt && sym == "★", highlightColor = MintSuccess, size = 38.dp)
                        }
                    }
                }
            }
        }

        // 27. Drive the Gear
        MiniGameType.DRIVE_THE_GEAR -> {
            GuideStageColumn(cue = "Adjacent gears spin opposite: CW (↻) drives CCW (↺)") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SkyPrimary.copy(alpha = 0.14f))
                            .border(1.dp, SkyPrimary.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = SkyText, modifier = Modifier.size(14.dp))
                        Text("CW ↻", fontFamily = TelemetryMonoFont, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SkyText)
                    }
                    Text("→", fontWeight = FontWeight.Bold, color = InkSecondary)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(CoralHero.copy(alpha = 0.14f))
                            .border(1.dp, CoralHero.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = CoralHero, modifier = Modifier.size(14.dp))
                        Text("CCW ↺", fontFamily = TelemetryMonoFont, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CoralHero)
                    }
                    GuidePillChoice(label = "Tap ↺", active = isAlt, color = MintSuccess)
                }
            }
        }

        // 28. Break the Block
        MiniGameType.BREAK_THE_BLOCK -> {
            GuideStageColumn(cue = "Tap the cracked block rapidly until it shatters!") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isAlt) MintSuccess else CoralHero),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isAlt) Icons.Filled.AutoAwesome else Icons.Filled.GridView,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    GuidePillChoice(
                        label = if (isAlt) "SHATTERED!" else "TAP RAPIDLY!",
                        active = true,
                        color = if (isAlt) MintSuccess else CoralHero
                    )
                }
            }
        }

        // 29. Hexa Chain
        MiniGameType.HEXA_CHAIN -> {
            GuideStageColumn(cue = "Connect 3 matching symbols in the target order") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GuideTargetBadge(text = "CHAIN: ● → ▲ → ■", color = MemoryViolet)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("●" to SkyPrimary, "▲" to CoralHero, "■" to MintSuccess).forEachIndexed { idx, (sym, col) ->
                            GuideOptionBox(
                                label = sym,
                                highlighted = idx <= step3,
                                highlightColor = col,
                                size = 36.dp
                            )
                        }
                    }
                }
            }
        }

        // 30. Missing Pieces
        MiniGameType.MISSING_PIECES -> {
            GuideStageColumn(cue = "Pick the puzzle cutout that completes the shape") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GuideTargetBadge(text = "▣ + [ ? ]", color = SkyText)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("◢", "◣", "◥").forEachIndexed { idx, piece ->
                            GuideOptionBox(
                                label = piece,
                                highlighted = isAlt && idx == 0,
                                highlightColor = MintSuccess,
                                size = 38.dp
                            )
                        }
                    }
                }
            }
        }

        // 31. Bigger Side
        MiniGameType.BIGGER_SUM -> {
            GuideStageColumn(cue = "Tap the math card with the higher total") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GuidePillChoice(label = "8 + 7", active = false, color = SkyPrimary)
                    GuidePillChoice(label = "6 × 3", active = isAlt, color = CoralHero)
                }
            }
        }

        // 32. Next in Line
        MiniGameType.NUMBER_SEQUENCE -> {
            GuideStageColumn(cue = "Spot the pattern and pick the next number") {
                Text(
                    text = if (isAlt) "4 · 8 · 12 · 16 · [20]" else "4 · 8 · 12 · 16 · [ ? ]",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            }
        }

        // 33. Coin Dash
        MiniGameType.EXACT_CHANGE -> {
            GuideStageColumn(cue = "Tap coins to match the exact target total") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GuideTargetBadge(text = "35¢", color = GoldText)
                    GuideOptionBox(label = "25¢", highlighted = true, highlightColor = TrophyGold, size = 40.dp)
                    GuideOptionBox(label = "10¢", highlighted = isAlt, highlightColor = SkyPrimary, size = 40.dp)
                }
            }
        }

        // 34. Quick Check
        MiniGameType.TRUE_OR_FALSE_MATH -> {
            GuideStageColumn(cue = "Check fast — tap TRUE or FALSE") {
                Text("7 × 6 = 42", fontFamily = TelemetryMonoFont, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GuidePillChoice(label = "TRUE", active = isAlt, color = MintSuccess)
                    GuidePillChoice(label = "FALSE", active = false, color = CoralHero)
                }
            }
        }

        // 35. Bullseye Bar
        MiniGameType.STOP_THE_BAR -> {
            GuideStageColumn(cue = "Tap STOP right inside the green zone") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GuideTargetBadge(text = "▬ █ ▬", color = MintText)
                    GuidePillChoice(label = "STOP!", active = isAlt, color = CoralHero)
                }
            }
        }

        // 36. Flash Tap
        MiniGameType.WHACK_THE_SIGNAL -> {
            GuideStageColumn(cue = "Tap the green bolt pad, avoid red traps") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GuideOptionBox(label = "✕", highlighted = true, highlightColor = CoralHero, size = 38.dp)
                    GuideOptionBox(label = "⚡", highlighted = isAlt, highlightColor = MintSuccess, size = 38.dp)
                    GuideOptionBox(label = "•", highlighted = false, size = 38.dp)
                }
            }
        }

        // 37. Green Light
        MiniGameType.QUICK_REFLEX -> {
            GuideStageColumn(cue = "Wait on red/amber — smash GO on green!") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GuideTargetBadge(text = if (isAlt) "● GREEN" else "● RED", color = if (isAlt) MintText else CoralHero)
                    GuidePillChoice(label = if (isAlt) "GO!" else "WAIT", active = isAlt, color = MintSuccess)
                }
            }
        }

        // 38. Split Sort
        MiniGameType.EVEN_OR_ODD -> {
            GuideStageColumn(cue = "Watch the rule banner and sort each number") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GuideTargetBadge(text = "42", color = MemoryViolet)
                    GuidePillChoice(label = "EVEN", active = isAlt, color = SkyPrimary)
                    GuidePillChoice(label = "ODD", active = false, color = CoralHero)
                }
            }
        }

        // 39. A to Z Race
        MiniGameType.ALPHABET_ORDER -> {
            GuideStageColumn(cue = "Check A→Z or Z→A and tap the winning letter") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GuideTargetBadge(text = "A → Z", color = SkyText)
                    GuideOptionBox(label = "D", highlighted = isAlt, highlightColor = MintSuccess, size = 38.dp)
                    GuideOptionBox(label = "M", highlighted = false, size = 38.dp)
                }
            }
        }

        // 40. Clock Read
        MiniGameType.CLOCK_FLIP -> {
            GuideStageColumn(cue = "Read the hands and tap the matching time") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GuideTargetBadge(text = "🕒", color = CoralHero)
                    GuidePillChoice(label = "3:00", active = isAlt, color = SkyPrimary)
                    GuidePillChoice(label = "3:15", active = false, color = InkSecondary)
                }
            }
        }

        // 41. Mirror Image
        MiniGameType.MIRROR_MATCH -> {
            GuideStageColumn(cue = "Pick the exact left-to-right mirror flip") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    GuideOptionBox(label = "┗", highlighted = true, highlightColor = MemoryViolet, size = 40.dp)
                    Text("↔", fontWeight = FontWeight.Bold, color = InkSecondary)
                    GuideOptionBox(label = "┛", highlighted = isAlt, highlightColor = SkyPrimary, size = 40.dp)
                }
            }
        }

        // 42. Spin Match
        MiniGameType.ROTATE_FIT -> {
            GuideStageColumn(cue = "Rotate the shape clockwise by the shown angle") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    GuideTargetBadge(text = "90° ↻", color = CoralHero)
                    GuideOptionBox(label = "┏", highlighted = isAlt, highlightColor = DarkStageSurfaceBg, size = 40.dp)
                }
            }
        }

        // 43. Center Drop
        MiniGameType.PRECISION_SLIDER -> {
            GuideStageColumn(cue = "Tap the bar at the target percentage") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GuideTargetBadge(text = "TARGET 75%", color = CoralHero)
                    GuidePillChoice(label = if (isAlt) "HIT!" else "TAP BAR", active = isAlt, color = MintSuccess)
                }
            }
        }

        // 44. Spot the Odd
        MiniGameType.ODD_ONE_OUT -> {
            GuideStageColumn(cue = "Spot and tap the single different tile") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("★", "★", "♦", "★").forEachIndexed { idx, s ->
                        GuideOptionBox(
                            label = s,
                            highlighted = isAlt && idx == 2,
                            highlightColor = CoralHero,
                            size = 36.dp
                        )
                    }
                }
            }
        }

        // 45. Majority Rule
        MiniGameType.MOST_COMMON -> {
            GuideStageColumn(cue = "Tap whichever symbol appears the most times") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GuideTargetBadge(text = "★ ★ ★ ● ★", color = GoldText)
                    GuideOptionBox(label = "★", highlighted = isAlt, highlightColor = TrophyGold, size = 36.dp)
                }
            }
        }

        // 46. Letter Spot
        MiniGameType.WORD_HUNT -> {
            GuideStageColumn(cue = "Find and tap the one hidden letter") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("O", "O", "Q", "O").forEachIndexed { idx, ch ->
                        GuideOptionBox(
                            label = ch,
                            highlighted = isAlt && idx == 2,
                            highlightColor = CoralHero,
                            size = 36.dp
                        )
                    }
                }
            }
        }

        // 47. Shadow Pair
        MiniGameType.SHADOW_MATCH -> {
            GuideStageColumn(cue = "Match the colored emblem to its dark shadow") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    GuideOptionBox(label = "★", highlighted = true, highlightColor = TrophyGold, size = 40.dp)
                    GuideOptionBox(label = "★", highlighted = isAlt, highlightColor = DarkStageSurfaceBg, size = 40.dp)
                }
            }
        }

        // 48. Digit Flash
        MiniGameType.NUMBER_FLASH -> {
            GuideStageColumn(cue = if (isAlt) "Enter the hidden digits on the keypad" else "Memorize the code before it hides") {
                GuideTargetBadge(
                    text = if (isAlt) "• • •" else "7  4  9",
                    color = if (isAlt) MemoryViolet else CoralHero
                )
            }
        }

        // 49. Tile Flash
        MiniGameType.GRID_MEMORY -> {
            GuideStageColumn(cue = if (isAlt) "Tap every tile that lit up" else "Remember the glowing pattern") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(true, false, true, true).forEach { lit ->
                        GuideOptionBox(
                            label = if (lit) "■" else " ",
                            highlighted = lit,
                            highlightColor = MemoryViolet,
                            size = 34.dp
                        )
                    }
                }
            }
        }

        // 50. Color Recall
        MiniGameType.COLOR_ECHO -> {
            GuideStageColumn(cue = if (isAlt) "Answer which color was in that slot" else "Memorize the 3-color order") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GuideOptionBox(label = "1", highlighted = true, highlightColor = CoralHero, size = 34.dp)
                    GuideOptionBox(label = if (isAlt) "?" else "2", highlighted = true, highlightColor = SkyPrimary, size = 34.dp)
                    GuideOptionBox(label = "3", highlighted = true, highlightColor = TrophyGold, size = 34.dp)
                }
            }
        }
    }
}

@Composable
private fun GuideStageColumn(
    cue: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        content()
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(StudioSurfaceWhite)
                .border(1.dp, StudioBorderSoft, RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = cue,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary
            )
        }
    }
}

@Composable
private fun GuideOptionBox(
    label: String,
    highlighted: Boolean,
    highlightColor: Color = MintSuccess,
    size: androidx.compose.ui.unit.Dp = 42.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(if (highlighted) highlightColor else StudioSurfaceWhite)
            .border(
                width = if (highlighted) 2.dp else 1.2.dp,
                color = if (highlighted) highlightColor else StudioBorderSoft,
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = TelemetryMonoFont,
            fontSize = if (label.length > 2) 13.sp else 17.sp,
            fontWeight = FontWeight.Bold,
            color = if (highlighted) Color.White else InkPrimary
        )
    }
}

@Composable
private fun GuideIconOptionBox(
    icon: ImageVector,
    iconTint: Color,
    highlighted: Boolean,
    highlightColor: Color = MintSuccess,
    size: androidx.compose.ui.unit.Dp = 42.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(if (highlighted) highlightColor else StudioSurfaceWhite)
            .border(
                width = if (highlighted) 2.dp else 1.2.dp,
                color = if (highlighted) highlightColor else StudioBorderSoft,
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlighted) Color.White else iconTint,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

@Composable
private fun GuideTargetBadge(
    text: String,
    color: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            fontFamily = TelemetryMonoFont,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun GuidePillChoice(
    label: String,
    active: Boolean,
    color: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) color else StudioSurfaceWhite)
            .border(1.5.dp, if (active) color else StudioBorderSoft, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (active) Color.White else InkPrimary
        )
    }
}

@Composable
private fun GuideColorDot(
    symbol: String,
    color: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(symbol, fontFamily = TelemetryMonoFont, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun Mini2x2Pattern(
    litCells: Set<Int>,
    accent: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        for (r in 0..1) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (c in 0..1) {
                    val idx = r * 2 + c
                    val lit = idx in litCells
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (lit) accent else StudioSurfaceWhite)
                            .border(1.dp, if (lit) accent else StudioBorderSoft, RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}
