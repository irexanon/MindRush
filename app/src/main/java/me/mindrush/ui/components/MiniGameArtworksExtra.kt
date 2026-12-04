package me.mindrush.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import me.mindrush.ui.theme.LightMindRushPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val CoralHero get() = LightMindRushPalette.coralHero
private val CoralHeroBright get() = LightMindRushPalette.coralHeroBright
private val InkPrimary get() = LightMindRushPalette.inkPrimary
private val MemoryViolet get() = LightMindRushPalette.memoryViolet
private val MintSuccess get() = LightMindRushPalette.mintSuccess
private val SkyPrimary get() = LightMindRushPalette.skyPrimary
private val StudioSurfaceWhite get() = LightMindRushPalette.surfaceWhite
private val TrophyGold get() = LightMindRushPalette.trophyGold
private val TrophyGoldDark get() = LightMindRushPalette.trophyGoldDark

// 31. Bigger Side: Two comparison cards with > chevron
internal fun DrawScope.drawBiggerSumArt(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = SkyPrimary,
        topLeft = Offset(cx - r * 0.85f, cy - r * 0.45f),
        size = Size(r * 0.68f, r * 0.90f),
        cornerRadius = CornerRadius(r * 0.16f, r * 0.16f)
    )
    drawRoundRect(
        color = CoralHero,
        topLeft = Offset(cx + r * 0.17f, cy - r * 0.45f),
        size = Size(r * 0.68f, r * 0.90f),
        cornerRadius = CornerRadius(r * 0.16f, r * 0.16f)
    )
    val chev = Path().apply {
        moveTo(cx - r * 0.10f, cy - r * 0.22f)
        lineTo(cx + r * 0.12f, cy)
        lineTo(cx - r * 0.10f, cy + r * 0.22f)
    }
    drawPath(chev, InkPrimary, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
}

// 32. Next in Line: Ascending step blocks + glowing final "?" block
internal fun DrawScope.drawNumberSequenceArt(cx: Float, cy: Float, r: Float) {
    val heights = listOf(0.32f, 0.54f, 0.78f, 1.02f)
    val colors = listOf(SkyPrimary, MemoryViolet, MintSuccess, CoralHero)
    val w = r * 0.34f
    val gap = r * 0.08f
    val startX = cx - (w * 4 + gap * 3) / 2f
    val baseY = cy + r * 0.55f
    heights.forEachIndexed { idx, h ->
        drawRoundRect(
            color = colors[idx],
            topLeft = Offset(startX + idx * (w + gap), baseY - r * h),
            size = Size(w, r * h),
            cornerRadius = CornerRadius(r * 0.10f, r * 0.10f)
        )
    }
}

// 33. Coin Dash: Overlapping stacked gold & coral coins
internal fun DrawScope.drawExactChangeArt(cx: Float, cy: Float, r: Float) {
    drawCircle(TrophyGoldDark, r * 0.50f, Offset(cx - r * 0.28f, cy + r * 0.14f))
    drawCircle(TrophyGold, r * 0.44f, Offset(cx - r * 0.28f, cy + r * 0.14f))
    drawCircle(CoralHero, r * 0.50f, Offset(cx + r * 0.24f, cy - r * 0.10f))
    drawCircle(StudioSurfaceWhite.copy(alpha = 0.28f), r * 0.34f, Offset(cx + r * 0.24f, cy - r * 0.10f))
}

// 34. Quick Check: Split Green Check & Coral Cross pill
internal fun DrawScope.drawTrueFalseMathArt(cx: Float, cy: Float, r: Float) {
    drawCircle(MintSuccess, r * 0.44f, Offset(cx - r * 0.36f, cy))
    val check = Path().apply {
        moveTo(cx - r * 0.52f, cy)
        lineTo(cx - r * 0.40f, cy + r * 0.14f)
        lineTo(cx - r * 0.18f, cy - r * 0.14f)
    }
    drawPath(check, Color.White, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

    drawCircle(CoralHero, r * 0.44f, Offset(cx + r * 0.36f, cy))
    drawLine(Color.White, Offset(cx + r * 0.22f, cy - r * 0.14f), Offset(cx + r * 0.50f, cy + r * 0.14f), 3.dp.toPx(), StrokeCap.Round)
    drawLine(Color.White, Offset(cx + r * 0.50f, cy - r * 0.14f), Offset(cx + r * 0.22f, cy + r * 0.14f), 3.dp.toPx(), StrokeCap.Round)
}

// 35. Bullseye Bar: Horizontal track with green zone and coral needle
internal fun DrawScope.drawStopTheBarArt(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = InkPrimary.copy(alpha = 0.14f),
        topLeft = Offset(cx - r * 0.86f, cy - r * 0.20f),
        size = Size(r * 1.72f, r * 0.40f),
        cornerRadius = CornerRadius(r * 0.20f, r * 0.20f)
    )
    drawRoundRect(
        color = MintSuccess,
        topLeft = Offset(cx - r * 0.26f, cy - r * 0.20f),
        size = Size(r * 0.56f, r * 0.40f),
        cornerRadius = CornerRadius(r * 0.14f, r * 0.14f)
    )
    drawRoundRect(
        color = CoralHero,
        topLeft = Offset(cx - r * 0.08f, cy - r * 0.52f),
        size = Size(r * 0.16f, r * 1.04f),
        cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
    )
}

