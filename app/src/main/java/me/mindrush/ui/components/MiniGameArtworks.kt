package me.mindrush.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import me.mindrush.model.MiniGameType
import me.mindrush.ui.theme.IsDarkTheme
import me.mindrush.ui.theme.LightMindRushPalette
import me.mindrush.ui.theme.PastelLavenderBg
import me.mindrush.ui.theme.PastelLemonBg
import me.mindrush.ui.theme.PastelLimeBg
import me.mindrush.ui.theme.PastelPeachBg
import me.mindrush.ui.theme.StudioSurfaceSoft
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val CoralHero get() = LightMindRushPalette.coralHero
private val CoralHeroBright get() = LightMindRushPalette.coralHeroBright
private val CoralHeroDark get() = LightMindRushPalette.coralHeroDark
private val InkPrimary get() = LightMindRushPalette.inkPrimary
private val MemoryViolet get() = LightMindRushPalette.memoryViolet
private val MemoryVioletDark get() = LightMindRushPalette.memoryVioletDark
private val MintSuccess get() = LightMindRushPalette.mintSuccess
private val MintSuccessDark get() = LightMindRushPalette.mintSuccessDark
private val SkyPrimary get() = LightMindRushPalette.skyPrimary
private val SkyPrimaryBright get() = LightMindRushPalette.skyPrimaryBright
private val SkyPrimaryDark get() = LightMindRushPalette.skyPrimaryDark
private val StudioSurfaceWhite get() = LightMindRushPalette.surfaceWhite
private val TrophyGold get() = LightMindRushPalette.trophyGold
private val TrophyGoldBright get() = LightMindRushPalette.trophyGoldBright
private val TrophyGoldDark get() = LightMindRushPalette.trophyGoldDark

/**
 * 31 Genuinely Unique Custom Vector Illustrations:
 * One bespoke, instantly recognizable artwork for EVERY SINGLE ONE of the 30 MindRush mini-games
 * plus the Grade Up Promotion Exam (`gameType == null`).
 */
@Composable
fun MiniGameArtworkCanvas(
    gameType: MiniGameType?,
    modifier: Modifier = Modifier
) {
    val variant = gameType?.pastelVariant ?: 3
    val isDark = IsDarkTheme
    val (bgTop, bgBottom) = when (variant) {
        0 -> (if (isDark) StudioSurfaceSoft else Color(0xFFFFF2EB)) to PastelPeachBg
        1 -> (if (isDark) StudioSurfaceSoft else Color(0xFFF5F0FF)) to PastelLavenderBg
        2 -> (if (isDark) StudioSurfaceSoft else Color(0xFFF4FDE2)) to PastelLimeBg
        else -> (if (isDark) StudioSurfaceSoft else Color(0xFFFFFAE0)) to PastelLemonBg
    }
    val haloColor = if (isDark) Color(0xFFF3F0FA).copy(alpha = 0.90f) else Color.White.copy(alpha = 0.72f)

    Canvas(modifier = modifier) {
        drawRect(brush = Brush.verticalGradient(listOf(bgTop, bgBottom)))
        val cx = size.width * 0.5f
        val cy = size.height * 0.44f
        val r = size.minDimension * 0.28f

        // Soft luminous halo behind emblem
        drawCircle(
            color = haloColor,
            radius = r * 1.28f,
            center = Offset(cx, cy)
        )

        when (gameType) {
            null -> drawGradeExamCrown(cx, cy, r)
            MiniGameType.OPERATIONS -> drawOperationsArt(cx, cy, r)
            MiniGameType.FLICK_MASTER -> drawFlickMasterArt(cx, cy, r)
            MiniGameType.SIMPLICITY -> drawSimplicityArt(cx, cy, r)
            MiniGameType.REVERSE_RPS -> drawReverseRpsArt(cx, cy, r)
            MiniGameType.TOUCH_THE_NUMBER -> drawTouchNumberArt(cx, cy, r)
            MiniGameType.FOLLOW_THE_LEADER -> drawFollowLeaderArt(cx, cy, r)
            MiniGameType.ADDITION_ADDICTION -> drawAdditionAddictionArt(cx, cy, r)
            MiniGameType.MATCHING -> drawMatchingArt(cx, cy, r)
            MiniGameType.COLOR_OF_DECEPTION -> drawStroopArt(cx, cy, r)
            MiniGameType.CONCENTRATION -> drawConcentrationArt(cx, cy, r)
            MiniGameType.HIGH_OR_LOW -> drawHighOrLowArt(cx, cy, r)
            MiniGameType.BIRD_WATCHING -> drawBirdWatchingArt(cx, cy, r)
            MiniGameType.ADDITION_LINK -> drawAdditionLinkArt(cx, cy, r)
            MiniGameType.REFLECTION -> drawReflectionArt(cx, cy, r)
            MiniGameType.UNFOLLOW_THE_LEADER -> drawUnfollowLeaderArt(cx, cy, r)
            MiniGameType.TAP_THE_COLOR -> drawTapColorArt(cx, cy, r)
            MiniGameType.RAINFALL -> drawRainfallArt(cx, cy, r)
            MiniGameType.PATH_TO_SAFETY -> drawPathSafetyArt(cx, cy, r)
            MiniGameType.TOUCH_THE_NUMBER_PLUS -> drawTouchNumberPlusArt(cx, cy, r)
            MiniGameType.RAPID_SORTING -> drawRapidSortingArt(cx, cy, r)
            MiniGameType.QUICK_EYE -> drawQuickEyeArt(cx, cy, r)
            MiniGameType.WEATHERCAST -> drawWeathercastArt(cx, cy, r)
            MiniGameType.SPINNING_BLOCK -> drawSpinningBlockArt(cx, cy, r)
            MiniGameType.DRIVE_THE_GEAR -> drawGearTrainArt(cx, cy, r)
            MiniGameType.CARD_CALCULATIONS -> drawCardCalcArt(cx, cy, r)
            MiniGameType.MAKE_10 -> drawMake10Art(cx, cy, r)
            MiniGameType.BREAK_THE_BLOCK -> drawBreakBlockArt(cx, cy, r)
            MiniGameType.HEXA_CHAIN -> drawHexaChainArt(cx, cy, r)
            MiniGameType.COLOR_SWITCH -> drawColorSwitchArt(cx, cy, r)
            MiniGameType.MISSING_PIECES -> drawMissingPiecesArt(cx, cy, r)
            MiniGameType.BIGGER_SUM -> drawBiggerSumArt(cx, cy, r)
            MiniGameType.NUMBER_SEQUENCE -> drawNumberSequenceArt(cx, cy, r)
            MiniGameType.EXACT_CHANGE -> drawExactChangeArt(cx, cy, r)
            MiniGameType.TRUE_OR_FALSE_MATH -> drawTrueFalseMathArt(cx, cy, r)
            MiniGameType.STOP_THE_BAR -> drawStopTheBarArt(cx, cy, r)
            MiniGameType.WHACK_THE_SIGNAL -> drawWhackSignalArt(cx, cy, r)
            MiniGameType.QUICK_REFLEX -> drawQuickReflexArt(cx, cy, r)
            MiniGameType.EVEN_OR_ODD -> drawEvenOrOddArt(cx, cy, r)
            MiniGameType.ALPHABET_ORDER -> drawAlphabetOrderArt(cx, cy, r)
            MiniGameType.CLOCK_FLIP -> drawClockFlipArt(cx, cy, r)
            MiniGameType.MIRROR_MATCH -> drawMirrorMatchArt(cx, cy, r)
            MiniGameType.ROTATE_FIT -> drawRotateFitArt(cx, cy, r)
            MiniGameType.PRECISION_SLIDER -> drawPrecisionSliderArt(cx, cy, r)
            MiniGameType.ODD_ONE_OUT -> drawOddOneOutArt(cx, cy, r)
            MiniGameType.MOST_COMMON -> drawMostCommonArt(cx, cy, r)
            MiniGameType.WORD_HUNT -> drawWordHuntArt(cx, cy, r)
            MiniGameType.SHADOW_MATCH -> drawShadowMatchArt(cx, cy, r)
            MiniGameType.NUMBER_FLASH -> drawNumberFlashArt(cx, cy, r)
            MiniGameType.GRID_MEMORY -> drawGridMemoryArt(cx, cy, r)
            MiniGameType.COLOR_ECHO -> drawColorEchoArt(cx, cy, r)
        }
    }
}

