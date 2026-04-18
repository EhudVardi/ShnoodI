package com.shnoodi.game.logic;

import com.shnoodi.game.common.ShnoodIOptions;
import com.shnoodi.game.common.constants.Values;
import com.shnoodi.game.common.enums.BallState;
import com.shnoodi.game.common.enums.GameState;
import com.shnoodi.game.common.events.EventBus;
import com.shnoodi.game.common.events.EventClassPlaySound;
import com.shnoodi.game.common.events.IEventListenerPlaySound;
import com.shnoodi.game.common.gameobjects.Ball;
import com.shnoodi.game.common.gameobjects.TurnQueue;
import com.shnoodi.game.common.gameobjects.Player;
import com.shnoodi.game.common.gameobjects.Table;
import com.shnoodi.game.common.gameobjects.Wall;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.common.returnobjects.Collision;
import com.shnoodi.game.common.returnobjects.CollisionBallToBallReaction;

public class ShnoodIGame {

	/* A Table Object Containing all table objects */
	public Table table;

	/* temporary pick release user input */
	public Vector2d pick, release;

	/* rolling friction value */
	public double friction;

	/* a game time counter */
	public long gameTime;

	/* an Enum representing the game current state */
	public GameState gameState;

	/* used as the game turn Queue, and also holds inside the players instances */
	public TurnQueue turnQueue;

	/* the max and initial amount of health the balls are given at game start */
	public double ballPeakHealth;

	/* an object containing the last collision occurred in the game system */
	public Collision currentCollision;

	public IGameModeStrategy strategy;
	public IPhysicsEngine physics;

	public ShnoodIGame() {
	}

	public void DoSingleGameFrameLoop(ShnoodIOptions options) {
		switch (gameState) {
		case Stop:
		case Paused:
		case Initialized:
		case Start:
		case WaitForPlayerInput:
		case End:
			break;
		case RunTurn:
			StepGameOneFrameForward(options);
			break;
		default:
			break;
		}
	}

	GameState prevGameState;
	public void SwitchMenuInGame() {
		if (gameState != GameState.Paused) {
			prevGameState = gameState;
			gameState = GameState.Paused;
		} else {
			gameState = prevGameState;
		}
	}

	protected void StepGameOneFrameForward(ShnoodIOptions options) {
		double frameTimeAcc = 0;
		do {
			runToNextGameStep(options);
			frameTimeAcc += currentCollision.TTC;
		} while (frameTimeAcc < 1f);
	}

	protected void runToNextGameStep(ShnoodIOptions options) {
		doGameStateSwitchLogic();
		SearchForNextCollision();
		UpdatePhysicsByTime();
		DoGameSound(options);
		strategy.doGameLogic(this);
	}

	protected void doGameStateSwitchLogic() {
		switch (gameState) {
		case Stop:
		case Paused:
			break;
		case Initialized:
			gameState = GameState.Start;
			break;
		case Start:
			gameState = GameState.WaitForPlayerInput;
			break;
		case WaitForPlayerInput:
			break;
		case RunTurn:
			if (strategy.isGameEnded(this)) {
				gameState = GameState.End;
			} else if (!IsGameDynamic()) {
				turnQueue.Next();
				gameState = GameState.WaitForPlayerInput;
			}
			break;
		case End:
			break;
		default:
			break;
		}
	}

	protected Boolean IsGameDynamic() {
		Boolean anyBallsAreMoving = false;
		for (Integer i = 0; i < table.balls.size(); i++) {
			if (table.balls.get(i).SpeedP.Length() > 0) {
				anyBallsAreMoving = true;
				break;
			}
		}
		return anyBallsAreMoving;
	}

	protected void SearchForNextCollision() {
		this.currentCollision = physics.timeToCollision(table.balls, table.walls);
		if (this.currentCollision.TTC > 1.0) {
			this.currentCollision.resetCollision();
			this.currentCollision.TTC = 1.0;
		}
	}

	protected void UpdatePhysicsByTime() {
		MoveGameByFrameTime(this.currentCollision.TTC);
		ReactToCollision(this.currentCollision);
		AddFriction();
	}

	protected void MoveGameByFrameTime(double frameTime) {
		for (Integer i = 0; i < table.balls.size(); i++) {
			table.balls.get(i).Location.Add(Vector2d.Scale(
					table.balls.get(i).Speed, frameTime));
		}
	}

