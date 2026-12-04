import SwiftUI

@main
struct MindRushIOSApp: App {
    @StateObject private var store = MindRushStore()

    var body: some Scene {
        WindowGroup {
            MindRushRootView(store: store)
        }
    }
}

public struct MindRushRootView: View {
    @ObservedObject var store: MindRushStore
    @Environment(\.colorScheme) private var systemColorScheme
    @State private var selectedTab: Int = 0
    @State private var showSettingsSheet: Bool = false
    @State private var searchQuery: String = ""
    @State private var selectedAxisFilter: CognitiveAxis? = nil

    private var isDarkResolved: Bool {
        switch store.themeMode {
        case .system: return systemColorScheme == .dark
        case .light: return false
        case .dark: return true
        }
    }

    private var palette: MindRushPalette {
        isDarkResolved ? .dark : .light
    }

    private var preferredScheme: ColorScheme? {
        switch store.themeMode {
        case .system: return nil
        case .light: return .light
        case .dark: return .dark
        }
    }

    public init(store: MindRushStore) {
        self.store = store
    }

    public var body: some View {
        ZStack {
            palette.canvasBg.ignoresSafeArea()

            if store.sessionPhase != .idle {
                MindRushSessionContainerView(store: store, palette: palette)
            } else {
                VStack(spacing: 0) {
                    Group {
                        switch selectedTab {
                        case 0:
                            ArenaHomeIOSView(
                                store: store,
                                palette: palette,
                                onOpenTraining: { selectedTab = 1 },
                                onOpenProfile: { selectedTab = 2 },
                                onOpenSettings: { showSettingsSheet = true }
                            )
                        case 1:
                            TrainingLibraryIOSView(
                                store: store,
                                palette: palette,
                                searchQuery: $searchQuery,
                                selectedAxis: $selectedAxisFilter
                            )
                        default:
                            ProfilePassportIOSView(
                                store: store,
                                palette: palette,
                                onOpenSettings: { showSettingsSheet = true }
                            )
                        }
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)

                    CompactBottomNavBarIOS(selectedTab: $selectedTab, palette: palette)
                }
            }
        }
        .preferredColorScheme(preferredScheme)
        .sheet(isPresented: $showSettingsSheet) {
            SettingsSheetIOSView(store: store, palette: palette)
                .preferredColorScheme(preferredScheme)
        }
    }
}

// MARK: - Tab 0: Compact De-congested Home Dashboard

private struct ArenaHomeIOSView: View {
    @ObservedObject var store: MindRushStore
    let palette: MindRushPalette
    let onOpenTraining: () -> Void
    let onOpenProfile: () -> Void
    let onOpenSettings: () -> Void

