<div align="center">

<img src="app/src/main/res/drawable-nodpi/ic_app_logo.png" alt="Arrow Puzzle Official Logo" width="168" height="168" style="border-radius: 32px;" />

# Arrow Puzzle

**A complete, tactile, 100% offline procedural logic-labyrinth puzzle game for Android.**  
Built natively with **Kotlin** & **Jetpack Compose** — zero ads, zero subscriptions, zero trackers, unlimited levels.

<p>
  <a href="https://github.com/muhammadmarowan/arrow-puzzle-offline/releases/latest">
    <img src="https://img.shields.io/badge/Release-v1.0.0-2582FF?style=for-the-badge&logo=android&logoColor=white" alt="Release v1.0.0" />
  </a>
  <img src="https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-10B981?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Android-8.0%20--%2017%20(API%2026--37)-0EA5E9?style=for-the-badge" alt="Android 8-17" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-F59E0B?style=for-the-badge" alt="MIT License" />
  </a>
</p>

<p>
  <a href="https://github.com/muhammadmarowan/arrow-puzzle-offline/releases/download/v1.0.0/ArrowPuzzle-v1.0.0-release.apk">
    <img src="https://img.shields.io/badge/%E2%AC%87%20Download%20Official%20APK-ArrowPuzzle--v1.0.0--release.apk-166FE5?style=for-the-badge&logo=github&logoColor=white" alt="Download Official APK" />
  </a>
</p>

</div>

---

## Overview

**Arrow Puzzle** challenges your spatial reasoning on sculpted grid silhouettes filled with interlocking straight, L-bent, C-wrapped, and U-hooked directional arrows. Tap any arrow whose forward exit path is clear to watch it uncoil around every 90° bend and zip off the board at 60/120 Hz. Every puzzle is procedurally generated on-device with **100% mathematical solvability**, dynamically mixing relaxing breathers and intricate multi-layered brainteasers across **unlimited levels**.

---

## Key Highlights

| Feature | Details |
| :--- | :--- |
| **Unlimited Procedural Levels** | Deterministic `SplitMix64` Onion-Peeling generator constructs endless unique puzzles offline — regenerating any level identically from its seed/number with zero fixed level cap. |
| **64 Sculpted Board Designs** | Dynamically mixes multi-panel & organic pixel-art silhouettes (**Gift Box, Quad Maze, Paw Print, Palace, Cottage, Train, Guitar, Octopus, Lion, Dragonfly, Teapot, Cake, Balloon, Snowflake, Hourglass, Crest, Fish, Puppy, Butterfly, Cat, Bird, Turtle, Owl, Rabbit, Elephant, Swan, Dolphin, Crab, Penguin, Snail, Flower, Apple, Mushroom, Tree, Rocket, Umbrella, Sailboat, Castle, Anchor, Trophy, Crown, Bell, Key, Crescent Moon, Round Circle, Star, Heart**) with geometric labyrinths. |
| **Smart 5-Tier Difficulty** | Honest workload-based difficulty engine evaluates arrow count, active cell density, and dependency depth across **Easy**, **Normal**, **Hard**, **Expert**, and **Super Hard** (`95–135+` arrow labyrinths). |
| **24 Animated Celebrations & Auto-Next** | Solving a board triggers one of 24 live 60/120fps vector emoji & medallion celebrations with custom particle fireworks (`Perfect!`, `Brilliant!`, `Genius!`, `Masterpiece!`, `Extraordinary!`, `Mind-Blowing!`, `200 IQ!`, `Supreme!`, etc.) before seamlessly advancing to the next puzzle. |
| **Daily Challenges & Live Progress Ring** | Authentic today-only Daily Challenge rules with concentric partial-completion progress rings on both the *Main* card and *Daily* calendar when resuming mid-puzzle. |
| **Smart Solver Hint System** | Exact topological dependency-graph solver highlights the highest-impact unblocked arrow that unlocks the most inner paths. Hints recharge automatically as you clear levels. |
| **Pro Light & Dark Themes** | High-contrast **Light** (Alabaster & Deep Navy) and **Dark** (Obsidian Midnight & Electric Blue) themes with flash-free transitions and adaptive status/navigation bar contrast. |
| **Offline Audio & Tactile Haptics** | 100% procedural PCM audio synthesizer with distinct crystal UI-exploration taps, marimba-glide arrow clears, harmonic victory fanfares, and reliable puzzle-solving haptic feedback. |
| **5 Built-in Languages** | Instant in-app switching across **English**, **বাংলা (Bengali)**, **Español**, **Français**, and **Deutsch**. |
| **Official Update Checker** | Optional user-initiated **Check for Updates** in the *Me* tab inspects official non-prerelease GitHub Releases while keeping gameplay 100% offline. |

---

## Tech Stack & Architecture

- **Language & UI:** 100% Kotlin + Jetpack Compose (`Canvas` custom 60/120Hz board renderer with pinch-to-zoom & pan)
- **Puzzle Engine (`engine/`):**
  - `BoardShapeGenerator` — 48 connected, leaf-pruned geometric & organic silhouettes across dynamic grid scales (`5×5` to `18×18`)
  - `PuzzleGenerator` — Fast array-backed Onion-Peeling constructive packer (`< 1 ms` per board)
  - `PuzzleSolver` — Exact Kahn topological dependency-wave solver, cycle detector, smart hint selector, and calibrated difficulty scorer
  - `GameStateMachine` — Immutable state reducer with snapshot serialization for instant session recovery
- **Local Persistence (`data/`):** SQLite (`GameDatabase`) for per-level & daily records + Jetpack `DataStore` (`SettingsStore`) for user preferences and mid-puzzle save states
- **Audio & Haptics (`audio/`):** Zero-asset procedural WAV synthesizer (`SoundPool`) + cross-OEM `VibrationEffect` engine
- **Compatibility:** Android 8.0 (`minSdk 26`) through Android 17 (`targetSdk 37` / `compileSdk 37`), signed with APK Signature Scheme **v2 + v3**

For deep technical details, see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## Build & Verify From Source

### Prerequisites
- **JDK 17 or 21**
- **Android SDK** (`compileSdk 37`, `build-tools 37.0.0`)

### Commands

```bash
# 1. Run unit tests (verifies 1,500+ procedural levels across all 48 shapes + 365 daily challenges)
./gradlew testDebugUnitTest

# 2. Build Debug APK
./gradlew assembleDebug

# 3. Build optimized Release APK
./gradlew assembleRelease

# 4. Install onto a connected Android device
adb install -r app/build/outputs/apk/release/app-release.apk
```

### Optional Release Signing
Create a gitignored `keystore.properties` file in the repository root:

```properties
storeFile=/absolute/path/to/release-keystore.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_KEY_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```
*(When `keystore.properties` is omitted, Gradle automatically falls back to local debug signing so anyone can clone and build immediately.)*

---

## Developer

Developed & maintained by **[Muhammad Marowan](https://github.com/muhammadmarowan)**.

## License

Released under the [MIT License](LICENSE).
