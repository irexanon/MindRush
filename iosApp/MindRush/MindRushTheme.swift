import SwiftUI

// MARK: - Dual Daylight & Midnight Studio Palette (Exact Parity with Android Theme.kt)

public struct MindRushPalette {
    public let isDark: Bool
    public let canvasBg: Color
    public let surfaceWhite: Color
    public let surfaceSoft: Color
    public let borderSoft: Color
    public let coralHero: Color
    public let coralHeroBright: Color
    public let coralSoftTint: Color
    public let coralTextDark: Color
    public let memoryViolet: Color
    public let memoryVioletTint: Color
    public let violetText: Color
    public let skyPrimary: Color
    public let skySoftTint: Color
    public let skyText: Color
    public let limeVolt: Color
    public let limeSoftPill: Color
    public let limeTextDark: Color
    public let trophyGold: Color
    public let trophyGoldTint: Color
    public let goldText: Color
    public let mintSuccess: Color
    public let mintSoftTint: Color
    public let mintText: Color
    public let pastelPeachBg: Color
    public let pastelLavenderBg: Color
    public let pastelLimeBg: Color
    public let pastelLemonBg: Color
    public let pastelSkyBg: Color
    public let pastelPinkBg: Color
    public let inkPrimary: Color
    public let inkSecondary: Color
    public let inkMuted: Color
    public let inverseSurfaceBg: Color
    public let inverseSurfaceContent: Color
    public let darkStageSurfaceBg: Color
    public let heroCardInk: Color

    public static let light = MindRushPalette(
        isDark: false,
        canvasBg: Color(hex: 0xFFFFFFFF),
        surfaceWhite: Color(hex: 0xFFFFFFFF),
        surfaceSoft: Color(hex: 0xFFF6F3FC),
        borderSoft: Color(hex: 0xFFECE8F5),
        coralHero: Color(hex: 0xFFE8532F),
        coralHeroBright: Color(hex: 0xFFF58A68),
        coralSoftTint: Color(hex: 0xFFFFF0E9),
        coralTextDark: Color(hex: 0xFFC9411F),
        memoryViolet: Color(hex: 0xFF8E73E8),
        memoryVioletTint: Color(hex: 0xFFF1ECFC),
        violetText: Color(hex: 0xFF6A4FD0),
        skyPrimary: Color(hex: 0xFF2FA8D8),
        skySoftTint: Color(hex: 0xFFDDF2FA),
        skyText: Color(hex: 0xFF0F5675),
        limeVolt: Color(hex: 0xFFDDEB77),
        limeSoftPill: Color(hex: 0xFFEEF6C2),
        limeTextDark: Color(hex: 0xFF3C6A0E),
        trophyGold: Color(hex: 0xFFF5A623),
        trophyGoldTint: Color(hex: 0xFFFFF6D1),
        goldText: Color(hex: 0xFF7A5610),
        mintSuccess: Color(hex: 0xFF1FC98E),
        mintSoftTint: Color(hex: 0xFFE6FAF2),
        mintText: Color(hex: 0xFF129C6C),
        pastelPeachBg: Color(hex: 0xFFFDD9CC),
        pastelLavenderBg: Color(hex: 0xFFE5DCFA),
        pastelLimeBg: Color(hex: 0xFFEEF6C2),
        pastelLemonBg: Color(hex: 0xFFFFE9A8),
        pastelSkyBg: Color(hex: 0xFFD8F0F7),
        pastelPinkBg: Color(hex: 0xFFFFD3E1),
        inkPrimary: Color(hex: 0xFF1E1B2E),
        inkSecondary: Color(hex: 0xFF5E5A73),
        inkMuted: Color(hex: 0xFF8E88A8),
        inverseSurfaceBg: Color(hex: 0xFF1E1B2E),
        inverseSurfaceContent: Color(hex: 0xFFFFFFFF),
        darkStageSurfaceBg: Color(hex: 0xFF1E1B2E),
        heroCardInk: Color(hex: 0xFF1E1B2E)
    )

    public static let dark = MindRushPalette(
        isDark: true,
        canvasBg: Color(hex: 0xFF0E0D16),
        surfaceWhite: Color(hex: 0xFF171523),
        surfaceSoft: Color(hex: 0xFF211E33),
        borderSoft: Color(hex: 0xFF312C4A),
        coralHero: Color(hex: 0xFFF05D3A),
        coralHeroBright: Color(hex: 0xFFFF8664),
        coralSoftTint: Color(hex: 0xFF331D20),
        coralTextDark: Color(hex: 0xFFFF9377),
        memoryViolet: Color(hex: 0xFF9C84F0),
        memoryVioletTint: Color(hex: 0xFF231E3B),
        violetText: Color(hex: 0xFFBCA9FF),
        skyPrimary: Color(hex: 0xFF3AB5E6),
        skySoftTint: Color(hex: 0xFF182C3C),
        skyText: Color(hex: 0xFF72D4F5),
        limeVolt: Color(hex: 0xFFDDEB77),
        limeSoftPill: Color(hex: 0xFF283018),
        limeTextDark: Color(hex: 0xFFC4EA69),
        trophyGold: Color(hex: 0xFFF7AE2E),
        trophyGoldTint: Color(hex: 0xFF322714),
        goldText: Color(hex: 0xFFFFD884),
        mintSuccess: Color(hex: 0xFF26D497),
        mintSoftTint: Color(hex: 0xFF152E27),
        mintText: Color(hex: 0xFF53E6B0),
        pastelPeachBg: Color(hex: 0xFF342022),
        pastelLavenderBg: Color(hex: 0xFF251F3E),
        pastelLimeBg: Color(hex: 0xFF252F18),
        pastelLemonBg: Color(hex: 0xFF312816),
        pastelSkyBg: Color(hex: 0xFF182B3A),
        pastelPinkBg: Color(hex: 0xFF341D2A),
        inkPrimary: Color(hex: 0xFFF3F1FA),
        inkSecondary: Color(hex: 0xFFA69FC4),
        inkMuted: Color(hex: 0xFF7B7499),
        inverseSurfaceBg: Color(hex: 0xFFEDEAF9),
        inverseSurfaceContent: Color(hex: 0xFF161423),
        darkStageSurfaceBg: Color(hex: 0xFF221E36),
        heroCardInk: Color(hex: 0xFFFFFFFF)
    )
}

extension Color {
    init(hex: UInt32, alpha: Double = 1.0) {
        let r = Double((hex >> 16) & 0xFF) / 255.0
        let g = Double((hex >> 8) & 0xFF) / 255.0
        let b = Double(hex & 0xFF) / 255.0
        self.init(.sRGB, red: r, green: g, blue: b, opacity: alpha)
    }
}
