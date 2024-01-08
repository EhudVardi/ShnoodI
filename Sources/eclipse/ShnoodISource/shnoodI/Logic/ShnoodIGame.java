package shnoodI.Logic;

import java.util.EventListener;
import java.util.Vector;

import android.graphics.Color;

import shnoodI.Common.ShnoodIOptions;
import shnoodI.Common.Constants.Variables;
import shnoodI.Common.Enums.BallState;
import shnoodI.Common.Enums.GameMode;
import shnoodI.Common.Enums.GameState;
import shnoodI.Common.Events.EventClassPlaySound;
import shnoodI.Common.Events.IEventListenerPlaySound;
import shnoodI.Common.GameObjects.Ball;
import shnoodI.Common.GameObjects.TurnQueue;
import shnoodI.Common.GameObjects.Player;
import shnoodI.Common.GameObjects.Table;
import shnoodI.Common.GameObjects.Wall;
import shnoodI.Common.Geometry.Vector2d;
import shnoodI.Common.ReturnObjects.Collision;
import shnoodI.Common.ReturnObjects.CollisionBallToBallReaction;


public class ShnoodIGame{

	/* A Table Object Containing all table objects */
	public Table table;

	/* temporary pick release user input */
	public Vector2d pick, release;

	/* rolling friction  value */
	public double friction;

	/* a game time counter */
	public long gameTime;

	/* an Enum representing the game current state */
	public GameState gameState;

	/* used as the game turn Queue, and also holds inside the players instances */
	public TurnQueue turnQueue;

	/* the max and initial amount of health the balls are given at game start */
	public double ballPeakHealth ;

	/* an object containing the last collision occured in the game system */
	public Collision currentCollision;


	public ShnoodIGame()
	{

	}



	public void DoSingleGameFrameLoop(ShnoodIOptions options)
	{
		switch (gameState)
		{
		case Stop: 
		case Paused: 
		case Initialized: 
		case Start: 
		case WaitForPlayerInput:
		case End:

			//dont do any calculations
			break;

		case RunTurn:

			StepGameOneFrameForward(options);
			break;

		default: break;
		}



	}



	protected void StepGameOneFrameForward(ShnoodIOptions options) {
		double frameTimeAcc = 0;
		//int loopCounter = 0;

		while (frameTimeAcc < 1f)
		{
			runToNextGameStep(options);

			frameTimeAcc += currentCollision.TTC;
			//loopCounter++;
		} 

		//after moved game accumulated above 1.0, need to move the game backwards for the friction time after 1.0 frame, to make the game steps more exact
		double diffFromOneFrame = frameTimeAcc - 1.0f;
		//MoveGameByTime(-diffFromOneFrame);
	}




	protected void runToNextGameStep(ShnoodIOptions options) {
		//run a step in the game

		if (options.SelectedGameMode == GameMode.Single) DoGameStateSwitchLogic();
		else if (options.SelectedGameMode == GameMode.Multi) DoGameStateSwitchLogic2();
		else if (options.SelectedGameMode == GameMode.ShnoodI) DoGameStateSwitchLogic3();
		

		CheckForCollisionAndGetTTC();

		UpdateBallPhysicsByTTC();

		DoGameSound(options);

		if (options.SelectedGameMode == GameMode.Single) DoGameLogic();
		else if (options.SelectedGameMode == GameMode.Multi) DoGameLogic2();
		else if (options.SelectedGameMode == GameMode.ShnoodI) DoGameLogic3();
		
	}



