package shnoodI.Logic;

import java.io.Serializable;
import java.util.Vector;

import shnoodI.Common.Ball;
import shnoodI.Common.BallState;
import shnoodI.Common.BallType;
import shnoodI.Common.Collision;
import shnoodI.Common.CollisionBallToBallReaction;
import shnoodI.Common.Constants;
import shnoodI.Common.Funcs;
import shnoodI.Common.GamePlayerQueue;
import shnoodI.Common.GameState;
import shnoodI.Common.Player;
import shnoodI.Common.Pot;
import shnoodI.Common.Wall;
import shnoodI.Common.vector2d;
import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.Rect;


public class ShnoodIGame implements Serializable{

	/* unique id so the state of the game can be saved and restored */
	private static final long serialVersionUID = 1L;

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



	int oldNumOfBalls;
	public Collision DoGameLoop()
	{
		switch (gameState)
		{
		case Stop:
			//gameState = GameState.Initialize;//temporary
			break;

		case Menu:
			break;

		case Initialize:
			//init game
			gameState = GameState.Start;
			break;

		case Start:
			gameState = GameState.WaitForPlayerInput;
			break;

		case WaitForPlayerInput:
			oldNumOfBalls = turnQueue.Current().OwnedBalls.size(); //save last score
			break;

		case RunTurn:
			if (IsGameEnded())
			{
				gameState = GameState.End;
			}
			else if (!IsGameDynamic())
			{
				//if player potted one ball or more
				if (turnQueue.Current().OwnedBalls.size() < oldNumOfBalls)
				{
					//stay at current turn
				}
				else
				{
					turnQueue.Next();
				}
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

		DoGameLogic();

		return this.currentCollision;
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

	private void DoGameLogic()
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

	private void UpdateBallPhysicsByTTC()
	{
		for (Integer i = 0; i < bd.size(); i++)
		{
			//do move
			bd.get(i).Location.X += bd.get(i).Speed.X * this.currentCollision.TTC;
			bd.get(i).Location.Y += bd.get(i).Speed.Y * this.currentCollision.TTC;

			////addetive randomize speed
			//bd[i].SpeedP.X += (Funcs.rand.NextDouble() - 0.5) * Constants.EPSILON * 100;
			//bd[i].SpeedP.Y += (Funcs.rand.NextDouble() - 0.5) * Constants.EPSILON * 100;
		}

		if (this.currentCollision.closestHitBallIndex != -1)
		{
			Ball b1 = bd.get(this.currentCollision.closestHitBallIndex);
			if (this.currentCollision.hitWithBallWallWalltip == 0)
			{
				Ball b2 = bd.get(this.currentCollision.targetIndex);
				CollisionBallToBallReaction colBtBR = ShnoodIPhysics.CollisionWithBallReaction(b1, b2);
				b1.SpeedP = colBtBR.Ball1SpeedAfter;
				b2.SpeedP = colBtBR.Ball2SpeedAfter;
			}
			else if (this.currentCollision.hitWithBallWallWalltip == 1)
			{
				Wall w = walls.get(this.currentCollision.targetIndex);
				vector2d ballSpeedAfter = ShnoodIPhysics.CollisionWithWallReaction(b1, vector2d.Sub(w.P2, w.P1).Normal());
				b1.SpeedP = ballSpeedAfter;
			}
			else //(hitWithBallWallWalltip == 2)
			{
				Wall w = walls.get(this.currentCollision.targetIndex);
				vector2d ballSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(b1, vector2d.Sub(b1.Location, w.P1));
				b1.SpeedP = ballSpeedAfter;
			}
		}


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

	private Collision CheckForCollisionAndGetTTC()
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
		double maxCueHitSpeed = 400f;

		vector2d cueNewSpeed = vector2d.Scale(vector2d.Sub(this.release, this.pick).Normal(), maxCueHitSpeed * power);
		this.pick = new vector2d(0,0);
		this.release = new vector2d(cueNewSpeed);
		
		if (gameState != GameState.RunTurn)
		{
			bd.get(0).SpeedP = vector2d.Sub(release, pick).Scale(0.1);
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


	//public class ShnoodIFactory {

	public Vector<Wall> WallSet_Complex(float h, int wallsColor, int maxX, int maxY)
	{
		Vector<Wall> walls = new Vector<Wall>(); 
		//create complex  table with double crossing walls
		walls = new Vector<Wall>();
		walls.add(new Wall(new vector2d(-(maxX / 2 - h), -(maxY / 2 - h)), new vector2d(-(maxX / 4 - h), 0), wallsColor));
		walls.add(new Wall(new vector2d(-(maxX / 4 - h), 0), new vector2d(-(maxX / 2 - h), (maxY / 2 - h)), wallsColor));
		walls.add(new Wall(new vector2d(-(maxX / 2 - h), (maxY / 2 - h)), new vector2d((maxX / 2 - h), (maxY / 2 - h)), wallsColor));
		walls.add(new Wall(new vector2d((maxX / 2 - h), (maxY / 2 - h)), new vector2d((maxX / 4 - h), 0), wallsColor));
		walls.add(new Wall(new vector2d((maxX / 4 - h), 0), new vector2d((maxX / 2 - h), -(maxY / 2 - h)), wallsColor));
		walls.add(new Wall(new vector2d((maxX / 2 - h), -(maxY / 2 - h)), new vector2d(-(maxX / 2 - h), -(maxY / 2 - h)), wallsColor));

		for (Integer i = 0; i < walls.size(); i++)
		{
			Wall w = walls.get(i);
			w.P1 = new vector2d(w.P1.X + maxX / 2, w.P1.Y + maxY / 2);
			w.P2 = new vector2d(w.P2.X + maxX / 2, w.P2.Y + maxY / 2);

		}

		return walls;
	}

	public Vector<Wall> WallSet_Single(float h, int wallsColor, int maxX, int maxY)
	{
		Vector<Wall> walls = new Vector<Wall>(); 
		//create complex  table with double crossing walls
		walls = new Vector<Wall>();
		walls.add(new Wall(new vector2d(-(maxX / 2 - h), -(maxY / 2 - h)), new vector2d(-(maxX / 4 - h), 0), wallsColor));
		walls.add(new Wall(new vector2d(-(maxX / 4 - h), 0), new vector2d(-(maxX / 2 - h), -(maxY / 2 - h)), wallsColor));

		for (Integer i = 0; i < walls.size(); i++)
		{
			Wall w = walls.get(i);
			w.P1 = new vector2d(w.P1.X + maxX / 2, w.P1.Y + maxY / 2);
			w.P2 = new vector2d(w.P2.X + maxX / 2, w.P2.Y + maxY / 2);

		}
		return walls;
	}

	public Vector<Wall> WallSet_SingleDoubleSided(float h, int wallsColor, int maxX, int maxY)
	{
		Vector<Wall> walls = new Vector<Wall>(); 
		//create complex  table with double crossing walls
		walls = new Vector<Wall>();
		walls.add(new Wall(new vector2d(-(maxX / 2 - h), -(maxY / 2 - h)), new vector2d(-(maxX / 4 - h), 0), wallsColor));
		walls.add(new Wall(new vector2d(-(maxX / 4 - h), 0), new vector2d(-(maxX / 2 - h), -(maxY / 2 - h)), wallsColor));

		for (Integer i = 0; i < walls.size(); i++)
		{
			Wall w = walls.get(i);
			w.P1 = new vector2d(w.P1.X + maxX / 2, w.P1.Y + maxY / 2);
			w.P2 = new vector2d(w.P2.X + maxX / 2, w.P2.Y + maxY / 2);

		}
		return walls;
	}

	public Vector<Wall> WallSet_Simple(Integer wallsize, int wallsColor, int maxX, int maxY)
	{
		Vector<Wall> walls = new Vector<Wall>(); 
		//make simple tilted table with single crossing walls
		walls = new Vector<Wall>();
		walls.add(new Wall(new vector2d(wallsize, wallsize), new vector2d(wallsize, maxY - wallsize), wallsColor));
		walls.add(new Wall(new vector2d(wallsize, maxY - wallsize), new vector2d(maxX - wallsize, maxY - wallsize), wallsColor));
		walls.add(new Wall(new vector2d(maxX - wallsize, maxY - wallsize), new vector2d(maxX - wallsize, wallsize), wallsColor));
		walls.add(new Wall(new vector2d(maxX - wallsize, wallsize), new vector2d(wallsize, wallsize), wallsColor));

		for (Integer i = 0; i < walls.size(); i++)
		{
			Wall w = walls.get(i);
			double ph0 = Math.PI / 30;
			double cos0 = Math.cos(ph0);
			double sin0 = Math.sin(ph0);

			//w.P1.Location.Location.X = w.P1.Location.Location.X * (float)cos0 - w.P1.Location.Y * (float)sin0;
			//w.P1.Location.Y = w.P1.Location.Location.X * (float)sin0 + w.P1.Location.Y * (float)cos0;
			w.P1 = new vector2d(w.P1.X * cos0 - w.P1.Y * sin0, w.P1.X * sin0 + w.P1.Y * cos0);
			w.P2 = new vector2d(w.P2.X * cos0 - w.P2.Y * sin0, w.P2.X * sin0 + w.P2.Y * cos0);

		}
		return walls;
	}



	public Vector<Ball> BallSet_Random(Integer ballCount, Integer startHp, int maxX, int maxY)
	{
		Vector<Ball> bd = new Vector<Ball>();

		for (Integer i = 0; i < ballCount; i++)
		{
			Ball bdi = new Ball();

			bdi.Location = new vector2d(Funcs.randNext(1 + 100, maxX - 100), Funcs.randNext(1 + 100, maxY - 100));
			bdi.Speed = new vector2d(Funcs.randNext(-5, 5) * 2, Funcs.randNext(-5, 5) * 2);
			bdi.SpeedP = new vector2d(bdi.Speed.X, bdi.Speed.Y);
			bdi.Radious = Funcs.randNext(10, 20);
			bdi.Mass = Math.PI * Funcs.pow2(bdi.Radious);
			Integer r = Funcs.rand.nextInt() * 255;
			Integer g = Funcs.rand.nextInt() * 255;
			Integer b = Funcs.rand.nextInt() * 255;
			bdi.Color = Color.rgb(r, g, b);
			bdi.State = BallState.Alive;
			bdi.Type = BallType.Dynamic;
			bdi.IsInvincible = false;
			bdi.Health = startHp;

			bd.add(bdi);
		}
		return bd;
	}

	public Vector<Ball> BallSet_TriangleRack(Integer ballPackSize, Integer ballSize, Integer startHp, int maxX, Integer maxY)
	{
		Vector<Ball> bd = new Vector<Ball>();

		double ballSizeEpsilon = (double)ballSize / 15;

		Integer xTeta = maxX / 2 - (ballPackSize - 1) * ballSize;
		Integer yTeta = 6 * ballSize;

		Integer tempX;
		Integer tempY;

		//set cue ball
		tempX = maxX / 2;
		tempY = maxY - yTeta;

		Ball bdc = new Ball();

		bdc.Location = new vector2d(tempX, tempY);
		bdc.Speed = new vector2d(0, 0);
		bdc.SpeedP = new vector2d(bdc.Speed.X, bdc.Speed.Y);
		bdc.Radious = ballSize - ballSizeEpsilon;
		bdc.Mass = Math.PI * Funcs.pow2(bdc.Radious);
		bdc.Color = Color.BLACK;
		bdc.Health = startHp;
		bdc.State = BallState.Alive;
		bdc.Type = BallType.Dynamic;
		bdc.IsInvincible = false;
		bd.add(bdc);


		//set ball rack;
		tempX = xTeta;
		tempY = yTeta;
		for (Integer i = 0; i < ballPackSize; i++)
		{
			tempX = xTeta + i * ballSize;
			tempY = yTeta + (int)((double)(i * 2 * ballSize) * Math.sin(Math.PI / 3));
			for (Integer j = i; j < ballPackSize; j++)
			{
				Ball bdi = new Ball();

				bdi.Location = new vector2d(tempX, tempY);
				bdi.Speed = new vector2d(0 /*Funcs.rand.NextDouble() * EPSILON*/, 0 /*Funcs.rand.NextDouble() * EPSILON*/);
				bdi.SpeedP = new vector2d(bdi.Speed.X, bdi.Speed.Y);
				bdi.Radious = ballSize - ballSizeEpsilon;
				bdi.Mass = Math.PI * Funcs.pow2(bdi.Radious);
				Integer r = Funcs.rand.nextInt() * 255;
				Integer g = Funcs.rand.nextInt() * 255;
				Integer b = Funcs.rand.nextInt() * 255;
				bdi.Color = Color.rgb(r, g, b);
				bdc.State = BallState.Alive;
				bdc.Type = BallType.Dynamic;
				bdi.IsInvincible = false;
				bdi.Health = startHp;
				bd.add(bdi);

				tempX += 2 * ballSize;

			}
		}

		return bd;
	}

	public Ball BallSet_Single(double ballSize, Integer startHp, PointF Location, Integer color)
	{
		//set cue ball
		//tempX = maxX / 2;
		//tempY = maxY - yTeta;
		double ballSizeEpsilon = (double)ballSize / 15;

		Ball bdc = new Ball();

		bdc.Location = new vector2d(Location.x, Location.y);
		bdc.Speed = new vector2d(0 /*Funcs.rand.NextDouble() * EPSILON*/, 0 /*Funcs.rand.NextDouble() * EPSILON*/);
		bdc.SpeedP = new vector2d(bdc.Speed.X, bdc.Speed.Y);
		bdc.Radious = ballSize - ballSizeEpsilon;
		bdc.Mass = Math.PI * Funcs.pow2(bdc.Radious);
		bdc.Color = color;
		bdc.Health = startHp;
		bdc.State = BallState.Alive;
		bdc.Type = BallType.Dynamic;
		bdc.IsInvincible = true;

		return bdc;
	}

	public Vector<Ball> BallSet_Snooker(Integer ballPackSize, double ballSize, Integer startHp, PointF Location, Integer color)
	{
		Vector<Ball> newbd = new Vector<Ball>();

		double ballSizeEpsilon = (double)ballSize / 15;

		float xTeta = Location.x - (ballPackSize - 1) * (int)ballSize;
		float yTeta = Location.y ;

		float tempX;
		float tempY;

		//set ball rack;
		tempX = xTeta;
		tempY = yTeta;
		for (Integer i = 0; i < ballPackSize; i++)
		{
			tempX = xTeta + i * (int)ballSize;
			tempY = yTeta - (int)((double)(i * 2 * ballSize) * Math.sin(Math.PI / 3));
			for (Integer j = i; j < ballPackSize; j++)
			{
				Ball bdi = new Ball();

				bdi.Location = new vector2d(tempX, tempY);
				bdi.Speed = new vector2d(0 /*Funcs.rand.NextDouble() * EPSILON*/, 0 /*Funcs.rand.NextDouble() * EPSILON*/);
				bdi.SpeedP = new vector2d(bdi.Speed.X, bdi.Speed.Y);
				bdi.Radious = ballSize - ballSizeEpsilon;
				bdi.Mass = Math.PI * Funcs.pow2(bdi.Radious);
				bdi.Color = color;
				bdi.Health = startHp;
				bdi.State = BallState.Alive;
				bdi.Type = BallType.Dynamic;
				bdi.IsInvincible = false;

				newbd.add(bdi);

				tempX += 2 * (int)ballSize;

			}
		}

		return newbd;

	}

	public Vector<Ball> BallSet_Snooker_With_Pots(Integer ballPackSize, Integer ballSize, Integer tb_startHpValue, int maxX, Integer maxY)
	{
		Vector<Ball> bd = new Vector<Ball>();

		Integer startHp = tb_startHpValue;

		double ballSizeEpsilon = (double)ballSize / 15;

		Integer xTeta = maxX / 2 - (ballPackSize - 1) * ballSize;
		Integer yTeta = 6 * ballSize;

		Integer tempX;
		Integer tempY;

		//set cue ball
		tempX = maxX / 2;
		tempY = maxY - yTeta;

		Ball bdc = new Ball();

		bdc.Location = new vector2d(tempX, tempY);
		bdc.Speed = new vector2d(0 /*Funcs.rand.NextDouble() * EPSILON*/, 0 /*Funcs.rand.NextDouble() * EPSILON*/);
		bdc.SpeedP = new vector2d(bdc.Speed.X, bdc.Speed.Y);
		bdc.Radious = ballSize - ballSizeEpsilon;
		bdc.Mass = Math.PI * Funcs.pow2(bdc.Radious);
		bdc.Color = Color.WHITE;
		bdc.Health = startHp;
		bdc.State = BallState.Alive;
		bdc.Type = BallType.Dynamic;
		bdc.IsInvincible = true;
		bd.add(bdc);


		//set ball rack;
		tempX = xTeta;
		tempY = yTeta;
		for (Integer i = 0; i < ballPackSize; i++)
		{
			tempX = xTeta + i * ballSize;
			tempY = yTeta + (int)((double)(i * 2 * ballSize) * Math.sin(Math.PI / 3));
			for (Integer j = i; j < ballPackSize; j++)
			{
				Ball bdi = new Ball();

				bdi.Location = new vector2d(tempX, tempY);
				bdi.Speed = new vector2d(0 /*Funcs.rand.NextDouble() * EPSILON*/, 0 /*Funcs.rand.NextDouble() * EPSILON*/);
				bdi.SpeedP = new vector2d(bdc.Speed.X, bdc.Speed.Y);
				bdi.Radious = ballSize - ballSizeEpsilon;
				bdi.Mass = Math.PI * Funcs.pow2(bdi.Radious);
				bdi.Color = Color.RED;
				bdi.Health = startHp;
				bdc.State = BallState.Alive;
				bdc.Type = BallType.Dynamic;
				bdi.IsInvincible = false;

				bd.add(bdi);

				tempX += 2 * ballSize;

			}
		}


		return bd;
	}


	public void Table_PoolTable(double tableBoundsOffset, double potsRadious, int potsColor, int wallsColor)
	{
		//double so = 12;//l1
		//double pr = 18;//l2
		
		//create pots on the table
		Pot pt1 = new Pot(); 
		pt1.Location = new vector2d(tableBoundsOffset + potsRadious, tableBoundsOffset + potsRadious); 
		pt1.Radious = potsRadious;  pt1.Color = potsColor;
		pt1.Direction = Math.PI / 4.0;
		Pot pt2 = new Pot(); 
		pt2.Location = new vector2d((double)gameViewBounds.width() - (tableBoundsOffset + potsRadious), tableBoundsOffset + potsRadious); 
		pt2.Radious = potsRadious;  pt2.Color = potsColor;
		pt2.Direction = Math.PI / 4.0 * 3;
		Pot pt3 = new Pot(); 
		pt3.Location = new vector2d((double)gameViewBounds.width() - (tableBoundsOffset + potsRadious), (double)gameViewBounds.height() - (tableBoundsOffset + potsRadious)); 
		pt3.Radious = potsRadious;  pt3.Color = potsColor;
		pt3.Direction = Math.PI / 4.0 * 5;
		Pot pt4 = new Pot(); 
		pt4.Location = new vector2d(tableBoundsOffset + potsRadious, (double)gameViewBounds.height() - (tableBoundsOffset + potsRadious)); 
		pt4.Radious = potsRadious;  pt4.Color = potsColor;
		pt4.Direction = Math.PI / 4.0 * 7;
		Pot pt5 = new Pot(); 
		pt5.Location = new vector2d((double)gameViewBounds.width() - (tableBoundsOffset + potsRadious), 0.5 * (double)gameViewBounds.height()); 
		pt5.Radious = potsRadious; pt5.Color = potsColor;
		pt5.Direction = Math.PI;
		Pot pt6 = new Pot(); 
		pt6.Location = new vector2d(tableBoundsOffset + potsRadious, 0.5 * (double)gameViewBounds.height()); 
		pt6.Radious = potsRadious;  pt6.Color = potsColor;
		pt6.Direction = 0.0;

		pots = new Vector<Pot>(); 
		pots.add(pt1);
		pots.add(pt2);
		pots.add(pt3);
		pots.add(pt4);
		pots.add(pt5);
		pots.add(pt6);



		double middlePotOpenAngle = Math.PI / 12;
		double distProjAtX = pt5.Radious * (2 * Math.cos(middlePotOpenAngle) - 1);
		vector2d RightOffset = new vector2d(distProjAtX, 0.0);
		vector2d LeftOffset = new vector2d(-distProjAtX, 0.0);

		Wall protoWall1 = new Wall(new vector2d(0, potsRadious), new vector2d(1.3 * potsRadious, potsRadious), wallsColor);
		Wall protoWall2 = new Wall(new vector2d(1.3 * potsRadious, -potsRadious), new vector2d(0, -potsRadious), wallsColor);

		//Wall protoWallSides1 = new Wall(new vector2d(0, pr), new vector2d(pr, pr * Math.Sqrt(2)));
		//Wall protoWallSides2 = new Wall(new vector2d(pr, -pr * Math.Sqrt(2)), new vector2d(0, -pr));

		Wall pt1w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt1.Direction).Add(pt1.Location)
				, vector2d.RotateLeft(protoWall1.P2, pt1.Direction).Add(pt1.Location)
				, wallsColor);
		Wall pt1w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt1.Direction).Add(pt1.Location)
				, vector2d.RotateLeft(protoWall2.P2, pt1.Direction).Add(pt1.Location)
				, wallsColor);

		Wall pt2w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt2.Direction).Add(pt2.Location)
				, vector2d.RotateLeft(protoWall1.P2, pt2.Direction).Add(pt2.Location)
				, wallsColor);
		Wall pt2w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt2.Direction).Add(pt2.Location)
				, vector2d.RotateLeft(protoWall2.P2, pt2.Direction).Add(pt2.Location)
				, wallsColor);

		Wall pt3w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt3.Direction).Add(pt3.Location)
				, vector2d.RotateLeft(protoWall1.P2, pt3.Direction).Add(pt3.Location)
				, wallsColor);
		Wall pt3w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt3.Direction).Add(pt3.Location)
				, vector2d.RotateLeft(protoWall2.P2, pt3.Direction).Add(pt3.Location)
				, wallsColor);

		Wall pt4w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt4.Direction).Add(pt4.Location)
				, vector2d.RotateLeft(protoWall1.P2, pt4.Direction).Add(pt4.Location)
				, wallsColor);
		Wall pt4w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt4.Direction).Add(pt4.Location)
				, vector2d.RotateLeft(protoWall2.P2, pt4.Direction).Add(pt4.Location)
				, wallsColor);

		Wall pt5w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt5.Direction).RotateLeft(middlePotOpenAngle).Add(pt5.Location).Add(RightOffset)
				, vector2d.RotateLeft(protoWall1.P2, pt5.Direction).RotateLeft(middlePotOpenAngle).Add(pt5.Location).Add(RightOffset)
				, wallsColor);
		Wall pt5w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt5.Direction).RotateRight(middlePotOpenAngle).Add(pt5.Location).Add(RightOffset)
				, vector2d.RotateLeft(protoWall2.P2, pt5.Direction).RotateRight(middlePotOpenAngle).Add(pt5.Location).Add(RightOffset)
				, wallsColor);
		pt5.Location.Sub(LeftOffset);

		Wall pt6w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt6.Direction).RotateLeft(middlePotOpenAngle).Add(pt6.Location).Add(LeftOffset)
				, vector2d.RotateLeft(protoWall1.P2, pt6.Direction).RotateLeft(middlePotOpenAngle).Add(pt6.Location).Add(LeftOffset)
				, wallsColor);
		Wall pt6w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt6.Direction).RotateRight(middlePotOpenAngle).Add(pt6.Location).Add(LeftOffset)
				, vector2d.RotateLeft(protoWall2.P2, pt6.Direction).RotateRight(middlePotOpenAngle).Add(pt6.Location).Add(LeftOffset)
				, wallsColor);
		pt6.Location.Sub(RightOffset);


		Wall pt1_pt2 = new Wall(new vector2d(pt2w1.P2), new vector2d(pt1w2.P1), wallsColor);
		Wall pt2_pt5 = new Wall(new vector2d(pt5w1.P2), new vector2d(pt2w2.P1), wallsColor);
		Wall pt5_pt3 = new Wall(new vector2d(pt3w1.P2), new vector2d(pt5w2.P1), wallsColor);
		Wall pt3_pt4 = new Wall(new vector2d(pt4w1.P2), new vector2d(pt3w2.P1), wallsColor);
		Wall pt4_pt6 = new Wall(new vector2d(pt6w1.P2), new vector2d(pt4w2.P1), wallsColor);
		Wall pt6_pt1 = new Wall(new vector2d(pt1w1.P2), new vector2d(pt6w2.P1), wallsColor);


		walls = new Vector<Wall>();
		walls.add(pt1w1);
		walls.add(pt1w2);
		walls.add(pt2w1);
		walls.add(pt2w2);
		walls.add(pt3w1);
		walls.add(pt3w2);
		walls.add(pt4w1);
		walls.add(pt4w2);
		walls.add(pt5w1);
		walls.add(pt5w2);
		walls.add(pt6w1);
		walls.add(pt6w2);
		walls.add(pt1_pt2);
		walls.add(pt2_pt5);
		walls.add(pt5_pt3);
		walls.add(pt3_pt4);
		walls.add(pt4_pt6);
		walls.add(pt6_pt1);

	}
	
	
	/*
	public void Table_PoolTable111(double tableBoundOffset, double potsRadious, int potsColor, int wallsColor)
	{


		double middlePotOpenAngle = Math.PI / 12;



		//create pots on the table
		Pot pt_left_bottom = new Pot(); 
		Pot pt_right_bottom = new Pot(); 
		Pot pt_right_top = new Pot(); 
		Pot pt_left_top = new Pot(); 
		Pot pt_right_middle = new Pot(); 
		Pot pt_left_middle = new Pot(); 

		pt_left_bottom.Location = new vector2d(tableBoundOffset + potsRadious, tableBoundOffset + potsRadious); 
		pt_right_bottom.Location = new vector2d((double)gameViewBounds.width() - (tableBoundOffset + potsRadious), tableBoundOffset + potsRadious); 
		pt_right_top.Location = new vector2d((double)gameViewBounds.width() - (tableBoundOffset + potsRadious), (double)gameViewBounds.height() - (tableBoundOffset + potsRadious)); 
		pt_left_top.Location = new vector2d(tableBoundOffset + potsRadious, (double)gameViewBounds.height() - (tableBoundOffset + potsRadious)); 
		pt_right_middle.Location = new vector2d((double)gameViewBounds.width() - (tableBoundOffset + potsRadious), 0.5 * (double)gameViewBounds.height()); 
		pt_left_middle.Location = new vector2d(tableBoundOffset + potsRadious, 0.5 * (double)gameViewBounds.height()); 

		pt_left_bottom.Radious = potsRadious;  pt_left_bottom.Color = potsColor;
		pt_right_bottom.Radious = potsRadious;  pt_right_bottom.Color = potsColor;
		pt_right_top.Radious = potsRadious;  pt_right_top.Color = potsColor;
		pt_left_top.Radious = potsRadious;  pt_left_top.Color = potsColor;
		pt_right_middle.Radious = potsRadious; pt_right_middle.Color = potsColor;
		pt_left_middle.Radious = potsRadious;  pt_left_middle.Color = potsColor;

		pt_left_bottom.Direction = Math.PI / 4.0;
		pt_right_bottom.Direction = Math.PI / 4.0 * 3;
		pt_right_top.Direction = Math.PI / 4.0 * 5;
		pt_left_top.Direction = Math.PI / 4.0 * 7;
		pt_right_middle.Direction = Math.PI;
		pt_left_middle.Direction = 0.0;

		pots = new Vector<Pot>(); 
		pots.add(pt_left_bottom);
		pots.add(pt_right_bottom);
		pots.add(pt_right_top);
		pots.add(pt_left_top);
		pots.add(pt_right_middle);
		pots.add(pt_left_middle);


		vector2d protoVec = new vector2d(1 * potsRadious , 0);

		pt_right_middle.Location.Sub(new vector2d(protoVec).RotateLeft(pt_right_middle.Direction).Scale(0.5));
		pt_left_middle.Location.Sub(new vector2d(protoVec).RotateLeft(pt_left_middle.Direction).Scale(0.5));


		Wall protoWall1 = new Wall(new vector2d(0, potsRadious), 
				new vector2d(0, potsRadious).Add(protoVec), 
				wallsColor);
		Wall protoWall2 = new Wall(new vector2d(0, -potsRadious).Add(protoVec), 
				new vector2d(0, -potsRadious), 
				wallsColor);

		double middlePotsRaysCommonLength = protoVec.Length() / Math.cos(middlePotOpenAngle);



		Wall protoMiddleWall1 = new Wall(new vector2d(0, potsRadious), 
				new vector2d(protoVec).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).Add(new vector2d(0, potsRadious)),
				wallsColor);
		Wall protoMiddleWall2 = new Wall(new vector2d(protoVec).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).Add(new vector2d(0, -potsRadious)),
				new vector2d(0, -potsRadious), 
				wallsColor);



		Wall pt1w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt_left_bottom.Direction).Add(pt_left_bottom.Location)
				, vector2d.RotateLeft(protoWall1.P2, pt_left_bottom.Direction).Add(pt_left_bottom.Location)
				, wallsColor);
		Wall pt1w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt_left_bottom.Direction).Add(pt_left_bottom.Location)
				, vector2d.RotateLeft(protoWall2.P2, pt_left_bottom.Direction).Add(pt_left_bottom.Location)
				, wallsColor);
		Wall pt1w3 = new Wall(new vector2d(pt1w2.P2),
				new vector2d(pt1w1.P1),
				wallsColor);

		Wall pt2w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt_right_bottom.Direction).Add(pt_right_bottom.Location)
				, vector2d.RotateLeft(protoWall1.P2, pt_right_bottom.Direction).Add(pt_right_bottom.Location)
				, wallsColor);
		Wall pt2w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt_right_bottom.Direction).Add(pt_right_bottom.Location)
				, vector2d.RotateLeft(protoWall2.P2, pt_right_bottom.Direction).Add(pt_right_bottom.Location)
				, wallsColor);
		Wall pt2w3 = new Wall(new vector2d(pt2w2.P2),
				new vector2d(pt2w1.P1),
				wallsColor);

		Wall pt3w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt_right_top.Direction).Add(pt_right_top.Location)
				, vector2d.RotateLeft(protoWall1.P2, pt_right_top.Direction).Add(pt_right_top.Location)
				, wallsColor);
		Wall pt3w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt_right_top.Direction).Add(pt_right_top.Location)
				, vector2d.RotateLeft(protoWall2.P2, pt_right_top.Direction).Add(pt_right_top.Location)
				, wallsColor);
		Wall pt3w3 = new Wall(new vector2d(pt3w2.P2),
				new vector2d(pt3w1.P1),
				wallsColor);

		Wall pt4w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt_left_top.Direction).Add(pt_left_top.Location)
				, vector2d.RotateLeft(protoWall1.P2, pt_left_top.Direction).Add(pt_left_top.Location)
				, wallsColor);
		Wall pt4w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt_left_top.Direction).Add(pt_left_top.Location)
				, vector2d.RotateLeft(protoWall2.P2, pt_left_top.Direction).Add(pt_left_top.Location)
				, wallsColor);
		Wall pt4w3 = new Wall(new vector2d(pt4w2.P2),
				new vector2d(pt4w1.P1),
				wallsColor);


		//		Wall pt5w1 = new Wall(new vector2d(protoWall1.P1).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location), 
		//				  new vector2d(protoWall1.P2).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		//				  wallsColor);
		//Wall pt5w2 = new Wall(new vector2d(protoWall2.P1).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		//				  new vector2d(protoWall2.P2).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		//				  wallsColor);
		//Wall pt5w3 = new Wall(new vector2d(pt5w2.P2),
		//		 		  new vector2d(pt5w1.P1),
		//		 		  wallsColor);
		//
		//Wall pt6w1 = new Wall(new vector2d(protoWall1.P1).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		//				  new vector2d(protoWall1.P2).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		//				  wallsColor);
		//Wall pt6w2 = new Wall(new vector2d(protoWall2.P1).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		//				  new vector2d(protoWall2.P2).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		//				  wallsColor);
		//Wall pt6w3 = new Wall(new vector2d(pt6w2.P2),
		//	 			  new vector2d(pt6w1.P1),
		//	 			  wallsColor);

		Wall pt5w1 = new Wall(new vector2d(protoMiddleWall1.P1).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location), 
				new vector2d(protoMiddleWall1.P2).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
				wallsColor);
		Wall pt5w2 = new Wall(new vector2d(protoMiddleWall2.P1).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
				new vector2d(protoMiddleWall2.P2).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
				wallsColor);
		Wall pt5w3 = new Wall(new vector2d(pt5w2.P2),
				new vector2d(pt5w1.P1),
				wallsColor);

		Wall pt6w1 = new Wall(new vector2d(protoMiddleWall1.P1).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
				new vector2d(protoMiddleWall1.P2).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
				wallsColor);
		Wall pt6w2 = new Wall(new vector2d(protoMiddleWall2.P1).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
				new vector2d(protoMiddleWall2.P2).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
				wallsColor);
		Wall pt6w3 = new Wall(new vector2d(pt6w2.P2),
				new vector2d(pt6w1.P1),
				wallsColor);


		Wall pt1_pt2 = new Wall(new vector2d(pt2w1.P2), new vector2d(pt1w2.P1), wallsColor);
		Wall pt2_pt5 = new Wall(new vector2d(pt5w1.P2), new vector2d(pt2w2.P1), wallsColor);
		Wall pt5_pt3 = new Wall(new vector2d(pt3w1.P2), new vector2d(pt5w2.P1), wallsColor);
		Wall pt3_pt4 = new Wall(new vector2d(pt4w1.P2), new vector2d(pt3w2.P1), wallsColor);
		Wall pt4_pt6 = new Wall(new vector2d(pt6w1.P2), new vector2d(pt4w2.P1), wallsColor);
		Wall pt6_pt1 = new Wall(new vector2d(pt1w1.P2), new vector2d(pt6w2.P1), wallsColor);


		walls = new Vector<Wall>();

		walls.add(pt1w1);
		walls.add(pt1w2);
		walls.add(pt1w3);

		walls.add(pt2w1);
		walls.add(pt2w2);
		walls.add(pt2w3);

		walls.add(pt3w1);
		walls.add(pt3w2);
		walls.add(pt3w3);

		walls.add(pt4w1);
		walls.add(pt4w2);
		walls.add(pt4w3);

		walls.add(pt5w1);
		walls.add(pt5w2);
		walls.add(pt5w3);

		walls.add(pt6w1);
		walls.add(pt6w2);
		walls.add(pt6w3);

		walls.add(pt1_pt2);
		walls.add(pt2_pt5);
		walls.add(pt5_pt3);
		walls.add(pt3_pt4);
		walls.add(pt4_pt6);
		walls.add(pt6_pt1);

		//test code //vector2d intersect = Wall.WallLinesIntersectionPoint(pt1w2, new Wall(new vector2d(pt1w2.P1), new vector2d(pt2w1.P2), Color.BLACK));
	}


	public void Table_PoolTable222(double potsRadious, int potsColor, int wallsColor)
	{
		
		double middlePotOpenAngle = Math.PI / 12;



		//create pots on the table
		Pot pt_left_bottom = new Pot(); 
		Pot pt_right_bottom = new Pot(); 
		Pot pt_right_top = new Pot(); 
		Pot pt_left_top = new Pot(); 
		Pot pt_right_middle = new Pot(); 
		Pot pt_left_middle = new Pot(); 

		
		
		pt_left_bottom.Location 	= new vector2d(potsRadious								     , potsRadious									  ); 
		pt_right_bottom.Location 	= new vector2d((double)gameViewBounds.width() - potsRadious  , potsRadious									  ); 
		pt_right_top.Location 		= new vector2d((double)gameViewBounds.width() - potsRadious	 , (double)gameViewBounds.height() - potsRadious  ); 
		pt_left_top.Location 		= new vector2d(potsRadious									 , (double)gameViewBounds.height() - potsRadious  ); 
		pt_right_middle.Location 	= new vector2d((double)gameViewBounds.width() - potsRadious  , (double)gameViewBounds.height() * 0.5  		  ); 
		pt_left_middle.Location 	= new vector2d(potsRadious									 , (double)gameViewBounds.height() * 0.5		  ); 

		pt_left_bottom.Radious = potsRadious;  pt_left_bottom.Color = potsColor;
		pt_right_bottom.Radious = potsRadious;  pt_right_bottom.Color = potsColor;
		pt_right_top.Radious = potsRadious;  pt_right_top.Color = potsColor;
		pt_left_top.Radious = potsRadious;  pt_left_top.Color = potsColor;
		pt_right_middle.Radious = potsRadious; pt_right_middle.Color = potsColor;
		pt_left_middle.Radious = potsRadious;  pt_left_middle.Color = potsColor;

		pt_left_bottom.Direction = Math.PI / 4.0;
		pt_right_bottom.Direction = Math.PI / 4.0 * 3;
		pt_right_top.Direction = Math.PI / 4.0 * 5;
		pt_left_top.Direction = Math.PI / 4.0 * 7;
		pt_right_middle.Direction = Math.PI;
		pt_left_middle.Direction = 0.0;

		pots = new Vector<Pot>(); 
		pots.add(pt_left_bottom);
		pots.add(pt_right_bottom);
		pots.add(pt_right_top);
		pots.add(pt_left_top);
		pots.add(pt_right_middle);
		pots.add(pt_left_middle);


		vector2d protoVec = new vector2d(1 * potsRadious , 0);

		pt_right_middle.Location.Sub(new vector2d(protoVec).RotateLeft(pt_right_middle.Direction).Scale(0.5));
		pt_left_middle.Location.Sub(new vector2d(protoVec).RotateLeft(pt_left_middle.Direction).Scale(0.5));


		Wall protoWall1 = new Wall(new vector2d(0, potsRadious), 
				new vector2d(0, potsRadious).Add(protoVec), 
				wallsColor);
		Wall protoWall2 = new Wall(new vector2d(0, -potsRadious).Add(protoVec), 
				new vector2d(0, -potsRadious), 
				wallsColor);

		double middlePotsRaysCommonLength = protoVec.Length() / Math.cos(middlePotOpenAngle);



		Wall protoMiddleWall1 = new Wall(new vector2d(0, potsRadious), 
				new vector2d(protoVec).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).Add(new vector2d(0, potsRadious)),
				wallsColor);
		Wall protoMiddleWall2 = new Wall(new vector2d(protoVec).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).Add(new vector2d(0, -potsRadious)),
				new vector2d(0, -potsRadious), 
				wallsColor);



		Wall pt1w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt_left_bottom.Direction).Add(pt_left_bottom.Location)
				, vector2d.RotateLeft(protoWall1.P2, pt_left_bottom.Direction).Add(pt_left_bottom.Location)
				, wallsColor);
		Wall pt1w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt_left_bottom.Direction).Add(pt_left_bottom.Location)
				, vector2d.RotateLeft(protoWall2.P2, pt_left_bottom.Direction).Add(pt_left_bottom.Location)
				, wallsColor);
		Wall pt1w3 = new Wall(new vector2d(pt1w2.P2),
				new vector2d(pt1w1.P1),
				wallsColor);

		Wall pt2w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt_right_bottom.Direction).Add(pt_right_bottom.Location)
				, vector2d.RotateLeft(protoWall1.P2, pt_right_bottom.Direction).Add(pt_right_bottom.Location)
				, wallsColor);
		Wall pt2w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt_right_bottom.Direction).Add(pt_right_bottom.Location)
				, vector2d.RotateLeft(protoWall2.P2, pt_right_bottom.Direction).Add(pt_right_bottom.Location)
				, wallsColor);
		Wall pt2w3 = new Wall(new vector2d(pt2w2.P2),
				new vector2d(pt2w1.P1),
				wallsColor);

		Wall pt3w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt_right_top.Direction).Add(pt_right_top.Location)
				, vector2d.RotateLeft(protoWall1.P2, pt_right_top.Direction).Add(pt_right_top.Location)
				, wallsColor);
		Wall pt3w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt_right_top.Direction).Add(pt_right_top.Location)
				, vector2d.RotateLeft(protoWall2.P2, pt_right_top.Direction).Add(pt_right_top.Location)
				, wallsColor);
		Wall pt3w3 = new Wall(new vector2d(pt3w2.P2),
				new vector2d(pt3w1.P1),
				wallsColor);

		Wall pt4w1 = new Wall(vector2d.RotateLeft(protoWall1.P1, pt_left_top.Direction).Add(pt_left_top.Location)
				, vector2d.RotateLeft(protoWall1.P2, pt_left_top.Direction).Add(pt_left_top.Location)
				, wallsColor);
		Wall pt4w2 = new Wall(vector2d.RotateLeft(protoWall2.P1, pt_left_top.Direction).Add(pt_left_top.Location)
				, vector2d.RotateLeft(protoWall2.P2, pt_left_top.Direction).Add(pt_left_top.Location)
				, wallsColor);
		Wall pt4w3 = new Wall(new vector2d(pt4w2.P2),
				new vector2d(pt4w1.P1),
				wallsColor);


		//		Wall pt5w1 = new Wall(new vector2d(protoWall1.P1).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location), 
		//				  new vector2d(protoWall1.P2).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		//				  wallsColor);
		//Wall pt5w2 = new Wall(new vector2d(protoWall2.P1).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		//				  new vector2d(protoWall2.P2).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		//				  wallsColor);
		//Wall pt5w3 = new Wall(new vector2d(pt5w2.P2),
		//		 		  new vector2d(pt5w1.P1),
		//		 		  wallsColor);
		//
		//Wall pt6w1 = new Wall(new vector2d(protoWall1.P1).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		//				  new vector2d(protoWall1.P2).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		//				  wallsColor);
		//Wall pt6w2 = new Wall(new vector2d(protoWall2.P1).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		//				  new vector2d(protoWall2.P2).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		//				  wallsColor);
		//Wall pt6w3 = new Wall(new vector2d(pt6w2.P2),
		//	 			  new vector2d(pt6w1.P1),
		//	 			  wallsColor);

		Wall pt5w1 = new Wall(new vector2d(protoMiddleWall1.P1).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location), 
				new vector2d(protoMiddleWall1.P2).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
				wallsColor);
		Wall pt5w2 = new Wall(new vector2d(protoMiddleWall2.P1).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
				new vector2d(protoMiddleWall2.P2).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
				wallsColor);
		Wall pt5w3 = new Wall(new vector2d(pt5w2.P2),
				new vector2d(pt5w1.P1),
				wallsColor);

		Wall pt6w1 = new Wall(new vector2d(protoMiddleWall1.P1).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
				new vector2d(protoMiddleWall1.P2).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
				wallsColor);
		Wall pt6w2 = new Wall(new vector2d(protoMiddleWall2.P1).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
				new vector2d(protoMiddleWall2.P2).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
				wallsColor);
		Wall pt6w3 = new Wall(new vector2d(pt6w2.P2),
				new vector2d(pt6w1.P1),
				wallsColor);


		Wall pt1_pt2 = new Wall(new vector2d(pt2w1.P2), new vector2d(pt1w2.P1), wallsColor);
		Wall pt2_pt5 = new Wall(new vector2d(pt5w1.P2), new vector2d(pt2w2.P1), wallsColor);
		Wall pt5_pt3 = new Wall(new vector2d(pt3w1.P2), new vector2d(pt5w2.P1), wallsColor);
		Wall pt3_pt4 = new Wall(new vector2d(pt4w1.P2), new vector2d(pt3w2.P1), wallsColor);
		Wall pt4_pt6 = new Wall(new vector2d(pt6w1.P2), new vector2d(pt4w2.P1), wallsColor);
		Wall pt6_pt1 = new Wall(new vector2d(pt1w1.P2), new vector2d(pt6w2.P1), wallsColor);


		walls = new Vector<Wall>();

		walls.add(pt1w1);
		walls.add(pt1w2);
		walls.add(pt1w3);

		walls.add(pt2w1);
		walls.add(pt2w2);
		walls.add(pt2w3);

		walls.add(pt3w1);
		walls.add(pt3w2);
		walls.add(pt3w3);

		walls.add(pt4w1);
		walls.add(pt4w2);
		walls.add(pt4w3);

		walls.add(pt5w1);
		walls.add(pt5w2);
		walls.add(pt5w3);

		walls.add(pt6w1);
		walls.add(pt6w2);
		walls.add(pt6w3);

		walls.add(pt1_pt2);
		walls.add(pt2_pt5);
		walls.add(pt5_pt3);
		walls.add(pt3_pt4);
		walls.add(pt4_pt6);
		walls.add(pt6_pt1);

		//test code //vector2d intersect = Wall.WallLinesIntersectionPoint(pt1w2, new Wall(new vector2d(pt1w2.P1), new vector2d(pt2w1.P2), Color.BLACK));
	}
*/
	//}


}