// 36. Flash Tap: 3x3 mini-grid with glowing green target and red decoy
internal fun DrawScope.drawWhackSignalArt(cx: Float, cy: Float, r: Float) {
    val cell = r * 0.42f
    val gap = r * 0.10f
    val start = -cell * 1.5f - gap
    for (row in 0 until 3) {
        for (col in 0 until 3) {
            val idx = row * 3 + col
            val c = when (idx) {
                4 -> MintSuccess
                2 -> CoralHero
                else -> InkPrimary.copy(alpha = 0.14f)
            }
            drawRoundRect(
                color = c,
                topLeft = Offset(cx + start + col * (cell + gap), cy + start + row * (cell + gap)),
                size = Size(cell, cell),
                cornerRadius = CornerRadius(r * 0.10f, r * 0.10f)
            )
        }
    }
}

// 37. Green Light: Vertical traffic signal glowing green at bottom
internal fun DrawScope.drawQuickReflexArt(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = InkPrimary,
        topLeft = Offset(cx - r * 0.38f, cy - r * 0.84f),
        size = Size(r * 0.76f, r * 1.68f),
        cornerRadius = CornerRadius(r * 0.28f, r * 0.28f)
    )
    drawCircle(CoralHero.copy(alpha = 0.35f), r * 0.20f, Offset(cx, cy - r * 0.46f))
    drawCircle(TrophyGold.copy(alpha = 0.35f), r * 0.20f, Offset(cx, cy))
    drawCircle(MintSuccess, r * 0.22f, Offset(cx, cy + r * 0.46f))
}

// 38. Split Sort: Diverging arrows left (Sky) & right (Coral)
internal fun DrawScope.drawEvenOrOddArt(cx: Float, cy: Float, r: Float) {
    drawCircle(MemoryViolet, r * 0.30f, Offset(cx, cy - r * 0.36f))
    drawLine(SkyPrimary, Offset(cx, cy - r * 0.08f), Offset(cx - r * 0.56f, cy + r * 0.50f), 4.dp.toPx(), StrokeCap.Round)
    drawLine(CoralHero, Offset(cx, cy - r * 0.08f), Offset(cx + r * 0.56f, cy + r * 0.50f), 4.dp.toPx(), StrokeCap.Round)
    drawCircle(SkyPrimary, r * 0.20f, Offset(cx - r * 0.56f, cy + r * 0.50f))
    drawCircle(CoralHero, r * 0.20f, Offset(cx + r * 0.56f, cy + r * 0.50f))
}

// 39. A to Z Race: Double letter tiles with directional arrow
internal fun DrawScope.drawAlphabetOrderArt(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = SkyPrimary,
        topLeft = Offset(cx - r * 0.80f, cy - r * 0.44f),
        size = Size(r * 0.68f, r * 0.88f),
        cornerRadius = CornerRadius(r * 0.16f, r * 0.16f)
    )
    drawRoundRect(
        color = TrophyGold,
        topLeft = Offset(cx + r * 0.12f, cy - r * 0.44f),
        size = Size(r * 0.68f, r * 0.88f),
        cornerRadius = CornerRadius(r * 0.16f, r * 0.16f)
    )
    drawLine(InkPrimary, Offset(cx - r * 0.30f, cy + r * 0.66f), Offset(cx + r * 0.30f, cy + r * 0.66f), 3.dp.toPx(), StrokeCap.Round)
}

