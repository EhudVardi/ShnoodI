# ShnoodI

A 2D billiards-style Android game with three unique game modes, elastic collision physics, and OpenGL ES 2.0 rendering.

Originally written a decade ago as an Eclipse/ADT project, fully migrated to the modern Gradle toolchain in 2025.

---

## Game Modes

| Mode | Objective | Collision Rule |
|---|---|---|
| **Single** | Eliminate all opponent balls before they eliminate yours | Health-based: hitting an opponent's ball damages it; your own ball loses health when hit |
| **Multi** | Be the last player with a unique colour on the table | Same-colour balls merge; different-colour balls swap colour |
| **ShnoodI** | Same end condition as Multi, but every collision changes all involved balls' colour and reduces health | Most chaotic — colour and health flux every shot |

## Features

- Continuous collision detection (quadratic CCD) for ball-ball, ball-wall, and ball-corner interactions
- Elastic momentum exchange with per-ball mass
- Friction model with stationarity culling (stationary balls skipped entirely)
- Sprite atlas rendering — all game sprites packed into one GPU texture to minimise bind overhead
- BFF binary bitmap font renderer for in-game HUD and menus
- Layered UI system (game controls → menu tree → always-on-top button)
- SoundPool audio with three pooled sound effects
- Scales to any resolution via a reference-surface scaling ratio (designed at 800×480)
- Tested on Samsung S22 Ultra (120 Hz, 1440p)

---

## Requirements

| Tool | Version |
|---|---|
| Android Studio / JDK | 17 |
| Android Gradle Plugin | 8.5.2 |
| Gradle wrapper | 8.7 |
| Min Android SDK | 26 (Android 8.0) |
| Target / Compile SDK | 34 |
| OpenGL ES | 2.0 (required feature) |

---

## Building

```bash
# Debug APK
./gradlew assembleDebug

# Install to connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Run unit tests
./gradlew test
```

A `dev.py` helper script is included at the repo root for common one-liner tasks (build, install, logcat, etc.) when using VSCode without a full Android Studio environment.

---

## Texture Atlas

Game sprites are pre-packed into a single `texture_atlas.png`. If you add or resize source textures, regenerate it:

```bash
pip install pillow
python scripts/build_atlas.py
```

The script prints updated UV constants to paste into `TextureAtlas.java`. Commit the new PNG and updated constants together.

---

## Architecture

```
com.shnoodi.game
├── common/              Shared models, geometry, events, constants
│   ├── gameobjects/     Ball, BallPhysics, Wall, Pot, Table, Player, TurnQueue
│   ├── geometry/        Vector2d, Rectangle, Surface2D
│   ├── events/          Generic EventBus<L,E>, all event/listener types
│   ├── enums/           GameState, GameMode, BallState, BallType
│   └── constants/       Values (physics constants, reference resolution)
├── logic/               Game simulation (no Android dependencies)
│   ├── ShnoodIGame      State machine + frame loop coordinator
│   ├── ShnoodIPhysics   Static CCD math (ball↔ball, ball↔wall, ball↔corner)
│   ├── ShnoodIFactory   World initialisation (walls, pots, balls, players)
│   └── *ModeStrategy    Strategy pattern: Single / Multi / ShnoodI rules
├── presentationlogic/   GLES rendering + input (Android-dependent)
│   ├── gles/            ShaderProgram, ShnoodIHandlerGLES, TextureAtlas, TexFont
│   ├── uielements/      UILayer tree, GameControllerButton variants, GameDrawer
│   ├── ShnoodiGameRenderer    Scene graph + layer draw order
│   ├── ShnoodiGameAnimator    Frame timing (60 fps gate + always-render)
│   └── ShnoodiGameControllerListener  Touch input routing
└── presentation/        Android Activities + GLSurfaceView
```

Each layer depends only on layers to its left — `logic` has zero Android imports; `common` has zero game imports.

---

## Project History

- **2015 (approx.)** — Original Eclipse/ADT project, fixed 800×480 coordinate space, GLES 1.x fixed-function pipeline
- **2025 M1** — Migrated to Gradle 8, renamed package `com.shnoodi.game`, APK builds and runs
- **2025 M2** — Dead-code purge, resolution-agnostic scaling, CCD micro-optimisations
- **2025 M3** — GLES 2.0 shader migration (vertex/fragment shaders, MVP matrix, VBOs)
- **2025 M4** — Strategy pattern for game modes, generic EventBus, BallPhysics split
- **2025 M5** — Texture atlas, stationarity pruning, ITouchController interface, render loop ghost-fix
