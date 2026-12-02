package me.mindrush.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.model.AnimalGrade
import me.mindrush.model.CognitiveRadarScores
import me.mindrush.model.MiniGameType
import me.mindrush.model.ScoringEngine
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.AnimalGradeCrest
import me.mindrush.ui.components.CelebrationConfettiOverlay
import me.mindrush.ui.components.HexRadarChart
import me.mindrush.ui.components.MiniGameArtworkCanvas
import me.mindrush.ui.components.PerformanceGaugeMeter
import me.mindrush.ui.components.PersonalMasteryComparisonCard
import me.mindrush.ui.components.RotatingSunburstRays
import me.mindrush.ui.components.ScoreJuiceOverlay
import me.mindrush.ui.components.ScoreTrendLineChart
import me.mindrush.ui.components.SpinningRouletteWheel
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.components.TactileSurfaceCard
import me.mindrush.ui.components.TugOfWarBattleHud
import me.mindrush.ui.components.precisionArenaStageBackground
import me.mindrush.ui.screens.games.LocalRoundElapsedMs
import me.mindrush.ui.screens.games.LocalRoundPaused
import me.mindrush.ui.screens.games.MiniGameHowToDemo
import me.mindrush.ui.screens.games.MiniGameStageDispatcher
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
import me.mindrush.ui.theme.SkyPrimary
import me.mindrush.ui.theme.SkyPrimaryDark
import me.mindrush.ui.theme.SkySoftTint
import me.mindrush.ui.theme.StudioBorderSoft
import me.mindrush.ui.theme.StudioShadowLip
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.TrophyGoldDark
import me.mindrush.ui.theme.TrophyGoldTint
import me.mindrush.ui.viewmodel.ActiveSessionState
import me.mindrush.ui.viewmodel.BattleStage
import me.mindrush.ui.viewmodel.MindRushViewModel
import me.mindrush.ui.viewmodel.SessionMode
import kotlin.math.roundToInt

/**
 * Full-Screen Battle & Solo Session Host Orchestrator.
 * Implements trauma-decay screen shake, 5-sec HowTo animated micro-demos,
 * live 30-game Stage Dispatcher, and celebratory post-match performance analytics.
 */
@Composable
fun BattleSessionScreen(
    session: ActiveSessionState,
    profile: PlayerProfileEntity,
    viewModel: MindRushViewModel
) {
    var showLeaveMatchDialog by remember { mutableStateOf(false) }

    BackHandler {
        when (session.stage) {
            BattleStage.ACTIVE_ROUND -> {
                if (session.isPaused) viewModel.resumeRound() else viewModel.pauseRound()
            }
            BattleStage.VS_INTRO, BattleStage.ROULETTE_CHOICE, BattleStage.ROUND_INTERVAL, BattleStage.HOW_TO -> {
                if (session.mode == SessionMode.SOLO_TRAINING) {
                    viewModel.exitSessionToHub()
                } else {
                    if (session.stage == BattleStage.HOW_TO) viewModel.pauseRound()
                    showLeaveMatchDialog = true
                }
            }
            else -> viewModel.exitSessionToHub()
        }
    }

    val haptic = LocalHapticFeedback.current
    val shakeOffset = remember { Animatable(0f) }

    // Trauma-decay horizontal micro-shake on wrong answers (`game-feel` skill)
    LaunchedEffect(session.answerEventCounter) {
        if (session.stage == BattleStage.ACTIVE_ROUND && session.answerEventCounter > 0) {
            if (session.lastAnswerWasCorrect == false) {
                if (GameSoundEngine.isHapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                shakeOffset.snapTo(16f)
                shakeOffset.animateTo(-12f, tween(36))
                shakeOffset.animateTo(6f, tween(36))
                shakeOffset.animateTo(0f, tween(40))
            } else if (session.lastAnswerWasCorrect == true) {
                if (GameSoundEngine.isHapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
        }
    }

    val stageAccent = when (session.activeGameType.pastelVariant) {
        0 -> CoralHero
        1 -> MemoryViolet
        2 -> MintSuccess
        else -> TrophyGold
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .precisionArenaStageBackground(accentGlow = stageAccent)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
        ) {
            AnimatedContent(
                targetState = session.stage,
                transitionSpec = {
                    (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220))) togetherWith
                        fadeOut(tween(150))
                },
                label = "battle_stage_transition"
            ) { stage ->
                when (stage) {
                    BattleStage.VS_INTRO -> VsIntroStage(session, profile, viewModel)
                    BattleStage.ROULETTE_CHOICE -> RouletteChoiceStage(session, profile, viewModel)
                    BattleStage.ROUND_INTERVAL -> RoundIntervalStage(session, profile, viewModel)
                    BattleStage.HOW_TO -> HowToBriefingStage(
                        session = session,
                        profile = profile,
                        viewModel = viewModel,
                        onRequestLeaveMatch = {
                            viewModel.pauseRound()
                            showLeaveMatchDialog = true
                        }
                    )
                    BattleStage.ACTIVE_ROUND -> ActiveRoundStage(session, profile, viewModel)
                    BattleStage.BATTLE_RESULT -> BattleResultStage(session, profile, viewModel)
                    BattleStage.SOLO_RESULT -> SoloResultStage(session, profile, viewModel)
                    BattleStage.GRADE_EXAM_RESULT -> GradeExamResultStage(session, viewModel)
                    BattleStage.IDLE -> Unit
                }
            }
        }
    }

    if (showLeaveMatchDialog) {
        AlertDialog(
            onDismissRequest = {
                showLeaveMatchDialog = false
                if (session.stage == BattleStage.HOW_TO) viewModel.resumeRound()
            },
            containerColor = StudioSurfaceWhite,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Leave Match?", style = MaterialTheme.typography.headlineMedium, color = InkPrimary) },
            text = {
                Text(
                    text = if (session.mode == SessionMode.RANKED_BATTLE) {
                        "Leaving a Ranked 1v1 match now will forfeit this match and your Heart will not be returned."
                    } else {
                        "Are you sure you want to leave this match and return Home?"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLeaveMatchDialog = false
                        viewModel.exitSessionToHub()
                    }
                ) {
                    Text("Leave Match", color = CoralHero, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLeaveMatchDialog = false
                        if (session.stage == BattleStage.HOW_TO) viewModel.resumeRound()
                    }
                ) {
                    Text("Stay", color = InkPrimary)
                }
            }
        )
    }
}