	protected void ReactToCollision(Collision collision) {
		if (collision.closestHitBallIndex != -1) {
			Ball b1 = table.balls.get(collision.closestHitBallIndex);
			if (collision.hitWithBallWallWalltip == 0) {
				Ball b2 = table.balls.get(collision.targetIndex);
				CollisionBallToBallReaction colBtBR = physics.collisionWithBallReaction(b1, b2);
				b1.SpeedP.Set(colBtBR.Ball1SpeedAfter);
				b2.SpeedP.Set(colBtBR.Ball2SpeedAfter);
			} else if (collision.hitWithBallWallWalltip == 1) {
				Wall w = table.walls.get(collision.targetIndex);
				Vector2d ballSpeedAfter = physics.collisionWithWallReaction(b1,
						Vector2d.Sub(w.P2, w.P1).Normal());
				b1.SpeedP.Set(ballSpeedAfter);
			} else if (collision.hitWithBallWallWalltip == 2) {
				Wall w = table.walls.get(collision.targetIndex);
				Vector2d ballSpeedAfter = physics.collisionWithPointReaction(b1,
						Vector2d.Sub(b1.Location, w.P1));
				b1.SpeedP.Set(ballSpeedAfter);
			}
		}
	}

	protected void AddFriction() {
		for (Integer i = 0; i < table.balls.size(); i++) {
			Ball b = table.balls.get(i);
			b.SpeedP.Scale(1.0 - this.friction);
			if (b.SpeedP.Length() < Values.speedLowThreshold) {
				b.SpeedP.Set(0, 0);
			}
			b.Speed.Set(b.SpeedP);
		}
	}

	protected void DoGameSound(ShnoodIOptions options) {
		if (options.SoundsVolume > 0) {
			if (currentCollision.closestHitBallIndex != -1) {
				if (currentCollision.hitWithBallWallWalltip == 0) {
					fireEvent_PlaySound(
							currentCollision.hitWithBallWallWalltip,
							(float) (table.balls
									.get(currentCollision.targetIndex).Speed
									.Length() / Values.maxCueHitSpeed));
				} else if (currentCollision.hitWithBallWallWalltip == 1
						|| currentCollision.hitWithBallWallWalltip == 2) {
					fireEvent_PlaySound(
							currentCollision.hitWithBallWallWalltip,
							(float) (table.balls
									.get(currentCollision.closestHitBallIndex).Speed
									.Length() / Values.maxCueHitSpeed));
				}
			}
		}
	}

	protected void handleHealthChange() {
		if (turnQueue.Count() == 2) {
			Collision col = this.currentCollision;
			if (col.closestHitBallIndex != -1) {
				Ball b1 = table.balls.get(col.closestHitBallIndex);
				if (col.hitWithBallWallWalltip == 0) {
					Ball b2 = table.balls.get(col.targetIndex);
					if (turnQueue.Current().OwnedBalls.contains(b1))
						b1.Health--;
					else
						b1.Health++;
					if (turnQueue.Current().OwnedBalls.contains(b2))
						b2.Health--;
					else
						b2.Health++;
				} else if (col.hitWithBallWallWalltip == 1
						|| col.hitWithBallWallWalltip == 2) {
					if (turnQueue.Current().OwnedBalls.contains(b1))
						b1.Health--;
					else
						b1.Health++;
				}
			}
		} else if (turnQueue.Count() == 1) {
			Collision col = this.currentCollision;
			if (col.closestHitBallIndex != -1) {
				Ball b1 = table.balls.get(col.closestHitBallIndex);
				if (col.hitWithBallWallWalltip == 0) {
					Ball b2 = table.balls.get(col.targetIndex);
					b1.Health--;
					b2.Health--;
				} else if (col.hitWithBallWallWalltip == 1
						|| col.hitWithBallWallWalltip == 2) {
					b1.Health--;
				}
			}
		}

		for (int i = 0; i < table.balls.size(); i++) {
			if (table.balls.get(i).Health < 1) {
				table.balls.get(i).State = BallState.Dead;
			}
		}
	}

	protected void handleCollisionColorChange() {
		Collision col = this.currentCollision;
		if (col.closestHitBallIndex > -1
				&& col.closestHitBallIndex < table.balls.size()) {
			Ball b1 = table.balls.get(col.closestHitBallIndex);
			if (col.hitWithBallWallWalltip == 0) {
				Ball b2 = table.balls.get(col.targetIndex);
				if (b1.IsInvincible == false && b2.IsInvincible == false) {
					if (b1.Color == b2.Color) {
						if (b1.Speed.Length() > b2.Speed.Length()) {
							b2.State = BallState.Dead;
						} else {
							b1.State = BallState.Dead;
						}
					} else {
						b1.nextColor();
						b2.nextColor();
					}
				}
			}
		}
	}

	protected void handleBallHitWithPot() {
		for (Integer i = 0; i < table.balls.size(); i++) {
			Ball b1 = table.balls.get(i);
			for (Integer j = 0; j < table.pots.size(); j++) {
				if (Vector2d.Sub(b1.Location, table.pots.get(j).Location)
						.Length() < table.pots.get(j).Radious) {
					if (i == 0) {
						if (physics.movingToPoint(b1, table.pots.get(j).Location)) {
							b1.SpeedP = physics.collisionWithPointReaction(b1,
									Vector2d.Sub(table.pots.get(j).Location, b1.Location));
							continue;
						}
					} else {
						b1.State = BallState.Dead;
					}
				}
			}
		}
	}