    var body: some View {
        let grade = AnimalGradeCatalog.fromIndex(store.profile.gradeIndex)
        let nextGrade = AnimalGradeCatalog.fromIndex(min(24, store.profile.gradeIndex + 1))

        ScrollView(showsIndicators: false) {
            VStack(spacing: 10) {
                // Compact Top Bar
                HStack(spacing: 8) {
                    Button(action: onOpenProfile) {
                        HStack(spacing: 8) {
                            ZStack(alignment: .bottomTrailing) {
                                Text(grade.symbolEmoji)
                                    .font(.system(size: 20))
                                    .frame(width: 38, height: 38)
                                    .background(palette.memoryViolet)
                                    .clipShape(Circle())
                                Circle()
                                    .fill(!store.isOnline ? palette.coralHero : (store.isCloudSignedIn ? palette.mintSuccess : palette.trophyGold))
                                    .frame(width: 11, height: 11)
                            }
                            VStack(alignment: .leading, spacing: 1) {
                                HStack(spacing: 5) {
                                    Text(store.profile.name)
                                        .font(.system(size: 13.5, weight: .bold, design: .rounded))
                                        .foregroundColor(palette.inkPrimary)
                                        .lineLimit(1)
                                    Text(!store.isOnline ? "OFFLINE" : (store.isCloudSignedIn ? "ONLINE" : "GUEST"))
                                        .font(.system(size: 8, weight: .heavy, design: .monospaced))
                                        .foregroundColor(!store.isOnline ? palette.coralTextDark : (store.isCloudSignedIn ? palette.mintText : palette.goldText))
                                        .padding(.horizontal, 6)
                                        .padding(.vertical, 2)
                                        .background(!store.isOnline ? palette.coralSoftTint : (store.isCloudSignedIn ? palette.mintSoftTint : palette.trophyGoldTint))
                                        .clipShape(Capsule())
                                }
                                Text(!store.isOnline ? "Offline · Practice Mode" : "\(grade.animalName) · G\(grade.gradeIndex)")
                                    .font(.system(size: 10.5, weight: .medium))
                                    .foregroundColor(!store.isOnline ? palette.coralTextDark : palette.inkSecondary)
                            }
                        }
                    }

                    Spacer()

                    Text("\(store.profile.experience) XP")
                        .font(.system(size: 11, weight: .bold, design: .monospaced))
                        .foregroundColor(palette.inkPrimary)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 6)
                        .background(palette.surfaceWhite)
                        .overlay(Capsule().stroke(palette.borderSoft, lineWidth: 1))
                        .clipShape(Capsule())

                    Button(action: onOpenSettings) {
                        Image(systemName: "gearshape.fill")
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundColor(palette.inkPrimary)
                            .frame(width: 36, height: 36)
                            .background(palette.surfaceWhite)
                            .overlay(RoundedRectangle(cornerRadius: 11).stroke(palette.borderSoft, lineWidth: 1))
                            .cornerRadius(11)
                    }
                }
                .padding(.horizontal, 16)
                .padding(.top, 8)

                // Dark Stage Animal Grade Progress Banner
                HStack(spacing: 10) {
                    Text(grade.symbolEmoji)
                        .font(.system(size: 20))
                        .frame(width: 38, height: 38)
                        .background(palette.limeVolt)
                        .cornerRadius(11)

                    VStack(alignment: .leading, spacing: 5) {
                        HStack {
                            Text("Grade \(grade.gradeIndex) · \(grade.animalName)")
                                .font(.system(size: 13, weight: .bold, design: .rounded))
                                .foregroundColor(.white)
                            Spacer()
                            Text("Next: \(nextGrade.animalName)")
                                .font(.system(size: 10.5, weight: .bold))
                                .foregroundColor(palette.limeVolt)
                        }
                        GeometryReader { geo in
                            ZStack(alignment: .leading) {
                                Capsule().fill(Color.white.opacity(0.16))
                                Capsule().fill(palette.limeVolt).frame(width: geo.size.width * 0.62)
                            }
                        }
                        .frame(height: 5)
                    }
                }
                .padding(12)
                .background(palette.darkStageSurfaceBg)
                .overlay(
                    RoundedRectangle(cornerRadius: 18)
                        .stroke(palette.isDark ? palette.borderSoft : .clear, lineWidth: 1)
                )
                .cornerRadius(18)
                .padding(.horizontal, 16)

                // Unified Quick Match Hero Card (Play Now + Live 1v1 in a single card)
                VStack(alignment: .leading, spacing: 10) {
                    HStack {
                        VStack(alignment: .leading, spacing: 4) {
                            Text(store.isOnline ? "3-ROUND ARENA" : "OFFLINE · 3 ROUNDS")
                                .font(.system(size: 9, weight: .bold, design: .monospaced))
                                .foregroundColor(palette.heroCardInk)
                                .padding(.horizontal, 8)
                                .padding(.vertical, 3)
                                .background(palette.heroCardInk.opacity(0.16))
                                .clipShape(Capsule())

                            Text("Quick Match")
                                .font(.system(size: 20, weight: .heavy, design: .rounded))
                                .foregroundColor(palette.heroCardInk)
                            Text("3 diverse games · ~60s")
                                .font(.system(size: 11.5, weight: .semibold))
                                .foregroundColor(palette.heroCardInk.opacity(0.8))
                        }
                        Spacer()
                        Image(systemName: "brain.head.profile")
                            .font(.system(size: 38, weight: .bold))
                            .foregroundColor(palette.heroCardInk)
                    }

                    HStack(spacing: 8) {
                        Button(action: {
                            let first = MiniGameType.drawDiverseBattleSet(seed: Int64(Date().timeIntervalSince1970)).first ?? .operations
                            store.startRound(first, quickMatch: true)
                        }) {
                            HStack(spacing: 4) {
                                Image(systemName: "play.fill")
                                Text("Play Now")
                            }
                            .font(.system(size: 12.5, weight: .bold, design: .rounded))
                            .foregroundColor(palette.inverseSurfaceContent)
                            .frame(maxWidth: .infinity, minHeight: 42)
                            .background(palette.inverseSurfaceBg)
                            .clipShape(Capsule())
                        }

                        Button(action: {
                            let first = MiniGameType.drawDiverseBattleSet(seed: Int64(Date().timeIntervalSince1970)).first ?? .flickMaster
                            store.openGameBriefing(first, quickMatch: true)
                        }) {
                            HStack(spacing: 4) {
                                Image(systemName: store.isOnline ? "globe" : "wifi.slash")
                                Text(store.isOnline ? "Live 1v1" : "Live · Offline")
                            }
                            .font(.system(size: 12.5, weight: .bold, design: .rounded))
                            .foregroundColor(palette.inkPrimary)
                            .frame(maxWidth: .infinity, minHeight: 42)
                            .background(palette.surfaceWhite.opacity(0.94))
                            .clipShape(Capsule())
                        }
                    }
                }
                .padding(14)
                .background(
                    LinearGradient(
                        colors: palette.isDark
                            ? [Color(hex: 0xFFE06448), Color(hex: 0xFFC23F22)]
                            : [Color(hex: 0xFFFFB9A2), Color(hex: 0xFFF58A68)],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )
                .cornerRadius(22)
                .padding(.horizontal, 16)

                // Pick a Game Header + Horizontal Carousel
                HStack {
                    Text("Pick a game")
                        .font(.system(size: 16, weight: .heavy, design: .rounded))
                        .foregroundColor(palette.inkPrimary)
                    Spacer()
                    Button(action: onOpenTraining) {
                        Text("See all")
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundColor(palette.coralHero)
                    }
                }
                .padding(.horizontal, 16)
                .padding(.top, 2)

                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 9) {
                        ForEach(Array(MiniGameType.allCases.prefix(8))) { game in
                            Button(action: { store.openGameBriefing(game) }) {
                                VStack(alignment: .leading, spacing: 8) {
                                    HStack {
                                        Image(systemName: iconForAxis(game.primaryAxis))
                                            .font(.system(size: 18, weight: .bold))
                                            .foregroundColor(palette.coralHero)
                                            .frame(width: 40, height: 40)
                                            .background(palette.surfaceWhite)
                                            .cornerRadius(12)
                                        Spacer()
                                        if let best = store.records[game.originalId]?.bestScore, best > 0 {
                                            Text("\(best)")
                                                .font(.system(size: 9.5, weight: .bold, design: .monospaced))
                                                .foregroundColor(palette.inkPrimary)
                                                .padding(.horizontal, 6)
                                                .padding(.vertical, 3)
                                                .background(palette.surfaceWhite.opacity(0.88))
                                                .clipShape(Capsule())
                                        }
                                    }
                                    Spacer(minLength: 4)
                                    Text(game.title)
                                        .font(.system(size: 12.5, weight: .bold, design: .rounded))
                                        .foregroundColor(palette.inkPrimary)
                                        .lineLimit(2)
                                        .multilineTextAlignment(.leading)
                                    Text(game.primaryAxis.label)
                                        .font(.system(size: 10.5, weight: .medium))
                                        .foregroundColor(palette.violetText)
                                }
                                .padding(10)
                                .frame(width: 124, height: 128, alignment: .topLeading)
                                .background(palette.pastelLavenderBg)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 17)
                                        .stroke(palette.isDark ? palette.borderSoft : .clear, lineWidth: 1)
                                )
                                .cornerRadius(17)
                            }
                        }
                    }
                    .padding(.horizontal, 16)
                }
            }
            .padding(.bottom, 20)
        }
    }

    private func iconForAxis(_ axis: CognitiveAxis) -> String {
        switch axis {
        case .speed: return "bolt.fill"
        case .judgment: return "arrow.left.arrow.right"
        case .calculation: return "plus.forwardslash.minus"
        case .accuracy: return "scope"
        case .observation: return "eye.fill"
        case .memory: return "square.grid.3x3.fill"
        }
    }
}

