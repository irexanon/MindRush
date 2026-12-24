package me.mindrush.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.mindrush.data.MindRushRepository
import me.mindrush.data.cloud.CloudUserState
import me.mindrush.data.local.BattleHistoryEntity
import me.mindrush.data.local.DailyActivityEntity
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.model.AnimalGrade
import me.mindrush.model.ChallengerPace
import me.mindrush.model.CognitiveAxis
import me.mindrush.model.CognitiveRadarScores
import me.mindrush.model.MiniGameType
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.AnimalGradeCrest
import me.mindrush.ui.components.HexRadarChart
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.theme.BodyFont
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroCardBrush
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.CoralTextDark
import me.mindrush.ui.theme.DarkStageSurfaceBg
import me.mindrush.ui.theme.DisplayFont
import me.mindrush.ui.theme.GoldText
import me.mindrush.ui.theme.HeroCardInk
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.InverseSurfaceBg
import me.mindrush.ui.theme.InverseSurfaceContent
import me.mindrush.ui.theme.IsDarkTheme
import me.mindrush.ui.theme.LimeSoftPill
import me.mindrush.ui.theme.LimeTextDark
import me.mindrush.ui.theme.LimeVolt
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.MemoryVioletTint
import me.mindrush.ui.theme.MintSoftTint
import me.mindrush.ui.theme.MintSuccess
import me.mindrush.ui.theme.MintText
import me.mindrush.ui.theme.PastelLavenderBg
import me.mindrush.ui.theme.PastelLemonBg
import me.mindrush.ui.theme.PastelLimeBg
import me.mindrush.ui.theme.PastelPeachBg
import me.mindrush.ui.theme.PastelPinkBg
import me.mindrush.ui.theme.PastelSkyBg
import me.mindrush.ui.theme.SkyPrimary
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
import me.mindrush.ui.viewmodel.AppThemeMode
import kotlin.math.roundToInt

// Fake online Leagues & Ranks screen intentionally removed for honest offline v1.0 release.

