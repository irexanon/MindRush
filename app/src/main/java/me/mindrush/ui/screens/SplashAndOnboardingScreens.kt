package me.mindrush.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.mindrush.model.AnimalGrade
import me.mindrush.model.CognitiveRadarScores
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.AnimalGradeCrest
import me.mindrush.ui.components.CoralBrainHeroIllustration
import me.mindrush.ui.components.HexRadarChart
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.theme.AvatarSwatchColors
import me.mindrush.ui.theme.BodyFont
import me.mindrush.ui.theme.ColorblindAmber
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroBright
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.CoralHeroLight
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.DisplayFont
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.SkyPrimary
import me.mindrush.ui.theme.StudioBorderSoft
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TopHeaderWashBrush
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.WarmSplashBrush
import me.mindrush.ui.theme.avatarBrushForIndex

/**
 * Screen #15 · Splash from Brain Wars Redesign HTML:
 * Full-screen warm gradient (#FCEBC4 -> #F9D9D6 -> #DCCBF7),
 * 240dp dashed coral orbit ring surrounding a 176dp coral gradient medallion,
 * bold Nunito "MindRush" title + subtitle, and 3 coral loading dots at bottom.
 */
@Composable
fun MindRushSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logoScale = remember { Animatable(0.80f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoScale.animateTo(1f, spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.72f))
    }
    LaunchedEffect(Unit) {
        contentAlpha.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
        delay(440L)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WarmSplashBrush)
            .clickable { onFinished() }
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("mindrush_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 420.dp)
                .padding(horizontal = 32.dp, vertical = 36.dp)
                .alpha(contentAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // 240dp dashed orbit ring + 176dp coral gradient medallion
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .scale(logoScale.value),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = CoralHero.copy(alpha = 0.30f),
                            radius = size.minDimension / 2f - 4.dp.toPx(),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(176.dp)
                            .shadow(24.dp, CircleShape, ambientColor = CoralHero.copy(alpha = 0.35f), spotColor = CoralHero.copy(alpha = 0.35f))
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(CoralHeroLight, CoralHeroBright, CoralHero)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CoralBrainHeroIllustration(
                            modifier = Modifier.size(134.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = InkPrimary)) { append("Mind ") }
                            withStyle(SpanStyle(color = CoralHero)) { append("Rush") }
                        },
                        fontFamily = DisplayFont,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.8).sp
                    )
                    Text(
                        text = "Warm up your mind. Have fun.",
                        fontFamily = BodyFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSecondary
                    )
                }
            }

            // Bottom 3 coral dots from HTML screen #15
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(CoralHero)
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(CoralHero.copy(alpha = 0.40f))
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(CoralHero.copy(alpha = 0.20f))
                )
            }
        }
    }
}

/**
 * Screens #1 · Welcome & #16 · Create Profile from Brain Wars Redesign HTML:
 * Slides 0–2 feature the warm cream-peach-lavender top hero with dashed orbit ring,
 * 4 floating white circular skill badges, floating score badge, and bottom 40dp-rounded
 * white sheet with pill indicator, bold headline, Skip button, and 64dp circular Coral arrow CTA.
 * Final slide (#16 Create Profile) provides the 96dp gradient avatar + 5 color pickers,
 * Nickname input, Country pill selector, Colorblind toggle, and 60dp Coral 3D "Start playing" CTA.
 */
