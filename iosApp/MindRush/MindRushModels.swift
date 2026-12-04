import Foundation

// MARK: - Cognitive Axes & App Theme Mode

public enum CognitiveAxis: String, CaseIterable, Codable, Identifiable, Sendable {
    case speed = "SPEED"
    case judgment = "JUDGMENT"
    case calculation = "CALCULATION"
    case accuracy = "ACCURACY"
    case observation = "OBSERVATION"
    case memory = "MEMORY"

    public var id: String { rawValue }

    public var label: String {
        switch thisAxis {
        case .speed: return "Speed"
        case .judgment: return "Judgment"
        case .calculation: return "Calculation"
        case .accuracy: return "Accuracy"
        case .observation: return "Observation"
        case .memory: return "Memory"
        }
    }

    private var thisAxis: CognitiveAxis { self }
}

public enum AppThemeMode: String, CaseIterable, Codable, Identifiable, Sendable {
    case system = "system"
    case light = "light"
    case dark = "dark"

    public var id: String { rawValue }

    public var label: String {
        switch self {
        case .system: return "System"
        case .light: return "Light"
        case .dark: return "Dark"
        }
    }
}

// MARK: - Training Factor & Scoring Engine

public struct TrainingFactor: Equatable, Codable, Sendable {
    public let basePoint: Int
    public let comboBonus: Int
    public let speedBonusMax: Int
    public let speedBonusThresholdDecisec: Int
    public let wrongPenaltyRatio: Double
    public let maxCombo: Int

    public init(
        basePoint: Int,
        comboBonus: Int,
        speedBonusMax: Int,
        speedBonusThresholdDecisec: Int,
        wrongPenaltyRatio: Double,
        maxCombo: Int
    ) {
        self.basePoint = basePoint
        self.comboBonus = comboBonus
        self.speedBonusMax = speedBonusMax
        self.speedBonusThresholdDecisec = speedBonusThresholdDecisec
        self.wrongPenaltyRatio = wrongPenaltyRatio
        self.maxCombo = maxCombo
    }
}

public struct PointCalculationResult: Equatable, Sendable {
    public let totalPointDelta: Int
    public let newComboCount: Int
    public let speedBonusEarned: Int
    public let popupText: String

    public init(
        totalPointDelta: Int,
        newComboCount: Int,
        speedBonusEarned: Int,
        popupText: String
    ) {
        self.totalPointDelta = totalPointDelta
        self.newComboCount = newComboCount
        self.speedBonusEarned = speedBonusEarned
        self.popupText = popupText
    }
}

public enum ScoringEngine {
    public static let trainingTimeLimitSec: Int = 20
    public static let howToTimeLimitSec: Int = 5

    public static func calcPlayerPoint(
        factor: TrainingFactor,
        isCorrect: Bool,
        currentScore: Int,
        currentCombo: Int,
        reactionTimeMs: Int64
    ) -> PointCalculationResult {
        if !isCorrect {
            let rawPenalty = Int((Double(factor.basePoint) * factor.wrongPenaltyRatio).rounded())
            let clampedDelta = -min(currentScore, max(0, rawPenalty))
            return PointCalculationResult(
                totalPointDelta: clampedDelta,
                newComboCount: 0,
                speedBonusEarned: 0,
                popupText: clampedDelta < 0 ? "\(clampedDelta)" : "MISS"
            )
        }

        let nextCombo = currentCombo + 1
        let cappedCombo = min(nextCombo, factor.maxCombo)
        let comboPoints = (cappedCombo - 1) * factor.comboBonus

        let thresholdMs = Int64(factor.speedBonusThresholdDecisec) * 150
        let speedBonus: Int
        if reactionTimeMs <= thresholdMs {
            speedBonus = factor.speedBonusMax
        } else if reactionTimeMs <= thresholdMs * 2 {
            speedBonus = max(1, factor.speedBonusMax / 2)
        } else {
            speedBonus = 0
        }

        let delta = factor.basePoint + comboPoints + speedBonus
        let popup = speedBonus > 0 ? "+\(delta) FAST!" : "+\(delta)"
        return PointCalculationResult(
            totalPointDelta: delta,
            newComboCount: nextCombo,
            speedBonusEarned: speedBonus,
            popupText: popup
        )
    }
}

// MARK: - All 30 Mini-Games Catalog (Exact Parity with Android)