// ============================================================================
// SCREEN #10 · BRAIN RADAR (DEDICATED FULL SCREEN)
// ============================================================================
@Composable
fun BrainRadarDetailScreen(
    profile: PlayerProfileEntity,
    onBack: () -> Unit,
    onTrainAxis: (CognitiveAxis) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var selectedCompareMode by rememberSaveable { mutableIntStateOf(1) } // 0 = Baseline, 1 = Current, 2 = Next Target

    val radar = CognitiveRadarScores(
        speed = profile.speedScore,
        judgment = profile.judgmentScore,
        calculation = profile.calculationScore,
        accuracy = profile.accuracyScore,
        observation = profile.observationScore,
        memory = profile.memoryScore
    )
    // Display scores on a clean 0..100 scale (or raw if <=100) matching HTML #10
    fun toDisplay100(raw: Int): Int = if (raw <= 0) 0 else (raw / 10f).roundToInt().coerceIn(1, 100)

    val avgScore100 = toDisplay100(radar.averageScore())

    val comparisonScores = when (selectedCompareMode) {
        0 -> CognitiveRadarScores(500, 500, 500, 500, 500, 500)
        2 -> CognitiveRadarScores(
            (radar.speed + 120).coerceIn(450, 990),
            (radar.judgment + 120).coerceIn(450, 990),
            (radar.calculation + 120).coerceIn(450, 990),
            (radar.accuracy + 120).coerceIn(450, 990),
            (radar.observation + 120).coerceIn(450, 990),
            (radar.memory + 120).coerceIn(450, 990)
        )
        else -> null
    }

    val axesData = listOf(
        Triple(CognitiveAxis.SPEED, toDisplay100(radar.speed), Triple(SkyPrimary, PastelSkyBg, SkyText)),
        Triple(CognitiveAxis.JUDGMENT, toDisplay100(radar.judgment), Triple(CoralHero, PastelPeachBg, CoralTextDark)),
        Triple(CognitiveAxis.CALCULATION, toDisplay100(radar.calculation), Triple(TrophyGold, PastelLemonBg, GoldText)),
        Triple(CognitiveAxis.ACCURACY, toDisplay100(radar.accuracy), Triple(MintSuccess, LimeSoftPill, LimeTextDark)),
        Triple(CognitiveAxis.OBSERVATION, toDisplay100(radar.observation), Triple(MemoryViolet, PastelLavenderBg, VioletText)),
        Triple(CognitiveAxis.MEMORY, toDisplay100(radar.memory), Triple(CoralHero, PastelPinkBg, CoralTextDark))
    )
    val weakestAxis = axesData.minByOrNull { it.second }?.first ?: CognitiveAxis.OBSERVATION

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioCanvasBg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top bar matching HTML #10
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(5.dp, CircleShape)
                            .clip(CircleShape)
                            .background(StudioSurfaceWhite)
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                onBack()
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

                    Text(
                        text = "Brain Radar",
                        fontFamily = DisplayFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = LimeSoftPill
                    ) {
                        Text(
                            text = "Avg $avgScore100",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = LimeTextDark,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Segmented Compare Toggle (Baseline / Current / Next Target)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(StudioSurfaceSoft)
                        .border(1.dp, StudioBorderSoft, RoundedCornerShape(14.dp))
                        .padding(4.dp)
                ) {
                    val modes = listOf("Baseline", "Current", "Next Target")
                    modes.forEachIndexed { idx, title ->
                        val active = selectedCompareMode == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) InverseSurfaceBg else Color.Transparent)
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    selectedCompareMode = idx
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontFamily = BodyFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) InverseSurfaceContent else InkSecondary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Center 6-Axis Radar Chart (never clips legend)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    HexRadarChart(
                        playerScores = radar,
                        rivalScores = comparisonScores,
                        chartSize = 216.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 6 Colored Skill Rows (Speed, Judgment, Calculation, Accuracy, Observation, Memory)
            items(axesData, key = { it.first.name }) { (axis, score100, colors) ->
                val (barColor, pillBg, pillText) = colors
                val isLowest = axis == weakestAxis
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 46.dp)
                        .wrapContentHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(StudioSurfaceWhite)
                        .border(
                            if (isLowest) 1.5.dp else 1.dp,
                            if (isLowest) CoralHero else StudioBorderSoft,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            onTrainAxis(axis)
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(barColor)
                    )
                    Text(
                        text = "${axis.symbol} ${axis.label}",
                        fontFamily = DisplayFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(96.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(StudioSurfaceSoft)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((score100 / 100f).coerceIn(0.08f, 1f))
                                .clip(RoundedCornerShape(50))
                                .background(barColor)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = pillBg
                    ) {
                        Text(
                            text = if (isLowest) "Focus" else "Lv.${(score100 / 10).coerceAtLeast(1)}",
                            fontFamily = BodyFont,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = pillText,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "$score100",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        modifier = Modifier.width(26.dp)
                    )
                }
            }

            // Bottom Coral 3D CTA: "Train <WeakestSkill>"
            item {
                Tactile3DButton(
                    onClick = { onTrainAxis(weakestAxis) },
                    faceColor = CoralHero,
                    lipColor = CoralHeroDark,
                    cornerRadius = 22.dp,
                    depth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Train ${weakestAxis.symbol} ${weakestAxis.label}",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// ============================================================================
// SCREEN #11 · ANIMAL GRADES (DEDICATED FULL SCREEN)
// ============================================================================
@Composable
fun AnimalGradesDetailScreen(
    profile: PlayerProfileEntity,
    onBack: () -> Unit,
    onStartRankUpExam: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var selectedTierFilter by rememberSaveable { mutableIntStateOf(-1) } // -1 = All 25

    val currentGrade = AnimalGrade.fromIndex(profile.gradeIndex)
    val nextGrade = AnimalGrade.entries.getOrNull(currentGrade.gradeIndex + 1)
    val currentMinExp = currentGrade.requiredExp
    val nextMinExp = nextGrade?.requiredExp ?: (currentMinExp + 2000)
    val xpProgressFraction = ((profile.experience - currentMinExp).toFloat() / (nextMinExp - currentMinExp).coerceAtLeast(1)).coerceIn(0.08f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioCanvasBg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top bar matching HTML #11
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(5.dp, CircleShape)
                            .clip(CircleShape)
                            .background(StudioSurfaceWhite)
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                onBack()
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

                    Text(
                        text = "Arena Ranks",
                        fontFamily = DisplayFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary
                    )

                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            // Coral Gradient Current Grade Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(22.dp), ambientColor = CoralHero.copy(alpha = 0.25f), spotColor = CoralHero.copy(alpha = 0.25f))
                        .clip(RoundedCornerShape(22.dp))
                        .background(CoralHeroCardBrush)
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Compact circular grade badge
                        Surface(
                            shape = CircleShape,
                            color = StudioSurfaceWhite,
                            shadowElevation = 6.dp,
                            modifier = Modifier.size(62.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "RANK",
                                    fontFamily = BodyFont,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralTextDark,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = "${currentGrade.gradeIndex + 1}",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "CURRENT TIER",
                                fontFamily = BodyFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = HeroCardInk.copy(alpha = 0.78f),
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = currentGrade.animalName,
                                fontFamily = DisplayFont,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = HeroCardInk,
                                letterSpacing = (-0.4).sp
                            )
                            Text(
                                text = currentGrade.tierTitle,
                                fontFamily = BodyFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = HeroCardInk.copy(alpha = 0.82f)
                            )

                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(HeroCardInk.copy(alpha = 0.22f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(xpProgressFraction)
                                        .clip(RoundedCornerShape(50))
                                        .background(HeroCardInk)
                                )
                            }
                            Text(
                                text = if (nextGrade != null) {
                                    "${profile.experience} / ${nextGrade.requiredExp} XP to ${nextGrade.animalName}"
                                } else {
                                    "${profile.experience} XP · Max Grade Reached"
                                },
                                fontFamily = TelemetryMonoFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = HeroCardInk.copy(alpha = 0.84f)
                            )
                        }
                    }
                }
            }

            // Rank-Up Test Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkStageSurfaceBg)
                        .then(
                            if (IsDarkTheme) Modifier.border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp)) else Modifier
                        )
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            onStartRankUpExam()
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(LimeVolt),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFF1E1B2E),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Next Rank Test",
                            fontFamily = DisplayFont,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (nextGrade != null) {
                                "Score ${nextGrade.examTargetTotalScore}+ in 3 rounds to promote to ${nextGrade.animalName}"
                            } else {
                                "Top Rank 25 Conqueror Unlocked!"
                            },
                            fontFamily = BodyFont,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 2
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CoralHero
                    ) {
                        Text(
                            text = "Challenge",
                            fontFamily = DisplayFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Tier filter pills
            item {
                val tierLabels = listOf(
                    -1 to "All 25",
                    3 to "Ace & Conqueror",
                    2 to "Diamond & Crown",
                    1 to "Gold & Platinum",
                    0 to "Bronze & Silver"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tierLabels.forEach { (tierIdx, label) ->
                        val active = selectedTierFilter == tierIdx
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    selectedTierFilter = tierIdx
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) InverseSurfaceBg else StudioSurfaceSoft
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) InverseSurfaceContent else InkSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Vertical Milestone Roadmap from Conqueror down to Bronze I
            val displayedGrades = AnimalGrade.entries
                .sortedByDescending { it.gradeIndex }
                .filter {
                    when (selectedTierFilter) {
                        0 -> it.tierGroupIndex in 0..1
                        1 -> it.tierGroupIndex in 2..3
                        2 -> it.tierGroupIndex in 4..5
                        3 -> it.tierGroupIndex in 6..7
                        else -> true
                    }
                }

            items(displayedGrades, key = { it.name }) { grade ->
                val isCurrent = grade == currentGrade
                val isUnlocked = grade.gradeIndex <= currentGrade.gradeIndex
                val isNext = grade.gradeIndex == currentGrade.gradeIndex + 1

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // Left milestone circle badge
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrent -> CoralHero
                                    isUnlocked -> LimeSoftPill
                                    else -> StudioSurfaceSoft
                                }
                            )
                            .border(
                                width = if (isCurrent) 0.dp else 1.dp,
                                color = if (isUnlocked) LimeVolt.copy(alpha = 0.55f) else StudioBorderSoft,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isCurrent -> Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            isUnlocked -> Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = LimeTextDark,
                                modifier = Modifier.size(16.dp)
                            )
                            else -> Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = InkMuted,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Right Milestone Card
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 54.dp)
                            .wrapContentHeight()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isCurrent) CoralSoftTint else StudioSurfaceWhite)
                            .border(
                                width = if (isCurrent) 1.5.dp else 1.dp,
                                color = if (isCurrent) CoralHero else StudioBorderSoft,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        AnimalGradeCrest(grade = grade, size = 34.dp)

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Rank ${grade.gradeIndex + 1} · ${grade.animalName}",
                                fontFamily = DisplayFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUnlocked || isNext) InkPrimary else InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${grade.tierTitle} · ${grade.requiredExp} XP",
                                fontFamily = BodyFont,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isCurrent) CoralTextDark else InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        when {
                            isCurrent -> Surface(
                                shape = RoundedCornerShape(50),
                                color = CoralHero
                            ) {
                                Text(
                                    text = "CURRENT",
                                    fontFamily = BodyFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            isNext -> Surface(
                                shape = RoundedCornerShape(50),
                                color = MemoryVioletTint
                            ) {
                                Text(
                                    text = "NEXT",
                                    fontFamily = BodyFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VioletText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            isUnlocked -> Text(
                                text = "Done",
                                fontFamily = BodyFont,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = LimeTextDark
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// SCREEN #6 · INSIGHTS & WEEKLY GOAL (DEDICATED FULL SCREEN)
// ============================================================================
@Composable
fun InsightsDetailScreen(
    profile: PlayerProfileEntity,
    dailyActivity: List<DailyActivityEntity>,
    onBack: () -> Unit,
    onOpenBrainRadar: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val (todayEpoch, todayDow) = remember(dailyActivity) { MindRushRepository.currentLocalDayEpochAndWeekday() }
    val weekStartEpoch = todayEpoch - todayDow
    val weekEndEpoch = weekStartEpoch + 6
    val weekByDow = remember(dailyActivity, weekStartEpoch, weekEndEpoch) {
        dailyActivity
            .filter { it.dayEpoch in weekStartEpoch..weekEndEpoch }
            .associateBy { it.dayOfWeekIndex }
    }
    val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val expByDay = remember(weekByDow) { List(7) { dow -> weekByDow[dow]?.expEarned ?: 0 } }
    val sessionsByDay = remember(weekByDow) { List(7) { dow -> weekByDow[dow]?.sessionsPlayed ?: 0 } }

    val weeklySessionsPlayed = sessionsByDay.sum()
    val weeklyTargetSessions = 14
    val goalPct = ((weeklySessionsPlayed.toFloat() / weeklyTargetSessions) * 100).roundToInt().coerceIn(8, 100)

    fun toDisplay100(raw: Int): Int = if (raw <= 0) 0 else (raw / 10f).roundToInt().coerceIn(1, 100)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioCanvasBg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar matching HTML #6
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(5.dp, CircleShape)
                            .clip(CircleShape)
                            .background(StudioSurfaceWhite)
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                onBack()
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

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StudioSurfaceWhite,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "Insights",
                            fontFamily = DisplayFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(5.dp, CircleShape)
                            .clip(CircleShape)
                            .background(StudioSurfaceWhite)
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                onOpenBrainRadar()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Psychology,
                            contentDescription = "Open Brain Radar",
                            tint = MemoryViolet,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Headline ("BRAIN POWER" / "You reached X% of your weekly goal")
            item {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "WEEKLY GOAL",
                        fontFamily = BodyFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkSecondary,
                        letterSpacing = 1.1.sp
                    )
                    Text(
                        text = "You hit $goalPct% of your weekly goal",
                        fontFamily = DisplayFont,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        lineHeight = 25.sp,
                        letterSpacing = (-0.4).sp
                    )
                }
            }

            // Semi-circular Gauge + 3 Top Skill Progress Rings (matches HTML #6)
            item {
                val trackColor = StudioBorderSoft
                val violetColor = MemoryViolet
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = StudioSurfaceWhite,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StudioBorderSoft, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Semi-circular Arc Gauge
                        Box(
                            modifier = Modifier
                                .width(190.dp)
                                .height(106.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 13.dp.toPx()
                                val arcSize = Size(size.width - strokePx, (size.height - strokePx / 2f) * 1.85f)
                                val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                                drawArc(
                                    color = trackColor,
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = violetColor,
                                    startAngle = 180f,
                                    sweepAngle = 180f * (goalPct / 100f),
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$goalPct%",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "$weeklySessionsPlayed / $weeklyTargetSessions sessions",
                                    fontFamily = BodyFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkMuted
                                )
                            }
                        }

                        // 3 Skill Rings (Speed, Memory, Logic/Calculation)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MiniSkillRingItem(score = toDisplay100(profile.speedScore), label = "▲ Speed", color = CoralHero)
                            MiniSkillRingItem(score = toDisplay100(profile.memoryScore), label = "◆ Memory", color = MemoryViolet)
                            MiniSkillRingItem(score = toDisplay100(profile.calculationScore), label = "★ Math", color = SkyPrimary)
                        }
                    }
                }
            }

            // "This week" Vertical Pill Bar Chart (matches HTML #6)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "This week",
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Black,
                            color = InkPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LimeSoftPill
                        ) {
                            Text(
                                text = "+${expByDay.sum()} XP This Week",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                color = LimeTextDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = StudioSurfaceSoft,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(22.dp))
                    ) {
                        val maxExp = (expByDay.maxOrNull() ?: 1).coerceAtLeast(100)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            dayLabels.forEachIndexed { idx, label ->
                                val isToday = idx == todayDow
                                val dayExp = expByDay[idx]
                                val frac = (dayExp.toFloat() / maxExp).coerceIn(0.16f, 1f)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isToday) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = InverseSurfaceBg
                                        ) {
                                            Text(
                                                text = "+$dayExp",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Black,
                                                color = InverseSurfaceContent,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.height(16.dp))
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(22.dp)
                                            .height(96.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(StudioBorderSoft),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fillMaxHeight(frac)
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    when {
                                                        isToday -> CoralHero
                                                        dayExp > 0 -> MemoryViolet
                                                        else -> InkMuted.copy(alpha = 0.30f)
                                                    }
                                                )
                                        )
                                    }

                                    Text(
                                        text = label,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isToday) FontWeight.Black else FontWeight.Bold,
                                        color = if (isToday) CoralHero else InkMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Open Full 6-Axis Brain Radar Button
            item {
                Tactile3DButton(
                    onClick = onOpenBrainRadar,
                    faceColor = CoralHero,
                    lipColor = CoralHeroDark,
                    cornerRadius = 22.dp,
                    depth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Open Full Brain Radar",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniSkillRingItem(
    score: Int,
    label: String,
    color: Color
) {
    val ringTrack = StudioBorderSoft
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 5.5.dp.toPx()
                drawCircle(
                    color = ringTrack,
                    style = Stroke(width = stroke)
                )
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * (score / 100f).coerceIn(0.05f, 1f),
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "$score",
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = InkPrimary
            )
        }
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = InkSecondary
        )
    }
}

