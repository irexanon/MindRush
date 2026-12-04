import SwiftUI

// MARK: - Interactive iOS Mini-Game Stage & Briefing / Result Views

public struct MindRushSessionContainerView: View {
    @ObservedObject var store: MindRushStore
    let palette: MindRushPalette

    public var body: some View {
        ZStack {
            palette.canvasBg.ignoresSafeArea()

            switch store.sessionPhase {
            case .idle:
                EmptyView()
            case .briefing(let game):
                GameBriefingSheetView(store: store, game: game, palette: palette)
            case .activeRound(let game):
                ActiveMiniGameRoundView(store: store, game: game, palette: palette)
            case .roundResult(let game, let playerScore, let rivalScore, let isNewBest):
                RoundSummaryResultView(
                    store: store,
                    game: game,
                    playerScore: playerScore,
                    rivalScore: rivalScore,
                    isNewBest: isNewBest,
                    palette: palette
                )
            }
        }
    }
}

private struct GameBriefingSheetView: View {
    @ObservedObject var store: MindRushStore
    let game: MiniGameType
    let palette: MindRushPalette

    var body: some View {
        let best = store.records[game.originalId]?.bestScore ?? 0
        let played = store.records[game.originalId]?.timesPlayed ?? 0

        VStack(spacing: 16) {
            HStack {
                Button(action: { store.exitSessionToHub() }) {
                    Image(systemName: "chevron.left")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(palette.inkPrimary)
                        .frame(width: 40, height: 40)
                        .background(palette.surfaceWhite)
                        .clipShape(Circle())
                }
                Spacer()
                Text(game.primaryAxis.label.uppercased())
                    .font(.system(size: 11, weight: .heavy, design: .monospaced))
                    .foregroundColor(palette.coralHero)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .background(palette.coralSoftTint)
                    .clipShape(Capsule())
                Spacer()
                Button(action: { store.toggleFavorite(gameId: game.originalId) }) {
                    let fav = store.records[game.originalId]?.isFavorite == true
                    Image(systemName: fav ? "heart.fill" : "heart")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(fav ? palette.coralHero : palette.inkMuted)
                        .frame(width: 40, height: 40)
                        .background(palette.surfaceWhite)
                        .clipShape(Circle())
                }
            }
            .padding(.horizontal, 16)

            VStack(spacing: 8) {
                Text(game.title)
                    .font(.system(size: 22, weight: .heavy, design: .rounded))
                    .foregroundColor(palette.inkPrimary)
                Text("\(game.primaryAxis.label) · \(game.subtitle)")
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundColor(palette.inkSecondary)
            }

            HStack(spacing: 10) {
                StatPillBox(title: "BEST SCORE", value: "\(best)", accent: palette.coralHero, palette: palette)
                StatPillBox(title: "PLAYED", value: "\(played)×", accent: palette.violetText, palette: palette)
                StatPillBox(title: "ROUND TIME", value: "20s", accent: palette.skyText, palette: palette)
            }
            .padding(.horizontal, 16)

            VStack(alignment: .leading, spacing: 8) {
                Text("HOW TO PLAY")
                    .font(.system(size: 10, weight: .heavy, design: .monospaced))
                    .foregroundColor(palette.coralTextDark)
                Text(game.howToRule)
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundColor(palette.inkPrimary)
                    .fixedSize(horizontal: false, vertical: true)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(16)
            .background(palette.surfaceSoft)
            .cornerRadius(18)
            .padding(.horizontal, 16)

            Spacer()

            HStack(spacing: 10) {
                Button(action: { store.startRound(game, quickMatch: false) }) {
                    HStack(spacing: 6) {
                        Image(systemName: "play.fill")
                        Text("Play Solo")
                            .font(.system(size: 15, weight: .bold, design: .rounded))
                    }
                    .foregroundColor(.white)
                    .frame(maxWidth: .infinity, minHeight: 52)
                    .background(palette.coralHero)
                    .cornerRadius(16)
                }

                Button(action: { store.startRound(game, quickMatch: true) }) {
                    HStack(spacing: 6) {
                        Image(systemName: store.isOnline ? "globe" : "wifi.slash")
                        Text("Live Match")
                            .font(.system(size: 15, weight: .bold, design: .rounded))
                    }
                    .foregroundColor(palette.inverseSurfaceContent)
                    .frame(maxWidth: .infinity, minHeight: 52)
                    .background(palette.inverseSurfaceBg)
                    .cornerRadius(16)
                }
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 16)
        }
        .padding(.top, 12)
    }
}

private struct StatPillBox: View {
    let title: String
    let value: String
    let accent: Color
    let palette: MindRushPalette