public enum MiniGameType: Int, CaseIterable, Codable, Identifiable, Sendable {
    case operations = 0
    case flickMaster = 1
    case simplicity = 2
    case reverseRps = 3
    case touchTheNumber = 4
    case followTheLeader = 5
    case additionAddiction = 6
    case matching = 7
    case colorOfDeception = 8
    case concentration = 9
    case highOrLow = 10
    case birdWatching = 11
    case additionLink = 12
    case reflection = 13
    case memoryMatrix = 14
    case tapTheColor = 15
    case rainfall = 16
    case pathToSafety = 17
    case touchTheNumberPlus = 18
    case rapidSorting = 19
    case quickEye = 20
    case weathercast = 21
    case spinningBlock = 22
    case driveTheGear = 23
    case cardCalculation = 24
    case make10 = 25
    case breakTheBlock = 26
    case hexaChain = 27
    case colorSwitch = 28
    case missingPieces = 29

    public var id: Int { rawValue }
    public var originalId: Int { rawValue }

    public var title: String {
        switch self {
        case .operations: return "Operations"
        case .flickMaster: return "Flick Master"
        case .simplicity: return "Simplicity"
        case .reverseRps: return "Reverse RPS"
        case .touchTheNumber: return "Touch the Number"
        case .followTheLeader: return "Follow the Leader"
        case .additionAddiction: return "Addition Addiction"
        case .matching: return "Matching"
        case .colorOfDeception: return "Color of Deception"
        case .concentration: return "Concentration"
        case .highOrLow: return "High or Low"
        case .birdWatching: return "Bird Watching"
        case .additionLink: return "Addition Link"
        case .reflection: return "Reflection"
        case .memoryMatrix: return "Memory Matrix"
        case .tapTheColor: return "Tap the Color"
        case .rainfall: return "Rainfall"
        case .pathToSafety: return "Path to Safety"
        case .touchTheNumberPlus: return "Touch Number+"
        case .rapidSorting: return "Rapid Sorting"
        case .quickEye: return "Quick Eye"
        case .weathercast: return "Weathercast"
        case .spinningBlock: return "Spinning Block"
        case .driveTheGear: return "Drive the Gear"
        case .cardCalculation: return "Card Calculation"
        case .make10: return "Make 10"
        case .breakTheBlock: return "Break the Block"
        case .hexaChain: return "Hexa-Chain"
        case .colorSwitch: return "Color Switch"
        case .missingPieces: return "Missing Pieces"
        }
    }

    public var subtitle: String {
        switch self {
        case .operations: return "Quick Math"
        case .flickMaster: return "Arrow Reflex"
        case .simplicity: return "Number Pad"
        case .reverseRps: return "Rock Paper Flip"
        case .touchTheNumber: return "Ascending Order"
        case .followTheLeader: return "Sequence Recall"
        case .additionAddiction: return "Target Sum"
        case .matching: return "Pair Finder"
        case .colorOfDeception: return "Stroop Test"
        case .concentration: return "Card Flip"
        case .highOrLow: return "Compare Fast"
        case .birdWatching: return "Flock Counter"
        case .additionLink: return "Chain Sum"
        case .reflection: return "Laser Bounce"
        case .memoryMatrix: return "Grid Recall"
        case .tapTheColor: return "Chroma Order"
        case .rainfall: return "Lane Dodge"
        case .pathToSafety: return "Hazard Route"
        case .touchTheNumberPlus: return "Signed Order"
        case .rapidSorting: return "Two-Way Swipe"
        case .quickEye: return "Symbol Hunt"
        case .weathercast: return "Forecast Memory"
        case .spinningBlock: return "Mental Rotation"
        case .driveTheGear: return "Torque Logic"
        case .cardCalculation: return "Deck Total"
        case .make10: return "Ten Builder"
        case .breakTheBlock: return "Tap Countdown"
        case .hexaChain: return "Pattern Link"
        case .colorSwitch: return "Timing Lock"
        case .missingPieces: return "Shape Cutout"
        }
    }

    public var primaryAxis: CognitiveAxis {
        switch self {
        case .operations, .simplicity, .additionAddiction, .additionLink, .cardCalculation, .make10:
            return .calculation
        case .flickMaster, .reverseRps, .colorOfDeception, .rapidSorting, .driveTheGear:
            return .judgment
        case .touchTheNumber, .highOrLow, .rainfall, .touchTheNumberPlus, .breakTheBlock:
            return .speed
        case .followTheLeader, .concentration, .memoryMatrix, .weathercast:
            return .memory
        case .matching, .birdWatching, .quickEye, .spinningBlock, .missingPieces:
            return .observation
        case .reflection, .tapTheColor, .pathToSafety, .hexaChain, .colorSwitch:
            return .accuracy
        }
    }

