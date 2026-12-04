package me.mindrush.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.mindrush.data.local.GameRecordEntity
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.model.AnimalGrade
import me.mindrush.model.CognitiveRadarScores
import me.mindrush.model.MiniGameType
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.AnimalGradeCrest
import me.mindrush.ui.theme.AvatarSwatchColors
import me.mindrush.ui.theme.BodyFont
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.CoralTextDark
import me.mindrush.ui.theme.DisplayFont
import me.mindrush.ui.theme.GoldLeagueCardBrush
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
import me.mindrush.ui.theme.PastelLemonBg
import me.mindrush.ui.theme.PastelLimeBg
import me.mindrush.ui.theme.PastelPeachBg
import me.mindrush.ui.theme.PastelSkyBg
import me.mindrush.ui.theme.SkyPrimaryDark
import me.mindrush.ui.theme.StudioBorderSoft
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import me.mindrush.ui.theme.TopHeaderWashBrush
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.TrophyGoldDark
import me.mindrush.ui.theme.avatarBrushForIndex
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt

/**
 * Screen #21 · Profile from Brain Wars Redesign HTML:
 * Top warm cream-to-lavender header wash, "Profile" title + top-right 48dp rounded-square
 * Settings button, centered 96dp purple gradient avatar circle, Player Name (26sp Black),
 * "<Country> · <Animal> · Grade <N>" subtitle, Gold gradient League & Rating banner (72dp),
 * Cloud Account & Google Sign-In Sync Card,
 * 3 pastel stat tiles in a row (Matches in #F1ECFC, Win rate in #EEF6C2, Best streak in #FFF0E9),
 * and navigation link cards (60dp height, 22dp radius).
 */