// MARK: - Tab 1: All 30 Mini-Games Library

private struct TrainingLibraryIOSView: View {
    @ObservedObject var store: MindRushStore
    let palette: MindRushPalette
    @Binding var searchQuery: String
    @Binding var selectedAxis: CognitiveAxis?

    private var filteredGames: [MiniGameType] {
        MiniGameType.allCases.filter { game in
            let matchesSearch = searchQuery.isEmpty ||
                game.title.localizedCaseInsensitiveContains(searchQuery) ||
                game.subtitle.localizedCaseInsensitiveContains(searchQuery)
            let matchesAxis = selectedAxis == nil || game.primaryAxis == selectedAxis
            return matchesSearch && matchesAxis
        }
    }

    var body: some View {
        ScrollView(showsIndicators: false) {
            VStack(spacing: 10) {
                HStack {
                    Text("Training")
                        .font(.system(size: 20, weight: .heavy, design: .rounded))
                        .foregroundColor(palette.inkPrimary)
                    Spacer()
                    Text("30 Mini-Games")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundColor(palette.coralHero)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 4)
                        .background(palette.surfaceWhite)
                        .overlay(Capsule().stroke(palette.borderSoft, lineWidth: 1))
                        .clipShape(Capsule())
                }
                .padding(.horizontal, 16)
                .padding(.top, 8)

                // Search Field
                HStack {
                    Image(systemName: "magnifyingglass")
                        .foregroundColor(palette.inkMuted)
                    TextField("Search games by name or skill...", text: $searchQuery)
                        .font(.system(size: 13))
                        .foregroundColor(palette.inkPrimary)
                }
                .padding(11)
                .background(palette.surfaceWhite)
                .overlay(RoundedRectangle(cornerRadius: 14).stroke(palette.borderSoft, lineWidth: 1))
                .cornerRadius(14)
                .padding(.horizontal, 16)

                // Axis Filter Pills
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 6) {
                        FilterChipPill(
                            label: "All",
                            active: selectedAxis == nil,
                            palette: palette,
                            action: { selectedAxis = nil }
                        )
                        ForEach(CognitiveAxis.allCases) { axis in
                            FilterChipPill(
                                label: axis.label,
                                active: selectedAxis == axis,
                                palette: palette,
                                action: { selectedAxis = axis }
                            )
                        }
                    }
                    .padding(.horizontal, 16)
                }

