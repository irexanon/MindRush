import XCTest
@testable import MindRush

final class MindRushTests: XCTestCase {

    func testCatalogContainsAll30MiniGamesAnd25AnimalGrades() {
        XCTAssertEqual(MiniGameType.allCases.count, 30)
        XCTAssertEqual(Set(MiniGameType.allCases.map { $0.originalId }).count, 30)
        XCTAssertEqual(AnimalGradeCatalog.all.count, 25)

        let battleSet = MiniGameType.drawDiverseBattleSet(seed: 42)
        XCTAssertEqual(battleSet.count, 3)
        XCTAssertEqual(Set(battleSet.map { $0.primaryAxis }).count, 3)
    }

    func testScoringEngineAppliesComboSpeedBonusAndClampsPenaltyAtZero() {
        let factor = MiniGameType.operations.factor
        let fastHit = ScoringEngine.calcPlayerPoint(
            factor: factor,
            isCorrect: true,
            currentScore: 0,
            currentCombo: 4,
            reactionTimeMs: 200
        )
        XCTAssertTrue(fastHit.totalPointDelta > factor.basePoint)
        XCTAssertEqual(fastHit.newComboCount, 5)

        let missAtZero = ScoringEngine.calcPlayerPoint(
            factor: factor,
            isCorrect: false,
            currentScore: 0,
            currentCombo: 5,
            reactionTimeMs: 500
        )
        XCTAssertEqual(missAtZero.totalPointDelta, 0)
        XCTAssertEqual(missAtZero.newComboCount, 0)
    }

    func testDeterministicPuzzleGenerators() {
        let seed: Int64 = 2026
        let opsA = PuzzleGenerator.generateOperationsList(seed: seed, count: 8)
        let opsB = PuzzleGenerator.generateOperationsList(seed: seed, count: 8)
        XCTAssertEqual(opsA, opsB)

        let simplicity = PuzzleGenerator.generateSimplicityList(seed: seed, count: 8)
        XCTAssertTrue(simplicity.allSatisfy { $0.answer > 0 && $0.choices.contains($0.answer) })

        let flick = PuzzleGenerator.generateFlickQuestions(seed: seed, count: 10)
        XCTAssertEqual(flick.count, 10)

        let boards = PuzzleGenerator.generateTouchNumberBoards(seed: seed, plusMode: false, count: 5)
        XCTAssertTrue(boards.allSatisfy { $0.tiles.count == 9 && $0.sortedValues == $0.tiles.sorted() })
    }
}
