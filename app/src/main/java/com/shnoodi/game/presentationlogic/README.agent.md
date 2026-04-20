# presentationlogic — Agent Reference

Android-dependent rendering coordination, animation timing, touch input, UI layer tree, and sound.
GLES details live in `gles/README.agent.md`.

## Classes

| Class | Role |
|---|---|
| `ShnoodiGameAnimator` | Frame timing, owns game + renderer + input listener |
| `ShnoodiGameRenderer` | Scene graph, layer management, draw order |
| `ShnoodiGameControllerListener` | Touch input routing to all buttons/controls |
| `ITouchController` | Interface for touch input (mocked in tests) |
| `sound/ShnoodIHandlerSoundPool` | SoundPool wrapper (3 sound effects) |

Sub-package `uielements/` — see below.

## Frame Timing (ShnoodiGameAnimator)

FPS lock: 60. Physics gate checks `elapsed ≥ 1/60s`. `renderScene` runs **every** call (outside the gate).

```java
public void gameMainLoop_syncToOneFrame(GL10 gl) {
    if (elapsed > frameTime) {
        game.DoSingleGameFrameLoop(mOptions);
        gameControllerInputListener.controllersGameMainLoopResponse(game);
        LastRenderTimeStamp = System.nanoTime();
    }
    gameRenderer.renderScene(gl, game);   // ← always render
}
```

**Why always render:** S22 Ultra runs at 120 Hz; skipping frames leaves Mali GPU back buffer undefined → ghost/jitter artifacts.

## Scene Draw Order (ShnoodiGameRenderer.renderScene)

1. `frameInit()` — clear buffers
2. Background (table image)
3. Walls + pots
4. Balls + health rings
5. Cue prediction (`WaitForPlayerInput` only)
6. Scoreboard text
7. UI layers for current game state (game controls / menu / end screen)
8. Main button (always on top)

## Touch Input Flow

```
onTouchEvent(MotionEvent)
  ShnoodiGameAnimator.gameTouchInput(e)
    ShnoodiGameControllerListener.controllerTouchInput(e, surfaceSize, game)
      hit-test each active button in active layer
        GameControllerButtonCircle       — distance < radius
        GameControllerButtonRectangle    — AABB
        TouchBoard                       — AABB (cue placement)
        GameControllerRuler              — drag range (fire strength)
```

Interface: `ITouchController.controllerTouchInput(MotionEvent, Vector2d, ShnoodIGame)` — see `TouchControllerTest`.

## UI Layers

| Layer | Active when |
|---|---|
| `layerWaitForPlayerInput` | `GameState.WaitForPlayerInput` |
| `layerRunTurn` | `GameState.RunTurn` |
| `layerMenuTree` | Paused |
| `layerMenuBackground` | Paused |
| `layerEnd` | `GameState.End` |
| `layerMainButton` | Always |

## uielements Sub-package

| Class | Role |
|---|---|
| `UILayer` | Composite node; children drawn in order |
| `UIElementNode` | Base element with Location, Direction |
| `GameController` | Base controller with simulatePress/Release helpers (test use) |
| `GameControllerButton` | Press/hold/release state machine |
| `GameControllerButtonCircle` | Circular hit-test (rotation controls) |
| `GameControllerButtonRectangle` | AABB button |
| `GameControllerButtonRectangleTouchBoard` | Large cue-placement surface |
| `GameControllerButtonSwitch` | Toggle (game mode selector) |
| `GameControllerButtonText` | Text-labelled menu option |
| `GameControllerRuler` | Slider for fire strength |
| `GameControllerTree` | Menu tree navigation |
| `GameDrawer` | Drawable layer with event listeners |
| `GameDrawerText` | Text-rendering layer |

Button event interfaces: `IEventListenerPressButton`, `IEventListenerPressingButton`, `IEventListenerReleaseButton`.