    public var secondaryAxis: CognitiveAxis {
        switch primaryAxis {
        case .calculation: return .speed
        case .judgment: return .speed
        case .speed: return .accuracy
        case .memory: return .observation
        case .observation: return .accuracy
        case .accuracy: return .judgment
        }
    }

    public var howToRule: String {
        switch self {
        case .operations: return "Tap the right math sign (+, −, ×, ÷) to complete the equation!"
        case .flickMaster: return "BLUE (●) = Tap the SAME direction. RED (▲) = Tap the OPPOSITE direction!"
        case .simplicity: return "Solve the arithmetic expression and tap the right answer!"
        case .reverseRps: return "BLUE = WIN! RED = LOSE! GOLD = TIE against the center hand!"
        case .touchTheNumber: return "Tap the numbers in ascending order from lowest to highest!"
        case .followTheLeader: return "Watch the lit tiles in order, then repeat the exact sequence!"
        case .additionAddiction: return "Select 2 or 3 numbers that add up to the target sum!"
        case .matching: return "Find and tap the symbol that appears more than once!"
        case .colorOfDeception: return "Tap the INK COLOR of the word, ignoring what the word says!"
        case .concentration: return "Memorize the pairs and match identical symbols!"
        case .highOrLow: return "Is the new card HIGHER or LOWER than the previous card?"
        case .birdWatching: return "Count the target birds in the flock and tap the exact total!"
        default: return "React fast and solve each cognitive challenge before the 20s clock runs out!"
        }
    }

    public var isDefaultUnlocked: Bool {
        rawValue < 18
    }

    public var factor: TrainingFactor {
        TrainingFactor(
            basePoint: 20,
            comboBonus: 10,
            speedBonusMax: 10,
            speedBonusThresholdDecisec: 4,
            wrongPenaltyRatio: 0.25,
            maxCombo: 5
        )
    }

    public static func drawDiverseBattleSet(seed: Int64) -> [MiniGameType] {
        var rng = SeededGenerator(seed: seed)
        var selected: [MiniGameType] = []
        var usedAxes: Set<CognitiveAxis> = []

        let shuffled = MiniGameType.allCases.shuffled(using: &rng)
        for game in shuffled {
            if !usedAxes.contains(game.primaryAxis) {
                selected.append(game)
                usedAxes.insert(game.primaryAxis)
                if selected.count == 3 { break }
            }
        }
        return selected
    }
}

// MARK: - 25 Animal Grades Catalog (Exact Parity with Android)

public struct AnimalGradeInfo: Identifiable, Equatable, Codable {
    public let gradeIndex: Int
    public let animalName: String
    public let tierTitle: String
    public let requiredExp: Int
    public let examTargetTotalScore: Int
    public let symbolEmoji: String

    public var id: Int { gradeIndex }
}

