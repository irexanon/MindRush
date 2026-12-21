package me.mindrush.model

import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Six cognitive axes (`UserData.scores`).
 */
enum class CognitiveAxis(val label: String, val shortLabel: String, val symbol: String) {
    SPEED("Speed", "SPD", "▲"),
    JUDGMENT("Judgment", "JDG", "⬡"),
    CALCULATION("Calculation", "CALC", "★"),
    ACCURACY("Accuracy", "ACC", "■"),
    OBSERVATION("Observation", "OBS", "●"),
    MEMORY("Memory", "MEM", "◆")
}

/**
 * Exact `TrainingData` scoring factor parameters.
 */
data class TrainingFactor(
    val limitSeconds: Int = 20,
    val basePoint: Int = 10,
    val comboCeiling: Int = 10,
    val comboBonusMax: Int = 4,
    val speedIntervalSec: Float = 0.25f,
    val speedBonusMax: Int = 4
)

/**
 * Complete catalog of all 30 playable MindRush mini-games (`ID 0`..`28`, `ID 30`).
 */
enum class MiniGameType(
    val originalId: Int,
    val title: String,
    val subtitle: String,
    val primaryAxis: CognitiveAxis,
    val secondaryAxis: CognitiveAxis,
    val howToRule: String,
    val tipText: String,
    val goalText: String,
    val benefit1: String,
    val benefit2: String,
    val pastelVariant: Int, // 0=Peach, 1=Lavender, 2=Lime, 3=Lemon
    val factor: TrainingFactor,
    val botStepRangeSec: IntRange = 1..2
) {
    OPERATIONS(
        originalId = 0,
        title = "Operations",
        subtitle = "Quick Math",
        primaryAxis = CognitiveAxis.CALCULATION,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "Tap the right math sign (+, −, ×, ÷) or number to finish the equation!",
        tipText = "Answer quickly to earn a Fast Bonus on every question.",
        goalText = "Solve math problems fast without missing",
        benefit1 = "Fast Math",
        benefit2 = "Quick Thinking",
        pastelVariant = 0,
        factor = TrainingFactor(20, 10, 10, 4, 0.25f, 4),
        botStepRangeSec = 1..2
    ),
    FLICK_MASTER(
        originalId = 1,
        title = "Flick Master",
        subtitle = "Arrow Reflex",
        primaryAxis = CognitiveAxis.JUDGMENT,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "BLUE (●) = Swipe or tap the SAME way.\nRED (▲) = Swipe or tap the OPPOSITE way!",
        tipText = "Check the color and corner shape (● or ▲) before you swipe.",
        goalText = "React fast even when the rule flips",
        benefit1 = "Self Control",
        benefit2 = "Fast Reflexes",
        pastelVariant = 2,
        factor = TrainingFactor(20, 10, 12, 4, 0.20f, 4),
        botStepRangeSec = 1..2
    ),
    SIMPLICITY(
        originalId = 2,
        title = "Simplicity",
        subtitle = "Number Pad",
        primaryAxis = CognitiveAxis.CALCULATION,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "Solve the math problem and type the answer on the keypad!",
        tipText = "Your answer submits automatically once you enter all digits.",
        goalText = "Type quick answers to everyday math",
        benefit1 = "Mental Math",
        benefit2 = "Tap Speed",
        pastelVariant = 0,
        factor = TrainingFactor(20, 11, 10, 4, 0.28f, 4),
        botStepRangeSec = 1..2
    ),
    REVERSE_RPS(
        originalId = 3,
        title = "Reverse RPS",
        subtitle = "Rock Paper Flip",
        primaryAxis = CognitiveAxis.JUDGMENT,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "BLUE (●) = WIN!  RED (▲) = LOSE!  GOLD (◆) = TIE!",
        tipText = "Read the goal badge first, then pick your hand.",
        goalText = "Switch rules fast under a ticking clock",
        benefit1 = "Quick Switching",
        benefit2 = "Fast Decisions",
        pastelVariant = 2,
        factor = TrainingFactor(20, 10, 12, 4, 0.22f, 4),
        botStepRangeSec = 1..2
    ),
    TOUCH_THE_NUMBER(
        originalId = 4,
        title = "Touch The Number",
        subtitle = "1 to 9 Tap",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "Tap the numbers in order from smallest to biggest (1 → 2 → 3...)!",
        tipText = "Look ahead for the next number while tapping the current one.",
        goalText = "Spot and tap numbers in order as fast as you can",
        benefit1 = "Fast Scanning",
        benefit2 = "Sharp Eyes",
        pastelVariant = 3,
        factor = TrainingFactor(20, 7, 15, 3, 0.18f, 3),
        botStepRangeSec = 1..1
    ),
    FOLLOW_THE_LEADER(
        originalId = 5,
        title = "Follow The Leader",
        subtitle = "Light Pattern",
        primaryAxis = CognitiveAxis.MEMORY,
        secondaryAxis = CognitiveAxis.OBSERVATION,
        howToRule = "Watch the tiles light up, then tap them in the EXACT same order!",
        tipText = "Each board adds more tiles for bigger points.",
        goalText = "Remember longer light patterns without a mistake",
        benefit1 = "Short Memory",
        benefit2 = "Pattern Recall",
        pastelVariant = 1,
        factor = TrainingFactor(20, 24, 6, 8, 0.35f, 6),
        botStepRangeSec = 3..4
    ),
    ADDITION_ADDICTION(
        originalId = 6,
        title = "Addition Addiction",
        subtitle = "Target Sum",
        primaryAxis = CognitiveAxis.CALCULATION,
        secondaryAxis = CognitiveAxis.OBSERVATION,
        howToRule = "Tap 2 or 3 number tiles that add up to the target number!",
        tipText = "Tap a chosen tile again to unselect it.",
        goalText = "Find number groups that hit the target sum",
        benefit1 = "Quick Adding",
        benefit2 = "Number Sense",
        pastelVariant = 0,
        factor = TrainingFactor(20, 15, 8, 5, 0.30f, 5),
        botStepRangeSec = 2..3
    ),
    MATCHING(
        originalId = 7,
        title = "Matching",
        subtitle = "Find the Pair",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.ACCURACY,
        howToRule = "Every symbol is different except ONE matching pair. Tap both!",
        tipText = "Scan row by row to spot the two identical shapes quickly.",
        goalText = "Find the matching twin pair right away",
        benefit1 = "Pattern Spotting",
        benefit2 = "Attention to Detail",
        pastelVariant = 3,
        factor = TrainingFactor(20, 14, 10, 5, 0.28f, 5),
        botStepRangeSec = 2..3
    ),
    COLOR_OF_DECEPTION(
        originalId = 8,
        title = "Color of Deception",
        subtitle = "Color Trick",
        primaryAxis = CognitiveAxis.JUDGMENT,
        secondaryAxis = CognitiveAxis.ACCURACY,
        howToRule = "Does the WORD match its TEXT COLOR? Tap YES or NO!",
        tipText = "Turn on Colorblind Mode in Settings to see shape tags too.",
        goalText = "Ignore the trick and check if word and color match",
        benefit1 = "Sharp Focus",
        benefit2 = "Self Control",
        pastelVariant = 2,
        factor = TrainingFactor(20, 10, 12, 4, 0.22f, 4),
        botStepRangeSec = 1..2
    ),
    CONCENTRATION(
        originalId = 9,
        title = "Concentration",
        subtitle = "Card Pairs",
        primaryAxis = CognitiveAxis.MEMORY,
        secondaryAxis = CognitiveAxis.ACCURACY,
        howToRule = "Remember the cards during the quick peek, then flip matching pairs!",
        tipText = "Lock in two pairs right away to build a fast streak.",
        goalText = "Match all card pairs with as few misses as possible",
        benefit1 = "Visual Memory",
        benefit2 = "Focus",
        pastelVariant = 1,
        factor = TrainingFactor(20, 15, 8, 5, 0.30f, 5),
        botStepRangeSec = 2..3
    ),
    HIGH_OR_LOW(
        originalId = 10,
        title = "High or Low",
        subtitle = "Card Compare",
        primaryAxis = CognitiveAxis.MEMORY,
        secondaryAxis = CognitiveAxis.CALCULATION,
        howToRule = "Is the NEW card HIGHER or LOWER than the hidden previous card?",
        tipText = "Just remember the number you see now before tapping.",
        goalText = "Compare each new card to the last one from memory",
        benefit1 = "Short Memory",
        benefit2 = "Fast Compare",
        pastelVariant = 1,
        factor = TrainingFactor(20, 10, 12, 4, 0.22f, 4),
        botStepRangeSec = 1..2
    ),
    BIRD_WATCHING(
        originalId = 11,
        title = "Bird Watching",
        subtitle = "Count the Birds",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "Count how many birds match the target color, then tap that number!",
        tipText = "Count in small groups of 2 or 3 instead of one by one.",
        goalText = "Count the right birds in under a second",
        benefit1 = "Fast Counting",
        benefit2 = "Focused Eyes",
        pastelVariant = 3,
        factor = TrainingFactor(20, 13, 10, 4, 0.28f, 4),
        botStepRangeSec = 2..3
    ),
    ADDITION_LINK(
        originalId = 12,
        title = "Addition Link",
        subtitle = "Number Path",
        primaryAxis = CognitiveAxis.CALCULATION,
        secondaryAxis = CognitiveAxis.ACCURACY,
        howToRule = "Tap connected neighbor tiles so their numbers add up to the target!",
        tipText = "Only up, down, left, or right neighbors connect. Tap the last tile to undo.",
        goalText = "Connect touching numbers to hit the exact sum",
        benefit1 = "Path Math",
        benefit2 = "Smart Planning",
        pastelVariant = 0,
        factor = TrainingFactor(20, 16, 8, 5, 0.32f, 5),
        botStepRangeSec = 2..3
    ),
    REFLECTION(
        originalId = 13,
        title = "Reflection",
        subtitle = "Laser Bounce",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.JUDGMENT,
        howToRule = "Follow the laser bouncing off the / and \\ mirrors, then tap where it exits!",
        tipText = "Trace each bounce one mirror at a time to the outer edge.",
        goalText = "Find the exact exit spot for every laser",
        benefit1 = "Spatial Thinking",
        benefit2 = "Mental Tracing",
        pastelVariant = 3,
        factor = TrainingFactor(20, 18, 8, 6, 0.35f, 5),
        botStepRangeSec = 2..4
    ),
    UNFOLLOW_THE_LEADER(
        originalId = 14,
        title = "Unfollow Leader",
        subtitle = "Backwards Pattern",
        primaryAxis = CognitiveAxis.MEMORY,
        secondaryAxis = CognitiveAxis.JUDGMENT,
        howToRule = "Watch the tiles light up, then tap them BACKWARDS (last to first)!",
        tipText = "Keep your eyes on the last tile first and work backwards.",
        goalText = "Tap patterns in reverse order without slipping",
        benefit1 = "Reverse Memory",
        benefit2 = "Mental Control",
        pastelVariant = 1,
        factor = TrainingFactor(20, 26, 6, 8, 0.35f, 6),
        botStepRangeSec = 3..4
    ),
    TAP_THE_COLOR(
        originalId = 15,
        title = "Tap the Color",
        subtitle = "Color Order",
        primaryAxis = CognitiveAxis.ACCURACY,
        secondaryAxis = CognitiveAxis.JUDGMENT,
        howToRule = "Tap the colored tiles in the EXACT order shown at the top!",
        tipText = "Match both color and shape to keep your streak alive.",
        goalText = "Follow each color order cleanly and fast",
        benefit1 = "Clean Accuracy",
        benefit2 = "Color Focus",
        pastelVariant = 2,
        factor = TrainingFactor(20, 8, 14, 3, 0.20f, 3),
        botStepRangeSec = 1..2
    ),
    RAINFALL(
        originalId = 16,
        title = "Rainfall",
        subtitle = "Catch the Drops",
        primaryAxis = CognitiveAxis.SPEED,
        secondaryAxis = CognitiveAxis.ACCURACY,
        howToRule = "Tap the lane of the LOWEST falling drop from bottom to top!",
        tipText = "Keep your thumbs ready over the 4 lanes to tap super fast.",
        goalText = "Clear falling drops quickly without tapping the wrong lane",
        benefit1 = "Tap Speed",
        benefit2 = "Hand-Eye Rhythm",
        pastelVariant = 3,
        factor = TrainingFactor(20, 6, 18, 3, 0.14f, 3),
        botStepRangeSec = 1..1
    ),
    PATH_TO_SAFETY(
        originalId = 17,
        title = "Path to Safety",
        subtitle = "Bomb Maze",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.ACCURACY,
        howToRule = "Tap safe neighbor squares from START to the ★ star while avoiding bombs!",
        tipText = "Move up, down, left, or right — one step at a time.",
        goalText = "Reach the star quickly without hitting a bomb",
        benefit1 = "Quick Routing",
        benefit2 = "Careful Tapping",
        pastelVariant = 3,
        factor = TrainingFactor(20, 18, 8, 6, 0.32f, 5),
        botStepRangeSec = 2..4
    ),
    TOUCH_THE_NUMBER_PLUS(
        originalId = 18,
        title = "Touch Number+",
        subtitle = "Math Order",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.CALCULATION,
        howToRule = "Solve the mini sums & minus numbers, then tap from SMALLEST to BIGGEST!",
        tipText = "Always look for minus (−) numbers first — they are the smallest!",
        goalText = "Sort numbers and mini sums from low to high",
        benefit1 = "Quick Sorting",
        benefit2 = "Fast Math",
        pastelVariant = 0,
        factor = TrainingFactor(20, 9, 14, 4, 0.24f, 4),
        botStepRangeSec = 1..2
    ),
    RAPID_SORTING(
        originalId = 19,
        title = "Rapid Sorting",
        subtitle = "Left or Right",
        primaryAxis = CognitiveAxis.SPEED,
        secondaryAxis = CognitiveAxis.JUDGMENT,
        howToRule = "Swipe or tap LEFT or RIGHT to match the center card to its side!",
        tipText = "Peek at the next card behind it so you can react faster.",
        goalText = "Sort each card to the right side in a split second",
        benefit1 = "Fast Sorting",
        benefit2 = "Quick Reflexes",
        pastelVariant = 2,
        factor = TrainingFactor(20, 8, 15, 4, 0.18f, 4),
        botStepRangeSec = 1..1
    ),
    QUICK_EYE(
        originalId = 20,
        title = "Quick Eye",
        subtitle = "Fast Flash",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "Watch the symbol zip across the window, then tap what you saw!",
        tipText = "Keep your eyes on the middle — tap Replay Flash if you missed it.",
        goalText = "Catch fast-moving symbols on the first try",
        benefit1 = "Sharp Eyes",
        benefit2 = "Fast Spotting",
        pastelVariant = 3,
        factor = TrainingFactor(20, 15, 10, 5, 0.28f, 5),
        botStepRangeSec = 2..3
    ),
    WEATHERCAST(
        originalId = 21,
        title = "Weathercast",
        subtitle = "Map Memory",
        primaryAxis = CognitiveAxis.MEMORY,
        secondaryAxis = CognitiveAxis.OBSERVATION,
        howToRule = "Remember the weather in all 4 zones, then pick what was in the hidden zone!",
        tipText = "Say the 4 icons in your head quickly (like Sun, Rain, Cloud, Snow).",
        goalText = "Remember where each weather icon was on the map",
        benefit1 = "Map Memory",
        benefit2 = "Quick Grouping",
        pastelVariant = 1,
        factor = TrainingFactor(20, 18, 8, 6, 0.34f, 5),
        botStepRangeSec = 3..4
    ),
    SPINNING_BLOCK(
        originalId = 22,
        title = "Spinning Block",
        subtitle = "Spin Memory",
        primaryAxis = CognitiveAxis.MEMORY,
        secondaryAxis = CognitiveAxis.OBSERVATION,
        howToRule = "Remember the lit squares before the board spins, then tap their NEW spots!",
        tipText = "Follow one corner tile in your head as the board turns.",
        goalText = "Track where tiles move after the board rotates",
        benefit1 = "Mental Rotation",
        benefit2 = "Spatial Memory",
        pastelVariant = 1,
        factor = TrainingFactor(20, 24, 6, 8, 0.38f, 6),
        botStepRangeSec = 3..5
    ),
    DRIVE_THE_GEAR(
        originalId = 23,
        title = "Drive The Gear",
        subtitle = "Gear Spin",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.JUDGMENT,
        howToRule = "Follow the connected gears from the blue gear — which way does the RED gear spin?",
        tipText = "Touching gears spin opposite ways. A gold belt keeps the same direction!",
        goalText = "Figure out the final gear's spin direction fast",
        benefit1 = "Gear Logic",
        benefit2 = "Step-by-Step Thinking",
        pastelVariant = 3,
        factor = TrainingFactor(20, 14, 10, 5, 0.28f, 5),
        botStepRangeSec = 2..3
    ),
    CARD_CALCULATIONS(
        originalId = 24,
        title = "Card Calculations",
        subtitle = "Flip & Add",
        primaryAxis = CognitiveAxis.CALCULATION,
        secondaryAxis = CognitiveAxis.MEMORY,
        howToRule = "Add up the numbers as each card flips over, then tap the total!",
        tipText = "Add each card to your running total the moment it appears.",
        goalText = "Keep an accurate total in your head as cards flip",
        benefit1 = "Mental Adding",
        benefit2 = "Working Memory",
        pastelVariant = 0,
        factor = TrainingFactor(20, 20, 8, 6, 0.35f, 5),
        botStepRangeSec = 3..4
    ),
    MAKE_10(
        originalId = 25,
        title = "Make10",
        subtitle = "Add to 10",
        primaryAxis = CognitiveAxis.CALCULATION,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "Tap 2 or more tiles that add up to 10 to clear them!",
        tipText = "Look for easy pairs first: 9+1, 8+2, 7+3, 6+4, and 5+5.",
        goalText = "Spot and clear pairs that make 10 as fast as you can",
        benefit1 = "Fast Adding",
        benefit2 = "Number Spotting",
        pastelVariant = 0,
        factor = TrainingFactor(20, 12, 12, 4, 0.24f, 4),
        botStepRangeSec = 1..2
    ),
    BREAK_THE_BLOCK(
        originalId = 26,
        title = "Break The Block",
        subtitle = "Fast Tap",
        primaryAxis = CognitiveAxis.SPEED,
        secondaryAxis = CognitiveAxis.ACCURACY,
        howToRule = "Tap the block as fast as you can until its counter hits ZERO!",
        tipText = "Use two thumbs taking turns to break blocks super fast!",
        goalText = "Smash as many blocks as you can before time runs out",
        benefit1 = "Tap Speed",
        benefit2 = "Quick Energy",
        pastelVariant = 2,
        factor = TrainingFactor(20, 18, 10, 5, 0.22f, 5),
        botStepRangeSec = 2..3
    ),
    HEXA_CHAIN(
        originalId = 27,
        title = "Hexa-Chain",
        subtitle = "Hex Path",
        primaryAxis = CognitiveAxis.ACCURACY,
        secondaryAxis = CognitiveAxis.OBSERVATION,
        howToRule = "Tap 3 touching hexagons in the EXACT symbol order shown at the top!",
        tipText = "Pick a Step 1 hex that touches Step 2. Tap your last tile to undo.",
        goalText = "Connect 3 touching hex tiles in the right order",
        benefit1 = "Careful Focus",
        benefit2 = "Pattern Paths",
        pastelVariant = 3,
        factor = TrainingFactor(20, 18, 8, 6, 0.32f, 5),
        botStepRangeSec = 2..3
    ),
    COLOR_SWITCH(
        originalId = 28,
        title = "Color Switch",
        subtitle = "Perfect Timing",
        primaryAxis = CognitiveAxis.SPEED,
        secondaryAxis = CognitiveAxis.JUDGMENT,
        howToRule = "Tap CATCH at the exact moment the changing circle matches the TARGET!",
        tipText = "Watch the rhythm so you tap right when the target color appears.",
        goalText = "Time your taps right on the matching color",
        benefit1 = "Sharp Timing",
        benefit2 = "Fast Reflexes",
        pastelVariant = 2,
        factor = TrainingFactor(20, 13, 10, 5, 0.25f, 4),
        botStepRangeSec = 2..3
    ),
    MISSING_PIECES(
        originalId = 30,
        title = "Missing Pieces",
        subtitle = "Shape Fit",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.JUDGMENT,
        howToRule = "Look at the missing hole in the shape, then tap the exact piece that fits!",
        tipText = "Check each corner and edge carefully before you tap.",
        goalText = "Match the missing shape piece on the first try",
        benefit1 = "Shape Matching",
        benefit2 = "Sharp Eyes",
        pastelVariant = 1,
        factor = TrainingFactor(20, 14, 10, 5, 0.28f, 5),
        botStepRangeSec = 2..3
    ),
    BIGGER_SUM(
        originalId = 31,
        title = "Bigger Side",
        subtitle = "Math Duel",
        primaryAxis = CognitiveAxis.CALCULATION,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "Two math cards appear side by side. Tap the side with the BIGGER result!",
        tipText = "Estimate first—you often don't need exact totals to spot the winner.",
        goalText = "Pick the higher-value expression in a split second",
        benefit1 = "Fast Estimation",
        benefit2 = "Mental Math",
        pastelVariant = 0,
        factor = TrainingFactor(20, 11, 12, 4, 0.24f, 4),
        botStepRangeSec = 1..2
    ),
    NUMBER_SEQUENCE(
        originalId = 32,
        title = "Next in Line",
        subtitle = "Pattern Math",
        primaryAxis = CognitiveAxis.CALCULATION,
        secondaryAxis = CognitiveAxis.JUDGMENT,
        howToRule = "Spot the rule behind the number sequence and tap what comes NEXT!",
        tipText = "Check the gap between the first two numbers to see if it adds or doubles.",
        goalText = "Predict the next number in each pattern fast",
        benefit1 = "Pattern Logic",
        benefit2 = "Number Fluency",
        pastelVariant = 1,
        factor = TrainingFactor(20, 14, 10, 5, 0.28f, 4),
        botStepRangeSec = 2..3
    ),
    EXACT_CHANGE(
        originalId = 33,
        title = "Coin Dash",
        subtitle = "Exact Change",
        primaryAxis = CognitiveAxis.CALCULATION,
        secondaryAxis = CognitiveAxis.ACCURACY,
        howToRule = "Tap the coins (25, 10, 5, 1) to match the EXACT target price without going over!",
        tipText = "Start with the largest coin that fits to finish faster.",
        goalText = "Build exact coin totals with zero mistakes",
        benefit1 = "Quick Counting",
        benefit2 = "Exact Math",
        pastelVariant = 3,
        factor = TrainingFactor(20, 16, 8, 5, 0.30f, 5),
        botStepRangeSec = 2..3
    ),
    TRUE_OR_FALSE_MATH(
        originalId = 34,
        title = "Quick Check",
        subtitle = "True or False",
        primaryAxis = CognitiveAxis.CALCULATION,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "Is the equation RIGHT or WRONG? Tap TRUE or FALSE before time slips away!",
        tipText = "Check the last digit first—it catches wrong answers instantly.",
        goalText = "Verify equations at lightning speed",
        benefit1 = "Error Spotting",
        benefit2 = "Rapid Recall",
        pastelVariant = 0,
        factor = TrainingFactor(20, 10, 14, 4, 0.20f, 4),
        botStepRangeSec = 1..2
    ),
    STOP_THE_BAR(
        originalId = 35,
        title = "Bullseye Bar",
        subtitle = "Pulse Stop",
        primaryAxis = CognitiveAxis.SPEED,
        secondaryAxis = CognitiveAxis.ACCURACY,
        howToRule = "Tap STOP the instant the sliding marker passes inside the green zone!",
        tipText = "Tap a split second early as the bar speeds up.",
        goalText = "Nail pinpoint timing hits back to back",
        benefit1 = "Timing Precision",
        benefit2 = "Hand-Eye Sync",
        pastelVariant = 2,
        factor = TrainingFactor(20, 14, 10, 5, 0.24f, 4),
        botStepRangeSec = 1..2
    ),
    WHACK_THE_SIGNAL(
        originalId = 36,
        title = "Flash Tap",
        subtitle = "Signal Hunt",
        primaryAxis = CognitiveAxis.SPEED,
        secondaryAxis = CognitiveAxis.OBSERVATION,
        howToRule = "Tap the GREEN target pad as soon as it lights up—avoid the RED decoys!",
        tipText = "Keep your eyes on the center of the 3×3 board to catch every flash.",
        goalText = "Strike green targets fast while ignoring traps",
        benefit1 = "Reaction Speed",
        benefit2 = "Impulse Control",
        pastelVariant = 2,
        factor = TrainingFactor(20, 10, 15, 4, 0.18f, 4),
        botStepRangeSec = 1..1
    ),
    QUICK_REFLEX(
        originalId = 37,
        title = "Green Light",
        subtitle = "Reflex Duel",
        primaryAxis = CognitiveAxis.SPEED,
        secondaryAxis = CognitiveAxis.JUDGMENT,
        howToRule = "Hold steady on RED and AMBER, then tap GO the instant the light turns GREEN!",
        tipText = "Don't jump the gun—tapping before green counts as a false start.",
        goalText = "React the millisecond the green light flashes",
        benefit1 = "Pure Reflex",
        benefit2 = "Steady Nerve",
        pastelVariant = 2,
        factor = TrainingFactor(20, 18, 8, 6, 0.16f, 6),
        botStepRangeSec = 2..3
    ),
    EVEN_OR_ODD(
        originalId = 38,
        title = "Split Sort",
        subtitle = "Rule Switch",
        primaryAxis = CognitiveAxis.JUDGMENT,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "Read the rule at the top (EVEN/ODD or LOW/HIGH), then sort each number fast!",
        tipText = "Watch the top rule banner—it switches mid-round!",
        goalText = "Adapt immediately whenever the sorting rule flips",
        benefit1 = "Task Switching",
        benefit2 = "Fast Sorting",
        pastelVariant = 1,
        factor = TrainingFactor(20, 10, 14, 4, 0.20f, 4),
        botStepRangeSec = 1..2
    ),
    ALPHABET_ORDER(
        originalId = 39,
        title = "A to Z Race",
        subtitle = "Letter Order",
        primaryAxis = CognitiveAxis.JUDGMENT,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "Check the arrow (A→Z or Z→A) and tap the letter that wins the race!",
        tipText = "A→Z means tap the earlier letter; Z→A means tap the later letter.",
        goalText = "Compare letters accurately even when order reverses",
        benefit1 = "Verbal Speed",
        benefit2 = "Mental Flexibility",
        pastelVariant = 3,
        factor = TrainingFactor(20, 10, 14, 4, 0.22f, 4),
        botStepRangeSec = 1..2
    ),
    CLOCK_FLIP(
        originalId = 40,
        title = "Clock Read",
        subtitle = "Time Match",
        primaryAxis = CognitiveAxis.JUDGMENT,
        secondaryAxis = CognitiveAxis.OBSERVATION,
        howToRule = "Read the analog clock hands and tap the matching digital time!",
        tipText = "Spot the short hour hand first, then check the minute hand.",
        goalText = "Read analog clocks at a single glance",
        benefit1 = "Clock Reading",
        benefit2 = "Visual Judgment",
        pastelVariant = 0,
        factor = TrainingFactor(20, 14, 10, 5, 0.26f, 4),
        botStepRangeSec = 2..3
    ),
    MIRROR_MATCH(
        originalId = 41,
        title = "Mirror Image",
        subtitle = "Flip Pattern",
        primaryAxis = CognitiveAxis.ACCURACY,
        secondaryAxis = CognitiveAxis.OBSERVATION,
        howToRule = "Look at the 3×3 tile pattern, then tap its EXACT left-to-right mirror flip!",
        tipText = "Track one corner tile—left column moves to right column.",
        goalText = "Mentally flip tile grids with total precision",
        benefit1 = "Spatial Flip",
        benefit2 = "Visual Accuracy",
        pastelVariant = 1,
        factor = TrainingFactor(20, 15, 8, 5, 0.30f, 5),
        botStepRangeSec = 2..3
    ),
    ROTATE_FIT(
        originalId = 42,
        title = "Spin Match",
        subtitle = "Mental Rotate",
        primaryAxis = CognitiveAxis.ACCURACY,
        secondaryAxis = CognitiveAxis.OBSERVATION,
        howToRule = "Mentally rotate the shape by the angle shown (90° or 180°) and pick the match!",
        tipText = "Follow the marked coral dot on the shape as it turns.",
        goalText = "Rotate shapes in your head without guessing",
        benefit1 = "Spatial Rotation",
        benefit2 = "Detail Control",
        pastelVariant = 1,
        factor = TrainingFactor(20, 15, 8, 5, 0.30f, 5),
        botStepRangeSec = 2..3
    ),
    PRECISION_SLIDER(
        originalId = 43,
        title = "Center Drop",
        subtitle = "Exact Percent",
        primaryAxis = CognitiveAxis.ACCURACY,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "Tap the bar right where the target percentage sits (e.g., 25%, 50%, 75%)!",
        tipText = "Use the halfway mark as your anchor to judge every percentage.",
        goalText = "Land within ±6% of the target percentage",
        benefit1 = "Spatial Gauge",
        benefit2 = "Fine Control",
        pastelVariant = 2,
        factor = TrainingFactor(20, 14, 10, 5, 0.25f, 4),
        botStepRangeSec = 1..2
    ),
    ODD_ONE_OUT(
        originalId = 44,
        title = "Spot the Odd",
        subtitle = "Imposter Tile",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.SPEED,
        howToRule = "All tiles match except ONE subtle imposter. Spot and tap the odd tile!",
        tipText = "Relax your gaze across the whole grid—the odd tile pops right out.",
        goalText = "Catch the hidden odd shape in under a second",
        benefit1 = "Visual Pop-Out",
        benefit2 = "Sharp Scanning",
        pastelVariant = 3,
        factor = TrainingFactor(20, 11, 12, 4, 0.22f, 4),
        botStepRangeSec = 1..2
    ),
    MOST_COMMON(
        originalId = 45,
        title = "Majority Rule",
        subtitle = "Top Symbol",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.JUDGMENT,
        howToRule = "Scan the symbol cluster and tap whichever icon appears the MOST times!",
        tipText = "Count the two most visible icons first to decide quickly.",
        goalText = "Judge visual quantity accurately at a glance",
        benefit1 = "Quick Density",
        benefit2 = "Focused Sight",
        pastelVariant = 3,
        factor = TrainingFactor(20, 13, 10, 5, 0.26f, 4),
        botStepRangeSec = 2..3
    ),
    WORD_HUNT(
        originalId = 46,
        title = "Letter Spot",
        subtitle = "Hidden Glyph",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.ACCURACY,
        howToRule = "One letter in the 4×4 grid is different from the rest. Tap the hidden letter!",
        tipText = "Sweep across rows two at a time instead of checking single tiles.",
        goalText = "Find look-alike letters (O vs Q, M vs N) fast",
        benefit1 = "Micro Detail",
        benefit2 = "Rapid Reading",
        pastelVariant = 0,
        factor = TrainingFactor(20, 12, 12, 4, 0.22f, 4),
        botStepRangeSec = 1..2
    ),
    SHADOW_MATCH(
        originalId = 47,
        title = "Shadow Pair",
        subtitle = "Silhouette",
        primaryAxis = CognitiveAxis.OBSERVATION,
        secondaryAxis = CognitiveAxis.ACCURACY,
        howToRule = "Match the bright emblem at the top with its exact dark shadow below!",
        tipText = "Focus on outer corners and silhouette points to spot it instantly.",
        goalText = "Recognize shapes by silhouette alone",
        benefit1 = "Shape Recognition",
        benefit2 = "Visual Speed",
        pastelVariant = 1,
        factor = TrainingFactor(20, 11, 12, 4, 0.22f, 4),
        botStepRangeSec = 1..2
    ),
    NUMBER_FLASH(
        originalId = 48,
        title = "Digit Flash",
        subtitle = "Code Recall",
        primaryAxis = CognitiveAxis.MEMORY,
        secondaryAxis = CognitiveAxis.ACCURACY,
        howToRule = "A secret number code flashes briefly—memorize it and enter it on the keypad!",
        tipText = "Read the digits aloud in your head as a rhythm chunk.",
        goalText = "Recall flashing digit codes without a single typo",
        benefit1 = "Digit Span",
        benefit2 = "Working Memory",
        pastelVariant = 1,
        factor = TrainingFactor(20, 18, 8, 6, 0.30f, 5),
        botStepRangeSec = 2..4
    ),
    GRID_MEMORY(
        originalId = 49,
        title = "Tile Flash",
        subtitle = "Spatial Matrix",
        primaryAxis = CognitiveAxis.MEMORY,
        secondaryAxis = CognitiveAxis.OBSERVATION,
        howToRule = "Watch which tiles light up on the grid, then tap every glowing tile from memory!",
        tipText = "See the glowing tiles as a single shape instead of separate dots.",
        goalText = "Rebuild flashed spatial patterns cleanly",
        benefit1 = "Spatial Memory",
        benefit2 = "Pattern Recall",
        pastelVariant = 1,
        factor = TrainingFactor(20, 20, 8, 6, 0.32f, 5),
        botStepRangeSec = 3..4
    ),
    COLOR_ECHO(
        originalId = 50,
        title = "Color Recall",
        subtitle = "Order Flash",
        primaryAxis = CognitiveAxis.MEMORY,
        secondaryAxis = CognitiveAxis.JUDGMENT,
        howToRule = "Memorize the order of the flashing color badges, then answer which color was in that slot!",
        tipText = "Say the color sequence silently in order (1-2-3) before it hides.",
        goalText = "Recall exact color positions after a brief flash",
        benefit1 = "Order Memory",
        benefit2 = "Color Focus",
        pastelVariant = 0,
        factor = TrainingFactor(20, 15, 10, 5, 0.28f, 4),
        botStepRangeSec = 2..3
    );

    val isDefaultUnlocked: Boolean
        get() = originalId in DEFAULT_UNLOCKED_IDS

    companion object {
        /**
         * 12 core mini-games unlocked for free out of the box (2 per cognitive category).
         * The remaining 38 mini-games are locked and can be permanently unlocked via Rewarded Video.
         */
        val DEFAULT_UNLOCKED_IDS: Set<Int> = setOf(
            0,  // OPERATIONS (Calculation)
            2,  // SIMPLICITY (Calculation)
            1,  // FLICK_MASTER (Judgment)
            3,  // REVERSE_RPS (Judgment)
            4,  // TOUCH_THE_NUMBER (Observation)
            7,  // MATCHING (Observation)
            5,  // FOLLOW_THE_LEADER (Memory)
            9,  // CONCENTRATION (Memory)
            16, // RAINFALL (Speed)
            19, // RAPID_SORTING (Speed)
            15, // TAP_THE_COLOR (Accuracy)
            27  // HEXA_CHAIN (Accuracy)
        )

        fun fromOriginalId(id: Int): MiniGameType =
            entries.firstOrNull { it.originalId == id } ?: OPERATIONS

        fun availablePool(unlockedIds: Set<Int>? = null): List<MiniGameType> {
            val allowed = unlockedIds ?: DEFAULT_UNLOCKED_IDS
            val filtered = entries.filter { it.isDefaultUnlocked || it.originalId in allowed }
            return if (filtered.size >= 3) filtered else entries.filter { it.isDefaultUnlocked }
        }

        /**
         * Category-Diversity Guaranteed 3-round draw: picks 3 games whose primary axes
         * are strictly distinct so no battle feels repetitive!
         */
        fun drawDiverseBattleSet(
            seed: Long,
            unlockedIds: Set<Int>? = null
        ): List<MiniGameType> {
            val rng = Random(seed)
            val poolEntries = availablePool(unlockedIds)
            val byAxis = poolEntries.groupBy { it.primaryAxis }
            val pickedAxes = byAxis.keys.toList().shuffled(rng).take(3)
            return pickedAxes.map { axis ->
                val pool = byAxis[axis].orEmpty()
                pool[rng.nextInt(pool.size)]
            }
        }

        /**
         * Flexible 3-round draw supporting either a guaranteed Round 1 featured game
         * or a focused cognitive category mix.
         */
        fun drawBattleSet(
            seed: Long,
            focusAxis: CognitiveAxis? = null,
            featuredFirstGame: MiniGameType? = null,
            unlockedIds: Set<Int>? = null
        ): List<MiniGameType> {
            val rng = Random(seed)
            val poolEntries = availablePool(unlockedIds)
            if (featuredFirstGame != null) {
                val otherByAxis = poolEntries
                    .filter { it != featuredFirstGame && it.primaryAxis != featuredFirstGame.primaryAxis }
                    .groupBy { it.primaryAxis }
                val extraGames = otherByAxis.keys.toList().shuffled(rng).take(2).map { axis ->
                    val pool = otherByAxis[axis].orEmpty()
                    pool[rng.nextInt(pool.size)]
                }
                return listOf(featuredFirstGame) + extraGames
            }
            if (focusAxis != null) {
                val matching = poolEntries.filter {
                    it.primaryAxis == focusAxis || it.secondaryAxis == focusAxis
                }.shuffled(rng)
                if (matching.size >= 3) {
                    return matching.take(3)
                }
                val fallback = poolEntries.filter { it !in matching }.shuffled(rng)
                return (matching + fallback).take(3)
            }
            return drawDiverseBattleSet(seed, unlockedIds)
        }
    }
}

