package me.mindrush.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import me.mindrush.data.local.GameRecordEntity
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.model.AnimalGrade
import me.mindrush.model.MiniGameType
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.MiniGameArtworkCanvas
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.screens.games.MiniGameHowToDemo
import me.mindrush.ui.theme.BodyFont
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.CoralTextDark
import me.mindrush.ui.theme.DarkStageSurfaceBg
import me.mindrush.ui.theme.DisplayFont
import me.mindrush.ui.theme.GameDetailHeaderBrush
import me.mindrush.ui.theme.GoldText
import me.mindrush.ui.theme.InkBody
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.LimeSoftPill
import me.mindrush.ui.theme.LimeTextDark
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.MemoryVioletDark
import me.mindrush.ui.theme.MemoryVioletTint
import me.mindrush.ui.theme.PastelLavenderBg
import me.mindrush.ui.theme.PastelPeachBg
import me.mindrush.ui.theme.PastelSkyBg
import me.mindrush.ui.theme.SkyText
import me.mindrush.ui.theme.StudioBorderSoft
import me.mindrush.ui.theme.StudioCanvasBg
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.TrophyGoldDark
import me.mindrush.ui.theme.TrophyGoldTint
import me.mindrush.ui.theme.VioletText

/**
 * Screen #3 · Game Detail Briefing Screen:
 * Fully adaptive across compact phones, tall 20:9 / 19.5:9 displays, and tablets.
 * - Top hero banner with 3 tilted cards spread cleanly so side badges ("10 PTS", "20s TIME")
 *   are never obscured by the center artwork card.
 * - Adaptive middle sheet with stat tiles, mastery progress bar, skill pills, and an embedded
 *   live interactive rule preview card (`MiniGameHowToDemo` + rule + strategy tip) that fills
 *   tall screens proportionally without leaving an empty dark gap.
 * - Bottom pinned action bar with tall, unclipped two-line 3D buttons ("Play Solo" & "Live Match").
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameDetailBriefingScreen(
    gameType: MiniGameType?,
    profile: PlayerProfileEntity,
    record: GameRecordEntity?,
    isUnlocked: Boolean = true,
    isSignedIn: Boolean = true,
    isOnline: Boolean = true,
    onUnlockWithRewardedAd: () -> Unit = {},
    onToggleFavorite: (Int) -> Unit,
    onBack: () -> Unit,
    onStartGame: (showGuide: Boolean) -> Unit,
    onStartChallengeMatch: () -> Unit = { onStartGame(false) }
) {
    BackHandler { onBack() }

    val isExam = gameType == null
    val currentGrade = AnimalGrade.fromIndex(profile.gradeIndex)
    val nextGrade = AnimalGrade.fromIndex((profile.gradeIndex + 1).coerceAtMost(AnimalGrade.entries.lastIndex))
    val bestScore = record?.bestScore ?: 0
    val highScore = if (isExam) nextGrade.examTargetTotalScore else bestScore
    val isFavorite = record?.isFavorite ?: false
    val timesPlayed = record?.timesPlayed ?: 0

    var previewDemoStep by remember(gameType) { mutableIntStateOf(0) }
    LaunchedEffect(gameType) {
        while (true) {
            delay(1200L)
            previewDemoStep = (previewDemoStep + 1) % 6
        }
    }

    // Mastery Level (1..5)
    val (levelNumber, _, nextTargetScore) = when {
        isExam -> Triple((profile.gradeIndex + 1).coerceAtLeast(1), "G${nextGrade.gradeIndex}", nextGrade.examTargetTotalScore)
        highScore >= 240 -> Triple(5, "S+", highScore + 30)
        highScore >= 190 -> Triple(4, "A+", 240)
        highScore >= 140 -> Triple(3, "B+", 190)
        highScore >= 85 -> Triple(2, "C+", 140)
        else -> Triple(1, if (timesPlayed > 0) "D+" else "NEW", 85)
    }

    val levelProgress = if (nextTargetScore > 0) {
        (highScore.toFloat() / nextTargetScore.toFloat()).coerceIn(0.12f, 1f)
    } else 0.5f

    val title = gameType?.title ?: "Rank-Up Test"
    val subtitle = gameType?.let { "${it.primaryAxis.symbol} ${it.primaryAxis.label} · 20s round" }
        ?: "Rank-Up Test · 3 rounds · 20s each"
    val description = gameType?.howToRule
        ?: "Play 3 fast 20-second rounds and score ${nextGrade.examTargetTotalScore}+ points to become ${nextGrade.animalName}!"

    val trainsPills = if (gameType != null) {
        listOf(
            Triple("${gameType.primaryAxis.symbol} ${gameType.primaryAxis.label}", PastelLavenderBg, VioletText),
            Triple("${gameType.secondaryAxis.symbol} ${gameType.secondaryAxis.label}", PastelPeachBg, CoralTextDark),
            Triple(gameType.benefit1, PastelSkyBg, SkyText)
        )
    } else {
        listOf(
            Triple("All 6 Skills", PastelLavenderBg, VioletText),
            Triple("Rank Test", PastelPeachBg, CoralTextDark),
            Triple(nextGrade.animalName, PastelSkyBg, SkyText)
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioCanvasBg)
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isShortScreen = maxHeight < 620.dp
        val isTallScreen = maxHeight >= 760.dp
        val headerHeight = (maxHeight * 0.23f).coerceIn(154.dp, 206.dp)
        val sideCardWidth = if (isShortScreen) 66.dp else 78.dp
        val sideCardHeight = if (isShortScreen) 76.dp else 88.dp
        val centerCardWidth = if (isShortScreen) 82.dp else 96.dp
        val centerCardHeight = if (isShortScreen) 92.dp else 108.dp
        val sideCardOffsetX = if (isShortScreen) 76.dp else 90.dp
        val liveDemoHeight = (maxHeight * 0.165f).coerceIn(96.dp, 152.dp)
        val bottomButtonHeight = (maxHeight * 0.082f).coerceIn(58.dp, 66.dp)
        val sectionSpacing = (maxHeight * 0.015f).coerceIn(9.dp, 14.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Warm Header with 3 Tilted Cards (spread cleanly so numbers never clip)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(headerHeight)
                        .background(GameDetailHeaderBrush)
                ) {
                    // Back & Favorite Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(8.dp, CircleShape)
                                .clip(CircleShape)
                                .background(StudioSurfaceWhite)
                                .border(1.dp, StudioBorderSoft, CircleShape)
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    onBack()
                                }
                                .testTag("detail_back_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = InkPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        if (gameType != null) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .shadow(8.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(StudioSurfaceWhite)
                                    .border(1.dp, StudioBorderSoft, CircleShape)
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        onToggleFavorite(gameType.originalId)
                                    }
                                    .testTag("detail_favorite_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFavorite) CoralHero else InkPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // 3 Tilted Artwork Cards — side cards positioned at ±90dp so "10" and "20s" are 100% visible
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = if (isShortScreen) 18.dp else 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Left tilted card (-10 deg)
                        Surface(
                            shape = RoundedCornerShape(if (isShortScreen) 20.dp else 24.dp),
                            color = StudioSurfaceWhite.copy(alpha = 0.94f),
                            shadowElevation = 10.dp,
                            modifier = Modifier
                                .offset(x = -sideCardOffsetX, y = 6.dp)
                                .rotate(-10f)
                                .size(width = sideCardWidth, height = sideCardHeight)
                                .border(
                                    1.dp,
                                    StudioBorderSoft,
                                    RoundedCornerShape(if (isShortScreen) 20.dp else 24.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "+${gameType?.factor?.basePoint ?: 10}",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = if (isShortScreen) 18.sp else 21.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MemoryViolet,
                                    lineHeight = 1.1.em,
                                    maxLines = 1
                                )
                                Text(
                                    text = "PTS",
                                    fontFamily = BodyFont,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkMuted,
                                    lineHeight = 1.1.em,
                                    maxLines = 1
                                )
                            }
                        }

                        // Right tilted card (+10 deg)
                        Surface(
                            shape = RoundedCornerShape(if (isShortScreen) 20.dp else 24.dp),
                            color = StudioSurfaceWhite.copy(alpha = 0.94f),
                            shadowElevation = 10.dp,
                            modifier = Modifier
                                .offset(x = sideCardOffsetX, y = 8.dp)
                                .rotate(10f)
                                .size(width = sideCardWidth, height = sideCardHeight)
                                .border(
                                    1.dp,
                                    StudioBorderSoft,
                                    RoundedCornerShape(if (isShortScreen) 20.dp else 24.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "20s",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = if (isShortScreen) 18.sp else 21.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CoralHero,
                                    lineHeight = 1.1.em,
                                    maxLines = 1
                                )
                                Text(
                                    text = "BLITZ",
                                    fontFamily = BodyFont,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkMuted,
                                    lineHeight = 1.1.em,
                                    maxLines = 1
                                )
                            }
                        }

                        // Center featured artwork card (-2 deg)
                        Surface(
                            shape = RoundedCornerShape(if (isShortScreen) 22.dp else 26.dp),
                            color = StudioSurfaceWhite,
                            shadowElevation = 18.dp,
                            modifier = Modifier
                                .rotate(-2f)
                                .size(width = centerCardWidth, height = centerCardHeight)
                                .border(
                                    1.5.dp,
                                    StudioBorderSoft,
                                    RoundedCornerShape(if (isShortScreen) 22.dp else 26.dp)
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(if (isShortScreen) 8.dp else 10.dp)
                                    .clip(RoundedCornerShape(if (isShortScreen) 16.dp else 19.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                MiniGameArtworkCanvas(
                                    gameType = gameType,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                // Overlapping Top-Rounded Sheet Content
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = StudioCanvasBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-12).dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = if (isTallScreen) 18.dp else 14.dp,
                                bottom = 6.dp
                            ),
                        verticalArrangement = Arrangement.spacedBy(sectionSpacing)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = title,
                                fontFamily = DisplayFont,
                                fontSize = if (isTallScreen) 24.sp else 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkPrimary,
                                letterSpacing = (-0.4).sp
                            )
                            Text(
                                text = subtitle,
                                fontFamily = BodyFont,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = InkMuted
                            )
                        }

                        // 3 Pastel Stat Tiles in a Row (Best, Level, Played)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            DetailStatBox(
                                label = if (isExam) "TARGET" else "BEST",
                                value = "$highScore",
                                bgColor = TrophyGoldTint,
                                labelColor = GoldText,
                                valueColor = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatBox(
                                label = "RANK",
                                value = if (isExam) "R${nextGrade.gradeIndex + 1}" else "Lv.$levelNumber",
                                bgColor = LimeSoftPill,
                                labelColor = LimeTextDark,
                                valueColor = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatBox(
                                label = "PLAYED",
                                value = "$timesPlayed",
                                bgColor = MemoryVioletTint,
                                labelColor = VioletText,
                                valueColor = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Purple Level Progress Card
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(17.dp))
                                .background(MemoryVioletTint)
                                .padding(horizontal = 13.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(MemoryViolet),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isExam) "R${currentGrade.gradeIndex + 1}" else "L$levelNumber",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isExam) {
                                            "Unlock ${nextGrade.animalName}"
                                        } else if (levelNumber < 5) {
                                            "Next: Level ${levelNumber + 1}"
                                        } else {
                                            "Master Tier Reached"
                                        },
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "$highScore / $nextTargetScore pts",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = VioletText
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(StudioBorderSoft)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(levelProgress)
                                            .clip(RoundedCornerShape(50))
                                            .background(MemoryViolet)
                                    )
                                }
                            }
                        }

                        // SKILLS IN PLAY Section with Colored Domain Chips
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(
                                text = "SKILLS IN PLAY",
                                fontFamily = BodyFont,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkMuted,
                                letterSpacing = 0.8.sp
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                trainsPills.forEach { (pillText, pillBg, pillTextColor) ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = pillBg
                                    ) {
                                        Text(
                                            text = pillText,
                                            fontFamily = BodyFont,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = pillTextColor,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Live Interactive Rule & Gameplay Preview Card (fills tall screens cleanly)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(StudioSurfaceWhite)
                                .border(1.dp, StudioBorderSoft, RoundedCornerShape(20.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "RULE & LIVE PREVIEW",
                                    fontFamily = BodyFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralHero,
                                    letterSpacing = 0.8.sp
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CoralSoftTint
                                ) {
                                    Text(
                                        text = if (isExam) "3 ROUNDS" else "+${gameType?.factor?.basePoint ?: 10} PTS / HIT",
                                        fontFamily = TelemetryMonoFont,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CoralHero,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = description,
                                fontFamily = BodyFont,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkBody,
                                lineHeight = 1.38.em
                            )

                            if (gameType != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(liveDemoHeight)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(StudioSurfaceSoft)
                                        .border(1.dp, StudioBorderSoft, RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    MiniGameHowToDemo(
                                        gameType = gameType,
                                        demoStep = previewDemoStep
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = TrophyGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Tip: ${gameType.tipText}",
                                        fontFamily = BodyFont,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = InkSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (!isUnlocked && !isExam) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(TrophyGoldTint)
                                    .border(1.dp, TrophyGold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(TrophyGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Locked Game",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "UNLOCK BY RANKING UP OR WATCH AD",
                                        fontFamily = BodyFont,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldText,
                                        letterSpacing = 0.6.sp
                                    )
                                    Text(
                                        text = "Rank up any Arena Tier to unlock 2 games free — or watch a short ad to open ${gameType?.title ?: "this game"} right now!",
                                        fontFamily = BodyFont,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Pinned Action Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioCanvasBg)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = if (isShortScreen) 4.dp else 6.dp,
                        bottom = if (isShortScreen) 8.dp else 12.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(if (isShortScreen) 7.dp else 9.dp)
            ) {
                if (!isUnlocked && !isExam) {
                    Tactile3DButton(
                        onClick = {
                            GameSoundEngine.playButtonClick()
                            onUnlockWithRewardedAd()
                        },
                        faceColor = TrophyGold,
                        lipColor = TrophyGoldDark,
                        cornerRadius = 24.dp,
                        depth = 4.dp,
                        pulseIdle = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(bottomButtonHeight)
                            .testTag("detail_watch_ad_unlock_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Icon(
                                imageVector = if (isOnline) Icons.Filled.PlayCircle else Icons.Filled.WifiOff,
                                contentDescription = null,
                                tint = Color(0xFF1E1B2E),
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = if (isOnline) "Watch Ad to Unlock Early" else "Connect Online to Unlock Early",
                                fontSize = if (isShortScreen) 14.5.sp else 15.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1E1B2E)
                            )
                        }
                    }
                } else if (isExam) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(PastelLavenderBg)
                            .border(1.dp, MemoryViolet.copy(alpha = 0.30f), RoundedCornerShape(15.dp))
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                onStartGame(true)
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("detail_guide_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(MemoryViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "How to Play",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "How to Play",
                                fontFamily = DisplayFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            Text(
                                text = "Review exam rules & target score",
                                fontFamily = BodyFont,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = VioletText
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = VioletText,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Tactile3DButton(
                        onClick = { onStartGame(true) },
                        faceColor = CoralHero,
                        lipColor = CoralHeroDark,
                        cornerRadius = 24.dp,
                        depth = 4.dp,
                        pulseIdle = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(bottomButtonHeight)
                            .testTag("detail_battle_live_button")
                    ) {
                        Text(
                            text = "Start Rank-Up Test",
                            fontSize = if (isShortScreen) 15.sp else 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                } else {
                    // Clear "How to Play" guide bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(PastelLavenderBg)
                            .border(1.dp, MemoryViolet.copy(alpha = 0.30f), RoundedCornerShape(15.dp))
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                onStartGame(true)
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("detail_guide_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(MemoryViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "How to Play",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "How to Play",
                                fontFamily = DisplayFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            Text(
                                text = "Watch a quick 5s demo",
                                fontFamily = BodyFont,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = VioletText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = VioletText,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Equal-prominence Play Modes: Play Solo (Offline) vs Live Match (Online 1v1)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Tactile3DButton(
                            onClick = {
                                GameSoundEngine.playButtonClick()
                                onStartGame(timesPlayed == 0)
                            },
                            faceColor = MemoryViolet,
                            lipColor = MemoryVioletDark,
                            cornerRadius = 18.dp,
                            depth = 4.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(bottomButtonHeight)
                                .testTag("detail_start_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "Play Solo",
                                        fontFamily = DisplayFont,
                                        fontSize = 14.sp,
                                        lineHeight = 1.15.em,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "20s · Offline",
                                        fontFamily = BodyFont,
                                        fontSize = 10.5.sp,
                                        lineHeight = 1.15.em,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White.copy(alpha = 0.88f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        val liveFace = when {
                            !isOnline -> Color(0xFF5A5375)
                            !isSignedIn -> DarkStageSurfaceBg
                            else -> CoralHero
                        }
                        val liveLip = when {
                            !isOnline -> Color(0xFF3E3854)
                            !isSignedIn -> Color(0xFF110F1D)
                            else -> CoralHeroDark
                        }

                        Tactile3DButton(
                            onClick = {
                                GameSoundEngine.playButtonClick()
                                onStartChallengeMatch()
                            },
                            faceColor = liveFace,
                            lipColor = liveLip,
                            cornerRadius = 18.dp,
                            depth = 4.dp,
                            pulseIdle = isOnline && isSignedIn,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(bottomButtonHeight)
                                .testTag("detail_battle_live_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        !isOnline -> Icons.Filled.WifiOff
                                        !isSignedIn -> Icons.Filled.Lock
                                        else -> Icons.Filled.Public
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "Live Match",
                                        fontFamily = DisplayFont,
                                        fontSize = 14.sp,
                                        lineHeight = 1.15.em,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = when {
                                            !isOnline -> "Offline"
                                            !isSignedIn -> "Sign in"
                                            else -> "3-round 1v1"
                                        },
                                        fontFamily = BodyFont,
                                        fontSize = 10.5.sp,
                                        lineHeight = 1.15.em,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White.copy(alpha = 0.88f),
                                        maxLines = 1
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
private fun DetailStatBox(
    label: String,
    value: String,
    bgColor: Color,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(bgColor)
            .padding(vertical = 9.dp, horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontFamily = BodyFont,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = labelColor
        )
        Text(
            text = value,
            fontFamily = TelemetryMonoFont,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