public enum AnimalGradeCatalog {
    public static let all: [AnimalGradeInfo] = [
        AnimalGradeInfo(gradeIndex: 0, animalName: "Chick", tierTitle: "Starter Tier", requiredExp: 0, examTargetTotalScore: 360, symbolEmoji: "🐣"),
        AnimalGradeInfo(gradeIndex: 1, animalName: "Rabbit", tierTitle: "Starter Tier", requiredExp: 180, examTargetTotalScore: 410, symbolEmoji: "🐰"),
        AnimalGradeInfo(gradeIndex: 2, animalName: "Squirrel", tierTitle: "Starter Tier", requiredExp: 400, examTargetTotalScore: 460, symbolEmoji: "🐿️"),
        AnimalGradeInfo(gradeIndex: 3, animalName: "Hedgehog", tierTitle: "Starter Tier", requiredExp: 680, examTargetTotalScore: 510, symbolEmoji: "🦔"),
        AnimalGradeInfo(gradeIndex: 4, animalName: "Cat", tierTitle: "Starter Tier", requiredExp: 1000, examTargetTotalScore: 560, symbolEmoji: "🐱"),
        AnimalGradeInfo(gradeIndex: 5, animalName: "Shiba", tierTitle: "Starter Tier", requiredExp: 1380, examTargetTotalScore: 610, symbolEmoji: "🐕"),
        AnimalGradeInfo(gradeIndex: 6, animalName: "Fox", tierTitle: "Agile Tier", requiredExp: 1820, examTargetTotalScore: 660, symbolEmoji: "🦊"),
        AnimalGradeInfo(gradeIndex: 7, animalName: "Raccoon", tierTitle: "Agile Tier", requiredExp: 2320, examTargetTotalScore: 710, symbolEmoji: "🦝"),
        AnimalGradeInfo(gradeIndex: 8, animalName: "Otter", tierTitle: "Agile Tier", requiredExp: 2900, examTargetTotalScore: 760, symbolEmoji: "🦦"),
        AnimalGradeInfo(gradeIndex: 9, animalName: "Owl", tierTitle: "Sky Tier", requiredExp: 3560, examTargetTotalScore: 810, symbolEmoji: "🦉"),
        AnimalGradeInfo(gradeIndex: 10, animalName: "Falcon", tierTitle: "Sky Tier", requiredExp: 4300, examTargetTotalScore: 860, symbolEmoji: "🦅"),
        AnimalGradeInfo(gradeIndex: 11, animalName: "Dolphin", tierTitle: "Sky Tier", requiredExp: 5120, examTargetTotalScore: 910, symbolEmoji: "🐬"),
        AnimalGradeInfo(gradeIndex: 12, animalName: "Cheetah", tierTitle: "Sky Tier", requiredExp: 6020, examTargetTotalScore: 960, symbolEmoji: "🐆"),
        AnimalGradeInfo(gradeIndex: 13, animalName: "Eagle", tierTitle: "Sky Tier", requiredExp: 7020, examTargetTotalScore: 1010, symbolEmoji: "🦅"),
        AnimalGradeInfo(gradeIndex: 14, animalName: "Wolf", tierTitle: "Titan Tier", requiredExp: 8120, examTargetTotalScore: 1060, symbolEmoji: "🐺"),
        AnimalGradeInfo(gradeIndex: 15, animalName: "Panther", tierTitle: "Titan Tier", requiredExp: 9320, examTargetTotalScore: 1110, symbolEmoji: "🐈‍⬛"),
        AnimalGradeInfo(gradeIndex: 16, animalName: "Tiger", tierTitle: "Titan Tier", requiredExp: 10620, examTargetTotalScore: 1160, symbolEmoji: "🐯"),
        AnimalGradeInfo(gradeIndex: 17, animalName: "Grizzly", tierTitle: "Titan Tier", requiredExp: 12020, examTargetTotalScore: 1210, symbolEmoji: "🐻"),
        AnimalGradeInfo(gradeIndex: 18, animalName: "Orca", tierTitle: "Titan Tier", requiredExp: 13520, examTargetTotalScore: 1260, symbolEmoji: "🐋"),
        AnimalGradeInfo(gradeIndex: 19, animalName: "Lion", tierTitle: "Titan Tier", requiredExp: 15120, examTargetTotalScore: 1310, symbolEmoji: "🦁"),
        AnimalGradeInfo(gradeIndex: 20, animalName: "Elephant", tierTitle: "Apex Tier", requiredExp: 16850, examTargetTotalScore: 1360, symbolEmoji: "🐘"),
        AnimalGradeInfo(gradeIndex: 21, animalName: "Griffin", tierTitle: "Apex Tier", requiredExp: 18700, examTargetTotalScore: 1410, symbolEmoji: "🦅"),
        AnimalGradeInfo(gradeIndex: 22, animalName: "Phoenix", tierTitle: "Apex Tier", requiredExp: 20700, examTargetTotalScore: 1460, symbolEmoji: "🔥"),
        AnimalGradeInfo(gradeIndex: 23, animalName: "Leviathan", tierTitle: "Apex Tier", requiredExp: 22900, examTargetTotalScore: 1510, symbolEmoji: "🐉"),
        AnimalGradeInfo(gradeIndex: 24, animalName: "Dragon", tierTitle: "Mythic Apex", requiredExp: 25300, examTargetTotalScore: 1600, symbolEmoji: "🐲")
    ]

    public static func fromIndex(_ index: Int) -> AnimalGradeInfo {
        let clamped = max(0, min(all.count - 1, index))
        return all[clamped]
    }
}

// MARK: - Deterministic Seeded RNG & Puzzle Generators

public struct SeededGenerator: RandomNumberGenerator {
    private var state: UInt64

    public init(seed: Int64) {
        let u = UInt64(bitPattern: seed)
        self.state = u == 0 ? 0x9E3779B97F4A7C15 : u
    }

