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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.mindrush.data.MindRushRepository
import me.mindrush.data.local.BattleHistoryEntity
import me.mindrush.data.local.DailyActivityEntity
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.model.AnimalGrade
import me.mindrush.model.CognitiveAxis
import me.mindrush.model.CognitiveRadarScores
import me.mindrush.model.LeagueTier
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.AnimalGradeCrest
import me.mindrush.ui.components.HexRadarChart
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroCardBrush
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.CoralTextDark
import me.mindrush.ui.theme.GoldLeagueCardBrush
import me.mindrush.ui.theme.HeartsShopCardBrush
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.LimeSoftPill
import me.mindrush.ui.theme.LimeTextDark
import me.mindrush.ui.theme.LimeVolt
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.MemoryVioletDark
import me.mindrush.ui.theme.MemoryVioletTint
import me.mindrush.ui.theme.PastelLavenderBg
import me.mindrush.ui.theme.PastelLemonBg
import me.mindrush.ui.theme.PastelLimeBg
import me.mindrush.ui.theme.PastelPeachBg
import me.mindrush.ui.theme.PastelSkyBg
import me.mindrush.ui.theme.SkyPrimary
import me.mindrush.ui.theme.StudioBorderSoft
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TopHeaderWashBrush
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.TrophyGoldDark
import kotlin.math.roundToInt

// ============================================================================
// SCREEN #12 · LEAGUES AND RANKS
// ============================================================================
private data class DivisionStandingEntry(
    val rank: Int,
    val name: String,
    val subtitle: String,
    val rp: Int,
    val badgeBg: Color,
    val isPlayer: Boolean = false
)

