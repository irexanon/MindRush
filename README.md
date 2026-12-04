# Mind Rush (Android Brain Arena · v2.0)

**Mind Rush** is an Android cognitive training and 1v1 brain-battle game built with **Kotlin** and **Jetpack Compose**.  
Players test their **Speed, Judgment, Calculation, Accuracy, Observation, and Memory** across **50 fast-paced 20-second mini-games**, compete in **1v1 Live Matches** or **Guest Practice Mode**, and climb **25 Animal Ranks** (from **Sparrow** to **Phoenix**).

---

## What's New in v2.0

- **50 Playable Mini-Games:** Expanded from 30 to 50 distinct mini-games (`originalId` 0–50), each with custom vector Canvas artwork and an interactive How-To-Play demo.
- **Google Sign-In & Guest Practice Mode:**
  - **Signed-In Players** get cloud-synced profile stats, personal high scores, match history, and access to **1v1 Live Matches**.
  - **Guest Players** enter **Practice Mode** immediately with 1-tap Google Sign-In upgrade prompts in the Dashboard, Profile, and Live Match card.
- **Live 1v1 Matchmaking:** Real-time Firestore matchmaking searches for an online opponent for 8 seconds with adaptive rival pairing if no live player joins in time.
- **Rewarded Ad Unlocks & Pre-Game Interstitials (Google AdMob):**
  - **12 starter mini-games** are unlocked free out of the box (2 per skill axis).
  - **38 mini-games** unlock locally on the device via Google AdMob Rewarded Video (`onUserEarnedReward`), persisting until the app is reinstalled.
- **Google Play In-App Updates:** Built-in Flexible & Immediate Play Store update detection with custom Mind Rush update/restart dialogs (`PlayUpdateManager` + `PlayUpdatePopups`).

---

## Tech Stack & Architecture

| Layer | Technology / Version | Purpose |
|---|---|---|
| **Language** | Kotlin `2.4.21` (Java `11` bytecode) | App logic, ViewModels, Compose UI, and game engines |
| **Android SDK** | `minSdk 24` · `targetSdk 36` · `compileSdk 36.1` | Supports Android 7.0 through Android 16 |
| **Build Tool** | Android Gradle Plugin `9.1.1` · Gradle `9.3.1` | Builds, R8-minifies, and bundles APK/AAB outputs |
| **UI Framework** | Jetpack Compose (BOM `2024.09.00`) + Material 3 | Screens, tactile 3D controls, charts, and Canvas mini-games |
| **Auth & Cloud** | Firebase Auth + Firestore + Jetpack Credential Manager | Google Sign-In, cloud profile/history sync, and Live 1v1 rooms |
| **Local Storage** | Room `2.7.0` + KSP `2.3.5` + `SharedPreferences` | Local game unlocks, offline cache, daily streaks, and audio settings |
| **Monetization** | Google Mobile Ads SDK (`play-services-ads 23.6.0`) | Pre-game Interstitials & Rewarded Video game unlocks |
| **Updates** | Google Play App Update (`play:app-update-ktx 2.1.0`) | In-app Play Store update prompts & background download install |
| **Audio Engine** | Android `SoundPool` + `MediaPlayer` + Custom PCM Synth | Procedural marimba SFX & looping Hub/Gameplay C-Major music |
| **Testing** | JUnit `4.13.2` · Robolectric `4.16.1` · Coroutines Test | Verifies 50-game catalog, puzzles, scoring, and rival scaling |

### MVVM Data Flow

1. **UI Screens (`ui/screens/`)** observe reactive `StateFlow` streams from `MindRushViewModel`.
2. **`MindRushViewModel`** coordinates match timers, live matchmaking state, AdMob gates, and sound effects.
3. **`MindRushRepository` + `MindRushCloudManager`** persist stats, history, and local device unlocks in **Room**, syncing signed-in progress & 1v1 rooms with **Firebase Firestore**.
4. **`MiniGameStageDispatcher`** renders the active mini-game board and streams `(isCorrect, reactionTimeMs)` into `ScoringEngine`.