@Composable
fun GettingStartedScreen(
    initialName: String,
    initialAvatarColorIndex: Int = 0,
    initialColorblind: Boolean,
    onComplete: (playerName: String, avatarColorIndex: Int, colorblindMode: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalPages = 4
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    val scope = rememberCoroutineScope()

    var callsign by rememberSaveable {
        mutableStateOf(
            if (initialName.isBlank() || initialName == "Challenger") "" else initialName
        )
    }
    var colorblind by rememberSaveable { mutableStateOf(initialColorblind) }
    var selectedAvatarColorIndex by rememberSaveable { mutableIntStateOf(initialAvatarColorIndex) }

    val page = pagerState.currentPage

    if (page < totalPages - 1) {
        // HTML Screen #1 · Welcome layout
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(WarmSplashBrush)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .align(Alignment.Center),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Hero Canvas (matches HTML 470px top section)
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { currentPage ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (currentPage) {
                            0 -> WelcomeBrainOrbitHero()
                            1 -> WelcomeBattleRadarHero()
                            else -> WelcomeAnimalGradesHero()
                        }
                    }
                }

                // Bottom Top-Rounded White Sheet
                Surface(
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = StudioSurfaceWhite,
                    shadowElevation = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Top 42x5 pill handle
                        Box(
                            modifier = Modifier
                                .width(42.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFEDEAF4))
                        )

                        // Dynamic slide headline & subtitle
                        val (line1, coralHighlight, line2, subtitle) = when (page) {
                            0 -> WelcomeCopy(
                                "Quick & Fun ",
                                "60-Second",
                                "Mind Games",
                                "Play fast 3-round matches across fun math, memory, puzzle, and speed games."
                            )
                            1 -> WelcomeCopy(
                                "Enjoy Fast ",
                                "3-Round",
                                "Bot Matches",
                                "Build quick streaks, test your reaction speed, and beat the target score in 20-second rounds."
                            )
                            else -> WelcomeCopy(
                                "Climb 25 ",
                                "Animal Ranks",
                                "Sparrow to Phoenix",
                                "See your 6-part Skill Chart across Speed, Judgment, Math, Accuracy, Focus, and Memory."
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = InkPrimary)) { append(line1) }
                                    withStyle(SpanStyle(color = CoralHero)) { append(coralHighlight) }
                                    withStyle(SpanStyle(color = InkPrimary)) { append("\n$line2") }
                                },
                                fontFamily = DisplayFont,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 30.sp,
                                letterSpacing = (-0.5).sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = subtitle,
                                fontFamily = BodyFont,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Normal,
                                color = InkSecondary,
                                lineHeight = 19.sp,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Pager dots + Skip on left + 64dp circular Coral arrow button on right
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    for (i in 0 until totalPages) {
                                        val active = i == page
                                        Box(
                                            modifier = Modifier
                                                .height(8.dp)
                                                .width(if (active) 26.dp else 8.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(if (active) CoralHero else Color(0xFFE5DFEE))
                                                .clickable {
                                                    GameSoundEngine.playButtonClick()
                                                    scope.launch { pagerState.animateScrollToPage(i) }
                                                }
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 56.dp, minHeight = 40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            GameSoundEngine.playButtonClick()
                                            onComplete(
                                                callsign.trim().ifBlank { "Challenger" },
                                                selectedAvatarColorIndex,
                                                colorblind
                                            )
                                        }
                                        .testTag("onboarding_skip_button"),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = "Skip",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkMuted
                                    )
                                }
                            }

                            // 64dp Circular Coral Arrow Button with soft outer ring
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .shadow(14.dp, CircleShape, ambientColor = CoralHero.copy(alpha = 0.45f), spotColor = CoralHero.copy(alpha = 0.45f))
                                    .clip(CircleShape)
                                    .background(CoralHero)
                                    .border(4.dp, CoralHero.copy(alpha = 0.22f), CircleShape)
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        scope.launch { pagerState.animateScrollToPage(page + 1) }
                                    }
                                    .testTag("onboarding_next_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Next Slide",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        // HTML Screen #16 · Create Profile
        CreateProfileOnboardingScreen(
            callsign = callsign,
            onCallsignChange = { callsign = it.take(18) },
            selectedAvatarColorIndex = selectedAvatarColorIndex,
            onSelectAvatarColor = { selectedAvatarColorIndex = it },
            colorblind = colorblind,
            onColorblindChange = { colorblind = it },
            onBack = {
                GameSoundEngine.playButtonClick()
                scope.launch { pagerState.animateScrollToPage(page - 1) }
            },
            onStartPlaying = {
                GameSoundEngine.playButtonClick()
                onComplete(
                    callsign.trim().ifBlank { "Challenger" },
                    selectedAvatarColorIndex,
                    colorblind
                )
            },
            modifier = modifier
        )
    }
}