@Composable
fun ProfileAndGradesTab(
    profile: PlayerProfileEntity,
    gameRecords: Map<Int, GameRecordEntity>,
    viewModel: me.mindrush.ui.viewmodel.MindRushViewModel,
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
    val context = LocalContext.current
    val cloudUser by viewModel.cloudUserState.collectAsStateWithLifecycle()
    val unlockedIds by viewModel.unlockedGameIdsState.collectAsStateWithLifecycle()

    val currentGrade = AnimalGrade.fromIndex(profile.gradeIndex)
    val nextGrade = AnimalGrade.entries.getOrNull(currentGrade.gradeIndex + 1)
    val totalMatches = profile.wins + profile.losses + profile.draws
    val winRatePct = if (totalMatches > 0) {
        ((profile.wins.toFloat() / totalMatches.toFloat()) * 100f).roundToInt()
    } else 0

    val radar = CognitiveRadarScores(
        profile.speedScore, profile.judgmentScore, profile.calculationScore,
        profile.accuracyScore, profile.observationScore, profile.memoryScore
    )
    val avgRadar100 = if (radar.averageScore() <= 0) 0 else (radar.averageScore() / 10f).roundToInt().coerceIn(1, 100)
    val playedGamesCount = gameRecords.values.count { it.timesPlayed > 0 }
    val unlockedGamesCount = unlockedIds.size.coerceIn(12, MiniGameType.entries.size)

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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row: "Profile" + Edit button + 48dp rounded-square Settings button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Profile",
                        fontFamily = DisplayFont,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        letterSpacing = (-0.4).sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(8.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(StudioSurfaceWhite)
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
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(8.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(StudioSurfaceWhite)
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
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Centered Avatar (persisted swatch) + Name + "<Animal> · Grade <N>"
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .shadow(14.dp, CircleShape, ambientColor = MemoryViolet.copy(alpha = 0.35f), spotColor = MemoryViolet.copy(alpha = 0.35f))
                            .clip(CircleShape)
                            .background(avatarBrushForIndex(profile.avatarColorIndex))
                            .border(3.5.dp, StudioSurfaceWhite, CircleShape)
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                showEditIdentityDialog = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AnimalGradeCrest(grade = currentGrade, size = 56.dp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = profile.name,
                        fontFamily = DisplayFont,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        letterSpacing = (-0.4).sp
                    )
                    Text(
                        text = "${currentGrade.animalName} · Grade ${currentGrade.gradeIndex}",
                        fontFamily = BodyFont,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (cloudUser.isSignedIn) LimeSoftPill else Color(0xFFFFF4D6)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (cloudUser.isSignedIn) LimeTextDark else TrophyGoldDark)
                            )
                            Text(
                                text = if (cloudUser.isSignedIn) "Signed In · Live Ready" else "Guest · Practice Mode",
                                fontFamily = BodyFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (cloudUser.isSignedIn) LimeTextDark else TrophyGoldDark
                            )
                        }
                    }
                }
            }

            // Gold Gradient Animal Grade & XP Progress Banner
            item {
                val xpLabel = if (nextGrade != null) {
                    "${profile.experience} / ${nextGrade.requiredExp} XP"
                } else {
                    "${profile.experience} XP · Apex Grade"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 68.dp)
                        .wrapContentHeight()
                        .clip(RoundedCornerShape(22.dp))
                        .background(GoldLeagueCardBrush)
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            onOpenAnimalGrades()
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(StudioSurfaceWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = TrophyGold,
                            modifier = Modifier.size(23.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (nextGrade != null) {
                                "GRADE ${currentGrade.gradeIndex} · NEXT: ${nextGrade.animalName.uppercase()}"
                            } else {
                                "GRADE ${currentGrade.gradeIndex} · PHOENIX APEX"
                            },
                            fontFamily = BodyFont,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TrophyGoldDark,
                            letterSpacing = 0.7.sp
                        )
                        Text(
                            text = xpLabel,
                            fontFamily = TelemetryMonoFont,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = InkPrimary
                    ) {
                        Text(
                            text = "G${currentGrade.gradeIndex}",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFE9A8),
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Cloud Account & Google Sign-In Sync Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (cloudUser.isSignedIn) LimeSoftPill else StudioSurfaceWhite)
                        .border(
                            width = 1.5.dp,
                            color = if (cloudUser.isSignedIn) Color(0xFFB5D66B) else StudioBorderSoft,
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(StudioSurfaceWhite)
                                    .border(1.dp, StudioBorderSoft, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                GoogleGMarkIcon(modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (cloudUser.isSignedIn) {
                                        "Google Account"
                                    } else {
                                        "Guest Account"
                                    },
                                    fontFamily = DisplayFont,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = if (cloudUser.isSignedIn) {
                                        cloudUser.email ?: cloudUser.displayName ?: "Progress synced"
                                    } else {
                                        "Practice Mode · Sign in for Live 1v1 Matches"
                                    },
                                    fontFamily = BodyFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (cloudUser.isSignedIn) LimeTextDark else InkSecondary
                                )
                            }
                        }

                        if (!cloudUser.isSignedIn) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CoralHero,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        viewModel.signInWithGoogle(context)
                                    }
                                    .testTag("profile_google_signin_button")
                            ) {
                                Text(
                                    text = if (cloudUser.isSyncing) "Signing in..." else "Sign In",
                                    fontFamily = DisplayFont,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    if (cloudUser.isSignedIn) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StudioSurfaceWhite,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        viewModel.syncCloudNow()
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (cloudUser.isSyncing) "Syncing..." else "Sync Now",
                                        fontFamily = BodyFont,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CoralSoftTint,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        viewModel.signOutGoogle(context)
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Sign Out",
                                        fontFamily = BodyFont,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CoralHero
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3 Pastel Stat Tiles in a Row (Matches in #F1ECFC, Win rate in #EEF6C2, Best streak in #FFF0E9)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfilePastelStatTile(
                        value = "$totalMatches",
                        label = "Matches",
                        bgColor = MemoryVioletTint,
                        valueColor = MemoryVioletDeep,
                        labelColor = MemoryVioletDark,
                        modifier = Modifier.weight(1f)
                    )
                    ProfilePastelStatTile(
                        value = "$winRatePct%",
                        label = "Win rate",
                        bgColor = LimeSoftPill,
                        valueColor = Color(0xFF2E5409),
                        labelColor = LimeTextDark,
                        modifier = Modifier.weight(1f)
                    )
                    ProfilePastelStatTile(
                        value = "${profile.bestWinStreak}",
                        label = "Best streak",
                        bgColor = CoralSoftTint,
                        valueColor = Color(0xFFB33819),
                        labelColor = CoralTextDark,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Dedicated Sub-Screen Link Cards (exact match to HTML #21)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileNavigationLinkCard(
                        iconBg = PastelLavenderBg,
                        iconTint = MemoryVioletDark,
                        icon = Icons.Filled.Psychology,
                        title = "Brain radar",
                        subtitle = if (avgRadar100 > 0) "6 skills · Avg $avgRadar100" else "6 skills · Play to calibrate",
                        onClick = onOpenBrainRadar
                    )

                    ProfileNavigationLinkCard(
                        iconBg = PastelPeachBg,
                        iconTint = CoralHero,
                        icon = Icons.Filled.Star,
                        title = "Animal grades",
                        subtitle = "${currentGrade.animalName} · ${currentGrade.gradeIndex + 1} of 25 unlocked",
                        onClick = onOpenAnimalGrades
                    )

                    ProfileNavigationLinkCard(
                        iconBg = PastelSkyBg,
                        iconTint = SkyPrimaryDark,
                        icon = Icons.Filled.BarChart,
                        title = "Insights & weekly goal",
                        subtitle = "Weekly rhythm · 7-day activity chart",
                        onClick = onOpenInsights
                    )

                    ProfileNavigationLinkCard(
                        iconBg = PastelLimeBg,
                        iconTint = LimeTextDark,
                        icon = Icons.Filled.SportsEsports,
                        title = "Mini-Games Library",
                        subtitle = "$unlockedGamesCount / ${MiniGameType.entries.size} unlocked · $playedGamesCount played",
                        onClick = onOpenTrainingRecords
                    )

                    ProfileNavigationLinkCard(
                        iconBg = PastelLemonBg,
                        iconTint = TrophyGoldDark,
                        icon = Icons.Filled.History,
                        title = "Match History",
                        subtitle = "${profile.wins}W · ${profile.losses}L · ${profile.draws}D · ${profile.rating} RP",
                        onClick = onOpenMatchHistory
                    )
                }
            }

            // Top Mastered Games Strip (if the player has played any games)
            if (topMasteredGames.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "TOP PERSONAL RECORDS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = InkMuted,
                            letterSpacing = 0.9.sp
                        )
                        topMasteredGames.forEach { (game, record) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(StudioSurfaceSoft)
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        onOpenBriefing(game.originalId)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = game.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "${game.primaryAxis.label} · Played ${record.timesPlayed}×",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkSecondary
                                    )
                                }
                                Text(
                                    text = "Best ${record.bestScore}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CoralHero
                                )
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
            onDismiss = { showEditIdentityDialog = false },
            onSave = { newName, newColorIndex ->
                viewModel.updateIdentity(newName, newColorIndex, profile.colorblindMode)
                showEditIdentityDialog = false
            }
        )
    }
}