                // Compact Game Rows
                LazyVStack(spacing: 8) {
                    ForEach(filteredGames) { game in
                        let best = store.records[game.originalId]?.bestScore ?? 0
                        Button(action: { store.openGameBriefing(game) }) {
                            HStack(spacing: 10) {
                                Text("#\(game.originalId + 1)")
                                    .font(.system(size: 11, weight: .heavy, design: .monospaced))
                                    .foregroundColor(palette.violetText)
                                    .frame(width: 40, height: 40)
                                    .background(palette.pastelLavenderBg)
                                    .cornerRadius(12)

                                VStack(alignment: .leading, spacing: 2) {
                                    Text(game.title)
                                        .font(.system(size: 13.5, weight: .bold, design: .rounded))
                                        .foregroundColor(palette.inkPrimary)
                                    Text(best > 0 ? "\(game.primaryAxis.label) · Best \(best)" : "\(game.primaryAxis.label) · \(game.subtitle)")
                                        .font(.system(size: 11, weight: .medium))
                                        .foregroundColor(palette.inkMuted)
                                }

                                Spacer()

                                Image(systemName: "play.fill")
                                    .font(.system(size: 13, weight: .bold))
                                    .foregroundColor(.white)
                                    .frame(width: 36, height: 36)
                                    .background(palette.coralHero)
                                    .clipShape(Circle())
                            }
                            .padding(.horizontal, 11)
                            .padding(.vertical, 8)
                            .background(palette.surfaceWhite)
                            .overlay(RoundedRectangle(cornerRadius: 16).stroke(palette.borderSoft, lineWidth: 1))
                            .cornerRadius(16)
                        }
                    }
                }
                .padding(.horizontal, 16)
            }
            .padding(.bottom, 20)
        }
    }
}