private fun DrawScope.drawGradeExamCrown(cx: Float, cy: Float, r: Float) {
    drawCircle(TrophyGoldBright.copy(alpha = 0.35f), r * 0.96f, Offset(cx, cy))
    val crown = Path().apply {
        moveTo(cx - r * 0.68f, cy + r * 0.38f)
        lineTo(cx - r * 0.78f, cy - r * 0.28f)
        lineTo(cx - r * 0.28f, cy + r * 0.04f)
        lineTo(cx, cy - r * 0.56f)
        lineTo(cx + r * 0.28f, cy + r * 0.04f)
        lineTo(cx + r * 0.78f, cy - r * 0.28f)
        lineTo(cx + r * 0.68f, cy + r * 0.38f)
        close()
    }
    drawPath(crown, TrophyGold)
    drawRoundRect(TrophyGoldDark, Offset(cx - r * 0.68f, cy + r * 0.32f), Size(r * 1.36f, r * 0.16f), CornerRadius(6f, 6f))
    drawCircle(Color.White, r * 0.13f, Offset(cx, cy - r * 0.58f))
    drawCircle(CoralHero, r * 0.10f, Offset(cx - r * 0.78f, cy - r * 0.30f))
    drawCircle(SkyPrimary, r * 0.10f, Offset(cx + r * 0.78f, cy - r * 0.30f))
}

// 0. Operations: 2x2 glowing arithmetic operator tiles (+, -, ×, ÷)
private fun DrawScope.drawOperationsArt(cx: Float, cy: Float, r: Float) {
    val tile = r * 0.66f
    val gap = r * 0.14f
    val half = tile + gap / 2f
    val sw = 3.dp.toPx()
    val tiles = listOf(
        Triple(Offset(cx - half, cy - half), CoralHero, 0),
        Triple(Offset(cx + gap / 2f, cy - half), SkyPrimary, 1),
        Triple(Offset(cx - half, cy + gap / 2f), MintSuccess, 2),
        Triple(Offset(cx + gap / 2f, cy + gap / 2f), MemoryViolet, 3)
    )
    tiles.forEach { (tl, col, op) ->
        drawRoundRect(col, tl, Size(tile, tile), CornerRadius(10.dp.toPx(), 10.dp.toPx()))
        val tx = tl.x + tile / 2f
        val ty = tl.y + tile / 2f
        val a = tile * 0.22f
        when (op) {
            0 -> { // +
                drawLine(Color.White, Offset(tx - a, ty), Offset(tx + a, ty), sw, StrokeCap.Round)
                drawLine(Color.White, Offset(tx, ty - a), Offset(tx, ty + a), sw, StrokeCap.Round)
            }
            1 -> drawLine(Color.White, Offset(tx - a, ty), Offset(tx + a, ty), sw, StrokeCap.Round) // -
            2 -> { // ×
                drawLine(Color.White, Offset(tx - a * 0.85f, ty - a * 0.85f), Offset(tx + a * 0.85f, ty + a * 0.85f), sw, StrokeCap.Round)
                drawLine(Color.White, Offset(tx + a * 0.85f, ty - a * 0.85f), Offset(tx - a * 0.85f, ty + a * 0.85f), sw, StrokeCap.Round)
            }
            else -> { // ÷
                drawLine(Color.White, Offset(tx - a, ty), Offset(tx + a, ty), sw, StrokeCap.Round)
                drawCircle(Color.White, sw * 0.65f, Offset(tx, ty - a * 0.8f))
                drawCircle(Color.White, sw * 0.65f, Offset(tx, ty + a * 0.8f))
            }
        }
    }
}

