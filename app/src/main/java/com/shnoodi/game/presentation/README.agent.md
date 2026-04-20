# presentation — Agent Reference

Android Activity layer. Owns the lifecycle, fullscreen mode, and GLSurfaceView setup.

## Classes

| Class | Role |
|---|---|
| `ShnoodIActivity` | Base activity — `SetFullScreenMode()`, `SetWindowMode()` |
| `ShnoodIGLES10Activity` | Main game activity; hosts the surface view |
| `ShnoodIGLES10SurfaceViewAndRenderer` | GLSurfaceView + Renderer; bridges Android lifecycle to game loop |

## ShnoodIGLES10SurfaceViewAndRenderer

Implements `GLSurfaceView.Renderer`. Owns `ShnoodiGameAnimator`.

```java
setEGLContextClientVersion(2);           // GLES 2.0
setRenderMode(RENDERMODE_CONTINUOUSLY);  // always call onDrawFrame
setRenderer(this);
```

Lifecycle → animator mapping:
- `onSurfaceCreated` → `gameAnimator.gameSurfaceCreated(gl, context, audioManager, options, w, h)`
- `onSurfaceChanged` → `gameAnimator.gameSurfaceChanged(gl, w, h)`
- `onDrawFrame`      → `gameAnimator.gameMainLoop_syncToOneFrame(gl)`
- `onTouchEvent`     → `gameAnimator.gameTouchInput(e)`

`RENDERMODE_CONTINUOUSLY` is correct for this game — content animates every frame. `RENDERMODE_WHEN_DIRTY` + `requestRender()` was tried and caused ghost artifacts on 120 Hz devices because the back buffer was left undefined on skipped frames.