// 40. Clock Read: Crisp analog clock dial with Coral & Sky hands
internal fun DrawScope.drawClockFlipArt(cx: Float, cy: Float, r: Float) {
    drawCircle(StudioSurfaceWhite, r * 0.78f, Offset(cx, cy))
    drawCircle(InkPrimary, r * 0.78f, Offset(cx, cy), style = Stroke(width = 3.dp.toPx()))
    drawLine(CoralHero, Offset(cx, cy), Offset(cx + r * 0.36f, cy - r * 0.18f), 4.dp.toPx(), StrokeCap.Round)
    drawLine(SkyPrimary, Offset(cx, cy), Offset(cx, cy - r * 0.54f), 3.dp.toPx(), StrokeCap.Round)
    drawCircle(InkPrimary, r * 0.11f, Offset(cx, cy))
}

// 41. Mirror Image: Vertical mirror line with two mirrored L-shapes
internal fun DrawScope.drawMirrorMatchArt(cx: Float, cy: Float, r: Float) {
    drawLine(InkPrimary.copy(alpha = 0.35f), Offset(cx, cy - r * 0.78f), Offset(cx, cy + r * 0.78f), 2.5.dp.toPx(), StrokeCap.Round)
    val leftL = Path().apply {
        moveTo(cx - r * 0.68f, cy - r * 0.45f)
        lineTo(cx - r * 0.22f, cy - r * 0.45f)
        lineTo(cx - r * 0.22f, cy + r * 0.45f)
        lineTo(cx - r * 0.44f, cy + r * 0.45f)
        lineTo(cx - r * 0.44f, cy - r * 0.20f)
        lineTo(cx - r * 0.68f, cy - r * 0.20f)
        close()
    }
    val rightL = Path().apply {
        moveTo(cx + r * 0.68f, cy - r * 0.45f)
        lineTo(cx + r * 0.22f, cy - r * 0.45f)
        lineTo(cx + r * 0.22f, cy + r * 0.45f)
        lineTo(cx + r * 0.44f, cy + r * 0.45f)
        lineTo(cx + r * 0.44f, cy - r * 0.20f)
        lineTo(cx + r * 0.68f, cy - r * 0.20f)
        close()
    }
    drawPath(leftL, MemoryViolet)
    drawPath(rightL, SkyPrimary)
}

// 42. Spin Match: Circular rotation arc around a center block
internal fun DrawScope.drawRotateFitArt(cx: Float, cy: Float, r: Float) {
    drawArc(
        color = CoralHero,
        startAngle = -60f,
        sweepAngle = 250f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.74f, cy - r * 0.74f),
        size = Size(r * 1.48f, r * 1.48f),
        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
    )
    drawRoundRect(
        color = InkPrimary,
        topLeft = Offset(cx - r * 0.30f, cy - r * 0.30f),
        size = Size(r * 0.60f, r * 0.60f),
        cornerRadius = CornerRadius(r * 0.14f, r * 0.14f)
    )
    drawCircle(CoralHeroBright, r * 0.14f, Offset(cx + r * 0.14f, cy - r * 0.14f))
}

// 43. Center Drop: Precision gauge arc + needle
internal fun DrawScope.drawPrecisionSliderArt(cx: Float, cy: Float, r: Float) {
    drawArc(
        color = MintSuccess,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.74f, cy - r * 0.40f),
        size = Size(r * 1.48f, r * 1.48f),
        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
    )
    drawLine(CoralHero, Offset(cx, cy + r * 0.34f), Offset(cx + r * 0.38f, cy - r * 0.28f), 4.dp.toPx(), StrokeCap.Round)
    drawCircle(InkPrimary, r * 0.14f, Offset(cx, cy + r * 0.34f))
}

// 44. Spot the Odd: 2x2 circles with 1 Coral star-like square
internal fun DrawScope.drawOddOneOutArt(cx: Float, cy: Float, r: Float) {
    val off = r * 0.38f
    drawCircle(SkyPrimary, r * 0.26f, Offset(cx - off, cy - off))
    drawCircle(SkyPrimary, r * 0.26f, Offset(cx + off, cy - off))
    drawCircle(SkyPrimary, r * 0.26f, Offset(cx - off, cy + off))
    drawRoundRect(
        color = CoralHero,
        topLeft = Offset(cx + off - r * 0.26f, cy + off - r * 0.26f),
        size = Size(r * 0.52f, r * 0.52f),
        cornerRadius = CornerRadius(r * 0.12f, r * 0.12f)
    )
}