private struct FilterChipPill: View {
    let label: String
    let active: Bool
    let palette: MindRushPalette
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(label)
                .font(.system(size: 11, weight: .semibold))
                .foregroundColor(active ? palette.inverseSurfaceContent : palette.inkPrimary)
                .padding(.horizontal, 12)
                .padding(.vertical, 6)
                .background(active ? palette.inverseSurfaceBg : palette.surfaceSoft)
                .clipShape(Capsule())
        }
    }
}

// MARK: - Tab 2: Professional Player Passport Profile

private struct ProfilePassportIOSView: View {
    @ObservedObject var store: MindRushStore
    let palette: MindRushPalette
    let onOpenSettings: () -> Void

    var body: some View {
        let grade = AnimalGradeCatalog.fromIndex(store.profile.gradeIndex)

        ScrollView(showsIndicators: false) {
            VStack(spacing: 12) {
                HStack {
                    Text("Profile")
                        .font(.system(size: 21, weight: .heavy, design: .rounded))
                        .foregroundColor(palette.inkPrimary)
                    Spacer()
                    Button(action: onOpenSettings) {
                        Image(systemName: "gearshape.fill")
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundColor(palette.inkPrimary)
                            .frame(width: 36, height: 36)
                            .background(palette.surfaceWhite)
                            .overlay(RoundedRectangle(cornerRadius: 11).stroke(palette.borderSoft, lineWidth: 1))
                            .cornerRadius(11)
                    }
                }
                .padding(.horizontal, 16)
                .padding(.top, 8)

                // Dark Studio Passport Card
                VStack(alignment: .leading, spacing: 12) {
                    HStack(spacing: 12) {
                        Text(grade.symbolEmoji)
                            .font(.system(size: 30))
                            .frame(width: 60, height: 60)
                            .background(palette.memoryViolet)
                            .clipShape(Circle())

                        VStack(alignment: .leading, spacing: 3) {
                            Text(store.profile.name)
                                .font(.system(size: 18, weight: .heavy, design: .rounded))
                                .foregroundColor(.white)
                            Text("Grade \(grade.gradeIndex) · \(grade.animalName) (\(grade.tierTitle))")
                                .font(.system(size: 12, weight: .semibold))
                                .foregroundColor(palette.limeVolt)
                        }
                        Spacer()
                    }

                    HStack(spacing: 10) {
                        PassportMetricBadge(label: "RATING", value: "\(store.profile.rating) RP")
                        PassportMetricBadge(label: "WIN RATE", value: "\(store.profile.winRatePercent)%")
                        PassportMetricBadge(label: "STREAK", value: "\(store.profile.currentStreakDays)d")
                    }
                }
                .padding(16)
                .background(
                    LinearGradient(
                        colors: [Color(hex: 0xFF1E1B2E), Color(hex: 0xFF3B2A8C)],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )
                .cornerRadius(22)
                .padding(.horizontal, 16)

                // 6-Axis Cognitive Breakdown
                VStack(alignment: .leading, spacing: 10) {
                    Text("6-AXIS COGNITIVE RADAR")
                        .font(.system(size: 10, weight: .heavy, design: .monospaced))
                        .foregroundColor(palette.inkMuted)

                    ForEach(CognitiveAxis.allCases) { axis in
                        let val = store.profile.scoreForAxis(axis)
                        HStack {
                            Text(axis.label)
                                .font(.system(size: 12.5, weight: .bold))
                                .foregroundColor(palette.inkPrimary)
                                .frame(width: 92, alignment: .leading)
                            GeometryReader { geo in
                                ZStack(alignment: .leading) {
                                    Capsule().fill(palette.surfaceSoft)
                                    Capsule().fill(palette.coralHero).frame(width: geo.size.width * CGFloat(val) / 100.0)
                                }
                            }
                            .frame(height: 7)
                            Text("\(val)")
                                .font(.system(size: 11.5, weight: .bold, design: .monospaced))
                                .foregroundColor(palette.inkSecondary)
                                .frame(width: 28, alignment: .trailing)
                        }
                    }
                }
                .padding(14)
                .background(palette.surfaceWhite)
                .overlay(RoundedRectangle(cornerRadius: 18).stroke(palette.borderSoft, lineWidth: 1))
                .cornerRadius(18)
                .padding(.horizontal, 16)
            }
            .padding(.bottom, 20)
        }
    }
}

private struct PassportMetricBadge: View {
    let label: String
    let value: String

