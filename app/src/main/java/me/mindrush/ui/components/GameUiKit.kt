package me.mindrush.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import me.mindrush.model.AnimalGrade
import me.mindrush.model.MiniGameType
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.theme.ArcadeDisplayFont
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroBright
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.GoldText
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.InverseSurfaceBg
import me.mindrush.ui.theme.InverseSurfaceContent
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.MintSoftTint
import me.mindrush.ui.theme.MintSuccess
import me.mindrush.ui.theme.PastelLavenderBg
import me.mindrush.ui.theme.PastelLemonBg
import me.mindrush.ui.theme.PastelLimeBg
import me.mindrush.ui.theme.PastelSkyBg
import me.mindrush.ui.theme.SkyPrimary
import me.mindrush.ui.theme.SkyPrimaryBright
import me.mindrush.ui.theme.SkyPrimaryDark
import me.mindrush.ui.theme.SkySoftTint
import me.mindrush.ui.theme.SkyText
import me.mindrush.ui.theme.StudioBorderSoft
import me.mindrush.ui.theme.StudioCanvasBg
import me.mindrush.ui.theme.StudioShadowLip
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.TrophyGoldBright
import me.mindrush.ui.theme.TrophyGoldDark
import me.mindrush.ui.theme.TrophyGoldTint
import me.mindrush.ui.theme.WashButterCream
import me.mindrush.ui.theme.WashSoftLavender
import me.mindrush.ui.theme.avatarBrushForIndex
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

/**
 * Responsive screen & stage metrics calculated from the active container (`BoxWithConstraints`).
 * Scales prompt cards, 2D boards, keypads, and answer buttons proportionally on compact phones,
 * tall modern 20:9 / 19.5:9 phones (Android & iPhone), and wide tablets/iPads.
 */
@Immutable
data class AdaptiveStageMetrics(
    val stageWidth: Dp = 360.dp,
    val stageHeight: Dp = 640.dp
) {
    val isCompactHeight: Boolean get() = stageHeight < 520.dp
    val isShort: Boolean get() = isCompactHeight
    val isTallStage: Boolean get() = stageHeight >= 620.dp
    val isTabletWidth: Boolean get() = stageWidth >= 600.dp

    val horizontalPadding: Dp
        get() = (stageWidth * 0.045f).coerceIn(14.dp, 28.dp)
    val verticalPadding: Dp
        get() = (stageHeight * 0.025f).coerceIn(10.dp, 24.dp)
    val maxContentWidth: Dp
        get() = if (isTabletWidth) 560.dp else 480.dp
    val contentMaxWidth: Dp
        get() = maxContentWidth

    val sectionGap: Dp
        get() = (stageHeight * 0.022f).coerceIn(10.dp, 20.dp)
    val gridGap: Dp
        get() = (stageHeight * 0.016f).coerceIn(8.dp, 14.dp)

    val promptCardMinHeight: Dp
        get() = (stageHeight * 0.34f).coerceIn(156.dp, 280.dp)
    val promptCardCompactHeight: Dp
        get() = (stageHeight * 0.24f).coerceIn(120.dp, 210.dp)
    val promptCardVerticalPad: Dp
        get() = (stageHeight * 0.045f).coerceIn(18.dp, 38.dp)

    val buttonHeight2x2: Dp
        get() = (stageHeight * 0.145f).coerceIn(74.dp, 118.dp)
    val buttonHeight1x2: Dp
        get() = (stageHeight * 0.155f).coerceIn(78.dp, 126.dp)
    val buttonHeight1x2Tall: Dp
        get() = (stageHeight * 0.22f).coerceIn(106.dp, 178.dp)
    val buttonHeight1x3: Dp
        get() = (stageHeight * 0.155f).coerceIn(78.dp, 126.dp)
    val buttonHeight1x4: Dp
        get() = (stageHeight * 0.14f).coerceIn(70.dp, 114.dp)
    val keypadKeyHeight3Rows: Dp
        get() = (stageHeight * 0.105f).coerceIn(58.dp, 90.dp)
    val keypadKeyHeight4Rows: Dp
        get() = (stageHeight * 0.088f).coerceIn(50.dp, 76.dp)
    val singleActionCtaHeight: Dp
        get() = (stageHeight * 0.125f).coerceIn(68.dp, 104.dp)

    val availableWidthForBoard: Dp
        get() = (stageWidth - horizontalPadding * 2).coerceAtMost(maxContentWidth)
    val boardSizeFull: Dp
        get() = minOf(availableWidthForBoard, (stageHeight * 0.62f)).coerceIn(210.dp, 450.dp)
    val boardSizeWithHeader: Dp
        get() = minOf(availableWidthForBoard, (stageHeight * 0.52f)).coerceIn(192.dp, 410.dp)
    val midBoardSize: Dp
        get() = minOf(availableWidthForBoard, (stageHeight * 0.42f)).coerceIn(168.dp, 325.dp)
}

