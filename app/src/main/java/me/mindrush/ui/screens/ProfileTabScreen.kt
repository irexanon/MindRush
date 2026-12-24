package me.mindrush.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.mindrush.data.MindRushRepository
import me.mindrush.data.local.DailyActivityEntity
import me.mindrush.data.local.GameRecordEntity
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.model.AnimalGrade
import me.mindrush.model.CognitiveAxis
import me.mindrush.model.CognitiveRadarScores
import me.mindrush.model.MiniGameType
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.AnimalGradeCrest
import me.mindrush.ui.components.HexRadarChart
import me.mindrush.ui.components.MiniGameArtworkCanvas
import me.mindrush.ui.components.PlayerAvatarBadge
import me.mindrush.ui.components.deleteProfilePhotoFile
import me.mindrush.ui.components.rememberProfilePhotoPickerLauncher
import me.mindrush.ui.theme.AvatarSwatchColors
import me.mindrush.ui.theme.BodyFont
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.CoralTextDark
import me.mindrush.ui.theme.DisplayFont
import me.mindrush.ui.theme.GoldText
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.IsDarkTheme
import me.mindrush.ui.theme.LimeSoftPill
import me.mindrush.ui.theme.LimeTextDark
import me.mindrush.ui.theme.LimeVolt
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.MintSoftTint
import me.mindrush.ui.theme.MintSuccess
import me.mindrush.ui.theme.MintText
import me.mindrush.ui.theme.PassportHeroBrush
import me.mindrush.ui.theme.PastelLavenderBg
import me.mindrush.ui.theme.PastelLemonBg
import me.mindrush.ui.theme.PastelLimeBg
import me.mindrush.ui.theme.PastelPeachBg
import me.mindrush.ui.theme.PastelSkyBg
import me.mindrush.ui.theme.SkyText
import me.mindrush.ui.theme.StudioBorderSoft
import me.mindrush.ui.theme.StudioCanvasBg
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import me.mindrush.ui.theme.TopHeaderWashBrush
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.TrophyGoldTint
import me.mindrush.ui.theme.VioletText
import me.mindrush.ui.theme.avatarBrushForIndex
import me.mindrush.ui.viewmodel.MindRushViewModel
import kotlin.math.roundToInt

/**
 * Editorial Competitive Player Passport Profile Tab:
 * - Dark Plum-Navy Hero Identity Card with Animal Grade crest, network/mode badge & XP progress
 * - Asymmetric Bento Performance Grid (Win Rate Ring + Rating RP + Best Streak)
 * - Live 6-Axis Cognitive Snapshot Card
 * - 2x2 Quick Studio Hub Grid (Animal Grades, Insights Sparkline, Game Library, Match History)
 * - Top Personal Records with Mini-Game Artwork
 * (Account Sign-In/Sign-Out lives cleanly in Settings; cloud sync is automatic.)
 */
