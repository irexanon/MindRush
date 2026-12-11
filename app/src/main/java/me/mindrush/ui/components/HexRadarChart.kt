package me.mindrush.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.mindrush.model.CognitiveAxis
import me.mindrush.model.CognitiveRadarScores
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.IsDarkTheme
import me.mindrush.ui.theme.SkyPrimary
import me.mindrush.ui.theme.SkySoftTint
import me.mindrush.ui.theme.StudioBorderSoft
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun HexRadarChart(
    playerScores: CognitiveRadarScores,
    modifier: Modifier = Modifier,
    rivalScores: CognitiveRadarScores? = null,
    playerLabel: String = "YOU",
    rivalLabel: String = "RIVAL",
    chartSize: Dp = 236.dp
) {
    val axes = CognitiveAxis.entries
    val rawPlayer = playerScores.toNormalizedList()
    val rawRival = rivalScores?.toNormalizedList()

    val anim0 by animateFloatAsState(rawPlayer[0], spring(stiffness = Spring.StiffnessLow), label = "r0")
    val anim1 by animateFloatAsState(rawPlayer[1], spring(stiffness = Spring.StiffnessLow), label = "r1")
    val anim2 by animateFloatAsState(rawPlayer[2], spring(stiffness = Spring.StiffnessLow), label = "r2")
    val anim3 by animateFloatAsState(rawPlayer[3], spring(stiffness = Spring.StiffnessLow), label = "r3")
    val anim4 by animateFloatAsState(rawPlayer[4], spring(stiffness = Spring.StiffnessLow), label = "r4")
    val anim5 by animateFloatAsState(rawPlayer[5], spring(stiffness = Spring.StiffnessLow), label = "r5")
    val playerNormalized = listOf(anim0, anim1, anim2, anim3, anim4, anim5)

    val gridLineColor = StudioBorderSoft
    val outerGridColor = if (IsDarkTheme) Color(0xFF474168) else Color(0xFFCCD7E8)
    val surfaceWhite = StudioSurfaceWhite
    val surfaceSoft = StudioSurfaceSoft
    val skyPrimary = SkyPrimary
    val skySoftTint = SkySoftTint
    val coralHero = CoralHero

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(chartSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = min(size.width, size.height) * 0.34f
                val ringLevels = listOf(0.25f, 0.50f, 0.75f, 1.0f)

                fun vertexAt(axisIndex: Int, fraction: Float): Offset {
                    val angleRad = (-90.0 + axisIndex * 60.0) * (PI / 180.0)
                    return Offset(
                        x = center.x + (maxRadius * fraction * cos(angleRad)).toFloat(),
                        y = center.y + (maxRadius * fraction * sin(angleRad)).toFloat()
                    )
                }

                val bgHex = Path().apply {
                    for (i in 0 until 6) {
                        val pt = vertexAt(i, 1f)
                        if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                    close()
                }
                drawPath(
                    path = bgHex,
                    brush = Brush.radialGradient(
                        colors = listOf(surfaceWhite, surfaceSoft.copy(alpha = 0.75f)),
                        center = center,
                        radius = maxRadius
                    )
                )

                ringLevels.forEach { level ->
                    val ringPath = Path()
                    for (i in 0 until 6) {
                        val pt = vertexAt(i, level)
                        if (i == 0) ringPath.moveTo(pt.x, pt.y) else ringPath.lineTo(pt.x, pt.y)
                    }
                    ringPath.close()
                    drawPath(
                        path = ringPath,
                        color = if (level == 1f) outerGridColor else gridLineColor,
                        style = Stroke(width = if (level == 1f) 1.5.dp.toPx() else 1.dp.toPx())
                    )
                }

                for (i in 0 until 6) {
                    drawLine(
                        color = gridLineColor,
                        start = center,
                        end = vertexAt(i, 1f),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (rawRival != null) {
                    val rivalPath = Path()
                    for (i in 0 until 6) {
                        val pt = vertexAt(i, rawRival[i])
                        if (i == 0) rivalPath.moveTo(pt.x, pt.y) else rivalPath.lineTo(pt.x, pt.y)
                    }
                    rivalPath.close()
                    drawPath(path = rivalPath, color = coralHero.copy(alpha = 0.18f))
                    drawPath(
                        path = rivalPath,
                        color = coralHero,
                        style = Stroke(
                            width = 2.2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    for (i in 0 until 6) {
                        drawCircle(
                            color = coralHero,
                            radius = 3.2.dp.toPx(),
                            center = vertexAt(i, rawRival[i])
                        )
                    }
                }

                val playerPath = Path()
                for (i in 0 until 6) {
                    val pt = vertexAt(i, playerNormalized[i])
                    if (i == 0) playerPath.moveTo(pt.x, pt.y) else playerPath.lineTo(pt.x, pt.y)
                }
                playerPath.close()
                drawPath(
                    path = playerPath,
                    brush = Brush.radialGradient(
                        colors = listOf(skyPrimary.copy(alpha = 0.34f), skySoftTint.copy(alpha = 0.45f)),
                        center = center,
                        radius = maxRadius
                    )
                )
                drawPath(
                    path = playerPath,
                    color = skyPrimary,
                    style = Stroke(
                        width = 2.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                for (i in 0 until 6) {
                    val pt = vertexAt(i, playerNormalized[i])
                    drawCircle(color = skyPrimary, radius = 4.2.dp.toPx(), center = pt)
                    drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RadarStatBadge(axes[0], playerScores.speed)
                RadarStatBadge(axes[3], playerScores.accuracy)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = chartSize * 0.17f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RadarStatBadge(axes[5], playerScores.memory)
                RadarStatBadge(axes[1], playerScores.judgment)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = chartSize * 0.17f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RadarStatBadge(axes[4], playerScores.observation)
                RadarStatBadge(axes[2], playerScores.calculation)
            }
        }

        if (rivalScores != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendPill(label = "$playerLabel (${playerScores.averageScore()})", dotColor = SkyPrimary)
                LegendPill(label = "$rivalLabel (${rivalScores.averageScore()})", dotColor = CoralHero)
            }
        }
    }
}

@Composable
private fun RadarStatBadge(axis: CognitiveAxis, score: Int) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(StudioSurfaceWhite)
            .border(1.dp, StudioBorderSoft, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${axis.symbol} ${axis.shortLabel}",
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = InkSecondary,
            letterSpacing = 0.4.sp,
            lineHeight = 10.sp
        )
        Text(
            text = score.toString(),
            fontFamily = TelemetryMonoFont,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
            lineHeight = 13.sp
        )
    }
}

@Composable
private fun LegendPill(label: String, dotColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(dotColor, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = InkPrimary
        )
    }
}