private data class WelcomeCopy(
    val line1: String,
    val highlight: String,
    val line2: String,
    val subtitle: String
)

/**
 * Exact Compose implementation of HTML Screen #1's Orbit Hero with 4 floating white circular
 * skill badges and floating score pill ("+240 pts").
 */
@Composable
private fun WelcomeBrainOrbitHero() {
    Box(
        modifier = Modifier
            .sizeIn(maxWidth = 280.dp, maxHeight = 280.dp)
            .size(276.dp),
        contentAlignment = Alignment.Center
    ) {
        // Dashed orbit circle
        Canvas(modifier = Modifier.size(242.dp)) {
            drawCircle(
                color = CoralHero.copy(alpha = 0.28f),
                radius = size.minDimension / 2f,
                style = Stroke(
                    width = 1.6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                )
            )
        }

        // Center coral radial medallion
        Box(
            modifier = Modifier
                .size(164.dp)
                .shadow(20.dp, CircleShape, ambientColor = CoralHero.copy(alpha = 0.30f), spotColor = CoralHero.copy(alpha = 0.30f))
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(CoralHeroLight, CoralHeroBright, CoralHero)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            CoralBrainHeroIllustration(modifier = Modifier.size(126.dp))
        }

        // Top-left floating white circular badge (Lightning / Speed)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 14.dp, y = 16.dp)
                .size(48.dp)
                .shadow(10.dp, CircleShape)
                .clip(CircleShape)
                .background(StudioSurfaceWhite),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Bolt, contentDescription = null, tint = CoralHero, modifier = Modifier.size(24.dp))
        }

        // Top-right floating white circular badge (Star / Judgment)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-12).dp, y = 24.dp)
                .size(44.dp)
                .shadow(10.dp, CircleShape)
                .clip(CircleShape)
                .background(StudioSurfaceWhite),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MemoryViolet, modifier = Modifier.size(21.dp))
        }

        // Bottom-left floating white circular badge (Eye / Observation)
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 10.dp, y = (-28).dp)
                .size(42.dp)
                .shadow(10.dp, CircleShape)
                .clip(CircleShape)
                .background(StudioSurfaceWhite),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Visibility, contentDescription = null, tint = SkyPrimary, modifier = Modifier.size(20.dp))
        }

        // Bottom-right floating white circular badge (Calculation / Memory)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-12).dp, y = (-22).dp)
                .size(46.dp)
                .shadow(10.dp, CircleShape)
                .clip(CircleShape)
                .background(StudioSurfaceWhite),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Calculate, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(22.dp))
        }

        // Bottom floating pill
        Surface(
            shape = RoundedCornerShape(50),
            color = StudioSurfaceWhite,
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-4).dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(CoralHero)
                )
                Text(
                    text = "Fast 20s Rounds · Play Offline",
                    fontFamily = BodyFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            }
        }
    }
}

@Composable
private fun WelcomeBattleRadarHero() {
    Box(
        modifier = Modifier
            .sizeIn(maxWidth = 280.dp, maxHeight = 280.dp)
            .size(276.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = StudioSurfaceWhite.copy(alpha = 0.88f),
            shadowElevation = 12.dp,
            modifier = Modifier.size(240.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                HexRadarChart(
                    playerScores = CognitiveRadarScores(88, 76, 92, 84, 79, 86),
                    rivalScores = CognitiveRadarScores(74, 89, 70, 82, 88, 75),
                    chartSize = 176.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = StudioSurfaceWhite,
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 6.dp, y = 14.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AnimalGradeCrest(grade = AnimalGrade.GRADE11, size = 26.dp)
                Text("You • 640", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = InkPrimary)
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = StudioSurfaceWhite,
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-6).dp, y = (-14).dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Rival • 590", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = CoralHero)
                AnimalGradeCrest(grade = AnimalGrade.GRADE12, size = 26.dp)
            }
        }
    }
}