/**
 * Detailed breakdown of a single question's points calculated by `ScoringEngine.calcPlayerPoint`.
 */
data class AnswerScoreBreakdown(
    val isCorrect: Boolean,
    val totalPointDelta: Int,
    val basePoints: Int,
    val comboBonusPoints: Int,
    val speedBonusPoints: Int,
    val newComboCount: Int,
    val reactionTimeMs: Long
)

/**
 * Exact port of `TrainingData::calcPlayerPoint`.
 */
object ScoringEngine {
    const val HOWTO_TIME_LIMIT_SEC = 5
    const val TRAINING_TIME_LIMIT_SEC = 20
    const val PRICE_OF_TRAINING_CHOICE = 5

    fun calcPlayerPoint(
        factor: TrainingFactor,
        isCorrect: Boolean,
        currentScore: Int,
        currentCombo: Int,
        reactionTimeMs: Long,
        playerGradeIndex: Int = 3,
        isWarmUpQuestion: Boolean = false
    ): AnswerScoreBreakdown {
        if (!isCorrect) {
            // Beginner-friendly mistake protection:
            // Grade 0-1 (Sparrow/Turtle): zero point loss, gentle combo reset so new/young players stay encouraged.
            // Grade 2 (Rabbit): half penalty to ease into competitive scoring.
            // Grade 3+ (Cat and up): full competitive penalty.
            val rawPenalty = when {
                factor.comboCeiling <= 0 -> 0
                playerGradeIndex <= 1 -> 0
                playerGradeIndex == 2 -> -(factor.basePoint / 2).coerceAtLeast(1)
                else -> -factor.basePoint
            }
            val clampedPenalty = if (currentScore + rawPenalty < 0) -currentScore else rawPenalty
            return AnswerScoreBreakdown(
                isCorrect = false,
                totalPointDelta = clampedPenalty,
                basePoints = clampedPenalty,
                comboBonusPoints = 0,
                speedBonusPoints = 0,
                newComboCount = 0,
                reactionTimeMs = reactionTimeMs
            )
        }

        val effectiveCombo = min(currentCombo, 10)
        val nextCombo = currentCombo + 1
        val comboBonus = if (factor.comboCeiling > 0) {
            ((effectiveCombo.toFloat() / factor.comboCeiling.toFloat()) * factor.comboBonusMax.toFloat())
                .roundToInt()
        } else {
            0
        }

        // First 2 warm-up questions give +350ms extra speed grace so players enter a rewarding rhythm fast
        val adjustedReactionMs = if (isWarmUpQuestion) (reactionTimeMs - 350L).coerceAtLeast(100L) else reactionTimeMs
        val dtSeconds = adjustedReactionMs.toDouble() / 1000.0
        val speedSteps = if (factor.speedIntervalSec > 0f) {
            val elapsedIntervals = (dtSeconds / factor.speedIntervalSec.toDouble()).toInt()
            (10 - elapsedIntervals).coerceIn(0, 10)
        } else {
            0
        }
        val speedBonus = ((speedSteps.toFloat() / 10f) * factor.speedBonusMax.toFloat()).roundToInt()
        val totalEarned = factor.basePoint + comboBonus + speedBonus

        return AnswerScoreBreakdown(
            isCorrect = true,
            totalPointDelta = totalEarned,
            basePoints = factor.basePoint,
            comboBonusPoints = comboBonus,
            speedBonusPoints = speedBonus,
            newComboCount = nextCombo,
            reactionTimeMs = reactionTimeMs
        )
    }
}