val LocalAdaptiveStageMetrics = compositionLocalOf { AdaptiveStageMetrics() }

/**
 * Single-line auto-fitting text that pre-scales to its container width on the very first frame
 * and shrinks smoothly if `onTextLayout` detects horizontal overflow. Never wraps or overlaps.
 */
@Composable
fun AdaptiveSingleLineText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = InkPrimary,
    maxFontSize: TextUnit = 34.sp,
    minFontSize: TextUnit = 13.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    fontFamily: FontFamily = TelemetryMonoFont,
    textAlign: TextAlign = TextAlign.Center,
    letterSpacing: TextUnit = 0.sp
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val charCount = text.length.coerceAtLeast(1)
        val availWidthDp = if (maxWidth.value < 3000f && maxWidth.value > 20f) maxWidth.value else 300f
        val estimatedMaxSp = (availWidthDp / (charCount * 0.60f)).coerceIn(minFontSize.value, maxFontSize.value)
        var fittedSp by remember(text, availWidthDp, maxFontSize, minFontSize) {
            mutableFloatStateOf(estimatedMaxSp)
        }

        Text(
            text = text,
            color = color,
            fontSize = fittedSp.sp,
            lineHeight = 1.24.em,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            textAlign = textAlign,
            letterSpacing = letterSpacing,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            onTextLayout = { result ->
                if (result.didOverflowWidth && fittedSp > minFontSize.value) {
                    fittedSp = (fittedSp * 0.90f).coerceAtLeast(minFontSize.value)
                }
            }
        )
    }
}

/**
 * Tactile 3D Pill/Rounded Button applying game-feel squash-and-stretch spring physics
 * (`pressOffsetY` + `0.985f` scale spring + synchronized haptic & audio click).
 */
@Composable
fun Tactile3DButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    faceColor: Color = SkyPrimary,
    lipColor: Color = SkyPrimaryDark,
    borderColor: Color = Color.Transparent,
    cornerRadius: Dp = 16.dp,
    depth: Dp = 3.dp,
    enabled: Boolean = true,
    pulseIdle: Boolean = false,
    playClickSound: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val effectiveFace = if (enabled) faceColor else StudioSurfaceSoft
    val effectiveLip = if (enabled) lipColor else StudioBorderSoft

    val pressOffsetY by animateDpAsState(
        targetValue = if (isPressed && enabled) depth else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.72f),
        label = "tactile_press_y"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.72f),
        label = "tactile_press_scale"
    )

    val idlePulseScale = if (pulseIdle && enabled && !isPressed) {
        val infinite = rememberInfiniteTransition(label = "cta_pulse")
        val s by infinite.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.014f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "cta_pulse_s"
        )
        s
    } else 1f

    Box(
        propagateMinConstraints = true,
        modifier = modifier
            .scale(pressScale * idlePulseScale)
            .padding(bottom = depth)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled
            ) {
                if (GameSoundEngine.isHapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                if (playClickSound) GameSoundEngine.playButtonClick()
                onClick()
            }
    ) {
        if (depth > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = depth)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(effectiveLip)
            )
        }

        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .offset(y = pressOffsetY)
                .clip(RoundedCornerShape(cornerRadius))
                .background(effectiveFace)
                .then(
                    if (borderColor != Color.Transparent) {
                        Modifier.border(1.2.dp, borderColor, RoundedCornerShape(cornerRadius))
                    } else {
                        Modifier
                    }
                )
                .padding(contentPadding),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

@Composable
fun TactileSurfaceCard(
    modifier: Modifier = Modifier,
    surfaceColor: Color = StudioSurfaceWhite,
    lipColor: Color = StudioShadowLip,
    borderColor: Color = StudioBorderSoft,
    cornerRadius: Dp = 20.dp,
    lipHeight: Dp = 3.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        propagateMinConstraints = true,
        modifier = modifier.padding(bottom = lipHeight)
    ) {
        if (lipHeight > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = lipHeight)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(lipColor.copy(alpha = 0.85f))
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(cornerRadius))
                .background(surfaceColor)
                .border(1.5.dp, borderColor, RoundedCornerShape(cornerRadius)),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

@Composable
fun FloatingResourcePill(
    valueText: String,
    subText: String? = null,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerTint: Color = StudioSurfaceWhite,
    leadingIcon: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 42.dp)
            .clip(RoundedCornerShape(50))
            .background(containerTint)
            .border(1.dp, StudioBorderSoft, RoundedCornerShape(50))
            .clickable {
                GameSoundEngine.playButtonClick()
                onClick()
            }
            .padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        leadingIcon()
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = valueText,
                fontFamily = TelemetryMonoFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                lineHeight = 12.sp,
                maxLines = 1
            )
            if (subText != null) {
                Text(
                    text = subText,
                    fontFamily = TelemetryMonoFont,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    lineHeight = 9.sp,
                    maxLines = 1
                )
            }
        }
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Refill",
                tint = accentColor,
                modifier = Modifier.size(11.dp)
            )
        }
    }
}

