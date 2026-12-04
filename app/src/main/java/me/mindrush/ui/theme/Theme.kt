package me.mindrush.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import me.mindrush.R

// =====================================================================
// MINDRUSH — REFINED COMPETITIVE GAME TYPOGRAPHY & COLOR SYSTEM
// Plus Jakarta Sans display + Inter crisp UI body + JetBrains Mono HUD
// Dual Daylight & Midnight Studio Theme Palettes
// =====================================================================

@OptIn(ExperimentalTextApi::class)
private fun variableWeightFont(
    variableResId: Int,
    fallbackStaticResId: Int,
    weight: FontWeight
): Font = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    Font(
        resId = variableResId,
        weight = weight,
        variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
    )
} else {
    Font(resId = fallbackStaticResId, weight = weight)
}

val DisplayFont = FontFamily(
    variableWeightFont(R.font.plus_jakarta_sans, R.font.roboto_regular, FontWeight.Normal),
    variableWeightFont(R.font.plus_jakarta_sans, R.font.roboto_medium, FontWeight.Medium),
    variableWeightFont(R.font.plus_jakarta_sans, R.font.roboto_medium, FontWeight.SemiBold),
    variableWeightFont(R.font.plus_jakarta_sans, R.font.roboto_bold, FontWeight.Bold),
    variableWeightFont(R.font.plus_jakarta_sans, R.font.roboto_bold, FontWeight.ExtraBold),
    variableWeightFont(R.font.plus_jakarta_sans, R.font.roboto_bold, FontWeight.Black)
)

val BodyFont = FontFamily(
    variableWeightFont(R.font.inter, R.font.roboto_regular, FontWeight.Normal),
    variableWeightFont(R.font.inter, R.font.roboto_medium, FontWeight.Medium),
    variableWeightFont(R.font.inter, R.font.roboto_medium, FontWeight.SemiBold),
    variableWeightFont(R.font.inter, R.font.roboto_bold, FontWeight.Bold),
    variableWeightFont(R.font.inter, R.font.roboto_bold, FontWeight.ExtraBold),
    variableWeightFont(R.font.inter, R.font.roboto_bold, FontWeight.Black)
)

val GoogleSansFont = DisplayFont
val RobotoBodyFont = BodyFont
val ArcadeDisplayFont = DisplayFont
val GameBodyFont = BodyFont

val TelemetryMonoFont = FontFamily(
    variableWeightFont(R.font.jetbrains_mono, R.font.roboto_mono_medium, FontWeight.Normal),
    variableWeightFont(R.font.jetbrains_mono, R.font.roboto_mono_medium, FontWeight.Medium),
    variableWeightFont(R.font.jetbrains_mono, R.font.roboto_mono_bold, FontWeight.SemiBold),
    variableWeightFont(R.font.jetbrains_mono, R.font.roboto_mono_bold, FontWeight.Bold)
)

val AvatarSwatchColors = listOf(
    Color(0xFF8E73E8), // Violet
    Color(0xFFFF9B7A), // Coral
    Color(0xFF2FA8D8), // Sky
    Color(0xFF1FC98E), // Mint
    Color(0xFFFFC96B)  // Gold
)

fun avatarBrushForIndex(index: Int): Brush = when (index.coerceIn(0, AvatarSwatchColors.lastIndex)) {
    0 -> Brush.linearGradient(listOf(Color(0xFF8E73E8), Color(0xFF6A4FD0)))
    1 -> Brush.linearGradient(listOf(Color(0xFFFFB9A2), Color(0xFFE8532F)))
    2 -> Brush.linearGradient(listOf(Color(0xFF65C9E8), Color(0xFF2FA8D8)))
    3 -> Brush.linearGradient(listOf(Color(0xFF5EE2B3), Color(0xFF129C6C)))
    else -> Brush.linearGradient(listOf(Color(0xFFFFE9A8), Color(0xFFF5A623)))
}

