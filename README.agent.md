# ShnoodI — Agent Architecture Reference (Root)

Quick-reference for the overall project. See per-package README.agent.md files for details.

## Repo Layout

```
app/src/main/java/com/shnoodi/game/
├── common/              Shared models, geometry, events, constants  → README.agent.md
├── logic/               Game simulation (zero Android deps)         → README.agent.md
├── presentationlogic/   GLES rendering + input                      → README.agent.md
│   └── gles/            Shaders, atlas, font                        → README.agent.md
└── presentation/        Android Activities + GLSurfaceView          → README.agent.md
scripts/                 Dev utilities (atlas builder, dev.py)       → README.agent.md
```

Find all agent docs: `Glob("**/README.agent.md")`

## Build

```bash
./gradlew assembleDebug
./gradlew test
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb logcat -s GLSurfaceView:V   # expect "EGLContext created, client version 2"
```

Config: namespace `com.shnoodi.game`, minSdk 26, compileSdk 34, JDK 17, AGP 8.5.2.

## Frame Execution Order

```
GLSurfaceView.onDrawFrame(GL10)              ← called at display refresh rate (120 Hz on S22 Ultra)
  ShnoodiGameAnimator.gameMainLoop_syncToOneFrame()
    if elapsed ≥ 1/60s:                      ← physics gate
      ShnoodIGame.DoSingleGameFrameLoop()    ← state machine → CCD → integrate → mode logic
      controllersGameMainLoopResponse()      ← update UI state
    gameRenderer.renderScene()               ← ALWAYS runs (prevents ghost artifacts on 120 Hz)
```

**Invariant:** `renderScene` must run every `onDrawFrame` call. If it is inside the physics gate, undefined back-buffer content causes ghost/jitter on 120 Hz displays.

## Resolution Scaling

All game-world coordinates authored at 800×480 (`Values.referenceSurfaceSize`). At surface-create time:

```java
double avgRatio = (surfaceW / 800.0 + surfaceH / 480.0) / 2.0;
Values.cueSpeedHintLength = (float)(67f * avgRatio);
// ShnoodIFactory multiplies every wall vertex, pot location, ball position, radius by surfaceSize/referenceSurfaceSize
```

## Milestone History

| Milestone | Summary |
|---|---|
| M1 | Eclipse→Gradle migration, package rename, APK builds |
| M2 | Dead-code purge, resolution scaling, CCD micro-opts |
| M3 | GLES 2.0 shaders (vertex/fragment, MVP matrix, VBOs) |
| M4 | Strategy pattern, generic EventBus, BallPhysics split |
| M5 | Texture atlas, stationarity pruning, ITouchController, render-loop ghost fix |