enum class DailyQuestKind {
    PLAY_ROUNDS,
    HIT_COMBO,
    PLAY_AXIS
}

data class DailyQuest(
    val id: String,
    val kind: DailyQuestKind,
    val title: String,
    val target: Int,
    val progress: Int,
    val rewardXp: Int,
    val targetAxis: CognitiveAxis? = null,
    val isClaimed: Boolean = false
) {
    val isCompleted: Boolean
        get() = progress >= target
}

object DailyQuestEngine {
    /**
     * Generates 3 fresh, kid-friendly daily quests for [dayEpoch].
     */
    fun createQuestsForDay(dayEpoch: Long): List<DailyQuest> {
        val axes = CognitiveAxis.entries
        val featuredAxis = axes[((dayEpoch.coerceAtLeast(0L)) % axes.size).toInt()]
        val axisArticle = if (featuredAxis.label.firstOrNull()?.lowercaseChar() in listOf('a', 'e', 'i', 'o', 'u')) "an" else "a"
        return listOf(
            DailyQuest(
                id = "play_rounds",
                kind = DailyQuestKind.PLAY_ROUNDS,
                title = "Play 2 games today",
                target = 2,
                progress = 0,
                rewardXp = 60
            ),
            DailyQuest(
                id = "hit_combo",
                kind = DailyQuestKind.HIT_COMBO,
                title = "Hit a 5x combo",
                target = 5,
                progress = 0,
                rewardXp = 80
            ),
            DailyQuest(
                id = "play_axis",
                kind = DailyQuestKind.PLAY_AXIS,
                title = "Play $axisArticle ${featuredAxis.label} game",
                target = 1,
                progress = 0,
                rewardXp = 75,
                targetAxis = featuredAxis
            )
        )
    }

