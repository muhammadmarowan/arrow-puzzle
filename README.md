# Arrow Puzzle

A complete, production-quality, **100% offline** Android logic puzzle game built with **Kotlin** and **Jetpack Compose**.

Tap directional arrows with clear paths to slide them off sculpted puzzle boards. Every level is generated deterministically on-device with guaranteed solvability, evolving board silhouettes, smooth animations, procedural audio, and zero ads or network dependencies.

## Key Features

- **Unlimited Procedural Levels**: Deterministic `SplitMix64` generator creates endless solvable levels from Level 1 to infinity—regenerating any level identically offline from its level number.
- **17 Changing Board Silhouettes**: Progresses through Square, Wide, Tall, Diamond, Plus, Cross, L-Shape, T-Shape, Arch (U-Shape), Bridge (H-Shape), Hollow Ring, Spiral, Octagon, Heart, Chevron, Staircase, and procedural Irregular Polygon boards.
- **Multi-Segment Curved Arrows & Guaranteed Solvability**: Straight, L-bend, S-bend, and U-bend arrows packed with exact cycle-free dependency validation and verified by a topological peeling solver.
- **Daily Challenge & Streak Tracking**: Deterministic daily puzzle keyed to the device's local calendar date with a 7-day weekly completion strip and streak counter.
- **Smart Hint & Undo System**: Offline solver selects the highest-impact unblocked arrow, previews it with an amber halo on the Smart Hint screen, and pulses it directly on the board. Hints automatically recharge as you complete levels.
- **3 Built-in Visual Themes**: Crisp Light (white & navy), Dark (deep midnight navy), and Blue (soft sky blue canvas), paired with bundled offline **Red Hat Text**, **Instrument Sans**, and **Red Hat Mono** typography.
- **5 Languages**: Instant in-app switching between English, বাংলা (Bengali), Español, Français, and Deutsch.
- **Procedural Offline Audio & Haptics**: Synthesized `SoundPool` sound effects, optional calm ambient pentatonic loop, and haptic vibration—each independently toggleable in Settings.
- **Strictly Offline & Private**: Zero `INTERNET` permission, zero ads, zero login, zero tracking. Progress, statistics, and active mid-level snapshots persist locally in SQLite + Jetpack DataStore.

## Supported Android Versions

- **Minimum SDK**: Android 8.0 (API 26)
- **Target / Compile SDK**: Android 17 (API 37)
- Supports Android 8 through Android 17 across phones, foldables, and tablets.

## Screens Included

1. Splash Screen
2. Home Screen (live procedural silhouette preview of current level)
3. Gameplay Screen (interactive Compose Canvas board, 3 lives, progress bar, timer, Hint, Undo, Restart)
4. Pause Overlay
5. Level Complete Screen (3-star rating, score, moves, time)
6. Game Over Screen (Retry, Restart Level, Home)
7. Level Selection Screen (infinite 20-level packs with star badges)
8. Daily Challenge Screen
9. Statistics Screen (milestone ring, best score, pack progress)
10. Settings Screen (Sound, Vibration, Music, Theme, Language, How to Play, Privacy Policy, About)
11. How to Play Screen
12. Smart Hint Screen
13. Theme Selection Screen
14. About Game Screen
15. Exit Confirmation Dialog

## Build & Installation Instructions

### Prerequisites

- Android Studio (latest stable) or JDK 17–21 + Android SDK (API 37)

### Build Commands

```bash
# Run full unit test suite (including 1,872+ procedural level solvability checks)
./gradlew testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug

# Build Release APK (minified & resource-shrunk)
./gradlew assembleRelease

# Build Release Android App Bundle (AAB for Google Play)
./gradlew bundleRelease
```

### Release Signing (Optional for Play Store)

Create a local `keystore.properties` file in the project root (ignored by Git):

```properties
storeFile=/absolute/path/to/release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_KEY_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```

If `keystore.properties` is absent, release builds fall back to the local debug signing configuration so anyone can build and test locally.

### Install APK via ADB

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Architecture

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for full details on the procedural generator, cycle-free dependency solver, persistence schema, and UI structure.

## License

Licensed under the [MIT License](LICENSE).