@Composable
private fun VsIntroStage(
    session: ActiveSessionState,
    profile: PlayerProfileEntity,
    viewModel: MindRushViewModel
) {
    val playerGrade = AnimalGrade.fromIndex(profile.gradeIndex)
    val rival = session.rival
    val playerRadar = CognitiveRadarScores(
        profile.speedScore, profile.judgmentScore, profile.calculationScore,
        profile.accuracyScore, profile.observationScore, profile.memoryScore
    )

    var isMatched by remember(session.seed) { mutableStateOf(false) }
    LaunchedEffect(session.seed) {
        delay(820L)
        isMatched = true
        GameSoundEngine.playMatchFoundChime()
    }

    // Compute real Tactical Edge Callouts from 6-axis cognitive comparison
    val (playerEdgeAxis, rivalEdgeAxis) = remember(playerRadar, rival) {
        val r = rival?.radarScores ?: CognitiveRadarScores()
        val deltas = listOf(
            "Speed" to (playerRadar.speed - r.speed),
            "Judgment" to (playerRadar.judgment - r.judgment),
            "Calculation" to (playerRadar.calculation - r.calculation),
            "Accuracy" to (playerRadar.accuracy - r.accuracy),
            "Observation" to (playerRadar.observation - r.observation),
            "Memory" to (playerRadar.memory - r.memory)
        )
        val yourBest = deltas.maxByOrNull { it.second }?.first ?: "Speed"
        val aiBest = deltas.minByOrNull { it.second }?.first ?: "Memory"
        yourBest to aiBest
    }

    AnimatedContent(
        targetState = isMatched,
        transitionSpec = {
            (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f, animationSpec = tween(240))) togetherWith
                fadeOut(tween(150))
        },
        label = "vs_match_reveal"
    ) { matched ->
        if (!matched) {
            val inf = rememberInfiniteTransition(label = "radar_pulse")
            val pulse1 by inf.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Restart),
                label = "pulse1"
            )
            val pulse2 by inf.animateFloat(
                initialValue = 0.5f,
                targetValue = 1.5f,
                animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Restart),
                label = "pulse2"
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SkySoftTint)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = when (session.mode) {
                            SessionMode.DAILY_SEED_BATTLE -> "DAILY CHALLENGE • AI ARENA"
                            SessionMode.PRACTICE_BATTLE -> "PRACTICE MATCH • AI ARENA"
                            else -> "RANKED 1v1 • AI ARENA"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = SkyPrimaryDark
                    )
                }

                Box(
                    modifier = Modifier.size(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val maxR = size.minDimension * 0.48f
                        val p1 = pulse1 % 1f
                        val p2 = pulse2 % 1f
                        drawCircle(
                            color = SkyPrimary.copy(alpha = (1f - p1) * 0.45f),
                            radius = maxR * (0.35f + p1 * 0.65f),
                            center = c,
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = CoralHero.copy(alpha = (1f - p2) * 0.35f),
                            radius = maxR * (0.35f + p2 * 0.65f),
                            center = c,
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                    }
                    AnimalGradeCrest(grade = playerGrade, size = 76.dp)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "CALIBRATING AI RIVAL...",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = "Matching G${playerGrade.gradeIndex} tier & 6-axis skill profile",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(CoralSoftTint)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = when (session.mode) {
                                SessionMode.DAILY_SEED_BATTLE -> "DAILY CHALLENGE • AI RIVAL"
                                SessionMode.PRACTICE_BATTLE -> "PRACTICE MATCH • AI RIVAL"
                                else -> "RANKED 1v1 • AI ARENA"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = CoralHero
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("CHALLENGER READY", style = MaterialTheme.typography.headlineLarge, color = InkPrimary)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TactileSurfaceCard(
                        surfaceColor = SkySoftTint,
                        borderColor = SkyPrimary,
                        cornerRadius = 20.dp,
                        lipHeight = 3.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AnimalGradeCrest(grade = playerGrade, size = 56.dp)
                            Text(profile.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary, maxLines = 1)
                            Text("RP ${profile.rating}", fontFamily = TelemetryMonoFont, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SkyPrimaryDark)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CoralHero),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("VS", fontFamily = TelemetryMonoFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    }

                    TactileSurfaceCard(
                        surfaceColor = CoralSoftTint,
                        borderColor = CoralHero,
                        cornerRadius = 20.dp,
                        lipHeight = 3.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AnimalGradeCrest(grade = rival?.grade ?: AnimalGrade.GRADE0, size = 56.dp)
                            Text(rival?.name ?: "AI Rival", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary, maxLines = 1)
                            Text("AI • RP ${rival?.rating ?: 1000}", fontFamily = TelemetryMonoFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CoralHero)
                        }
                    }
                }

                // Tactical Edge Callout Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SkySoftTint)
                            .border(1.dp, SkyPrimary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Your Edge: $playerEdgeAxis",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SkyPrimaryDark,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CoralSoftTint)
                            .border(1.dp, CoralHero.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AI Edge: $rivalEdgeAxis",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CoralHeroDark,
                            maxLines = 1
                        )
                    }
                }

                TactileSurfaceCard(
                    surfaceColor = StudioSurfaceWhite,
                    cornerRadius = 22.dp,
                    lipHeight = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("SKILL COMPARISON", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
                        HexRadarChart(
                            playerScores = playerRadar,
                            rivalScores = rival?.radarScores,
                            modifier = Modifier.size(204.dp)
                        )
                    }
                }

                Tactile3DButton(
                    onClick = { viewModel.proceedToRouletteChoice() },
                    faceColor = SkyPrimary,
                    lipColor = SkyPrimaryDark,
                    cornerRadius = 18.dp,
                    depth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("vs_continue_button")
                ) {
                    Text("Pick Match Games", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun RouletteChoiceStage(
    session: ActiveSessionState,
    profile: PlayerProfileEntity,
    viewModel: MindRushViewModel
) {
    val firstGame = session.roundGames.firstOrNull() ?: MiniGameType.OPERATIONS

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "3-ROUND MATCH DRAW • ${session.rouletteSecondsLeft}s",
                fontFamily = TelemetryMonoFont,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CoralHero
            )
            Text("MATCH GAMES", style = MaterialTheme.typography.headlineLarge, color = InkPrimary)
            Text(
                text = "3 random games picked for this match",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )
        }

        SpinningRouletteWheel(
            selectedFirstGame = firstGame,
            roundGames = session.roundGames
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Tap a game to play it first (5 Coins • You have ${profile.coins})",
                style = MaterialTheme.typography.labelMedium,
                color = InkSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            session.roundGames.forEachIndexed { idx, game ->
                val isFirst = idx == 0
                TactileSurfaceCard(
                    surfaceColor = if (isFirst) SkySoftTint else StudioSurfaceWhite,
                    borderColor = if (isFirst) SkyPrimary else StudioBorderSoft,
                    cornerRadius = 16.dp,
                    lipHeight = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isFirst && !session.paidChoiceUsed) {
                            viewModel.overrideRouletteFirstGameWithCoins(game)
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                MiniGameArtworkCanvas(
                                    gameType = game,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                )
                                Box(
                                    modifier = Modifier
                                        .offset(x = 3.dp, y = 3.dp)
                                        .clip(CircleShape)
                                        .background(if (isFirst) SkyPrimary else InkPrimary)
                                        .padding(horizontal = 5.dp, vertical = 1.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "R${idx + 1}",
                                        fontFamily = TelemetryMonoFont,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Column {
                                Text(game.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary)
                                Text(game.primaryAxis.label, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                        }
                        if (!isFirst && !session.paidChoiceUsed) {
                            Text("SET R1 (-5)", fontFamily = TelemetryMonoFont, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TrophyGoldDark)
                        } else if (isFirst) {
                            Text("FIRST UP", fontFamily = TelemetryMonoFont, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SkyPrimaryDark)
                        }
                    }
                }
            }
        }

        Tactile3DButton(
            onClick = { viewModel.proceedToRoundInterval() },
            faceColor = SkyPrimary,
            lipColor = SkyPrimaryDark,
            cornerRadius = 18.dp,
            depth = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("roulette_lock_button")
        ) {
            Text("Start Round 1", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
    }
}

@Composable
private fun RoundIntervalStage(
    session: ActiveSessionState,
    profile: PlayerProfileEntity,
    viewModel: MindRushViewModel
) {
    val nextGame = session.activeGameType
    val roundNum = session.currentRoundIndex + 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("ROUND $roundNum OF ${session.roundGames.size}", style = MaterialTheme.typography.labelLarge, color = CoralHero)
            Text(nextGame.title, style = MaterialTheme.typography.displayMedium, color = InkPrimary)
            Text("${nextGame.primaryAxis.label} • ${nextGame.subtitle}", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
        }

        // Running Scoreboard
        TactileSurfaceCard(
            surfaceColor = StudioSurfaceWhite,
            cornerRadius = 22.dp,
            lipHeight = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(profile.name.take(10), style = MaterialTheme.typography.labelLarge, color = SkyPrimaryDark)
                    Text(
                        text = "${session.playerTotalScoreSoFar}",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                }
                Text("VS", fontFamily = TelemetryMonoFont, fontWeight = FontWeight.Bold, color = InkMuted)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(session.rival?.name?.take(10) ?: "Rival", style = MaterialTheme.typography.labelLarge, color = CoralHero)
                    Text(
                        text = "${session.rivalTotalScoreSoFar}",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                }
            }
        }

        // Artwork Preview + Quick Reaction Stamps
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MiniGameArtworkCanvas(
                gameType = nextGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .clip(RoundedCornerShape(22.dp))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Good luck!", "Fast!", "Ready!", "Nice!").forEach { stamp ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (session.playerStamp == stamp) CoralSoftTint else StudioSurfaceWhite)
                            .border(1.dp, if (session.playerStamp == stamp) CoralHero else StudioBorderSoft, RoundedCornerShape(12.dp))
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                viewModel.sendEmojiStamp(stamp)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stamp, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = InkPrimary, maxLines = 1)
                    }
                }
            }
            if (session.rivalStamp != null) {
                Text(
                    text = "${session.rival?.name ?: "Rival"}: \"${session.rivalStamp}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoralHero,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Tactile3DButton(
            onClick = { viewModel.startCurrentRoundHowTo() },
            faceColor = SkyPrimary,
            lipColor = SkyPrimaryDark,
            cornerRadius = 18.dp,
            depth = 4.dp,
            pulseIdle = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start_round_howto_button")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                Text("Start Round $roundNum", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
    }
}

