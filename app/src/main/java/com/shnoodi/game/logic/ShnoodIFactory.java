package com.shnoodi.game.logic;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.Vector;

import com.shnoodi.game.common.constants.Values;
import com.shnoodi.game.common.constants.Functions;
import com.shnoodi.game.common.enums.BallState;
import com.shnoodi.game.common.enums.BallType;
import com.shnoodi.game.common.enums.GameState;
import com.shnoodi.game.common.events.IEventListenerPlaySound;
import com.shnoodi.game.common.gameobjects.Ball;
import com.shnoodi.game.common.gameobjects.TurnQueue;
import com.shnoodi.game.common.gameobjects.Player;
import com.shnoodi.game.common.gameobjects.Pot;
import com.shnoodi.game.common.gameobjects.Table;
import com.shnoodi.game.common.gameobjects.Wall;
import com.shnoodi.game.common.geometry.Rectangle;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.common.returnobjects.Collision;
import android.graphics.Color;
import android.graphics.PointF;

public class ShnoodIFactory implements IGameFactory {

	public static final ShnoodIFactory INSTANCE = new ShnoodIFactory();

	// --- IGameFactory interface (instance methods delegating to statics) ---

	@Override
	public ShnoodIGame initializeGameLogicObject(int unifieldstartHP,
			double friction, IEventListenerPlaySound soundListener) {
		return initializeGameLogicObject_impl(unifieldstartHP, friction, soundListener);
	}

	@Override
	public ShnoodIGame initializeGameObjects1Player(int rackSize, int ballSize,
			int unifieldstartHP, String p1Name, Vector2d surfaceSize, ShnoodIGame game) {
		return initializeGameObjects1Player_impl(rackSize, ballSize, unifieldstartHP, p1Name, surfaceSize, game);
	}

	@Override
	public ShnoodIGame initializeGameObjects2Players(int rackSize, int ballSize,
			int unifieldstartHP, String p1Name, String p2Name,
			Vector2d surfaceSize, ShnoodIGame game) {
		return initializeGameObjects2Players_impl(rackSize, ballSize, unifieldstartHP, p1Name, p2Name, surfaceSize, game);
	}

	@Override
	public ShnoodIGame initializeGameObjectsShnoodI(int rackSize, int ballSize,
			int unifieldstartHP, String p1Name, Vector2d surfaceSize, ShnoodIGame game) {
		return initializeGameObjectsShnoodI_impl(rackSize, ballSize, unifieldstartHP, p1Name, surfaceSize, game);
	}

	// --- Static implementations ---

	public static ShnoodIGame initializeGameLogicObject_impl(int unifieldstartHP,
			double friction, IEventListenerPlaySound soundListener) {

		ShnoodIGame game = new ShnoodIGame();

		game.table = new Table();
		game.table.balls = new Vector<Ball>();
		game.table.walls = new Vector<Wall>();
		game.table.pots = new Vector<Pot>();
		game.pick = new Vector2d();
		game.release = new Vector2d();
		game.currentCollision = new Collision();
		game.ballPeakHealth = unifieldstartHP;
		game.gameTime = 0;
		game.gameState = GameState.Stop;

		game.friction = friction;
		game.physics = new PhysicsEngine();

		game.addEventListener(soundListener);

		return game;
	}

	public static ShnoodIGame initializeGameObjects2Players_impl(int rackSize,
			int ballSize, int unifieldstartHP, String P1Name, String P2Name,
			Vector2d surfaceSize, ShnoodIGame game) {

		String[] pNames = { P1Name, P2Name };
		Vector<String> playerNames = new Vector<String>(Arrays.asList(pNames));

		Integer[] pColors = { Color.RED, Color.BLUE };
		Vector<Integer> playerColors = new Vector<Integer>(
				Arrays.asList(pColors));

		Vector2d ratio = new Vector2d(surfaceSize.X / Values.referenceSurfaceSize.X, surfaceSize.Y / Values.referenceSurfaceSize.Y);
		double avgRatio = (ratio.X + ratio.Y) / 2.0;

		game.turnQueue = initializeGamePlayers(playerNames, playerColors);
		game.table.gameViewBounds = initializeTableBounds(ratio);
		game.table.pots = initializeGamePots(ratio, avgRatio);
		game.table.walls = initializeGameWalls(ratio);
		game.table.balls = initializeGameBalls(rackSize, ballSize * avgRatio,
				unifieldstartHP, game, ratio);
		game.gameState = GameState.WaitForPlayerInput;
		game.friction = Values.friction;
		game.strategy = new MultiModeStrategy();

		return game;
	}

	public static ShnoodIGame initializeGameObjects1Player_impl(
			int rackSize, int ballSize, int unifieldstartHP, String P1Name,
			Vector2d surfaceSize, ShnoodIGame game) {

		initializeGameObjects2Players_impl(rackSize, ballSize, unifieldstartHP, P1Name, "", surfaceSize, game);
		game.turnQueue.turn.remove(game.turnQueue.getPlayersAsArray()[1]);
		game.turnQueue.Current().Color = Color.WHITE;
		game.turnQueue.Current().OwnedBalls = new Vector<Ball>(game.table.balls.subList(1, game.table.balls.size() - 1));
		for (int i = 1; i < game.table.balls.size(); i++) {
			int index = (int) Math.round(Math.random() * (Values.Colors.length - 1));
			game.table.balls.get(i).Color = Values.Colors[index];
		}
		game.strategy = new SingleModeStrategy();

		return game;
	}

	public static ShnoodIGame initializeGameObjectsShnoodI_impl(
			int rackSize, int ballSize, int unifieldstartHP, String P1Name,
			Vector2d surfaceSize, ShnoodIGame game) {

		initializeGameObjects1Player_impl(rackSize, ballSize, unifieldstartHP, P1Name, surfaceSize, game);
		game.turnQueue.Current().Color = Color.GREEN;
		game.friction = Values.friction / 30;
		game.strategy = new ShnoodIModeStrategy();

		return game;
	}

	private static TurnQueue initializeGamePlayers(
			Vector<String> playersName, Vector<Integer> playersColor) {

		// init game players
		Vector<Player> players = new Vector<Player>();
		for (int i = 0; i < playersName.size(); i++) {
			players.add(new Player(playersName.get(i), 0, playersColor.get(i), null));
		}
		java.util.Queue<Player> playerQueue = new LinkedList<Player>(players);
		
		return new TurnQueue(playerQueue);
	}

	private static Rectangle initializeTableBounds(Vector2d ratio) {

		Vector2d boundingRectangleLocation = new Vector2d(64, 72).MultiplyMatrix(ratio);
		Vector2d boundingRectangleSize = new Vector2d(670, 335).MultiplyMatrix(ratio);

		return new Rectangle(
				(float) boundingRectangleLocation.X,
				(float) boundingRectangleLocation.Y,
				(float) (boundingRectangleLocation.X + boundingRectangleSize.X),
				(float) (boundingRectangleLocation.Y + boundingRectangleSize.Y));
	}

