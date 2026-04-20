# logic — Agent Reference

Zero Android dependencies. Owns game simulation: state machine, physics, game-mode rules, world init.

## Classes

| Class | Role |
|---|---|
| `ShnoodIGame` | State machine + frame loop coordinator |
| `ShnoodIPhysics` | Static CCD math (ball↔ball, ball↔wall, ball↔corner) |
| `PhysicsEngine` | Thin IPhysicsEngine impl — delegates to ShnoodIPhysics statics |
| `ShnoodIFactory` | World initialisation — singleton `INSTANCE` |
| `IGameModeStrategy` | Strategy interface |
| `SingleModeStrategy` | Single-player rules |
| `MultiModeStrategy` | Multi-player rules |
| `ShnoodIModeStrategy` | ShnoodI variant rules |

## Game State Machine (ShnoodIGame)

States: `Stop → Initialized → Start → WaitForPlayerInput → RunTurn → End`

`DoSingleGameFrameLoop()` switches on `gameState`:
- `RunTurn` → `StepGameOneFrameForward()` → CCD → integrate → friction → mode logic
- All other states → no simulation

## Physics — CCD Pipeline (ShnoodIPhysics)

Entry: `timeToCollision(Vector<Ball> balls, Vector<Wall> walls)`

**Stationarity pruning:** if `vx² + vy² < Values.speedLowThreshold²` → skip ball entirely (still a valid collision target).

Per non-stationary ball:
1. `GetClosestBallIndexAndTTC()` — quadratic |pos(t)| = r1+r2; `MovingToBall()` dot guard
2. `GetClosestWallIndexAndTTC()` — ray-to-segment; `MovingToWall()` left-perp guard
3. `GetClosestWallTipIndexAndTTC()` — quadratic to point; `MovingToPoint()` dot guard

Returns `Collision` with minimum TTC + metadata (`closestHitBallIndex`, `targetIndex`, `hitWithBallWallWalltip`: 0=ball, 1=wall, 2=tip).

Reaction methods (all static):
- `CollisionWithBallReaction` — elastic momentum exchange
- `CollisionWithWallReaction` — velocity mirror across wall normal
- `CollisionWithPointReaction` — mirror across virtual wall perpendicular to impact point

## Game Mode Rules

| Strategy | Win Condition | Same-colour hit | Diff-colour hit | Pot |
|---|---|---|---|---|
| `SingleModeStrategy` | All opponent balls dead | Faster survives | Health exchange (owner/opponent) | Ball destroyed |
| `MultiModeStrategy` | Each colour ≤ 1 ball | Balls merge (mass+health) | Both call nextColor() | Ball destroyed |
| `ShnoodIModeStrategy` | Each colour ≤ 1 ball | Both change colour + lose health | Both change colour + lose health | Ball destroyed |

## ShnoodIFactory

Singleton `INSTANCE`. Initialises all game objects from scratch. All coordinates authored at 800×480 and multiplied by `surfaceSize / referenceSurfaceSize` at init time.

Methods: `initializeGameLogicObject()`, `initializeGameObjects1Player()`, `initializeGameObjects2Players()`, `initializeGameObjectsShnoodI()`.

## Tests (app/src/test/.../logic/)

- `PhysicsEngineTest` — stationarity pruning, DI of IPhysicsEngine
- `BallTest` — MergeWith() combines mass/health, marks second Dead
- `EventBusTest` — subscribe, publish, unsubscribe
- `StrategyTest` — win condition for all three modes (6 tests)