@Composable
fun Modifier.precisionArenaStageBackground(
    accentGlow: Color = CoralHero
): Modifier {
    val canvasBg = StudioCanvasBg
    val washTop = WashButterCream
    val washMid = WashSoftLavender
    return this
        .background(canvasBg)
        .drawBehind {
            val washHeight = (size.height * 0.42f).coerceAtMost(340.dp.toPx())
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        washTop,
                        washMid,
                        canvasBg.copy(alpha = 0f)
                    ),
                    startY = 0f,
                    endY = washHeight
                ),
                size = Size(size.width, washHeight)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentGlow.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.14f),
                    radius = size.minDimension * 0.65f
                ),
                radius = size.minDimension * 0.65f,
                center = Offset(size.width * 0.85f, size.height * 0.14f)
            )
        }
}

/**
 * Dynamic Pastel Rotary Roulette Wheel supporting the 3 mini-games drawn from the 30-game catalog.
 * Features decelerating audio ticks, geometric wedge emblems, and the locked Round 1 artwork center hub.
 */
@Composable
fun SpinningRouletteWheel(
    selectedFirstGame: MiniGameType,
    roundGames: List<MiniGameType> = listOf(selectedFirstGame),
    modifier: Modifier = Modifier
) {
    val spinRotation = remember { Animatable(0f) }
    val targetSliceIndex = selectedFirstGame.originalId % 6

    LaunchedEffect(selectedFirstGame) {
        val finalAngle = 720f + (360f - (targetSliceIndex * 60f + 30f))
        spinRotation.snapTo(0f)
        var lastTickSlot = -1
        spinRotation.animateTo(
            targetValue = finalAngle,
            animationSpec = tween(durationMillis = 1280, easing = FastOutSlowInEasing)
        ) {
            val slot = (value / 60f).toInt()
            if (slot != lastTickSlot) {
                lastTickSlot = slot
                GameSoundEngine.playRouletteTick()
            }
        }
    }

    val sliceColors = listOf(
        SkyPrimary, MemoryViolet, CoralHero,
        MintSuccess, TrophyGold, SkyPrimaryBright
    )
    val surfaceWhite = StudioSurfaceWhite
    val borderSoft = StudioBorderSoft
    val shadowLip = StudioShadowLip
    val coralAccent = CoralHero

    Box(
        modifier = modifier.size(198.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val outerR = size.minDimension * 0.48f
            val wheelR = outerR * 0.85f

            drawCircle(color = surfaceWhite, radius = outerR, center = Offset(cx, cy))
            drawCircle(
                color = borderSoft,
                radius = outerR,
                center = Offset(cx, cy),
                style = Stroke(width = 2.dp.toPx())
            )

            for (t in 0 until 24) {
                val rad = (t * 15.0) * (PI / 180.0)
                val inner = outerR * 0.88f
                val outer = outerR * 0.94f
                drawLine(
                    color = if (t % 6 == 0) coralAccent else shadowLip,
                    start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                    end = Offset(cx + (outer * cos(rad)).toFloat(), cy + (outer * sin(rad)).toFloat()),
                    strokeWidth = if (t % 2 == 0) 2.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            rotate(degrees = spinRotation.value, pivot = Offset(cx, cy)) {
                for (i in 0 until 6) {
                    val startAngle = -90f + i * 60f
                    drawArc(
                        color = sliceColors[i],
                        startAngle = startAngle,
                        sweepAngle = 60f,
                        useCenter = true,
                        topLeft = Offset(cx - wheelR, cy - wheelR),
                        size = Size(wheelR * 2f, wheelR * 2f)
                    )
                    // Subtle geometric wedge pip icon so slices visually read as distinct arenas
                    val midRad = (startAngle + 30.0) * (PI / 180.0)
                    val pipDist = wheelR * 0.66f
                    val px = cx + (pipDist * cos(midRad)).toFloat()
                    val py = cy + (pipDist * sin(midRad)).toFloat()
                    val pipR = 5.5.dp.toPx()
                    when (i % 3) {
                        0 -> drawCircle(Color.White.copy(alpha = 0.88f), pipR, Offset(px, py))
                        1 -> drawRect(
                            Color.White.copy(alpha = 0.88f),
                            topLeft = Offset(px - pipR * 0.85f, py - pipR * 0.85f),
                            size = Size(pipR * 1.7f, pipR * 1.7f)
                        )
                        else -> {
                            val tri = Path().apply {
                                moveTo(px, py - pipR)
                                lineTo(px + pipR, py + pipR * 0.8f)
                                lineTo(px - pipR, py + pipR * 0.8f)
                                close()
                            }
                            drawPath(tri, Color.White.copy(alpha = 0.88f))
                        }
                    }

                    val rad = startAngle * (PI / 180.0)
                    drawLine(
                        color = surfaceWhite,
                        start = Offset(cx, cy),
                        end = Offset(
                            cx + (wheelR * cos(rad)).toFloat(),
                            cy + (wheelR * sin(rad)).toFloat()
                        ),
                        strokeWidth = 2.5.dp.toPx()
                    )
                }
            }

            drawCircle(color = surfaceWhite, radius = 32.dp.toPx(), center = Offset(cx, cy))
            drawCircle(
                color = coralAccent,
                radius = 32.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 2.6.dp.toPx())
            )

            val pointer = Path().apply {
                moveTo(cx, cy - wheelR + 12.dp.toPx())
                lineTo(cx - 10.dp.toPx(), cy - outerR - 1.dp.toPx())
                lineTo(cx + 10.dp.toPx(), cy - outerR - 1.dp.toPx())
                close()
            }
            drawPath(pointer, coralAccent)
        }

        // Center Hub displays actual Round 1 game artwork instead of generic text
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .border(2.dp, StudioSurfaceWhite, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            MiniGameArtworkCanvas(
                gameType = roundGames.firstOrNull() ?: selectedFirstGame,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Tiered Vector Competitive Rank Medallion:
 * Visually evolves across 8 progressive tiers (Bronze -> Silver -> Gold -> Platinum
 * -> Diamond -> Crown -> Ace -> Conqueror) inside a double-ringed hexagonal emblem.
 */
@Composable
fun AnimalGradeCrest(
    grade: AnimalGrade,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val tierIdx = grade.tierGroupIndex
    val (tierAccent, tierSoftBg) = when (tierIdx) {
        0 -> Color(0xFFB86B35) to Color(0xFFF6E6D8) // Bronze
        1 -> Color(0xFF647D96) to Color(0xFFE7EFF7) // Silver
        2 -> TrophyGoldDark to PastelLemonBg         // Gold
        3 -> Color(0xFF14989E) to PastelSkyBg        // Platinum
        4 -> MemoryViolet to PastelLavenderBg        // Diamond
        5 -> Color(0xFF9333EA) to Color(0xFFF3E8FF)  // Crown
        6 -> CoralHero to CoralSoftTint              // Ace
        else -> Color(0xFFD9381E) to TrophyGoldTint  // Conqueror
    }
    val surfaceWhite = StudioSurfaceWhite
    val trophyGoldBright = TrophyGoldBright

    val scratchPath = remember { Path() }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val rOuter = this.size.minDimension * 0.47f

            fun buildHexPath(radius: Float): Path {
                scratchPath.reset()
                for (i in 0 until 6) {
                    val angle = (-90.0 + i * 60.0) * (PI / 180.0)
                    val x = cx + (radius * cos(angle)).toFloat()
                    val y = cy + (radius * sin(angle)).toFloat()
                    if (i == 0) scratchPath.moveTo(x, y) else scratchPath.lineTo(x, y)
                }
                scratchPath.close()
                return scratchPath
            }

            drawPath(path = buildHexPath(rOuter), color = tierSoftBg)
            drawPath(
                path = buildHexPath(rOuter * 0.87f),
                color = surfaceWhite.copy(alpha = 0.72f)
            )
            drawPath(
                path = buildHexPath(rOuter),
                color = tierAccent,
                style = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round)
            )

            // Evolving Tier Vector Emblem in upper half of medallion
            val ey = cy - rOuter * 0.23f
            val er = rOuter * 0.26f
            scratchPath.reset()
            when (tierIdx) {
                0 -> { // Bronze: Bold Chevron Shield
                    scratchPath.apply {
                        moveTo(cx - er * 0.95f, ey - er * 0.45f)
                        lineTo(cx, ey + er * 0.55f)
                        lineTo(cx + er * 0.95f, ey - er * 0.45f)
                        lineTo(cx + er * 0.70f, ey - er * 0.80f)
                        lineTo(cx, ey + er * 0.05f)
                        lineTo(cx - er * 0.70f, ey - er * 0.80f)
                        close()
                    }
                    drawPath(scratchPath, tierAccent)
                }
                1 -> { // Silver: Twin Swept Hunter Wings
                    scratchPath.apply {
                        moveTo(cx, ey + er * 0.45f)
                        lineTo(cx - er * 1.38f, ey - er * 0.65f)
                        lineTo(cx - er * 0.45f, ey - er * 0.15f)
                        lineTo(cx, ey - er * 0.85f)
                        lineTo(cx + er * 0.45f, ey - er * 0.15f)
                        lineTo(cx + er * 1.38f, ey - er * 0.65f)
                        close()
                    }
                    drawPath(scratchPath, tierAccent)
                }
                2 -> { // Gold: Gleaming Gold Star Shield
                    scratchPath.apply {
                        moveTo(cx, ey - er * 1.15f)
                        lineTo(cx + er * 0.36f, ey - er * 0.22f)
                        lineTo(cx + er * 1.25f, ey - er * 0.15f)
                        lineTo(cx + er * 0.52f, ey + er * 0.42f)
                        lineTo(cx + er * 0.75f, ey + er * 1.10f)
                        lineTo(cx, ey + er * 0.66f)
                        lineTo(cx - er * 0.75f, ey + er * 1.10f)
                        lineTo(cx - er * 0.52f, ey + er * 0.42f)
                        lineTo(cx - er * 1.25f, ey - er * 0.15f)
                        lineTo(cx - er * 0.36f, ey - er * 0.22f)
                        close()
                    }
                    drawPath(scratchPath, tierAccent)
                }
                3 -> { // Platinum: Faceted Teal Crest
                    scratchPath.apply {
                        moveTo(cx, ey - er * 1.15f)
                        lineTo(cx + er * 1.05f, ey - er * 0.15f)
                        lineTo(cx + er * 0.62f, ey + er * 0.78f)
                        lineTo(cx - er * 0.62f, ey + er * 0.78f)
                        lineTo(cx - er * 1.05f, ey - er * 0.15f)
                        close()
                    }
                    drawPath(scratchPath, tierAccent)
                    drawCircle(surfaceWhite.copy(alpha = 0.85f), er * 0.26f, Offset(cx, ey - er * 0.05f))
                }
                4 -> { // Diamond: Cut Sapphire Gem
                    scratchPath.apply {
                        moveTo(cx - er * 0.75f, ey - er * 0.85f)
                        lineTo(cx + er * 0.75f, ey - er * 0.85f)
                        lineTo(cx + er * 1.22f, ey - er * 0.05f)
                        lineTo(cx, ey + er * 0.98f)
                        lineTo(cx - er * 1.22f, ey - er * 0.05f)
                        close()
                    }
                    drawPath(scratchPath, tierAccent)
                    drawCircle(surfaceWhite, er * 0.24f, Offset(cx, ey - er * 0.18f))
                }
                5 -> { // Crown: Royal 3-Point Sovereign Crown
                    scratchPath.apply {
                        moveTo(cx - er * 1.18f, ey + er * 0.60f)
                        lineTo(cx - er * 1.28f, ey - er * 0.58f)
                        lineTo(cx - er * 0.45f, ey + er * 0.05f)
                        lineTo(cx, ey - er * 1.02f)
                        lineTo(cx + er * 0.45f, ey + er * 0.05f)
                        lineTo(cx + er * 1.28f, ey - er * 0.58f)
                        lineTo(cx + er * 1.18f, ey + er * 0.60f)
                        close()
                    }
                    drawPath(scratchPath, tierAccent)
                    drawCircle(trophyGoldBright, er * 0.22f, Offset(cx, ey - er * 0.1f))
                }
                6 -> { // Ace: 4-Point Blazing Ace Nova
                    scratchPath.apply {
                        moveTo(cx, ey - er * 1.25f)
                        lineTo(cx + er * 0.35f, ey - er * 0.25f)
                        lineTo(cx + er * 1.32f, ey + er * 0.05f)
                        lineTo(cx + er * 0.35f, ey + er * 0.35f)
                        lineTo(cx, ey + er * 1.15f)
                        lineTo(cx - er * 0.35f, ey + er * 0.35f)
                        lineTo(cx - er * 1.32f, ey + er * 0.05f)
                        lineTo(cx - er * 0.35f, ey - er * 0.25f)
                        close()
                    }
                    drawPath(scratchPath, tierAccent)
                    drawCircle(trophyGoldBright, er * 0.26f, Offset(cx, ey + er * 0.05f))
                }
                else -> { // Conqueror: Blazing Phoenix Crown
                    scratchPath.apply {
                        moveTo(cx, ey - er * 1.28f)
                        lineTo(cx + er * 0.62f, ey - er * 0.18f)
                        lineTo(cx + er * 1.22f, ey - er * 0.55f)
                        lineTo(cx + er * 0.85f, ey + er * 0.68f)
                        lineTo(cx, ey + er * 0.98f)
                        lineTo(cx - er * 0.85f, ey + er * 0.68f)
                        lineTo(cx - er * 1.22f, ey - er * 0.55f)
                        lineTo(cx - er * 0.62f, ey - er * 0.18f)
                        close()
                    }
                    drawPath(scratchPath, tierAccent)
                    drawCircle(trophyGoldBright, er * 0.34f, Offset(cx, ey + er * 0.12f))
                }
            }
        }

        // Crisp Rank Pill positioned cleanly in lower half below the vector emblem
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = size * 0.13f)
                .clip(RoundedCornerShape(50))
                .background(tierAccent)
                .padding(horizontal = (size * 0.12f).coerceAtLeast(4.dp), vertical = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "R${grade.gradeIndex + 1}",
                fontFamily = TelemetryMonoFont,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.19f).coerceIn(8f, 18f).sp,
                color = Color.White,
                lineHeight = (size.value * 0.21f).coerceIn(9f, 20f).sp
            )
        }
    }
}