@Composable
fun LeaguesAndRanksScreen(
    profile: PlayerProfileEntity,
    recentMatches: List<BattleHistoryEntity>,
    onStartQuickBattle: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = League, 1 = All Tiers, 2 = Match History
    val currentTier = LeagueTier.fromRating(profile.rating)
    val currentGrade = AnimalGrade.fromIndex(profile.gradeIndex)
    val leagueCode = currentTier.code

    val playerRp = profile.rating.coerceAtLeast(800)
    val standings = remember(playerRp, profile.name, currentGrade) {
        val raw = listOf(
            Triple("Sora", "JP · Owl", (playerRp + 190).coerceAtLeast(1250)),
            Triple("Mina", "KR · Fox", (playerRp + 115).coerceAtLeast(1180)),
            Triple("Leo", "BR · Eagle", (playerRp + 45).coerceAtLeast(1110)),
            Triple(profile.name, "You · ${currentGrade.animalName}", playerRp),
            Triple("Noor", "AE · Dolphin", (playerRp - 35).coerceAtLeast(780)),
            Triple("Kaito", "JP · Raven", (playerRp - 80).coerceAtLeast(740)),
            Triple("Elena", "ES · Horse", (playerRp - 135).coerceAtLeast(700)),
            Triple("Zayd", "PK · Lion", (playerRp - 190).coerceAtLeast(660))
        ).sortedByDescending { it.third }

        val palette = listOf(
            Color(0xFFFFE9A8),
            Color(0xFFE5DCFA),
            Color(0xFFFDD9CC),
            Color(0xFFE8532F),
            Color(0xFFD8F0F7),
            Color(0xFFEEF6C2),
            Color(0xFFFFD3E1),
            Color(0xFFF1ECFC)
        )
        raw.mapIndexed { index, triple ->
            val isYou = triple.first == profile.name && triple.second.startsWith("You")
            DivisionStandingEntry(
                rank = index + 1,
                name = if (isYou) "You (${profile.name})" else triple.first,
                subtitle = triple.second,
                rp = triple.third,
                badgeBg = if (isYou) CoralHero else palette[index % palette.size],
                isPlayer = isYou
            )
        }
    }

    val nextTier = LeagueTier.entries.getOrNull(currentTier.ordinal + 1)
    val tierStartRp = currentTier.minRating
    val tierTargetRp = nextTier?.minRating ?: 2400
    val tierProgress = ((playerRp - tierStartRp).toFloat() / (tierTargetRp - tierStartRp).coerceAtLeast(1)).coerceIn(0.08f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioSurfaceWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row (#12 Ranks)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ranks",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = InkPrimary,
                        letterSpacing = (-0.6).sp
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StudioSurfaceWhite,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "Offline AI Division",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Gold Gradient League Hero Card (exact match to HTML #12)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(30.dp), ambientColor = TrophyGold.copy(alpha = 0.35f), spotColor = TrophyGold.copy(alpha = 0.35f))
                        .clip(RoundedCornerShape(30.dp))
                        .background(GoldLeagueCardBrush)
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "YOUR LEAGUE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TrophyGoldDark,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "League $leagueCode · ${currentTier.title}",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkPrimary,
                                    letterSpacing = (-0.5).sp
                                )
                            }
                            AnimalGradeCrest(
                                grade = currentGrade,
                                size = 50.dp
                            )
                        }

                        // 5 League Tier Badges (D, C, B, A, S)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("D", "C", "B", "A", "S").forEach { code ->
                                val isCurrent = code == leagueCode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isCurrent) InkPrimary
                                            else StudioSurfaceWhite.copy(alpha = 0.55f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = code,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isCurrent) Color(0xFFFFE9A8) else Color(0xFF4A4020)
                                    )
                                }
                            }
                        }

                        // RP Progress bar inside Gold League card
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(StudioSurfaceWhite.copy(alpha = 0.55f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(tierProgress)
                                        .clip(RoundedCornerShape(50))
                                        .background(InkPrimary)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$playerRp / $tierTargetRp RP",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF5A4010)
                                )
                                val remaining = (tierTargetRp - playerRp).coerceAtLeast(0)
                                Text(
                                    text = if (nextTier != null && remaining > 0) {
                                        "$remaining RP to League ${nextTier.code}"
                                    } else {
                                        "Master League Apex"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Segmented Toggle Pill (League / All Tiers / Recent Matches)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(StudioSurfaceSoft)
                        .padding(4.dp)
                ) {
                    val tabs = listOf("League", "All Tiers", "Recent Matches")
                    tabs.forEachIndexed { idx, label ->
                        val active = selectedSubTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) StudioSurfaceWhite else Color.Transparent)
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    selectedSubTab = idx
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Black else FontWeight.ExtraBold,
                                color = if (active) InkPrimary else InkMuted
                            )
                        }
                    }
                }
            }

            when (selectedSubTab) {
                0 -> {
                    items(standings, key = { it.name }) { entry ->
                        val rowBg = if (entry.isPlayer) CoralSoftTint else StudioSurfaceWhite
                        val rowBorder = if (entry.isPlayer) CoralHero else StudioBorderSoft
                        val borderWidth = if (entry.isPlayer) 2.dp else 1.5.dp

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(rowBg)
                                .border(borderWidth, rowBorder, RoundedCornerShape(20.dp))
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "${entry.rank}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = when (entry.rank) {
                                    1 -> Color(0xFFD99416)
                                    2 -> Color(0xFF7B7691)
                                    3 -> Color(0xFFB86B35)
                                    else -> if (entry.isPlayer) CoralHero else InkMuted
                                },
                                modifier = Modifier.width(24.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(entry.badgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (entry.rank == 1) Icons.Filled.EmojiEvents else Icons.Filled.Psychology,
                                    contentDescription = null,
                                    tint = if (entry.isPlayer) Color.White else InkPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entry.subtitle,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (entry.isPlayer) CoralTextDark else InkMuted
                                )
                            }

                            Text(
                                text = "${entry.rp} RP",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = if (entry.isPlayer) CoralHero else InkPrimary
                            )
                        }
                    }
                }

                1 -> {
                    val tiers = listOf(
                        Triple(LeagueTier.LEAGUE_S, "2,100+ RP • +45 coins per win", PastelLemonBg),
                        Triple(LeagueTier.LEAGUE_A, "1,750 – 2,099 RP • +30 coins per win", PastelLavenderBg),
                        Triple(LeagueTier.LEAGUE_B, "1,450 – 1,749 RP • +20 coins per win", PastelPeachBg),
                        Triple(LeagueTier.LEAGUE_C, "1,200 – 1,449 RP • +15 coins per win", PastelSkyBg),
                        Triple(LeagueTier.LEAGUE_D, "1,000 – 1,199 RP • +10 coins per win", PastelLimeBg)
                    )
                    items(tiers, key = { it.first.name }) { (div, desc, tint) ->
                        val isCurrent = div == currentTier
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (isCurrent) CoralSoftTint else StudioSurfaceWhite)
                                .border(
                                    if (isCurrent) 2.dp else 1.5.dp,
                                    if (isCurrent) CoralHero else StudioBorderSoft,
                                    RoundedCornerShape(22.dp)
                                )
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(tint),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = div.code,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkPrimary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "League ${div.code} · ${div.title}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkPrimary
                                )
                                Text(
                                    text = desc,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkSecondary
                                )
                            }
                            if (isCurrent) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CoralHero
                                ) {
                                    Text(
                                        text = "CURRENT",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    if (recentMatches.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(StudioSurfaceSoft)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "No ranked matches played yet",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Play a Quick Battle to climb League $leagueCode and earn RP.",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkSecondary
                                )
                            }
                        }
                    } else {
                        items(recentMatches.take(10), key = { it.id }) { match ->
                            val won = match.outcome == "WIN"
                            val draw = match.outcome == "DRAW"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(StudioSurfaceWhite)
                                    .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = when {
                                            won -> PastelLimeBg
                                            draw -> PastelLemonBg
                                            else -> CoralSoftTint
                                        }
                                    ) {
                                        Text(
                                            text = match.outcome,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = when {
                                                won -> LimeTextDark
                                                draw -> TrophyGoldDark
                                                else -> CoralHero
                                            },
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "vs ${match.rivalName}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Black,
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "${match.playerTotalScore} – ${match.rivalTotalScore} pts",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkMuted
                                        )
                                    }
                                }
                                Text(
                                    text = if (match.ratingDelta >= 0) "+${match.ratingDelta} RP" else "${match.ratingDelta} RP",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (match.ratingDelta >= 0) LimeTextDark else CoralHero
                                )
                            }
                        }
                    }
                }
            }

            item {
                Tactile3DButton(
                    onClick = onStartQuickBattle,
                    faceColor = CoralHero,
                    lipColor = CoralHeroDark,
                    cornerRadius = 26.dp,
                    depth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = "Play Ranked Battle",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    }
}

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
        Triple(CognitiveAxis.SPEED, toDisplay100(radar.speed), Triple(Color(0xFF2FA8D8), Color(0xFFDDF2FA), Color(0xFF145A78))),
        Triple(CognitiveAxis.JUDGMENT, toDisplay100(radar.judgment), Triple(Color(0xFFE8532F), Color(0xFFFDD9CC), Color(0xFFB33819))),
        Triple(CognitiveAxis.CALCULATION, toDisplay100(radar.calculation), Triple(Color(0xFFD99416), Color(0xFFFFF0B8), Color(0xFF8A5D0A))),
        Triple(CognitiveAxis.ACCURACY, toDisplay100(radar.accuracy), Triple(Color(0xFF7CB82F), Color(0xFFEEF6C2), Color(0xFF3C6A0E))),
        Triple(CognitiveAxis.OBSERVATION, toDisplay100(radar.observation), Triple(Color(0xFF8E73E8), Color(0xFFE5DCFA), Color(0xFF5339B0))),
        Triple(CognitiveAxis.MEMORY, toDisplay100(radar.memory), Triple(Color(0xFFD84E8A), Color(0xFFFFD3E1), Color(0xFF932757)))
    )
    val weakestAxis = axesData.minByOrNull { it.second }?.first ?: CognitiveAxis.OBSERVATION

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioSurfaceWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            .size(44.dp)
                            .shadow(6.dp, CircleShape)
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
                        text = "Brain radar",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = InkPrimary
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = LimeSoftPill
                    ) {
                        Text(
                            text = "Avg $avgScore100",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = LimeTextDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Segmented Compare Toggle (Baseline / Current / Next Target)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(StudioSurfaceWhite.copy(alpha = 0.72f))
                        .padding(3.dp)
                ) {
                    val modes = listOf("Baseline", "Current", "Next Target")
                    modes.forEachIndexed { idx, title ->
                        val active = selectedCompareMode == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (active) InkPrimary else Color.Transparent)
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    selectedCompareMode = idx
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = if (active) Color.White else InkSecondary
                            )
                        }
                    }
                }
            }

            // Center 256dp 6-Axis Radar Chart
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    HexRadarChart(
                        playerScores = radar,
                        rivalScores = comparisonScores,
                        modifier = Modifier.size(256.dp)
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
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(StudioSurfaceWhite)
                        .border(
                            if (isLowest) 2.dp else 1.5.dp,
                            if (isLowest) CoralHero else StudioBorderSoft,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            onTrainAxis(axis)
                        }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(barColor)
                    )
                    Text(
                        text = axis.label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = InkPrimary,
                        modifier = Modifier.width(86.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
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
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = pillText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "$score100",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = InkPrimary,
                        modifier = Modifier.width(28.dp)
                    )
                }
            }

            // Bottom Coral 3D CTA: "Train <WeakestSkill> (lowest)"
            item {
                Tactile3DButton(
                    onClick = { onTrainAxis(weakestAxis) },
                    faceColor = CoralHero,
                    lipColor = CoralHeroDark,
                    cornerRadius = 26.dp,
                    depth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = "Train ${weakestAxis.label} (lowest)",
                        fontSize = 15.sp,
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
            .background(StudioSurfaceWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            .size(44.dp)
                            .shadow(6.dp, CircleShape)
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
                        text = "Animal grades",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = InkPrimary
                    )

                    Spacer(modifier = Modifier.size(44.dp))
                }
            }

            // Coral Gradient Current Grade Hero Card (exact match to HTML #11)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(18.dp, RoundedCornerShape(30.dp), ambientColor = CoralHero.copy(alpha = 0.35f), spotColor = CoralHero.copy(alpha = 0.35f))
                        .clip(RoundedCornerShape(30.dp))
                        .background(CoralHeroCardBrush)
                        .padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 84dp white circular grade badge
                        Surface(
                            shape = CircleShape,
                            color = StudioSurfaceWhite,
                            shadowElevation = 10.dp,
                            modifier = Modifier.size(84.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "GRADE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CoralTextDark,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "${currentGrade.gradeIndex}",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkPrimary
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "CURRENT GRADE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF7A2410),
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = currentGrade.animalName,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = InkPrimary,
                                letterSpacing = (-0.5).sp
                            )
                            Text(
                                text = currentGrade.tierTitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5A1F10)
                            )

                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(StudioSurfaceWhite.copy(alpha = 0.45f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(xpProgressFraction)
                                        .clip(RoundedCornerShape(50))
                                        .background(InkPrimary)
                                )
                            }
                            Text(
                                text = if (nextGrade != null) {
                                    "${profile.experience} / ${nextGrade.requiredExp} XP to ${nextGrade.animalName}"
                                } else {
                                    "${profile.experience} XP • Max Grade Reached"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF5A1F10)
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
                        .clip(RoundedCornerShape(24.dp))
                        .background(InkPrimary)
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            onStartRankUpExam()
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(LimeVolt),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Grade Promotion Exam",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = if (nextGrade != null) {
                                "Score ${nextGrade.examTargetTotalScore}+ in 3 rounds to unlock ${nextGrade.animalName}"
                            } else {
                                "Apex Grade 24 Phoenix Mastered"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CoralHero
                    ) {
                        Text(
                            text = "Challenge",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Tier filter pills
            item {
                val tierLabels = listOf(
                    -1 to "All 25",
                    4 to "Mythic (G20–24)",
                    3 to "Apex (G15–19)",
                    2 to "Predator (G10–14)",
                    1 to "Agile (G5–9)",
                    0 to "Fledgling (G0–4)"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tierLabels.forEach { (tierIdx, label) ->
                        val active = selectedTierFilter == tierIdx
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) InkPrimary else StudioSurfaceSoft,
                            modifier = Modifier.clickable {
                                GameSoundEngine.playButtonClick()
                                selectedTierFilter = tierIdx
                            }
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (active) Color.White else InkSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Vertical Milestone Roadmap from Grade 24 down to Grade 0 (HTML Screen #11)
            val displayedGrades = AnimalGrade.entries
                .sortedByDescending { it.gradeIndex }
                .filter { selectedTierFilter == -1 || (it.gradeIndex / 5) == selectedTierFilter }

            items(displayedGrades, key = { it.name }) { grade ->
                val isCurrent = grade == currentGrade
                val isUnlocked = grade.gradeIndex <= currentGrade.gradeIndex
                val isNext = grade.gradeIndex == currentGrade.gradeIndex + 1

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left milestone circle badge
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrent -> CoralHero
                                    isUnlocked -> LimeSoftPill
                                    else -> StudioSurfaceSoft
                                }
                            )
                            .border(
                                width = if (isCurrent) 0.dp else 1.5.dp,
                                color = if (isUnlocked) Color(0xFFC5DC78) else StudioBorderSoft,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isCurrent -> Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            isUnlocked -> Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = LimeTextDark,
                                modifier = Modifier.size(20.dp)
                            )
                            else -> Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = InkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Right Milestone Card
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isCurrent) CoralSoftTint else StudioSurfaceWhite)
                            .border(
                                width = if (isCurrent) 2.dp else 1.5.dp,
                                color = if (isCurrent) CoralHero else StudioBorderSoft,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnimalGradeCrest(grade = grade, size = 44.dp)

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Grade ${grade.gradeIndex} · ${grade.animalName}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isUnlocked || isNext) InkPrimary else InkMuted
                            )
                            Text(
                                text = "${grade.tierTitle} · ${grade.requiredExp} XP",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) CoralTextDark else InkMuted
                            )
                        }

                        when {
                            isCurrent -> Surface(
                                shape = RoundedCornerShape(50),
                                color = CoralHero
                            ) {
                                Text(
                                    text = "CURRENT",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            isNext -> Surface(
                                shape = RoundedCornerShape(50),
                                color = MemoryVioletTint
                            ) {
                                Text(
                                    text = "NEXT",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MemoryVioletDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            isUnlocked -> Text(
                                text = "Cleared",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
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
            .background(StudioSurfaceWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
                            .size(44.dp)
                            .shadow(6.dp, CircleShape)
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
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .shadow(6.dp, CircleShape)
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
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "BRAIN POWER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = InkSecondary,
                        letterSpacing = 1.4.sp
                    )
                    Text(
                        text = "You reached $goalPct% of your weekly goal",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = InkPrimary,
                        lineHeight = 31.sp,
                        letterSpacing = (-0.6).sp
                    )
                }
            }

            // Semi-circular Gauge + 3 Top Skill Progress Rings (matches HTML #6)
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = StudioSurfaceWhite,
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(28.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Semi-circular Arc Gauge
                        Box(
                            modifier = Modifier
                                .width(220.dp)
                                .height(125.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 16.dp.toPx()
                                val arcSize = Size(size.width - strokePx, (size.height - strokePx / 2f) * 1.85f)
                                val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                                drawArc(
                                    color = Color(0xFFECE8F5),
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = MemoryViolet,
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
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "$weeklySessionsPlayed / $weeklyTargetSessions sessions",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkMuted
                                )
                            }
                        }

                        // 3 Skill Rings (Speed, Memory, Logic/Calculation)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MiniSkillRingItem(score = toDisplay100(profile.speedScore), label = "Speed", color = CoralHero)
                            MiniSkillRingItem(score = toDisplay100(profile.memoryScore), label = "Memory", color = MemoryViolet)
                            MiniSkillRingItem(score = toDisplay100(profile.calculationScore), label = "Logic", color = SkyPrimary)
                        }
                    }
                }
            }

            // "This week" Vertical Pill Bar Chart (matches HTML #6)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "This week",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = InkPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LimeSoftPill
                        ) {
                            Text(
                                text = "+${expByDay.sum()} XP This Week",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = LimeTextDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = StudioSurfaceSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val maxExp = (expByDay.maxOrNull() ?: 1).coerceAtLeast(100)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            dayLabels.forEachIndexed { idx, label ->
                                val isToday = idx == todayDow
                                val dayExp = expByDay[idx]
                                val frac = (dayExp.toFloat() / maxExp).coerceIn(0.16f, 1f)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (isToday) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = InkPrimary
                                        ) {
                                            Text(
                                                text = "+$dayExp",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.height(18.dp))
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(24.dp)
                                            .height(110.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color(0xFFE7E2F3)),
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
                                                        else -> Color(0xFFD5CEEA)
                                                    }
                                                )
                                        )
                                    }

                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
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
                    cornerRadius = 26.dp,
                    depth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = "Open Full 6-Axis Brain Radar",
                        fontSize = 15.sp,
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
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 6.dp.toPx()
                drawCircle(
                    color = Color(0xFFECE8F5),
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
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = InkPrimary
            )
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = InkSecondary
        )
    }
}

