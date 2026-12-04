# Mind Rush — iOS (SwiftUI + Xcode)

This directory contains the native iOS companion project for **Mind Rush** (`com.mindrush`, v2.1.0), sharing the same 30 mini-game catalog, 25 animal grades, 6-axis cognitive radar, deterministic seeded puzzle generators, de-congested UI proportions, and dual Daylight/Midnight theme system (`System` / `Light` / `Dark`).

## Building Locally on macOS with Xcode

1. Install [XcodeGen](https://github.com/yonaskolb/XcodeGen) (or use the pre-configured GitHub Actions macOS workflow):
   ```bash
   brew install xcodegen
   cd iosApp
   xcodegen generate
   open MindRush.xcodeproj
   ```
2. For Firebase live sync on iOS, download `GoogleService-Info.plist` for bundle ID `com.mindrush` from the Firebase Console (`gen-lang-client-0463299518`) and place it at `iosApp/MindRush/GoogleService-Info.plist` (see `GoogleService-Info.plist.example`).

## Automated Cloud Build (No Mac Required)

Every push to `main` triggers **`.github/workflows/ios-build.yml`** on a GitHub-hosted `macos-15` runner with Xcode pre-installed, producing downloadable **`MindRush-Simulator.app.zip`** and **`MindRush-unsigned.ipa`** artifacts under the GitHub Actions run summary.
