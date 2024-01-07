package shnoodI.Logic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EventListener;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Vector;

import shnoodI.Common.Ball;
import shnoodI.Common.BallState;
import shnoodI.Common.Collision;
import shnoodI.Common.CollisionBallToBallReaction;
import shnoodI.Common.Constants;
import shnoodI.Common.EventListenerPlaySound;
import shnoodI.Common.EventPlaySound;
import shnoodI.Common.GamePlayerQueue;
import shnoodI.Common.GameState;
import shnoodI.Common.Player;
import shnoodI.Common.Pot;
import shnoodI.Common.ShnoodiOptions;
import shnoodI.Common.Wall;
import shnoodI.Common.vector2d;
import android.graphics.Rect;


public class ShnoodIGame{

	/* A List of the balls */
	public Vector<Ball> bd;

	/* A List Of Pots On Table */
	public Vector<Pot> pots;

	/* A List Of Walls that define the table Limits */
	public Vector<Wall> walls;

	/* temporary pick release user input */
	public vector2d pick, release;

	/* Dimension of max rendered screen */
	public Rect gameViewBounds;

	/* rolling friction  value */
	public double friction = 0.02;

	/* a game time counter */
	public long gameTime;

	/* an Enum representing the game current state */
	public GameState gameState;

	/* used as the game turn Queue, and also holds inside the players instances */
	public GamePlayerQueue turnQueue;

	/* the max and initial amount of health the balls are given at game start */
	public double ballPeakHealth ;

	public Collision currentCollision;

	public ShnoodIGame()
	{

	}



	public void DoGameLoop(ShnoodiOptions options)
	{
		
		double frameTimeAcc = 0;
		//int loopCounter = 0;
		
		while (frameTimeAcc < 1f)
		{
			//run a step in the game
			
			switch (gameState)
			{
			case Stop: break;
			case Menu: break;

			case Initialize: gameState = GameState.Start; break;

			case Start: gameState = GameState.WaitForPlayerInput; break;

			case WaitForPlayerInput: break;

			case RunTurn:
				if (IsGameEnded())
				{
					gameState = GameState.End;
				}
				else if (!IsGameDynamic())
				{
					turnQueue.Next();
					gameState = GameState.WaitForPlayerInput;
				}
				break;

			case End:
				break;

			default:
				break;
			}



			this.currentCollision = CheckForCollisionAndGetTTC();

			UpdateBallPhysicsByTTC();

			DoGameSound(options);
			DoGameLogic();
			
			frameTimeAcc += currentCollision.TTC;
			//loopCounter++;
		} 

		//after moved game accumulated above 1.0, need to move the game backwards for the friction time after 1.0 frame, to make the game steps more exact
		double diffFromOneFrame = frameTimeAcc - 1.0f;
		MoveGameByTime(-diffFromOneFrame);
		
		
	}



	public void DoGameSound(ShnoodiOptions options) {
		if (options.SoundsVolume > 0)
		{
			if (currentCollision.closestHitBallIndex != -1)
			{
				if (currentCollision.hitWithBallWallWalltip == 0 || currentCollision.hitWithBallWallWalltip == 1 || currentCollision.hitWithBallWallWalltip == 2)
				{
					fireEvent(currentCollision.hitWithBallWallWalltip, (float)bd.get(currentCollision.closestHitBallIndex).Speed.Length());
				}
			}
		}
		
		
	}
	
	
	

	

	public Boolean IsGameDynamic()
	{
		Boolean anyBallsAreMoving = false;
		for (Integer i=0;i<bd.size();i++)
		{
			if (bd.get(i).SpeedP.Length() > 0)
			{
				anyBallsAreMoving = true;
				break;
			}
		}
		return anyBallsAreMoving;
	}

	public Boolean IsGameEnded()
	{
		Boolean anyBallsAreAlive = false;
		for (Integer i=0;i<bd.size();i++)
		{
			if (i != 0) //all but cue ball
			{
				if (bd.get(i).Health > 0)
				{
					anyBallsAreAlive = true;
					break;
				}
			}
		}
		return !anyBallsAreAlive;
	}

	
	