    var body: some View {
        VStack(spacing: 4) {
            Text(title)
                .font(.system(size: 9.5, weight: .bold, design: .monospaced))
                .foregroundColor(palette.inkMuted)
            Text(value)
                .font(.system(size: 16, weight: .heavy, design: .monospaced))
                .foregroundColor(accent)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 12)
        .background(palette.surfaceWhite)
        .overlay(
            RoundedRectangle(cornerRadius: 15)
                .stroke(palette.borderSoft, lineWidth: 1)
        )
        .cornerRadius(15)
    }
}

private struct ActiveMiniGameRoundView: View {
    @ObservedObject var store: MindRushStore
    let game: MiniGameType
    let palette: MindRushPalette

    @State private var stepIndex: Int = 0
    @State private var touchNextIndex: Int = 0

    var body: some View {
        VStack(spacing: 14) {
            // Top Battle HUD
            HStack {
                Button(action: { store.exitSessionToHub() }) {
                    Image(systemName: "xmark")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundColor(palette.inkPrimary)
                        .frame(width: 36, height: 36)
                        .background(palette.surfaceSoft)
                        .clipShape(Circle())
                }

                VStack(alignment: .leading, spacing: 2) {
                    Text(store.profile.name)
                        .font(.system(size: 11, weight: .bold))
                        .foregroundColor(palette.inkSecondary)
                    Text("\(store.playerRoundScore)")
                        .font(.system(size: 20, weight: .heavy, design: .monospaced))
                        .foregroundColor(palette.coralHero)
                }

                Spacer()

                VStack(spacing: 2) {
                    Text("\(store.timeRemainingSec)s")
                        .font(.system(size: 18, weight: .heavy, design: .monospaced))
                        .foregroundColor(store.timeRemainingSec <= 5 ? palette.coralHero : palette.inkPrimary)
                    if !store.lastPopupText.isEmpty {
                        Text(store.lastPopupText)
                            .font(.system(size: 10, weight: .heavy, design: .monospaced))
                            .foregroundColor(palette.mintText)
                    }
                }

                Spacer()

                if store.isQuickMatchSeries {
                    VStack(alignment: .trailing, spacing: 2) {
                        Text("Rival")
                            .font(.system(size: 11, weight: .bold))
                            .foregroundColor(palette.inkSecondary)
                        Text("\(store.rivalRoundScore)")
                            .font(.system(size: 20, weight: .heavy, design: .monospaced))
                            .foregroundColor(palette.violetText)
                    }
                }
            }
            .padding(.horizontal, 16)
            .padding(.top, 8)

            // Interactive Cognitive Board Dispatcher
            Group {
                switch game.primaryAxis {
                case .calculation:
                    OperationsMiniGameStage(
                        seed: store.roundSeed,
                        stepIndex: $stepIndex,
                        palette: palette,
                        onAnswer: { correct in store.submitAnswer(game: game, isCorrect: correct) }
                    )
                case .judgment:
                    FlickMasterMiniGameStage(
                        seed: store.roundSeed,
                        stepIndex: $stepIndex,
                        palette: palette,
                        onAnswer: { correct in store.submitAnswer(game: game, isCorrect: correct) }
                    )
                default:
                    TouchTheNumberMiniGameStage(
                        seed: store.roundSeed,
                        boardIndex: $stepIndex,
                        nextStep: $touchNextIndex,
                        plusMode: game == .touchTheNumberPlus,
                        palette: palette,
                        onAnswer: { correct in store.submitAnswer(game: game, isCorrect: correct) }
                    )
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .padding(.horizontal, 16)
        }
    }
}

private struct OperationsMiniGameStage: View {
    let seed: Int64
    @Binding var stepIndex: Int
    let palette: MindRushPalette
    let onAnswer: (Bool) -> Void

    var body: some View {
        let questions = PuzzleGenerator.generateOperationsList(seed: seed, count: 30)
        let q = questions[stepIndex % questions.count]

        VStack(spacing: 22) {
            Spacer()
            Text("TAP THE MISSING OPERATOR")
                .font(.system(size: 11, weight: .bold, design: .monospaced))
                .foregroundColor(palette.inkMuted)

            HStack(spacing: 12) {
                Text("\(q.left)")
                Text("?")
                    .foregroundColor(palette.coralHero)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .background(palette.coralSoftTint)
                    .cornerRadius(12)
                Text("\(q.right) = \(q.result)")
            }
            .font(.system(size: 30, weight: .heavy, design: .rounded))
            .foregroundColor(palette.inkPrimary)

            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                ForEach(q.options, id: \.self) { op in
                    Button(action: {
                        onAnswer(op == q.correctOp)
                        stepIndex += 1
                    }) {
                        Text(op)
                            .font(.system(size: 28, weight: .heavy, design: .rounded))
                            .foregroundColor(palette.inkPrimary)
                            .frame(maxWidth: .infinity, minHeight: 72)
                            .background(palette.surfaceSoft)
                            .overlay(
                                RoundedRectangle(cornerRadius: 18)
                                    .stroke(palette.borderSoft, lineWidth: 1.5)
                            )
                            .cornerRadius(18)
                    }
                }
            }
            Spacer()
        }
    }
}

private struct FlickMasterMiniGameStage: View {
    let seed: Int64
    @Binding var stepIndex: Int
    let palette: MindRushPalette
    let onAnswer: (Bool) -> Void

