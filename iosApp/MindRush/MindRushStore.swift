import Foundation
import Network
import SwiftUI
#if canImport(UIKit)
import UIKit
#endif

// MARK: - Persistent Player Profile & Game Record Entities

public struct PlayerProfileData: Codable, Equatable {
    public var name: String = "Challenger"
    public var avatarColorIndex: Int = 0
    public var gradeIndex: Int = 0
    public var experience: Int = 140
    public var rating: Int = 1200
    public var totalWins: Int = 4
    public var totalLosses: Int = 1
    public var totalDraws: Int = 0
    public var currentStreakDays: Int = 2
    public var bestDailyChallengeScore: Int = 0
    public var speedScore: Int = 620
    public var judgmentScore: Int = 590
    public var calculationScore: Int = 640
    public var accuracyScore: Int = 580
    public var observationScore: Int = 560
    public var memoryScore: Int = 610
    public var colorblindMode: Bool = false

    public var winRatePercent: Int {
        let total = totalWins + totalLosses + totalDraws
        guard total > 0 else { return 0 }
        return Int((Double(totalWins) / Double(total) * 100.0).rounded())
    }

    public func scoreForAxis(_ axis: CognitiveAxis) -> Int {
        let raw: Int
        switch axis {
        case .speed: raw = speedScore
        case .judgment: raw = judgmentScore
        case .calculation: raw = calculationScore
        case .accuracy: raw = accuracyScore
        case .observation: raw = observationScore
        case .memory: raw = memoryScore
        }
        return max(12, min(99, Int((Double(raw) / 10.0).rounded())))
    }
}

public struct GameRecordData: Codable, Equatable {
    public var gameId: Int
    public var bestScore: Int
    public var timesPlayed: Int
    public var isFavorite: Bool
}

public enum ActiveSessionPhase: Equatable {
    case idle
    case briefing(MiniGameType)
    case activeRound(MiniGameType)
    case roundResult(MiniGameType, Int, Int, Bool)
}

// MARK: - Main MindRush iOS Observable Store

@MainActor
public final class MindRushStore: ObservableObject {
    @Published public var profile: PlayerProfileData {
        didSet { saveProfile() }
    }
    @Published public var records: [Int: GameRecordData] {
        didSet { saveRecords() }
    }
    @Published public var themeMode: AppThemeMode {
        didSet { UserDefaults.standard.set(themeMode.rawValue, forKey: Self.themeKey) }
    }
    @Published public var isOnline: Bool = true
    @Published public var isCloudSignedIn: Bool = false
    @Published public var cloudAccountEmail: String = ""
    @Published public var soundEnabled: Bool = true
    @Published public var musicEnabled: Bool = true
    @Published public var hapticsEnabled: Bool = true

    // Active Gameplay Round State
    @Published public var sessionPhase: ActiveSessionPhase = .idle
    @Published public var roundSeed: Int64 = 2026
    @Published public var playerRoundScore: Int = 0
    @Published public var rivalRoundScore: Int = 0
    @Published public var currentCombo: Int = 0
    @Published public var timeRemainingSec: Int = ScoringEngine.trainingTimeLimitSec
    @Published public var lastPopupText: String = ""
    @Published public var isQuickMatchSeries: Bool = false

    private static let profileKey = "mindrush_ios_profile_v2"
    private static let recordsKey = "mindrush_ios_records_v2"
    private static let themeKey = "mindrush_ios_theme_mode"

    private let pathMonitor = NWPathMonitor()
    private let monitorQueue = DispatchQueue(label: "com.mindrush.network.monitor")
    private var roundTimer: Timer?

    public init() {
        if let rawTheme = UserDefaults.standard.string(forKey: Self.themeKey),
           let parsed = AppThemeMode(rawValue: rawTheme) {
            self.themeMode = parsed
        } else {
            self.themeMode = .system
        }

        if let data = UserDefaults.standard.data(forKey: Self.profileKey),
           let decoded = try? JSONDecoder().decode(PlayerProfileData.self, from: data) {
            self.profile = decoded
        } else {
            self.profile = PlayerProfileData()
        }

        if let data = UserDefaults.standard.data(forKey: Self.recordsKey),
           let decoded = try? JSONDecoder().decode([Int: GameRecordData].self, from: data) {
            self.records = decoded
        } else {
            self.records = [
                0: GameRecordData(gameId: 0, bestScore: 340, timesPlayed: 4, isFavorite: true),
                1: GameRecordData(gameId: 1, bestScore: 310, timesPlayed: 3, isFavorite: false),
                4: GameRecordData(gameId: 4, bestScore: 380, timesPlayed: 5, isFavorite: true)
            ]
        }

        startNetworkMonitoring()
    }

    private func startNetworkMonitoring() {
        pathMonitor.pathUpdateHandler = { [weak self] path in
            let online = path.status == .satisfied
            Task { @MainActor in
                self?.isOnline = online
            }
        }
        pathMonitor.start(queue: monitorQueue)
    }