// ============================================================================
// SCREEN #14 · SHOP (DEDICATED HEARTS & COINS SUPPLY SCREEN)
// ============================================================================
@Composable
fun ShopSupplyScreen(
    profile: PlayerProfileEntity,
    nextHeartSec: Long,
    dailySupplyClaimedToday: Boolean,
    onBack: () -> Unit,
    onRefillWithCoins: () -> Unit,
    onClaimDailySupply: () -> Unit,
    onStartDailyChallenge: () -> Unit,
    onStartPracticeBattle: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val (todayEpoch, _) = remember { MindRushRepository.currentLocalDayEpochAndWeekday() }
    val dailyCompletedToday = profile.lastDailySeedDay == todayEpoch

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioSurfaceWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar matching HTML #14
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .shadow(6.dp, CircleShape)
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
                            text = "Shop",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = InkPrimary,
                            letterSpacing = (-0.6).sp
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StudioSurfaceWhite,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = null,
                                tint = TrophyGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${profile.coins}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = InkPrimary
                            )
                        }
                    }
                }
            }

            // Pink-Lavender Gradient HEARTS Card (exact match to HTML #14)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(HeartsShopCardBrush)
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "HEARTS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF8A2757),
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "${profile.hearts} / ${profile.maxHearts} full",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkPrimary
                                )
                            }

                            // 5 Heart Icons
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (i in 0 until profile.maxHearts) {
                                    val filled = i < profile.hearts
                                    Icon(
                                        imageVector = if (filled) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = null,
                                        tint = if (filled) CoralHero else CoralHero.copy(alpha = 0.35f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (profile.hearts >= profile.maxHearts) {
                                "All arena hearts charged • Ready for ranked battles"
                            } else {
                                val mins = nextHeartSec / 60
                                val secs = nextHeartSec % 60
                                "Next heart in %d:%02d • Recharges every 15m".format(mins, secs)
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6B3A5B)
                        )

                        // Two action buttons inside Hearts card (Daily Bonus Free + Refill 15 Coins)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val canClaimFree = !dailySupplyClaimedToday
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (canClaimFree) StudioSurfaceWhite else StudioSurfaceWhite.copy(alpha = 0.55f))
                                    .clickable(enabled = canClaimFree) {
                                        GameSoundEngine.playButtonClick()
                                        onClaimDailySupply()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (dailySupplyClaimedToday) "Daily Claimed ✓" else "Daily Bonus · Free",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (canClaimFree) InkPrimary else InkMuted
                                )
                            }

                            val canRefillCoins = profile.hearts < profile.maxHearts && profile.coins >= 15
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (canRefillCoins) InkPrimary else InkPrimary.copy(alpha = 0.40f))
                                    .clickable(enabled = canRefillCoins) {
                                        GameSoundEngine.playButtonClick()
                                        onRefillWithCoins()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Full Refill · 15 coins",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Earn Coins & Free Modes Section (100% honest offline gameplay economy)
            item {
                Text(
                    text = "Earn Coins & Free Arena Modes",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = InkPrimary
                )
            }

            item {
                ShopRewardActionCard(
                    badgeBg = PastelLemonBg,
                    title = "Daily Workout Challenge",
                    subtitle = if (dailyCompletedToday) {
                        "Completed today • Come back tomorrow for bonus coins"
                    } else {
                        "Complete 3 curated rounds • Costs 0 hearts"
                    },
                    pillText = if (dailyCompletedToday) "Play Again" else "+15 coins",
                    pillBg = if (dailyCompletedToday) PastelLimeBg else CoralHero,
                    pillTextColor = if (dailyCompletedToday) LimeTextDark else Color.White,
                    onClick = onStartDailyChallenge
                )
            }

            item {
                ShopRewardActionCard(
                    badgeBg = PastelLavenderBg,
                    title = "Custom Practice Battle",
                    subtitle = "3-round AI match • Zero hearts consumed",
                    pillText = "Free Play",
                    pillBg = InkPrimary,
                    pillTextColor = Color.White,
                    onClick = onStartPracticeBattle
                )
            }

            item {
                val tierReward = LeagueTier.fromRating(profile.rating).winCoinReward
                ShopRewardActionCard(
                    badgeBg = PastelLimeBg,
                    title = "Ranked Victory Bounty",
                    subtitle = "Win 1v1 Quick Battles to earn +$tierReward coins, XP & League RP",
                    pillText = "+$tierReward coins",
                    pillBg = LimeSoftPill,
                    pillTextColor = LimeTextDark,
                    onClick = onBack
                )
            }
        }
    }
}

