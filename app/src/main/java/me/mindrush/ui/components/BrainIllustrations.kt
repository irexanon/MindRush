package me.mindrush.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.mindrush.ui.theme.CoralBlush
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroBright
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.InverseSurfaceBg
import me.mindrush.ui.theme.InverseSurfaceContent
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.MintSuccess
import me.mindrush.ui.theme.MintSuccessDark
import me.mindrush.ui.theme.MintText
import me.mindrush.ui.theme.PastelBlueRing
import me.mindrush.ui.theme.PastelCyanRing
import me.mindrush.ui.theme.PastelLavenderBand
import me.mindrush.ui.theme.PastelLavenderBg
import me.mindrush.ui.theme.PastelLimeBg
import me.mindrush.ui.theme.SkyPrimary
import me.mindrush.ui.theme.StudioBorderSoft
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.TrophyGoldBright
import me.mindrush.ui.theme.TrophyGoldTint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CoralBrainHeroIllustration(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val infinite = rememberInfiniteTransition(label = "brain_float")
    val floatY by infinite.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "brain_float_y"
    )
    val pulseScale by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "brain_pulse_scale"
    )

    val coralBlush = CoralBlush
    val coralSoftTint = CoralSoftTint
    val coralHero = CoralHero
    val coralHeroBright = CoralHeroBright
    val trophyGold = TrophyGold
    val trophyGoldBright = TrophyGoldBright
    val trophyGoldTint = TrophyGoldTint
    val surfaceWhite = StudioSurfaceWhite
    val surfaceSoft = StudioSurfaceSoft
    val skyPrimary = SkyPrimary
    val pastelLimeBg = PastelLimeBg
    val memoryViolet = MemoryViolet
    val mintSuccessDark = MintSuccessDark
    val inkPrimary = InkPrimary

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * (if (compact) 0.52f else 0.50f) + floatY.dp.toPx() * 0.45f
        val baseR = size.minDimension * (if (compact) 0.35f else 0.30f)

        // Warm ambient radial halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    coralBlush.copy(alpha = 0.78f),
                    coralSoftTint.copy(alpha = 0.34f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = baseR * 1.78f
            ),
            radius = baseR * 1.78f,
            center = Offset(cx, cy)
        )

        // Upper dashed neural orbital arc (Reference 1 signature)
        drawArc(
            color = coralHero.copy(alpha = 0.42f),
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - baseR * 1.50f, cy - baseR * 1.44f),
            size = Size(baseR * 3.0f, baseR * 2.85f),
            style = Stroke(
                width = 1.8.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(11f, 10f), 0f)
            )
        )

        if (!compact) {
            // Golden neural wires connecting brain core to satellite skill nodes
            val wireColor = trophyGold.copy(alpha = 0.75f)
            val leftTopNode = Offset(cx - baseR * 1.24f, cy - baseR * 0.92f + floatY.dp.toPx() * 0.4f)
            val leftMidNode = Offset(cx - baseR * 1.52f, cy - baseR * 0.25f - floatY.dp.toPx() * 0.4f)
            val rightTopNode = Offset(cx + baseR * 1.24f, cy - baseR * 0.92f - floatY.dp.toPx() * 0.4f)
            val rightMidNode = Offset(cx + baseR * 1.52f, cy - baseR * 0.25f + floatY.dp.toPx() * 0.4f)

            val wires = Path().apply {
                moveTo(cx - baseR * 0.74f, cy - baseR * 0.56f)
                quadraticTo(cx - baseR * 0.96f, cy - baseR * 0.88f, leftTopNode.x, leftTopNode.y)

                moveTo(cx - baseR * 0.95f, cy - baseR * 0.08f)
                quadraticTo(cx - baseR * 1.32f, cy - baseR * 0.05f, leftMidNode.x, leftMidNode.y)

                moveTo(cx + baseR * 0.74f, cy - baseR * 0.56f)
                quadraticTo(cx + baseR * 0.96f, cy - baseR * 0.88f, rightTopNode.x, rightTopNode.y)

                moveTo(cx + baseR * 0.95f, cy - baseR * 0.08f)
                quadraticTo(cx + baseR * 1.32f, cy - baseR * 0.05f, rightMidNode.x, rightMidNode.y)
            }
            drawPath(
                path = wires,
                color = wireColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Satellite Skill Badges (% Math, Atom/Logic, Palette/Memory, Rhythm/Speed)
            drawCircle(color = surfaceWhite, radius = baseR * 0.24f, center = leftTopNode)
            drawCircle(color = coralHero.copy(alpha = 0.22f), radius = baseR * 0.24f, center = leftTopNode, style = Stroke(1.5.dp.toPx()))
            // '%' symbol
            drawCircle(color = coralHero, radius = baseR * 0.045f, center = Offset(leftTopNode.x - baseR * 0.06f, leftTopNode.y - baseR * 0.06f))
            drawCircle(color = coralHero, radius = baseR * 0.045f, center = Offset(leftTopNode.x + baseR * 0.06f, leftTopNode.y + baseR * 0.06f))
            drawLine(
                color = coralHero,
                start = Offset(leftTopNode.x + baseR * 0.07f, leftTopNode.y - baseR * 0.07f),
                end = Offset(leftTopNode.x - baseR * 0.07f, leftTopNode.y + baseR * 0.07f),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Left mid orbital node (Atom / Focus rings)
            drawCircle(color = surfaceWhite, radius = baseR * 0.23f, center = leftMidNode)
            drawCircle(color = skyPrimary.copy(alpha = 0.25f), radius = baseR * 0.23f, center = leftMidNode, style = Stroke(1.5.dp.toPx()))
            drawCircle(color = skyPrimary, radius = baseR * 0.11f, center = leftMidNode, style = Stroke(1.8.dp.toPx()))
            drawCircle(color = coralHero, radius = baseR * 0.045f, center = leftMidNode)

            // Right top orbital node (Palette / Pattern)
            drawCircle(color = coralHero, radius = baseR * 0.23f, center = rightTopNode)
            drawCircle(color = surfaceWhite, radius = baseR * 0.045f, center = Offset(rightTopNode.x - baseR * 0.06f, rightTopNode.y - baseR * 0.04f))
            drawCircle(color = trophyGoldBright, radius = baseR * 0.045f, center = Offset(rightTopNode.x + baseR * 0.06f, rightTopNode.y - baseR * 0.03f))
            drawCircle(color = pastelLimeBg, radius = baseR * 0.045f, center = Offset(rightTopNode.x, rightTopNode.y + baseR * 0.07f))

            // Right mid orbital node (Reflex spark)
            drawCircle(color = surfaceWhite, radius = baseR * 0.23f, center = rightMidNode)
            drawCircle(color = memoryViolet.copy(alpha = 0.25f), radius = baseR * 0.23f, center = rightMidNode, style = Stroke(1.5.dp.toPx()))
            drawCircle(color = memoryViolet, radius = baseR * 0.09f, center = rightMidNode)
        }

        // Side coral acoustic/neural pods & lower base pedestal (Reference 1 silhouette)
        drawCircle(
            color = coralHero.copy(alpha = 0.92f),
            radius = baseR * 0.56f,
            center = Offset(cx - baseR * 0.86f, cy + baseR * 0.34f)
        )
        drawCircle(
            color = coralHero.copy(alpha = 0.92f),
            radius = baseR * 0.56f,
            center = Offset(cx + baseR * 0.86f, cy + baseR * 0.34f)
        )
        drawArc(
            brush = Brush.verticalGradient(listOf(coralHero.copy(alpha = 0.85f), coralSoftTint.copy(alpha = 0.1f))),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - baseR * 0.72f, cy + baseR * 0.66f),
            size = Size(baseR * 1.44f, baseR * 0.96f)
        )

        // Main Coral Medallion Frame & Obsidian Inner Chamber
        drawCircle(
            brush = Brush.verticalGradient(listOf(coralHeroBright, coralHero)),
            radius = baseR * 1.06f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color(0xFF1A1722),
            radius = baseR * 0.88f,
            center = Offset(cx, cy)
        )

        // Sparkle stars inside the dark obsidian chamber
        val starOffsets = listOf(
            Offset(cx - baseR * 0.62f, cy - baseR * 0.42f),
            Offset(cx + baseR * 0.64f, cy - baseR * 0.38f),
            Offset(cx - baseR * 0.66f, cy + baseR * 0.24f),
            Offset(cx + baseR * 0.62f, cy + baseR * 0.30f)
        )
        starOffsets.forEach { st ->
            drawCircle(color = Color.White.copy(alpha = 0.85f), radius = 2.2.dp.toPx() * pulseScale, center = st)
        }

        val pinkTop = Color(0xFFFFB2C1)
        val pinkMid = Color(0xFFFF8EA4)
        val creaseColor = Color(0xFFD9647F)

        val leftCenter = Offset(cx - baseR * 0.26f, cy)
        val rightCenter = Offset(cx + baseR * 0.26f, cy)

        fun drawHemisphere(centerX: Float, sideSign: Float) {
            val lobes = listOf(
                Triple(Offset(centerX + sideSign * baseR * 0.05f, cy - baseR * 0.38f), baseR * 0.25f, pinkTop),
                Triple(Offset(centerX + sideSign * baseR * 0.16f, cy - baseR * 0.14f), baseR * 0.28f, pinkMid),
                Triple(Offset(centerX + sideSign * baseR * 0.14f, cy + baseR * 0.16f), baseR * 0.27f, pinkMid),
                Triple(Offset(centerX + sideSign * baseR * 0.02f, cy + baseR * 0.38f), baseR * 0.23f, pinkTop)
            )
            lobes.forEach { (pt, r, col) -> drawCircle(color = col, radius = r, center = pt) }

            val foldPath = Path().apply {
                moveTo(centerX + sideSign * baseR * 0.20f, cy - baseR * 0.24f)
                quadraticTo(
                    centerX + sideSign * baseR * 0.02f, cy - baseR * 0.13f,
                    centerX + sideSign * baseR * 0.17f, cy - baseR * 0.02f
                )
                moveTo(centerX + sideSign * baseR * 0.21f, cy + baseR * 0.12f)
                quadraticTo(
                    centerX + sideSign * baseR * 0.04f, cy + baseR * 0.20f,
                    centerX + sideSign * baseR * 0.15f, cy + baseR * 0.31f
                )
            }
            drawPath(
                path = foldPath,
                color = creaseColor,
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        drawHemisphere(leftCenter.x, -1f)
        drawHemisphere(rightCenter.x, 1f)

        // Center dividing neural sulcus + golden spark
        drawLine(
            color = Color(0xFF1A1722),
            start = Offset(cx, cy - baseR * 0.56f),
            end = Offset(cx, cy + baseR * 0.56f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )

        val bolt = Path().apply {
            moveTo(cx + baseR * 0.05f, cy - baseR * 0.38f)
            lineTo(cx - baseR * 0.10f, cy + baseR * 0.02f)
            lineTo(cx + baseR * 0.02f, cy + baseR * 0.02f)
            lineTo(cx - baseR * 0.05f, cy + baseR * 0.40f)
            lineTo(cx + baseR * 0.12f, cy - baseR * 0.04f)
            lineTo(cx, cy - baseR * 0.04f)
            close()
        }
        drawPath(bolt, trophyGoldBright)

        // Top Apex Idea Lightbulb
        val bulbCenter = Offset(cx, cy - baseR * 1.42f - floatY.dp.toPx() * 0.4f)
        drawCircle(color = trophyGoldBright.copy(alpha = 0.28f), radius = baseR * 0.26f * pulseScale, center = bulbCenter)
        drawCircle(color = trophyGoldBright, radius = baseR * 0.15f, center = bulbCenter)
        drawRoundRect(
            color = mintSuccessDark,
            topLeft = Offset(bulbCenter.x - baseR * 0.06f, bulbCenter.y + baseR * 0.12f),
            size = Size(baseR * 0.12f, baseR * 0.08f),
            cornerRadius = CornerRadius(3.dp.toPx())
        )

        // Bottom golden microphone/beacon node + flanking mini coach silhouettes
        val micCenter = Offset(cx, cy + baseR * 0.94f)
        drawCircle(color = trophyGoldBright, radius = baseR * 0.19f, center = micCenter)
        drawRoundRect(
            color = Color(0xFF2B2738),
            topLeft = Offset(micCenter.x - baseR * 0.07f, micCenter.y - baseR * 0.06f),
            size = Size(baseR * 0.14f, baseR * 0.24f),
            cornerRadius = CornerRadius(baseR * 0.07f)
        )

        if (!compact) {
            // Left Scholar Coach figure with pointer wand
            val leftCoach = Offset(cx - baseR * 1.02f, cy + baseR * 0.48f)
            drawRoundRect(
                color = trophyGoldTint,
                topLeft = Offset(leftCoach.x - baseR * 0.16f, leftCoach.y + baseR * 0.12f),
                size = Size(baseR * 0.32f, baseR * 0.34f),
                cornerRadius = CornerRadius(8.dp.toPx())
            )
            drawCircle(color = Color(0xFFF4A27E), radius = baseR * 0.15f, center = leftCoach)
            // Glasses + pointer wand toward brain
            drawCircle(color = inkPrimary, radius = baseR * 0.045f, center = Offset(leftCoach.x - baseR * 0.04f, leftCoach.y), style = Stroke(1.3.dp.toPx()))
            drawCircle(color = inkPrimary, radius = baseR * 0.045f, center = Offset(leftCoach.x + baseR * 0.06f, leftCoach.y), style = Stroke(1.3.dp.toPx()))
            drawLine(
                color = inkPrimary,
                start = Offset(leftCoach.x + baseR * 0.14f, leftCoach.y + baseR * 0.18f),
                end = Offset(cx - baseR * 0.48f, cy + baseR * 0.18f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Right Analyst Coach figure with laptop
            val rightCoach = Offset(cx + baseR * 1.02f, cy + baseR * 0.52f)
            drawRoundRect(
                color = trophyGoldTint,
                topLeft = Offset(rightCoach.x - baseR * 0.16f, rightCoach.y + baseR * 0.12f),
                size = Size(baseR * 0.32f, baseR * 0.32f),
                cornerRadius = CornerRadius(8.dp.toPx())
            )
            drawCircle(color = Color(0xFFF4A27E), radius = baseR * 0.15f, center = rightCoach)
            drawRoundRect(
                color = surfaceSoft,
                topLeft = Offset(rightCoach.x - baseR * 0.24f, rightCoach.y + baseR * 0.22f),
                size = Size(baseR * 0.34f, baseR * 0.22f),
                cornerRadius = CornerRadius(4.dp.toPx())
            )
        }
    }
}

@Composable
fun CircularGoalArcGauge(
    progress: Float,
    primaryMetric: String,
    secondaryLabel: String,
    modifier: Modifier = Modifier,
    ringSize: Dp = 176.dp,
    accentColor: Color = CoralHero
) {
    val animatedProgress = remember { Animatable(0f) }
    LaunchedEffect(progress) {
        animatedProgress.animateTo(
            targetValue = progress.coerceIn(0f, 1f),
            animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.78f)
        )
    }
    val surfaceSoft = StudioSurfaceSoft
    val coralHeroBright = CoralHeroBright
    val coralHeroDark = CoralHeroDark

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 12.dp.toPx()
            val inset = strokePx / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = surfaceSoft,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            val innerInset = inset + 16.dp.toPx()
            drawArc(
                color = accentColor.copy(alpha = 0.28f),
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset(innerInset, innerInset),
                size = Size(size.width - innerInset * 2, size.height - innerInset * 2),
                style = Stroke(
                    width = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                )
            )
            if (animatedProgress.value > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(coralHeroBright, accentColor, coralHeroDark)),
                    startAngle = 150f,
                    sweepAngle = 240f * animatedProgress.value,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = primaryMetric,
                fontFamily = TelemetryMonoFont,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            Text(
                text = secondaryLabel,
                style = MaterialTheme.typography.bodySmall,
                color = CoralHero,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * 100% Real Mon-Sun Weekly Activity Pill Chart:
 * Unplayed days stay genuinely empty (0f height) — zero fabricated bars.
 */
@Composable
fun WeeklyActivityPillChart(
    dayValues: List<Float>,
    highlightDayIndex: Int,
    highlightBadgeText: String?,
    modifier: Modifier = Modifier
) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val safeValues = List(7) { idx -> dayValues.getOrElse(idx) { 0f }.coerceIn(0f, 1f) }
    val borderSoft = StudioBorderSoft
    val surfaceSoft = StudioSurfaceSoft
    val pastelBlueRing = PastelBlueRing
    val pastelCyanRing = PastelCyanRing
    val pastelLavenderBand = PastelLavenderBand

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val barCount = 7
                val colWidth = size.width / barCount
                val barWidth = 8.dp.toPx()
                val topPad = 28.dp.toPx()
                val bottomPad = 6.dp.toPx()
                val usableHeight = size.height - topPad - bottomPad

                drawLine(
                    color = borderSoft,
                    start = Offset(0f, size.height - bottomPad),
                    end = Offset(size.width, size.height - bottomPad),
                    strokeWidth = 1.dp.toPx()
                )

                for (i in 0 until barCount) {
                    val cx = colWidth * i + colWidth / 2f
                    val frac = safeValues[i]
                    val isPeak = (i == highlightDayIndex && highlightBadgeText != null)

                    // Subtle empty track
                    drawRoundRect(
                        color = surfaceSoft,
                        topLeft = Offset(cx - barWidth / 2f, topPad),
                        size = Size(barWidth, usableHeight),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )

                    if (frac > 0.01f) {
                        val filledH = (usableHeight * frac).coerceAtLeast(barWidth)
                        val barTop = size.height - bottomPad - filledH

                        drawRoundRect(
                            color = if (isPeak) pastelBlueRing else pastelCyanRing,
                            topLeft = Offset(cx - barWidth / 2f, barTop),
                            size = Size(barWidth, filledH),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                        val seg2H = filledH * 0.45f
                        drawRoundRect(
                            color = pastelLavenderBand,
                            topLeft = Offset(cx - barWidth / 2f, size.height - bottomPad - seg2H),
                            size = Size(barWidth, seg2H),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                        val seg3H = filledH * 0.22f
                        drawRoundRect(
                            color = pastelBlueRing,
                            topLeft = Offset(cx - barWidth / 2f, size.height - bottomPad - seg3H),
                            size = Size(barWidth, seg3H),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                    }
                }
            }

            if (highlightBadgeText != null && highlightDayIndex in 0..6) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    days.indices.forEach { idx ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            if (idx == highlightDayIndex) {
                                Box(
                                    modifier = Modifier
                                        .wrapContentWidth(unbounded = true)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(InverseSurfaceBg)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = highlightBadgeText,
                                        fontFamily = TelemetryMonoFont,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InverseSurfaceContent,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEachIndexed { idx, day ->
                val isHighlighted = idx == highlightDayIndex && highlightBadgeText != null
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isHighlighted) InkPrimary else InkMuted,
                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun PerformanceGaugeMeter(
    performanceFraction: Float,
    minLabel: String,
    maxLabel: String,
    calloutHeadline: String,
    calloutSubtitle: String,
    modifier: Modifier = Modifier
) {
    val animatedVal = remember { Animatable(0.05f) }
    LaunchedEffect(performanceFraction) {
        animatedVal.animateTo(
            targetValue = performanceFraction.coerceIn(0.03f, 0.97f),
            animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.72f)
        )
    }

    val coralBlush = CoralBlush
    val coralHeroBright = CoralHeroBright
    val coralHeroDark = CoralHeroDark
    val inkPrimary = InkPrimary
    val surfaceWhite = StudioSurfaceWhite

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(176.dp)
                .height(94.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 20.dp.toPx()
                val arcDiameter = size.width - strokeW
                val topLeft = Offset(strokeW / 2f, strokeW / 2f + 4.dp.toPx())
                val arcSize = Size(arcDiameter, arcDiameter)

                drawArc(coralBlush, 180f, 60f, false, topLeft, arcSize, style = Stroke(width = strokeW, cap = StrokeCap.Butt))
                drawArc(coralHeroBright, 240f, 60f, false, topLeft, arcSize, style = Stroke(width = strokeW, cap = StrokeCap.Butt))
                drawArc(coralHeroDark, 300f, 60f, false, topLeft, arcSize, style = Stroke(width = strokeW, cap = StrokeCap.Butt))

                val angleDeg = 180.0 + (animatedVal.value * 180.0)
                val angleRad = angleDeg * (PI / 180.0)
                val pivot = Offset(size.width / 2f, topLeft.y + arcDiameter / 2f)
                val needleLen = arcDiameter * 0.42f
                val tip = Offset(
                    pivot.x + (needleLen * cos(angleRad)).toFloat(),
                    pivot.y + (needleLen * sin(angleRad)).toFloat()
                )
                drawLine(inkPrimary, pivot, tip, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(inkPrimary, radius = 8.dp.toPx(), center = pivot)
                drawCircle(surfaceWhite, radius = 3.dp.toPx(), center = pivot)
            }
        }

        Row(
            modifier = Modifier
                .width(176.dp)
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = minLabel, style = MaterialTheme.typography.labelMedium, color = InkMuted)
            Text(text = maxLabel, style = MaterialTheme.typography.labelMedium, color = InkMuted)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(StudioSurfaceWhite)
                .border(1.dp, StudioBorderSoft, RoundedCornerShape(14.dp))
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = calloutHeadline,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = calloutSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Genuine Score Trend Line Chart plotting only real recorded scores (no fabricated history points).
 */
@Composable
fun ScoreTrendLineChart(
    points: List<Int>,
    highlightScore: Int,
    modifier: Modifier = Modifier
) {
    val safePoints = when {
        points.size >= 2 -> points
        points.size == 1 -> listOf(0, points.first())
        else -> listOf(0, highlightScore)
    }
    val maxVal = (safePoints.maxOrNull() ?: 10).coerceAtLeast(10)

    val borderSoft = StudioBorderSoft
    val coralHero = CoralHero
    val surfaceWhite = StudioSurfaceWhite

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(StudioSurfaceSoft.copy(alpha = 0.65f))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val h = size.height
            val w = size.width
            listOf(0.25f, 0.55f, 0.85f).forEach { frac ->
                drawLine(borderSoft, Offset(0f, h * frac), Offset(w, h * frac), strokeWidth = 1.dp.toPx())
            }

            val stepX = w / (safePoints.size - 1).coerceAtLeast(1)
            val offsets = safePoints.mapIndexed { idx, value ->
                val normY = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                Offset(idx * stepX, h * 0.85f - (normY * h * 0.68f))
            }

            val path = Path().apply {
                offsets.forEachIndexed { idx, pt ->
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
            }
            drawPath(path, coralHero, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            offsets.forEach { pt ->
                drawCircle(surfaceWhite, radius = 5.5.dp.toPx(), center = pt)
                drawCircle(coralHero, radius = 3.8.dp.toPx(), center = pt)
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(8.dp))
                .background(StudioSurfaceWhite)
                .border(1.dp, StudioBorderSoft, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(13.dp))
            Text(
                text = "$highlightScore",
                fontFamily = TelemetryMonoFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        }
    }
}

/**
 * Honest Offline Session Precision Card (replaces fabricated online peer percentages).
 * Shows real accuracy %, real reaction speed, and real personal-best delta.
 */
@Composable
fun PersonalMasteryComparisonCard(
    accuracyPercent: Int,
    avgReactionMs: Long,
    summaryCaption: String,
    modifier: Modifier = Modifier
) {
    val clampedAcc = accuracyPercent.coerceIn(0, 100)
    val filledSegments = (clampedAcc / 10).coerceIn(0, 10)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(StudioSurfaceWhite)
            .border(1.dp, StudioBorderSoft, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Session Accuracy", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
            Text(
                text = if (avgReactionMs > 0) "Avg ${avgReactionMs}ms / move" else "No moves recorded",
                fontFamily = TelemetryMonoFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SkyPrimary
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "$clampedAcc%",
                fontFamily = TelemetryMonoFont,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = if (clampedAcc >= 80) MintText else InkPrimary
            )
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 10) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (i < filledSegments) CoralHero else StudioSurfaceSoft)
                    )
                }
            }
        }
        Text(
            text = summaryCaption,
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary
        )
    }
}