	private static Vector<Pot> initializeGamePots(Vector2d ratio, double avgRatio) {

		double r = 15 * avgRatio;
		Vector2d ptA_loc = new Vector2d(61, 69).MultiplyMatrix(ratio);
		Vector2d ptB_loc = new Vector2d(399, 57).MultiplyMatrix(ratio);
		Vector2d ptC_loc = new Vector2d(737, 69).MultiplyMatrix(ratio);
		Vector2d ptD_loc = new Vector2d(61, 409).MultiplyMatrix(ratio);
		Vector2d ptE_loc = new Vector2d(399, 422).MultiplyMatrix(ratio);
		Vector2d ptF_loc = new Vector2d(737, 409).MultiplyMatrix(ratio);

		Vector<Pot> tablePots = new Vector<Pot>();
		tablePots.add(new Pot(ptA_loc, 0f, r, Color.BLACK));
		tablePots.add(new Pot(ptB_loc, 0f, r, Color.BLACK));
		tablePots.add(new Pot(ptC_loc, 0f, r, Color.BLACK));
		tablePots.add(new Pot(ptD_loc, 0f, r, Color.BLACK));
		tablePots.add(new Pot(ptE_loc, 0f, r, Color.BLACK));
		tablePots.add(new Pot(ptF_loc, 0f, r, Color.BLACK));

		return tablePots;
	}

	private static Vector<Wall> initializeGameWalls(Vector2d ratio) {
		// A
		Vector2d ptA_p1 = new Vector2d(64, 98).MultiplyMatrix(ratio);
		Vector2d ptA_p2 = new Vector2d(47, 76).MultiplyMatrix(ratio);
		Vector2d ptA_p3 = new Vector2d(68, 55).MultiplyMatrix(ratio);
		Vector2d ptA_p4 = new Vector2d(88, 72).MultiplyMatrix(ratio);

		// B
		Vector2d ptB_p1 = new Vector2d(380, 72).MultiplyMatrix(ratio);
		Vector2d ptB_p2 = new Vector2d(384, 51).MultiplyMatrix(ratio);
		Vector2d ptB_p3 = new Vector2d(414, 51).MultiplyMatrix(ratio);
		Vector2d ptB_p4 = new Vector2d(418, 73).MultiplyMatrix(ratio);

		// C
		Vector2d ptC_p1 = new Vector2d(709, 73).MultiplyMatrix(ratio);
		Vector2d ptC_p2 = new Vector2d(730, 55).MultiplyMatrix(ratio);
		Vector2d ptC_p3 = new Vector2d(752, 74).MultiplyMatrix(ratio);
		Vector2d ptC_p4 = new Vector2d(734, 97).MultiplyMatrix(ratio);

		// D
		Vector2d ptD_p1 = new Vector2d(734, 383).MultiplyMatrix(ratio);
		Vector2d ptD_p2 = new Vector2d(751, 402).MultiplyMatrix(ratio);
		Vector2d ptD_p3 = new Vector2d(731, 424).MultiplyMatrix(ratio);
		Vector2d ptD_p4 = new Vector2d(709, 407).MultiplyMatrix(ratio);

		// E
		Vector2d ptE_p1 = new Vector2d(418, 407).MultiplyMatrix(ratio);
		Vector2d ptE_p2 = new Vector2d(414, 427).MultiplyMatrix(ratio);
		Vector2d ptE_p3 = new Vector2d(384, 427).MultiplyMatrix(ratio);
		Vector2d ptE_p4 = new Vector2d(380, 407).MultiplyMatrix(ratio);

		// F
		Vector2d ptF_p1 = new Vector2d(89, 407).MultiplyMatrix(ratio);
		Vector2d ptF_p2 = new Vector2d(68, 423).MultiplyMatrix(ratio);
		Vector2d ptF_p3 = new Vector2d(47, 402).MultiplyMatrix(ratio);
		Vector2d ptF_p4 = new Vector2d(64, 383).MultiplyMatrix(ratio);

		Vector<Vector2d> poligon = new Vector<Vector2d>();
		poligon.add(ptA_p1);
		poligon.add(ptA_p2);
		poligon.add(ptA_p3);
		poligon.add(ptA_p4);
		poligon.add(ptB_p1);
		poligon.add(ptB_p2);
		poligon.add(ptB_p3);
		poligon.add(ptB_p4);
		poligon.add(ptC_p1);
		poligon.add(ptC_p2);
		poligon.add(ptC_p3);
		poligon.add(ptC_p4);
		poligon.add(ptD_p1);
		poligon.add(ptD_p2);
		poligon.add(ptD_p3);
		poligon.add(ptD_p4);
		poligon.add(ptE_p1);
		poligon.add(ptE_p2);
		poligon.add(ptE_p3);
		poligon.add(ptE_p4);
		poligon.add(ptF_p1);
		poligon.add(ptF_p2);
		poligon.add(ptF_p3);
		poligon.add(ptF_p4);

		Vector<Wall> tableWalls = new Vector<Wall>();
		for (int i = 0; i < poligon.size(); i++) {
			tableWalls.add(new Wall(new Vector2d(poligon.get((i + 1)
					% poligon.size())), new Vector2d(poligon.get((i)
					% poligon.size())), Color.BLACK));
		}

		return tableWalls;
	}

	private static Vector<Ball> initializeGameBalls(int rackSize, double scaledBallSize,
			int unifieldstartHP, ShnoodIGame game, Vector2d ratio) {
		// init game balls

		Vector2d cuePosition = new Vector2d(148, 239).MultiplyMatrix(ratio);
		Vector2d p1RackPosition = new Vector2d(567, 155).MultiplyMatrix(ratio);
		Vector2d p2RackPosition = new Vector2d(567, 324).MultiplyMatrix(ratio);

		Vector<Ball> balls = new Vector<Ball>();

		Ball cue = ShnoodIFactory.CreateBallSet_Single(scaledBallSize,
				unifieldstartHP, cuePosition.getPointF(), Color.WHITE);
		balls.add(0, cue);

		Player p1 = (Player) game.turnQueue.turn.toArray()[0];
		Player p2 = (Player) game.turnQueue.turn.toArray()[1];

		Vector<Ball> player1NBalls = ShnoodIFactory.CreateBallSet_Snooker(
				rackSize, scaledBallSize, unifieldstartHP, p1RackPosition, p1.Color,
				Math.PI / 2f);
		p1.OwnedBalls = player1NBalls;

		Vector<Ball> player2NBalls = ShnoodIFactory.CreateBallSet_Snooker(
				rackSize, scaledBallSize, unifieldstartHP, p2RackPosition, p2.Color,
				Math.PI / 2f);
		p2.OwnedBalls = player2NBalls;

		balls.addAll(player1NBalls);
		balls.addAll(player2NBalls);

		return balls;
	}

	private static Ball CreateBallSet_Single(double ballSize, Integer startHp,
			PointF Location, Integer color) {
		double ballSizeEpsilon = (double) ballSize / 15;

		Ball bdc = new Ball();

		bdc.Location = new Vector2d(Location.x, Location.y);
		bdc.Speed = new Vector2d(0 /* Funcs.rand.NextDouble() * EPSILON */, 0 /*
																				 * Funcs
																				 * .
																				 * rand
																				 * .
																				 * NextDouble
																				 * (
																				 * )
																				 * *
																				 * EPSILON
																				 */);
		bdc.SpeedP = new Vector2d(bdc.Speed.X, bdc.Speed.Y);
		bdc.Radious = ballSize - ballSizeEpsilon;
		bdc.Mass = Math.PI * Functions.pow2(bdc.Radious);
		bdc.Color = color;
		bdc.Health = startHp;
		bdc.State = BallState.Alive;
		bdc.Type = BallType.Dynamic;
		bdc.IsInvincible = true;

		return bdc;
	}