    var body: some View {
        VStack(spacing: 2) {
            Text(label)
                .font(.system(size: 8.5, weight: .bold, design: .monospaced))
                .foregroundColor(Color.white.opacity(0.65))
            Text(value)
                .font(.system(size: 13.5, weight: .heavy, design: .monospaced))
                .foregroundColor(.white)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 8)
        .background(Color.white.opacity(0.1))
        .cornerRadius(12)
    }
}

// MARK: - Settings Sheet with 3-Way Appearance Selector (System / Light / Dark) and Account Sign-Out

private struct SettingsSheetIOSView: View {
    @ObservedObject var store: MindRushStore
    let palette: MindRushPalette
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    // APPEARANCE 3-Way Selector
                    VStack(alignment: .leading, spacing: 8) {
                        Text("APPEARANCE")
                            .font(.system(size: 10, weight: .heavy, design: .monospaced))
                            .foregroundColor(palette.inkMuted)

                        HStack(spacing: 8) {
                            ForEach(AppThemeMode.allCases) { mode in
                                let active = store.themeMode == mode
                                Button(action: { store.themeMode = mode }) {
                                    Text(mode.label)
                                        .font(.system(size: 12.5, weight: .bold, design: .rounded))
                                        .foregroundColor(active ? .white : palette.inkPrimary)
                                        .frame(maxWidth: .infinity, minHeight: 40)
                                        .background(active ? palette.coralHero : palette.surfaceSoft)
                                        .cornerRadius(12)
                                }
                            }
                        }
                    }
                    .padding(14)
                    .background(palette.surfaceWhite)
                    .overlay(RoundedRectangle(cornerRadius: 18).stroke(palette.borderSoft, lineWidth: 1))
                    .cornerRadius(18)