    /**
     * Computes consecutive daily play streak ending today or yesterday from recorded local day epochs.
     */
    fun computeDailyStreakDays(activeDayEpochs: Set<Long>, todayEpoch: Long): Int {
        if (activeDayEpochs.isEmpty()) return 0
        val startDay = when {
            todayEpoch in activeDayEpochs -> todayEpoch
            (todayEpoch - 1L) in activeDayEpochs -> todayEpoch - 1L
            else -> return 0
        }
        var streak = 0
        var cursor = startDay
        while (cursor in activeDayEpochs) {
            streak += 1
            cursor -= 1L
        }
        return streak
    }
}

/**
 * All 25 Competitive Arena Ranks (`Bronze I` .. `Conqueror`).
 */
enum class AnimalGrade(
    val gradeIndex: Int,
    val animalName: String,
    val tierTitle: String,
    val emoji: String,
    val requiredExp: Int,
    val examTargetTotalScore: Int
) {
    GRADE0(0, "Bronze I", "Rookie Spark", "🥉", 0, 260),
    GRADE1(1, "Bronze II", "Arena Cadet", "🥉", 200, 300),
    GRADE2(2, "Bronze III", "Bronze Striker", "🛡️", 450, 340),
    GRADE3(3, "Silver I", "Quick Scout", "🥈", 750, 380),
    GRADE4(4, "Silver II", "Sharp Hunter", "🥈", 1100, 420),
    GRADE5(5, "Silver III", "Silver Tactician", "⚔️", 1500, 460),
    GRADE6(6, "Gold I", "Speed Lancer", "🥇", 1950, 500),
    GRADE7(7, "Gold II", "Combo Striker", "🥇", 2450, 540),
    GRADE8(8, "Gold III", "Golden Captain", "🏅", 3000, 580),
    GRADE9(9, "Platinum I", "Storm Vanguard", "💠", 3600, 620),
    GRADE10(10, "Platinum II", "Blitz Ranger", "💠", 4250, 660),
    GRADE11(11, "Platinum III", "Platinum Commander", "⚡", 4950, 700),
    GRADE12(12, "Diamond I", "Pulse Duelist", "💎", 5700, 740),
    GRADE13(13, "Diamond II", "Mindbreaker", "💎", 6500, 780),
    GRADE14(14, "Diamond III", "Diamond Warlord", "🔷", 7350, 820),
    GRADE15(15, "Crown I", "Royal Guardian", "👑", 8250, 860),
    GRADE16(16, "Crown II", "Apex Strategist", "👑", 9200, 900),
    GRADE17(17, "Crown III", "Crown Overlord", "🔱", 10200, 940),
    GRADE18(18, "Ace I", "Ace Challenger", "🌟", 11250, 980),
    GRADE19(19, "Ace II", "Ace Master", "✨", 12350, 1020),
    GRADE20(20, "Ace III", "Ace Dominator", "☄️", 13500, 1060),
    GRADE21(21, "Ace Legend", "Mythic Ace", "🐉", 14700, 1100),
    GRADE22(22, "Conqueror I", "Supreme Conqueror", "🏆", 16000, 1150),
    GRADE23(23, "Conqueror II", "Immortal Sovereign", "🔥", 17400, 1200),
    GRADE24(24, "Conqueror", "Grandmaster #1", "👑", 19000, 1260);

    val tierGroupIndex: Int
        get() = when (gradeIndex) {
            in 0..2 -> 0   // Bronze
            in 3..5 -> 1   // Silver
            in 6..8 -> 2   // Gold
            in 9..11 -> 3  // Platinum
            in 12..14 -> 4 // Diamond
            in 15..17 -> 5 // Crown
            in 18..21 -> 6 // Ace
            else -> 7      // Conqueror
        }

    val tierGroupName: String
        get() = when (tierGroupIndex) {
            0 -> "Bronze"
            1 -> "Silver"
            2 -> "Gold"
            3 -> "Platinum"
            4 -> "Diamond"
            5 -> "Crown"
            6 -> "Ace"
            else -> "Conqueror"
        }

    companion object {
        fun fromIndex(index: Int): AnimalGrade =
            entries.getOrElse(index.coerceIn(0, entries.lastIndex)) { GRADE0 }
    }
}