// 1. Flick Master: Opposing Sky Forward & Coral Reverse arrow cards
private fun DrawScope.drawFlickMasterArt(cx: Float, cy: Float, r: Float) {
    val sw = 3.2.dp.toPx()
    rotate(-8f, Offset(cx - r * 0.3f, cy - r * 0.1f)) {
        drawRoundRect(SkyPrimary, Offset(cx - r * 0.85f, cy - r * 0.65f), Size(r * 0.92f, r * 0.92f), CornerRadius(14.dp.toPx(), 14.dp.toPx()))
        val ax = cx - r * 0.39f; val ay = cy - r * 0.19f
        drawLine(Color.White, Offset(ax - r * 0.22f, ay), Offset(ax + r * 0.22f, ay), sw, StrokeCap.Round)
        drawLine(Color.White, Offset(ax + r * 0.05f, ay - r * 0.18f), Offset(ax + r * 0.22f, ay), sw, StrokeCap.Round)
        drawLine(Color.White, Offset(ax + r * 0.05f, ay + r * 0.18f), Offset(ax + r * 0.22f, ay), sw, StrokeCap.Round)
    }
    rotate(8f, Offset(cx + r * 0.3f, cy + r * 0.18f)) {
        drawRoundRect(CoralHero, Offset(cx - r * 0.08f, cy - r * 0.22f), Size(r * 0.92f, r * 0.92f), CornerRadius(14.dp.toPx(), 14.dp.toPx()))
        val bx = cx + r * 0.38f; val by = cy + r * 0.24f
        drawLine(Color.White, Offset(bx + r * 0.22f, by), Offset(bx - r * 0.22f, by), sw, StrokeCap.Round)
        drawLine(Color.White, Offset(bx - r * 0.05f, by - r * 0.18f), Offset(bx - r * 0.22f, by), sw, StrokeCap.Round)
        drawLine(Color.White, Offset(bx - r * 0.05f, by + r * 0.18f), Offset(bx - r * 0.22f, by), sw, StrokeCap.Round)
    }
}

// 2. Simplicity: Sleek handheld calculator with LCD screen & tactile keys
private fun DrawScope.drawSimplicityArt(cx: Float, cy: Float, r: Float) {
    val w = r * 1.32f; val h = r * 1.56f
    val left = cx - w / 2f; val top = cy - h / 2f
    drawRoundRect(InkPrimary, Offset(left, top), Size(w, h), CornerRadius(14.dp.toPx(), 14.dp.toPx()))
    drawRoundRect(SkyPrimaryBright, Offset(left + w * 0.12f, top + h * 0.11f), Size(w * 0.76f, h * 0.24f), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
    val keyW = w * 0.21f; val keyH = h * 0.14f
    for (row in 0..2) {
        for (col in 0..2) {
            val kx = left + w * 0.12f + col * (keyW + w * 0.065f)
            val ky = top + h * 0.43f + row * (keyH + h * 0.055f)
            val c = if (row == 2 && col == 2) CoralHero else StudioSurfaceWhite
            drawRoundRect(c, Offset(kx, ky), Size(keyW, keyH), CornerRadius(4.dp.toPx(), 4.dp.toPx()))
        }
    }
}

// 3. Reverse RPS: 3-orb Rock (fist circle), Paper (sheet), Scissors (V-blades) triangle
private fun DrawScope.drawReverseRpsArt(cx: Float, cy: Float, r: Float) {
    // Connecting reversal ring
    drawCircle(InkPrimary.copy(alpha = 0.16f), r * 0.70f, Offset(cx, cy), style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))
    val p1 = Offset(cx, cy - r * 0.64f) // Rock
    val p2 = Offset(cx - r * 0.62f, cy + r * 0.44f) // Paper
    val p3 = Offset(cx + r * 0.62f, cy + r * 0.44f) // Scissors
    drawCircle(CoralHero, r * 0.34f, p1)
    drawCircle(Color.White, r * 0.14f, p1)
    drawCircle(SkyPrimary, r * 0.34f, p2)
    drawRoundRect(Color.White, Offset(p2.x - r * 0.12f, p2.y - r * 0.14f), Size(r * 0.24f, r * 0.28f), CornerRadius(3f, 3f))
    drawCircle(TrophyGold, r * 0.34f, p3)
    drawLine(Color.White, Offset(p3.x - r * 0.12f, p3.y - r * 0.12f), Offset(p3.x + r * 0.12f, p3.y + r * 0.12f), 2.8.dp.toPx(), StrokeCap.Round)
    drawLine(Color.White, Offset(p3.x + r * 0.12f, p3.y - r * 0.12f), Offset(p3.x - r * 0.12f, p3.y + r * 0.12f), 2.8.dp.toPx(), StrokeCap.Round)
}