                    // Sound / Music / Haptics / Colorblind Toggles
                    VStack(spacing: 10) {
                        Toggle("Sound Effects", isOn: $store.soundEnabled)
                        Divider()
                        Toggle("Arena Music", isOn: $store.musicEnabled)
                        Divider()
                        Toggle("Haptic Feedback", isOn: $store.hapticsEnabled)
                        Divider()
                        Toggle("Colorblind High-Contrast Shapes", isOn: $store.profile.colorblindMode)
                    }
                    .font(.system(size: 13.5, weight: .semibold))
                    .foregroundColor(palette.inkPrimary)
                    .padding(14)
                    .background(palette.surfaceWhite)
                    .overlay(RoundedRectangle(cornerRadius: 18).stroke(palette.borderSoft, lineWidth: 1))
                    .cornerRadius(18)

                    // Cloud Account & Sign-Out inside Settings
                    VStack(alignment: .leading, spacing: 10) {
                        Text("ACCOUNT & CLOUD SYNC")
                            .font(.system(size: 10, weight: .heavy, design: .monospaced))
                            .foregroundColor(palette.inkMuted)

                        if store.isCloudSignedIn {
                            HStack {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("Signed In · Auto-Sync Active")
                                        .font(.system(size: 13, weight: .bold))
                                        .foregroundColor(palette.mintText)
                                    Text(store.cloudAccountEmail)
                                        .font(.system(size: 11.5))
                                        .foregroundColor(palette.inkSecondary)
                                }
                                Spacer()
                                Button(action: { store.signOutCloudAccount() }) {
                                    Text("Log Out")
                                        .font(.system(size: 12, weight: .bold))
                                        .foregroundColor(palette.coralTextDark)
                                        .padding(.horizontal, 12)
                                        .padding(.vertical, 7)
                                        .background(palette.coralSoftTint)
                                        .cornerRadius(10)
                                }
                            }
                        } else {
                            Button(action: { store.signInCloudAccount() }) {
                                HStack {
                                    Image(systemName: "apple.logo")
                                    Text("Continue with Apple / Google")
                                }
                                .font(.system(size: 13.5, weight: .bold))
                                .foregroundColor(palette.inverseSurfaceContent)
                                .frame(maxWidth: .infinity, minHeight: 44)
                                .background(palette.inverseSurfaceBg)
                                .cornerRadius(12)
                            }
                        }
                    }
                    .padding(14)
                    .background(palette.surfaceWhite)
                    .overlay(RoundedRectangle(cornerRadius: 18).stroke(palette.borderSoft, lineWidth: 1))
                    .cornerRadius(18)
                }
                .padding(16)
            }
            .background(palette.canvasBg.ignoresSafeArea())
            .navigationTitle("Settings")
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("Done") { dismiss() }
                }
            }
        }
    }
}

// MARK: - Sleek Compact Floating Bottom Bar

private struct CompactBottomNavBarIOS: View {
    @Binding var selectedTab: Int
    let palette: MindRushPalette

    private let items: [(String, String)] = [
        ("Home", "house.fill"),
        ("Training", "gamecontroller.fill"),
        ("Profile", "person.fill")
    ]

    var body: some View {
        HStack {
            ForEach(0..<items.count, id: \.self) { idx in
                let active = selectedTab == idx
                Button(action: { selectedTab = idx }) {
                    if active {
                        Image(systemName: items[idx].1)
                            .font(.system(size: 17, weight: .bold))
                            .foregroundColor(.white)
                            .frame(width: 44, height: 44)
                            .background(palette.coralHero)
                            .cornerRadius(14)
                    } else {
                        VStack(spacing: 2) {
                            Image(systemName: items[idx].1)
                                .font(.system(size: 16, weight: .semibold))
                                .foregroundColor(palette.inkMuted)
                            Text(items[idx].0)
                                .font(.system(size: 10, weight: .semibold))
                                .foregroundColor(palette.inkSecondary)
                        }
                        .frame(minWidth: 54, minHeight: 44)
                    }
                }
                .frame(maxWidth: .infinity)
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 6)
        .background(palette.surfaceWhite)
        .overlay(
            Rectangle()
                .fill(palette.borderSoft)
                .frame(height: 1),
            alignment: .top
        )
    }
}
