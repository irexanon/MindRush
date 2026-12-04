# Mind Rush — Cloud Login, Live Multiplayer Arena & AdMob Monetization Plan

An expansion of **Mind Rush** transforming the cognitive arcade into a connected multiplayer brain-training platform with Google Sign-In + offline Guest access, real-time cloud match history and profile sync, live head-to-head matchmaking (with an 8-second search window and seamless adaptive bot fallback), a 12-free / 18-locked mini-game catalog with permanent Rewarded Ad unlocks, and pre-game Interstitial Ads powered by the Google AdMob SDK.

### User Review & Critical Decisions

> [!IMPORTANT]
> **Confirmed Product & Architecture Decisions:**
> 1. **Dual-Mode Authentication (Google Sign-In + Offline Guest):** Players can sign in with their Google Account (via Jetpack Credential Manager) to unlock cloud profile sync and Live Multiplayer Matches, or play immediately as an Offline Guest with local storage and upgrade to a Google account at any time from the Profile tab without losing progress.
> 2. **Live Multiplayer Matchmaking (8s Real Player Search → Adaptive Bot Fallback):** Entering the Live Arena places signed-in players into a real-time Firestore matchmaking queue for up to 8 seconds. If another live player is searching, both join a synchronized 3-round room with live score telemetry; if no human opponent is found within 8 seconds, the match seamlessly transitions to an adaptive AI rival tuned to the player's Rank Rating (RP).
> 3. **12 Free + 18 Rewarded-Ad Locked Mini-Games:** Every player starts with 12 unlocked mini-games (2 core games across each of the 6 cognitive categories: Speed, Memory, Judgment, Calculation, Observation, and Logic). The remaining 18 games display a lock badge and a **"Watch Ad to Unlock"** action that permanently unlocks the chosen game locally and in the cloud upon finishing a Rewarded Ad.
> 4. **Production-Ready Google AdMob Integration:** Uses the official Google Mobile Ads SDK (`play-services-ads`) pre-configured with Google's official test App ID and test Interstitial + Rewarded Ad Unit IDs so all ad flows work reliably during testing and can be swapped with live AdMob IDs before store release.

---

### 1. Overview & Core Concept

Mind Rush evolves from a solo cognitive trainer into a competitive, cloud-backed brain arcade while keeping its fast, zero-friction feel:

- **Account & Cloud Continuity:** Players never lose their Rank Points (RP), 6-axis cognitive radar metrics, streak count, match history, or unlocked mini-games when reinstalling or switching devices. Local Room storage acts as an instant offline cache that automatically merges with Firebase Firestore upon Google Sign-In.
- **Live Head-to-Head Arena:** Players compete in 3-round cognitive duels where both rivals play the exact same randomized sequence of unlocked mini-games. Round-by-round scores sync live between matched players, culminating in a trophy/RP adjustment and a detailed match history entry.
- **Fair, Player-Friendly Monetization:**
  - **Pre-Game Interstitial Ad:** Before launching a solo training session or a 3-round arena match, a pre-loaded AdMob Interstitial Ad is displayed. If the device is offline or an ad has not finished pre-loading, gameplay starts immediately with zero blocking delay.
  - **Permanent Rewarded Unlocks:** Tapping any of the 18 locked mini-games opens a sleek preview sheet showing the game's mechanics and cognitive category alongside a **"Watch Ad to Unlock Permanently"** button. Completing the rewarded video immediately unlocks that game forever.

---

### 2. User Experience & Visual Design

Mind Rush preserves its **Tactile Neo-Brutalist Studio** aesthetic—deep obsidian surfaces (`#0D0F17`), crisp elevated cards (`#161926`), high-contrast electric cyan (`#00E5FF`), volt lime (`#C6FF00`), amber gold (`#FFB300`), and coral pulse (`#FF4D6D`) accents—across all new screens and dialogs:

- **Onboarding & Sign-In Gate:**
  - After the interactive warm-up and callsign/avatar setup, players see a dedicated **Account Link Card** with two clear actions:
    1. **Continue with Google** (primary electric-cyan pill button with official Google badge — syncs profile, unlocks Live Arena, backs up unlocked games).
    2. **Play Offline as Guest** (secondary outlined studio button — saves everything locally in Room; displays a one-tap *"Sync with Google"* banner in the Profile & Arena tabs).