// ============================================================================
// MATCH HISTORY (OFFLINE 3-ROUND DUEL LOG)
// ============================================================================
@Composable
fun MatchHistoryDetailScreen(
    profile: PlayerProfileEntity,
    recentMatches: List<BattleHistoryEntity>,
    onBack: () -> Unit,
    onStartQuickMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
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
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(5.dp, CircleShape)
                            .clip(CircleShape)
                            .background(StudioSurfaceWhite)
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                onBack()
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

                    Text(
                        text = "Match History",
                        fontFamily = DisplayFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StudioSurfaceWhite,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "${recentMatches.size} duels",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkSecondary,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Summary Row (Wins / Draws / Losses)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HistorySummaryPill("WINS", "${profile.wins}", PastelLimeBg, LimeTextDark, Modifier.weight(1f))
                    HistorySummaryPill("DRAWS", "${profile.draws}", PastelLemonBg, GoldText, Modifier.weight(1f))
                    HistorySummaryPill("LOSSES", "${profile.losses}", CoralSoftTint, CoralTextDark, Modifier.weight(1f))
                }
            }

            if (recentMatches.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(StudioSurfaceSoft)
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(20.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = InkMuted,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "No matches completed yet",
                            fontFamily = DisplayFont,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Play a 3-round Quick Match or Daily Workout to track your duel scores here.",
                            fontFamily = BodyFont,
                            fontSize = 12.5.sp,
                            color = InkSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Tactile3DButton(
                            onClick = onStartQuickMatch,
                            faceColor = CoralHero,
                            lipColor = CoralHeroDark,
                            cornerRadius = 22.dp,
                            depth = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = "Play Quick Match",
                                fontFamily = DisplayFont,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                items(recentMatches, key = { it.id }) { match ->
                    val won = match.outcome == "WIN"
                    val draw = match.outcome == "DRAW"

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(StudioSurfaceWhite)
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = when {
                                        won -> PastelLimeBg
                                        draw -> PastelLemonBg
                                        else -> CoralSoftTint
                                    }
                                ) {
                                    Text(
                                        text = match.outcome,
                                        fontFamily = BodyFont,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            won -> LimeTextDark
                                            draw -> GoldText
                                            else -> CoralTextDark
                                        },
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "vs ${match.rivalName}",
                                            fontFamily = DisplayFont,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (match.isLiveMatch) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MemoryVioletTint
                                            ) {
                                                Text(
                                                    text = "LIVE",
                                                    fontFamily = TelemetryMonoFont,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = VioletText,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    val rpLabel = when {
                                        match.ratingDelta > 0 -> " · +${match.ratingDelta} RP"
                                        match.ratingDelta < 0 -> " · ${match.ratingDelta} RP"
                                        else -> ""
                                    }
                                    Text(
                                        text = "${match.playerTotalScore} – ${match.rivalTotalScore} pts · +${match.expEarned} XP$rpLabel",
                                        fontFamily = TelemetryMonoFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkSecondary
                                    )
                                }
                            }
                            if (match.avgReactionTimeMs > 0L) {
                                Text(
                                    text = "${match.avgReactionTimeMs}ms",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VioletText
                                )
                            }
                        }

                        val roundsLine = listOf(match.round1Summary, match.round2Summary, match.round3Summary)
                            .filter { it.isNotBlank() }
                            .joinToString(" · ")
                        if (roundsLine.isNotBlank()) {
                            Text(
                                text = roundsLine,
                                fontFamily = BodyFont,
                                fontSize = 11.sp,
                                color = InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistorySummaryPill(
    label: String,
    value: String,
    bgColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(bgColor)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = TelemetryMonoFont,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
        Text(
            text = label,
            fontFamily = BodyFont,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
    }
}

// ============================================================================
// SCREEN #22 · SETTINGS (DEDICATED FULL SCREEN)
// ============================================================================
@Composable
fun SettingsDetailScreen(
    profile: PlayerProfileEntity,
    cloudUser: CloudUserState,
    isOnline: Boolean,
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    hapticsEnabled: Boolean,
    autoSkipHowTo: Boolean,
    onBack: () -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit = {},
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleAutoSkipHowTo: () -> Unit,
    onToggleColorblind: () -> Unit,
    onEditProfile: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onGoogleSignOut: () -> Unit,
    onDeleteAccount: () -> Unit = {},
    onReplayTutorial: () -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var showResetConfirm by remember { mutableStateOf(false) }
    var showSignOutConfirm by remember { mutableStateOf(false) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioCanvasBg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(5.dp, CircleShape)
                            .clip(CircleShape)
                            .background(StudioSurfaceWhite)
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                onBack()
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

                    Text(
                        text = "Settings",
                        fontFamily = DisplayFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary
                    )

                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            // Section 0: APPEARANCE (System / Light / Dark)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "APPEARANCE",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = InkMuted,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = StudioSurfaceWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Theme",
                                    fontFamily = DisplayFont,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = themeMode.label,
                                    fontFamily = BodyFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VioletText
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StudioSurfaceSoft)
                                    .border(1.dp, StudioBorderSoft, RoundedCornerShape(12.dp))
                                    .padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                AppThemeMode.entries.forEach { mode ->
                                    val selected = mode == themeMode
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(if (selected) InverseSurfaceBg else Color.Transparent)
                                            .clickable {
                                                GameSoundEngine.playButtonClick()
                                                onSelectThemeMode(mode)
                                            }
                                            .testTag("settings_theme_${mode.storageKey}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = mode.label,
                                            fontFamily = BodyFont,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) InverseSurfaceContent else InkSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 1: SOUND AND TOUCH
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "SOUND AND TOUCH",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = InkMuted,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = StudioSurfaceWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                    ) {
                        Column {
                            SettingsToggleRow(
                                title = "Sound effects",
                                subtitle = "Punchy chimes, combo notes & win fanfare",
                                checked = soundEnabled,
                                onToggle = onToggleSound,
                                showDivider = true
                            )
                            SettingsToggleRow(
                                title = "Background music",
                                subtitle = "High-energy arcade beats in menus & fast rounds",
                                checked = musicEnabled,
                                onToggle = onToggleMusic,
                                showDivider = true
                            )
                            SettingsToggleRow(
                                title = "Haptics",
                                subtitle = "Vibration feedback on taps and combos",
                                checked = hapticsEnabled,
                                onToggle = onToggleHaptics,
                                showDivider = false
                            )
                        }
                    }
                }
            }

            // Section 2: PLAY
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PLAY",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = InkMuted,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = StudioSurfaceWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                    ) {
                        Column {
                            SettingsToggleRow(
                                title = "Skip How-To for played games",
                                subtitle = "Jump straight into READY · GO! on games you know",
                                checked = autoSkipHowTo,
                                onToggle = onToggleAutoSkipHowTo,
                                showDivider = true
                            )
                            SettingsToggleRow(
                                title = "Colorblind-friendly shapes",
                                subtitle = "Adds shapes (▲ ⬡ ★ ■ ● ◆) with colors",
                                checked = profile.colorblindMode,
                                onToggle = onToggleColorblind,
                                showDivider = true
                            )
                            SettingsActionRow(
                                title = "How Mind Rush Works",
                                valueText = "Replay tour",
                                valueColor = InkMuted,
                                showDivider = false,
                                onClick = onReplayTutorial
                            )
                        }
                    }
                }
            }

            // Section 3: ACCOUNT & CLOUD SAVE
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "ACCOUNT",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = InkMuted,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = StudioSurfaceWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(if (cloudUser.isSignedIn) MintSoftTint else TrophyGoldTint)
                                        .border(
                                            1.dp,
                                            if (cloudUser.isSignedIn) MintSuccess.copy(alpha = 0.35f) else TrophyGold.copy(alpha = 0.40f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GoogleGMarkIcon(modifier = Modifier.size(18.dp))
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (cloudUser.isSignedIn) {
                                            cloudUser.displayName ?: "Google Account"
                                        } else {
                                            "Guest Mode"
                                        },
                                        fontFamily = DisplayFont,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                !isOnline -> Icons.Filled.WifiOff
                                                cloudUser.isSignedIn -> Icons.Filled.CloudDone
                                                else -> Icons.Filled.Lock
                                            },
                                            contentDescription = null,
                                            tint = when {
                                                !isOnline -> CoralTextDark
                                                cloudUser.isSignedIn -> MintText
                                                else -> InkMuted
                                            },
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = when {
                                                cloudUser.isSignedIn && !isOnline -> "${cloudUser.email ?: "Signed in"} · Offline (auto-sync paused)"
                                                cloudUser.isSignedIn -> cloudUser.email?.let { "$it · Auto-sync active" } ?: "Auto-sync active"
                                                !isOnline -> "Offline · Local progress only"
                                                else -> "Local only · Sign in for Live 1v1 & cloud backup"
                                            },
                                            fontFamily = BodyFont,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (cloudUser.isSignedIn && isOnline) MintText else InkMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(StudioBorderSoft)
                            )

                            if (cloudUser.isSignedIn) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable {
                                            GameSoundEngine.playButtonClick()
                                            showSignOutConfirm = true
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("settings_signout_button"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Logout,
                                            contentDescription = "Sign Out",
                                            tint = CoralHero,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Sign out",
                                            fontFamily = DisplayFont,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CoralHero
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = CoralHero,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(StudioBorderSoft)
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable(enabled = !cloudUser.isSyncing) {
                                            GameSoundEngine.playButtonClick()
                                            showDeleteAccountConfirm = true
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("settings_delete_account_button"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteForever,
                                            contentDescription = "Delete Account",
                                            tint = CoralTextDark,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (cloudUser.isSyncing) "Deleting account..." else "Delete account & cloud data",
                                            fontFamily = DisplayFont,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CoralTextDark
                                        )
                                    }
                                    if (cloudUser.isSyncing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = CoralTextDark
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = CoralTextDark,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable(enabled = !cloudUser.isSyncing) {
                                            GameSoundEngine.playButtonClick()
                                            onGoogleSignIn()
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("settings_google_signin_button"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (cloudUser.isSyncing) "Signing in..." else "Sign in with Google",
                                        fontFamily = DisplayFont,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOnline) CoralHero else InkMuted
                                    )
                                    if (cloudUser.isSyncing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = CoralHero
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = if (isOnline) CoralHero else InkMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 4: PROFILE & PROGRESS
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PROFILE & PROGRESS",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = InkMuted,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = StudioSurfaceWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                    ) {
                        Column {
                            SettingsActionRow(
                                title = "Profile, Name & Photo",
                                valueText = profile.name,
                                valueColor = VioletText,
                                showDivider = true,
                                onClick = onEditProfile
                            )
                            SettingsActionRow(
                                title = "Reset all local progress",
                                valueText = "Reset",
                                valueColor = CoralHero,
                                showDivider = false,
                                onClick = { showResetConfirm = true }
                            )
                        }
                    }
                }
            }

            // Section 5: PRIVACY & LEGAL
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PRIVACY & LEGAL",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = InkMuted,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = StudioSurfaceWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                    ) {
                        Column {
                            SettingsActionRow(
                                title = "Privacy Policy",
                                valueText = "View",
                                valueColor = VioletText,
                                showDivider = true,
                                onClick = { showPrivacyPolicy = true }
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "App version",
                                    fontFamily = DisplayFont,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "v2.5.1",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            containerColor = StudioSurfaceWhite,
            title = {
                Text("Sign Out?", fontWeight = FontWeight.Black, color = InkPrimary)
            },
            text = {
                Text(
                    "Your cloud stats stay safely saved to your Google account, and you'll switch back to Guest Practice Mode on this device.",
                    color = InkSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutConfirm = false
                        onGoogleSignOut()
                    }
                ) {
                    Text("Sign Out", color = CoralHero, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text("Cancel", color = InkSecondary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = StudioSurfaceWhite,
            title = {
                Text("Reset All Progress?", fontWeight = FontWeight.Black, color = InkPrimary)
            },
            text = {
                Text(
                    "This will reset your Arena Rank, XP, match history, and game high scores back to Rank 1 (Bronze I).",
                    color = InkSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                        onBack()
                    }
                ) {
                    Text("Reset Everything", color = CoralHero, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = InkSecondary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showDeleteAccountConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountConfirm = false },
            containerColor = StudioSurfaceWhite,
            title = {
                Text("Delete Account Permanently?", fontWeight = FontWeight.Black, color = CoralTextDark)
            },
            text = {
                Text(
                    "This permanently deletes your Mind Rush Firebase account, cloud profile, match history, and resets all progress on this device. This action cannot be undone.",
                    color = InkSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteAccountConfirm = false
                        onDeleteAccount()
                    },
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("Delete Forever", color = CoralTextDark, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountConfirm = false }) {
                    Text("Cancel", color = InkSecondary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showPrivacyPolicy) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicy = false },
            containerColor = StudioSurfaceWhite,
            title = {
                Text("Mind Rush Privacy Policy", fontWeight = FontWeight.Black, color = InkPrimary)
            },
            text = {
                Column(
                    modifier = Modifier
                        .height(340.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Effective Date: December 2026",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkMuted
                    )
                    Text(
                        text = "1. Local & Cloud Data\nIn Guest Mode, your game progress, high scores, and preferences stay strictly on your device. If you choose to Sign in with Google, Mind Rush stores your player name, Animal Grade, cognitive radar scores, XP, and match history in Google Firebase Cloud Firestore so your progress syncs across devices and supports Live 1v1 matches.",
                        fontSize = 12.5.sp,
                        color = InkSecondary,
                        lineHeight = 18.sp
                    )
                    Text(
                        text = "2. Advertising (Google AdMob)\nMind Rush uses Google Mobile Ads (AdMob) to show optional rewarded ads and periodic interstitial ads between matches. Google AdMob may collect device advertising identifiers and coarse diagnostic data to deliver and measure ads in accordance with Google's Privacy Policy.",
                        fontSize = 12.5.sp,
                        color = InkSecondary,
                        lineHeight = 18.sp
                    )
                    Text(
                        text = "3. Account & Data Deletion\nYou can permanently delete your account and all associated cloud & local data at any time from Settings → Account → Delete account & cloud data. You may also request data deletion by emailing support.",
                        fontSize = 12.5.sp,
                        color = InkSecondary,
                        lineHeight = 18.sp
                    )
                    Text(
                        text = "4. Contact\nFor privacy questions or support requests, contact: itxarshman@gmail.com",
                        fontSize = 12.5.sp,
                        color = InkSecondary,
                        lineHeight = 18.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showPrivacyPolicy = false },
                    modifier = Modifier.testTag("close_privacy_policy_button")
                ) {
                    Text("Close", color = VioletText, fontWeight = FontWeight.Black)
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    showDivider: Boolean
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    GameSoundEngine.playButtonClick()
                    onToggle()
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkMuted
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = {
                    GameSoundEngine.playButtonClick()
                    onToggle()
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = CoralHero,
                    uncheckedTrackColor = StudioBorderSoft
                )
            )
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(StudioBorderSoft)
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    valueText: String,
    valueColor: Color,
    showDivider: Boolean,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .wrapContentHeight()
                .clickable {
                    GameSoundEngine.playButtonClick()
                    onClick()
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontFamily = DisplayFont,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (valueColor == CoralHero) CoralHero else InkPrimary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = valueText,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = valueColor
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = InkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(StudioBorderSoft)
            )
        }
    }
}

// ============================================================================
// CUSTOM MIX SETUP (WORKING SKILL FOCUS + CHALLENGER PACE)
// ============================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomMixScreen(
    profile: PlayerProfileEntity,
    onBack: () -> Unit,
    onStartCustomMix: (focusAxis: CognitiveAxis?, pace: ChallengerPace) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var selectedAxisName by rememberSaveable { mutableStateOf<String?>(null) } // null = All 6 skills
    var selectedPaceIndex by rememberSaveable { mutableIntStateOf(ChallengerPace.BALANCED.ordinal) }

    val selectedAxis = selectedAxisName?.let { name -> CognitiveAxis.entries.firstOrNull { it.name == name } }
    val selectedPace = ChallengerPace.entries[selectedPaceIndex.coerceIn(0, ChallengerPace.entries.lastIndex)]
    val playerGrade = AnimalGrade.fromIndex(profile.gradeIndex)

    val axisOptions: List<Pair<CognitiveAxis?, String>> = listOf(null to "All 6 Skills") +
        CognitiveAxis.entries.map { it to "${it.symbol} ${it.label}" }

    Box(
        modifier = modifier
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
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(5.dp, CircleShape)
                            .clip(CircleShape)
                            .background(StudioSurfaceWhite)
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                onBack()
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

                    Text(
                        text = "Custom Mix",
                        fontFamily = DisplayFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary
                    )

                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            // Skill Focus Picker
            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(
                        text = "BRAIN SKILL",
                        fontFamily = BodyFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkMuted,
                        letterSpacing = 0.9.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        axisOptions.forEach { (axis, label) ->
                            val isSelected = selectedAxis == axis
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        selectedAxisName = axis?.name
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) InverseSurfaceBg else StudioSurfaceWhite,
                                    modifier = Modifier.border(
                                        width = 1.dp,
                                        color = if (isSelected) InverseSurfaceBg else StudioBorderSoft,
                                        shape = RoundedCornerShape(50)
                                    )
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = BodyFont,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) InverseSurfaceContent else InkPrimary,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Challenger Pace Picker
            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(
                        text = "BOT SPEED",
                        fontFamily = BodyFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkMuted,
                        letterSpacing = 0.9.sp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        ChallengerPace.entries.forEach { pace ->
                            val isSelected = pace == selectedPace
                            val badgeBg = when (pace) {
                                ChallengerPace.CHILL -> PastelLimeBg
                                ChallengerPace.BALANCED -> PastelLavenderBg
                                ChallengerPace.SHARP -> CoralSoftTint
                            }
                            val badgeText = when (pace) {
                                ChallengerPace.CHILL -> LimeTextDark
                                ChallengerPace.BALANCED -> VioletText
                                ChallengerPace.SHARP -> CoralTextDark
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) CoralSoftTint else StudioSurfaceWhite)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) CoralHero else StudioBorderSoft,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        selectedPaceIndex = pace.ordinal
                                    }
                                    .padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = pace.label,
                                        fontFamily = DisplayFont,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = pace.subtitle,
                                        fontFamily = BodyFont,
                                        fontSize = 11.5.sp,
                                        color = InkSecondary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) CoralHero else badgeBg
                                ) {
                                    Text(
                                        text = if (isSelected) "Selected" else "G${(playerGrade.gradeIndex + pace.gradeOffset).coerceIn(0, 24)}",
                                        fontFamily = TelemetryMonoFont,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else badgeText,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Match Format Summary
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoomRuleTile(label = "ROUNDS", value = "3", modifier = Modifier.weight(1f))
                    RoomRuleTile(label = "TIMER", value = "20s", modifier = Modifier.weight(1f))
                    RoomRuleTile(
                        label = "FOCUS",
                        value = selectedAxis?.let { "${it.symbol} ${it.label}" } ?: "All 6",
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }

            item {
                Tactile3DButton(
                    onClick = { onStartCustomMix(selectedAxis, selectedPace) },
                    faceColor = CoralHero,
                    lipColor = CoralHeroDark,
                    cornerRadius = 24.dp,
                    depth = 4.dp,
                    pulseIdle = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Play Custom Mix",
                        fontFamily = DisplayFont,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun RoomRuleTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(StudioSurfaceSoft)
            .border(1.dp, StudioBorderSoft, RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Black,
            color = InkMuted
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            color = InkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