    var body: some View {
        let list = PuzzleGenerator.generateFlickQuestions(seed: seed, count: 35)
        let q = list[stepIndex % list.count]

        VStack(spacing: 20) {
            Spacer()
            Text(q.isOppositeRed ? "RED (▲) · TAP OPPOSITE WAY" : "BLUE (●) · TAP SAME WAY")
                .font(.system(size: 12, weight: .heavy, design: .monospaced))
                .foregroundColor(q.isOppositeRed ? palette.coralHero : palette.skyPrimary)

            ZStack {
                Circle()
                    .fill(q.isOppositeRed ? palette.coralHero : palette.skyPrimary)
                    .frame(width: 124, height: 124)
                Text(arrowSymbol(for: q.direction))
                    .font(.system(size: 52, weight: .heavy))
                    .foregroundColor(.white)
            }

            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                ForEach(["UP", "DOWN", "LEFT", "RIGHT"], id: \.self) { dir in
                    Button(action: {
                        onAnswer(dir == q.correctDirection)
                        stepIndex += 1
                    }) {
                        Text("\(arrowSymbol(for: dir))  \(dir)")
                            .font(.system(size: 16, weight: .bold, design: .rounded))
                            .foregroundColor(palette.inkPrimary)
                            .frame(maxWidth: .infinity, minHeight: 60)
                            .background(palette.surfaceSoft)
                            .cornerRadius(16)
                    }
                }
            }
            Spacer()
        }
    }

