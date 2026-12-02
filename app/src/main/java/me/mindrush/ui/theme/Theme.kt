package me.mindrush.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import me.mindrush.R

// =====================================================================
// MINDRUSH — BRAIN WARS REDESIGN TYPOGRAPHY & COLOR SYSTEM
// Rounded friendly Nunito display & body font + Roboto Mono telemetry
// Warm butter-cream to soft-lavender header washes, deep plum-navy ink,
// vibrant coral 3D CTAs, and pastel domain cards.
// =====================================================================

val NunitoFont = FontFamily(
    Font(R.font.nunito, FontWeight.Normal),
    Font(R.font.nunito, FontWeight.Medium),
    Font(R.font.nunito, FontWeight.SemiBold),
    Font(R.font.nunito, FontWeight.Bold),
    Font(R.font.nunito, FontWeight.ExtraBold),
    Font(R.font.nunito, FontWeight.Black)
)

val GoogleSansFont = NunitoFont
val RobotoBodyFont = NunitoFont
val ArcadeDisplayFont = NunitoFont
val GameBodyFont = NunitoFont

val TelemetryMonoFont = FontFamily(
    Font(R.font.roboto_mono_medium, FontWeight.Normal),
    Font(R.font.roboto_mono_medium, FontWeight.Medium),
    Font(R.font.roboto_mono_bold, FontWeight.SemiBold),
    Font(R.font.roboto_mono_bold, FontWeight.Bold)
)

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

// Cognitive Domain Pastel System (matched to HTML screen #2, #9, #10)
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
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Black,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Black,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp
    ),
    displaySmall = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Black,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Black,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.15).sp
    ),
    titleLarge = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.15).sp
    ),
    titleMedium = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp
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
