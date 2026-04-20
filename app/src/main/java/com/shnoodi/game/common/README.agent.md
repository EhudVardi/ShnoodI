# common — Agent Reference

Zero Android dependencies. Pure Java models, math, events, and constants shared across all layers.

## Sub-packages

| Package | Contents |
|---|---|
| `gameobjects` | Ball, BallPhysics, Wall, Pot, Table, Player, TurnQueue |
| `geometry` | Vector2d, Rectangle, Surface2D |
| `events` | Generic EventBus, all event classes and listener interfaces |
| `enums` | GameState, GameMode, BallState, BallType |
| `constants` | Values (physics + resolution constants), Functions |
| *(root)* | ShnoodIOptions (SharedPreferences wrapper — has Android dep) |

## Key Classes

### BallPhysics / Ball

```
BallPhysics   Location, Speed, SpeedP, Radious, Mass
  └─ Ball     + Health, Color (RED/BLUE/GREEN), State (Alive/Dead), Type, IsInvincible
               .nextColor()       RED → BLUE → GREEN → RED
               .MergeWith(other)  combine mass+health, mark other Dead
```

### Table

Container for the game world:
- `balls: Vector<Ball>`
- `walls: Vector<Wall>` — each has P1, P2 endpoints + color
- `pots: Vector<Pot>` — each has Location, Direction, Radious, Color
- `gameViewBounds: Rectangle`

### TurnQueue

`Queue<Player>` with `Next()`, `Current()`, `GetWinner()`, `Count()`.

### EventBus<L, E>

Generic typed pub-sub. No Android deps.

```java
EventBus<IEventListenerPlaySound, EventClassPlaySound> bus = new EventBus<>();
bus.subscribe(listener);
bus.publish(event, (l, e) -> l.handlePlaySound(e));
bus.unsubscribe(listener);
```

Used for: sound triggers, button press/release, UI activation, draw events.

### Values (constants)

| Constant | Value | Note |
|---|---|---|
| `referenceSurfaceSize` | (800, 480) | Design resolution; all game coords authored at this scale |
| `friction` | 0.027 × 0.7 | Applied per frame |
| `maxCueHitSpeed` | 30 | |
| `initialHealthPointsPerBall` | 33 | |
| `speedLowThreshold` | (set at init) | Below this speed², ball skips CCD (stationarity pruning) |
| `cueSpeedHintLength` | scaled at runtime | Start 67f × avgRatio |
| `Colors[]` | {RED, BLUE, GREEN} | Colour cycle for nextColor() |

### ShnoodIOptions

SharedPreferences-backed singleton. Fields: `rackSize`, `ballSize`, `P1Name`, `P2Name`, `SoundsVolume`, `ShowBallPoints`, `SelectedGameMode`. Methods: `ReadOptions()`, `WriteOptions()`, `RestoreDefaults()`.