@Composable
private fun ShopRewardActionCard(
    badgeBg: Color,
    title: String,
    subtitle: String,
    pillText: String,
    pillBg: Color,
    pillTextColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(StudioSurfaceWhite)
            .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(22.dp))
            .clickable {
                GameSoundEngine.playButtonClick()
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = null,
                tint = InkPrimary,
                modifier = Modifier.size(26.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = InkPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = InkMuted
            )
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = pillBg
        ) {
            Text(
                text = pillText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = pillTextColor,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}

// ============================================================================
// SCREEN #22 · SETTINGS (DEDICATED FULL SCREEN)
// ============================================================================
@Composable
fun SettingsDetailScreen(
    profile: PlayerProfileEntity,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleColorblind: () -> Unit,
    onEditProfile: () -> Unit,
    onReplayTutorial: () -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var showResetConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioSurfaceWhite)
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
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar matching HTML #22
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .shadow(6.dp, CircleShape)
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
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = InkPrimary
                    )

                    Spacer(modifier = Modifier.size(44.dp))
                }
            }

            // Section 1: SOUND AND TOUCH
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "SOUND AND TOUCH",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = InkMuted,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = StudioSurfaceWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(22.dp))
                    ) {
                        Column {
                            SettingsToggleRow(
                                title = "Sound effects",
                                subtitle = "Marimba chimes, roulette ticks & victory fanfare",
                                checked = soundEnabled,
                                onToggle = onToggleSound,
                                showDivider = true
                            )
                            SettingsToggleRow(
                                title = "Haptics",
                                subtitle = "Tactile vibration feedback on taps and combos",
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PLAY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = InkMuted,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = StudioSurfaceWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(22.dp))
                    ) {
                        Column {
                            SettingsToggleRow(
                                title = "Colorblind-friendly colors",
                                subtitle = "Adds geometric shape symbols (● ▲ ■ ◆) to color tiles",
                                checked = profile.colorblindMode,
                                onToggle = onToggleColorblind,
                                showDivider = true
                            )
                            SettingsActionRow(
                                title = "How MindRush Works",
                                valueText = "Replay tour",
                                valueColor = InkMuted,
                                showDivider = false,
                                onClick = onReplayTutorial
                            )
                        }
                    }
                }
            }

            // Section 3: PROFILE & PROGRESS
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PROFILE & PROGRESS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = InkMuted,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = StudioSurfaceWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(22.dp))
                    ) {
                        Column {
                            SettingsActionRow(
                                title = "Player nickname",
                                valueText = "${profile.name} (${profile.country})",
                                valueColor = MemoryVioletDark,
                                showDivider = true,
                                onClick = onEditProfile
                            )
                            SettingsActionRow(
                                title = "Storage mode",
                                valueText = "Offline Room DB",
                                valueColor = LimeTextDark,
                                showDivider = true,
                                onClick = {}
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

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "MindRush v1.0.0 · 30 Brain Games · Offline Arena",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkMuted
                    )
                }
            }
        }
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
                    "This will reset your Animal Grade, League RP, match history, and 30-game high scores back to Grade 0 (Chicken).",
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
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
                    .background(Color(0xFFF2EFFA))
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
                .height(54.dp)
                .clickable {
                    GameSoundEngine.playButtonClick()
                    onClick()
                }
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (valueColor == CoralHero) CoralHero else InkPrimary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = valueText,
                    fontSize = 13.sp,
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
                    .background(Color(0xFFF2EFFA))
            )
        }
    }
}