@Immutable
data class MindRushPalette(
    val isDark: Boolean,
    val canvasBg: Color,
    val surfaceWhite: Color,
    val surfaceSoft: Color,
    val borderSoft: Color,
    val shadowLip: Color,
    val washButterCream: Color,
    val washPeachWarm: Color,
    val washSoftLavender: Color,
    val washDeepLavender: Color,
    val coralHero: Color,
    val coralHeroBright: Color,
    val coralHeroLight: Color,
    val coralHeroDark: Color,
    val coralTextDark: Color,
    val coralSoftTint: Color,
    val coralBlush: Color,
    val memoryViolet: Color,
    val memoryVioletDark: Color,
    val memoryVioletDeep: Color,
    val memoryVioletTint: Color,
    val memoryVioletCard: Color,
    val skyPrimary: Color,
    val skyPrimaryBright: Color,
    val skyPrimaryDark: Color,
    val skySoftTint: Color,
    val limeVolt: Color,
    val limeSoftPill: Color,
    val limeTextDark: Color,
    val limeInkDeep: Color,
    val trophyGold: Color,
    val trophyGoldBright: Color,
    val trophyGoldLight: Color,
    val trophyGoldDark: Color,
    val trophyGoldTint: Color,
    val pastelPeachBg: Color,
    val pastelPeachBand: Color,
    val pastelLavenderBg: Color,
    val pastelLavenderBand: Color,
    val pastelLimeBg: Color,
    val pastelLimeBand: Color,
    val pastelLemonBg: Color,
    val pastelLemonBand: Color,
    val pastelSkyBg: Color,
    val pastelPinkBg: Color,
    val pastelCyanRing: Color,
    val pastelBlueRing: Color,
    val inkPrimary: Color,
    val inkBody: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val inverseSurfaceBg: Color,
    val inverseSurfaceContent: Color,
    val darkStageSurfaceBg: Color,
    val modalScrim: Color,
    val heroCardInk: Color,
    val skyText: Color,
    val violetText: Color,
    val mintText: Color,
    val goldText: Color,
    val mintSuccess: Color,
    val mintSuccessDark: Color,
    val mintSoftTint: Color,
    val colorblindAmber: Color,
    val colorblindAmberDark: Color,
    val topHeaderWashBrush: Brush,
    val warmSplashBrush: Brush,
    val gameDetailHeaderBrush: Brush,
    val coralHeroCardBrush: Brush,
    val goldLeagueCardBrush: Brush,
    val weakestSkillBannerBrush: Brush,
    val heartsShopCardBrush: Brush,
    val purpleAvatarBrush: Brush,
    val passportHeroBrush: Brush
)

val LightMindRushPalette = MindRushPalette(
    isDark = false,
    canvasBg = Color(0xFFFFFFFF),
    surfaceWhite = Color(0xFFFFFFFF),
    surfaceSoft = Color(0xFFF6F3FC),
    borderSoft = Color(0xFFECE8F5),
    shadowLip = Color(0xFFDCD5EE),
    washButterCream = Color(0xFFF5E9B0),
    washPeachWarm = Color(0xFFF9D9D6),
    washSoftLavender = Color(0xFFE6DDF6),
    washDeepLavender = Color(0xFFDCCBF7),
    coralHero = Color(0xFFE8532F),
    coralHeroBright = Color(0xFFF58A68),
    coralHeroLight = Color(0xFFFFB9A2),
    coralHeroDark = Color(0xFFB73A1A),
    coralTextDark = Color(0xFFC9411F),
    coralSoftTint = Color(0xFFFFF0E9),
    coralBlush = Color(0xFFFDD9CC),
    memoryViolet = Color(0xFF8E73E8),
    memoryVioletDark = Color(0xFF6A4FD0),
    memoryVioletDeep = Color(0xFF3B2A8C),
    memoryVioletTint = Color(0xFFF1ECFC),
    memoryVioletCard = Color(0xFFE5DCFA),
    skyPrimary = Color(0xFF2FA8D8),
    skyPrimaryBright = Color(0xFF65C9E8),
    skyPrimaryDark = Color(0xFF0F5675),
    skySoftTint = Color(0xFFDDF2FA),
    limeVolt = Color(0xFFDDEB77),
    limeSoftPill = Color(0xFFEEF6C2),
    limeTextDark = Color(0xFF3C6A0E),
    limeInkDeep = Color(0xFF3C4310),
    trophyGold = Color(0xFFF5A623),
    trophyGoldBright = Color(0xFFFFC96B),
    trophyGoldLight = Color(0xFFFFE9A8),
    trophyGoldDark = Color(0xFF7A5610),
    trophyGoldTint = Color(0xFFFFF6D1),
    pastelPeachBg = Color(0xFFFDD9CC),
    pastelPeachBand = Color(0xFFE8532F),
    pastelLavenderBg = Color(0xFFE5DCFA),
    pastelLavenderBand = Color(0xFF8E73E8),
    pastelLimeBg = Color(0xFFEEF6C2),
    pastelLimeBand = Color(0xFF7CB82F),
    pastelLemonBg = Color(0xFFFFE9A8),
    pastelLemonBand = Color(0xFFD99416),
    pastelSkyBg = Color(0xFFD8F0F7),
    pastelPinkBg = Color(0xFFFFD3E1),
    pastelCyanRing = Color(0xFF2FA8D8),
    pastelBlueRing = Color(0xFF8E73E8),
    inkPrimary = Color(0xFF1E1B2E),
    inkBody = Color(0xFF3F3B52),
    inkSecondary = Color(0xFF5E5A73),
    inkMuted = Color(0xFF8E88A8),
    inverseSurfaceBg = Color(0xFF1E1B2E),
    inverseSurfaceContent = Color(0xFFFFFFFF),
    darkStageSurfaceBg = Color(0xFF1E1B2E),
    modalScrim = Color(0xFF1E1B2E),
    heroCardInk = Color(0xFF1E1B2E),
    skyText = Color(0xFF0F5675),
    violetText = Color(0xFF6A4FD0),
    mintText = Color(0xFF129C6C),
    goldText = Color(0xFF7A5610),
    mintSuccess = Color(0xFF1FC98E),
    mintSuccessDark = Color(0xFF129C6C),
    mintSoftTint = Color(0xFFE6FAF2),
    colorblindAmber = Color(0xFFFF7A00),
    colorblindAmberDark = Color(0xFFC95B00),
    topHeaderWashBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFF5E9B0), Color(0xFFE6DDF6), Color(0x00FFFFFF))
    ),
    warmSplashBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFCEBC4), Color(0xFFF9D9D6), Color(0xFFDCCBF7))
    ),
    gameDetailHeaderBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFF5E9B0), Color(0xFFF9D3C6), Color(0xFFDCCBF7))
    ),
    coralHeroCardBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFFFB9A2), Color(0xFFF58A68))
    ),
    goldLeagueCardBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFFFE9A8), Color(0xFFFFC96B))
    ),
    weakestSkillBannerBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFFFE0EA), Color(0xFFE8D9FA))
    ),
    heartsShopCardBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFFFD3E1), Color(0xFFE8D9FA))
    ),
    purpleAvatarBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF8E73E8), Color(0xFF6A4FD0))
    ),
    passportHeroBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF1E1B2E), Color(0xFF3B2A8C))
    )
)