    private func arrowSymbol(for dir: String) -> String {
        switch dir {
        case "UP": return "↑"
        case "DOWN": return "↓"
        case "LEFT": return "←"
        default: return "→"
        }
    }
}

private struct TouchTheNumberMiniGameStage: View {
    let seed: Int64
    @Binding var boardIndex: Int
    @Binding var nextStep: Int
    let plusMode: Bool
    let palette: MindRushPalette
    let onAnswer: (Bool) -> Void

    var body: some View {
        let boards = PuzzleGenerator.generateTouchNumberBoards(seed: seed, plusMode: plusMode, count: 15)
        let board = boards[boardIndex % boards.count]
        let expected = board.sortedValues[min(nextStep, board.sortedValues.count - 1)]

        VStack(spacing: 16) {
            Spacer()
            Text("NEXT IN ORDER: \(expected)")
                .font(.system(size: 13, weight: .heavy, design: .monospaced))
                .foregroundColor(palette.coralHero)

            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 10), count: 3), spacing: 10) {
                ForEach(board.tiles, id: \.self) { value in
                    let alreadyTapped = value < expected
                    Button(action: {
                        guard !alreadyTapped else { return }
                        if value == expected {
                            onAnswer(true)
                            if nextStep + 1 >= board.sortedValues.count {
                                nextStep = 0
                                boardIndex += 1
                            } else {
                                nextStep += 1
                            }
                        } else {
                            onAnswer(false)
                        }
                    }) {
                        Text("\(value)")
                            .font(.system(size: 22, weight: .heavy, design: .rounded))
                            .foregroundColor(alreadyTapped ? palette.inkMuted : palette.inkPrimary)
                            .frame(maxWidth: .infinity, minHeight: 74)
                            .background(alreadyTapped ? palette.surfaceSoft.opacity(0.45) : palette.surfaceSoft)
                            .overlay(
                                RoundedRectangle(cornerRadius: 16)
                                    .stroke(palette.borderSoft, lineWidth: 1)
                            )
                            .cornerRadius(16)
                    }
                }
            }
            Spacer()
        }
    }
}

private struct RoundSummaryResultView: View {
    @ObservedObject var store: MindRushStore
    let game: MiniGameType
    let playerScore: Int
    let rivalScore: Int
    let isNewBest: Bool
    let palette: MindRushPalette

    var body: some View {
        VStack(spacing: 18) {
            Spacer()
            Text(isNewBest ? "NEW PERSONAL BEST!" : "ROUND COMPLETE")
                .font(.system(size: 11, weight: .heavy, design: .monospaced))
                .foregroundColor(palette.coralHero)
                .padding(.horizontal, 12)
                .padding(.vertical, 5)
                .background(palette.coralSoftTint)
                .clipShape(Capsule())

            Text(game.title)
                .font(.system(size: 24, weight: .heavy, design: .rounded))
                .foregroundColor(palette.inkPrimary)

            Text("\(playerScore)")
                .font(.system(size: 44, weight: .black, design: .monospaced))
                .foregroundColor(palette.coralHero)

            if store.isQuickMatchSeries {
                Text(playerScore >= rivalScore ? "Victory vs Rival (\(rivalScore))" : "Defeat vs Rival (\(rivalScore))")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(playerScore >= rivalScore ? palette.mintText : palette.coralTextDark)
            }

            Spacer()

            HStack(spacing: 10) {
                Button(action: { store.exitSessionToHub() }) {
                    Text("Back to Hub")
                        .font(.system(size: 15, weight: .bold, design: .rounded))
                        .foregroundColor(palette.inkPrimary)
                        .frame(maxWidth: .infinity, minHeight: 50)
                        .background(palette.surfaceSoft)
                        .cornerRadius(16)
                }

                Button(action: { store.startRound(game, quickMatch: store.isQuickMatchSeries) }) {
                    Text("Play Again")
                        .font(.system(size: 15, weight: .bold, design: .rounded))
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity, minHeight: 50)
                        .background(palette.coralHero)
                        .cornerRadius(16)
                }
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 20)
        }
    }
}