@Composable
fun ProfileAndGradesTab(
    profile: PlayerProfileEntity,
    gameRecords: Map<Int, GameRecordEntity>,
    dailyActivity: List<DailyActivityEntity> = emptyList(),
    viewModel: MindRushViewModel,
    onOpenBriefing: (Int) -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenBrainRadar: () -> Unit = {},
    onOpenAnimalGrades: () -> Unit = {},
    onOpenInsights: () -> Unit = {},
    onOpenTrainingRecords: () -> Unit = {},
    onOpenMatchHistory: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    var showEditIdentityDialog by remember { mutableStateOf(false) }
    val cloudUser by viewModel.cloudUserState.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnlineState.collectAsStateWithLifecycle()
    val unlockedIds by viewModel.unlockedGameIdsState.collectAsStateWithLifecycle()
    val customAvatarPath by viewModel.customAvatarPathState.collectAsStateWithLifecycle()

    val currentGrade = AnimalGrade.fromIndex(profile.gradeIndex)
    val nextGrade = AnimalGrade.entries.getOrNull(currentGrade.gradeIndex + 1)
    val currentMinExp = currentGrade.requiredExp
    val nextMinExp = nextGrade?.requiredExp ?: (currentMinExp + 2000)
    val gradeProgress = if (nextGrade == null) 1f else {
        ((profile.experience - currentMinExp).toFloat() / (nextMinExp - currentMinExp).coerceAtLeast(1)).coerceIn(0.06f, 1f)
    }

    val totalMatches = profile.wins + profile.losses + profile.draws
    val winRatePct = if (totalMatches > 0) {
        ((profile.wins.toFloat() / totalMatches.toFloat()) * 100f).roundToInt()
    } else 0

    val radar = CognitiveRadarScores(
        profile.speedScore, profile.judgmentScore, profile.calculationScore,
        profile.accuracyScore, profile.observationScore, profile.memoryScore
    )
    fun to100(raw: Int): Int = if (raw <= 0) 0 else (raw / 10f).roundToInt().coerceIn(1, 100)
    val avgRadar100 = to100(radar.averageScore())
    val playedGamesCount = gameRecords.values.count { it.timesPlayed > 0 }
    val unlockedGamesCount = unlockedIds.size.coerceIn(12, MiniGameType.entries.size)

    val (todayEpoch, todayDow) = remember(dailyActivity) { MindRushRepository.currentLocalDayEpochAndWeekday() }
    val weekStartEpoch = todayEpoch - todayDow
    val weekSessionsList = remember(dailyActivity, weekStartEpoch) {
        val byDow = dailyActivity
            .filter { it.dayEpoch in weekStartEpoch..(weekStartEpoch + 6) }
            .associateBy { it.dayOfWeekIndex }
        List(7) { dow -> byDow[dow]?.sessionsPlayed ?: 0 }
    }
    val weeklySessionsTotal = weekSessionsList.sum()

    // Top 3 mastered games by bestScore
    val topMasteredGames = remember(gameRecords) {
        MiniGameType.entries
            .mapNotNull { g ->
                val rec = gameRecords[g.originalId]
                if (rec != null && rec.bestScore > 0) g to rec else null
            }
            .sortedByDescending { it.second.bestScore }
            .take(3)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioCanvasBg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Clean Top Header Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Profile",
                            fontFamily = DisplayFont,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary,
                            letterSpacing = (-0.4).sp
                        )
                        Text(
                            text = "Player Passport & Radar",
                            fontFamily = BodyFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkSecondary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(6.dp, RoundedCornerShape(16.dp), ambientColor = InkPrimary.copy(alpha = 0.08f))
                                .clip(RoundedCornerShape(16.dp))
                                .background(StudioSurfaceWhite)
                                .border(1.dp, StudioBorderSoft, RoundedCornerShape(16.dp))
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    showEditIdentityDialog = true
                                }
                                .testTag("edit_profile_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Profile",
                                tint = InkPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(6.dp, RoundedCornerShape(16.dp), ambientColor = InkPrimary.copy(alpha = 0.08f))
                                .clip(RoundedCornerShape(16.dp))
                                .background(StudioSurfaceWhite)
                                .border(1.dp, StudioBorderSoft, RoundedCornerShape(16.dp))
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    onOpenSettings()
                                }
                                .testTag("open_settings_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Settings",
                                tint = InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 2. Dark Editorial Player Passport Hero Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(22.dp),
                            ambientColor = InkPrimary.copy(alpha = 0.20f),
                            spotColor = MemoryViolet.copy(alpha = 0.18f)
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .background(PassportHeroBrush)
                        .then(
                            if (IsDarkTheme) Modifier.border(1.dp, StudioBorderSoft, RoundedCornerShape(22.dp)) else Modifier
                        )
                        .drawBehind {
                            drawCircle(
                                color = Color(0xFF8E73E8).copy(alpha = 0.16f),
                                radius = size.width * 0.42f,
                                center = Offset(size.width * 0.92f, size.height * 0.12f)
                            )
                            drawCircle(
                                color = Color(0xFFDDEB77).copy(alpha = 0.08f),
                                radius = size.width * 0.26f,
                                center = Offset(size.width * 0.10f, size.height * 0.92f)
                            )
                        }
                        .padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Avatar with custom photo (or Animal Crest fallback) + status dot + photo edit hint
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    showEditIdentityDialog = true
                                }
                                .testTag("profile_passport_avatar")
                        ) {
                            PlayerAvatarBadge(
                                photoPath = customAvatarPath,
                                grade = currentGrade,
                                avatarColorIndex = profile.avatarColorIndex,
                                size = 62.dp,
                                borderColor = Color.White.copy(alpha = 0.92f),
                                borderWidth = 2.5.dp,
                                contentDescription = "Your profile photo",
                                modifier = Modifier.align(Alignment.Center)
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.BottomStart)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1B1730))
                                    .border(1.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddAPhoto,
                                    contentDescription = "Change photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            !isOnline -> CoralHero
                                            cloudUser.isSignedIn -> MintSuccess
                                            else -> TrophyGold
                                        }
                                    )
                                    .border(2.5.dp, Color(0xFF1B1730), CircleShape)
                            )
                        }

                        // Name, Tier, Mode Pill
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = when {
                                        !isOnline -> CoralHero.copy(alpha = 0.22f)
                                        cloudUser.isSignedIn -> MintSuccess.copy(alpha = 0.22f)
                                        else -> TrophyGold.copy(alpha = 0.22f)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (!isOnline) {
                                            Icon(
                                                imageVector = Icons.Filled.WifiOff,
                                                contentDescription = "Offline",
                                                tint = Color(0xFFFFB9A2),
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                        Text(
                                            text = when {
                                                !isOnline -> "OFFLINE"
                                                cloudUser.isSignedIn -> "ONLINE"
                                                else -> "GUEST"
                                            },
                                            fontFamily = TelemetryMonoFont,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                !isOnline -> Color(0xFFFFB9A2)
                                                cloudUser.isSignedIn -> Color(0xFF6EF0BD)
                                                else -> Color(0xFFFFE08A)
                                            },
                                            letterSpacing = 0.6.sp
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "RANK ${currentGrade.gradeIndex + 1} / 25",
                                        fontFamily = TelemetryMonoFont,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LimeVolt,
                                        letterSpacing = 0.6.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = profile.name,
                                fontFamily = DisplayFont,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                letterSpacing = (-0.3).sp
                            )

                            Text(
                                text = "${currentGrade.animalName} · ${currentGrade.tierTitle}",
                                fontFamily = BodyFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Hairline divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.10f))
                    )

                    // Integrated Grade Progress Bar (clickable -> Animal Grades)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                onOpenAnimalGrades()
                            }
                            .padding(vertical = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (nextGrade != null) {
                                    "Next Rank: ${nextGrade.animalName} (Rank ${nextGrade.gradeIndex + 1})"
                                } else {
                                    "Top Rank Unlocked!"
                                },
                                fontFamily = BodyFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = if (nextGrade != null) {
                                    "${profile.experience} / ${nextGrade.requiredExp} XP"
                                } else {
                                    "${profile.experience} XP"
                                },
                                fontFamily = TelemetryMonoFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = LimeVolt
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.14f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(gradeProgress)
                                    .clip(RoundedCornerShape(50))
                                    .background(LimeVolt)
                            )
                        }
                    }
                }
            }

            // 3. Asymmetric Bento Performance Grid
            item {
                val ringTrack = StudioBorderSoft
                val mintArcColor = MintSuccess
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // Left Hero Bento: Win Rate Ring + W/L/D Breakdown
                    Column(
                        modifier = Modifier
                            .weight(1.12f)
                            .fillMaxHeight()
                            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = InkPrimary.copy(alpha = 0.05f))
                            .clip(RoundedCornerShape(18.dp))
                            .background(StudioSurfaceWhite)
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                onOpenMatchHistory()
                            }
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "WIN RATE",
                                fontFamily = BodyFont,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkMuted,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "$totalMatches played",
                                fontFamily = BodyFont,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .padding(vertical = 6.dp)
                                .size(74.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 7.dp.toPx()
                                val arcRectSize = Size(size.width - stroke, size.height - stroke)
                                val topLeft = Offset(stroke / 2f, stroke / 2f)
                                drawArc(
                                    color = ringTrack,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcRectSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                if (totalMatches > 0) {
                                    drawArc(
                                        color = mintArcColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f * (winRatePct / 100f).coerceIn(0.04f, 1f),
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcRectSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                }
                            }
                            Text(
                                text = "$winRatePct%",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            RecordMicroPill("${profile.wins}W", MintSoftTint, MintText)
                            RecordMicroPill("${profile.losses}L", CoralSoftTint, CoralTextDark)
                            RecordMicroPill("${profile.draws}D", StudioSurfaceSoft, InkSecondary)
                        }
                    }

                    // Right Stacked Bento: Rating RP + Best Streak
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(TrophyGoldTint)
                                .border(1.dp, TrophyGold.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ARENA RP",
                                    fontFamily = BodyFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldText,
                                    letterSpacing = 0.8.sp
                                )
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = TrophyGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "${profile.rating}",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(CoralSoftTint)
                                .border(1.dp, CoralHero.copy(alpha = 0.32f), RoundedCornerShape(18.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "BEST STREAK",
                                    fontFamily = BodyFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralTextDark,
                                    letterSpacing = 0.8.sp
                                )
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = CoralHero,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "${profile.bestWinStreak}",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "now ${profile.winStreak}",
                                    fontFamily = BodyFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CoralTextDark,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Cognitive Skill Snapshot Card (Embedded Hex Radar + 6-Axis Bars -> opens full Brain Radar)
            item {
                val skillBars = listOf(
                    Triple("${CognitiveAxis.SPEED.symbol} Speed", to100(radar.speed), Color(0xFF2FA8D8)),
                    Triple("${CognitiveAxis.JUDGMENT.symbol} Judgment", to100(radar.judgment), Color(0xFFE8532F)),
                    Triple("${CognitiveAxis.CALCULATION.symbol} Math", to100(radar.calculation), Color(0xFFD99416)),
                    Triple("${CognitiveAxis.ACCURACY.symbol} Accuracy", to100(radar.accuracy), Color(0xFF7CB82F)),
                    Triple("${CognitiveAxis.OBSERVATION.symbol} Spot", to100(radar.observation), Color(0xFF8E73E8)),
                    Triple("${CognitiveAxis.MEMORY.symbol} Memory", to100(radar.memory), Color(0xFFD84E8A))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = InkPrimary.copy(alpha = 0.05f))
                        .clip(RoundedCornerShape(18.dp))
                        .background(StudioSurfaceWhite)
                        .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            onOpenBrainRadar()
                        }
                        .padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PastelLavenderBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Psychology,
                                    contentDescription = null,
                                    tint = VioletText,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Brain Radar",
                                    fontFamily = DisplayFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "6 Brain Skills · Tap to open",
                                    fontFamily = BodyFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = InkMuted
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = LimeSoftPill
                            ) {
                                Text(
                                    text = if (avgRadar100 > 0) "Avg $avgRadar100" else "Play to fill",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LimeTextDark,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Open Brain Radar",
                                tint = InkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    HexRadarChart(
                        playerScores = radar,
                        chartSize = 186.dp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 2x3 Micro Skill Bars
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        for (rowIdx in 0..2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val left = skillBars[rowIdx * 2]
                                val right = skillBars[rowIdx * 2 + 1]
                                SkillMicroBar(
                                    label = left.first,
                                    score = left.second,
                                    barColor = left.third,
                                    modifier = Modifier.weight(1f)
                                )
                                SkillMicroBar(
                                    label = right.first,
                                    score = right.second,
                                    barColor = right.third,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 5. 2x2 Studio Bento Navigation Hub
            item {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        ProfileBentoTile(
                            iconBg = PastelPeachBg,
                            iconTint = CoralHero,
                            icon = Icons.Filled.Star,
                            title = "Arena Ranks",
                            metric = "${currentGrade.gradeIndex + 1} / 25",
                            subtitle = currentGrade.animalName,
                            onClick = onOpenAnimalGrades,
                            modifier = Modifier.weight(1f)
                        )

                        // Insights Tile with 7-day Sparkline
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 92.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(StudioSurfaceWhite)
                                .border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    onOpenInsights()
                                }
                                .padding(11.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(PastelSkyBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.BarChart,
                                        contentDescription = null,
                                        tint = SkyText,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                MiniSparklineBars(sessionsByDay = weekSessionsList)
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = "Insights",
                                    fontFamily = DisplayFont,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "$weeklySessionsTotal sessions this week",
                                    fontFamily = BodyFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = InkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        ProfileBentoTile(
                            iconBg = PastelLimeBg,
                            iconTint = LimeTextDark,
                            icon = Icons.Filled.SportsEsports,
                            title = "Game Library",
                            metric = "$unlockedGamesCount / ${MiniGameType.entries.size}",
                            subtitle = "$playedGamesCount played",
                            onClick = onOpenTrainingRecords,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileBentoTile(
                            iconBg = PastelLemonBg,
                            iconTint = GoldText,
                            icon = Icons.Filled.History,
                            title = "Match History",
                            metric = "${profile.wins}W · ${profile.losses}L",
                            subtitle = if (totalMatches > 0) "Recent duels" else "No duels yet",
                            onClick = onOpenMatchHistory,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 6. Top Personal Records (with game artwork thumbnails or friendly empty tip)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOP PERSONAL RECORDS",
                            fontFamily = BodyFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkMuted,
                            letterSpacing = 0.9.sp
                        )
                        if (topMasteredGames.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        onOpenTrainingRecords()
                                    }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "See library",
                                    fontFamily = BodyFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CoralHero
                                )
                            }
                        }
                    }

                    if (topMasteredGames.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(StudioSurfaceSoft)
                                .border(1.dp, StudioBorderSoft, RoundedCornerShape(20.dp))
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    onOpenTrainingRecords()
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PastelLavenderBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SportsEsports,
                                    contentDescription = null,
                                    tint = VioletText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "No personal records yet",
                                    fontFamily = DisplayFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Play any mini-game to record your highest score here.",
                                    fontFamily = BodyFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = InkSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = InkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        topMasteredGames.forEachIndexed { idx, (game, record) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(StudioSurfaceWhite)
                                    .border(1.dp, StudioBorderSoft, RoundedCornerShape(15.dp))
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        onOpenBriefing(game.originalId)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(StudioSurfaceSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    MiniGameArtworkCanvas(
                                        gameType = game,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = game.title,
                                        fontFamily = DisplayFont,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${game.primaryAxis.label} · Played ${record.timesPlayed}×",
                                        fontFamily = BodyFont,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = InkMuted
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (idx == 0) TrophyGoldTint else CoralSoftTint
                                ) {
                                    Text(
                                        text = "${record.bestScore}",
                                        fontFamily = TelemetryMonoFont,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (idx == 0) GoldText else CoralTextDark,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditIdentityDialog) {
        EditProfileIdentityDialog(
            initialName = profile.name,
            initialAvatarColorIndex = profile.avatarColorIndex,
            grade = currentGrade,
            initialPhotoPath = customAvatarPath,
            onUpdatePhoto = { newPath ->
                if (newPath != null) {
                    viewModel.updateCustomAvatar(newPath)
                } else {
                    viewModel.clearCustomAvatar()
                }
            },
            onDismiss = { showEditIdentityDialog = false },
            onSave = { newName, newColorIndex ->
                viewModel.updateIdentity(newName, newColorIndex, profile.colorblindMode)
                showEditIdentityDialog = false
            }
        )
    }
}

@Composable
private fun RecordMicroPill(
    text: String,
    bgColor: Color,
    textColor: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor
    ) {
        Text(
            text = text,
            fontFamily = TelemetryMonoFont,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun SkillMicroBar(
    label: String,
    score: Int,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(barColor)
                )
                Text(
                    text = label,
                    fontFamily = BodyFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkSecondary
                )
            }
            Text(
                text = "$score",
                fontFamily = TelemetryMonoFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(StudioSurfaceSoft)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((score / 100f).coerceIn(0.06f, 1f))
                    .clip(RoundedCornerShape(50))
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun MiniSparklineBars(sessionsByDay: List<Int>) {
    val maxVal = (sessionsByDay.maxOrNull() ?: 1).coerceAtLeast(1)
    Row(
        modifier = Modifier.height(22.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        sessionsByDay.forEachIndexed { idx, count ->
            val heightRatio = if (count <= 0) 0.2f else (count.toFloat() / maxVal).coerceIn(0.28f, 1f)
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight(heightRatio)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (count > 0) SkyText else StudioBorderSoft
                    )
            )
        }
    }
}

@Composable
private fun ProfileBentoTile(
    iconBg: Color,
    iconTint: Color,
    icon: ImageVector,
    title: String,
    metric: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 92.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(StudioSurfaceWhite)
            .border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
            .clickable {
                GameSoundEngine.playButtonClick()
                onClick()
            }
            .padding(11.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = metric,
                fontFamily = TelemetryMonoFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = iconTint
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                fontFamily = DisplayFont,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontFamily = BodyFont,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EditProfileIdentityDialog(
    initialName: String,
    initialAvatarColorIndex: Int,
    grade: AnimalGrade = AnimalGrade.GRADE0,
    initialPhotoPath: String? = null,
    onUpdatePhoto: (String?) -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var draftName by remember { mutableStateOf(initialName) }
    var draftColorIndex by remember { mutableIntStateOf(initialAvatarColorIndex) }
    var draftPhotoPath by remember(initialPhotoPath) { mutableStateOf(initialPhotoPath) }
    var photoStatusError by remember { mutableStateOf<String?>(null) }

    val launchPhotoPicker = rememberProfilePhotoPickerLauncher(
        onPhotoSaved = { savedPath ->
            photoStatusError = null
            draftPhotoPath = savedPath
            onUpdatePhoto(savedPath)
        },
        onError = { errMsg ->
            photoStatusError = errMsg
        }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Edit Your Profile",
                fontFamily = DisplayFont,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Custom Profile Photo Preview & Zero-Permission Photo Picker
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(StudioSurfaceSoft)
                        .border(1.dp, StudioBorderSoft, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PlayerAvatarBadge(
                        photoPath = draftPhotoPath,
                        grade = grade,
                        avatarColorIndex = draftColorIndex,
                        size = 76.dp,
                        borderColor = CoralHero,
                        borderWidth = 2.5.dp,
                        contentDescription = "Profile photo preview",
                        modifier = Modifier
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                launchPhotoPicker()
                            }
                            .testTag("edit_profile_avatar_preview")
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    launchPhotoPicker()
                                }
                                .testTag("choose_profile_photo_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CoralSoftTint,
                                modifier = Modifier.border(1.dp, CoralHero.copy(alpha = 0.45f), RoundedCornerShape(50))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AddAPhoto,
                                        contentDescription = "Choose photo",
                                        tint = CoralTextDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (draftPhotoPath != null) "Change Photo" else "Add Photo",
                                        fontFamily = BodyFont,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CoralTextDark
                                    )
                                }
                            }
                        }

                        if (draftPhotoPath != null) {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        deleteProfilePhotoFile(draftPhotoPath)
                                        draftPhotoPath = null
                                        photoStatusError = null
                                        onUpdatePhoto(null)
                                    }
                                    .testTag("remove_profile_photo_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = StudioSurfaceWhite,
                                    modifier = Modifier.border(1.dp, StudioBorderSoft, RoundedCornerShape(50))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Remove photo",
                                            tint = InkSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Remove",
                                            fontFamily = BodyFont,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (photoStatusError != null) {
                        Text(
                            text = photoStatusError.orEmpty(),
                            fontFamily = BodyFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = CoralTextDark
                        )
                    }
                }

                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it.take(18) },
                    label = { Text("Your Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary,
                        focusedBorderColor = CoralHero,
                        unfocusedBorderColor = StudioBorderSoft,
                        focusedLabelColor = CoralHero,
                        unfocusedLabelColor = InkMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "BADGE RING COLOR",
                        fontFamily = BodyFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkMuted,
                        letterSpacing = 0.8.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarSwatchColors.forEachIndexed { idx, swatch ->
                            val selected = idx == draftColorIndex
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        draftColorIndex = idx
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.5.dp,
                                            color = if (selected) InkPrimary else StudioBorderSoft,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected color",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    GameSoundEngine.playButtonClick()
                    onSave(draftName.trim().ifBlank { "Challenger" }, draftColorIndex)
                }
            ) {
                Text("Save", fontWeight = FontWeight.Black, color = CoralHero)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontWeight = FontWeight.Bold, color = InkSecondary)
            }
        }
    )
}