/**
 * Competitive Leagues (`D` -> `C` -> `B` -> `A` -> `S`).
 */
enum class LeagueTier(
    val tierIndex: Int,
    val code: String,
    val title: String,
    val minRating: Int,
    val winCoinReward: Int
) {
    LEAGUE_D(1, "D", "Bronze League", 1000, 10),
    LEAGUE_C(2, "C", "Silver League", 1200, 15),
    LEAGUE_B(3, "B", "Gold League", 1450, 20),
    LEAGUE_A(4, "A", "Diamond League", 1750, 30),
    LEAGUE_S(5, "S", "Master League", 2100, 45);

    companion object {
        fun fromRating(rating: Int): LeagueTier =
            entries.lastOrNull { rating >= it.minRating } ?: LEAGUE_D
    }
}

/**
 * 6-axis cognitive profile scores (`0`..`1000`).
 */
data class CognitiveRadarScores(
    val speed: Int = 0,
    val judgment: Int = 0,
    val calculation: Int = 0,
    val accuracy: Int = 0,
    val observation: Int = 0,
    val memory: Int = 0
) {
    fun getScore(axis: CognitiveAxis): Int = when (axis) {
        CognitiveAxis.SPEED -> speed
        CognitiveAxis.JUDGMENT -> judgment
        CognitiveAxis.CALCULATION -> calculation
        CognitiveAxis.ACCURACY -> accuracy
        CognitiveAxis.OBSERVATION -> observation
        CognitiveAxis.MEMORY -> memory
    }

    fun averageScore(): Int {
        val trained = listOf(speed, judgment, calculation, accuracy, observation, memory).filter { it > 0 }
        return if (trained.isEmpty()) 0 else trained.sum() / trained.size
    }

    fun toNormalizedList(): List<Float> = listOf(
        if (speed <= 0) 0.04f else (speed / 1000f).coerceIn(0.08f, 1f),
        if (judgment <= 0) 0.04f else (judgment / 1000f).coerceIn(0.08f, 1f),
        if (calculation <= 0) 0.04f else (calculation / 1000f).coerceIn(0.08f, 1f),
        if (accuracy <= 0) 0.04f else (accuracy / 1000f).coerceIn(0.08f, 1f),
        if (observation <= 0) 0.04f else (observation / 1000f).coerceIn(0.08f, 1f),
        if (memory <= 0) 0.04f else (memory / 1000f).coerceIn(0.08f, 1f)
    )
}