	public static Vector<Ball> CreateBallSet_Snooker(Integer ballPackSize,
			double ballSize, Integer startHp, Vector2d Location, Integer color,
			double rotateAndle) {
		Vector<Ball> newbd = new Vector<Ball>();

		double ballSizeEpsilon = (double) ballSize / 15;

		float xTeta = 0;// (ballPackSize - 1) * (int)ballSize;
		float yTeta = 0;

		float tempX;
		float tempY;

		// create ball rack at 0,0;
		tempX = xTeta;
		tempY = yTeta;
		for (Integer i = 0; i < ballPackSize; i++) {
			tempX = xTeta + i * (int) ballSize;
			tempY = yTeta
					- (int) ((double) (i * 2 * ballSize) * Math
							.sin(Math.PI / 3));
			for (Integer j = i; j < ballPackSize; j++) {
				Ball bdi = new Ball();

				bdi.Location = new Vector2d(tempX, tempY);
				bdi.Speed = new Vector2d(
						0 /* Funcs.rand.NextDouble() * EPSILON */, 0 /*
																	 * Funcs.rand
																	 * .
																	 * NextDouble
																	 * () *
																	 * EPSILON
																	 */);
				bdi.SpeedP = new Vector2d(bdi.Speed.X, bdi.Speed.Y);
				bdi.Radious = ballSize - ballSizeEpsilon;
				bdi.Mass = Math.PI * Functions.pow2(bdi.Radious);
				bdi.Color = color;
				bdi.Health = startHp;
				bdi.State = BallState.Alive;
				bdi.Type = BallType.Dynamic;
				bdi.IsInvincible = false;

				newbd.add(bdi);

				tempX += 2 * (int) ballSize;

			}
		}

		// rotate rack by angle
		for (int i = 0; i < newbd.size(); i++) {
			newbd.get(i).Location.RotateLeft(Math.PI / 6f);
		}

		// move rack to position
		for (int i = 0; i < newbd.size(); i++) {
			newbd.get(i).Location.Add(Location);
		}

		return newbd;
	}

	public static Vector<Wall> WallSet_Complex(float h, int wallsColor,
			int maxX, int maxY) {
		Vector<Wall> walls = new Vector<Wall>();
		// create complex table with double crossing walls
		walls = new Vector<Wall>();
		walls.add(new Wall(new Vector2d(-(maxX / 2 - h), -(maxY / 2 - h)),
				new Vector2d(-(maxX / 4 - h), 0), wallsColor));
		walls.add(new Wall(new Vector2d(-(maxX / 4 - h), 0), new Vector2d(
				-(maxX / 2 - h), (maxY / 2 - h)), wallsColor));
		walls.add(new Wall(new Vector2d(-(maxX / 2 - h), (maxY / 2 - h)),
				new Vector2d((maxX / 2 - h), (maxY / 2 - h)), wallsColor));
		walls.add(new Wall(new Vector2d((maxX / 2 - h), (maxY / 2 - h)),
				new Vector2d((maxX / 4 - h), 0), wallsColor));
		walls.add(new Wall(new Vector2d((maxX / 4 - h), 0), new Vector2d(
				(maxX / 2 - h), -(maxY / 2 - h)), wallsColor));
		walls.add(new Wall(new Vector2d((maxX / 2 - h), -(maxY / 2 - h)),
				new Vector2d(-(maxX / 2 - h), -(maxY / 2 - h)), wallsColor));

		for (Integer i = 0; i < walls.size(); i++) {
			Wall w = walls.get(i);
			w.P1 = new Vector2d(w.P1.X + maxX / 2, w.P1.Y + maxY / 2);
			w.P2 = new Vector2d(w.P2.X + maxX / 2, w.P2.Y + maxY / 2);
		}

		return walls;
	}

	public static Vector<Wall> WallSet_Single(float h, int wallsColor,
			int maxX, int maxY) {
		Vector<Wall> walls = new Vector<Wall>();
		// create complex table with double crossing walls
		walls = new Vector<Wall>();
		walls.add(new Wall(new Vector2d(-(maxX / 2 - h), -(maxY / 2 - h)),
				new Vector2d(-(maxX / 4 - h), 0), wallsColor));
		walls.add(new Wall(new Vector2d(-(maxX / 4 - h), 0), new Vector2d(
				-(maxX / 2 - h), -(maxY / 2 - h)), wallsColor));

		for (Integer i = 0; i < walls.size(); i++) {
			Wall w = walls.get(i);
			w.P1 = new Vector2d(w.P1.X + maxX / 2, w.P1.Y + maxY / 2);
			w.P2 = new Vector2d(w.P2.X + maxX / 2, w.P2.Y + maxY / 2);
		}
		return walls;
	}

	public static Vector<Wall> WallSet_SingleDoubleSided(float h,
			int wallsColor, int maxX, int maxY) {
		Vector<Wall> walls = new Vector<Wall>();
		// create complex table with double crossing walls
		walls = new Vector<Wall>();
		walls.add(new Wall(new Vector2d(-(maxX / 2 - h), -(maxY / 2 - h)),
				new Vector2d(-(maxX / 4 - h), 0), wallsColor));
		walls.add(new Wall(new Vector2d(-(maxX / 4 - h), 0), new Vector2d(
				-(maxX / 2 - h), -(maxY / 2 - h)), wallsColor));

		for (Integer i = 0; i < walls.size(); i++) {
			Wall w = walls.get(i);
			w.P1 = new Vector2d(w.P1.X + maxX / 2, w.P1.Y + maxY / 2);
			w.P2 = new Vector2d(w.P2.X + maxX / 2, w.P2.Y + maxY / 2);
		}
		return walls;
	}

	public static Vector<Wall> WallSet_Simple(Integer wallsize, int wallsColor,
			int maxX, int maxY) {
		Vector<Wall> walls = new Vector<Wall>();
		// make simple tilted table with single crossing walls
		walls = new Vector<Wall>();
		walls.add(new Wall(new Vector2d(wallsize, wallsize), new Vector2d(
				wallsize, maxY - wallsize), wallsColor));
		walls.add(new Wall(new Vector2d(wallsize, maxY - wallsize),
				new Vector2d(maxX - wallsize, maxY - wallsize), wallsColor));
		walls.add(new Wall(new Vector2d(maxX - wallsize, maxY - wallsize),
				new Vector2d(maxX - wallsize, wallsize), wallsColor));
		walls.add(new Wall(new Vector2d(maxX - wallsize, wallsize),
				new Vector2d(wallsize, wallsize), wallsColor));

		for (Integer i = 0; i < walls.size(); i++) {
			Wall w = walls.get(i);
			double ph0 = Math.PI / 30;
			double cos0 = Math.cos(ph0);
			double sin0 = Math.sin(ph0);

			w.P1 = new Vector2d(w.P1.X * cos0 - w.P1.Y * sin0, w.P1.X * sin0
					+ w.P1.Y * cos0);
			w.P2 = new Vector2d(w.P2.X * cos0 - w.P2.Y * sin0, w.P2.X * sin0
					+ w.P2.Y * cos0);
		}
		return walls;
	}