val DarkMindRushPalette = MindRushPalette(
    isDark = true,
    canvasBg = Color(0xFF0E0D16),
    surfaceWhite = Color(0xFF171523),
    surfaceSoft = Color(0xFF211E33),
    borderSoft = Color(0xFF312C4A),
    shadowLip = Color(0xFF090810),
    washButterCream = Color(0xFF2D2522),
    washPeachWarm = Color(0xFF2D1E26),
    washSoftLavender = Color(0xFF1F1B33),
    washDeepLavender = Color(0xFF171429),
    coralHero = Color(0xFFF05D3A),
    coralHeroBright = Color(0xFFFF8664),
    coralHeroLight = Color(0xFFFFB9A2),
    coralHeroDark = Color(0xFFAE3315),
    coralTextDark = Color(0xFFFF9377),
    coralSoftTint = Color(0xFF331D20),
    coralBlush = Color(0xFF472526),
    memoryViolet = Color(0xFF9C84F0),
    memoryVioletDark = Color(0xFF5D42B8),
    memoryVioletDeep = Color(0xFFDFD6FF),
    memoryVioletTint = Color(0xFF231E3B),
    memoryVioletCard = Color(0xFF2A2447),
    skyPrimary = Color(0xFF3AB5E6),
    skyPrimaryBright = Color(0xFF72D2F2),
    skyPrimaryDark = Color(0xFF136B91),
    skySoftTint = Color(0xFF182C3C),
    limeVolt = Color(0xFFDDEB77),
    limeSoftPill = Color(0xFF283018),
    limeTextDark = Color(0xFFC4EA69),
    limeInkDeep = Color(0xFF23280B),
    trophyGold = Color(0xFFF7AE2E),
    trophyGoldBright = Color(0xFFFFCF73),
    trophyGoldLight = Color(0xFFFFE9A8),
    trophyGoldDark = Color(0xFF966611),
    trophyGoldTint = Color(0xFF322714),
    pastelPeachBg = Color(0xFF342022),
    pastelPeachBand = Color(0xFFF05D3A),
    pastelLavenderBg = Color(0xFF251F3E),
    pastelLavenderBand = Color(0xFF9C84F0),
    pastelLimeBg = Color(0xFF252F18),
    pastelLimeBand = Color(0xFF93D13F),
    pastelLemonBg = Color(0xFF312816),
    pastelLemonBand = Color(0xFFF7AE2E),
    pastelSkyBg = Color(0xFF182B3A),
    pastelPinkBg = Color(0xFF341D2A),
    pastelCyanRing = Color(0xFF3AB5E6),
    pastelBlueRing = Color(0xFF9C84F0),
    inkPrimary = Color(0xFFF3F1FA),
    inkBody = Color(0xFFD2CCE6),
    inkSecondary = Color(0xFFA69FC4),
    inkMuted = Color(0xFF7B7499),
    inverseSurfaceBg = Color(0xFFEDEAF9),
    inverseSurfaceContent = Color(0xFF161423),
    darkStageSurfaceBg = Color(0xFF221E36),
    modalScrim = Color(0xFF06050B),
    heroCardInk = Color(0xFFFFFFFF),
    skyText = Color(0xFF72D4F5),
    violetText = Color(0xFFBCA9FF),
    mintText = Color(0xFF53E6B0),
    goldText = Color(0xFFFFD884),
    mintSuccess = Color(0xFF26D497),
    mintSuccessDark = Color(0xFF118A60),
    mintSoftTint = Color(0xFF152E27),
    colorblindAmber = Color(0xFFFF8C1A),
    colorblindAmberDark = Color(0xFFC95B00),
    topHeaderWashBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF292136), Color(0xFF1B182C), Color(0x000E0D16))
    ),
    warmSplashBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF271F33), Color(0xFF21192A), Color(0xFF12101C))
    ),
    gameDetailHeaderBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF2D2234), Color(0xFF281D2B), Color(0xFF161324))
    ),
    coralHeroCardBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFE06448), Color(0xFFC23F22))
    ),
    goldLeagueCardBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF3B2E17), Color(0xFF292011))
    ),
    weakestSkillBannerBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF331D2A), Color(0xFF241D3A))
    ),
    heartsShopCardBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF351D2B), Color(0xFF261E3B))
    ),
    purpleAvatarBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF8E73E8), Color(0xFF6A4FD0))
    ),
    passportHeroBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF1D1A2F), Color(0xFF3A298A))
    )
)