data class BotRivalProfile(
    val name: String,
    val country: String,
    val grade: AnimalGrade,
    val rating: Int,
    val winStreak: Int,
    val radarScores: CognitiveRadarScores,
    val greetingStamp: String
)

data class RoundTelemetry(
    val roundNumber: Int,
    val gameType: MiniGameType,
    val playerScore: Int,
    val rivalScore: Int,
    val baseScoreTotal: Int,
    val comboBonusTotal: Int,
    val speedBonusTotal: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val maxCombo: Int,
    val avgReactionTimeMs: Long
) {
    val accuracyPercent: Int
        get() {
            val total = correctCount + wrongCount
            return if (total == 0) 0 else ((correctCount * 100f) / total).roundToInt()
        }
}

enum class ChallengerPace(
    val label: String,
    val subtitle: String,
    val gradeOffset: Int,
    val statOffset: Int
) {
    CHILL("Relaxed", "Steady rhythm · Warm-up pace", -2, -90),
    BALANCED("Balanced", "Matched to your current skill", 0, 0),
    SHARP("Sharp", "Fast combos · High pressure", 3, 120)
}

object BotOpponentGenerator {
    private val botRoster = listOf(
        Pair("Kenji", "Owl"),
        Pair("Aria", "Eagle"),
        Pair("Lucas", "Fox"),
        Pair("Sora", "Raven"),
        Pair("Elena", "Dolphin"),
        Pair("Zayd", "Lion"),
        Pair("Mateo", "Horse"),
        Pair("Chloe", "Cat"),
        Pair("Haruto", "Shark"),
        Pair("Nova", "Phoenix")
    )