---

## Project Folder Map

```text
app/src/main/java/me/mindrush/
├── MainActivity.kt                  # Edge-to-edge host, lifecycle pause, AdMob & Play Update init
│
├── model/
│   ├── MindRushModels.kt            # 50-game catalog, 12 starter IDs, 6 axes, 25 Animal Grades, ScoringEngine
│   └── MiniGamePuzzles.kt           # Deterministic puzzle generators for mini-games
│
├── data/
│   ├── MindRushRepository.kt        # Local XP, rank progression, battle history, and device-local unlocks
│   ├── local/MindRushDatabase.kt    # Room database schema (profile, game_records, daily_activity, history)
│   └── cloud/MindRushCloudManager.kt# Google Sign-In (CredentialManager), Firestore sync, & 1v1 Live rooms
│
└── ui/
    ├── ads/AdMobManager.kt          # Google AdMob Interstitial & on-demand Rewarded Ad controller
    ├── updates/                     # Google Play In-App Updates controller + studio update dialogs
    ├── viewmodel/MindRushViewModel.kt
    ├── audio/                       # Procedural SoundPool SFX + MediaPlayer WAV synth loops
    ├── theme/Theme.kt               # Colors, gradients, typography, and Material 3 theme
    ├── components/                  # Custom Canvas artwork (MiniGameArtworks + Extra), HUDs, radar chart
    └── screens/
        ├── SplashAndOnboardingScreens.kt # Splash, onboarding slides, & Google/Guest sign-in sheet
        ├── MindRushHubScreens.kt         # Home, Training (50 games), Profile tabs + adaptive NavigationRail
        ├── GameDetailBriefingScreen.kt   # Game stats, Watch Ad to Unlock CTA, & Live Match gating
        ├── BattleSessionScreen.kt        # Matchmaking ("Finding Opponent"), active rounds, & results
        ├── ProfileTabScreen.kt           # Account status badge, grade progress, & quick navigation
        ├── RedesignSubScreens.kt         # Radar, Animal Grades, Insights, Match History, Custom Mix, Settings
        └── games/                        # All 50 playable mini-game boards + MiniGameDispatcher
```

---

## Play Store Production Checklist

### 1. Replace AdMob Test IDs with Live IDs
Before publishing to Google Play, swap the official Google test IDs in two places:
- **AdMob App ID** in `app/src/main/AndroidManifest.xml` (`com.google.android.gms.ads.APPLICATION_ID`)
- **Ad Unit IDs** in `app/src/main/java/me/mindrush/ui/ads/AdMobManager.kt`:
  - `INTERSTITIAL_AD_UNIT_ID`
  - `REWARDED_AD_UNIT_ID`

### 2. Firebase Firestore Rules
Deploy `firestore.rules` to your Firebase project so authenticated user profiles, match history, and `live_matches` rooms remain protected by zero-trust ownership rules.

---

## Build, Test & Automated Release

> **Note:** Use `gradle` directly in this environment.

```bash
# Run unit tests (50-game catalog, puzzles, bot scaling, scoring)
gradle :app:testDebugUnitTest --tests "com.example.ExampleUnitTest"

# Build Debug APK
gradle :app:assembleDebug

# Build Minified & Signed Release APK / AAB (requires keystore env vars)
gradle :app:assembleRelease :app:bundleRelease
```

### Automated GitHub Release (`.github/workflows/android-release.yml`)
1. Increment `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Push changes to `main` to run CI unit tests automatically.
3. Push a version tag such as `v2.0.0` to build and publish `MindRush-release.apk` and `MindRush-release.aab` to GitHub Releases using these repository secrets:
   - `KEYSTORE_BASE64` — Base64-encoded `.jks` upload keystore
   - `STORE_PASSWORD` — Keystore password
   - `KEY_PASSWORD` — Key password
   - *(Key alias in `app/build.gradle.kts` is configured as `upload`)*