@Composable
fun VectorCoinIcon(size: Dp = 18.dp, modifier: Modifier = Modifier) {
    val goldDark = TrophyGoldDark
    val goldBright = TrophyGoldBright
    val gold = TrophyGold
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(r, r)
        drawCircle(color = goldDark, radius = r, center = c)
        drawCircle(
            brush = Brush.verticalGradient(listOf(goldBright, gold)),
            radius = r * 0.84f,
            center = c
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = r * 0.46f,
            center = c,
            style = Stroke(width = 1.2.dp.toPx())
        )
    }
}

/**
 * Active Gameplay HUD following game-ui-ux & game-feel skills:
 * Event-driven reactive state emissions with 1.22f spring score scale punch,
 * live combo badge pop, coral countdown bar, and animated Tug-of-War meter.
 */
@Composable
fun TugOfWarBattleHud(
    playerName: String,
    playerScore: Int,
    rivalName: String?,
    rivalScore: Int,
    timeRemainingSec: Float,
    totalDurationSec: Float,
    comboCount: Int,
    speedBonusTotal: Int,
    examTargetScore: Int? = null,
    roundBadge: String? = null,
    axisBadge: String? = null,
    onAbortRound: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isUrgent = timeRemainingSec <= 5.0f
    val timeFraction = (timeRemainingSec / totalDurationSec).coerceIn(0f, 1f)

    val targetPlayerFraction = remember(playerScore, rivalScore) {
        val total = playerScore + rivalScore
        if (total == 0) 0.5f else (playerScore.toFloat() / total.toFloat()).coerceIn(0.14f, 0.86f)
    }
    val animatedPlayerFraction by animateFloatAsState(
        targetValue = targetPlayerFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.78f),
        label = "tug_fraction"
    )

    val playerScorePop = remember { Animatable(1f) }
    LaunchedEffect(playerScore) {
        if (playerScore > 0) {
            playerScorePop.snapTo(1.22f)
            playerScorePop.animateTo(1f, spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.52f))
        }
    }

    val comboPop = remember { Animatable(1f) }
    LaunchedEffect(comboCount) {
        if (comboCount >= 2) {
            comboPop.snapTo(1.20f)
            comboPop.animateTo(1f, spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.52f))
        }
    }

    val wholeSeconds = ceil(timeRemainingSec.toDouble()).toInt().coerceAtLeast(0)
    val timerPillText = "0:${wholeSeconds.toString().padStart(2, '0')}"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        PastelLemonBg.copy(alpha = 0.72f),
                        StudioSurfaceWhite,
                        PastelLavenderBg.copy(alpha = 0.72f)
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (roundBadge != null || axisBadge != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (roundBadge != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(StudioSurfaceSoft)
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(50))
                            .padding(horizontal = 9.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = roundBadge,
                            fontFamily = TelemetryMonoFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkSecondary
                        )
                    }
                } else {
                    Box(modifier = Modifier)
                }

                if (axisBadge != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(PastelLavenderBg)
                            .padding(horizontal = 9.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = axisBadge,
                            fontFamily = TelemetryMonoFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SkyText
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (onAbortRound != null) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(StudioSurfaceWhite)
                        .border(1.dp, StudioBorderSoft, CircleShape)
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            onAbortRound()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = "Pause",
                        tint = InkSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                Box(modifier = Modifier.size(48.dp))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "$playerScore",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    modifier = Modifier.scale(playerScorePop.value)
                )
                if (comboCount >= 2) {
                    val (comboBg, comboLabel) = when {
                        comboCount >= 8 -> CoralHero to "⚡ x$comboCount RUSH!"
                        comboCount >= 5 -> TrophyGoldDark to "🔥 x$comboCount FIRE"
                        comboCount >= 4 -> MemoryViolet to "x$comboCount"
                        else -> MintSuccess to "x$comboCount"
                    }
                    Box(
                        modifier = Modifier
                            .scale(comboPop.value)
                            .clip(RoundedCornerShape(8.dp))
                            .background(comboBg)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = comboLabel,
                            fontFamily = TelemetryMonoFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            when {
                rivalName != null -> {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(CoralSoftTint)
                            .border(1.dp, CoralHero.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = rivalName.take(8),
                            style = MaterialTheme.typography.labelMedium,
                            color = CoralHero,
                            maxLines = 1
                        )
                        Text(
                            text = "$rivalScore",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }
                }
                examTargetScore != null -> {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(PastelLemonBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("GOAL", style = MaterialTheme.typography.labelMedium, color = GoldText)
                        Text(
                            text = "$examTargetScore",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(PastelLimeBg)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Fast +$speedBonusTotal",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val urgentPulse = if (isUrgent && timeRemainingSec > 0f) {
                val inf = rememberInfiniteTransition(label = "timer_urgent")
                val s by inf.animateFloat(
                    initialValue = 1f,
                    targetValue = 1.12f,
                    animationSpec = infiniteRepeatable(tween(260, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                    label = "timer_urgent_scale"
                )
                s
            } else 1f
            Box(
                modifier = Modifier
                    .scale(urgentPulse)
                    .clip(RoundedCornerShape(50))
                    .background(if (isUrgent) CoralHero else InverseSurfaceBg)
                    .padding(horizontal = 9.dp, vertical = 2.dp)
            ) {
                Text(
                    text = timerPillText,
                    fontFamily = TelemetryMonoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isUrgent) Color.White else InverseSurfaceContent
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(StudioSurfaceSoft)
            ) {
                if (timeFraction > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(timeFraction)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = if (isUrgent) {
                                        listOf(Color(0xFFE53935), CoralHero)
                                    } else {
                                        listOf(CoralHero, CoralHeroBright)
                                    }
                                )
                            )
                    )
                }
            }
        }

        if (rivalName != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = playerName.take(8).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = SkyText
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(CoralHero.copy(alpha = 0.85f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedPlayerFraction)
                            .clip(RoundedCornerShape(50))
                            .background(SkyPrimary)
                    )
                }
                val lead = playerScore - rivalScore
                Text(
                    text = when {
                        lead > 0 -> "+$lead"
                        lead < 0 -> "$lead"
                        else -> "TIE"
                    },
                    fontFamily = TelemetryMonoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        lead > 0 -> MintSuccess
                        lead < 0 -> CoralHero
                        else -> InkMuted
                    }
                )
            }
        }
    }
}