	public static Vector<Ball> BallSet_Random(Integer ballCount,
			Integer startHp, int maxX, int maxY) {
		Vector<Ball> bd = new Vector<Ball>();

		for (Integer i = 0; i < ballCount; i++) {
			Ball bdi = new Ball();

			bdi.Location = new Vector2d(
					Functions.randNext(1 + 100, maxX - 100),
					Functions.randNext(1 + 100, maxY - 100));
			bdi.Speed = new Vector2d(Functions.randNext(-5, 5) * 2,
					Functions.randNext(-5, 5) * 2);
			bdi.SpeedP = new Vector2d(bdi.Speed.X, bdi.Speed.Y);
			bdi.Radious = Functions.randNext(10, 20);
			bdi.Mass = Math.PI * Functions.pow2(bdi.Radious);
			Integer r = Functions.rand.nextInt() * 255;
			Integer g = Functions.rand.nextInt() * 255;
			Integer b = Functions.rand.nextInt() * 255;
			bdi.Color = Color.rgb(r, g, b);
			bdi.State = BallState.Alive;
			bdi.Type = BallType.Dynamic;
			bdi.IsInvincible = false;
			bdi.Health = startHp;

			bd.add(bdi);
		}
		return bd;
	}

	public static Vector<Ball> BallSet_TriangleRack(Integer ballPackSize,
			Integer ballSize, Integer startHp, int maxX, Integer maxY) {
		Vector<Ball> bd = new Vector<Ball>();

		double ballSizeEpsilon = (double) ballSize / 15;

		Integer xTeta = maxX / 2 - (ballPackSize - 1) * ballSize;
		Integer yTeta = 6 * ballSize;

		Integer tempX;
		Integer tempY;

		// set cue ball
		tempX = maxX / 2;
		tempY = maxY - yTeta;

		Ball bdc = new Ball();

		bdc.Location = new Vector2d(tempX, tempY);
		bdc.Speed = new Vector2d(0, 0);
		bdc.SpeedP = new Vector2d(bdc.Speed.X, bdc.Speed.Y);
		bdc.Radious = ballSize - ballSizeEpsilon;
		bdc.Mass = Math.PI * Functions.pow2(bdc.Radious);
		bdc.Color = Color.BLACK;
		bdc.Health = startHp;
		bdc.State = BallState.Alive;
		bdc.Type = BallType.Dynamic;
		bdc.IsInvincible = false;
		bd.add(bdc);

		// set ball rack;
		tempX = xTeta;
		tempY = yTeta;
		for (Integer i = 0; i < ballPackSize; i++) {
			tempX = xTeta + i * ballSize;
			tempY = yTeta
					+ (int) ((double) (i * 2 * ballSize) * Math
							.sin(Math.PI / 3));
			for (Integer j = i; j < ballPackSize; j++) {
				Ball bdi = new Ball();

				bdi.Location = new Vector2d(tempX, tempY);
				bdi.Speed = new Vector2d(
						0 /* Funcs.rand.NextDouble() * EPSILON */, 0 /*
																	 * Funcs.rand
																	 * .
																	 * NextDouble
																	 * () *
																	 * EPSILON
																	 */);
				bdi.SpeedP = new Vector2d(bdi.Speed.X, bdi.Speed.Y);
				bdi.Radious = ballSize - ballSizeEpsilon;
				bdi.Mass = Math.PI * Functions.pow2(bdi.Radious);
				Integer r = Functions.rand.nextInt() * 255;
				Integer g = Functions.rand.nextInt() * 255;
				Integer b = Functions.rand.nextInt() * 255;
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

	public static Ball BallSet_Single(double ballSize, Integer startHp,
			PointF Location, Integer color) {
		// set cue ball
		// tempX = maxX / 2;
		// tempY = maxY - yTeta;
		double ballSizeEpsilon = (double) ballSize / 15;

		Ball bdc = new Ball();

		bdc.Location = new Vector2d(Location.x, Location.y);
		bdc.Speed = new Vector2d(0 /* Funcs.rand.NextDouble() * EPSILON */, 0 /*
																				 * Funcs
																				 * .
																				 * rand
																				 * .
																				 * NextDouble
																				 * (
																				 * )
																				 * *
																				 * EPSILON
																				 */);
		bdc.SpeedP = new Vector2d(bdc.Speed.X, bdc.Speed.Y);
		bdc.Radious = ballSize - ballSizeEpsilon;
		bdc.Mass = Math.PI * Functions.pow2(bdc.Radious);
		bdc.Color = color;
		bdc.Health = startHp;
		bdc.State = BallState.Alive;
		bdc.Type = BallType.Dynamic;
		bdc.IsInvincible = true;

		return bdc;
	}

	public static Vector<Ball> BallSet_Snooker(Integer ballPackSize,
			double ballSize, Integer startHp, PointF Location, Integer color) {
		Vector<Ball> newbd = new Vector<Ball>();

		double ballSizeEpsilon = (double) ballSize / 15;

		float xTeta = Location.x - (ballPackSize - 1) * (int) ballSize;
		float yTeta = Location.y;

		float tempX;
		float tempY;

		// set ball rack;
		tempX = xTeta;
		tempY = yTeta;
		for (Integer i = 0; i < ballPackSize; i++) {
			tempX = xTeta + i * (int) ballSize;
			tempY = yTeta
					- (int) ((double) (i * 2 * ballSize) * Math
							.sin(Math.PI / 3));
			for (Integer j = i; j < ballPackSize; j++) {
				Ball bdi = new Ball();

				bdi.Location = new Vector2d(tempX, tempY);
				bdi.Speed = new Vector2d(
						0 /* Funcs.rand.NextDouble() * EPSILON */, 0 /*
																	 * Funcs.rand
																	 * .
																	 * NextDouble
																	 * () *
																	 * EPSILON
																	 */);
				bdi.SpeedP = new Vector2d(bdi.Speed.X, bdi.Speed.Y);
				bdi.Radious = ballSize - ballSizeEpsilon;
				bdi.Mass = Math.PI * Functions.pow2(bdi.Radious);
				bdi.Color = color;
				bdi.Health = startHp;
				bdi.State = BallState.Alive;
				bdi.Type = BallType.Dynamic;
				bdi.IsInvincible = false;

				newbd.add(bdi);

				tempX += 2 * (int) ballSize;
			}
		}

		return newbd;
	}

	public static Vector<Ball> BallSet_Snooker_With_Pots(Integer ballPackSize,
			Integer ballSize, Integer tb_startHpValue, int maxX, Integer maxY) {
		Vector<Ball> bd = new Vector<Ball>();

		Integer startHp = tb_startHpValue;

		double ballSizeEpsilon = (double) ballSize / 15;

		Integer xTeta = maxX / 2 - (ballPackSize - 1) * ballSize;
		Integer yTeta = 6 * ballSize;

		Integer tempX;
		Integer tempY;

		// set cue ball
		tempX = maxX / 2;
		tempY = maxY - yTeta;

		Ball bdc = new Ball();

		bdc.Location = new Vector2d(tempX, tempY);
		bdc.Speed = new Vector2d(0 /* Funcs.rand.NextDouble() * EPSILON */, 0 /*
																				 * Funcs
																				 * .
																				 * rand
																				 * .
																				 * NextDouble
																				 * (
																				 * )
																				 * *
																				 * EPSILON
																				 */);
		bdc.SpeedP = new Vector2d(bdc.Speed.X, bdc.Speed.Y);
		bdc.Radious = ballSize - ballSizeEpsilon;
		bdc.Mass = Math.PI * Functions.pow2(bdc.Radious);
		bdc.Color = Color.WHITE;
		bdc.Health = startHp;
		bdc.State = BallState.Alive;
		bdc.Type = BallType.Dynamic;
		bdc.IsInvincible = true;
		bd.add(bdc);

		// set ball rack;
		tempX = xTeta;
		tempY = yTeta;
		for (Integer i = 0; i < ballPackSize; i++) {
			tempX = xTeta + i * ballSize;
			tempY = yTeta
					+ (int) ((double) (i * 2 * ballSize) * Math
							.sin(Math.PI / 3));
			for (Integer j = i; j < ballPackSize; j++) {
				Ball bdi = new Ball();

				bdi.Location = new Vector2d(tempX, tempY);
				bdi.Speed = new Vector2d(
						0 /* Funcs.rand.NextDouble() * EPSILON */, 0 /*
																	 * Funcs.rand
																	 * .
																	 * NextDouble
																	 * () *
																	 * EPSILON
																	 */);
				bdi.SpeedP = new Vector2d(bdc.Speed.X, bdc.Speed.Y);
				bdi.Radious = ballSize - ballSizeEpsilon;
				bdi.Mass = Math.PI * Functions.pow2(bdi.Radious);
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

	public static void Table_PoolTable(double tableBoundsOffset,
			double potsRadious, int potsColor, int wallsColor, int width,
			int height) {
		// double so = 12;//l1
		// double pr = 18;//l2

		// create pots on the table
		Pot pt1 = new Pot();
		pt1.Location = new Vector2d(tableBoundsOffset + potsRadious,
				tableBoundsOffset + potsRadious);
		pt1.Radious = potsRadious;
		pt1.Color = potsColor;
		pt1.Direction = Math.PI / 4.0;
		Pot pt2 = new Pot();
		pt2.Location = new Vector2d((double) width
				- (tableBoundsOffset + potsRadious), tableBoundsOffset
				+ potsRadious);
		pt2.Radious = potsRadious;
		pt2.Color = potsColor;
		pt2.Direction = Math.PI / 4.0 * 3;
		Pot pt3 = new Pot();
		pt3.Location = new Vector2d((double) width
				- (tableBoundsOffset + potsRadious), (double) height
				- (tableBoundsOffset + potsRadious));
		pt3.Radious = potsRadious;
		pt3.Color = potsColor;
		pt3.Direction = Math.PI / 4.0 * 5;
		Pot pt4 = new Pot();
		pt4.Location = new Vector2d(tableBoundsOffset + potsRadious,
				(double) height - (tableBoundsOffset + potsRadious));
		pt4.Radious = potsRadious;
		pt4.Color = potsColor;
		pt4.Direction = Math.PI / 4.0 * 7;
		Pot pt5 = new Pot();
		pt5.Location = new Vector2d((double) width
				- (tableBoundsOffset + potsRadious), 0.5 * (double) height);
		pt5.Radious = potsRadious;
		pt5.Color = potsColor;
		pt5.Direction = Math.PI;
		Pot pt6 = new Pot();
		pt6.Location = new Vector2d(tableBoundsOffset + potsRadious,
				0.5 * (double) height);
		pt6.Radious = potsRadious;
		pt6.Color = potsColor;
		pt6.Direction = 0.0;

		Vector<Pot> pots = new Vector<Pot>();
		pots.add(pt1);
		pots.add(pt2);
		pots.add(pt3);
		pots.add(pt4);
		pots.add(pt5);
		pots.add(pt6);

		double middlePotOpenAngle = Math.PI / 12;
		double distProjAtX = pt5.Radious
				* (2 * Math.cos(middlePotOpenAngle) - 1);
		Vector2d RightOffset = new Vector2d(distProjAtX, 0.0);
		Vector2d LeftOffset = new Vector2d(-distProjAtX, 0.0);

		Wall protoWall1 = new Wall(new Vector2d(0, potsRadious), new Vector2d(
				1.3 * potsRadious, potsRadious), wallsColor);
		Wall protoWall2 = new Wall(
				new Vector2d(1.3 * potsRadious, -potsRadious), new Vector2d(0,
						-potsRadious), wallsColor);

		// Wall protoWallSides1 = new Wall(new vector2d(0, pr), new vector2d(pr,
		// pr * Math.Sqrt(2)));
		// Wall protoWallSides2 = new Wall(new vector2d(pr, -pr * Math.Sqrt(2)),
		// new vector2d(0, -pr));

		Wall pt1w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1, pt1.Direction)
				.Add(pt1.Location), Vector2d.RotateLeft(protoWall1.P2,
				pt1.Direction).Add(pt1.Location), wallsColor);
		Wall pt1w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1, pt1.Direction)
				.Add(pt1.Location), Vector2d.RotateLeft(protoWall2.P2,
				pt1.Direction).Add(pt1.Location), wallsColor);

		Wall pt2w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1, pt2.Direction)
				.Add(pt2.Location), Vector2d.RotateLeft(protoWall1.P2,
				pt2.Direction).Add(pt2.Location), wallsColor);
		Wall pt2w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1, pt2.Direction)
				.Add(pt2.Location), Vector2d.RotateLeft(protoWall2.P2,
				pt2.Direction).Add(pt2.Location), wallsColor);

		Wall pt3w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1, pt3.Direction)
				.Add(pt3.Location), Vector2d.RotateLeft(protoWall1.P2,
				pt3.Direction).Add(pt3.Location), wallsColor);
		Wall pt3w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1, pt3.Direction)
				.Add(pt3.Location), Vector2d.RotateLeft(protoWall2.P2,
				pt3.Direction).Add(pt3.Location), wallsColor);

		Wall pt4w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1, pt4.Direction)
				.Add(pt4.Location), Vector2d.RotateLeft(protoWall1.P2,
				pt4.Direction).Add(pt4.Location), wallsColor);
		Wall pt4w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1, pt4.Direction)
				.Add(pt4.Location), Vector2d.RotateLeft(protoWall2.P2,
				pt4.Direction).Add(pt4.Location), wallsColor);

		Wall pt5w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1, pt5.Direction)
				.RotateLeft(middlePotOpenAngle).Add(pt5.Location)
				.Add(RightOffset), Vector2d
				.RotateLeft(protoWall1.P2, pt5.Direction)
				.RotateLeft(middlePotOpenAngle).Add(pt5.Location)
				.Add(RightOffset), wallsColor);
		Wall pt5w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1, pt5.Direction)
				.RotateRight(middlePotOpenAngle).Add(pt5.Location)
				.Add(RightOffset), Vector2d
				.RotateLeft(protoWall2.P2, pt5.Direction)
				.RotateRight(middlePotOpenAngle).Add(pt5.Location)
				.Add(RightOffset), wallsColor);
		pt5.Location.Sub(LeftOffset);

		Wall pt6w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1, pt6.Direction)
				.RotateLeft(middlePotOpenAngle).Add(pt6.Location)
				.Add(LeftOffset), Vector2d
				.RotateLeft(protoWall1.P2, pt6.Direction)
				.RotateLeft(middlePotOpenAngle).Add(pt6.Location)
				.Add(LeftOffset), wallsColor);
		Wall pt6w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1, pt6.Direction)
				.RotateRight(middlePotOpenAngle).Add(pt6.Location)
				.Add(LeftOffset), Vector2d
				.RotateLeft(protoWall2.P2, pt6.Direction)
				.RotateRight(middlePotOpenAngle).Add(pt6.Location)
				.Add(LeftOffset), wallsColor);
		pt6.Location.Sub(RightOffset);

		Wall pt1_pt2 = new Wall(new Vector2d(pt2w1.P2), new Vector2d(pt1w2.P1),
				wallsColor);
		Wall pt2_pt5 = new Wall(new Vector2d(pt5w1.P2), new Vector2d(pt2w2.P1),
				wallsColor);
		Wall pt5_pt3 = new Wall(new Vector2d(pt3w1.P2), new Vector2d(pt5w2.P1),
				wallsColor);
		Wall pt3_pt4 = new Wall(new Vector2d(pt4w1.P2), new Vector2d(pt3w2.P1),
				wallsColor);
		Wall pt4_pt6 = new Wall(new Vector2d(pt6w1.P2), new Vector2d(pt4w2.P1),
				wallsColor);
		Wall pt6_pt1 = new Wall(new Vector2d(pt1w1.P2), new Vector2d(pt6w2.P1),
				wallsColor);

		Vector<Wall> walls = new Vector<Wall>();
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

	public static void Table_PoolTable111(double tableBoundOffset,
			double potsRadious, int potsColor, int wallsColor, int width,
			int height) {
		double middlePotOpenAngle = Math.PI / 12;

		// create pots on the table
		Pot pt_left_bottom = new Pot();
		Pot pt_right_bottom = new Pot();
		Pot pt_right_top = new Pot();
		Pot pt_left_top = new Pot();
		Pot pt_right_middle = new Pot();
		Pot pt_left_middle = new Pot();

		pt_left_bottom.Location = new Vector2d(tableBoundOffset + potsRadious,
				tableBoundOffset + potsRadious);
		pt_right_bottom.Location = new Vector2d((double) width
				- (tableBoundOffset + potsRadious), tableBoundOffset
				+ potsRadious);
		pt_right_top.Location = new Vector2d((double) width
				- (tableBoundOffset + potsRadious), (double) height
				- (tableBoundOffset + potsRadious));
		pt_left_top.Location = new Vector2d(tableBoundOffset + potsRadious,
				(double) height - (tableBoundOffset + potsRadious));
		pt_right_middle.Location = new Vector2d((double) width
				- (tableBoundOffset + potsRadious), 0.5 * (double) height);
		pt_left_middle.Location = new Vector2d(tableBoundOffset + potsRadious,
				0.5 * (double) height);

		pt_left_bottom.Radious = potsRadious;
		pt_left_bottom.Color = potsColor;
		pt_right_bottom.Radious = potsRadious;
		pt_right_bottom.Color = potsColor;
		pt_right_top.Radious = potsRadious;
		pt_right_top.Color = potsColor;
		pt_left_top.Radious = potsRadious;
		pt_left_top.Color = potsColor;
		pt_right_middle.Radious = potsRadious;
		pt_right_middle.Color = potsColor;
		pt_left_middle.Radious = potsRadious;
		pt_left_middle.Color = potsColor;

		pt_left_bottom.Direction = Math.PI / 4.0;
		pt_right_bottom.Direction = Math.PI / 4.0 * 3;
		pt_right_top.Direction = Math.PI / 4.0 * 5;
		pt_left_top.Direction = Math.PI / 4.0 * 7;
		pt_right_middle.Direction = Math.PI;
		pt_left_middle.Direction = 0.0;

		Vector<Pot> pots = new Vector<Pot>();
		pots.add(pt_left_bottom);
		pots.add(pt_right_bottom);
		pots.add(pt_right_top);
		pots.add(pt_left_top);
		pots.add(pt_right_middle);
		pots.add(pt_left_middle);

		Vector2d protoVec = new Vector2d(1 * potsRadious, 0);

		pt_right_middle.Location.Sub(new Vector2d(protoVec).RotateLeft(
				pt_right_middle.Direction).Scale(0.5));
		pt_left_middle.Location.Sub(new Vector2d(protoVec).RotateLeft(
				pt_left_middle.Direction).Scale(0.5));

		Wall protoWall1 = new Wall(new Vector2d(0, potsRadious), new Vector2d(
				0, potsRadious).Add(protoVec), wallsColor);
		Wall protoWall2 = new Wall(new Vector2d(0, -potsRadious).Add(protoVec),
				new Vector2d(0, -potsRadious), wallsColor);

		double middlePotsRaysCommonLength = protoVec.Length()
				/ Math.cos(middlePotOpenAngle);

		Wall protoMiddleWall1 = new Wall(new Vector2d(0, potsRadious),
				new Vector2d(protoVec).RotateLeft(middlePotOpenAngle).Normal()
						.Scale(middlePotsRaysCommonLength)
						.Add(new Vector2d(0, potsRadious)), wallsColor);
		Wall protoMiddleWall2 = new Wall(new Vector2d(protoVec)
				.RotateRight(middlePotOpenAngle).Normal()
				.Scale(middlePotsRaysCommonLength)
				.Add(new Vector2d(0, -potsRadious)), new Vector2d(0,
				-potsRadious), wallsColor);

		Wall pt1w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1,
				pt_left_bottom.Direction).Add(pt_left_bottom.Location),
				Vector2d.RotateLeft(protoWall1.P2, pt_left_bottom.Direction)
						.Add(pt_left_bottom.Location), wallsColor);
		Wall pt1w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1,
				pt_left_bottom.Direction).Add(pt_left_bottom.Location),
				Vector2d.RotateLeft(protoWall2.P2, pt_left_bottom.Direction)
						.Add(pt_left_bottom.Location), wallsColor);
		Wall pt1w3 = new Wall(new Vector2d(pt1w2.P2), new Vector2d(pt1w1.P1),
				wallsColor);

		Wall pt2w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1,
				pt_right_bottom.Direction).Add(pt_right_bottom.Location),
				Vector2d.RotateLeft(protoWall1.P2, pt_right_bottom.Direction)
						.Add(pt_right_bottom.Location), wallsColor);
		Wall pt2w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1,
				pt_right_bottom.Direction).Add(pt_right_bottom.Location),
				Vector2d.RotateLeft(protoWall2.P2, pt_right_bottom.Direction)
						.Add(pt_right_bottom.Location), wallsColor);
		Wall pt2w3 = new Wall(new Vector2d(pt2w2.P2), new Vector2d(pt2w1.P1),
				wallsColor);

		Wall pt3w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1,
				pt_right_top.Direction).Add(pt_right_top.Location), Vector2d
				.RotateLeft(protoWall1.P2, pt_right_top.Direction).Add(
						pt_right_top.Location), wallsColor);
		Wall pt3w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1,
				pt_right_top.Direction).Add(pt_right_top.Location), Vector2d
				.RotateLeft(protoWall2.P2, pt_right_top.Direction).Add(
						pt_right_top.Location), wallsColor);
		Wall pt3w3 = new Wall(new Vector2d(pt3w2.P2), new Vector2d(pt3w1.P1),
				wallsColor);

		Wall pt4w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1,
				pt_left_top.Direction).Add(pt_left_top.Location), Vector2d
				.RotateLeft(protoWall1.P2, pt_left_top.Direction).Add(
						pt_left_top.Location), wallsColor);
		Wall pt4w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1,
				pt_left_top.Direction).Add(pt_left_top.Location), Vector2d
				.RotateLeft(protoWall2.P2, pt_left_top.Direction).Add(
						pt_left_top.Location), wallsColor);
		Wall pt4w3 = new Wall(new Vector2d(pt4w2.P2), new Vector2d(pt4w1.P1),
				wallsColor);

		// Wall pt5w1 = new Wall(new
		// vector2d(protoWall1.P1).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		// new
		// vector2d(protoWall1.P2).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		// wallsColor);
		// Wall pt5w2 = new Wall(new
		// vector2d(protoWall2.P1).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		// new
		// vector2d(protoWall2.P2).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		// wallsColor);
		// Wall pt5w3 = new Wall(new vector2d(pt5w2.P2),
		// new vector2d(pt5w1.P1),
		// wallsColor);
		//
		// Wall pt6w1 = new Wall(new
		// vector2d(protoWall1.P1).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		// new
		// vector2d(protoWall1.P2).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		// wallsColor);
		// Wall pt6w2 = new Wall(new
		// vector2d(protoWall2.P1).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		// new
		// vector2d(protoWall2.P2).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		// wallsColor);
		// Wall pt6w3 = new Wall(new vector2d(pt6w2.P2),
		// new vector2d(pt6w1.P1),
		// wallsColor);

		Wall pt5w1 = new Wall(new Vector2d(protoMiddleWall1.P1).RotateLeft(
				pt_right_middle.Direction).Add(pt_right_middle.Location),
				new Vector2d(protoMiddleWall1.P2).RotateLeft(
						pt_right_middle.Direction)
						.Add(pt_right_middle.Location), wallsColor);
		Wall pt5w2 = new Wall(new Vector2d(protoMiddleWall2.P1).RotateLeft(
				pt_right_middle.Direction).Add(pt_right_middle.Location),
				new Vector2d(protoMiddleWall2.P2).RotateLeft(
						pt_right_middle.Direction)
						.Add(pt_right_middle.Location), wallsColor);
		Wall pt5w3 = new Wall(new Vector2d(pt5w2.P2), new Vector2d(pt5w1.P1),
				wallsColor);

		Wall pt6w1 = new Wall(new Vector2d(protoMiddleWall1.P1).RotateLeft(
				pt_left_middle.Direction).Add(pt_left_middle.Location),
				new Vector2d(protoMiddleWall1.P2).RotateLeft(
						pt_left_middle.Direction).Add(pt_left_middle.Location),
				wallsColor);
		Wall pt6w2 = new Wall(new Vector2d(protoMiddleWall2.P1).RotateLeft(
				pt_left_middle.Direction).Add(pt_left_middle.Location),
				new Vector2d(protoMiddleWall2.P2).RotateLeft(
						pt_left_middle.Direction).Add(pt_left_middle.Location),
				wallsColor);
		Wall pt6w3 = new Wall(new Vector2d(pt6w2.P2), new Vector2d(pt6w1.P1),
				wallsColor);

		Wall pt1_pt2 = new Wall(new Vector2d(pt2w1.P2), new Vector2d(pt1w2.P1),
				wallsColor);
		Wall pt2_pt5 = new Wall(new Vector2d(pt5w1.P2), new Vector2d(pt2w2.P1),
				wallsColor);
		Wall pt5_pt3 = new Wall(new Vector2d(pt3w1.P2), new Vector2d(pt5w2.P1),
				wallsColor);
		Wall pt3_pt4 = new Wall(new Vector2d(pt4w1.P2), new Vector2d(pt3w2.P1),
				wallsColor);
		Wall pt4_pt6 = new Wall(new Vector2d(pt6w1.P2), new Vector2d(pt4w2.P1),
				wallsColor);
		Wall pt6_pt1 = new Wall(new Vector2d(pt1w1.P2), new Vector2d(pt6w2.P1),
				wallsColor);

		Vector<Wall> walls = new Vector<Wall>();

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

		// test code //vector2d intersect =
		// Wall.WallLinesIntersectionPoint(pt1w2, new Wall(new
		// vector2d(pt1w2.P1), new vector2d(pt2w1.P2), Color.BLACK));
	}

	public static void Table_PoolTable222(double potsRadious, int potsColor,
			int wallsColor, int width, int height) {
		double middlePotOpenAngle = Math.PI / 12;

		// create pots on the table
		Pot pt_left_bottom = new Pot();
		Pot pt_right_bottom = new Pot();
		Pot pt_right_top = new Pot();
		Pot pt_left_top = new Pot();
		Pot pt_right_middle = new Pot();
		Pot pt_left_middle = new Pot();

		pt_left_bottom.Location = new Vector2d(potsRadious, potsRadious);
		pt_right_bottom.Location = new Vector2d((double) width - potsRadious,
				potsRadious);
		pt_right_top.Location = new Vector2d((double) width - potsRadious,
				(double) height - potsRadious);
		pt_left_top.Location = new Vector2d(potsRadious, (double) height
				- potsRadious);
		pt_right_middle.Location = new Vector2d((double) width - potsRadious,
				(double) height * 0.5);
		pt_left_middle.Location = new Vector2d(potsRadious,
				(double) height * 0.5);

		pt_left_bottom.Radious = potsRadious;
		pt_left_bottom.Color = potsColor;
		pt_right_bottom.Radious = potsRadious;
		pt_right_bottom.Color = potsColor;
		pt_right_top.Radious = potsRadious;
		pt_right_top.Color = potsColor;
		pt_left_top.Radious = potsRadious;
		pt_left_top.Color = potsColor;
		pt_right_middle.Radious = potsRadious;
		pt_right_middle.Color = potsColor;
		pt_left_middle.Radious = potsRadious;
		pt_left_middle.Color = potsColor;

		pt_left_bottom.Direction = Math.PI / 4.0;
		pt_right_bottom.Direction = Math.PI / 4.0 * 3;
		pt_right_top.Direction = Math.PI / 4.0 * 5;
		pt_left_top.Direction = Math.PI / 4.0 * 7;
		pt_right_middle.Direction = Math.PI;
		pt_left_middle.Direction = 0.0;

		Vector<Pot> pots = new Vector<Pot>();
		pots.add(pt_left_bottom);
		pots.add(pt_right_bottom);
		pots.add(pt_right_top);
		pots.add(pt_left_top);
		pots.add(pt_right_middle);
		pots.add(pt_left_middle);

		Vector2d protoVec = new Vector2d(1 * potsRadious, 0);

		pt_right_middle.Location.Sub(new Vector2d(protoVec).RotateLeft(
				pt_right_middle.Direction).Scale(0.5));
		pt_left_middle.Location.Sub(new Vector2d(protoVec).RotateLeft(
				pt_left_middle.Direction).Scale(0.5));

		Wall protoWall1 = new Wall(new Vector2d(0, potsRadious), new Vector2d(
				0, potsRadious).Add(protoVec), wallsColor);
		Wall protoWall2 = new Wall(new Vector2d(0, -potsRadious).Add(protoVec),
				new Vector2d(0, -potsRadious), wallsColor);

		double middlePotsRaysCommonLength = protoVec.Length()
				/ Math.cos(middlePotOpenAngle);

		Wall protoMiddleWall1 = new Wall(new Vector2d(0, potsRadious),
				new Vector2d(protoVec).RotateLeft(middlePotOpenAngle).Normal()
						.Scale(middlePotsRaysCommonLength)
						.Add(new Vector2d(0, potsRadious)), wallsColor);
		Wall protoMiddleWall2 = new Wall(new Vector2d(protoVec)
				.RotateRight(middlePotOpenAngle).Normal()
				.Scale(middlePotsRaysCommonLength)
				.Add(new Vector2d(0, -potsRadious)), new Vector2d(0,
				-potsRadious), wallsColor);

		Wall pt1w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1,
				pt_left_bottom.Direction).Add(pt_left_bottom.Location),
				Vector2d.RotateLeft(protoWall1.P2, pt_left_bottom.Direction)
						.Add(pt_left_bottom.Location), wallsColor);
		Wall pt1w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1,
				pt_left_bottom.Direction).Add(pt_left_bottom.Location),
				Vector2d.RotateLeft(protoWall2.P2, pt_left_bottom.Direction)
						.Add(pt_left_bottom.Location), wallsColor);
		Wall pt1w3 = new Wall(new Vector2d(pt1w2.P2), new Vector2d(pt1w1.P1),
				wallsColor);

		Wall pt2w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1,
				pt_right_bottom.Direction).Add(pt_right_bottom.Location),
				Vector2d.RotateLeft(protoWall1.P2, pt_right_bottom.Direction)
						.Add(pt_right_bottom.Location), wallsColor);
		Wall pt2w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1,
				pt_right_bottom.Direction).Add(pt_right_bottom.Location),
				Vector2d.RotateLeft(protoWall2.P2, pt_right_bottom.Direction)
						.Add(pt_right_bottom.Location), wallsColor);
		Wall pt2w3 = new Wall(new Vector2d(pt2w2.P2), new Vector2d(pt2w1.P1),
				wallsColor);

		Wall pt3w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1,
				pt_right_top.Direction).Add(pt_right_top.Location), Vector2d
				.RotateLeft(protoWall1.P2, pt_right_top.Direction).Add(
						pt_right_top.Location), wallsColor);
		Wall pt3w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1,
				pt_right_top.Direction).Add(pt_right_top.Location), Vector2d
				.RotateLeft(protoWall2.P2, pt_right_top.Direction).Add(
						pt_right_top.Location), wallsColor);
		Wall pt3w3 = new Wall(new Vector2d(pt3w2.P2), new Vector2d(pt3w1.P1),
				wallsColor);

		Wall pt4w1 = new Wall(Vector2d.RotateLeft(protoWall1.P1,
				pt_left_top.Direction).Add(pt_left_top.Location), Vector2d
				.RotateLeft(protoWall1.P2, pt_left_top.Direction).Add(
						pt_left_top.Location), wallsColor);
		Wall pt4w2 = new Wall(Vector2d.RotateLeft(protoWall2.P1,
				pt_left_top.Direction).Add(pt_left_top.Location), Vector2d
				.RotateLeft(protoWall2.P2, pt_left_top.Direction).Add(
						pt_left_top.Location), wallsColor);
		Wall pt4w3 = new Wall(new Vector2d(pt4w2.P2), new Vector2d(pt4w1.P1),
				wallsColor);

		// Wall pt5w1 = new Wall(new
		// vector2d(protoWall1.P1).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		// new
		// vector2d(protoWall1.P2).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		// wallsColor);
		// Wall pt5w2 = new Wall(new
		// vector2d(protoWall2.P1).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		// new
		// vector2d(protoWall2.P2).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_right_middle.Direction).Add(pt_right_middle.Location),
		// wallsColor);
		// Wall pt5w3 = new Wall(new vector2d(pt5w2.P2),
		// new vector2d(pt5w1.P1),
		// wallsColor);
		//
		// Wall pt6w1 = new Wall(new
		// vector2d(protoWall1.P1).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		// new
		// vector2d(protoWall1.P2).RotateLeft(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		// wallsColor);
		// Wall pt6w2 = new Wall(new
		// vector2d(protoWall2.P1).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		// new
		// vector2d(protoWall2.P2).RotateRight(middlePotOpenAngle).Normal().Scale(middlePotsRaysCommonLength).RotateLeft(pt_left_middle.Direction).Add(pt_left_middle.Location),
		// wallsColor);
		// Wall pt6w3 = new Wall(new vector2d(pt6w2.P2),
		// new vector2d(pt6w1.P1),
		// wallsColor);

		Wall pt5w1 = new Wall(new Vector2d(protoMiddleWall1.P1).RotateLeft(
				pt_right_middle.Direction).Add(pt_right_middle.Location),
				new Vector2d(protoMiddleWall1.P2).RotateLeft(
						pt_right_middle.Direction)
						.Add(pt_right_middle.Location), wallsColor);
		Wall pt5w2 = new Wall(new Vector2d(protoMiddleWall2.P1).RotateLeft(
				pt_right_middle.Direction).Add(pt_right_middle.Location),
				new Vector2d(protoMiddleWall2.P2).RotateLeft(
						pt_right_middle.Direction)
						.Add(pt_right_middle.Location), wallsColor);
		Wall pt5w3 = new Wall(new Vector2d(pt5w2.P2), new Vector2d(pt5w1.P1),
				wallsColor);

		Wall pt6w1 = new Wall(new Vector2d(protoMiddleWall1.P1).RotateLeft(
				pt_left_middle.Direction).Add(pt_left_middle.Location),
				new Vector2d(protoMiddleWall1.P2).RotateLeft(
						pt_left_middle.Direction).Add(pt_left_middle.Location),
				wallsColor);
		Wall pt6w2 = new Wall(new Vector2d(protoMiddleWall2.P1).RotateLeft(
				pt_left_middle.Direction).Add(pt_left_middle.Location),
				new Vector2d(protoMiddleWall2.P2).RotateLeft(
						pt_left_middle.Direction).Add(pt_left_middle.Location),
				wallsColor);
		Wall pt6w3 = new Wall(new Vector2d(pt6w2.P2), new Vector2d(pt6w1.P1),
				wallsColor);

		Wall pt1_pt2 = new Wall(new Vector2d(pt2w1.P2), new Vector2d(pt1w2.P1),
				wallsColor);
		Wall pt2_pt5 = new Wall(new Vector2d(pt5w1.P2), new Vector2d(pt2w2.P1),
				wallsColor);
		Wall pt5_pt3 = new Wall(new Vector2d(pt3w1.P2), new Vector2d(pt5w2.P1),
				wallsColor);
		Wall pt3_pt4 = new Wall(new Vector2d(pt4w1.P2), new Vector2d(pt3w2.P1),
				wallsColor);
		Wall pt4_pt6 = new Wall(new Vector2d(pt6w1.P2), new Vector2d(pt4w2.P1),
				wallsColor);
		Wall pt6_pt1 = new Wall(new Vector2d(pt1w1.P2), new Vector2d(pt6w2.P1),
				wallsColor);

		Vector<Wall> walls = new Vector<Wall>();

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

		// test code //vector2d intersect =
		// Wall.WallLinesIntersectionPoint(pt1w2, new Wall(new
		// vector2d(pt1w2.P1), new vector2d(pt2w1.P2), Color.BLACK));
	}
}