// ============================================================================
// SCREEN #13 · CUSTOM BATTLE ROOM (OFFLINE ADAPTATION OF FRIEND ROOM)
// ============================================================================
@Composable
fun CustomBattleRoomScreen(
    profile: PlayerProfileEntity,
    onBack: () -> Unit,
    onStartCustomBattle: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var roomSeed by rememberSaveable { mutableStateOf("4829") }
    var selectedAiTierIndex by rememberSaveable { mutableIntStateOf(1) }
    var selectedCategoryLabel by rememberSaveable { mutableStateOf("Random mix") }

    val playerGrade = AnimalGrade.fromIndex(profile.gradeIndex)
    val aiRivals = listOf(
        Triple("Mina · Raven", "Agile AI · Balanced Pace", AnimalGrade.GRADE8),
        Triple("Sora · Owl", "Tactical AI · Adaptive", AnimalGrade.GRADE7),
        Triple("Kenji · Phoenix", "Grandmaster AI · Fast Combos", AnimalGrade.GRADE24)
    )
    val categories = listOf("Random mix", "Speed", "Judgment", "Calculation", "Accuracy", "Observation", "Memory")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioSurfaceWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar matching HTML #13
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .shadow(6.dp, CircleShape)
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
                        text = "Custom room",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = InkPrimary
                    )

                    Spacer(modifier = Modifier.size(44.dp))
                }
            }

            // Room Code / Seed Card (exact visual match to HTML #13)
            item {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = StudioSurfaceWhite,
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(30.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "ARENA SEED CODE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = InkMuted,
                            letterSpacing = 1.4.sp
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            roomSeed.forEach { ch ->
                                Box(
                                    modifier = Modifier
                                        .width(52.dp)
                                        .height(62.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(CoralSoftTint)
                                        .border(2.dp, Color(0xFFF5B59E), RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ch.toString(),
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Black,
                                        color = CoralHero
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StudioSurfaceSoft)
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        roomSeed = (1000..9999).random().toString()
                                    }
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Roll new seed",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkPrimary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(InkPrimary)
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        selectedAiTierIndex = (selectedAiTierIndex + 1) % aiRivals.size
                                    }
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Switch AI Rival",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Lobby Section (You · Host + AI Challenger)
            item {
                Text(
                    text = "LOBBY",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = InkMuted,
                    letterSpacing = 0.8.sp
                )
            }

            // Host Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CoralSoftTint)
                        .border(2.dp, CoralHero, RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimalGradeCrest(grade = playerGrade, size = 44.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${profile.name} · Host",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = InkPrimary
                        )
                        Text(
                            text = "${playerGrade.animalName} · Grade ${playerGrade.gradeIndex}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoralTextDark
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = LimeSoftPill
                    ) {
                        Text(
                            text = "Ready",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = LimeTextDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // AI Challenger Card
            item {
                val (rivalTitle, rivalDesc, rivalGrade) = aiRivals[selectedAiTierIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(StudioSurfaceWhite)
                        .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(20.dp))
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            selectedAiTierIndex = (selectedAiTierIndex + 1) % aiRivals.size
                        }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimalGradeCrest(grade = rivalGrade, size = 44.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rivalTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = InkPrimary
                        )
                        Text(
                            text = "$rivalDesc (Tap to change)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = LimeSoftPill
                    ) {
                        Text(
                            text = "Ready",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = LimeTextDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Room Rules Pills (3 Rounds / 20s Timer / Category)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoomRuleTile(label = "ROUNDS", value = "3", modifier = Modifier.weight(1f))
                    RoomRuleTile(label = "TIMER", value = "20s", modifier = Modifier.weight(1f))
                    RoomRuleTile(
                        label = "GAMES",
                        value = selectedCategoryLabel,
                        modifier = Modifier
                            .weight(1.3f)
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                val nextIdx = (categories.indexOf(selectedCategoryLabel) + 1) % categories.size
                                selectedCategoryLabel = categories[nextIdx]
                            }
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Casual room · no hearts used",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkMuted
                    )
                    Tactile3DButton(
                        onClick = onStartCustomBattle,
                        faceColor = CoralHero,
                        lipColor = CoralHeroDark,
                        cornerRadius = 30.dp,
                        depth = 4.dp,
                        pulseIdle = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                    ) {
                        Text(
                            text = "Start battle",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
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
            .clip(RoundedCornerShape(16.dp))
            .background(StudioSurfaceSoft)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            color = InkMuted
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            color = InkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
