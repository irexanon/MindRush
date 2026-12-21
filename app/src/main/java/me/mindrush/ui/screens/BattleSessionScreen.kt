package me.mindrush.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.model.AnimalGrade
import me.mindrush.model.DailyQuest
import me.mindrush.model.MiniGameType
import me.mindrush.model.ScoringEngine
import me.mindrush.ui.ads.AdMobManager
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.AnimalGradeCrest
import me.mindrush.ui.components.CelebrationConfettiOverlay
import me.mindrush.ui.components.MiniGameArtworkCanvas
import me.mindrush.ui.components.PerformanceGaugeMeter
import me.mindrush.ui.components.PersonalMasteryComparisonCard
import me.mindrush.ui.components.PlayerAvatarBadge
import me.mindrush.ui.components.RotatingSunburstRays
import me.mindrush.ui.components.ScoreJuiceOverlay
import me.mindrush.ui.components.ScoreTrendLineChart
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.components.TactileSurfaceCard
import me.mindrush.ui.components.TugOfWarBattleHud
import me.mindrush.ui.components.precisionArenaStageBackground
import me.mindrush.ui.screens.games.LocalRoundElapsedMs
import me.mindrush.ui.screens.games.LocalRoundPaused
import me.mindrush.ui.screens.games.MiniGameHowToDemo
import me.mindrush.ui.screens.games.MiniGameStageDispatcher
import me.mindrush.ui.theme.BodyFont
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.CoralTextDark
import me.mindrush.ui.theme.DisplayFont
import me.mindrush.ui.theme.GoldText
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.InverseSurfaceBg
import me.mindrush.ui.theme.InverseSurfaceContent
import me.mindrush.ui.theme.LimeSoftPill
import me.mindrush.ui.theme.LimeTextDark
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.MemoryVioletDark
import me.mindrush.ui.theme.MemoryVioletTint
import me.mindrush.ui.theme.MintSoftTint
import me.mindrush.ui.theme.MintSuccess
import me.mindrush.ui.theme.MintSuccessDark
import me.mindrush.ui.theme.MintText
import me.mindrush.ui.theme.ModalScrim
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
            BattleStage.LIVE_MATCHMAKING, BattleStage.MATCH_BRIEFING -> {
                viewModel.exitSessionToHub()
            }
            BattleStage.ROUND_INTERVAL, BattleStage.HOW_TO -> {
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

    // Distinct haptic feedback + quick micro-shake on wrong answers
    LaunchedEffect(session.answerEventCounter) {
        if (session.stage == BattleStage.ACTIVE_ROUND && session.answerEventCounter > 0) {
            if (session.lastAnswerWasCorrect == false) {
                if (GameSoundEngine.isHapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                shakeOffset.snapTo(0f)
                shakeOffset.animateTo(-12f, tween(45))
                shakeOffset.animateTo(10f, tween(50))
                shakeOffset.animateTo(-7f, tween(45))
                shakeOffset.animateTo(4f, tween(45))
                shakeOffset.animateTo(0f, tween(55))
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
                .widthIn(max = 760.dp)
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
        ) {
            AnimatedContent(
                targetState = session.stage,
                transitionSpec = {
                    (fadeIn(tween(200)) + scaleIn(initialScale = 0.96f, animationSpec = tween(200))) togetherWith
                        fadeOut(tween(140))
                },
                label = "battle_stage_transition"
            ) { stage ->
                when (stage) {
                    BattleStage.LIVE_MATCHMAKING -> LiveMatchmakingStage(session, profile, viewModel)
                    BattleStage.MATCH_BRIEFING -> MatchBriefingStage(session, profile, viewModel)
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
                    text = "Go back to Arena? Points from this round won't be saved.",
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

/**
 * 8-Second Live Multiplayer Matchmaking Radar Screen:
 * Searches Firestore `/live_matches` for a live human challenger for 8 seconds,
 * locking in the online rival in real time or smoothly transitioning to an adaptive bot rival.
 */
@Composable
private fun LiveMatchmakingStage(
    session: ActiveSessionState,
    profile: PlayerProfileEntity,
    viewModel: MindRushViewModel
) {
    val playerGrade = AnimalGrade.fromIndex(profile.gradeIndex)
    val customAvatarPath by viewModel.customAvatarPathState.collectAsStateWithLifecycle()
    val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(StudioSurfaceWhite)
                    .border(1.dp, StudioBorderSoft, CircleShape)
                    .clickable {
                        GameSoundEngine.playButtonClick()
                        viewModel.exitSessionToHub()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Cancel Matchmaking",
                    tint = InkPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MemoryVioletTint)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "LIVE MATCH",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = VioletText
                )
            }

            Spacer(modifier = Modifier.size(48.dp))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(152.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(CoralHero.copy(alpha = 0.14f))
                        .border(2.dp, CoralHero.copy(alpha = 0.35f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(StudioSurfaceWhite)
                        .border(3.dp, CoralHero, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "00:0${session.matchmakingSecondsLeft.coerceIn(0, 9)}",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CoralHero
                        )
                        Text(
                            text = "FINDING",
                            fontFamily = BodyFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkMuted,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Text(
                text = if (session.isLiveRealOpponent) "Opponent Found!" else "Finding Opponent...",
                fontFamily = DisplayFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = session.matchmakingStatusText,
                fontFamily = BodyFont,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkSecondary,
                textAlign = TextAlign.Center
            )

            // Matchup Cards: You vs Scanning Opponent
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TactileSurfaceCard(
                    surfaceColor = StudioSurfaceWhite,
                    borderColor = StudioBorderSoft,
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
                        PlayerAvatarBadge(
                            photoPath = customAvatarPath,
                            grade = playerGrade,
                            avatarColorIndex = profile.avatarColorIndex,
                            size = 54.dp,
                            borderColor = StudioSurfaceWhite,
                            borderWidth = 2.dp
                        )
                        Text(
                            text = profile.name,
                            fontFamily = DisplayFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${profile.rating} RP · G${playerGrade.gradeIndex}",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkSecondary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CoralHero),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VS",
                        fontFamily = TelemetryMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }

                TactileSurfaceCard(
                    surfaceColor = if (session.rival != null) MintSoftTint else CoralSoftTint,
                    borderColor = if (session.rival != null) MintSuccess else CoralHero.copy(alpha = 0.45f),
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
                        if (session.rival != null) {
                            AnimalGradeCrest(grade = session.rival.grade, size = 54.dp)
                            Text(
                                text = session.rival.name,
                                fontFamily = DisplayFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "CHALLENGER",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MintText
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .scale(pulseScale)
                                    .clip(CircleShape)
                                    .background(StudioSurfaceWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "?",
                                    fontFamily = DisplayFont,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CoralHero
                                )
                            }
                            Text(
                                text = "Searching...",
                                fontFamily = DisplayFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Matching skill...",
                                fontFamily = BodyFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CoralTextDark,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!session.isLiveRealOpponent && session.matchmakingSecondsLeft <= 5) {
                Tactile3DButton(
                    onClick = { viewModel.startLiveFallbackImmediately() },
                    faceColor = CoralHero,
                    lipColor = CoralHeroDark,
                    cornerRadius = 22.dp,
                    depth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_rival_now_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Play Rival Now",
                            fontFamily = DisplayFont,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Tactile3DButton(
                onClick = { viewModel.exitSessionToHub() },
                faceColor = StudioSurfaceSoft,
                lipColor = StudioBorderSoft,
                cornerRadius = 22.dp,
                depth = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("cancel_live_matchmaking_button")
            ) {
                Text(
                    text = "Cancel Search",
                    fontFamily = DisplayFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            }
        }
    }
}

/**
 * Single snappy pre-match briefing screen replacing the old 2-screen fake matchmaking + paid roulette flow.
 * Shows your opponent, the 3 drawn mini-games (tap any game to freely move it to Round 1),
 * and one unified Coral 3D "Start Round 1" button.
 */
@Composable
private fun MatchBriefingStage(
    session: ActiveSessionState,
    profile: PlayerProfileEntity,
    viewModel: MindRushViewModel
) {
    val playerGrade = AnimalGrade.fromIndex(profile.gradeIndex)
    val customAvatarPath by viewModel.customAvatarPathState.collectAsStateWithLifecycle()
    val rival = session.rival
    val modeLabel = when (session.mode) {
        SessionMode.LIVE_MATCH -> "LIVE 1v1 ARENA"
        SessionMode.DAILY_WORKOUT -> "DAILY WORKOUT"
        SessionMode.CUSTOM_MIX -> session.focusAxis?.let { "CUSTOM · ${it.symbol} ${it.label.uppercase()}" } ?: "CUSTOM MIX"
        else -> "QUICK MATCH"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header Row with instant Back button + Mode badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(StudioSurfaceWhite)
                    .border(1.dp, StudioBorderSoft, CircleShape)
                    .clickable {
                        GameSoundEngine.playButtonClick()
                        viewModel.exitSessionToHub()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = InkPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(CoralSoftTint)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = modeLabel,
                    fontFamily = TelemetryMonoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoralHero
                )
            }

            Spacer(modifier = Modifier.size(48.dp))
        }

        // Compact You vs Challenger matchup strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TactileSurfaceCard(
                surfaceColor = StudioSurfaceWhite,
                borderColor = StudioBorderSoft,
                cornerRadius = 20.dp,
                lipHeight = 3.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    PlayerAvatarBadge(
                        photoPath = customAvatarPath,
                        grade = playerGrade,
                        avatarColorIndex = profile.avatarColorIndex,
                        size = 54.dp,
                        borderColor = StudioSurfaceWhite,
                        borderWidth = 2.dp
                    )
                    Text(
                        text = profile.name,
                        fontFamily = DisplayFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "G${playerGrade.gradeIndex} · ${playerGrade.animalName}",
                        fontFamily = BodyFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(CoralHero),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "VS",
                    fontFamily = TelemetryMonoFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.White
                )
            }

            TactileSurfaceCard(
                surfaceColor = CoralSoftTint,
                borderColor = CoralHero.copy(alpha = 0.45f),
                cornerRadius = 20.dp,
                lipHeight = 3.dp,
                modifier = Modifier.weight(1f)
            ) {
                val rivalGrade = rival?.grade ?: AnimalGrade.GRADE0
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    AnimalGradeCrest(grade = rivalGrade, size = 54.dp)
                    Text(
                        text = rival?.name ?: "Challenger",
                        fontFamily = DisplayFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "G${rivalGrade.gradeIndex} · ${session.pace.label}",
                        fontFamily = BodyFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CoralTextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 3-Round Game Lineup (free tap to move any game to Round 1)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "3-ROUND LINEUP",
                    fontFamily = BodyFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkMuted,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "Tap any game to go first",
                    fontFamily = BodyFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = InkSecondary
                )
            }

            session.roundGames.forEachIndexed { idx, game ->
                val isFirst = idx == 0
                TactileSurfaceCard(
                    surfaceColor = if (isFirst) CoralSoftTint else StudioSurfaceWhite,
                    borderColor = if (isFirst) CoralHero else StudioBorderSoft,
                    cornerRadius = 18.dp,
                    lipHeight = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isFirst) {
                            viewModel.setRoundOneGame(game)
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
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Box(
                                    modifier = Modifier
                                        .offset(x = 3.dp, y = 3.dp)
                                        .clip(CircleShape)
                                        .background(if (isFirst) CoralHero else InverseSurfaceBg)
                                        .padding(horizontal = 5.dp, vertical = 1.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "R${idx + 1}",
                                        fontFamily = TelemetryMonoFont,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isFirst) Color.White else InverseSurfaceContent
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = game.title,
                                    fontFamily = DisplayFont,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${game.primaryAxis.symbol} ${game.primaryAxis.label} · 20s",
                                    fontFamily = BodyFont,
                                    fontSize = 11.5.sp,
                                    color = InkSecondary
                                )
                            }
                        }

                        Text(
                            text = if (isFirst) "FIRST UP" else "SET R1",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFirst) CoralHero else InkMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Tactile3DButton(
            onClick = { viewModel.startCurrentRound() },
            faceColor = CoralHero,
            lipColor = CoralHeroDark,
            cornerRadius = 22.dp,
            depth = 4.dp,
            pulseIdle = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .testTag("start_round_1_button")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                Text("Start Round 1", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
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
    val autoStartProgress by viewModel.roundIntervalProgressState.collectAsStateWithLifecycle()

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val artworkHeight = (maxHeight * 0.25f).coerceIn(124.dp, 210.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "UP NEXT • ROUND $roundNum OF ${session.roundGames.size}",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoralHero
                )
                Text(nextGame.title, style = MaterialTheme.typography.displayMedium, color = InkPrimary, textAlign = TextAlign.Center)
                Text("${nextGame.primaryAxis.symbol} ${nextGame.primaryAxis.label} · ${nextGame.subtitle}", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = VioletText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${session.playerTotalScoreSoFar}",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }
                    Text("VS", fontFamily = TelemetryMonoFont, fontWeight = FontWeight.Bold, color = InkMuted)
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = session.rival?.name ?: "Challenger",
                            style = MaterialTheme.typography.labelLarge,
                            color = CoralHero,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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

            MiniGameArtworkCanvas(
                gameType = nextGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(artworkHeight)
                    .clip(RoundedCornerShape(22.dp))
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(StudioSurfaceSoft)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(autoStartProgress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(CoralHero)
                    )
                }
                Text(
                    text = "Starting Round $roundNum automatically...",
                    fontFamily = BodyFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkSecondary
                )

                Tactile3DButton(
                    onClick = { viewModel.startCurrentRound() },
                    faceColor = CoralHero,
                    lipColor = CoralHeroDark,
                    cornerRadius = 20.dp,
                    depth = 4.dp,
                    pulseIdle = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("start_round_howto_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        Text("Start Now", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    }
                }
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
    val smoothBarFraction by viewModel.howToProgressFractionState.collectAsStateWithLifecycle()

    LaunchedEffect(session.seed, session.currentRoundIndex, game, session.isPaused) {
        if (session.isPaused) return@LaunchedEffect
        while (true) {
            delay(1200L)
            demoStep = (demoStep + 1) % 6
        }
    }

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
            roundBadge = if (session.roundGames.size > 1) "Round ${session.currentRoundIndex + 1} of ${session.roundGames.size}" else "Solo Sprint",
            axisBadge = "${game.primaryAxis.symbol} ${game.primaryAxis.label}",
            onAbortRound = {
                if (session.mode == SessionMode.SOLO_TRAINING) {
                    viewModel.exitSessionToHub()
                } else {
                    onRequestLeaveMatch()
                }
            }
        )

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val isCompactStage = maxHeight < 420.dp
            val demoHeight = (maxHeight * 0.30f).coerceIn(108.dp, 200.dp)
            TactileSurfaceCard(
                surfaceColor = StudioSurfaceWhite,
                cornerRadius = 28.dp,
                lipHeight = 4.dp,
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(if (isCompactStage) 16.dp else 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isCompactStage) 10.dp else 16.dp)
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
                            text = "${game.primaryAxis.symbol} ${game.primaryAxis.label} • ${game.subtitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }

                    // Visual Gesture Demonstration Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(demoHeight)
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
                        faceColor = CoralHero,
                        lipColor = CoralHeroDark,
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
    val isMusicEnabled by viewModel.musicEnabledState.collectAsStateWithLifecycle()
    val isHapticsEnabled by viewModel.hapticsEnabledState.collectAsStateWithLifecycle()
    val liveTimeRemainingSec by viewModel.roundTimeRemainingSecState.collectAsStateWithLifecycle()
    val liveElapsedMs by viewModel.activeRoundElapsedMsState.collectAsStateWithLifecycle()
    val isFinalCountdownUrgent = liveTimeRemainingSec in 0.05f..3.0f &&
        !session.isPaused &&
        !session.isReadyGoOverlayVisible &&
        !session.isTimesUpOverlayVisible
    val isComboOnFire = session.currentCombo >= 5 &&
        !session.isPaused &&
        !session.isReadyGoOverlayVisible &&
        !session.isTimesUpOverlayVisible

    val urgentPulseTransition = rememberInfiniteTransition(label = "urgent_border_glow")
    val pulsingAlpha by urgentPulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(260, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "urgent_border_alpha"
    )
    val stageGlowColor = when {
        isFinalCountdownUrgent -> CoralHero.copy(alpha = pulsingAlpha)
        isComboOnFire -> (if (session.currentCombo >= 8) CoralHero else TrophyGold).copy(alpha = pulsingAlpha * 0.78f)
        else -> null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TugOfWarBattleHud(
                playerName = profile.name,
                playerScore = session.playerRoundScore,
                rivalName = session.rival?.name,
                rivalScore = session.rivalRoundScore,
                timeRemainingSec = liveTimeRemainingSec,
                totalDurationSec = ScoringEngine.TRAINING_TIME_LIMIT_SEC.toFloat(),
                comboCount = session.currentCombo,
                speedBonusTotal = session.speedBonusAccum,
                examTargetScore = examTarget,
                roundBadge = if (session.roundGames.size > 1) "Round ${session.currentRoundIndex + 1} of ${session.roundGames.size}" else "Solo Sprint",
                axisBadge = "${session.activeGameType.primaryAxis.symbol} ${session.activeGameType.primaryAxis.label}",
                onAbortRound = { viewModel.pauseRound() }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .then(
                        if (stageGlowColor != null) {
                            Modifier.border(
                                width = if (isFinalCountdownUrgent) 3.5.dp else 3.dp,
                                color = stageGlowColor,
                                shape = RoundedCornerShape(18.dp)
                            )
                        } else Modifier
                    )
            ) {
                CompositionLocalProvider(
                    LocalRoundPaused provides (session.isPaused || session.isReadyGoOverlayVisible || session.isTimesUpOverlayVisible),
                    LocalRoundElapsedMs provides liveElapsedMs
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
                    .background(ModalScrim.copy(alpha = 0.28f))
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
                    .background(ModalScrim.copy(alpha = 0.44f))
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
                    .background(ModalScrim.copy(alpha = 0.52f))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                TactileSurfaceCard(
                    surfaceColor = StudioSurfaceWhite,
                    cornerRadius = 26.dp,
                    lipHeight = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Game Paused",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(StudioSurfaceSoft)
                                .border(1.dp, StudioBorderSoft, RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MiniGameArtworkCanvas(
                                        gameType = session.activeGameType,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                    )
                                    Text(
                                        text = "${session.activeGameType.title.uppercase()} • HOW TO PLAY",
                                        fontFamily = TelemetryMonoFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SkyText
                                    )
                                }
                                Text(
                                    text = session.activeGameType.howToRule,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Tip: ${session.activeGameType.tipText}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Text(
                            text = "Your round clock is safely paused.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            textAlign = TextAlign.Center
                        )

                        Tactile3DButton(
                            onClick = { viewModel.resumeRound() },
                            faceColor = CoralHero,
                            lipColor = CoralHeroDark,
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

                        if (!session.isLiveRealOpponent) {
                            Tactile3DButton(
                                onClick = { viewModel.restartCurrentRound() },
                                faceColor = StudioSurfaceWhite,
                                lipColor = StudioShadowLip,
                                borderColor = StudioBorderSoft,
                                cornerRadius = 16.dp,
                                depth = 3.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("pause_restart_round_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = CoralHero, modifier = Modifier.size(19.dp))
                                    Text("Restart Round", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                }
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
                            onClick = { viewModel.toggleMusicEnabled() },
                            faceColor = StudioSurfaceSoft,
                            lipColor = StudioShadowLip,
                            borderColor = StudioBorderSoft,
                            cornerRadius = 16.dp,
                            depth = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pause_music_toggle")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isMusicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                                    contentDescription = null,
                                    tint = if (isMusicEnabled) VioletText else InkMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isMusicEnabled) "Background Music: ON" else "Background Music: OFF",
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
                                    tint = if (isHapticsEnabled) MintText else InkMuted,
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
                                Icon(Icons.Filled.ExitToApp, contentDescription = null, tint = CoralTextDark, modifier = Modifier.size(18.dp))
                                Text("Quit to Home", style = MaterialTheme.typography.titleMedium, color = CoralTextDark)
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
    val context = LocalContext.current
    val customAvatarPath by viewModel.customAvatarPathState.collectAsStateWithLifecycle()
    val playerGrade = AnimalGrade.fromIndex(profile.gradeIndex)
    val result = session.battleSettlement
    val isWin = result?.outcome == "WIN"
    val isDraw = result?.outcome == "DRAW"
    val totalCorrect = session.completedRounds.sumOf { it.correctCount }
    val totalWrong = session.completedRounds.sumOf { it.wrongCount }
    val overallAccuracy = if (totalCorrect + totalWrong == 0) 0 else ((totalCorrect * 100f) / (totalCorrect + totalWrong)).roundToInt()
    val reactionLabel = result?.avgReactionTimeMs?.takeIf { it > 0L }?.let { "${it}ms" } ?: "—"
    val playerScoreTotal = result?.playerTotalScore ?: session.playerTotalScoreSoFar
    val rivalScoreTotal = result?.rivalTotalScore ?: session.rivalTotalScoreSoFar

    Box(modifier = Modifier.fillMaxSize()) {
        RotatingSunburstRays(rayColor = if (isWin) TrophyGold else CoralHero)
        if (isWin || result?.promotedGrade == true) CelebrationConfettiOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Stitch Result Trophy / Medal Hero
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(if (isWin) TrophyGoldTint else if (isDraw) MemoryVioletTint else CoralSoftTint)
                    .border(
                        width = 2.dp,
                        color = if (isWin) TrophyGold else if (isDraw) MemoryViolet else CoralHero,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = if (isWin) "Victory Trophy" else "Match Medal",
                    tint = if (isWin) GoldText else if (isDraw) VioletText else CoralHero,
                    modifier = Modifier.size(34.dp)
                )
            }

            Text(
                text = when (result?.outcome) {
                    "WIN" -> "VICTORY!"
                    "DRAW" -> "TIE MATCH!"
                    else -> "GOOD TRY!"
                },
                style = MaterialTheme.typography.displayLarge,
                color = if (isWin) MintText else CoralHero
            )

            // Streak / Rank-Up pill
            if (isWin && profile.winStreak >= 2) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(LimeSoftPill)
                        .border(1.dp, MintSuccess.copy(alpha = 0.4f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "🔥 ${profile.winStreak} Win Streak!",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = LimeTextDark
                    )
                }
            }

            // Crisp 2-Column VS Score Comparison Card with Player DP & Rival Crest
            TactileSurfaceCard(
                surfaceColor = StudioSurfaceWhite,
                borderColor = if (isWin) MintSuccess.copy(alpha = 0.45f) else StudioBorderSoft,
                cornerRadius = 22.dp,
                lipHeight = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (playerScoreTotal >= rivalScoreTotal) MintSoftTint else StudioSurfaceSoft)
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PlayerAvatarBadge(
                            photoPath = customAvatarPath,
                            grade = playerGrade,
                            avatarColorIndex = profile.avatarColorIndex,
                            size = 40.dp,
                            borderColor = StudioSurfaceWhite,
                            borderWidth = 2.dp
                        )
                        Text(
                            text = profile.name,
                            fontFamily = DisplayFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$playerScoreTotal",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (playerScoreTotal >= rivalScoreTotal) MintText else InkPrimary
                        )
                        if (playerScoreTotal > rivalScoreTotal) {
                            Text(
                                text = "LEAD",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MintText
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(CoralHero),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "VS",
                            fontFamily = TelemetryMonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (rivalScoreTotal > playerScoreTotal) CoralSoftTint else StudioSurfaceSoft)
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AnimalGradeCrest(
                            grade = session.rival?.grade ?: AnimalGrade.GRADE0,
                            size = 40.dp
                        )
                        Text(
                            text = session.rival?.name ?: "Bot",
                            fontFamily = DisplayFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$rivalScoreTotal",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (rivalScoreTotal > playerScoreTotal) CoralHero else InkSecondary
                        )
                        if (rivalScoreTotal > playerScoreTotal) {
                            Text(
                                text = "LEAD",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoralHero
                            )
                        }
                    }
                }
            }

            // Animated Next Animal Rank XP Motivation & Free Game Unlocks Card
            NextAnimalRankProgressCard(
                profile = profile,
                expEarned = result?.expEarned ?: 0,
                promotedGrade = result?.promotedGrade == true,
                newGrade = result?.newGrade ?: playerGrade,
                newlyUnlockedGames = result?.newlyUnlockedGames.orEmpty()
            )

            // Newly Completed Daily Quests Strip
            if (session.completedQuestsThisSession.isNotEmpty()) {
                CompletedQuestsBanner(quests = session.completedQuestsThisSession)
            }

            val weakestCompletedRound = remember(session.completedRounds) {
                session.completedRounds.minByOrNull { it.playerScore }
            }
            val strategyTip = weakestCompletedRound?.gameType?.tipText ?: "Stay calm and look ahead!"

            PerformanceGaugeMeter(
                performanceFraction = (playerScoreTotal / 520f).coerceIn(0.06f, 0.96f),
                minLabel = "0",
                maxLabel = "520+",
                calloutHeadline = if (isWin) "You beat ${session.rival?.name ?: "Challenger"}!" else "Good game against ${session.rival?.name ?: "Challenger"}!",
                calloutSubtitle = if (isWin) {
                    "Speed $reactionLabel  •  Accuracy $overallAccuracy%"
                } else {
                    "Tip for ${weakestCompletedRound?.gameType?.title ?: "next match"}: $strategyTip"
                }
            )

            // Reward Strip (honest Score, XP, Accuracy)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResultRewardPill("SCORE", "$playerScoreTotal", SkyText, SkySoftTint, Modifier.weight(1f))
                ResultRewardPill(
                    label = if ((result?.dailyBonusXp ?: 0) > 0) "XP (+DAILY)" else "XP",
                    value = "+${result?.expEarned ?: 0}",
                    accent = VioletText,
                    tint = MemoryVioletTint,
                    modifier = Modifier.weight(1f)
                )
                ResultRewardPill("ACCURACY", "$overallAccuracy%", MintText, MintSoftTint, Modifier.weight(1f))
            }

            // Round-by-round breakdown with WIN / TIE / LOSE pills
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("ROUND BREAKDOWN", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
                    session.completedRounds.forEach { r ->
                        val roundTag = when {
                            r.playerScore > r.rivalScore -> "WIN"
                            r.playerScore == r.rivalScore -> "TIE"
                            else -> "LOSE"
                        }
                        val (tagBg, tagFg) = when (roundTag) {
                            "WIN" -> LimeSoftPill to LimeTextDark
                            "TIE" -> TrophyGoldTint to GoldText
                            else -> CoralSoftTint to CoralTextDark
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${r.gameType.primaryAxis.symbol} R${r.roundNumber}: ${r.gameType.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${r.accuracyPercent}% Acc • ${r.maxCombo}x Combo • ${r.avgReactionTimeMs}ms",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${r.playerScore} vs ${r.rivalScore}",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (r.playerScore >= r.rivalScore) MintText else CoralHero
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(tagBg)
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = roundTag,
                                        fontFamily = TelemetryMonoFont,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tagFg
                                    )
                                }
                            }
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
                    onClick = {
                        viewModel.startBattleSession(
                            mode = session.mode,
                            focusAxis = session.focusAxis,
                            pace = session.pace,
                            featuredFirstGame = session.featuredFirstGame
                        )
                    },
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
                            text = "Rematch",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                    }
                }
                Tactile3DButton(
                    onClick = {
                        AdMobManager.showPostMatchInterstitialIfEligible(context) {
                            viewModel.exitSessionToHub()
                        }
                    },
                    faceColor = CoralHero,
                    lipColor = CoralHeroDark,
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
    val context = LocalContext.current
    val result = session.soloSettlement
    val round = session.completedRounds.firstOrNull()
    val game = result?.gameType ?: session.activeGameType
    val score = result?.score ?: 0
    val soloHistory by viewModel.soloHistoryState.collectAsStateWithLifecycle()
    val gameRecords by viewModel.gameRecordsMap.collectAsStateWithLifecycle()
    val isFavorite = gameRecords[game.originalId]?.isFavorite == true
    val nextSuggestedGame = remember(game, session.seed) {
        viewModel.pickNextFunSoloGame(game)
    }
    val recentScores = remember(soloHistory, game.originalId, score) {
        val recorded = soloHistory
            .filter { it.gameId == game.originalId }
            .take(6)
            .reversed()
            .map { it.score }
        if (recorded.isNotEmpty()) recorded else listOf(score)
    }
    val reactionLabel = round?.avgReactionTimeMs?.takeIf { it > 0L }?.let { "${it}ms" } ?: "—"

    Box(modifier = Modifier.fillMaxSize()) {
        if (result?.isNewRecord == true || result?.promotedGrade == true) {
            CelebrationConfettiOverlay()
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Badge with Favorite Pin Toggle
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
                    Text("${game.primaryAxis.symbol} ${game.primaryAxis.label} · Solo Sprint", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
                if (result?.isNewRecord == true) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(TrophyGoldTint)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("NEW BEST!", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = GoldText)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isFavorite) CoralSoftTint else StudioSurfaceWhite)
                        .border(1.dp, if (isFavorite) CoralHero else StudioBorderSoft, CircleShape)
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            viewModel.toggleFavorite(game.originalId)
                        }
                        .testTag("solo_result_favorite_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite game",
                        tint = if (isFavorite) CoralHero else InkMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Animated Next Animal Rank Progress & Solo Rank-Up + Free Game Unlocks Celebration
            NextAnimalRankProgressCard(
                profile = profile,
                expEarned = result?.expEarned ?: 0,
                promotedGrade = result?.promotedGrade == true,
                newGrade = result?.newGrade ?: AnimalGrade.fromIndex(profile.gradeIndex),
                newlyUnlockedGames = result?.newlyUnlockedGames.orEmpty()
            )

            if (session.completedQuestsThisSession.isNotEmpty()) {
                CompletedQuestsBanner(quests = session.completedQuestsThisSession)
            }

            PerformanceGaugeMeter(
                performanceFraction = (score / 260f).coerceIn(0.05f, 0.96f),
                minLabel = "0",
                maxLabel = "260+",
                calloutHeadline = when {
                    score >= 220 -> "Amazing score!"
                    score >= 150 -> "Super sharp and fast!"
                    score >= 90 -> "Nice steady pace!"
                    else -> "Good warm-up!"
                },
                calloutSubtitle = "Score: $score  •  ${round?.accuracyPercent ?: 0}% Correct  •  Speed $reactionLabel"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ResultRewardPill("EXP", "+${result?.expEarned ?: 0}", VioletText, MemoryVioletTint, Modifier.weight(1f))
                ResultRewardPill("ACCURACY", "${round?.accuracyPercent ?: 0}%", SkyText, SkySoftTint, Modifier.weight(1f))
                ResultRewardPill("MAX COMBO", "${round?.maxCombo ?: 0}x", MintText, MintSoftTint, Modifier.weight(1f))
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

            // Instant binge loop button: Next Fun Game ->
            Tactile3DButton(
                onClick = { viewModel.startSoloTraining(nextSuggestedGame, skipHowTo = false) },
                faceColor = CoralHero,
                lipColor = CoralHeroDark,
                cornerRadius = 18.dp,
                depth = 4.dp,
                pulseIdle = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("solo_result_next_game_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                    Text(
                        text = "Next Game: ${nextSuggestedGame.title}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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
                        .height(52.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(17.dp))
                        Text("Play Again", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                    }
                }
                Tactile3DButton(
                    onClick = {
                        AdMobManager.showPostMatchInterstitialIfEligible(context) {
                            viewModel.exitSessionToHub()
                        }
                    },
                    faceColor = StudioSurfaceSoft,
                    lipColor = StudioShadowLip,
                    borderColor = StudioBorderSoft,
                    cornerRadius = 18.dp,
                    depth = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("solo_result_continue_button")
                ) {
                    Text("Home", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                }
            }
        }
    }
}

@Composable
private fun GradeExamResultStage(
    session: ActiveSessionState,
    viewModel: MindRushViewModel
) {
    val context = LocalContext.current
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
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val badgeGrade = if (passed && exam != null) exam.targetGrade else exam?.oldGrade ?: AnimalGrade.GRADE0
                AnimalGradeCrest(grade = badgeGrade, size = 96.dp)
                Text(
                    text = if (passed) "RANK UP!" else "ALMOST THERE!",
                    style = MaterialTheme.typography.displayMedium,
                    color = if (passed) MintText else CoralHero
                )
                Text(
                    text = if (passed && exam != null) {
                        "You reached G${exam.targetGrade.gradeIndex} · ${exam.targetGrade.animalName} (+${exam.expEarned} XP)"
                    } else {
                        "You scored ${exam?.totalScore ?: 0} / ${exam?.requiredScore ?: 300} needed for G${exam?.targetGrade?.gradeIndex ?: 1}"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
            }

            if (exam?.newlyUnlockedGames?.isNotEmpty() == true) {
                UnlockedGamesRewardStrip(games = exam.newlyUnlockedGames)
            }

            if (session.completedQuestsThisSession.isNotEmpty()) {
                CompletedQuestsBanner(quests = session.completedQuestsThisSession)
            }

            Tactile3DButton(
                onClick = {
                    AdMobManager.showPostMatchInterstitialIfEligible(context) {
                        viewModel.exitSessionToHub()
                    }
                },
                faceColor = CoralHero,
                lipColor = CoralHeroDark,
                cornerRadius = 18.dp,
                depth = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Back to Arena", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
    }
}

@Composable
private fun NextAnimalRankProgressCard(
    profile: PlayerProfileEntity,
    expEarned: Int,
    promotedGrade: Boolean,
    newGrade: AnimalGrade,
    newlyUnlockedGames: List<MiniGameType>
) {
    val currentGrade = AnimalGrade.fromIndex(profile.gradeIndex)
    val nextGrade = AnimalGrade.entries.getOrNull(currentGrade.gradeIndex + 1)
    val currentMin = currentGrade.requiredExp
    val nextMin = nextGrade?.requiredExp ?: (currentMin + 2000)
    val targetFraction = if (nextGrade == null) {
        1f
    } else {
        ((profile.experience - currentMin).toFloat() / (nextMin - currentMin).coerceAtLeast(1)).coerceIn(0.05f, 1f)
    }
    val xpRemaining = if (nextGrade == null) 0 else (nextMin - profile.experience).coerceAtLeast(0)

    var animateStart by remember(profile.experience) { mutableStateOf(false) }
    LaunchedEffect(profile.experience) {
        delay(120L)
        animateStart = true
    }
    val animatedFill by animateFloatAsState(
        targetValue = if (animateStart) targetFraction else 0.04f,
        animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
        label = "xp_rank_fill"
    )

    TactileSurfaceCard(
        surfaceColor = if (promotedGrade) TrophyGoldTint else StudioSurfaceWhite,
        borderColor = if (promotedGrade) TrophyGold else StudioBorderSoft,
        cornerRadius = 20.dp,
        lipHeight = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimalGradeCrest(grade = if (promotedGrade) newGrade else currentGrade, size = 44.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = if (promotedGrade) {
                            "RANK UP! ${newGrade.emoji} ${newGrade.animalName}"
                        } else if (nextGrade != null) {
                            "Only $xpRemaining XP to ${nextGrade.emoji} ${nextGrade.animalName}!"
                        } else {
                            "Top Rank Mastered! ${currentGrade.emoji}"
                        },
                        fontFamily = DisplayFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (promotedGrade) GoldText else InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Rank ${currentGrade.gradeIndex + 1} · ${currentGrade.animalName}  •  +${expEarned} XP earned",
                        fontFamily = BodyFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkSecondary
                    )
                }
                if (nextGrade != null) {
                    AnimalGradeCrest(grade = nextGrade, size = 34.dp)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(StudioSurfaceSoft)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFill)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(if (promotedGrade) TrophyGoldDark else CoralHero)
                )
            }

            if (newlyUnlockedGames.isNotEmpty()) {
                UnlockedGamesRewardStrip(games = newlyUnlockedGames)
            }
        }
    }
}

@Composable
private fun UnlockedGamesRewardStrip(games: List<MiniGameType>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MintSoftTint)
            .border(1.dp, MintSuccess.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.LockOpen,
                contentDescription = "Free Games Unlocked",
                tint = MintText,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "FREE GAMES UNLOCKED!",
                fontFamily = TelemetryMonoFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MintText
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            games.take(2).forEach { unlocked ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioSurfaceWhite)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MiniGameArtworkCanvas(
                        gameType = unlocked,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Text(
                        text = unlocked.title,
                        fontFamily = DisplayFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CompletedQuestsBanner(quests: List<DailyQuest>) {
    TactileSurfaceCard(
        surfaceColor = LimeSoftPill,
        borderColor = MintSuccess.copy(alpha = 0.45f),
        cornerRadius = 18.dp,
        lipHeight = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "DAILY QUEST COMPLETE!",
                fontFamily = TelemetryMonoFont,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = LimeTextDark
            )
            quests.forEach { q ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Completed",
                            tint = MintText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = q.title,
                            fontFamily = BodyFont,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "+${q.rewardXp} XP",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = VioletText
                    )
                }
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