    public func toggleFavorite(gameId: Int) {
        var current = records[gameId] ?? GameRecordData(gameId: gameId, bestScore: 0, timesPlayed: 0, isFavorite: false)
        current.isFavorite.toggle()
        records[gameId] = current
        triggerSelectionHaptic()
    }

    public func signInCloudAccount(email: String = "player@icloud.com") {
        guard isOnline else { return }
        isCloudSignedIn = true
        cloudAccountEmail = email
        triggerSelectionHaptic()
    }

    public func signOutCloudAccount() {
        isCloudSignedIn = false
        cloudAccountEmail = ""
        triggerSelectionHaptic()
    }

    public func openGameBriefing(_ game: MiniGameType, quickMatch: Bool = false) {
        isQuickMatchSeries = quickMatch
        sessionPhase = .briefing(game)
        triggerSelectionHaptic()
    }

    public func startRound(_ game: MiniGameType, quickMatch: Bool = false) {
        roundTimer?.invalidate()
        isQuickMatchSeries = quickMatch
        roundSeed = Int64(Date().timeIntervalSince1970 * 1000)
        playerRoundScore = 0
        rivalRoundScore = 0
        currentCombo = 0
        lastPopupText = ""
        timeRemainingSec = ScoringEngine.trainingTimeLimitSec
        sessionPhase = .activeRound(game)
        triggerSelectionHaptic()

        roundTimer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { [weak self] _ in
            Task { @MainActor in
                guard let self = self else { return }
                if self.timeRemainingSec > 1 {
                    self.timeRemainingSec -= 1
                    if self.isQuickMatchSeries && self.timeRemainingSec % 2 == 0 {
                        self.rivalRoundScore += Int.random(in: 18...34)
                    }
                } else {
                    self.finishActiveRound(game: game)
                }
            }
        }
    }

    public func submitAnswer(game: MiniGameType, isCorrect: Bool, reactionMs: Int64 = 320) {
        let calc = ScoringEngine.calcPlayerPoint(
            factor: game.factor,
            isCorrect: isCorrect,
            currentScore: playerRoundScore,
            currentCombo: currentCombo,
            reactionTimeMs: reactionMs
        )
        playerRoundScore = max(0, playerRoundScore + calc.totalPointDelta)
        currentCombo = calc.newComboCount
        lastPopupText = calc.popupText
        triggerAnswerHaptic(correct: isCorrect)
    }

    public func finishActiveRound(game: MiniGameType) {
        roundTimer?.invalidate()
        roundTimer = nil

        var rec = records[game.originalId] ?? GameRecordData(gameId: game.originalId, bestScore: 0, timesPlayed: 0, isFavorite: false)
        let isNewBest = playerRoundScore > rec.bestScore
        rec.bestScore = max(rec.bestScore, playerRoundScore)
        rec.timesPlayed += 1
        records[game.originalId] = rec

        profile.experience += max(25, playerRoundScore / 8)
        for grade in AnimalGradeCatalog.all.reversed() where profile.experience >= grade.requiredExp {
            profile.gradeIndex = max(profile.gradeIndex, grade.gradeIndex)
            break
        }

        if isQuickMatchSeries {
            if playerRoundScore >= rivalRoundScore {
                profile.totalWins += 1
                profile.rating += 14
            } else {
                profile.totalLosses += 1
                profile.rating = max(800, profile.rating - 8)
            }
        }

        bumpAxisScore(game.primaryAxis, delta: 14)
        sessionPhase = .roundResult(game, playerRoundScore, rivalRoundScore, isNewBest)
    }

    public func exitSessionToHub() {
        roundTimer?.invalidate()
        roundTimer = nil
        sessionPhase = .idle
    }

    private func bumpAxisScore(_ axis: CognitiveAxis, delta: Int) {
        switch axis {
        case .speed: profile.speedScore = min(990, profile.speedScore + delta)
        case .judgment: profile.judgmentScore = min(990, profile.judgmentScore + delta)
        case .calculation: profile.calculationScore = min(990, profile.calculationScore + delta)
        case .accuracy: profile.accuracyScore = min(990, profile.accuracyScore + delta)
        case .observation: profile.observationScore = min(990, profile.observationScore + delta)
        case .memory: profile.memoryScore = min(990, profile.memoryScore + delta)
        }
    }

    private func saveProfile() {
        if let data = try? JSONEncoder().encode(profile) {
            UserDefaults.standard.set(data, forKey: Self.profileKey)
        }
    }

    private func saveRecords() {
        if let data = try? JSONEncoder().encode(records) {
            UserDefaults.standard.set(data, forKey: Self.recordsKey)
        }
    }

    private func triggerSelectionHaptic() {
        guard hapticsEnabled else { return }
        #if canImport(UIKit)
        UISelectionFeedbackGenerator().selectionChanged()
        #endif
    }

    private func triggerAnswerHaptic(correct: Bool) {
        guard hapticsEnabled else { return }
        #if canImport(UIKit)
        let generator = UINotificationFeedbackGenerator()
        generator.notificationOccurred(correct ? .success : .warning)
        #endif
    }
}