@Composable
private fun ProfilePastelStatTile(
    value: String,
    label: String,
    bgColor: Color,
    valueColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = TelemetryMonoFont,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
        Text(
            text = label,
            fontFamily = BodyFont,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfileNavigationLinkCard(
    iconBg: Color,
    iconTint: Color,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .wrapContentHeight()
            .clip(RoundedCornerShape(20.dp))
            .background(StudioSurfaceWhite)
            .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(20.dp))
            .clickable {
                GameSoundEngine.playButtonClick()
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = DisplayFont,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontFamily = BodyFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = InkMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun EditProfileIdentityDialog(
    initialName: String,
    initialAvatarColorIndex: Int,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var draftName by remember { mutableStateOf(initialName) }
    var draftColorIndex by remember { mutableIntStateOf(initialAvatarColorIndex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurfaceWhite,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Edit Profile",
                fontFamily = DisplayFont,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it.take(18) },
                    label = { Text("Nickname") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CoralHero,
                        unfocusedBorderColor = StudioBorderSoft
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "AVATAR COLOR",
                        fontFamily = BodyFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkMuted,
                        letterSpacing = 0.8.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarSwatchColors.forEachIndexed { idx, swatch ->
                            val selected = idx == draftColorIndex
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (selected) 3.dp else 1.5.dp,
                                        color = if (selected) InkPrimary else StudioBorderSoft,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        draftColorIndex = idx
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Selected color",
                                        tint = InkPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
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