// 4. Touch The Number: 3x3 scrambled grid with stepped golden highlight trail
private fun DrawScope.drawTouchNumberArt(cx: Float, cy: Float, r: Float) {
    val tile = r * 0.44f; val gap = r * 0.08f
    val span = tile * 3 + gap * 2
    val sx = cx - span / 2f; val sy = cy - span / 2f
    val orderColors = mapOf(0 to SkyPrimary, 4 to MintSuccess, 2 to CoralHero, 7 to TrophyGold)
    for (i in 0 until 9) {
        val x = sx + (i % 3) * (tile + gap)
        val y = sy + (i / 3) * (tile + gap)
        val col = orderColors[i] ?: Color.White
        drawRoundRect(col, Offset(x, y), Size(tile, tile), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
        if (i in orderColors) {
            drawCircle(Color.White, tile * 0.16f, Offset(x + tile / 2f, y + tile / 2f))
        }
    }
}

// 5. Follow The Leader: Glowing violet stepping path connecting 3 lit nodes in forward order
private fun DrawScope.drawFollowLeaderArt(cx: Float, cy: Float, r: Float) {
    val pts = listOf(
        Offset(cx - r * 0.62f, cy + r * 0.45f),
        Offset(cx, cy - r * 0.45f),
        Offset(cx + r * 0.62f, cy + r * 0.20f)
    )
    val path = Path().apply { moveTo(pts[0].x, pts[0].y); lineTo(pts[1].x, pts[1].y); lineTo(pts[2].x, pts[2].y) }
    drawPath(path, MemoryViolet.copy(alpha = 0.45f), style = Stroke(6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    pts.forEachIndexed { idx, p ->
        drawCircle(MemoryViolet, r * (0.24f + idx * 0.04f), p)
        drawCircle(Color.White, r * 0.10f, p)
    }
}

// 6. Addition Addiction: Large target coral bubble fed by two smaller orbiting sum orbs
private fun DrawScope.drawAdditionAddictionArt(cx: Float, cy: Float, r: Float) {
    val pTop = Offset(cx, cy - r * 0.34f)
    val pLeft = Offset(cx - r * 0.56f, cy + r * 0.42f)
    val pRight = Offset(cx + r * 0.56f, cy + r * 0.42f)
    drawLine(CoralHero.copy(alpha = 0.45f), pLeft, pTop, 3.dp.toPx(), StrokeCap.Round)
    drawLine(CoralHero.copy(alpha = 0.45f), pRight, pTop, 3.dp.toPx(), StrokeCap.Round)
    drawCircle(CoralHero, r * 0.44f, pTop)
    drawCircle(SkyPrimary, r * 0.30f, pLeft)
    drawCircle(TrophyGold, r * 0.30f, pRight)
    // Plus sign inside top orb
    val a = r * 0.17f
    drawLine(Color.White, Offset(pTop.x - a, pTop.y), Offset(pTop.x + a, pTop.y), 3.dp.toPx(), StrokeCap.Round)
    drawLine(Color.White, Offset(pTop.x, pTop.y - a), Offset(pTop.x, pTop.y + a), 3.dp.toPx(), StrokeCap.Round)
}

// 7. Matching: Twin mirrored diamond cards linked by a golden spark
private fun DrawScope.drawMatchingArt(cx: Float, cy: Float, r: Float) {
    val cw = r * 0.74f; val ch = r * 0.96f
    fun drawTwinCard(centerX: Float, angle: Float) {
        rotate(angle, Offset(centerX, cy)) {
            drawRoundRect(StudioSurfaceWhite, Offset(centerX - cw / 2f, cy - ch / 2f), Size(cw, ch), CornerRadius(10.dp.toPx(), 10.dp.toPx()))
            drawRoundRect(TrophyGold, Offset(centerX - cw / 2f, cy - ch / 2f), Size(cw, ch), CornerRadius(10.dp.toPx(), 10.dp.toPx()), style = Stroke(2.4.dp.toPx()))
            val diamond = Path().apply {
                moveTo(centerX, cy - r * 0.24f)
                lineTo(centerX + r * 0.20f, cy)
                lineTo(centerX, cy + r * 0.24f)
                lineTo(centerX - r * 0.20f, cy)
                close()
            }
            drawPath(diamond, CoralHero)
        }
    }
    drawTwinCard(cx - r * 0.46f, -10f)
    drawTwinCard(cx + r * 0.46f, 10f)
    drawCircle(MintSuccess, r * 0.15f, Offset(cx, cy - r * 0.62f))
}

// 8. Color of Deception (Stroop): Split contrast color wheel & opposing ink bars
private fun DrawScope.drawStroopArt(cx: Float, cy: Float, r: Float) {
    drawArc(CoralHero, -90f, 90f, true, Offset(cx - r * 0.78f, cy - r * 0.78f), Size(r * 1.56f, r * 1.56f))
    drawArc(SkyPrimary, 0f, 90f, true, Offset(cx - r * 0.78f, cy - r * 0.78f), Size(r * 1.56f, r * 1.56f))
    drawArc(MintSuccess, 90f, 90f, true, Offset(cx - r * 0.78f, cy - r * 0.78f), Size(r * 1.56f, r * 1.56f))
    drawArc(TrophyGold, 180f, 90f, true, Offset(cx - r * 0.78f, cy - r * 0.78f), Size(r * 1.56f, r * 1.56f))
    drawCircle(StudioSurfaceWhite, r * 0.44f, Offset(cx, cy))
    // Exclamation mark for deception clash
    drawLine(InkPrimary, Offset(cx, cy - r * 0.22f), Offset(cx, cy + r * 0.04f), 3.4.dp.toPx(), StrokeCap.Round)
    drawCircle(CoralHero, 2.6.dp.toPx(), Offset(cx, cy + r * 0.20f))
}

// 9. Concentration: 2x2 memory flip cards (2 face-down violet, 2 flipped star pairs)
private fun DrawScope.drawConcentrationArt(cx: Float, cy: Float, r: Float) {
    val w = r * 0.64f; val h = r * 0.76f; val g = r * 0.16f
    val positions = listOf(
        Triple(Offset(cx - w - g / 2f, cy - h - g / 2f), true, CoralHero),
        Triple(Offset(cx + g / 2f, cy - h - g / 2f), false, MemoryViolet),
        Triple(Offset(cx - w - g / 2f, cy + g / 2f), false, MemoryViolet),
        Triple(Offset(cx + g / 2f, cy + g / 2f), true, CoralHero)
    )
    positions.forEach { (tl, revealed, col) ->
        drawRoundRect(if (revealed) StudioSurfaceWhite else col, tl, Size(w, h), CornerRadius(8.dp.toPx(), 8.dp.toPx()))
        if (revealed) {
            drawRoundRect(col, tl, Size(w, h), CornerRadius(8.dp.toPx(), 8.dp.toPx()), style = Stroke(2.2.dp.toPx()))
            drawCircle(col, w * 0.24f, Offset(tl.x + w / 2f, tl.y + h / 2f))
        } else {
            drawCircle(Color.White.copy(alpha = 0.45f), w * 0.16f, Offset(tl.x + w / 2f, tl.y + h / 2f))
        }
    }
}

// 10. High or Low: Stacked card with Upward Sky triangle & Downward Coral triangle
private fun DrawScope.drawHighOrLowArt(cx: Float, cy: Float, r: Float) {
    drawRoundRect(StudioSurfaceWhite, Offset(cx - r * 0.56f, cy - r * 0.72f), Size(r * 1.12f, r * 1.44f), CornerRadius(12.dp.toPx(), 12.dp.toPx()))
    drawRoundRect(MemoryViolet, Offset(cx - r * 0.56f, cy - r * 0.72f), Size(r * 1.12f, r * 1.44f), CornerRadius(12.dp.toPx(), 12.dp.toPx()), style = Stroke(2.4.dp.toPx()))
    val up = Path().apply {
        moveTo(cx, cy - r * 0.46f)
        lineTo(cx - r * 0.30f, cy - r * 0.08f)
        lineTo(cx + r * 0.30f, cy - r * 0.08f)
        close()
    }
    val down = Path().apply {
        moveTo(cx, cy + r * 0.46f)
        lineTo(cx - r * 0.30f, cy + r * 0.08f)
        lineTo(cx + r * 0.30f, cy + r * 0.08f)
        close()
    }
    drawPath(up, MintSuccess)
    drawPath(down, CoralHero)
}

// 11. Bird Watching: Three cute perched songbirds on a wire
private fun DrawScope.drawBirdWatchingArt(cx: Float, cy: Float, r: Float) {
    drawLine(InkPrimary.copy(alpha = 0.25f), Offset(cx - r * 1.05f, cy + r * 0.32f), Offset(cx + r * 1.05f, cy + r * 0.32f), 2.5.dp.toPx(), StrokeCap.Round)
    val birds = listOf(
        Triple(Offset(cx - r * 0.58f, cy + r * 0.05f), SkyPrimary, 1f),
        Triple(Offset(cx, cy - r * 0.14f), CoralHero, 1f),
        Triple(Offset(cx + r * 0.58f, cy + r * 0.05f), TrophyGold, -1f)
    )
    birds.forEach { (pos, col, dir) ->
        drawCircle(col, r * 0.28f, pos)
        val beak = Path().apply {
            moveTo(pos.x + dir * r * 0.24f, pos.y - r * 0.06f)
            lineTo(pos.x + dir * r * 0.40f, pos.y)
            lineTo(pos.x + dir * r * 0.24f, pos.y + r * 0.08f)
            close()
        }
        drawPath(beak, TrophyGoldDark)
        drawCircle(Color.White, r * 0.07f, Offset(pos.x + dir * r * 0.10f, pos.y - r * 0.08f))
        drawCircle(InkPrimary, r * 0.035f, Offset(pos.x + dir * r * 0.11f, pos.y - r * 0.08f))
    }
}

// 12. Addition Link: Orthogonal chain of 3 linked numbered nodes with glowing blue beam
private fun DrawScope.drawAdditionLinkArt(cx: Float, cy: Float, r: Float) {
    val a = Offset(cx - r * 0.54f, cy - r * 0.42f)
    val b = Offset(cx + r * 0.48f, cy - r * 0.42f)
    val c = Offset(cx + r * 0.48f, cy + r * 0.46f)
    drawLine(SkyPrimary, a, b, 7.dp.toPx(), StrokeCap.Round)
    drawLine(SkyPrimary, b, c, 7.dp.toPx(), StrokeCap.Round)
    listOf(a to CoralHero, b to SkyPrimaryDark, c to MintSuccess).forEach { (p, col) ->
        drawCircle(col, r * 0.28f, p)
        drawCircle(Color.White, r * 0.10f, p)
    }
}

// 13. Reflection: Coral laser beam bouncing 90° off two angled silver/violet mirrors
private fun DrawScope.drawReflectionArt(cx: Float, cy: Float, r: Float) {
    val entry = Offset(cx - r * 0.88f, cy - r * 0.42f)
    val m1 = Offset(cx + r * 0.36f, cy - r * 0.42f)
    val m2 = Offset(cx + r * 0.36f, cy + r * 0.42f)
    val exit = Offset(cx - r * 0.56f, cy + r * 0.42f)
    val laser = Path().apply { moveTo(entry.x, entry.y); lineTo(m1.x, m1.y); lineTo(m2.x, m2.y); lineTo(exit.x, exit.y) }
    drawPath(laser, CoralHero, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    // Mirror 1 (\)
    drawLine(MemoryViolet, Offset(m1.x - r * 0.22f, m1.y - r * 0.22f), Offset(m1.x + r * 0.22f, m1.y + r * 0.22f), 5.dp.toPx(), StrokeCap.Round)
    // Mirror 2 (/)
    drawLine(SkyPrimary, Offset(m2.x + r * 0.22f, m2.y - r * 0.22f), Offset(m2.x - r * 0.22f, m2.y + r * 0.22f), 5.dp.toPx(), StrokeCap.Round)
    drawCircle(CoralHero, r * 0.13f, entry)
    drawCircle(MintSuccess, r * 0.13f, exit)
}

// 14. Unfollow Leader: Bold coral counter-clockwise rewind arc around stepping nodes
private fun DrawScope.drawUnfollowLeaderArt(cx: Float, cy: Float, r: Float) {
    drawArc(
        color = CoralHero,
        startAngle = 35f,
        sweepAngle = 285f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.68f, cy - r * 0.68f),
        size = Size(r * 1.36f, r * 1.36f),
        style = Stroke(5.dp.toPx(), cap = StrokeCap.Round)
    )
    // Counter-clockwise arrowhead
    val tip = Offset(cx + r * 0.56f, cy - r * 0.44f)
    drawLine(CoralHero, tip, Offset(tip.x - r * 0.22f, tip.y - r * 0.08f), 4.dp.toPx(), StrokeCap.Round)
    drawLine(CoralHero, tip, Offset(tip.x + r * 0.06f, tip.y + r * 0.24f), 4.dp.toPx(), StrokeCap.Round)
    drawCircle(MemoryViolet, r * 0.24f, Offset(cx, cy))
    drawCircle(Color.White, r * 0.09f, Offset(cx, cy))
}

// 15. Tap the Color: 4 vibrant geometric chroma badges (▲ ● ■ ◆) in diagonal cascade
private fun DrawScope.drawTapColorArt(cx: Float, cy: Float, r: Float) {
    val s = r * 0.48f
    drawRoundRect(CoralHero, Offset(cx - r * 0.82f, cy - r * 0.52f), Size(s, s), CornerRadius(8.dp.toPx(), 8.dp.toPx()))
    drawCircle(SkyPrimary, s * 0.52f, Offset(cx - r * 0.05f, cy - r * 0.22f))
    drawRoundRect(MintSuccess, Offset(cx + r * 0.34f, cy - r * 0.52f), Size(s, s), CornerRadius(8.dp.toPx(), 8.dp.toPx()))
    val d = Path().apply {
        moveTo(cx, cy + r * 0.10f); lineTo(cx + r * 0.36f, cy + r * 0.46f); lineTo(cx, cy + r * 0.82f); lineTo(cx - r * 0.36f, cy + r * 0.46f); close()
    }
    drawPath(d, TrophyGold)
}

// 16. Rainfall: 4 rhythmic falling azure raindrops with concentric target splash
private fun DrawScope.drawRainfallArt(cx: Float, cy: Float, r: Float) {
    val xs = listOf(-0.62f, -0.20f, 0.22f, 0.62f)
    val ys = listOf(-0.48f, 0.18f, -0.18f, 0.45f)
    xs.zip(ys).forEachIndexed { idx, (xf, yf) ->
        val px = cx + r * xf; val py = cy + r * yf
        val drop = Path().apply {
            moveTo(px, py - r * 0.28f)
            quadraticTo(px + r * 0.22f, py + r * 0.08f, px, py + r * 0.22f)
            quadraticTo(px - r * 0.22f, py + r * 0.08f, px, py - r * 0.28f)
            close()
        }
        drawPath(drop, if (idx == 3) SkyPrimaryDark else SkyPrimary)
    }
    drawOval(SkyPrimary.copy(alpha = 0.28f), Offset(cx + r * 0.30f, cy + r * 0.62f), Size(r * 0.64f, r * 0.18f))
}

// 17. Path to Safety: Safe Mint trail curving cleanly around Coral bomb hazards
private fun DrawScope.drawPathSafetyArt(cx: Float, cy: Float, r: Float) {
    val safePath = Path().apply {
        moveTo(cx - r * 0.72f, cy - r * 0.56f)
        lineTo(cx - r * 0.72f, cy + r * 0.10f)
        lineTo(cx + r * 0.12f, cy + r * 0.10f)
        lineTo(cx + r * 0.12f, cy + r * 0.56f)
        lineTo(cx + r * 0.72f, cy + r * 0.56f)
    }
    drawPath(safePath, MintSuccess, style = Stroke(6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(SkyPrimary, r * 0.20f, Offset(cx - r * 0.72f, cy - r * 0.56f))
    drawCircle(TrophyGold, r * 0.22f, Offset(cx + r * 0.72f, cy + r * 0.56f))
    // Two coral hazard mines
    listOf(Offset(cx + r * 0.42f, cy - r * 0.38f), Offset(cx - r * 0.44f, cy + r * 0.52f)).forEach { h ->
        drawCircle(CoralHero, r * 0.19f, h)
        drawLine(Color.White, Offset(h.x - r * 0.08f, h.y - r * 0.08f), Offset(h.x + r * 0.08f, h.y + r * 0.08f), 2.2.dp.toPx(), StrokeCap.Round)
        drawLine(Color.White, Offset(h.x + r * 0.08f, h.y - r * 0.08f), Offset(h.x - r * 0.08f, h.y + r * 0.08f), 2.2.dp.toPx(), StrokeCap.Round)
    }
}

// 18. Touch Number+: Ascending bar staircase with glowing plus badge
private fun DrawScope.drawTouchNumberPlusArt(cx: Float, cy: Float, r: Float) {
    val barW = r * 0.36f; val gap = r * 0.12f
    val heights = listOf(r * 0.52f, r * 0.88f, r * 1.24f)
    val cols = listOf(CoralHeroBright, SkyPrimary, MintSuccess)
    val startX = cx - (barW * 3 + gap * 2) / 2f
    val baseY = cy + r * 0.66f
    heights.forEachIndexed { idx, h ->
        drawRoundRect(cols[idx], Offset(startX + idx * (barW + gap), baseY - h), Size(barW, h), CornerRadius(7.dp.toPx(), 7.dp.toPx()))
    }
    // Floating golden plus spark
    val px = cx - r * 0.48f; val py = cy - r * 0.42f
    drawCircle(TrophyGold, r * 0.24f, Offset(px, py))
    drawLine(Color.White, Offset(px - r * 0.10f, py), Offset(px + r * 0.10f, py), 2.5.dp.toPx(), StrokeCap.Round)
    drawLine(Color.White, Offset(px, py - r * 0.10f), Offset(px, py + r * 0.10f), 2.5.dp.toPx(), StrokeCap.Round)
}

// 19. Rapid Sorting: Twin sorting chutes splitting left (Sky) and right (Coral)
private fun DrawScope.drawRapidSortingArt(cx: Float, cy: Float, r: Float) {
    drawRoundRect(SkyPrimary, Offset(cx - r * 0.92f, cy + r * 0.14f), Size(r * 0.66f, r * 0.60f), CornerRadius(10.dp.toPx(), 10.dp.toPx()))
    drawRoundRect(CoralHero, Offset(cx + r * 0.26f, cy + r * 0.14f), Size(r * 0.66f, r * 0.60f), CornerRadius(10.dp.toPx(), 10.dp.toPx()))
    drawRoundRect(StudioSurfaceWhite, Offset(cx - r * 0.34f, cy - r * 0.72f), Size(r * 0.68f, r * 0.66f), CornerRadius(10.dp.toPx(), 10.dp.toPx()))
    drawRoundRect(InkPrimary, Offset(cx - r * 0.34f, cy - r * 0.72f), Size(r * 0.68f, r * 0.66f), CornerRadius(10.dp.toPx(), 10.dp.toPx()), style = Stroke(2.2.dp.toPx()))
    drawLine(SkyPrimary, Offset(cx - r * 0.18f, cy - r * 0.02f), Offset(cx - r * 0.56f, cy + r * 0.12f), 3.dp.toPx(), StrokeCap.Round)
    drawLine(CoralHero, Offset(cx + r * 0.18f, cy - r * 0.02f), Offset(cx + r * 0.56f, cy + r * 0.12f), 3.dp.toPx(), StrokeCap.Round)
}

// 20. Quick Eye: Stylized kinetic eye slit with streaking golden comet
private fun DrawScope.drawQuickEyeArt(cx: Float, cy: Float, r: Float) {
    val eye = Path().apply {
        moveTo(cx - r * 0.92f, cy)
        quadraticTo(cx, cy - r * 0.74f, cx + r * 0.92f, cy)
        quadraticTo(cx, cy + r * 0.74f, cx - r * 0.92f, cy)
        close()
    }
    drawPath(eye, InkPrimary)
    drawCircle(SkyPrimary, r * 0.36f, Offset(cx + r * 0.08f, cy))
    drawCircle(TrophyGoldBright, r * 0.16f, Offset(cx + r * 0.14f, cy))
    // Speed motion streaks
    drawLine(CoralHeroBright, Offset(cx - r * 0.72f, cy - r * 0.14f), Offset(cx - r * 0.28f, cy - r * 0.14f), 2.5.dp.toPx(), StrokeCap.Round)
    drawLine(TrophyGold, Offset(cx - r * 0.60f, cy + r * 0.14f), Offset(cx - r * 0.24f, cy + r * 0.14f), 2.5.dp.toPx(), StrokeCap.Round)
}

// 21. Weathercast: Sun rising behind soft white cloud with sky raindrops
private fun DrawScope.drawWeathercastArt(cx: Float, cy: Float, r: Float) {
    // Sun
    drawCircle(TrophyGoldBright, r * 0.42f, Offset(cx + r * 0.32f, cy - r * 0.28f))
    // Cloud puffs
    drawCircle(StudioSurfaceWhite, r * 0.36f, Offset(cx - r * 0.28f, cy + r * 0.04f))
    drawCircle(StudioSurfaceWhite, r * 0.42f, Offset(cx + r * 0.04f, cy - r * 0.04f))
    drawCircle(StudioSurfaceWhite, r * 0.32f, Offset(cx + r * 0.36f, cy + r * 0.08f))
    drawRoundRect(StudioSurfaceWhite, Offset(cx - r * 0.60f, cy + r * 0.04f), Size(r * 1.24f, r * 0.36f), CornerRadius(14f, 14f))
    // Raindrops
    listOf(-0.32f, 0f, 0.32f).forEach { xf ->
        drawLine(SkyPrimary, Offset(cx + r * xf, cy + r * 0.50f), Offset(cx + r * xf - r * 0.08f, cy + r * 0.72f), 3.dp.toPx(), StrokeCap.Round)
    }
}

// 22. Spinning Block: Tilted 2x2 cube cluster inside a 90° clockwise orbit arc
private fun DrawScope.drawSpinningBlockArt(cx: Float, cy: Float, r: Float) {
    drawArc(
        color = SkyPrimary,
        startAngle = -140f,
        sweepAngle = 250f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.86f, cy - r * 0.86f),
        size = Size(r * 1.72f, r * 1.72f),
        style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round)
    )
    rotate(28f, Offset(cx, cy)) {
        val s = r * 0.42f; val g = r * 0.08f
        drawRoundRect(MemoryViolet, Offset(cx - s - g / 2f, cy - s - g / 2f), Size(s, s), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
        drawRoundRect(StudioSurfaceWhite, Offset(cx + g / 2f, cy - s - g / 2f), Size(s, s), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
        drawRoundRect(StudioSurfaceWhite, Offset(cx - s - g / 2f, cy + g / 2f), Size(s, s), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
        drawRoundRect(CoralHero, Offset(cx + g / 2f, cy + g / 2f), Size(s, s), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
    }
}

// 23. Drive The Gear: Two meshed mechanical gears (Sky Drive + Coral Target)
private fun DrawScope.drawGearTrainArt(cx: Float, cy: Float, r: Float) {
    fun drawGear(center: Offset, rad: Float, col: Color, teeth: Int) {
        for (i in 0 until teeth) {
            val a = (i * (360.0 / teeth)) * (PI / 180.0)
            drawLine(
                col,
                Offset(center.x + (rad * 0.65f * cos(a)).toFloat(), center.y + (rad * 0.65f * sin(a)).toFloat()),
                Offset(center.x + (rad * 1.15f * cos(a)).toFloat(), center.y + (rad * 1.15f * sin(a)).toFloat()),
                4.5.dp.toPx(),
                StrokeCap.Round
            )
        }
        drawCircle(col, rad * 0.82f, center)
        drawCircle(StudioSurfaceWhite, rad * 0.34f, center)
    }
    drawGear(Offset(cx - r * 0.38f, cy - r * 0.16f), r * 0.44f, SkyPrimary, 8)
    drawGear(Offset(cx + r * 0.42f, cy + r * 0.24f), r * 0.38f, CoralHero, 7)
}

// 24. Card Calculations: Fanned 3 playing cards with glowing coral + seal
private fun DrawScope.drawCardCalcArt(cx: Float, cy: Float, r: Float) {
    val w = r * 0.72f; val h = r * 1.04f
    listOf(-18f to MemoryViolet, 0f to SkyPrimary, 18f to CoralHero).forEachIndexed { idx, (deg, col) ->
        rotate(deg, Offset(cx, cy + r * 0.40f)) {
            drawRoundRect(StudioSurfaceWhite, Offset(cx - w / 2f, cy - h / 2f), Size(w, h), CornerRadius(10.dp.toPx(), 10.dp.toPx()))
            drawRoundRect(col, Offset(cx - w / 2f, cy - h / 2f), Size(w, h), CornerRadius(10.dp.toPx(), 10.dp.toPx()), style = Stroke(2.4.dp.toPx()))
            if (idx == 2) {
                val a = r * 0.16f
                drawLine(col, Offset(cx - a, cy), Offset(cx + a, cy), 3.dp.toPx(), StrokeCap.Round)
                drawLine(col, Offset(cx, cy - a), Offset(cx, cy + a), 3.dp.toPx(), StrokeCap.Round)
            }
        }
    }
}

// 25. Make10: Geometric bold "1" and "0" blocks snapping together
private fun DrawScope.drawMake10Art(cx: Float, cy: Float, r: Float) {
    // Left "1" pillar
    drawRoundRect(CoralHero, Offset(cx - r * 0.68f, cy - r * 0.56f), Size(r * 0.34f, r * 1.12f), CornerRadius(8.dp.toPx(), 8.dp.toPx()))
    // Right "0" ring
    drawRoundRect(
        color = SkyPrimary,
        topLeft = Offset(cx - r * 0.10f, cy - r * 0.56f),
        size = Size(r * 0.80f, r * 1.12f),
        cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
        style = Stroke(width = 7.dp.toPx())
    )
    drawCircle(TrophyGoldBright, r * 0.15f, Offset(cx + r * 0.30f, cy))
}

// 26. Break The Block: Fractured Coral crystal cube with shatter cracks & flying shards
private fun DrawScope.drawBreakBlockArt(cx: Float, cy: Float, r: Float) {
    val s = r * 1.18f
    drawRoundRect(CoralHero, Offset(cx - s / 2f, cy - s / 2f), Size(s, s), CornerRadius(14.dp.toPx(), 14.dp.toPx()))
    // Fracture lines
    val cracks = Path().apply {
        moveTo(cx - s * 0.15f, cy - s * 0.50f)
        lineTo(cx + s * 0.05f, cy - s * 0.05f)
        lineTo(cx - s * 0.25f, cy + s * 0.22f)
        moveTo(cx + s * 0.05f, cy - s * 0.05f)
        lineTo(cx + s * 0.44f, cy + s * 0.18f)
    }
    drawPath(cracks, Color.White, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    // Flying crystal shards
    drawRoundRect(CoralHeroBright, Offset(cx + r * 0.66f, cy - r * 0.68f), Size(r * 0.24f, r * 0.24f), CornerRadius(4f, 4f))
    drawRoundRect(TrophyGold, Offset(cx - r * 0.86f, cy + r * 0.42f), Size(r * 0.20f, r * 0.20f), CornerRadius(4f, 4f))
}

// 27. Hexa-Chain: 7-cell honeycomb cluster with 3 linked glowing hexes
private fun DrawScope.drawHexaChainArt(cx: Float, cy: Float, r: Float) {
    val hexR = r * 0.27f
    val ringD = r * 0.54f
    val centers = listOf(Offset(cx, cy)) + List(6) { i ->
        val a = (i * 60.0 - 90.0) * (PI / 180.0)
        Offset(cx + (ringD * cos(a)).toFloat(), cy + (ringD * sin(a)).toFloat())
    }
    val activeChain = listOf(1, 0, 4)
    centers.forEachIndexed { idx, pt ->
        val col = when (idx) {
            1 -> SkyPrimary
            0 -> CoralHero
            4 -> MintSuccess
            else -> StudioSurfaceWhite
        }
        drawCircle(col, hexR, pt)
        drawCircle(InkPrimary.copy(alpha = 0.12f), hexR, pt, style = Stroke(1.5.dp.toPx()))
    }
    drawLine(TrophyGoldBright, centers[activeChain[0]], centers[activeChain[1]], 3.dp.toPx(), StrokeCap.Round)
    drawLine(TrophyGoldBright, centers[activeChain[1]], centers[activeChain[2]], 3.dp.toPx(), StrokeCap.Round)
}

// 28. Color Switch: Kinetic capture ring with bouncing chroma orb & reticle crosshair
private fun DrawScope.drawColorSwitchArt(cx: Float, cy: Float, r: Float) {
    val topLeft = Offset(cx - r * 0.76f, cy - r * 0.76f)
    val sz = Size(r * 1.52f, r * 1.52f)
    val sw = 6.dp.toPx()
    drawArc(CoralHero, -90f, 90f, false, topLeft, sz, style = Stroke(sw, cap = StrokeCap.Butt))
    drawArc(SkyPrimary, 0f, 90f, false, topLeft, sz, style = Stroke(sw, cap = StrokeCap.Butt))
    drawArc(MintSuccess, 90f, 90f, false, topLeft, sz, style = Stroke(sw, cap = StrokeCap.Butt))
    drawArc(TrophyGold, 180f, 90f, false, topLeft, sz, style = Stroke(sw, cap = StrokeCap.Butt))
    drawCircle(SkyPrimary, r * 0.34f, Offset(cx, cy))
    drawCircle(Color.White, r * 0.12f, Offset(cx, cy))
}

// 30. Missing Pieces: Violet puzzle block with carved cutout and floating Coral L-shard
private fun DrawScope.drawMissingPiecesArt(cx: Float, cy: Float, r: Float) {
    val cell = r * 0.42f; val gap = r * 0.06f
    val sx = cx - (cell * 3 + gap * 2) / 2f
    val sy = cy - (cell * 3 + gap * 2) / 2f
    val cutout = setOf(1, 4, 5)
    for (i in 0 until 9) {
        val x = sx + (i % 3) * (cell + gap)
        val y = sy + (i / 3) * (cell + gap)
        val isMissing = i in cutout
        drawRoundRect(
            color = if (isMissing) CoralHero else MemoryViolet,
            topLeft = Offset(x + if (isMissing) r * 0.16f else 0f, y - if (isMissing) r * 0.16f else 0f),
            size = Size(cell, cell),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        )
    }
}