// 45. Majority Rule: Cluster of 4 TrophyGold circles + 1 Sky circle
internal fun DrawScope.drawMostCommonArt(cx: Float, cy: Float, r: Float) {
    drawCircle(TrophyGold, r * 0.24f, Offset(cx - r * 0.44f, cy - r * 0.26f))
    drawCircle(TrophyGold, r * 0.24f, Offset(cx + r * 0.44f, cy - r * 0.26f))
    drawCircle(TrophyGold, r * 0.24f, Offset(cx, cy + r * 0.34f))
    drawCircle(TrophyGold, r * 0.24f, Offset(cx, cy - r * 0.44f))
    drawCircle(SkyPrimary, r * 0.20f, Offset(cx + r * 0.46f, cy + r * 0.34f))
}

// 46. Letter Spot: Magnifying glass over hidden glyph dot
internal fun DrawScope.drawWordHuntArt(cx: Float, cy: Float, r: Float) {
    drawCircle(CoralHero.copy(alpha = 0.18f), r * 0.54f, Offset(cx - r * 0.12f, cy - r * 0.12f))
    drawCircle(CoralHero, r * 0.54f, Offset(cx - r * 0.12f, cy - r * 0.12f), style = Stroke(width = 4.dp.toPx()))
    drawLine(
        InkPrimary,
        Offset(cx + r * 0.28f, cy + r * 0.28f),
        Offset(cx + r * 0.72f, cy + r * 0.72f),
        5.dp.toPx(),
        StrokeCap.Round
    )
    drawCircle(InkPrimary, r * 0.16f, Offset(cx - r * 0.12f, cy - r * 0.12f))
}

// 47. Shadow Pair: Bright diamond casting a dark offset shadow
internal fun DrawScope.drawShadowMatchArt(cx: Float, cy: Float, r: Float) {
    fun diamondPath(ox: Float, oy: Float, rad: Float) = Path().apply {
        moveTo(ox, oy - rad)
        lineTo(ox + rad * 0.78f, oy)
        lineTo(ox, oy + rad)
        lineTo(ox - rad * 0.78f, oy)
        close()
    }
    drawPath(diamondPath(cx + r * 0.24f, cy + r * 0.16f, r * 0.62f), InkPrimary.copy(alpha = 0.85f))
    drawPath(diamondPath(cx - r * 0.16f, cy - r * 0.12f, r * 0.62f), TrophyGold)
}

// 48. Digit Flash: Glowing code screen with 3 lit code bars
internal fun DrawScope.drawNumberFlashArt(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = MemoryViolet,
        topLeft = Offset(cx - r * 0.82f, cy - r * 0.46f),
        size = Size(r * 1.64f, r * 0.92f),
        cornerRadius = CornerRadius(r * 0.20f, r * 0.20f)
    )
    listOf(-0.44f, 0f, 0.44f).forEach { dx ->
        drawCircle(Color.White, r * 0.14f, Offset(cx + r * dx, cy))
    }
}

// 49. Tile Flash: 3x3 matrix with 4 MemoryViolet lit tiles
internal fun DrawScope.drawGridMemoryArt(cx: Float, cy: Float, r: Float) {
    val cell = r * 0.40f
    val gap = r * 0.10f
    val start = -cell * 1.5f - gap
    val lit = setOf(0, 4, 5, 7)
    for (row in 0 until 3) {
        for (col in 0 until 3) {
            val idx = row * 3 + col
            drawRoundRect(
                color = if (idx in lit) MemoryViolet else InkPrimary.copy(alpha = 0.14f),
                topLeft = Offset(cx + start + col * (cell + gap), cy + start + row * (cell + gap)),
                size = Size(cell, cell),
                cornerRadius = CornerRadius(r * 0.10f, r * 0.10f)
            )
        }
    }
}

// 50. Color Recall: 3 overlapping vibrant color badges (Coral, Sky, Gold)
internal fun DrawScope.drawColorEchoArt(cx: Float, cy: Float, r: Float) {
    drawCircle(CoralHero, r * 0.38f, Offset(cx - r * 0.46f, cy + r * 0.06f))
    drawCircle(SkyPrimary, r * 0.38f, Offset(cx, cy - r * 0.14f))
    drawCircle(TrophyGold, r * 0.38f, Offset(cx + r * 0.46f, cy + r * 0.06f))
}