	protected void handleDeadBalls() {
		for (Integer i = 0; i < table.balls.size(); i++) {
			Ball b1 = table.balls.get(i);
			if (b1.IsInvincible == false && b1.State == BallState.Dead) {
				if (turnQueue.Current().OwnedBalls.contains(b1)) {
					turnQueue.Current().Score += b1.Health;
					b1.Health = 0;
				} else {
					turnQueue.Current().Score -= b1.Health;
					b1.Health = 0;
				}
				table.balls.remove(b1);
				turnQueue.Current().OwnedBalls.remove(b1);
			}
		}
	}

	protected void handleSameColorBallsCollision() {
		Collision col = this.currentCollision;
		if (col.closestHitBallIndex != -1 && col.closestHitBallIndex != 0) {
			Ball b1 = table.balls.get(col.closestHitBallIndex);
			if (col.hitWithBallWallWalltip == 0) {
				Ball b2 = table.balls.get(col.targetIndex);
				if (b1.Color == b2.Color) {
					b1.MergeWith(b2);
				}
			}
		}
	}

	protected void handleCollisionColorChange3() {
		Collision col = this.currentCollision;
		if (col.closestHitBallIndex != -1 && col.closestHitBallIndex != 0) {
			Ball b1 = table.balls.get(col.closestHitBallIndex);
			if (col.hitWithBallWallWalltip == 0) {
				Ball b2 = table.balls.get(col.targetIndex);
				b1.nextColor();
				b2.nextColor();
			}
		}
	}

	public void GrowPickRelease(double resizeRate) {
		Vector2d pickRelease = Vector2d.Sub(pick, release);
		double pickReleaseLength = pickRelease.Length();
		if (pickReleaseLength == 0) {
			pickRelease = new Vector2d(0, -60);
			pickReleaseLength = pickRelease.Length();
		}
		pickRelease.Normal().Scale(pickReleaseLength * (1.0 + resizeRate));
		pick = Vector2d.Add(release, pickRelease);
	}

	public void ShrinkPickRelease(double resizeRate) {
		Vector2d pickRelease = Vector2d.Sub(pick, release);
		double pickReleaseLength = pickRelease.Length();
		if (pickReleaseLength == 0) {
			pickRelease = new Vector2d(0, -60);
			pickReleaseLength = pickRelease.Length();
		}
		pickRelease.Normal().Scale(pickReleaseLength * (1.0 - resizeRate));
		pick = Vector2d.Add(release, pickRelease);
	}

	public void rotatePickReleaseLeft(double rotateAngle) {
		Vector2d pickRelease = Vector2d.Sub(pick, release);
		pickRelease.RotateLeft(rotateAngle);
		pick = Vector2d.Add(release, pickRelease);
	}

	public void rotatePickReleaseRight(double rotateAngle) {
		Vector2d pickRelease = Vector2d.Sub(pick, release);
		pickRelease.RotateRight(rotateAngle);
		pick = Vector2d.Add(release, pickRelease);
	}

	public void FireCue(float power) {
		Vector2d cueNewSpeed = Vector2d.Scale(
				Vector2d.Sub(this.release, this.pick).Normal(),
				Values.maxCueHitSpeed * power);
		this.pick = new Vector2d(0, 0);
		this.release = new Vector2d(cueNewSpeed);
		if (gameState != GameState.RunTurn) {
			table.balls.get(0).SpeedP = Vector2d.Sub(release, pick).Scale(
					Values.fireCuePowerFactor);
			pick = new Vector2d();
			release = new Vector2d();
			gameState = GameState.RunTurn;
		}
	}

	public String getGameScoreText() {
		String ScoreText = "";
		Player[] Players = this.turnQueue.getPlayersAsArray();
		for (int i = 0; i < Players.length; i++) {
			ScoreText += Players[i].getPlayerScoreText() + "  ";
		}
		return ScoreText;
	}

	private final EventBus<IEventListenerPlaySound, EventClassPlaySound>
			soundBus = new EventBus<>();

	public synchronized void addEventListener(IEventListenerPlaySound listener) {
		soundBus.subscribe(listener);
	}

	public synchronized void removeEventListener(IEventListenerPlaySound listener) {
		soundBus.unsubscribe(listener);
	}

	private synchronized void fireEvent_PlaySound(int soundID, float volume) {
		soundBus.publish(new EventClassPlaySound(this, soundID, volume),
				IEventListenerPlaySound::handlePlaySound);
	}
}