- **Practice Lab (12 Free / 18 Locked Catalog):**
  - **Unlocked Cards (12 Default + Any Rewarded Unlocks):** Full vibrant category color accents, personal High Score pill, and immediate **"Play"** access.
  - **Locked Cards (18 Games):** Subtle frosted-slate overlay with an amber-gold **Lock Badge (`LOCKED • WATCH AD`)** in the top corner. Tapping a locked card opens the **Unlock Briefing Sheet**, detailing the game rules and presenting a prominent **"Watch 15s Ad to Unlock Forever"** CTA.
- **Pre-Game Ad Transition:**
  - When a user taps **"Start Session"** or **"Enter Arena"**, a brief *"Preparing Arena..."* transition triggers the pre-loaded AdMob Interstitial Ad. As soon as the user dismisses the ad (or immediately if no ad is ready), the 3-2-1 countdown begins.
- **Live Matchmaking Radar & Battle HUD:**
  - **8-Second Live Search Radar:** Animated pulsing radar ring displaying *"Scanning for Live Rival (00:08)..."* with the player's callsign and RP badge on the left and a scanning slot on the right.
  - **Match Found Banner:** Locks in either the matched real player's callsign, avatar, and RP from Firestore—or smoothly locks in a named adaptive rival—followed by the 3-round game lineup reveal.
  - **In-Match Live Score Bar:** Top split HUD showing `YOU` vs. `OPPONENT` live points and round winner pips (`R1 • R2 • R3`) updated in real time as each round concludes.
- **Cloud Match History Feed (Profile & Arena Tabs):**
  - A chronological **Recent Battles & Training Log** list showing opponent name, match mode (`LIVE PVP`, `ARENA BOT`, or `SOLO LAB`), per-round breakdown, final score (`e.g., 1,420 - 1,180`), RP delta (`+24 RP`), and timestamp.

---

### 3. Key Product Decisions & Trade-Offs

- **Local-First + Cloud-Merge Strategy:**
  - *Decision:* Keep the local Room database active alongside Firestore rather than requiring an internet connection to open the app.
  - *Rationale:* Players can enjoy solo practice offline or in Guest mode immediately. When signed in with Google, a unified sync coordinator merges local high scores, unlocked game IDs (union of local + cloud unlocks), and match history entries with Firestore so progress is never lost.
- **Deterministic 8-Second Matchmaking Window:**
  - *Decision:* Cap real-player Firestore queue polling/listening at exactly 8 seconds before falling back to an adaptive bot.
  - *Rationale:* Keeps matchmaking exciting and snappy even during off-peak hours while delivering genuine real-time PvP whenever two players search concurrently.
- **Non-Blocking Pre-Game Interstitials:**
  - *Decision:* Pre-warm Interstitial and Rewarded ads in the background on app launch and after each ad dismissal; never block entry into a game if an ad fails to load.
  - *Rationale:* Prevents network hiccups or ad-inventory timeouts from freezing the game loop, ensuring high retention and Google Play policy compliance.

---

### 4. Technical Architecture & Data Strategy (Technical Reference)