@Composable
fun ScoreJuiceOverlay(
    triggerKey: Int,
    popupText: String?,
    wasCorrect: Boolean?,
    modifier: Modifier = Modifier
) {
    val animProgress = remember { Animatable(1f) }
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            animProgress.snapTo(0f)
            popScale.snapTo(0.75f)
            popScale.animateTo(1.06f, spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.55f))
            popScale.animateTo(1f, tween(90))
        }
    }
    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing)
            )
        }
    }

    if (popupText == null || animProgress.value >= 0.99f) return

    val p = animProgress.value
    val alpha = (1f - p * p).coerceIn(0f, 1f)
    val isFireHype = wasCorrect == true && (
        popupText.contains("🔥") || popupText.contains("⚡") || popupText.contains("★")
    )
    val accent = when {
        isFireHype -> TrophyGoldDark
        wasCorrect == true -> MintSuccess
        else -> CoralHero
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp),
        contentAlignment = Alignment.Center
    ) {
        if (wasCorrect == true) {
            val burstColors = if (isFireHype) {
                listOf(TrophyGold, CoralHero, TrophyGoldDark, CoralHeroBright, TrophyGold, MintSuccess, CoralHero, TrophyGold)
            } else {
                listOf(MintSuccess, TrophyGold, SkyPrimary, CoralHero, MemoryViolet, MintSuccess)
            }
            val dotCount = burstColors.size
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height * 0.55f - (24.dp.toPx() * p)
                val burstR = ((if (isFireHype) 24f else 18f) + (if (isFireHype) 52f else 42f) * p).dp.toPx()
                for (i in 0 until dotCount) {
                    val angle = (i * (360.0 / dotCount) + 18.0) * (PI / 180.0)
                    val dx = cx + (burstR * cos(angle)).toFloat()
                    val dy = cy + (burstR * 0.55f * sin(angle)).toFloat()
                    drawCircle(
                        color = burstColors[i].copy(alpha = alpha * 0.90f),
                        radius = ((if (isFireHype) 5.2f else 4.2f) * (1f - p * 0.55f)).dp.toPx(),
                        center = Offset(dx, dy)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .offset(y = (-28f * p).dp)
                .scale(if (isFireHype) popScale.value * 1.08f else popScale.value)
                .clip(RoundedCornerShape(50))
                .background(
                    if (isFireHype) WashButterCream.copy(alpha = 0.98f * alpha)
                    else StudioSurfaceWhite.copy(alpha = 0.97f * alpha)
                )
                .border(if (isFireHype) 2.2.dp else 1.8.dp, accent.copy(alpha = alpha), RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = popupText,
                fontFamily = TelemetryMonoFont,
                fontSize = if (isFireHype) 13.5.sp else 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent.copy(alpha = alpha)
            )
        }
    }
}

/**
 * Genuine Slowly Rotating 12-Beam Geometric Sunburst Rays for Victory & Promotion Celebrations.
 */
@Composable
fun RotatingSunburstRays(
    rayColor: Color = CoralHero,
    rayAlpha: Float = 0.12f,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "sunburst_spin")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sunburst_angle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height * 0.22f)
        val radius = size.maxDimension * 0.72f
        val coreRadius = (size.minDimension * 0.58f).coerceAtLeast(1f)
        val rayRadius = radius.coerceAtLeast(1f)
        val coreBrush = Brush.radialGradient(
            colors = listOf(rayColor.copy(alpha = rayAlpha * 1.4f), Color.Transparent),
            center = center,
            radius = coreRadius
        )
        val rayBrush = Brush.radialGradient(
            colors = listOf(rayColor.copy(alpha = rayAlpha), Color.Transparent),
            center = center,
            radius = rayRadius
        )

        drawCircle(
            brush = coreBrush,
            radius = coreRadius,
            center = center
        )

        rotate(degrees = angle, pivot = center) {
            val rayCount = 12
            val sweep = 13f
            val arcTopLeft = Offset(center.x - rayRadius, center.y - rayRadius)
            val arcSize = Size(rayRadius * 2f, rayRadius * 2f)
            for (i in 0 until rayCount) {
                drawArc(
                    brush = rayBrush,
                    startAngle = i * (360f / rayCount),
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = arcTopLeft,
                    size = arcSize
                )
            }
        }
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val driftAmp: Float,
    val spinSpeed: Float,
    val sizeDp: Float,
    val shapeKind: Int,
    val colorIndex: Int
)