@Composable
private fun WelcomeAnimalGradesHero() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = StudioSurfaceWhite.copy(alpha = 0.92f),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimalGradeCrest(grade = AnimalGrade.GRADE24, size = 84.dp)
                Text(
                    text = "GRADE 24 • PHOENIX",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = CoralHero,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "25 Ranks from Sparrow to Phoenix",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkSecondary
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimalGradeCrest(grade = AnimalGrade.GRADE0, size = 44.dp)
            AnimalGradeCrest(grade = AnimalGrade.GRADE7, size = 48.dp)
            AnimalGradeCrest(grade = AnimalGrade.GRADE14, size = 52.dp)
            AnimalGradeCrest(grade = AnimalGrade.GRADE19, size = 56.dp)
        }
    }
}

/**
 * Screen #16 · Create Profile from Brain Wars Redesign HTML.
 */
@Composable
private fun CreateProfileOnboardingScreen(
    callsign: String,
    onCallsignChange: (String) -> Unit,
    selectedAvatarColorIndex: Int,
    onSelectAvatarColor: (Int) -> Unit,
    colorblind: Boolean,
    onColorblindChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onStartPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    val avatarColors = AvatarSwatchColors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioSurfaceWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top 300dp warm cream-to-lavender wash
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(TopHeaderWashBrush)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(StudioSurfaceWhite)
                            .border(1.dp, StudioBorderSoft, CircleShape)
                            .clickable(onClick = onBack)
                            .testTag("onboarding_back_button"),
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
                        color = CoralSoftTint
                    ) {
                        Text(
                            text = "STEP 4 OF 4",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = CoralHero,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Create profile",
                        fontFamily = DisplayFont,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        letterSpacing = (-0.4).sp
                    )
                    Text(
                        text = "Pick a look and nickname for the arena",
                        fontFamily = BodyFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkSecondary
                    )
                }

                // Centered 96dp Avatar + 5 selectable color circles (matches HTML #16)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val chosenAccent = avatarColors[selectedAvatarColorIndex.coerceIn(0, avatarColors.lastIndex)]
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .shadow(16.dp, CircleShape, ambientColor = chosenAccent, spotColor = chosenAccent)
                            .clip(CircleShape)
                            .background(avatarBrushForIndex(selectedAvatarColorIndex))
                            .border(4.dp, StudioSurfaceWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Psychology,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(50.dp)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        avatarColors.forEachIndexed { idx, swatch ->
                            val isSelected = idx == selectedAvatarColorIndex
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.5.dp,
                                        color = if (isSelected) InkPrimary else StudioSurfaceWhite,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        onSelectAvatarColor(idx)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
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

                // Nickname Input
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "NICKNAME",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = InkMuted,
                        letterSpacing = 0.8.sp
                    )
                    OutlinedTextField(
                        value = callsign,
                        onValueChange = onCallsignChange,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Enter your name",
                                color = InkMuted
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary,
                            focusedBorderColor = CoralHero,
                            unfocusedBorderColor = StudioBorderSoft,
                            focusedContainerColor = StudioSurfaceWhite,
                            unfocusedContainerColor = StudioSurfaceWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_callsign_input")
                    )
                }

                // Colorblind Shape-Assist Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(StudioSurfaceSoft)
                        .border(
                            1.5.dp,
                            if (colorblind) ColorblindAmber else StudioBorderSoft,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            onColorblindChange(!colorblind)
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Colorblind-friendly colors",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Adds geometric symbols (● ▲ ■ ◆) to color tiles",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkSecondary
                        )
                    }
                    Switch(
                        checked = colorblind,
                        onCheckedChange = onColorblindChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = CoralHero,
                            uncheckedTrackColor = StudioBorderSoft
                        )
                    )
                }
            }

            // Bottom 60dp Coral 3D CTA ("Start playing") matching HTML #16
            Tactile3DButton(
                onClick = onStartPlaying,
                faceColor = CoralHero,
                lipColor = CoralHeroDark,
                cornerRadius = 30.dp,
                depth = 4.dp,
                pulseIdle = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("onboarding_get_started_button")
            ) {
                Text(
                    text = "Start playing",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
    }
}
