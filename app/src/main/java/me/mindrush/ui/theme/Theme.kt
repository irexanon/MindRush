package me.mindrush.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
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

// Airy Daylight Surfaces & Structural Neutrals (matched to HTML redesign)
val StudioCanvasBg = Color(0xFFFFFFFF)
val StudioSurfaceWhite = Color(0xFFFFFFFF)
val StudioSurfaceSoft = Color(0xFFF6F3FC)
val StudioBorderSoft = Color(0xFFECE8F5)
val StudioShadowLip = Color(0xFFDCD5EE)

// Warm Header Wash Palette (#F5E9B0 -> #E6DDF6 -> #FFFFFF)
val WashButterCream = Color(0xFFF5E9B0)
val WashPeachWarm = Color(0xFFF9D9D6)
val WashSoftLavender = Color(0xFFE6DDF6)
val WashDeepLavender = Color(0xFFDCCBF7)

// Primary Coral Signature Accent (#E8532F with #B73A1A 3D bottom lip)
val CoralHero = Color(0xFFE8532F)
val CoralHeroBright = Color(0xFFF58A68)
val CoralHeroLight = Color(0xFFFFB9A2)
val CoralHeroDark = Color(0xFFB73A1A)
val CoralTextDark = Color(0xFFC9411F)
val CoralSoftTint = Color(0xFFFFF0E9)
val CoralBlush = Color(0xFFFDD9CC)

// Lavender / Purple Accents (#8E73E8 / #6A4FD0 / #F1ECFC)
val MemoryViolet = Color(0xFF8E73E8)
val MemoryVioletDark = Color(0xFF6A4FD0)
val MemoryVioletDeep = Color(0xFF3B2A8C)
val MemoryVioletTint = Color(0xFFF1ECFC)
val MemoryVioletCard = Color(0xFFE5DCFA)

// Sky / Cyan Accents (#2FA8D8 / #DDF2FA)
val SkyPrimary = Color(0xFF2FA8D8)
val SkyPrimaryBright = Color(0xFF65C9E8)
val SkyPrimaryDark = Color(0xFF0F5675)
val SkySoftTint = Color(0xFFDDF2FA)

// Lime / Volt Accents (#DDEB77 / #EEF6C2)
val LimeVolt = Color(0xFFDDEB77)
val LimeSoftPill = Color(0xFFEEF6C2)
val LimeTextDark = Color(0xFF3C6A0E)
val LimeInkDeep = Color(0xFF3C4310)

// Gold / League Accents (#FFE9A8 -> #FFC96B)
val TrophyGold = Color(0xFFF5A623)
val TrophyGoldBright = Color(0xFFFFC96B)
val TrophyGoldLight = Color(0xFFFFE9A8)
val TrophyGoldDark = Color(0xFF7A5610)
val TrophyGoldTint = Color(0xFFFFF6D1)

// Cognitive Domain Pastel System
val PastelPeachBg = Color(0xFFFDD9CC)
val PastelPeachBand = Color(0xFFE8532F)
val PastelLavenderBg = Color(0xFFE5DCFA)
val PastelLavenderBand = Color(0xFF8E73E8)
val PastelLimeBg = Color(0xFFEEF6C2)
val PastelLimeBand = Color(0xFF7CB82F)
val PastelLemonBg = Color(0xFFFFE9A8)
val PastelLemonBand = Color(0xFFD99416)
val PastelSkyBg = Color(0xFFD8F0F7)
val PastelPinkBg = Color(0xFFFFD3E1)
val PastelCyanRing = Color(0xFF2FA8D8)
val PastelBlueRing = Color(0xFF8E73E8)

// Deep Plum-Navy Editorial Typography Inks (#1E1B2E / #5E5A73 / #8E88A8)
val InkPrimary = Color(0xFF1E1B2E)
val InkBody = Color(0xFF3F3B52)
val InkSecondary = Color(0xFF5E5A73)
val InkMuted = Color(0xFF8E88A8)

// Semantic Status & Progression Accents
val MintSuccess = Color(0xFF1FC98E)
val MintSuccessDark = Color(0xFF129C6C)
val MintSoftTint = Color(0xFFE6FAF2)

val ColorblindAmber = Color(0xFFFF7A00)
val ColorblindAmberDark = Color(0xFFC95B00)

// Signature Redesign Gradient Brushes
val TopHeaderWashBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFF5E9B0),
        Color(0xFFE6DDF6),
        Color(0x00FFFFFF)
    )
)

val WarmSplashBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFFCEBC4),
        Color(0xFFF9D9D6),
        Color(0xFFDCCBF7)
    )
)

val GameDetailHeaderBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFF5E9B0),
        Color(0xFFF9D3C6),
        Color(0xFFDCCBF7)
    )
)

val CoralHeroCardBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFFB9A2),
        Color(0xFFF58A68)
    )
)

val GoldLeagueCardBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFFE9A8),
        Color(0xFFFFC96B)
    )
)

val WeakestSkillBannerBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFFE0EA),
        Color(0xFFE8D9FA)
    )
)

val HeartsShopCardBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFFD3E1),
        Color(0xFFE8D9FA)
    )
)

val PurpleAvatarBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF8E73E8),
        Color(0xFF6A4FD0)
    )
)

private val LuminousMindColorScheme = lightColorScheme(
    primary = CoralHero,
    onPrimary = Color.White,
    primaryContainer = CoralSoftTint,
    onPrimaryContainer = CoralHeroDark,
    secondary = MemoryViolet,
    onSecondary = Color.White,
    secondaryContainer = MemoryVioletTint,
    onSecondaryContainer = MemoryVioletDark,
    tertiary = SkyPrimary,
    onTertiary = Color.White,
    tertiaryContainer = SkySoftTint,
    onTertiaryContainer = SkyPrimaryDark,
    background = StudioCanvasBg,
    onBackground = InkPrimary,
    surface = StudioSurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = StudioSurfaceSoft,
    onSurfaceVariant = InkSecondary,
    outline = StudioBorderSoft,
    error = CoralHero,
    onError = Color.White
)

val MindRushTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp
    ),
    displaySmall = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.15).sp
    ),
    titleLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp
    ),
    labelMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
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
fun MindRushTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LuminousMindColorScheme,
        typography = MindRushTypography,
        content = content
    )
}