	public void DoGameLogic()
	{
		//logic -> health loss in case of a collision
		Collision col = this.currentCollision;
		if (col.closestHitBallIndex != -1)
		{
			Ball b1 = bd.get(col.closestHitBallIndex);

			if (col.hitWithBallWallWalltip == 0)
			{
				Ball b2 = bd.get(col.targetIndex);

				if (turnQueue.Current().OwnedBalls.contains(b1)) b1.Health--; else b1.Health++;
				if (turnQueue.Current().OwnedBalls.contains(b2)) b2.Health--; else b2.Health++;

			}

			else if (col.hitWithBallWallWalltip == 1 || col.hitWithBallWallWalltip == 2)
			{
				if (turnQueue.Current().OwnedBalls.contains(b1)) b1.Health--; else b1.Health++;
			}
		}


		//logic -> kill balls when hit with a pot
		for (Integer i = 0; i < bd.size(); i++)
		{
			Ball b1 = bd.get(i);

			//if hit with any pot then kill the ball and reward/punish player
			for (Integer j = 0; j < pots.size(); j++)
			{
				if (vector2d.Sub(b1.Location, pots.get(j).Location).Length() < pots.get(j).Radious)
				{
					if (i == 0) //in case that the ball is the cue
					{
						//push the cue ball back to the table
						if (shnoodI.Logic.ShnoodIPhysics.MovingToPoint(b1, pots.get(j).Location))
						{
							b1.SpeedP = shnoodI.Logic.ShnoodIPhysics.CollisionWithPointReaction(b1, vector2d.Sub(pots.get(j).Location, b1.Location));
							continue;
						}
					}
					else
					{
						if (turnQueue.Current().OwnedBalls.contains(b1))
						{
							//kill ball and reward the player
							turnQueue.Current().Score += b1.Health;
							b1.Health = 0;
						}
						else
						{
							//kill ball and punish the player
							turnQueue.Current().Score -= b1.Health;
							b1.Health = 0;
						}
					}
				}

			}

			//if dead then remove
			if (b1.IsInvincible == false && b1.Health < 1)
			{
				b1.State = BallState.Dead;
				bd.remove(b1);
			}

		}
	}

	
	
	public void UpdateBallPhysicsByTTC()
	{
		MoveGameByTime(this.currentCollision.TTC);

		DoCollisionReaction(this.currentCollision);

		AddFriction();
	}


	public void MoveGameByTime(double time) {
		for (Integer i = 0; i < bd.size(); i++)
		{
			//do move
			bd.get(i).Location.X += bd.get(i).Speed.X * time;
			bd.get(i).Location.Y += bd.get(i).Speed.Y * time;

			////addetive randomize speed
			//bd[i].SpeedP.X += (Funcs.rand.NextDouble() - 0.5) * Constants.EPSILON * 100;
			//bd[i].SpeedP.Y += (Funcs.rand.NextDouble() - 0.5) * Constants.EPSILON * 100;
		}
	}
	
	public void DoCollisionReaction(Collision collision) {
		if (collision.closestHitBallIndex != -1)
		{
			Ball b1 = bd.get(collision.closestHitBallIndex);
			if (collision.hitWithBallWallWalltip == 0)
			{
				Ball b2 = bd.get(collision.targetIndex);
				CollisionBallToBallReaction colBtBR = ShnoodIPhysics.CollisionWithBallReaction(b1, b2);
				b1.SpeedP = colBtBR.Ball1SpeedAfter;
				b2.SpeedP = colBtBR.Ball2SpeedAfter;
			}
			else if (collision.hitWithBallWallWalltip == 1)
			{
				Wall w = walls.get(collision.targetIndex);
				vector2d ballSpeedAfter = ShnoodIPhysics.CollisionWithWallReaction(b1, vector2d.Sub(w.P2, w.P1).Normal());
				b1.SpeedP = ballSpeedAfter;
			}
			else //(hitWithBallWallWalltip == 2)
			{
				Wall w = walls.get(collision.targetIndex);
				vector2d ballSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(b1, vector2d.Sub(b1.Location, w.P1));
				b1.SpeedP = ballSpeedAfter;
			}
		}
	}
	