val LocalMindRushPalette = staticCompositionLocalOf { LightMindRushPalette }

val IsDarkTheme: Boolean
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.isDark

val StudioCanvasBg: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.canvasBg
val StudioSurfaceWhite: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.surfaceWhite
val StudioSurfaceSoft: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.surfaceSoft
val StudioBorderSoft: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.borderSoft
val StudioShadowLip: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.shadowLip

val WashButterCream: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.washButterCream
val WashPeachWarm: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.washPeachWarm
val WashSoftLavender: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.washSoftLavender
val WashDeepLavender: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.washDeepLavender

val CoralHero: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.coralHero
val CoralHeroBright: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.coralHeroBright
val CoralHeroLight: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.coralHeroLight
val CoralHeroDark: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.coralHeroDark
val CoralTextDark: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.coralTextDark
val CoralSoftTint: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.coralSoftTint
val CoralBlush: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.coralBlush

val MemoryViolet: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.memoryViolet
val MemoryVioletDark: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.memoryVioletDark
val MemoryVioletDeep: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.memoryVioletDeep
val MemoryVioletTint: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.memoryVioletTint
val MemoryVioletCard: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.memoryVioletCard

val SkyPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.skyPrimary
val SkyPrimaryBright: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.skyPrimaryBright
val SkyPrimaryDark: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.skyPrimaryDark
val SkySoftTint: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.skySoftTint

val LimeVolt: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.limeVolt
val LimeSoftPill: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.limeSoftPill
val LimeTextDark: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.limeTextDark
val LimeInkDeep: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.limeInkDeep

val TrophyGold: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.trophyGold
val TrophyGoldBright: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.trophyGoldBright
val TrophyGoldLight: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.trophyGoldLight
val TrophyGoldDark: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.trophyGoldDark
val TrophyGoldTint: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.trophyGoldTint

val PastelPeachBg: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.pastelPeachBg
val PastelPeachBand: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.pastelPeachBand
val PastelLavenderBg: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.pastelLavenderBg
val PastelLavenderBand: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.pastelLavenderBand
val PastelLimeBg: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.pastelLimeBg
val PastelLimeBand: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.pastelLimeBand
val PastelLemonBg: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.pastelLemonBg
val PastelLemonBand: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.pastelLemonBand
val PastelSkyBg: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.pastelSkyBg
val PastelPinkBg: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.pastelPinkBg
val PastelCyanRing: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.pastelCyanRing
val PastelBlueRing: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.pastelBlueRing

val InkPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.inkPrimary
val InkBody: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.inkBody
val InkSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.inkSecondary
val InkMuted: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.inkMuted

val InverseSurfaceBg: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.inverseSurfaceBg
val InverseSurfaceContent: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.inverseSurfaceContent
val DarkStageSurfaceBg: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.darkStageSurfaceBg
val ModalScrim: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.modalScrim
val HeroCardInk: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.heroCardInk

val SkyText: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.skyText
val VioletText: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.violetText
val MintText: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.mintText
val GoldText: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.goldText

val MintSuccess: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.mintSuccess
val MintSuccessDark: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.mintSuccessDark
val MintSoftTint: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.mintSoftTint

val ColorblindAmber: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.colorblindAmber
val ColorblindAmberDark: Color
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.colorblindAmberDark

val TopHeaderWashBrush: Brush
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.topHeaderWashBrush
val WarmSplashBrush: Brush
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.warmSplashBrush
val GameDetailHeaderBrush: Brush
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.gameDetailHeaderBrush
val CoralHeroCardBrush: Brush
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.coralHeroCardBrush
val GoldLeagueCardBrush: Brush
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.goldLeagueCardBrush
val WeakestSkillBannerBrush: Brush
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.weakestSkillBannerBrush
val HeartsShopCardBrush: Brush
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.heartsShopCardBrush
val PurpleAvatarBrush: Brush
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.purpleAvatarBrush
val PassportHeroBrush: Brush
    @Composable @ReadOnlyComposable get() = LocalMindRushPalette.current.passportHeroBrush

private val LuminousMindColorScheme = lightColorScheme(
    primary = LightMindRushPalette.coralHero,
    onPrimary = Color.White,
    primaryContainer = LightMindRushPalette.coralSoftTint,
    onPrimaryContainer = LightMindRushPalette.coralTextDark,
    secondary = LightMindRushPalette.memoryViolet,
    onSecondary = Color.White,
    secondaryContainer = LightMindRushPalette.memoryVioletTint,
    onSecondaryContainer = LightMindRushPalette.violetText,
    tertiary = LightMindRushPalette.skyPrimary,
    onTertiary = Color.White,
    tertiaryContainer = LightMindRushPalette.skySoftTint,
    onTertiaryContainer = LightMindRushPalette.skyText,
    background = LightMindRushPalette.canvasBg,
    onBackground = LightMindRushPalette.inkPrimary,
    surface = LightMindRushPalette.surfaceWhite,
    onSurface = LightMindRushPalette.inkPrimary,
    surfaceVariant = LightMindRushPalette.surfaceSoft,
    onSurfaceVariant = LightMindRushPalette.inkSecondary,
    outline = LightMindRushPalette.borderSoft,
    error = LightMindRushPalette.coralHero,
    onError = Color.White
)

private val MidnightMindColorScheme = darkColorScheme(
    primary = DarkMindRushPalette.coralHero,
    onPrimary = Color.White,
    primaryContainer = DarkMindRushPalette.coralSoftTint,
    onPrimaryContainer = DarkMindRushPalette.coralTextDark,
    secondary = DarkMindRushPalette.memoryViolet,
    onSecondary = Color.White,
    secondaryContainer = DarkMindRushPalette.memoryVioletTint,
    onSecondaryContainer = DarkMindRushPalette.violetText,
    tertiary = DarkMindRushPalette.skyPrimary,
    onTertiary = Color.White,
    tertiaryContainer = DarkMindRushPalette.skySoftTint,
    onTertiaryContainer = DarkMindRushPalette.skyText,
    background = DarkMindRushPalette.canvasBg,
    onBackground = DarkMindRushPalette.inkPrimary,
    surface = DarkMindRushPalette.surfaceWhite,
    onSurface = DarkMindRushPalette.inkPrimary,
    surfaceVariant = DarkMindRushPalette.surfaceSoft,
    onSurfaceVariant = DarkMindRushPalette.inkSecondary,
    outline = DarkMindRushPalette.borderSoft,
    error = DarkMindRushPalette.coralHero,
    onError = Color.White
)

val MindRushTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.4).sp
    ),
    displaySmall = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 18.5.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.15).sp
    ),
    titleLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 15.5.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.1).sp
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.15.sp
    ),
    labelMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 9.5.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun MindRushTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkMindRushPalette else LightMindRushPalette
    val colorScheme = if (darkTheme) MidnightMindColorScheme else LuminousMindColorScheme
    CompositionLocalProvider(LocalMindRushPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MindRushTypography,
            content = content
        )
    }
}