    public mutating func next() -> UInt64 {
        state &+= 0x9E3779B97F4A7C15
        var z = state
        z = (z ^ (z >> 30)) &* 0xBF58476D1CE4E5B9
        z = (z ^ (z >> 27)) &* 0x94D049BB133111EB
        return z ^ (z >> 31)
    }

    public mutating func nextInt(in range: ClosedRange<Int>) -> Int {
        let span = UInt64(range.upperBound - range.lowerBound + 1)
        return range.lowerBound + Int(next() % span)
    }
}

public struct OperationQuestion: Equatable {
    public let left: Int
    public let right: Int
    public let result: Int
    public let correctOp: String
    public let options: [String]
}

public struct SimplicityQuestion: Equatable {
    public let prompt: String
    public let answer: Int
    public let choices: [Int]
}

public struct FlickQuestion: Equatable {
    public let direction: String // UP, DOWN, LEFT, RIGHT
    public let isOppositeRed: Bool
    public let correctDirection: String
}

public struct TouchNumberBoard: Equatable {
    public let tiles: [Int]
    public let sortedValues: [Int]
}

public enum PuzzleGenerator {
    public static func generateOperationsList(seed: Int64, count: Int) -> [OperationQuestion] {
        var rng = SeededGenerator(seed: seed)
        let ops = ["+", "−", "×", "÷"]
        var list: [OperationQuestion] = []

        for _ in 0..<count {
            let opIdx = rng.nextInt(in: 0...3)
            let op = ops[opIdx]
            let a: Int
            let b: Int
            let res: Int

            switch opIdx {
            case 0:
                a = rng.nextInt(in: 2...18)
                b = rng.nextInt(in: 2...18)
                res = a + b
            case 1:
                b = rng.nextInt(in: 2...14)
                res = rng.nextInt(in: 2...16)
                a = b + res
            case 2:
                a = rng.nextInt(in: 2...9)
                b = rng.nextInt(in: 2...9)
                res = a * b
            default:
                b = rng.nextInt(in: 2...9)
                res = rng.nextInt(in: 2...9)
                a = b * res
            }

            list.append(OperationQuestion(left: a, right: b, result: res, correctOp: op, options: ops))
        }
        return list
    }

    public static func generateSimplicityList(seed: Int64, count: Int) -> [SimplicityQuestion] {
        var rng = SeededGenerator(seed: seed)
        var list: [SimplicityQuestion] = []
        for _ in 0..<count {
            let a = rng.nextInt(in: 4...24)
            let b = rng.nextInt(in: 3...19)
            let add = rng.nextInt(in: 0...1) == 0
            let ans = add ? (a + b) : max(1, a - min(a - 1, b))
            let prompt = add ? "\(a) + \(b)" : "\(a) − \(min(a - 1, b))"

            var choiceSet: Set<Int> = [ans]
            while choiceSet.count < 4 {
                let offset = rng.nextInt(in: -5...6)
                let candidate = max(1, ans + (offset == 0 ? 2 : offset))
                choiceSet.insert(candidate)
            }
            list.append(SimplicityQuestion(prompt: prompt, answer: ans, choices: Array(choiceSet).sorted()))
        }
        return list
    }

    public static func generateFlickQuestions(seed: Int64, count: Int) -> [FlickQuestion] {
        var rng = SeededGenerator(seed: seed)
        let dirs = ["UP", "DOWN", "LEFT", "RIGHT"]
        let opposites = ["UP": "DOWN", "DOWN": "UP", "LEFT": "RIGHT", "RIGHT": "LEFT"]
        var list: [FlickQuestion] = []
        for _ in 0..<count {
            let dir = dirs[rng.nextInt(in: 0...3)]
            let isRed = rng.nextInt(in: 0...1) == 1
            let correct = isRed ? (opposites[dir] ?? dir) : dir
            list.append(FlickQuestion(direction: dir, isOppositeRed: isRed, correctDirection: correct))
        }
        return list
    }

    public static func generateTouchNumberBoards(seed: Int64, plusMode: Bool, count: Int) -> [TouchNumberBoard] {
        var rng = SeededGenerator(seed: seed)
        var list: [TouchNumberBoard] = []
        for _ in 0..<count {
            var pool: Set<Int> = []
            while pool.count < 9 {
                let candidate = plusMode ? rng.nextInt(in: -19...29) : rng.nextInt(in: 1...39)
                pool.insert(candidate)
            }
            let tiles = Array(pool).shuffled(using: &rng)
            list.append(TouchNumberBoard(tiles: tiles, sortedValues: tiles.sorted()))
        }
        return list
    }
}
