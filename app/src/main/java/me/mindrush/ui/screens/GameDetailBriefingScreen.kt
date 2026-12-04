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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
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
import androidx.compose.ui.unit.sp
import me.mindrush.data.local.GameRecordEntity
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.model.AnimalGrade
import me.mindrush.model.MiniGameType
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.MiniGameArtworkCanvas
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.theme.BodyFont
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.DisplayFont
import me.mindrush.ui.theme.GameDetailHeaderBrush
import me.mindrush.ui.theme.InkBody
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.LimeSoftPill
import me.mindrush.ui.theme.LimeTextDark
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.MemoryVioletDark
import me.mindrush.ui.theme.MemoryVioletDeep
import me.mindrush.ui.theme.MemoryVioletTint
import me.mindrush.ui.theme.PastelLavenderBg
import me.mindrush.ui.theme.PastelPeachBg
import me.mindrush.ui.theme.PastelSkyBg
import me.mindrush.ui.theme.SkyPrimaryDark
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.TrophyGoldDark
import me.mindrush.ui.theme.TrophyGoldTint

/**
 * Screen #3 · Game Detail from Brain Wars Redesign HTML:
 * - Top 250dp warm gradient (#F5E9B0 -> #F9D3C6 -> #DCCBF7) with 48dp circular white Back & Favorite buttons,
 *   and 3 tilted overlapping white rounded-square artwork cards (-9deg, +8deg, center -2deg).
 * - Overlapping 32dp top-rounded white sheet with Title (30sp Black), "<Primary> · <Secondary> · 20s rounds",
 *   3 pastel stat boxes in a row (Best in #FFF6D1, Rank in #EEF6C2, Played in #F1ECFC),
 *   purple Level progress banner (#F1ECFC), TRAINS colored skill pills, rule description,
 *   and bottom actions: 2 outlined purple pill buttons ("How to play", "Practice solo")
 *   above a full-width 60dp Coral 3D "Battle live" CTA (or Rewarded Ad Unlock CTA when locked).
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
    val subtitle = gameType?.let { "${it.primaryAxis.label} · ${it.secondaryAxis.label} · 20s rounds" }
        ?: "Promotion Exam · 3 rounds · 20s each"
    val description = gameType?.howToRule
        ?: "Complete 3 back-to-back 20-second rounds and score ${nextGrade.examTargetTotalScore}+ total points to unlock ${nextGrade.animalName}!"

    val trainsPills = if (gameType != null) {
        listOf(
            Triple(gameType.primaryAxis.label, PastelLavenderBg, Color(0xFF4B388F)),
            Triple(gameType.secondaryAxis.label, PastelPeachBg, Color(0xFF9C3518)),
            Triple(gameType.benefit1, PastelSkyBg, SkyPrimaryDark)
        )
    } else {
        listOf(
            Triple("All 6 Axes", PastelLavenderBg, Color(0xFF4B388F)),
            Triple("Grade Exam", PastelPeachBg, Color(0xFF9C3518)),
            Triple(nextGrade.animalName, PastelSkyBg, SkyPrimaryDark)
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioSurfaceWhite)
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isShortScreen = maxHeight < 540.dp
        val headerHeight = if (isShortScreen) 168.dp else 228.dp
        val sideCardWidth = if (isShortScreen) 68.dp else 86.dp
        val sideCardHeight = if (isShortScreen) 80.dp else 102.dp
        val centerCardWidth = if (isShortScreen) 88.dp else 112.dp
        val centerCardHeight = if (isShortScreen) 100.dp else 128.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Top Warm Header with 3 Tilted Overlapping Cards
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

                    // 3 Tilted Overlapping White Artwork Cards (HTML Screen #3 hero visual)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = if (isShortScreen) 18.dp else 26.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Left tilted card (-9 deg)
                        Surface(
                            shape = RoundedCornerShape(if (isShortScreen) 20.dp else 26.dp),
                            color = StudioSurfaceWhite.copy(alpha = 0.85f),
                            shadowElevation = 10.dp,
                            modifier = Modifier
                                .offset(x = if (isShortScreen) (-52).dp else (-64).dp, y = 8.dp)
                                .rotate(-9f)
                                .size(width = sideCardWidth, height = sideCardHeight)
                        ) {
                            Box(
                                modifier = Modifier.padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${gameType?.factor?.basePoint ?: 10}",
                                    fontSize = if (isShortScreen) 20.sp else 26.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MemoryViolet
                                )
                            }
                        }

                        // Right tilted card (+8 deg)
                        Surface(
                            shape = RoundedCornerShape(if (isShortScreen) 20.dp else 26.dp),
                            color = StudioSurfaceWhite.copy(alpha = 0.85f),
                            shadowElevation = 10.dp,
                            modifier = Modifier
                                .offset(x = if (isShortScreen) 52.dp else 64.dp, y = 10.dp)
                                .rotate(8f)
                                .size(width = sideCardWidth, height = sideCardHeight)
                        ) {
                            Box(
                                modifier = Modifier.padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "20s",
                                    fontSize = if (isShortScreen) 19.sp else 24.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CoralHero
                                )
                            }
                        }

                        // Center featured artwork card (-2 deg)
                        Surface(
                            shape = RoundedCornerShape(if (isShortScreen) 22.dp else 28.dp),
                            color = StudioSurfaceWhite,
                            shadowElevation = 18.dp,
                            modifier = Modifier
                                .rotate(-2f)
                                .size(width = centerCardWidth, height = centerCardHeight)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(if (isShortScreen) 8.dp else 10.dp)
                                    .clip(RoundedCornerShape(if (isShortScreen) 16.dp else 20.dp)),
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

                // Overlapping Top-Rounded White Sheet Content
                Surface(
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = StudioSurfaceWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-16).dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = title,
                                fontFamily = DisplayFont,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkPrimary,
                                letterSpacing = (-0.5).sp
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DetailStatBox(
                                label = if (isExam) "TARGET" else "BEST",
                                value = "$highScore",
                                bgColor = TrophyGoldTint,
                                labelColor = TrophyGoldDark,
                                valueColor = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatBox(
                                label = "LEVEL",
                                value = if (isExam) "G${nextGrade.gradeIndex}" else "Lv.$levelNumber",
                                bgColor = LimeSoftPill,
                                labelColor = LimeTextDark,
                                valueColor = Color(0xFF3C4310),
                                modifier = Modifier.weight(1f)
                            )
                            DetailStatBox(
                                label = "PLAYED",
                                value = "$timesPlayed",
                                bgColor = MemoryVioletTint,
                                labelColor = MemoryVioletDark,
                                valueColor = MemoryVioletDeep,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Purple Level Progress Card (#F1ECFC, exact match to HTML #3)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(MemoryVioletTint)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MemoryViolet),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isExam) "G${currentGrade.gradeIndex}" else "L$levelNumber",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "$highScore / $nextTargetScore points",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MemoryVioletDark
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xFFDCD1F6))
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

                        // TRAINS Section with Colored Domain Chips (wraps cleanly on compact screens)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

                        // Rule Description
                        Text(
                            text = description,
                            fontFamily = BodyFont,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Normal,
                            color = InkBody,
                            lineHeight = 20.sp
                        )

                        if (!isUnlocked && !isExam) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(TrophyGoldTint)
                                    .border(1.5.dp, TrophyGold, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(TrophyGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Locked Game",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "LOCKED GAME",
                                        fontFamily = BodyFont,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TrophyGoldDark,
                                        letterSpacing = 0.7.sp
                                    )
                                    Text(
                                        text = "Watch a short ad to unlock ${gameType?.title ?: "this game"}.",
                                        fontFamily = BodyFont,
                                        fontSize = 12.5.sp,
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
                    .background(StudioSurfaceWhite)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = if (isShortScreen) 6.dp else 8.dp,
                        bottom = if (isShortScreen) 8.dp else 14.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(if (isShortScreen) 8.dp else 10.dp)
            ) {
                        if (!isUnlocked && !isExam) {
                            Tactile3DButton(
                                onClick = {
                                    GameSoundEngine.playButtonClick()
                                    onUnlockWithRewardedAd()
                                },
                                faceColor = TrophyGold,
                                lipColor = TrophyGoldDark,
                                cornerRadius = 30.dp,
                                depth = 4.dp,
                                pulseIdle = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (isShortScreen) 52.dp else 60.dp)
                                    .testTag("detail_watch_ad_unlock_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isOnline) Icons.Filled.PlayCircle else Icons.Filled.WifiOff,
                                        contentDescription = null,
                                        tint = InkPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = if (isOnline) "Watch Ad to Unlock" else "Connect Online to Unlock",
                                        fontSize = if (isShortScreen) 15.sp else 16.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = InkPrimary
                                    )
                                }
                            }
                        } else if (isExam) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(PastelLavenderBg)
                                    .border(1.5.dp, Color(0xFFD5C8F5), RoundedCornerShape(18.dp))
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        onStartGame(true)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("detail_guide_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MemoryViolet),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = "How to Play",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "How to Play",
                                        fontFamily = DisplayFont,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Review exam rules & target score",
                                        fontFamily = BodyFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MemoryVioletDark
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MemoryVioletDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Tactile3DButton(
                                onClick = { onStartGame(true) },
                                faceColor = CoralHero,
                                lipColor = CoralHeroDark,
                                cornerRadius = 28.dp,
                                depth = 4.dp,
                                pulseIdle = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (isShortScreen) 50.dp else 58.dp)
                                    .testTag("detail_battle_live_button")
                            ) {
                                Text(
                                    text = "Start Promotion Exam",
                                    fontSize = if (isShortScreen) 15.5.sp else 17.sp,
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
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(PastelLavenderBg)
                                    .border(1.5.dp, Color(0xFFD5C8F5), RoundedCornerShape(18.dp))
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        onStartGame(true)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                                    .testTag("detail_guide_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MemoryViolet),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = "How to Play",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "How to Play",
                                        fontFamily = DisplayFont,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Watch a 5s interactive rule preview",
                                        fontFamily = BodyFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MemoryVioletDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MemoryVioletDark,
                                    modifier = Modifier.size(20.dp)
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
                                    cornerRadius = 22.dp,
                                    depth = 4.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(if (isShortScreen) 54.dp else 62.dp)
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
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Play Solo",
                                                fontFamily = DisplayFont,
                                                fontSize = if (isShortScreen) 14.sp else 15.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "20s · Offline",
                                                fontFamily = BodyFont,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White.copy(alpha = 0.85f),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                val liveFace = when {
                                    !isOnline -> InkSecondary
                                    !isSignedIn -> InkPrimary
                                    else -> CoralHero
                                }
                                val liveLip = when {
                                    !isOnline -> Color(0xFF423E54)
                                    !isSignedIn -> Color(0xFF0E0C1A)
                                    else -> CoralHeroDark
                                }

                                Tactile3DButton(
                                    onClick = {
                                        GameSoundEngine.playButtonClick()
                                        onStartChallengeMatch()
                                    },
                                    faceColor = liveFace,
                                    lipColor = liveLip,
                                    cornerRadius = 22.dp,
                                    depth = 4.dp,
                                    pulseIdle = isOnline && isSignedIn,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(if (isShortScreen) 54.dp else 62.dp)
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
                                        Column {
                                            Text(
                                                text = "Live Match",
                                                fontFamily = DisplayFont,
                                                fontSize = if (isShortScreen) 14.sp else 15.sp,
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
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White.copy(alpha = 0.85f),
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
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .padding(vertical = 10.dp, horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontFamily = BodyFont,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = labelColor
        )
        Text(
            text = value,
            fontFamily = TelemetryMonoFont,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
