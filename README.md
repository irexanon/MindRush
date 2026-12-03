# Mind Rush (Offline Android Game)

**Mind Rush** is a 100% offline Android puzzle, math, memory, and reaction game built with **Kotlin** and **Jetpack Compose**.  
Players compete in fast 3-round matches against smart AI bots, practice individual mini-games, complete a daily challenge, and climb **25 Animal Ranks** (from **Sparrow** to **Phoenix**)—all stored locally on the phone with zero internet or login required.

---

## Quick Start for Vibecoders

If you are opening this project for the first time, here is the big picture in 30 seconds:
- **No backend, no API keys, no server.** Everything runs locally on Android.
- **No external image or music files for gameplay.** All mini-game graphics are drawn in code (`Canvas`), and all sound effects + background music are generated mathematically in code (`WAV` synthesis in `ui/audio/`).
- **One ViewModel rules the app:** `MindRushViewModel` holds the player's profile, match timer, scores, and current round state, and saves everything into a local SQLite database via **Room**.

---

## Tech Stack & Android SDK

| Layer | Technology / Version | What It Does (Plain English) |
|---|---|---|
| **Language** | Kotlin `2.4.21` (Java `11` bytecode) | Modern Android programming language |
| **Android SDK** | `minSdk 24` (Android 7.0) · `targetSdk 36` · `compileSdk 36.1` | Runs on almost all Android phones (7.0+) up to Android 16 |
| **Build Tool** | Android Gradle Plugin `9.1.1` · Gradle `9.3.1` | Compiles code, shrinks release APK (`R8`), and packages the app |
| **UI Framework** | Jetpack Compose (BOM `2024.09.00`) + Material 3 | Builds all screens, buttons, animations, and custom `Canvas` art |
| **Navigation & Lifecycle** | Lifecycle / ViewModel `2.8.7` · Navigation Compose `2.8.9` | Manages screen state, auto-pause when leaving app, and back button |
| **Local Database** | Room `2.7.0` + KSP `2.3.5` + `SharedPreferences` | Saves XP, high scores, 6-axis skill chart, match history, and audio toggles |
| **Async / Concurrency** | Kotlin Coroutines `1.10.2` + `StateFlow` | Runs 20-second round timers and database saves smoothly without lag |
| **Audio Engine** | Android `SoundPool` + `MediaPlayer` + Custom PCM Synth | Generates marimba SFX + looping lounge/arcade music right on device |
| **Testing** | JUnit `4.13.2` · Robolectric `4.16.1` · Coroutines Test | Verifies game catalog, puzzle math, bot scaling, and scoring rules |

---

## Architecture (How Data Flows)

Mind Rush uses a simple **MVVM (Model – View – ViewModel)** pattern. Think of it as 4 clean layers:

```
┌─────────────────────────────────────────────────────────────┐
│ 1. UI Screens (Jetpack Compose)                             │
│    Reads state & draws buttons, charts, and mini-games      │
└──────────────────────────▲──────────────────┬───────────────┘
                           │ StateFlow        │ User Taps
┌──────────────────────────┴──────────────────▼───────────────┐
│ 2. MindRushViewModel                                        │
│    Runs round clocks, bot score timeline, & game state      │
└──────────────────────────▲──────────────────┬───────────────┘
                           │ Flow / Suspend   │ Save / Load
┌──────────────────────────┴──────────────────▼───────────────┐
│ 3. MindRushRepository                                       │
│    Calculates XP, rank-ups, 6-axis skills, & daily streaks  │
└──────────────────────────▲──────────────────┬───────────────┘
                           │                  │
┌──────────────────────────┴──────────────────▼───────────────┐
│ 4. Room Database (SQLite) + SharedPreferences               │
│    mindrush_offline.db (Profile, History, Records, Daily)   │
└─────────────────────────────────────────────────────────────┘
```

### How a Match Works Step-by-Step
1. Player taps **Quick Match**, **Daily Workout**, **Custom Mix**, **Grade Exam**, or **Solo Practice**.
2. `MindRushViewModel` picks the mini-games, creates a deterministic seed, and generates an AI bot rival scaled to the player's current rank.
3. `BattleSessionScreen` walks through: **Match Briefing** -> **How-To Guide** -> **Ready / Go!** -> **20s Active Round** -> **Results**.
4. During the round, `MiniGameStageDispatcher` loads the active mini-game Composable and reports `(isCorrect, reactionTimeMs)` back to the ViewModel.
5. `ScoringEngine` calculates base points + speed bonus + streak bonus, plays a rising pentatonic chime, and updates the database when the match ends.

---

## Project Folder Map (Where Everything Lives)

If you want to change something, here is the exact file to open:

```text
app/src/main/java/me/mindrush/
├── MainActivity.kt                  # App entry point, edge-to-edge setup, auto-pauses round & music on ON_PAUSE
│
├── model/                           # Pure Kotlin rules & puzzle math (no Android UI here)
│   ├── MindRushModels.kt            # Mini-game catalog, 6 skill axes, 25 Animal Ranks, ScoringEngine, Bot AI
│   └── MiniGamePuzzles.kt           # Deterministic puzzle generators for every mini-game
│
├── data/                            # Local storage & progression math
│   ├── MindRushRepository.kt        # Saves XP, rank promotions, daily activity, favorites, & match history
│   └── local/MindRushDatabase.kt    # Room tables (profile, game_records, daily_activity, solo/battle history)
│
└── ui/
    ├── viewmodel/
    │   └── MindRushViewModel.kt     # Central brain: timers, round transitions, bot pacing, & persisted settings
    │
    ├── audio/                       # 100% procedural audio (no external audio assets needed)
    │   ├── GameSoundEngine.kt       # SoundPool SFX (combo chimes, clicks, countdown) + MediaPlayer BGM controller
    │   └── GameMusicSynth.kt        # Synthesizes 8-bar Hub Lounge (102 BPM) & Gameplay Dash (118 BPM) WAV loops
    │
    ├── theme/
    │   └── Theme.kt                 # Colors, gradients, font families, and Material 3 theme
    │
    ├── components/                  # Reusable custom UI & Canvas drawings
    │   ├── BrainIllustrations.kt    # Hero brain mascot, gauges, weekly bars, & trend charts
    │   ├── GameUiKit.kt             # 3D tactile buttons, Tug-of-War HUD, roulette wheel, rank crests, confetti
    │   ├── HexRadarChart.kt         # 6-axis hexagon skill chart (Speed, Judgment, Math, Accuracy, Focus, Memory)
    │   └── MiniGameArtworks.kt      # Custom vector artwork icons for every mini-game
    │
    └── screens/                     # App screens & playable mini-games
        ├── SplashAndOnboardingScreens.kt  # Splash screen, 3 welcome slides, & blank profile setup
        ├── MindRushHubScreens.kt          # Main 4-tab shell (Home, Explore, Ranks, Profile) + tablet NavigationRail
        ├── GameDetailBriefingScreen.kt    # Game details, personal best, favorite toggle, & Rank-Up Test intro
        ├── BattleSessionScreen.kt         # Match flow host, pause overlay, audio toggles, & post-match summaries
        ├── ProfileTabScreen.kt            # Player stats, skill links, & recent best games
        ├── RedesignSubScreens.kt          # Skill Chart, Animal Ranks, Insights, Match History, Custom Mix, Settings
        └── games/                         # Actual playable mini-game screens
            ├── MiniGameDispatcher.kt      # Routes each mini-game ID to its live Canvas & How-To demo
            ├── CalculationGames.kt        # Math & number mini-games
            ├── MemoryGames.kt             # Sequence, card-flip, & recall mini-games
            ├── JudgmentGames.kt           # Stroop, flick, RPS, & quick-decision mini-games
            └── ObservationGames.kt        # Pattern, gear, reflection, & visual-focus mini-games
```

---

## Audio & Psychology Design Notes

- **Growth-Mindset UX:** No harsh failure labels or punishing energy/hearts timers; losses show constructive strategy tips based on your lowest-scoring round, and AI bots are clearly labeled.
- **Calm Urgency:** No jarring full-screen camera shakes or flashing red borders on timers; How-To guides wait for `"Tap to Start"` so players aren't rushed.
- **Harmonic Adaptive Music:** Both background tracks are synthesized in **C Major** so every pentatonic combo chime (`C5–G6`) harmonizes naturally with the music:
  - **Hub / Menus:** `102 BPM` warm lounge groove (electric piano chords, bass, melody, soft drums).
  - **Active Rounds:** `118 BPM` upbeat arcade-puzzle groove to support steady focus.
- **Accessibility:** Colorblind mode adds distinct geometric shapes (`● ▲ ■ ◆`) onto color tiles, and Sound Effects / Background Music / Haptics each have independent toggles in **Settings** and the **Pause Menu**.

---

## Build, Test & Release Commands

> **Note:** Always run `gradle` directly (`./gradlew` is not used in this container).

```bash
# Run core logic unit tests (puzzles, bot scaling, scoring)
gradle :app:testDebugUnitTest --tests "com.example.ExampleUnitTest"

# Build Debug APK
gradle :app:assembleDebug

# Build Minified & Signed Release APK / AAB (requires keystore env vars)
gradle :app:assembleRelease :app:bundleRelease
```

### Automated GitHub Release (`.github/workflows/android-release.yml`)
Pushing to `main` runs the unit tests automatically. Pushing a version tag like `v1.0.0` also builds and attaches `MindRush-release.apk` and `MindRush-release.aab` to a GitHub Release using these repository secrets:
- `KEYSTORE_BASE64` — Base64-encoded `.jks` upload keystore
- `STORE_PASSWORD` — Keystore password
- `KEY_PASSWORD` — Key password
- `KEY_ALIAS` — Signing key alias (`upload`)