	public void AddFriction() {
		for (Integer i = 0; i < bd.size(); i++)
		{
			//add friction
			bd.get(i).SpeedP.Scale(1.0 - friction);
			//friction threshold ends movement.
			double speedLowThreshold = 40000000 * Constants.NANO_EPSILON;
			if (bd.get(i).SpeedP.Length() < speedLowThreshold)
			{
				bd.get(i).Speed = new vector2d();
				bd.get(i).SpeedP = new vector2d();
			}

			bd.get(i).Speed.X = bd.get(i).SpeedP.X;
			bd.get(i).Speed.Y = bd.get(i).SpeedP.Y;
		}
	}



	
	
	
	public Collision CheckForCollisionAndGetTTC()
	{
		this.currentCollision = ShnoodIPhysics.timeToCollision(bd, walls);
		if (this.currentCollision.TTC > 1.0)
		{
			this.currentCollision.closestHitBallIndex = -1;
			this.currentCollision.TTC = 1.0;
		}
		return this.currentCollision;
	}



	public void GrowPickRelease(double resizeRate)
	{
		vector2d pickRelease = vector2d.Sub(pick, release);
		double pickReleaseLength = pickRelease.Length();
		if (pickReleaseLength == 0)
		{
			pickRelease = new vector2d(0, -60);
			pickReleaseLength = pickRelease.Length();
		}
		pickRelease.Normal().Scale(pickReleaseLength * (1.0 + resizeRate));

		pick = vector2d.Add(release, pickRelease);
	}

	public void ShrinkPickRelease(double resizeRate)
	{
		vector2d pickRelease = vector2d.Sub(pick, release);
		double pickReleaseLength = pickRelease.Length();
		if (pickReleaseLength == 0)
		{
			pickRelease = new vector2d(0, -60);
			pickReleaseLength = pickRelease.Length();
		}
		pickRelease.Normal().Scale(pickReleaseLength * (1.0 - resizeRate));

		pick = vector2d.Add(release, pickRelease);
	}

	public void rotatePickReleaseLeft(double rotateAngle)
	{
		vector2d pickRelease = vector2d.Sub(pick, release);
		pickRelease.RotateLeft(rotateAngle);
		pick = vector2d.Add(release, pickRelease);
	}

	public void rotatePickReleaseRight(double rotateAngle)
	{
		vector2d pickRelease = vector2d.Sub(pick, release);
		pickRelease.RotateRight(rotateAngle);
		pick = vector2d.Add(release, pickRelease);
	}


	public void FireCue(float power)
	{
		vector2d cueNewSpeed = vector2d.Scale(vector2d.Sub(this.release, this.pick).Normal(), shnoodI.Common.Constants.maxCueHitSpeed * power);
		this.pick = new vector2d(0,0);
		this.release = new vector2d(cueNewSpeed);
		
		if (gameState != GameState.RunTurn)
		{
			bd.get(0).SpeedP = vector2d.Sub(release, pick);
			pick = new vector2d();
			release = new vector2d();
			gameState = GameState.RunTurn;
		}
	}


	public String getGameScoreText()
	{
		String ScoreText = "";

		Player[] Players = this.turnQueue.getPlayersAsArray();
		for (int i=0;i< Players.length; i++)
		{
			ScoreText += Players[i].getPlayerScoreText()+ "  ";
		}

		return ScoreText;
	}


	
	
	private Vector<EventListener> _listeners = new Vector<EventListener>();
	
	public synchronized void addEventListener(EventListenerPlaySound listener)  {
		_listeners.add(listener);
	}
	public synchronized void removeEventListener(EventListenerPlaySound listener)   {
		_listeners.remove(listener);
	}

	// call this method whenever you want to notify
	//the event listeners of the particular event
	private synchronized void fireEvent(int soundID, float volume) {
		EventPlaySound event = new EventPlaySound(this, soundID, volume);
		
		for (EventListener listener : _listeners) {
			((EventListenerPlaySound)listener).handlePlaySound(event);
		}
		
	}
}
