```
┌─────────────────────────────────────────────────────────────────────────┐
│                       UI Layer (Jetpack Compose)                        │
│  ┌──────────────────┐  ┌─────────────────────┐  ┌────────────────────┐  │
│  │ Auth & Profile   │  │ Practice Lab &      │  │ Live Arena &       │  │
│  │ (Google / Guest) │  │ Rewarded Unlock UI  │  │ Match History Feed │  │
│  └────────┬─────────┘  └──────────┬──────────┘  └─────────┬──────────┘  │
└───────────┼───────────────────────┼───────────────────────┼─────────────┘
            │                       │                       │
            ▼                       ▼                       ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                Coordinator & Service Layer (ViewModels)                 │
│  ┌──────────────────┐  ┌─────────────────────┐  ┌────────────────────┐  │
│  │ AuthManager      │  │ AdMobController     │  │ LiveMatchmaking    │  │
│  │ (CredentialMgr + │  │ (Interstitial &     │  │ Engine (8s Queue + │  │
│  │  FirebaseAuth)   │  │  Rewarded Preload)  │  │  Bot Fallback)     │  │
│  └────────┬─────────┘  └─────────────────────┘  └─────────┬──────────┘  │
└───────────┼───────────────────────────────────────────────┼─────────────┘
            │                                               │
            ▼                                               ▼
┌───────────────────────────────────┐   ┌─────────────────────────────────┐
│   Local Persistence (Room + DS)   │   │   Cloud Backend (Firestore)     │
│  • Local Profile & Cognitive Axes │◄─►│  • /users/{uid} (Profile &      │
│  • Unlocked Game IDs (12 + Ads)   │   │    Unlocked Games Set)          │
│  • Offline Match & Game History   │   │  • /users/{uid}/history/{id}    │
│                                   │   │  • /live_matches/{matchId}      │
└───────────────────────────────────┘   └─────────────────────────────────┘
```

#### A. Authentication & Cloud Data Model (Firebase Auth + Firestore)
- **Authentication (`CredentialManager` + `FirebaseAuth`):**
  - Interactive sign-in uses `GetSignInWithGoogleOption` with the project's Web Client ID (`R.string.default_web_client_id`) to obtain a Google ID token and authenticate with `FirebaseAuth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))`.
- **Firestore Schema & Security Rules:**
  - **`/users/{userId}`**: Stores `callsign`, `avatarIndex`, `rankPoints`, `gamesPlayed`, `wins`, `currentStreak`, `cognitiveScores` (Speed, Memory, Judgment, Calculation, Observation, Logic), `unlockedGameIds` (list of unlocked game IDs), and `updatedAt`. Restricted to `request.auth.uid == userId` for writes, authenticated read for opponent profile display.
  - **`/users/{userId}/history/{entryId}`**: Stores individual solo and multiplayer game history entries (`matchId`, `mode`, `opponentName`, `playerScore`, `opponentScore`, `rpDelta`, `won`, `gameIds`, `roundScores`, `timestamp`). Strictly owner-only read/write (`request.auth.uid == userId`).
  - **`/live_matches/{matchId}`**: Real-time matchmaking room containing `status` (`"waiting"`, `"active"`, `"completed"`), `hostUid`, `hostName`, `hostAvatar`, `hostRp`, `guestUid`, `guestName`, `guestAvatar`, `guestRp`, `gameIds` (3 selected mini-games), `hostRoundScores` (list of 3 ints), `guestRoundScores` (list of 3 ints), and `createdAt`. Any authenticated player can query `"waiting"` rooms or join as `guestUid`; only room participants (`hostUid` or `guestUid`) can update their respective round scores.

#### B. 12 Free / 18 Locked Mini-Games & AdMob Lifecycle
- **Default Unlocked Games (12 total — 2 per category):**
  - First 2 mini-games in each of the 6 cognitive categories are unlocked out of the box (`isDefaultUnlocked = true`).
  - The remaining 18 mini-games require user presence in `unlockedGameIds` (persisted in both DataStore/Room and `/users/{userId}.unlockedGameIds`).
- **AdMob Controller (`play-services-ads`):**
  - Configured in `AndroidManifest.xml` with the standard AdMob App ID meta-data (`ca-app-pub-3940256099942544~3347511713`) and initialized via `MobileAds.initialize(context)`.
  - **Pre-Game Interstitial (`ca-app-pub-3940256099942544/1033173712`):** Pre-loaded asynchronously. `showPreGameInterstitial(activity, onProceed)` displays the ad if loaded and invokes `onProceed()` inside `onAdDismissedFullScreenContent` / `onAdFailedToShowFullScreenContent` (or immediately if no ad is cached).
  - **Rewarded Unlock Ad (`ca-app-pub-3940256099942544/5224354917`):** Pre-loaded asynchronously. `showRewardedUnlockAd(activity, gameId, onUnlocked, onFailed)` triggers the rewarded video and grants the permanent unlock inside `OnUserEarnedRewardListener`, immediately syncing the newly unlocked `gameId` to local storage and Firestore.
