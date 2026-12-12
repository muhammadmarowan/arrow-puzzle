# Arrow Puzzle Architecture

## High-Level Layers

Arrow Puzzle is structured around a strict unidirectional data-flow architecture with complete separation between the pure Kotlin puzzle engine, local offline persistence, procedural audio/haptics, and Jetpack Compose UI.

```text
app/src/main/kotlin/com/arrowpuzzle/offline/
├── MainActivity.kt                  # Edge-to-edge host activity & lifecycle hooks
├── engine/                          # Pure Kotlin (zero Android dependencies)
│   ├── GridModels.kt                # GridCell, Direction, ArrowPiece, BoardShape, PuzzleLevel
│   ├── DeterministicRng.kt          # Platform-independent SplitMix64 PRNG
│   ├── BoardShapeGenerator.kt       # 17 procedural silhouettes + connected mask normalization
│   ├── PuzzleSolver.kt              # Dependency-graph peeling solver, hint ranker, difficulty scorer
│   ├── PuzzleGenerator.kt           # Acyclic constructive packing + solver-verified generator
│   └── GameStateMachine.kt          # Immutable gameplay state, undo stack, scoring, snapshot serialization
├── data/                            # 100% offline local storage
│   ├── GameSettings.kt              # Theme, language, user settings, stats & record models
│   ├── SettingsStore.kt             # Jetpack DataStore Preferences
│   ├── GameDatabase.kt              # Local SQLite (WAL mode) for progress, daily streaks, active snapshot
│   └── GameRepository.kt            # Repository abstraction (enables fast unit testing with fakes)
├── audio/
│   └── SoundEngine.kt               # Procedural PCM WAV SoundPool SFX + ambient AudioTrack loop + haptics
└── ui/
    ├── AppViewModel.kt              # Reactive StateFlow controller, timer, auto-save, navigation stack
    ├── ArrowPuzzleApp.kt            # Root Compose router, BackHandler, theme & localization provider
    ├── board/PuzzleBoardCanvas.kt   # Custom Compose Canvas board renderer & smooth exit/shake animations
    ├── components/                  # Tactile Stitch buttons, cards, top bars, switches
    ├── i18n/Strings.kt              # Multi-language strings (EN, BN, ES, FR, DE)
    ├── theme/                       # Color tokens, bundled Red Hat / Instrument Sans typography, Light/Dark/Blue themes
    └── screens/                     # All 15 screens & modal overlays
```

## Procedural Unlimited Level Generation

1. **Deterministic Seeding**: `DeterministicRng.seedForLevel(n)` and `DeterministicRng.seedForDaily(epochDay)` hash the level number or calendar day via a 64-bit `SplitMix64` generator. Any level regenerates identically without storing static level tables.
2. **Board Shape Masking (`BoardShapeGenerator`)**: Selects and transforms one of 17 silhouettes (`Square`, `Wide`, `Tall`, `Diamond`, `Plus`, `Cross`, `L-Shape`, `T-Shape`, `Arch`, `Bridge`, `Ring`, `Spiral`, `Octagon`, `Heart`, `Chevron`, `Staircase`, `Irregular Polygon`). Masks are flood-fill verified for single connectivity and normalized to tight bounding boxes.
3. **Cycle-Free Arrow Packing (`PuzzleGenerator`)**:
   - Each arrow occupies an ordered list of orthogonally adjacent cells `[tail, ..., head]` with optional 90-degree bends (`L`, `S`, `U` paths).
   - Arrow `A` depends on arrow `B` if `B` occupies any cell strictly ahead of `A.head` along `A.direction`.
   - Before placing each candidate arrow, an exact reachability check on the incremental dependency graph verifies that no cycle or self-block is introduced.
   - Multi-candidate scoring selects boards with strong dependency depth, silhouette coverage, and curve variety matching the target difficulty tier (`Easy`, `Medium`, `Hard`, `Expert`, `Master`).
4. **Independent Verification (`PuzzleSolver`)**: Every generated level passes Kahn's iterative topological peeling solver to guarantee 100% solvability.

## Offline-First Guarantees

- **Manifest Permissions**: Requests only `android.permission.VIBRATE` (zero `INTERNET` or `ACCESS_NETWORK_STATE`).
- **Assets**: All fonts (`Red Hat Text`, `Instrument Sans`, `Red Hat Mono`), icons, and synthesized audio waveforms are bundled or generated locally.
- **Recovery**: In-progress board state is serialized as `SavedGameSnapshot` JSON into SQLite on every move, undo, hint, and `onPause`, enabling instant recovery across process death or app restart.