/**
 * Real Multi-Color 36-Particle Physics Confetti Celebration Overlay.
 */
@Composable
fun CelebrationConfettiOverlay(modifier: Modifier = Modifier) {
    val particles = remember {
        val rng = kotlin.random.Random(202612L)
        List(36) {
            ConfettiParticle(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.55f + rng.nextFloat() * 0.65f,
                driftAmp = 10f + rng.nextFloat() * 18f,
                spinSpeed = (if (rng.nextBoolean()) 1f else -1f) * (140f + rng.nextFloat() * 220f),
                sizeDp = 5.5f + rng.nextFloat() * 5.5f,
                shapeKind = rng.nextInt(3),
                colorIndex = rng.nextInt(5)
            )
        }
    }
    val palette = listOf(CoralHero, SkyPrimary, TrophyGold, MintSuccess, MemoryViolet)

    val infinite = rememberInfiniteTransition(label = "confetti_fall")
    val clock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_clock"
    )

    val diamondPath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        particles.forEach { p ->
            val progress = (p.yOffset + clock * p.speed) % 1f
            val y = -20.dp.toPx() + progress * (h + 40.dp.toPx())
            val x = p.xFraction * w + (sin((progress * 2.0 * PI) + p.yOffset * 10.0) * p.driftAmp.dp.toPx()).toFloat()
            val fadeAlpha = when {
                progress < 0.08f -> (progress / 0.08f)
                progress > 0.80f -> ((1f - progress) / 0.20f)
                else -> 1f
            }.coerceIn(0f, 0.92f)
            val col = palette[p.colorIndex].copy(alpha = fadeAlpha)
            val sz = p.sizeDp.dp.toPx()
            val rot = clock * p.spinSpeed + p.yOffset * 360f

            rotate(degrees = rot, pivot = Offset(x, y)) {
                when (p.shapeKind) {
                    0 -> drawRect(col, topLeft = Offset(x - sz * 0.65f, y - sz * 0.35f), size = Size(sz * 1.3f, sz * 0.7f))
                    1 -> drawCircle(col, radius = sz * 0.45f, center = Offset(x, y))
                    else -> {
                        diamondPath.reset()
                        diamondPath.apply {
                            moveTo(x, y - sz * 0.6f)
                            lineTo(x + sz * 0.5f, y)
                            lineTo(x, y + sz * 0.6f)
                            lineTo(x - sz * 0.5f, y)
                            close()
                        }
                        drawPath(diamondPath, col)
                    }
                }
            }
        }
    }
}

/**
 * Shared KMP-safe Player Avatar Badge: renders the user's custom photo if saved,
 * smoothly falling back to their AnimalGradeCrest on their chosen color swatch.
 */
@Composable
fun PlayerAvatarBadge(
    photoPath: String?,
    grade: AnimalGrade,
    avatarColorIndex: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    borderColor: Color = StudioSurfaceWhite,
    borderWidth: Dp = 2.dp,
    contentDescription: String = "Player Avatar"
) {
    val avatarBitmap = rememberProfileAvatarImageBitmap(photoPath)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(avatarBrushForIndex(avatarColorIndex))
            .border(borderWidth, borderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        if (avatarBitmap != null) {
            Image(
                bitmap = avatarBitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AnimalGradeCrest(grade = grade, size = size * 0.72f)
        }
    }
}