    fun createRivalForPlayer(
        playerGradeIndex: Int,
        playerRating: Int,
        playerRadar: CognitiveRadarScores,
        seed: Long = PlatformTime.currentTimeMillis(),
        pace: ChallengerPace = ChallengerPace.BALANCED
    ): BotRivalProfile {
        val rng = Random(seed)
        val (name, _) = botRoster[rng.nextInt(botRoster.size)]
        val gradeDelta = rng.nextInt(-1, 2) + pace.gradeOffset
        val rivalGrade = AnimalGrade.fromIndex((playerGradeIndex + gradeDelta).coerceIn(0, 24))
        val rivalRating = (playerRating + rng.nextInt(-45, 55) + pace.statOffset).coerceAtLeast(950)
        val playerAvg = playerRadar.averageScore()
        val effectivePlayerBase = if (playerAvg == 0) 360 else playerAvg
        val baseStat = (effectivePlayerBase + pace.statOffset + rng.nextInt(-35, 45)).coerceIn(260, 960)

        val radar = CognitiveRadarScores(
            speed = (baseStat + rng.nextInt(-60, 60)).coerceIn(240, 980),
            judgment = (baseStat + rng.nextInt(-60, 60)).coerceIn(240, 980),
            calculation = (baseStat + rng.nextInt(-60, 60)).coerceIn(240, 980),
            accuracy = (baseStat + rng.nextInt(-60, 60)).coerceIn(240, 980),
            observation = (baseStat + rng.nextInt(-60, 60)).coerceIn(240, 980),
            memory = (baseStat + rng.nextInt(-60, 60)).coerceIn(240, 980)
        )

        return BotRivalProfile(
            name = name,
            country = "",
            grade = rivalGrade,
            rating = rivalRating,
            winStreak = rng.nextInt(0, 6),
            radarScores = radar,
            greetingStamp = ""
        )
    }