	protected void DoGameStateSwitchLogic() {
		switch (gameState)
		{
		case Stop: break;
		case Paused: break;

		case Initialized: gameState = GameState.Start; break;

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
	}


	protected void DoGameStateSwitchLogic2() {
		switch (gameState)
		{
		case Stop: break;
		case Paused: break;

		case Initialized: gameState = GameState.Start; break;

		case Start: gameState = GameState.WaitForPlayerInput; break;

		case WaitForPlayerInput: break;

		case RunTurn:

			if (IsGameEnded2())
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
	}

	
	protected void DoGameStateSwitchLogic3() {
		switch (gameState)
		{
		case Stop: break;
		case Paused: break;

		case Initialized: gameState = GameState.Start; break;

		case Start: gameState = GameState.WaitForPlayerInput; break;

		case WaitForPlayerInput: break;

		case RunTurn:

			if (IsGameEnded3())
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
	}




	protected Boolean IsGameDynamic()
	{
		Boolean anyBallsAreMoving = false;
		for (Integer i=0;i< table.balls.size();i++)
		{
			if (table.balls.get(i).SpeedP.Length() > 0)
			{
				anyBallsAreMoving = true;
				break;
			}
		}
		return anyBallsAreMoving;
	}

	//game ends if there's no balls owned by any player
	protected Boolean IsGameEnded()
	{
		Boolean anyOwnedBallsAreAlive = true;

		int ownedBallsCount = 0;
		for (Player player : this.turnQueue.getPlayersAsArray()) {
			ownedBallsCount += player.OwnedBalls.size();
		}

		if (ownedBallsCount == 0)
			anyOwnedBallsAreAlive = false;


		return !anyOwnedBallsAreAlive;
	}

	//game ends when there is a single ball of each color
	protected boolean IsGameEnded2() {
		int[] colorCounter = new int[Variables.Colors.length];
		for (int i = 0; i < table.balls.size(); i++) {
			for (int j = 0; j < Variables.Colors.length; j++) {
				if(table.balls.get(i).Color == Variables.Colors[j])
				{
					colorCounter[j]++;
					break;
				}
			}
		}

		boolean isGameEnded = true;
		for (int i = 0; i < colorCounter.length; i++) {
			if (colorCounter[i] > 1) 
			{
				isGameEnded = false;
				break;
			}
		}
		return isGameEnded;
	}

	//game ends when there is a single ball of each color
	protected boolean IsGameEnded3() {
		return  IsGameEnded2();
	}



	protected void CheckForCollisionAndGetTTC()
	{
		this.currentCollision = ShnoodIPhysics.timeToCollision(table.balls, table.walls);
		if (this.currentCollision.TTC > 1.0)
		{
			this.currentCollision.closestHitBallIndex = -1;
			this.currentCollision.TTC = 1.0;
		}
	}


	protected void UpdateBallPhysicsByTTC()
	{
		MoveGameByTime(this.currentCollision.TTC);

		DoCollisionReaction(this.currentCollision);

		DoForces(this.currentCollision);
	}

	protected void MoveGameByTime(double frameTime) {
		for (Integer i = 0; i < table.balls.size(); i++)
		{
			//do move
			table.balls.get(i).Location.X += table.balls.get(i).Speed.X * frameTime;
			table.balls.get(i).Location.Y += table.balls.get(i).Speed.Y * frameTime;

			////addetive randomize speed
			//bd[i].SpeedP.X += (Funcs.rand.NextDouble() - 0.5) * Constants.EPSILON * 100;
			//bd[i].SpeedP.Y += (Funcs.rand.NextDouble() - 0.5) * Constants.EPSILON * 100;
		}
	}

	protected void DoCollisionReaction(Collision collision) {
		if (collision.closestHitBallIndex != -1)
		{
			Ball b1 = table.balls.get(collision.closestHitBallIndex);
			if (collision.hitWithBallWallWalltip == 0)
			{
				Ball b2 = table.balls.get(collision.targetIndex);
				CollisionBallToBallReaction colBtBR = ShnoodIPhysics.CollisionWithBallReaction(b1, b2);
				b1.SpeedP = colBtBR.Ball1SpeedAfter;
				b2.SpeedP = colBtBR.Ball2SpeedAfter;
			}
			else if (collision.hitWithBallWallWalltip == 1)
			{
				Wall w = table.walls.get(collision.targetIndex);
				Vector2d ballSpeedAfter = ShnoodIPhysics.CollisionWithWallReaction(b1, Vector2d.Sub(w.P2, w.P1).Normal());
				b1.SpeedP = ballSpeedAfter;
			}
			else //(hitWithBallWallWalltip == 2)
			{
				Wall w = table.walls.get(collision.targetIndex);
				Vector2d ballSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(b1, Vector2d.Sub(b1.Location, w.P1));
				b1.SpeedP = ballSpeedAfter;
			}
		}
	}

	
	public void applyGravity(Vector2d origin, double power)
	{
		for (Integer i = 0; i < table.balls.size(); i++)
		{
			Ball b = table.balls.get(i);
			b.SpeedP.Add(Vector2d.Sub(origin, b.Location).Normal().Scale(power));
		}
	}
	
	
	Vector2d globalGravity = new Vector2d(0, -1);
	public void applyGlobalGravity()
	{
		for (Integer i = 0; i < table.balls.size(); i++)
		{
			table.balls.get(i).SpeedP.Add(globalGravity);
		}
	}
	
	protected void DoForces(Collision collision) {
		
		
		//friction
		for (Integer i = 0; i < table.balls.size(); i++)
		{
			table.balls.get(i).SpeedP.Scale(1.0 -  this.friction);
		}	
		
		
		////apply new speed (SpeedP)
		for (Integer i = 0; i < table.balls.size(); i++)
		{
			if (table.balls.get(i).SpeedP.Length() < shnoodI.Common.Constants.Variables.speedLowThreshold)
			{
				table.balls.get(i).Speed = new Vector2d();
				table.balls.get(i).SpeedP = new Vector2d();
			}
			else
			{
				table.balls.get(i).Speed.Set(Vector2d.Scale(table.balls.get(i).SpeedP, collision.TTC));
			}
		}
	}


	protected void DoGameSound(ShnoodIOptions options) {
		if (options.SoundsVolume > 0)
		{
			if (currentCollision.closestHitBallIndex != -1)
			{
				if (currentCollision.hitWithBallWallWalltip == 0)
				{
					fireEvent_PlaySound(currentCollision.hitWithBallWallWalltip, (float)(table.balls.get(currentCollision.targetIndex).Speed.Length() / shnoodI.Common.Constants.Variables.maxCueHitSpeed));
				}
				else if (currentCollision.hitWithBallWallWalltip == 1 || currentCollision.hitWithBallWallWalltip == 2)
				{
					fireEvent_PlaySound(currentCollision.hitWithBallWallWalltip, (float)(table.balls.get(currentCollision.closestHitBallIndex).Speed.Length() / shnoodI.Common.Constants.Variables.maxCueHitSpeed));
				}

				//				if (currentCollision.hitWithBallWallWalltip == 0 || currentCollision.hitWithBallWallWalltip == 1 || currentCollision.hitWithBallWallWalltip == 2)
				//				{
				//					fireEvent_PlaySound(currentCollision.hitWithBallWallWalltip, (float)bd.get(currentCollision.closestHitBallIndex).Speed.Length());
				//				}
			}
		}


	}


	protected void DoGameLogic()
	{
		handleHealthChange();

		handleCollisionColorChange();

		handleBallHitWithPot();

		handleDeadBalls();
	}


	protected void handleHealthChange() {

		//logic -> Apply health change in case of A collision

		if (turnQueue.Count() == 2) //2 players mode
		{
			Collision col = this.currentCollision;
			if (col.closestHitBallIndex != -1)
			{
				Ball b1 = table.balls.get(col.closestHitBallIndex);

				if (col.hitWithBallWallWalltip == 0)
				{
					Ball b2 = table.balls.get(col.targetIndex);

					if (turnQueue.Current().OwnedBalls.contains(b1)) b1.Health--; else b1.Health++;
					if (turnQueue.Current().OwnedBalls.contains(b2)) b2.Health--; else b2.Health++;

				}

				else if (col.hitWithBallWallWalltip == 1 || col.hitWithBallWallWalltip == 2)
				{
					if (turnQueue.Current().OwnedBalls.contains(b1)) b1.Health--; else b1.Health++;
				}
			}
		}

		else if (turnQueue.Count() == 1) //1 player mode
		{
			Collision col = this.currentCollision;
			if (col.closestHitBallIndex != -1)
			{
				Ball b1 = table.balls.get(col.closestHitBallIndex);

				if (col.hitWithBallWallWalltip == 0)
				{
					Ball b2 = table.balls.get(col.targetIndex);

					b1.Health--;
					b2.Health--;
				}

				else if (col.hitWithBallWallWalltip == 1 || col.hitWithBallWallWalltip == 2)
				{
					b1.Health--;
				}
			}
		}
		
		for (int i = 0; i < table.balls.size(); i++) {
			if (table.balls.get(i).Health < 1)
			{
				table.balls.get(i).State = BallState.Dead;
			}
		}
	}

	protected void handleCollisionColorChange() {

		//logic -> Apply health change in case of A collision

		Collision col = this.currentCollision;
		if (col.closestHitBallIndex != -1 && col.closestHitBallIndex != 0)
		{
			Ball b1 = table.balls.get(col.closestHitBallIndex);

			if (col.hitWithBallWallWalltip == 0)
			{
				Ball b2 = table.balls.get(col.targetIndex);

				if (b1.Color == b2.Color) 
				{
					b1.State = BallState.Dead;
					b2.nextColor(); 
				}
				else
				{
					b1.nextColor();
					b2.nextColor();
				}

			}
			//			else if (col.hitWithBallWallWalltip == 1 || col.hitWithBallWallWalltip == 2)
			//			{
			//				b1.nextColor();
			//			}
		}
	}

	protected void handleBallHitWithPot() {
		//logic -> push the cue back , mark as killed any other ball
		for (Integer i = 0; i < table.balls.size(); i++)
		{
			Ball b1 = table.balls.get(i);

			//if hit with any pot then kill the ball and reward/punish player
			for (Integer j = 0; j < table.pots.size(); j++)
			{
				if (Vector2d.Sub(b1.Location, table.pots.get(j).Location).Length() < table.pots.get(j).Radious)
				{
					if (i == 0) //in case that the ball is the cue
					{
						//push the cue ball back to the table
						if (shnoodI.Logic.ShnoodIPhysics.MovingToPoint(b1, table.pots.get(j).Location))
						{
							b1.SpeedP = shnoodI.Logic.ShnoodIPhysics.CollisionWithPointReaction(b1, Vector2d.Sub(table.pots.get(j).Location, b1.Location));
							continue;
						}
					}
					else //in case that the ball is any other ball
					{
						b1.State = BallState.Dead;

					}
				}

			}


		}
	}

	protected void handleDeadBalls() {
		//logic -> if dead then remove
		for (Integer i = 0; i < table.balls.size(); i++)
		{
			Ball b1 = table.balls.get(i);
			if (b1.IsInvincible == false && b1.State == BallState.Dead)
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

				table.balls.remove(b1);
				turnQueue.Current().OwnedBalls.remove(b1);
			}
		}
	}



	protected void DoGameLogic2()
	{
		handleSameColorBallsCollision();

		handleDeadBalls();

	}


	private void handleSameColorBallsCollision() {
		//logic -> merge matched colors, balls that collide, to one ball.

		Collision col = this.currentCollision;
		if (col.closestHitBallIndex != -1 && col.closestHitBallIndex != 0)
		{
			Ball b1 = table.balls.get(col.closestHitBallIndex);

			if (col.hitWithBallWallWalltip == 0)
			{
				Ball b2 = table.balls.get(col.targetIndex);

				if (b1.Color == b2.Color) 
				{
					b1.MergeWith(b2);
				}
			}
		}
	}





	protected void DoGameLogic3()
	{
		handleHealthChange();

		handleCollisionColorChange3();

		handleBallHitWithPot();

		handleDeadBalls();
	}


	protected void handleCollisionColorChange3() {

		//logic -> Apply health change in case of A collision

		Collision col = this.currentCollision;
		if (col.closestHitBallIndex != -1 && col.closestHitBallIndex != 0)
		{
			Ball b1 = table.balls.get(col.closestHitBallIndex);

			if (col.hitWithBallWallWalltip == 0)
			{
				Ball b2 = table.balls.get(col.targetIndex);

				b1.nextColor();
				b2.nextColor();

			}
			else if (col.hitWithBallWallWalltip == 1 || col.hitWithBallWallWalltip == 2)
			{
				//b1.nextColor();
			}
		}
	}

	public void GrowPickRelease(double resizeRate)
	{
		Vector2d pickRelease = Vector2d.Sub(pick, release);
		double pickReleaseLength = pickRelease.Length();
		if (pickReleaseLength == 0)
		{
			pickRelease = new Vector2d(0, -60);
			pickReleaseLength = pickRelease.Length();
		}
		pickRelease.Normal().Scale(pickReleaseLength * (1.0 + resizeRate));

		pick = Vector2d.Add(release, pickRelease);
	}

	public void ShrinkPickRelease(double resizeRate)
	{
		Vector2d pickRelease = Vector2d.Sub(pick, release);
		double pickReleaseLength = pickRelease.Length();
		if (pickReleaseLength == 0)
		{
			pickRelease = new Vector2d(0, -60);
			pickReleaseLength = pickRelease.Length();
		}
		pickRelease.Normal().Scale(pickReleaseLength * (1.0 - resizeRate));

		pick = Vector2d.Add(release, pickRelease);
	}

	public void rotatePickReleaseLeft(double rotateAngle)
	{
		Vector2d pickRelease = Vector2d.Sub(pick, release);
		pickRelease.RotateLeft(rotateAngle);
		pick = Vector2d.Add(release, pickRelease);
	}

	public void rotatePickReleaseRight(double rotateAngle)
	{
		Vector2d pickRelease = Vector2d.Sub(pick, release);
		pickRelease.RotateRight(rotateAngle);
		pick = Vector2d.Add(release, pickRelease);
	}


	public void ShootCue(float power)
	{
		Vector2d cueNewSpeed = Vector2d.Scale(Vector2d.Sub(this.release, this.pick).Normal(), shnoodI.Common.Constants.Variables.maxCueHitSpeed * power);
		this.pick = new Vector2d(0,0);
		this.release = new Vector2d(cueNewSpeed);

		if (gameState != GameState.RunTurn)
		{
			table.balls.get(0).SpeedP = Vector2d.Sub(release, pick).Scale(shnoodI.Common.Constants.Variables.fireCuePowerFactor);
			pick = new Vector2d();
			release = new Vector2d();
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

	public synchronized void addEventListener(IEventListenerPlaySound listener)  {
		_listeners.add(listener);
	}
	public synchronized void removeEventListener(IEventListenerPlaySound listener)   {
		_listeners.remove(listener);
	}

	// call this method whenever you want to notify
	//the event listeners of the particular event
	private synchronized void fireEvent_PlaySound(int soundID, float volume) {
		EventClassPlaySound event = new EventClassPlaySound(this, soundID, volume);

		for (EventListener listener : _listeners) {
			((IEventListenerPlaySound)listener).handlePlaySound(event);
		}

	}






	GameState stateBeforeSwitchingToMenu;
	public void SwitchMenuInGame() {
		if (gameState != GameState.Paused)
		{
			stateBeforeSwitchingToMenu = gameState;
			gameState = GameState.Paused;
		}
		else
		{
			gameState =  stateBeforeSwitchingToMenu;
		} 
	}
}
