@Composable
private fun HowToBriefingStage(
    session: ActiveSessionState,
    profile: PlayerProfileEntity,
    viewModel: MindRushViewModel,
    onRequestLeaveMatch: () -> Unit
) {
    val game = session.activeGameType
    val examTarget = if (session.mode == SessionMode.FORCE_GRADE_UP_EXAM) {
        AnimalGrade.fromIndex(profile.gradeIndex + 1).examTargetTotalScore
    } else null

    var demoStep by remember(session.seed, session.currentRoundIndex, game) { mutableIntStateOf(0) }
    var elapsedHowToMs by remember(session.seed, session.currentRoundIndex, game) { mutableIntStateOf(0) }
    val totalHowToMs = ScoringEngine.HOWTO_TIME_LIMIT_SEC * 1000

    LaunchedEffect(session.seed, session.currentRoundIndex, game, session.isPaused) {
        if (session.isPaused) return@LaunchedEffect
        var lastSample = System.nanoTime() / 1_000_000L
        while (elapsedHowToMs < totalHowToMs) {
            delay(33L)
            val now = System.nanoTime() / 1_000_000L
            val dt = (now - lastSample).coerceIn(0L, 120L).toInt()
            lastSample = now
            elapsedHowToMs = (elapsedHowToMs + dt).coerceAtMost(totalHowToMs)
        }
    }

    LaunchedEffect(session.seed, session.currentRoundIndex, game, session.isPaused) {
        if (session.isPaused) return@LaunchedEffect
        while (true) {
            delay(1100L)
            demoStep = (demoStep + 1) % 6
        }
    }

    val smoothBarFraction = (1f - (elapsedHowToMs.toFloat() / totalHowToMs.toFloat())).coerceIn(0.03f, 1f)

    // Brain Wars BattleGameLayer: Top HUD is already mounted while the 5.0s How-To overlay sits over the arena stage
    Column(modifier = Modifier.fillMaxSize()) {
        TugOfWarBattleHud(
            playerName = profile.name,
            playerScore = session.playerRoundScore,
            rivalName = session.rival?.name,
            rivalScore = session.rivalRoundScore,
            timeRemainingSec = ScoringEngine.TRAINING_TIME_LIMIT_SEC.toFloat(),
            totalDurationSec = ScoringEngine.TRAINING_TIME_LIMIT_SEC.toFloat(),
            comboCount = 0,
            speedBonusTotal = 0,
            examTargetScore = examTarget,
            onAbortRound = {
                if (session.mode == SessionMode.SOLO_TRAINING) {
                    viewModel.exitSessionToHub()
                } else {
                    onRequestLeaveMatch()
                }
            }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            TactileSurfaceCard(
                surfaceColor = StudioSurfaceWhite,
                cornerRadius = 28.dp,
                lipHeight = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header Badge + Game Title
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(CoralSoftTint)
                                .padding(horizontal = 14.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (session.roundGames.size > 1) {
                                    "ROUND ${session.currentRoundIndex + 1} OF ${session.roundGames.size} • HOW TO PLAY"
                                } else {
                                    "HOW TO PLAY"
                                },
                                fontFamily = TelemetryMonoFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoralHero
                            )
                        }
                        Text(game.title, style = MaterialTheme.typography.headlineLarge, color = InkPrimary)
                        Text(
                            text = "${game.primaryAxis.label} • ${game.subtitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }

                    // Visual Gesture Demonstration Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(StudioSurfaceSoft)
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        MiniGameHowToDemo(gameType = game, demoStep = demoStep)
                    }

                    // Clear 1-line Rule from Brain Wars spec
                    Text(
                        text = game.howToRule,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        textAlign = TextAlign.Center
                    )

                    // Smooth continuous 5.0s shrinking progress bar (zero raw countdown numbers)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(StudioSurfaceSoft)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(smoothBarFraction)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(CoralHero)
                        )
                    }

                    Tactile3DButton(
                        onClick = { viewModel.beginActiveGameplayRound() },
                        faceColor = SkyPrimary,
                        lipColor = SkyPrimaryDark,
                        cornerRadius = 18.dp,
                        depth = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("howto_skip_ready_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Text("Tap to Start", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveRoundStage(
    session: ActiveSessionState,
    profile: PlayerProfileEntity,
    viewModel: MindRushViewModel
) {
    val examTarget = if (session.mode == SessionMode.FORCE_GRADE_UP_EXAM) {
        AnimalGrade.fromIndex(profile.gradeIndex + 1).examTargetTotalScore
    } else null

    val isSoundMuted by viewModel.soundMutedState.collectAsStateWithLifecycle()
    val isHapticsEnabled by viewModel.hapticsEnabledState.collectAsStateWithLifecycle()
    val isFinalCountdownUrgent = session.roundTimeRemainingSec in 0.05f..5.0f &&
        !session.isPaused &&
        !session.isReadyGoOverlayVisible &&
        !session.isTimesUpOverlayVisible

    val urgentGlowAlpha = if (isFinalCountdownUrgent) {
        val inf = rememberInfiniteTransition(label = "urgent_edge_glow")
        val a by inf.animateFloat(
            initialValue = 0.14f,
            targetValue = 0.45f,
            animationSpec = infiniteRepeatable(tween(280, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "urgent_glow_alpha"
        )
        a
    } else 0f

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TugOfWarBattleHud(
                playerName = profile.name,
                playerScore = session.playerRoundScore,
                rivalName = session.rival?.name,
                rivalScore = session.rivalRoundScore,
                timeRemainingSec = session.roundTimeRemainingSec,
                totalDurationSec = ScoringEngine.TRAINING_TIME_LIMIT_SEC.toFloat(),
                comboCount = session.currentCombo,
                speedBonusTotal = session.speedBonusAccum,
                examTargetScore = examTarget,
                onAbortRound = { viewModel.pauseRound() }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .then(
                        if (urgentGlowAlpha > 0f) {
                            Modifier.border(
                                width = 3.5.dp,
                                color = CoralHero.copy(alpha = urgentGlowAlpha),
                                shape = RoundedCornerShape(18.dp)
                            )
                        } else Modifier
                    )
            ) {
                CompositionLocalProvider(
                    LocalRoundPaused provides (session.isPaused || session.isReadyGoOverlayVisible || session.isTimesUpOverlayVisible),
                    LocalRoundElapsedMs provides session.activeRoundElapsedMs
                ) {
                    MiniGameStageDispatcher(
                        gameType = session.activeGameType,
                        roundSeed = session.activeRoundSeed,
                        colorblindMode = profile.colorblindMode,
                        onAnswer = { isCorrect, reactionMs ->
                            viewModel.recordGameAction(isCorrect, reactionMs)
                        }
                    )
                }

                ScoreJuiceOverlay(
                    triggerKey = session.answerEventCounter,
                    popupText = session.lastPointPopupText,
                    wasCorrect = session.lastAnswerWasCorrect,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 4.dp)
                )
            }
        }

        // Beat 1: Animated READY / GO! Kinetic Burst Overlay
        if (session.isReadyGoOverlayVisible) {
            val burstScale = remember { Animatable(0.6f) }
            LaunchedEffect(session.readyGoLabel) {
                burstScale.snapTo(0.6f)
                burstScale.animateTo(
                    targetValue = 1.04f,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.52f)
                )
            }
            val isGo = session.readyGoLabel == "GO!"
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(InkPrimary.copy(alpha = 0.28f))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .scale(burstScale.value)
                        .clip(RoundedCornerShape(26.dp))
                        .background(if (isGo) MintSuccess else CoralHero)
                        .border(3.dp, Color.White, RoundedCornerShape(26.dp))
                        .padding(horizontal = 36.dp, vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = session.readyGoLabel,
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }

        // Beat 3: Dramatic TIME'S UP! Freeze Overlay before Result Reveal
        if (session.isTimesUpOverlayVisible) {
            val timesUpScale = remember { Animatable(0.7f) }
            LaunchedEffect(Unit) {
                timesUpScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.56f)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(InkPrimary.copy(alpha = 0.44f))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .scale(timesUpScale.value)
                        .clip(RoundedCornerShape(26.dp))
                        .background(StudioSurfaceWhite)
                        .border(3.dp, CoralHero, RoundedCornerShape(26.dp))
                        .padding(horizontal = 32.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "TIME'S UP!",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CoralHero
                    )
                    Text(
                        text = "Final Score: ${session.playerRoundScore}",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                }
            }
        }

        if (session.isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(InkPrimary.copy(alpha = 0.52f))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                TactileSurfaceCard(
                    surfaceColor = StudioSurfaceWhite,
                    cornerRadius = 26.dp,
                    lipHeight = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Game Paused",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(StudioSurfaceSoft)
                                .border(1.dp, StudioBorderSoft, RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = session.activeGameType.title.uppercase(),
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SkyPrimaryDark
                                )
                                Text(
                                    text = session.activeGameType.howToRule,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Text(
                            text = if (session.mode == SessionMode.RANKED_BATTLE) {
                                "Quitting a Ranked match will not return your Heart."
                            } else {
                                "Your round clock is safely paused."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            textAlign = TextAlign.Center
                        )

                        Tactile3DButton(
                            onClick = { viewModel.resumeRound() },
                            faceColor = SkyPrimary,
                            lipColor = SkyPrimaryDark,
                            cornerRadius = 16.dp,
                            depth = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("pause_resume_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                Text("Resume Game", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            }
                        }

                        Tactile3DButton(
                            onClick = { viewModel.toggleSoundMuted() },
                            faceColor = StudioSurfaceSoft,
                            lipColor = StudioShadowLip,
                            borderColor = StudioBorderSoft,
                            cornerRadius = 16.dp,
                            depth = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pause_sound_toggle")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSoundMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = InkPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isSoundMuted) "Sound Effects: OFF" else "Sound Effects: ON",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary
                                )
                            }
                        }

                        Tactile3DButton(
                            onClick = { viewModel.toggleHapticsEnabled() },
                            faceColor = StudioSurfaceSoft,
                            lipColor = StudioShadowLip,
                            borderColor = StudioBorderSoft,
                            cornerRadius = 16.dp,
                            depth = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pause_haptics_toggle")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Vibration,
                                    contentDescription = null,
                                    tint = if (isHapticsEnabled) MintSuccessDark else InkMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isHapticsEnabled) "Haptic Feedback: ON" else "Haptic Feedback: OFF",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary
                                )
                            }
                        }

                        Tactile3DButton(
                            onClick = { viewModel.exitSessionToHub() },
                            faceColor = CoralSoftTint,
                            lipColor = CoralHero.copy(alpha = 0.35f),
                            borderColor = CoralHero.copy(alpha = 0.45f),
                            cornerRadius = 16.dp,
                            depth = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pause_quit_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.ExitToApp, contentDescription = null, tint = CoralHeroDark, modifier = Modifier.size(18.dp))
                                Text("Quit to Home", style = MaterialTheme.typography.titleMedium, color = CoralHeroDark)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BattleResultStage(
    session: ActiveSessionState,
    profile: PlayerProfileEntity,
    viewModel: MindRushViewModel
) {
    val result = session.battleSettlement
    val isWin = result?.outcome == "WIN"
    val totalCorrect = session.completedRounds.sumOf { it.correctCount }
    val totalWrong = session.completedRounds.sumOf { it.wrongCount }
    val overallAccuracy = if (totalCorrect + totalWrong == 0) 0 else ((totalCorrect * 100f) / (totalCorrect + totalWrong)).roundToInt()
    val reactionLabel = result?.avgReactionTimeMs?.takeIf { it > 0L }?.let { "${it}ms" } ?: "—"

    Box(modifier = Modifier.fillMaxSize()) {
        RotatingSunburstRays(rayColor = if (isWin) TrophyGold else CoralHero)
        if (isWin) CelebrationConfettiOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = when (result?.outcome) {
                    "WIN" -> "YOU WIN!"
                    "DRAW" -> "IT'S A TIE!"
                    else -> "MATCH OVER"
                },
                style = MaterialTheme.typography.displayLarge,
                color = if (isWin) MintSuccessDark else CoralHero
            )

            PerformanceGaugeMeter(
                performanceFraction = ((result?.playerTotalScore ?: 0) / 520f).coerceIn(0.06f, 0.96f),
                minLabel = "0",
                maxLabel = "520+",
                calloutHeadline = if (isWin) "You beat ${session.rival?.name ?: "Rival"}!" else "Good effort! Try again!",
                calloutSubtitle = "Score: ${result?.playerTotalScore ?: 0} vs ${result?.rivalTotalScore ?: 0}  •  Speed $reactionLabel"
            )

            // Reward Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResultRewardPill("RATING", "${if ((result?.ratingDelta ?: 0) >= 0) "+" else ""}${result?.ratingDelta ?: 0}", SkyPrimaryDark, SkySoftTint, Modifier.weight(1f))
                ResultRewardPill("EXP", "+${result?.expEarned ?: 0}", MemoryVioletDark, MemoryVioletTint, Modifier.weight(1f))
                ResultRewardPill("COINS", "+${result?.coinsEarned ?: 0}", TrophyGoldDark, TrophyGoldTint, Modifier.weight(1f))
            }

            if (result?.promotedGrade == true) {
                TactileSurfaceCard(
                    surfaceColor = TrophyGoldTint,
                    borderColor = TrophyGold,
                    cornerRadius = 18.dp,
                    lipHeight = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnimalGradeCrest(grade = result.newGrade, size = 48.dp)
                        Column {
                            Text("GRADE PROMOTED!", style = MaterialTheme.typography.labelLarge, color = TrophyGoldDark)
                            Text("Unlocked G${result.newGrade.gradeIndex} • ${result.newGrade.animalName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary)
                        }
                    }
                }
            }

            // Round-by-round breakdown
            TactileSurfaceCard(
                surfaceColor = StudioSurfaceWhite,
                cornerRadius = 20.dp,
                lipHeight = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("ROUND RESULTS", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
                    session.completedRounds.forEach { r ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("R${r.roundNumber}: ${r.gameType.title}", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                Text("${r.accuracyPercent}% Acc • Max ${r.maxCombo}x • ${r.avgReactionTimeMs}ms", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                            Text(
                                text = "${r.playerScore} vs ${r.rivalScore}",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (r.playerScore >= r.rivalScore) MintSuccessDark else CoralHero
                            )
                        }
                    }
                }
            }

            ScoreTrendLineChart(
                points = session.completedRounds.map { it.playerScore },
                highlightScore = session.completedRounds.maxOfOrNull { it.playerScore } ?: 0
            )

            PersonalMasteryComparisonCard(
                accuracyPercent = overallAccuracy,
                avgReactionMs = result?.avgReactionTimeMs ?: 0L,
                summaryCaption = "Max Combo: ${result?.maxCombo ?: 0}x  •  ${session.completedRounds.size} Rounds Completed"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Tactile3DButton(
                    onClick = { viewModel.startBattleSession(session.mode) },
                    faceColor = StudioSurfaceWhite,
                    lipColor = StudioShadowLip,
                    borderColor = StudioBorderSoft,
                    cornerRadius = 18.dp,
                    depth = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (session.mode == SessionMode.RANKED_BATTLE) "Rematch (1 ♥)" else "Rematch",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                    }
                }
                Tactile3DButton(
                    onClick = { viewModel.exitSessionToHub() },
                    faceColor = SkyPrimary,
                    lipColor = SkyPrimaryDark,
                    cornerRadius = 18.dp,
                    depth = 4.dp,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(54.dp)
                        .testTag("result_continue_button")
                ) {
                    Text("Continue", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun SoloResultStage(
    session: ActiveSessionState,
    profile: PlayerProfileEntity,
    viewModel: MindRushViewModel
) {
    val result = session.soloSettlement
    val round = session.completedRounds.firstOrNull()
    val game = result?.gameType ?: session.activeGameType
    val score = result?.score ?: 0
    val soloHistory by viewModel.soloHistoryState.collectAsStateWithLifecycle()
    val recentScores = remember(soloHistory, game.originalId, score) {
        val recorded = soloHistory
            .filter { it.gameId == game.originalId }
            .take(6)
            .reversed()
            .map { it.score }
        if (recorded.isNotEmpty()) recorded else listOf(score)
    }
    val reactionLabel = round?.avgReactionTimeMs?.takeIf { it > 0L }?.let { "${it}ms" } ?: "—"
    var likedChoice by remember(game.originalId) {
        mutableIntStateOf(viewModel.getGameFeedback(game.originalId))
    } // 1=up, -1=down

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MiniGameArtworkCanvas(
                gameType = game,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(game.title, style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                Text("${game.primaryAxis.label} • Solo Sprint", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
            if (result?.isNewRecord == true) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(TrophyGoldTint)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("NEW BEST!", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TrophyGoldDark)
                }
            }
        }

        PerformanceGaugeMeter(
            performanceFraction = (score / 260f).coerceIn(0.05f, 0.96f),
            minLabel = "0",
            maxLabel = "260+",
            calloutHeadline = when (result?.starRank ?: 1) {
                5 -> "Amazing score!"
                4 -> "Super sharp and fast!"
                3 -> "Nice steady pace!"
                else -> "Good warm-up!"
            },
            calloutSubtitle = "Score: $score  •  ${round?.accuracyPercent ?: 0}% Correct  •  Speed $reactionLabel"
        )

        // Star Rank Row
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val stars = result?.starRank ?: 1
            for (i in 1..5) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = if (i <= stars) TrophyGold else StudioBorderSoft,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ResultRewardPill("EXP", "+${result?.expEarned ?: 0}", MemoryVioletDark, MemoryVioletTint, Modifier.weight(1f))
            ResultRewardPill("COINS", "+${result?.coinsEarned ?: 0}", TrophyGoldDark, TrophyGoldTint, Modifier.weight(1f))
            ResultRewardPill("MAX COMBO", "${round?.maxCombo ?: 0}x", MintSuccessDark, MintSoftTint, Modifier.weight(1f))
        }

        ScoreTrendLineChart(
            points = recentScores,
            highlightScore = recentScores.maxOrNull() ?: score
        )

        PersonalMasteryComparisonCard(
            accuracyPercent = round?.accuracyPercent ?: 0,
            avgReactionMs = round?.avgReactionTimeMs ?: 0L,
            summaryCaption = if (result?.isNewRecord == true) {
                "New personal best! Previous best: ${result.previousBest}"
            } else {
                "Personal best for ${game.title}: ${maxOf(result?.previousBest ?: 0, score)}"
            }
        )

        // Persisted Feedback Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(StudioSurfaceWhite)
                .border(1.dp, StudioBorderSoft, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Did you like this game?", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                if (likedChoice != 0) {
                    Text(
                        text = if (likedChoice == 1) "Saved as Liked!" else "Feedback noted!",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (likedChoice == 1) SkyPrimaryDark else InkSecondary
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (likedChoice == -1) CoralSoftTint else StudioSurfaceSoft)
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            val next = if (likedChoice == -1) 0 else -1
                            likedChoice = next
                            viewModel.setGameFeedback(game.originalId, next)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.ThumbDown, contentDescription = "Dislike", tint = if (likedChoice == -1) CoralHero else InkMuted, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (likedChoice == 1) SkySoftTint else StudioSurfaceSoft)
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            val next = if (likedChoice == 1) 0 else 1
                            likedChoice = next
                            viewModel.setGameFeedback(game.originalId, next)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.ThumbUp, contentDescription = "Like", tint = if (likedChoice == 1) SkyPrimary else InkMuted, modifier = Modifier.size(20.dp))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Tactile3DButton(
                onClick = { viewModel.startSoloTraining(game, skipHowTo = true) },
                faceColor = StudioSurfaceWhite,
                lipColor = StudioShadowLip,
                borderColor = StudioBorderSoft,
                cornerRadius = 18.dp,
                depth = 3.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
            ) {
                Text("Play Again", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            }
            Tactile3DButton(
                onClick = { viewModel.exitSessionToHub() },
                faceColor = SkyPrimary,
                lipColor = SkyPrimaryDark,
                cornerRadius = 18.dp,
                depth = 4.dp,
                modifier = Modifier
                    .weight(1.2f)
                    .height(54.dp)
                    .testTag("solo_result_continue_button")
            ) {
                Text("Continue", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
    }
}

@Composable
private fun GradeExamResultStage(
    session: ActiveSessionState,
    viewModel: MindRushViewModel
) {
    val exam = session.examSettlement
    val passed = exam?.passed == true

    Box(modifier = Modifier.fillMaxSize()) {
        if (passed) CelebrationConfettiOverlay()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val badgeGrade = if (passed && exam != null) exam.targetGrade else exam?.oldGrade ?: AnimalGrade.GRADE0
                AnimalGradeCrest(grade = badgeGrade, size = 96.dp)
                Text(
                    text = if (passed) "RANK UP!" else "ALMOST THERE!",
                    style = MaterialTheme.typography.displayMedium,
                    color = if (passed) MintSuccessDark else CoralHero
                )
                Text(
                    text = if (passed && exam != null) {
                        "You reached G${exam.targetGrade.gradeIndex} • ${exam.targetGrade.animalName} (+35 Coins & +35 RP)"
                    } else {
                        "You scored ${exam?.totalScore ?: 0} / ${exam?.requiredScore ?: 300} needed for G${exam?.targetGrade?.gradeIndex ?: 1}"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Tactile3DButton(
                onClick = { viewModel.exitSessionToHub() },
                faceColor = SkyPrimary,
                lipColor = SkyPrimaryDark,
                cornerRadius = 18.dp,
                depth = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Back to Home", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
    }
}

@Composable
private fun ResultRewardPill(
    label: String,
    value: String,
    accent: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(tint)
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = accent)
        Text(
            text = value,
            fontFamily = TelemetryMonoFont,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = InkPrimary
        )
    }
}