    /**
     * Generates a realistic human-like timeline of `(elapsedSecond, pointDelta)` events
     * calibrated to each mini-game's natural answer tempo (`botStepRangeSec`).
     */
    fun generateRivalScoreTimeline(
        gameType: MiniGameType,
        rivalGrade: AnimalGrade,
        rivalRadar: CognitiveRadarScores,
        seed: Long
    ): List<Pair<Int, Int>> {
        val rng = Random(seed)
        val skillFactor = (rivalRadar.getScore(gameType.primaryAxis) / 1000f).coerceIn(0.28f, 0.94f)
        val gradeFactor = (rivalGrade.gradeIndex / 24f).coerceIn(0f, 1f)
        val combinedSkill = (skillFactor * 0.65f + gradeFactor * 0.35f).coerceIn(0.18f, 0.95f)

        val events = mutableListOf<Pair<Int, Int>>()
        // Gentler base step range for early grades
        val gradeOffset = if (rivalGrade.gradeIndex <= 3) 1 else 0
        val minStep = (gameType.botStepRangeSec.first + gradeOffset).coerceAtLeast(1)
        val maxStep = (gameType.botStepRangeSec.last + gradeOffset).coerceAtLeast(minStep)
        var currentSec = (minStep + 1).coerceAtMost(4)
        var botCombo = 0
        var botRunningScore = 0

        while (currentSec <= 19) {
            val accuracyBase = if (rivalGrade.gradeIndex <= 3) 0.52f else 0.68f
            val isCorrect = rng.nextFloat() < (accuracyBase + combinedSkill * 0.28f)
            val baseReaction = minStep * 520L
            val simulatedReactionMs = rng.nextLong(
                baseReaction.coerceAtLeast(420L),
                (baseReaction + 1400L - (combinedSkill * 600).toLong()).coerceAtLeast(baseReaction + 300L)
            )
            val breakdown = ScoringEngine.calcPlayerPoint(
                factor = gameType.factor,
                isCorrect = isCorrect,
                currentScore = botRunningScore,
                currentCombo = botCombo,
                reactionTimeMs = simulatedReactionMs
            )
            botCombo = breakdown.newComboCount
            botRunningScore = (botRunningScore + breakdown.totalPointDelta).coerceAtLeast(0)
            events.add(currentSec to breakdown.totalPointDelta)

            val stepSec = if (minStep == maxStep) {
                minStep
            } else if (rng.nextFloat() < combinedSkill) {
                minStep
            } else {
                rng.nextInt(minStep, maxStep + 1)
            }
            currentSec += stepSec
        }
        return events
    }
}
