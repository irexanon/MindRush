# MindRush

**MindRush** is an offline-first Android brain-training game built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Room**.

## Features
- **30 Brain Mini-Games** across 6 skill areas: Calculation, Memory, Judgment, Observation, Speed, and Accuracy.
- **3-Round 1v1 Matches & Practice Mode** with smart bot rivals, live Tug-of-War HUD, and Rank-Up Tests across **25 Animal Ranks**.
- **Colorblind Mode & Sound Controls** accessible from Onboarding, Settings, and the in-game Pause menu.
- **100% Offline Local Storage** via Room database (scores, 6-axis skill chart, weekly activity, match history).

## Tech Stack
- Kotlin + Jetpack Compose + Material Design 3
- Room Persistence + Coroutines / StateFlow
- Procedural PCM Audio Engine (`AudioTrack`)
- Gradle Kotlin DSL + Version Catalog (`gradle/libs.versions.toml`)

## CI/CD & Signing Secrets
Release builds in `.github/workflows/android-release.yml` use the following GitHub Actions Secrets:
- `KEYSTORE_BASE64` — Base64-encoded release `.jks` keystore (`upload` alias)
- `STORE_PASSWORD` — Keystore password
- `KEY_PASSWORD` — Key password
- `KEY_ALIAS` — Key alias (`upload`)
