package shnoodI.ShndI;

import codehead.cbfg.*;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.Vector;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import org.xml.sax.helpers.ParserFactory;

import shnoodI.Common.Ball;
import shnoodI.Common.Collision;
import shnoodI.Common.CollisionBallToBallReaction;
import shnoodI.Common.CollisionTimeAndIndex;
import shnoodI.Common.Constants;
import shnoodI.Common.ControllerButton;
import shnoodI.Common.ControllerRuler;
import shnoodI.Common.GamePlayerTurn;
import shnoodI.Common.GameState;
import shnoodI.Common.Player;
import shnoodI.Common.Pot;
import shnoodI.Common.Wall;
import shnoodI.Common.vector2d;
import shnoodI.Common.vector2dStatic;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Logic.ShnoodIPhysics;

//import android.R;
import android.R.color;
import android.R.string;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.opengl.GLSurfaceView;

public class ShnoodIGLES10Renderer implements GLSurfaceView.Renderer {

	public TexFont2 font;
	private Context mContext;
	private Quad qd;

	private int texIDBallPlane;
	private int texIDHollowThickerBallPlane;
	private int texIDHollowEvenThickerBallPlane;
	private int texIDQuadPlane;
	private int texIDButtonArrowPlane;


	public ShnoodIGame game;

	private double fps = 60;

	long LastRenderTimeStamp = 0;
	//long NewGameButtonPressMomentTimeStamp = 0;

	Integer mtableColor = Color.rgb(5, 130, 2);

	public int SurfaceWidth;
	public int SurfaceHeight;


	public ControllerButton buttonRotateStrongLeft;
	public ControllerButton buttonRotateStrongRight;
	public ControllerButton buttonRotateMediumLeft;
	public ControllerButton buttonRotateMediumRight;
	public ControllerButton buttonFireCue;
	public ControllerButton buttonShowMainMenu;
	public ControllerRuler rulerFireStrength;

	public ControllerButton buttonMenuOption_StartNewGame;
	public ControllerButton buttonMenuOption_ResumeGame;
	public ControllerButton buttonMenuOption_Settings;
	public ControllerButton buttonMenuOption_Credits;
	public ControllerButton buttonMenuOption_Exit;

	float twtswr = 0.92f; //tableWidthToSurfaceWidthRatio
	float thtshr = 0.93f; //tableHeightToSurfaceHeightRatio

	double rotateAngleSlow = Math.PI / 20000;
	double rotateAngleMedium = Math.PI / 4000;
	double rotateAngleFast = Math.PI / 180;


	public ShnoodIGLES10Renderer(Context context, AudioManager mgr)
	{
		this.mContext = context;
		this.qd = new Quad();
		this.mAudioManager = mgr;


		InitGameObject(
				(int)((float)this.SurfaceWidth * (1 - twtswr)),
				(int)((float)this.SurfaceHeight * (1 - thtshr)),
				(int)((float)this.SurfaceWidth * twtswr),
				(int)((float)this.SurfaceHeight * thtshr)
					   );

		game.gameState = GameState.Menu;
	}

	public void InitGameUI(int width, int height) {


		float maxButtonRadious = (1f- thtshr) *  height / 2f;

		
		vector2d loc = new vector2d((1f - twtswr) * width, 0f);
		vector2d size = new vector2d(twtswr * width, (1-thtshr) * height);
		
		float buttonEqualDistDivision = (float)size.X / 6f;
		
		vector2d buttonFireCueLocation =  new vector2d(loc).Add(new vector2d(size).Scale(0.5));
		vector2d buttonRotateStrongLeftLocation =  new vector2d(buttonFireCueLocation).Add(new vector2d(- 1 * buttonEqualDistDivision, 0));
		vector2d buttonRotateMediumLeftLocation =  new vector2d(buttonFireCueLocation).Add(new vector2d(- 2 * buttonEqualDistDivision, 0));
		vector2d buttonRotateMediumRightLocation =  new vector2d(buttonFireCueLocation).Add(new vector2d( 2 * buttonEqualDistDivision, 0));
		vector2d buttonRotateStrongRightLocation =  new vector2d(buttonFireCueLocation).Add(new vector2d( 1 * buttonEqualDistDivision, 0));
		
		vector2d buttonShowMenuLocation =  new vector2d((1 - twtswr) * width / 2,(1 - thtshr) * height / 2);

		buttonRotateStrongLeft = new ControllerButton(buttonRotateStrongLeftLocation, maxButtonRadious * 0.8f, Color.YELLOW, Color.DKGRAY, (float)Math.PI, "rotate strong left", 0);
		buttonRotateMediumLeft = new ControllerButton(buttonRotateMediumLeftLocation, maxButtonRadious* 0.9f, Color.YELLOW, Color.DKGRAY, (float)Math.PI, "rotate medium left", 0);
		buttonFireCue = new ControllerButton(buttonFireCueLocation, maxButtonRadious, Color.YELLOW, Color.DKGRAY, (float)Math.PI * 0.5f, "fire cue", 1000000000);
		buttonRotateMediumRight = new ControllerButton(buttonRotateMediumRightLocation, maxButtonRadious* 0.9f, Color.YELLOW, Color.DKGRAY, 0f, "rotate medium right", 0);
		buttonRotateStrongRight = new ControllerButton(buttonRotateStrongRightLocation, maxButtonRadious* 0.8f, Color.YELLOW, Color.DKGRAY, 0f, "rotate strong right", 0);
		int color = Color.argb(64, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED));
		int pressedColor = Color.argb(255, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED));
		buttonShowMainMenu = new ControllerButton(buttonShowMenuLocation, maxButtonRadious* 0.5f, pressedColor, color, (float)Math.PI, "menu", 2000000000);


//		rulerFireStrength = new ControllerRuler(new vector2d(twtswr * width + (1-twtswr) * width / 2f, thtshr * height - (1-thtshr) * height),
//				height * thtshr,
//				0.5f,
//				Color.RED,
//				Color.BLUE,
//				-Math.PI / 2.0f,
//				(1-twtswr) * width / 2f);
		rulerFireStrength = new ControllerRuler(new vector2d((1-twtswr) * width / 2f, (1-thtshr) * height),
						height * thtshr,
						0.5f,
						Color.RED,
						Color.BLUE,
						Math.PI / 2.0f,
						(1-twtswr) * width / 2f);




		vector2d center = new vector2d(width / 2f, height / 2f);

		float menuButtonHalfSize = font.GetTextHeight();
		float scale = menuButtonHalfSize / (font.GetTextHeight() / 2f);
		String textStartNewGame = "Start New Game";
		String textResumeGame = "Resume Game";
		String textSettings = "Settings";
		String textCredits = "Credits";
		String textExit = "Exit";
		buttonMenuOption_StartNewGame = new ControllerButton(vector2dStatic.Add(center, new vector2d(-font.GetTextLength(textStartNewGame),  6*menuButtonHalfSize)),scale , Color.YELLOW, Color.DKGRAY, 0f, textStartNewGame, 0);
		buttonMenuOption_ResumeGame = new ControllerButton(vector2dStatic.Add(center, new vector2d(-font.GetTextLength(textResumeGame),  3*menuButtonHalfSize)),scale , Color.YELLOW, Color.DKGRAY, 0f, textResumeGame, 0);
		buttonMenuOption_Settings = new ControllerButton(vector2dStatic.Add(center, new vector2d(-font.GetTextLength(textSettings),  0*menuButtonHalfSize)),scale , Color.YELLOW, Color.DKGRAY, 0f, textSettings, 0);
		buttonMenuOption_Credits = new ControllerButton(vector2dStatic.Add(center, new vector2d(-font.GetTextLength(textCredits), -3*menuButtonHalfSize)),scale , Color.YELLOW, Color.DKGRAY, 0f, textCredits, 0);
		buttonMenuOption_Exit = new ControllerButton(vector2dStatic.Add(center, new vector2d(-font.GetTextLength(textExit), -6*menuButtonHalfSize)),scale , Color.YELLOW, Color.DKGRAY, 0f, textExit, 0);

	}

	public void InitGameObject(int x, int y, int width, int height)
	{

		game = new ShnoodIGame();

		game.bd = new Vector<Ball>();
		game.walls = new Vector<Wall>();
		game.pots = new Vector<Pot>();
		game.pick = new vector2d();
		game.release = new vector2d();

		game.gameTime = 0;
		game.gameState = GameState.Stop;

		game.currentCollision = new Collision();


		double ballSize = 11;
		int playerBallRackWidth = 4;
		double PotSize = (double)ballSize * 1.5f;
		double friction = 0.01f;
		Integer startHP = 99;



		Vector<Player> players = new Vector<Player>();
		players.add(new Player("Shani", 0 , Color.BLUE, null));
		players.add(new Player("Udi", 0 , Color.RED, null));

		java.util.Queue<Player> playerQueue = new LinkedList<Player>(players);
		game.turnQueue = new GamePlayerTurn(playerQueue);

		game.friction = friction;
		game.ballPeakHealth = startHP;
		game.gameTime = 0;

		//game.maxX = width;
		//game.maxY = height;
		game.gameViewBounds = new Rect(x, y, x + width, y + height);

		game.currentCollision = new Collision();


		for (Integer i = 0; i < game.turnQueue.Count(); i++)
		{
			Player p = (Player)game.turnQueue.turn.toArray()[i];

			PointF location = new PointF(game.gameViewBounds.width() / (game.turnQueue.Count() + 1) * (i + 1) , 6 * (int)ballSize);
			Vector<Ball> playerNBalls = game.BallSet_Snooker(playerBallRackWidth, ballSize, startHP, location, p.Color);
			p.OwnedBalls = playerNBalls;

			game.bd.addAll(playerNBalls);
		}

		//Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.gameViewBounds.width() / 2, game.maxY - 30 * (int)ballSize), Color.WHITE);
		Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.gameViewBounds.width() / 2, game.gameViewBounds.height() - 12 * (int)ballSize), Color.WHITE);
		game.bd.add(0, cue);

		game.Table_PoolTable(PotSize * 0.6f, PotSize, Color.argb(255, 1, 20, 2), color.black);


		game.gameState = GameState.Initialize;
	}

	private void RespondToUIInput() {
		//respond to ui button presses, given in the activity touch  listener
		if (buttonRotateStrongLeft.IsPressed) 
			game.rotatePickReleaseRight(rotateAngleMedium);
		if (buttonRotateMediumLeft.IsPressed) 
			game.rotatePickReleaseRight(rotateAngleSlow);
		if (buttonRotateMediumRight.IsPressed) 
			game.rotatePickReleaseLeft(rotateAngleSlow);
		if (buttonRotateStrongRight.IsPressed) 
			game.rotatePickReleaseLeft(rotateAngleMedium);
		if (buttonFireCue.IsPressed)
		{
			if (System.nanoTime() - buttonFireCue.MomentTimeStamp > buttonFireCue.pressMinimunTime )//if pressed the button for "pressMinimunTime" nano seconds
			{
				buttonFireCue.ReleaseButton();

				double maxCueHitSpeed = 200f;

				vector2d cueNewSpeed = vector2dStatic.Scale(vector2dStatic.Sub(game.release, game.pick).Normal(), maxCueHitSpeed * rulerFireStrength.Position);

				game.pick = new vector2d(0,0);
				game.release = new vector2d(cueNewSpeed);
				game.FireCue();
			}
		}
		if (buttonShowMainMenu.IsPressed)
		{
			if (System.nanoTime() - buttonShowMainMenu.MomentTimeStamp > buttonShowMainMenu.pressMinimunTime )//if pressed the button for "pressMinimunTime" nano seconds
			{
				buttonShowMainMenu.ReleaseButton();
				if (game.gameState != GameState.Menu)
					game.gameState = GameState.Menu;
			}
		}

		if (buttonMenuOption_StartNewGame.IsPressed)
		{
			buttonMenuOption_StartNewGame.ReleaseButton();

			InitGameUI(this.SurfaceWidth, this.SurfaceHeight);
			InitGameObject(
					(int)((float)this.SurfaceWidth * (1 - twtswr)),
					(int)((float)this.SurfaceHeight * (1 - thtshr)),
					(int)((float)this.SurfaceWidth * twtswr),
					(int)((float)this.SurfaceHeight * thtshr)
						   );

		}
		if (buttonMenuOption_ResumeGame.IsPressed)
		{
			buttonMenuOption_ResumeGame.ReleaseButton();

			if (game != null)
			{
				game.gameState = GameState.Start;
			}
		}
		if (buttonMenuOption_Settings.IsPressed)
		{
			buttonMenuOption_Settings.ReleaseButton();

		}
		if (buttonMenuOption_Credits.IsPressed)
		{
			buttonMenuOption_Credits.ReleaseButton();

		}
		if (buttonMenuOption_Exit.IsPressed)
		{
			buttonMenuOption_Exit.ReleaseButton();
			android.os.Process.killProcess(android.os.Process.myPid());
		}
	}


	public void onSurfaceCreated(GL10 gl, EGLConfig config) 
	{

		gl.glDisable(GL10.GL_DITHER);
		gl.glHint(GL10.GL_PERSPECTIVE_CORRECTION_HINT, GL10.GL_FASTEST);
		gl.glClearColor(.0f, .0f, .0f, 1);
		gl.glShadeModel(GL10.GL_SMOOTH);
		gl.glDisable(GL10.GL_DEPTH_TEST);
		gl.glEnable(GL10.GL_TEXTURE_2D);
		//gl.glEnable(GL10.GL_CULL_FACE);

		//init media player
		//mPlayer = MediaPlayer.create(mContext, R.raw.sound_poolshot_hifi);

		// Create font
		font = new TexFont2(mContext,gl);

		// Load font file from Assets
		try
		{
			// Note, this is an 8bit BFF file and will be used as alpha channel only
			font.LoadFont("Arial-alpha.bff",gl); 
			//font.LoadFont("Brush Script MT Italic.bff",gl); 
			//font.LoadFont("Brush Script MT Italic2.bff",gl);
			//font.LoadFont("Colonna MT.bff",gl);
		} 
		catch (IOException e) 
		{
			e.printStackTrace();
		}

		// Load texture for backgroud quad
		texIDBallPlane = TextureLoader.loadTexture(gl, mContext, R.drawable.ball_white_highres_x10_full_radious);
		texIDHollowThickerBallPlane = TextureLoader.loadTexture(gl, mContext, R.drawable.ball_hollow_white_highres_x10_thicker_ring);
		texIDHollowEvenThickerBallPlane = TextureLoader.loadTexture(gl, mContext, R.drawable.ball_hollow_white_highres_x10_even_thicker_ring);
		texIDQuadPlane = TextureLoader.loadTexture(gl, mContext, R.drawable.background_white);
		texIDButtonArrowPlane = TextureLoader.loadTexture(gl, mContext, R.drawable.button_arrow);



		//sound init
		soundPool = new SoundPool(4, AudioManager.STREAM_MUSIC, 100);
		soundsMap = new HashMap<Integer, Integer>();
		//soundsMap.put(SOUND1, soundPool.load(mContext, R.raw.sound_poolshot_hifi, 1));
		soundsMap.put(SOUND1, soundPool.load(mContext, R.raw.pool_ball_hit_light, 1));
		soundsMap.put(SOUND2, soundPool.load(mContext, R.raw.pool_ball_hit_hard, 1));

	}    

	public void onSurfaceChanged(GL10 gl, int width, int height) 
	{
		gl.glViewport(0, 0, width, height);

		// Select and reset the projection matrix
		gl.glMatrixMode(GL10.GL_PROJECTION);
		gl.glLoadIdentity();

		// We're using an ortho view for now
		gl.glOrthof(0.0f, (float)width, 0.0f, (float)height, -1.0f, 100.0f); //normal axis
		//gl.glOrthof(0.0f, (float)width, (float)height, 0.0f, -1.0f, 100.0f); //reversed y axis

		// Select and reset the modelview matrix
		gl.glMatrixMode(GL10.GL_MODELVIEW);
		gl.glLoadIdentity();

		this.SurfaceWidth = width;
		this.SurfaceHeight = height;

		InitGameUI(this.SurfaceWidth, this.SurfaceHeight);
	}

	//main loop
	public void onDrawFrame(GL10 gl) 
	{

		//run a step in the game
		game.DoGameLoop();
		Collision currCol = game.currentCollision;

		//playPoolHitSound
		if (currCol.closestHitBallIndex != -1 && currCol.hitWithBallWallWalltip == 0)
		{
			playSound(SOUND1, 1.0f);
		}
		else if (currCol.closestHitBallIndex != -1 && currCol.hitWithBallWallWalltip == 1)
		{
			playSound(SOUND2, 1.0f);
		}

		double elapsed = System.nanoTime() - LastRenderTimeStamp;
		double frameTime = 1.0 / (fps * shnoodI.Common.Constants.NANO_EPSILON) ;

		drawGLMain(gl);
		LastRenderTimeStamp = System.nanoTime();

		if (elapsed < frameTime || ((currCol.TTC > 0f && currCol.TTC <1.0) && elapsed < frameTime * currCol.TTC))
		{
			try {
				Thread.sleep((int)((frameTime - elapsed) * shnoodI.Common.Constants.NANO_EPSILON * currCol.TTC));
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

		RespondToUIInput();

	}



	private void drawGLMain(GL10 gl) {

		gl.glClear(GL10.GL_COLOR_BUFFER_BIT | GL10.GL_DEPTH_BUFFER_BIT);
		gl.glClearColor((float)Color.red(mtableColor) / 255.0f, 
				(float)Color.green(mtableColor) / 255.0f, 
				(float)Color.blue(mtableColor) / 255.0f,
				0.7f);

		gl.glMatrixMode(GL10.GL_MODELVIEW);
		gl.glLoadIdentity();


		switch (game.gameState)
		{
		case Stop:
		case Menu:
			DrawGameMenu(gl, game.bd);
			break;

		case Initialize:
			break;

		case Start:
		case WaitForPlayerInput:
		case RunTurn:

			DrawGameTable(gl);

			DrawGameScoreBoard(gl);

			DrawGameUIControllers(gl);
			
			DrawGameTableDivision(gl);

			break;

		case End:
			DrawGameWinnerText(gl);
			DrawGameScoreBoard(gl);
			break;

		default:
			break;
		}

		DrawGLESButton(gl, buttonShowMainMenu, texIDBallPlane);

	}

	private void DrawGameTable(GL10 gl) {
		vector2d tableLoc = new vector2d(game.gameViewBounds.left, game.gameViewBounds.top);
		DrawGameBalls(gl, game.bd, tableLoc);
		DrawGamePots(gl, game.pots, tableLoc);
		DrawGameWalls(gl, game.walls, tableLoc);
		DrawGameUserInteractionResult(gl, game.bd, game.walls, game.pick, game.release, tableLoc);
	}


	private void DrawGameUIControllers(GL10 gl) {
		//draw game controllers
		DrawGLESButton(gl, buttonRotateStrongLeft, texIDButtonArrowPlane);
		DrawGLESButton(gl, buttonRotateStrongRight, texIDButtonArrowPlane);
		DrawGLESButton(gl, buttonRotateMediumLeft, texIDButtonArrowPlane);
		DrawGLESButton(gl, buttonRotateMediumRight, texIDButtonArrowPlane);
		DrawGLESButton(gl, buttonFireCue, texIDButtonArrowPlane);

		DrawGLESRuler(gl, rulerFireStrength);
	}

	private void DrawGameScoreBoard(GL10 gl) {
		//draw score board old
		Player[] players = game.turnQueue.getPlayersAsArray();

		if (players.length == 2)
		{
			String player1ScoreText = players[0].getPlayerScoreText();
			int x1 = SurfaceWidth / 4 - font.GetTextLength(player1ScoreText);
			int y1 = SurfaceHeight - font.GetTextHeight();
			DrawGLESText(gl, player1ScoreText, 1.0f, x1, y1, players[0].Color);

			String player2ScoreText = players[1].getPlayerScoreText();
			int x2 = SurfaceWidth / 4 * 3 - font.GetTextLength(player1ScoreText);
			int y2 = SurfaceHeight - font.GetTextHeight();
			DrawGLESText(gl, player2ScoreText, 1.0f, x2, y2, players[1].Color);

			String currTurnPunterText = ">>> ";
			int x3 = SurfaceWidth / 4 - font.GetTextLength(player1ScoreText) - font.GetTextLength(currTurnPunterText) ;
			int y3 = SurfaceHeight - font.GetTextHeight();
			DrawGLESText(gl, currTurnPunterText, 1.0f, x3, y3, Color.WHITE);

		}



		//		//draw score board old
		//				Player[] players = game.turnQueue.getPlayersAsArray();
		//				
		//				for (int i=0;i<players.length; i++)
		//				{
		//					String playerScoreText = players[i].getPlayerScoreText();
		//					int x = (SurfaceWidth - font.GetTextLength(playerScoreText)) / 2;
		//					int y = (SurfaceHeight - font.GetTextHeight() ) / 2 - font.GetTextHeight() * (i + 1);
		//					DrawGLESText(gl, playerScoreText, 1.0f, x, y, players[i].Color);
		//					
		//					if (i == 0)
		//					{
		//						String currTurnPunterText = ">>> ";
		//						DrawGLESText(gl, currTurnPunterText, 1.0f, x - font.GetTextLength(currTurnPunterText), y, Color.WHITE);
		//					}
		//					
		//				}
	}

	private void DrawGameWinnerText(GL10 gl) {
		//draw winner text
		Player winner = game.turnQueue.GetWinner();
		String text = winner.Name + " wins the game!";
		DrawGLESText(gl, text, 1.0f, (game.gameViewBounds.width() - font.GetTextLength(text) )/ 2, (game.gameViewBounds.height() - font.GetTextHeight() )/ 2 , Color.YELLOW);
	}

	private void DrawShaniText(GL10 gl) {
		//draw shani's text
		String text = "<I Love You Shani>";
		//DrawGLESText(gl, text, 1.0f, (SurfaceWidth - font.GetTextLength(text) )/ 2,  (int)SurfaceHeight / 8 , Color.RED);
		DrawGLESText(gl, text, 1.0f, 3,  3 , Color.RED);
	}

	
	private void DrawGameUserInteractionResult(GL10 gl, Vector<Ball> bd, Vector<Wall> walls, vector2d pick, vector2d release, vector2d tableLoc) {
		//draw user interaction result
		vector2d pickRelease = vector2d.Sub(release, pick);
		if (pickRelease.Length() > Constants.EPSILON)
		{
			int cuePredColor = Color.argb(127, 255, 255, 255);

			//draw user PickRelease vector
			//DrawGLESLine(gl, vector2dStatic.Add(bd.get(0).Location,tableLoc), vector2dStatic.Add(pickRelease, bd.get(0).Location), Color.WHITE);
			DrawGLESArrow(gl, vector2dStatic.Add(bd.get(0).Location,tableLoc), vector2dStatic.Add(pickRelease, bd.get(0).Location), 0.2f, cuePredColor, true, Math.PI / 8.0);

			//draw predicting hit
			vector2d cueSpeedTemp = new vector2d(bd.get(0).Speed);
			bd.get(0).Speed = pickRelease;


			CollisionTimeAndIndex colWithBall = ShnoodIPhysics.GetClosestBallIndexAndTTC(bd.get(0), bd);

			CollisionTimeAndIndex colBnW = ShnoodIPhysics.GetClosestWallIndexAndTTC(bd.get(0), walls);

			CollisionTimeAndIndex colBnWT = ShnoodIPhysics.GetClosestWallTipIndexAndTTC(bd.get(0), walls);


			double tt = Math.min(Math.min(colWithBall.TTC, colBnW.TTC), colBnWT.TTC);

			
			vector2d cuePredictedPosition = vector2dStatic.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));

			if (tt == colWithBall.TTC && tt != Integer.MAX_VALUE)
			{
				
				//creating virtual cue ball for the prediction
				Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
				Ball bb2 = bd.get(colWithBall.CollideWith);

				//
				//hit with ball Collision reaction
				CollisionBallToBallReaction ColBtBR = ShnoodIPhysics.CollisionWithBallReaction(bb1, bb2);
				//
				
				//draw the predicted cue position at hit time
				DrawGLESCircle(gl, cuePredictedPosition.getPointF().x + (float)tableLoc.X, cuePredictedPosition.getPointF().y + (float)tableLoc.Y, (float)bb1.Radious, cuePredColor, texIDBallPlane);
				//- optional- draw a hollow circle on target ball
				DrawGLESCircle(gl, bb2.Location.getPointF().x + (float)tableLoc.X, bb2.Location.getPointF().y + (float)tableLoc.Y, (float)bb2.Radious, cuePredColor, texIDHollowEvenThickerBallPlane);

				//draw the cue speed after predicted hit
				DrawGLESArrow(gl, vector2dStatic.Add(bb1.Location, tableLoc), vector2dStatic.Add(bb1.Location, ColBtBR.Ball1SpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), 0.2f, cuePredColor, true, Math.PI / 8.0);
				//draw the target ball speed after predicted hit
				DrawGLESArrow(gl, vector2dStatic.Add(bb2.Location, tableLoc), vector2dStatic.Add(bb2.Location, ColBtBR.Ball2SpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), 0.2f, game.turnQueue.Current().Color, true, Math.PI / 8.0);

			}
			else if (tt == colBnW.TTC && tt != Integer.MAX_VALUE)
			{
				//vector2d cuePredictedPosition = vector2dStatic.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));

				//
				//hit with wall Collision reaction
				Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
				Wall w = walls.get(  colBnW.CollideWith);

				//hit with wall coliision reaction
				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithWallReaction(bb1, vector2dStatic.Sub(w.P2, w.P1).Normal());

				//draw the predicted cue position at hit time
				//Draw2DCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, bd[0].Color);
				DrawGLESCircle(gl, cuePredictedPosition.getPointF().x + (float)tableLoc.X, cuePredictedPosition.getPointF().y + (float)tableLoc.Y, (float)bd.get(0).Radious, cuePredColor, texIDBallPlane);

				//draw the cue speed after predicted hit
				DrawGLESArrow(gl, vector2dStatic.Add(bb1.Location, tableLoc), vector2dStatic.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), 0.2f, cuePredColor, true, Math.PI / 8.0);

			}
			else if (tt == colBnWT.TTC && tt != Integer.MAX_VALUE)
			{
				//vector2d cuePredictedPosition = vector2dStatic.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));

				//hit with wall Collision reaction
				Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
				Wall w = walls.get(colBnWT.CollideWith);
				vector2d P1Ct = vector2dStatic.Sub(cuePredictedPosition, w.P1);

				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(bb1, P1Ct);

				//draw the predicted cue position at hit time
				//Draw2DCircle(gl, cuePredictedPosition.getPointF(), (float)bb1.Radious, bb1.Color);
				DrawGLESCircle(gl, cuePredictedPosition.getPointF().x + (float)tableLoc.X, cuePredictedPosition.getPointF().y + (float)tableLoc.Y, (float)bb1.Radious, cuePredColor, texIDBallPlane);

				//draw the cue speed after predicted hit
				DrawGLESArrow(gl, vector2dStatic.Add(bb1.Location, tableLoc), vector2dStatic.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bb1.Radious * 6)), 0.2f, cuePredColor,  true, Math.PI / 8.0);
			}


			//restore the original speed of the cue ball.
			bd.get(0).Speed = new vector2d(cueSpeedTemp);
		}
	}

	private void DrawGameWalls(GL10 gl, Vector<Wall> walls, vector2d tableLoc) {
		//draw walls
		for (Integer i = 0; i < walls.size(); i++)
		{
			Wall w = walls.get(i);
			DrawGLESLine(gl, vector2dStatic.Add(w.P1, tableLoc), vector2dStatic.Add(w.P2, tableLoc), w.color);
			//DrawGLESArrow(gl, w.P1, w.P2, 10, w.color, false, 0.5);
		}
	}

	private void DrawGamePots(GL10 gl, Vector<Pot> pots, vector2d tableLoc) {
		//draw pots
		for (Integer i = 0; i < pots.size(); i++)
		{
			Pot p = pots.get(i);
			DrawGLESCircle(gl, (float)(p.Location.X+ tableLoc.X), (float)(p.Location.Y+ tableLoc.Y),(float)p.Radious, p.Color, texIDBallPlane);
		}
	}

	private void DrawGameBalls(GL10 gl, Vector<Ball> bd, vector2d tableLoc) {
		//draw balls
		for (Integer i = 0; i < bd.size(); i++)
		{
			Ball b = bd.get(i);
			DrawGLESCircle(gl, (float)(b.Location.X + tableLoc.X), (float)(b.Location.Y + tableLoc.Y),(float)b.Radious, b.Color, texIDBallPlane);
			//DrawGLESText(gl, "99", 1.0f, (int)b.Location.X, (int)b.Location.Y, b.Color);
		}
	}

	
	private void DrawGameMenu(GL10 gl, Vector<Ball> bd) {

		DrawGLESButtonText(gl, buttonMenuOption_StartNewGame);
		DrawGLESButtonText(gl, buttonMenuOption_ResumeGame);
		DrawGLESButtonText(gl, buttonMenuOption_Settings);
		DrawGLESButtonText(gl, buttonMenuOption_Credits);
		DrawGLESButtonText(gl, buttonMenuOption_Exit);
		DrawShaniText(gl);
	}

	private void DrawGameTableDivision(GL10 gl) {

		DrawGLESLine(gl, new vector2d(0, (1 - thtshr) * this.SurfaceHeight), new vector2d(this.SurfaceWidth,  (1 - thtshr) * this.SurfaceHeight), Color.BLACK);
		DrawGLESLine(gl, new vector2d((1-twtswr ) * this.SurfaceWidth, 0), new vector2d((1-twtswr ) * this.SurfaceWidth, this.SurfaceHeight), Color.BLACK);
	}

	
	private void DrawGLESButton(GL10 gl, ControllerButton button, int texID) {
		gl.glLoadIdentity();
		gl.glBindTexture(GL10.GL_TEXTURE_2D, texID);
		float x = (float)button.Location.X;
		float y = (float)button.Location.Y;
		float r = (float)button.Radious;
		gl.glTranslatef(x, y, 0.0f);

		//gl.glScalef((float)p.Radious * 0.1f,(float)p.Radious * 0.1f,1.0f);
		gl.glScalef(r * 0.1f,r * 0.1f,1.0f);

		int color = button.getCurrentButtonColor();
		gl.glColor4f((float)Color.red(color) / 255.0f, 
				(float)Color.green(color) / 255.0f, 
				(float)Color.blue(color) / 255.0f,
				(float)Color.alpha(color) / 255.0f);

		gl.glRotatef(button.Direction / (float)Math.PI * 180f,0.0f,0.0f,1.f);

		qd.draw(gl);

	}

	private void DrawGLESButtonText(GL10 gl, ControllerButton button) {

		DrawGLESText(gl, button.Text, button.Radious, (int)button.Location.X, (int)button.Location.Y, button.getCurrentButtonColor());
	}

	private void DrawGLESRuler(GL10 gl, ControllerRuler ruler) {
		vector2d rv1 = ruler.Location;
		vector2d rv2 = (new vector2d(1,0)).Scale(ruler.Length * ruler.Position).RotateLeft(ruler.Direction);
		vector2d rvt = vector2dStatic.Add(rv1, rv2);

		DrawGLESArrow(gl, rv1, rvt, ruler.Width, ruler.getCurrentRulerColor(), false, 0.5f);
	}


	private void DrawGLESLine(GL10 gl, vector2d wP1, vector2d wP2, int wColor) {

		gl.glLoadIdentity();
		gl.glBindTexture(GL10.GL_TEXTURE_2D, texIDQuadPlane);

		float x = (float) ((wP1.X + wP2.X) /  2f);
		float y = (float) ((wP1.Y + wP2.Y) /  2f);
		gl.glTranslatef(x, y, 0.0f);

		float angle = (float)Math.atan2(wP1.Y - wP2.Y, wP1.X - wP2.X) * 180.0f / (float)Math.PI; //angle is in degree ?!  i expected it to be in radians;
		gl.glRotatef(angle,0.0f,0.0f,1.0f);

		double lineLength = Math.sqrt(Math.pow(wP1.X - wP2.X, 2) + Math.pow(wP1.Y - wP2.Y, 2));
		gl.glScalef((float)lineLength / 20.f, 0.1f, 1.0f);
		//gl.glScalef(1.0f, 0.5f, 1.0f);

		gl.glColor4f((float)Color.red(wColor) / 255.0f, 
				(float)Color.green(wColor) / 255.0f, 
				(float)Color.blue(wColor) / 255.0f,
				0.9f);

		qd.draw(gl);
	}

	private void DrawGLESCircle(GL10 gl, float x, float y, float r, int color, int texID) {
		gl.glLoadIdentity();
		gl.glBindTexture(GL10.GL_TEXTURE_2D, texID);
		//float x = (float)p.Location.X;
		//float y = (float)p.Location.Y;
		gl.glTranslatef(x, y, 0.0f);
		//gl.glScalef((float)p.Radious * 0.1f,(float)p.Radious * 0.1f,1.0f);
		gl.glScalef(r * 0.1f,r * 0.1f,1.0f);
		gl.glColor4f((float)Color.red(color) / 255.0f, 
				(float)Color.green(color) / 255.0f, 
				(float)Color.blue(color) / 255.0f,
				(float)Color.alpha(color) / 255.0f);
		//gl.glRotatef(angle,0.0f,0.0f,1.f);
		qd.draw(gl);
	}

	private void DrawGLESArrow(GL10 gl, vector2d p1, vector2d p2, float tipSize, int color, Boolean ratioToLength, double arrowTipOpenAngle) {
		DrawGLESLine(gl, p1, p2, color);//draw main line
		if (ratioToLength)
		{
			vector2d tipTemplate = vector2dStatic.Sub(p2, p1).Scale(tipSize).RotateLeft(Math.PI);
			DrawGLESLine(gl, p2, vector2dStatic.Add(p2, vector2dStatic.RotateLeft(tipTemplate, arrowTipOpenAngle)), color);//draw left tip
			DrawGLESLine(gl, p2, vector2dStatic.Add(p2, vector2dStatic.RotateRight(tipTemplate, arrowTipOpenAngle)), color);//draw left tip
		}
		else
		{
			vector2d tipTemplate = vector2dStatic.Sub(p2, p1).Normal().Scale(tipSize).RotateLeft(Math.PI);
			DrawGLESLine(gl,p2, vector2dStatic.Add(p2, vector2dStatic.RotateLeft(tipTemplate, arrowTipOpenAngle)), color);//draw left tip
			DrawGLESLine(gl, p2, vector2dStatic.Add(p2, vector2dStatic.RotateRight(tipTemplate, arrowTipOpenAngle)), color);//draw left tip
		}
	}

	private void DrawGLESText(GL10 gl, String text, float scale, int x, int y, int color) {
		//draw game text
		font.SetScale(scale);
		font.SetCursor(x,y);
		font.SetPolyColor((float)Color.red(color) / 255.0f, 
				(float)Color.green(color) / 255.0f, 
				(float)Color.blue(color) / 255.0f);
		font.Print(gl, text);
	}





	private SoundPool soundPool;
	private HashMap<Integer, Integer> soundsMap;
	int SOUND1=1;
	int SOUND2=2;
	AudioManager mAudioManager;

	public void playSound(int sound, float fSpeed) {
		float streamVolumeCurrent = mAudioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
		float streamVolumeMax = mAudioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
		float volume = streamVolumeCurrent / streamVolumeMax; 

		soundPool.play(soundsMap.get(sound), volume, volume, 1, 0, fSpeed);
	}

	//    // User has clicked "Play" . . .
	//    public void Audio1ButtonHandler(View target) {
	//       RadioButton radioSound1 =
	//             (RadioButton)this.findViewById(R.id.radioSound1);
	//       RadioButton radioSpeedLo =
	//             (RadioButton)this.findViewById(R.id.radioSpeedLo);
	//       RadioButton radioSpeedNorm =
	//              (RadioButton)this.findViewById(R.id.radioSpeedNorm);
	//       float fSpeed = 1.0f;
	//       if (radioSpeedLo.isChecked()) {
	//           fSpeed = 0.5f;
	//       }
	//       else if (radioSpeedNorm.isChecked()) {
	//           fSpeed = 1.0f;
	//       }
	//       else {
	//           fSpeed = 2.0f;
	//       }
	// 
	//       // select the sound file
	//       if (radioSound1.isChecked()) {
	//         playSound(SOUND1, fSpeed);
	//       }
	//       else {
	//         playSound(SOUND2, fSpeed);
	//       }
	//    }

}


//public void Draw2DScene(GL10 gl, ShnoodIGame game)
//{
//	Vector<Ball> bd = game.bd;
//	Vector<Wall> walls = game.walls;
//	Vector<Pot> pots = game.pots;
//	vector2d pick = game.pick;
//	vector2d release = game.release;
//	GamePlayerTurn turn = game.turnQueue;
//
//	//draw balls
//	for (Integer i = 0; i < bd.size(); i++)
//	{
//		Draw2DCircle(gl, bd.get(i).Location.getPointF(), (float)bd.get(i).Radious, bd.get(i).Color);
//	}
//
//	//draw walls
//	for (Integer i = 0; i < walls.size(); i++)
//	{
//		Draw2DLine(gl, walls.get(i).P1.getPointF(), walls.get(i).P2.getPointF(), Color.BLACK);
//		//Draw2DArrow(walls[i].P1, walls[i].P2, Color.WhiteSmoke, 10, false, Math.PI / 8.0);
//	}
//
//	//draw pots
//	for (Integer i = 0; i < pots.size(); i++)
//	{
//		Draw2DCircle(gl, pots.get(i).Location.getPointF(), (float)pots.get(i).Radious, pots.get(0).Color);
//	}
//
//
//	//draw some text
//	String text = "I Love You Shani";
//	//mfont.SetCursor(2, 250);
//	//mfont.SetPolyColor(1.0f, 0.0f, 0.0f);
//	//mfont.Print(gl, text);
//
//
//
//	//		String[] scoreStrings = this.game.turnQueue.getGamePlayersScore();
//	//
//	//		for (int i=0; i< scoreStrings.length ; i++)
//	//		{
//	//			int x = (this.getWidth() - mfont.GetTextLength(scoreStrings[i])) / 2;
//	//			int y = this.getHeight() - mfont.GetTextHeight() * 2 - i * mfont.GetTextHeight();
//	//
//	//			Draw2DText(gl, scoreStrings[i], x, y);
//	//		}
//
//
//	//draw user interaction result
//	vector2d pickRelease = vector2d.Sub(release, pick);
//	if (pickRelease.Length() > Constants.EPSILON)
//	{
//		//draw user PickRelease vector
//		//Draw2DLine(bd[0].Location.getPointF(), vector2d.Add(pickRelease, bd[0].Location).getPointF(), Color.White);
//		Draw2DArrow(gl, bd.get(0).Location, vector2d.Add(pickRelease, bd.get(0).Location), Color.YELLOW, 0.2, true, Math.PI / 8.0);
//
//		//draw predicting hit
//		vector2d cueSpeedTemp = new vector2d(bd.get(0).Speed);
//		bd.get(0).Speed = pickRelease;			
//
//
//		CollisionTimeAndIndex colWithBall = ShnoodIPhysics.GetClosestBallIndexAndTTC(bd.get(0), bd);
//
//		CollisionTimeAndIndex colBnW = ShnoodIPhysics.GetClosestWallIndexAndTTC(bd.get(0), walls);
//
//		CollisionTimeAndIndex colBnWT = ShnoodIPhysics.GetClosestWallTipIndexAndTTC(bd.get(0), walls);
//
//
//		double tt = Math.min(Math.min(colWithBall.TTC, colBnW.TTC), colBnWT.TTC);
//
//
//		if (tt == colWithBall.TTC && tt != Integer.MAX_VALUE)
//		{
//			vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));
//
//			//creating virtual cue ball for the prediction
//			Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
//			Ball bb2 = bd.get(colWithBall.CollideWith);
//
//			//
//			//hit with ball Collision reaction
//			CollisionBallToBallReaction ColBtBR = ShnoodIPhysics.CollisionWithBallReaction(bb1, bb2);
//			//
//
//			//draw the predicted cue position at hit time
//			//Draw2DCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, bd[0].Color);
//			//- optional- draw a hollow circle on predicted cue and target ball
//			Draw2DHollowCircle(gl, cuePredictedPosition.getPointF(), (float)bd.get(0).Radious, Color.WHITE);
//			Draw2DHollowCircle(gl, bb2.Location.getPointF(), (float)bd.get(0).Radious, Color.BLACK);
//
//			//draw the cue speed after predicted hit
//			Draw2DArrow(gl, bb1.Location, vector2d.Add(bb1.Location, ColBtBR.Ball1SpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), Color.YELLOW, 0.2, true, Math.PI / 8.0);
//			//draw the target ball speed after predicted hit
//			Draw2DArrow(gl, bb2.Location, vector2d.Add(bb2.Location, ColBtBR.Ball2SpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), game.turnQueue.Current().Color, 0.2, true, Math.PI / 8.0);
//
//		}
//		else if (tt == colBnW.TTC && tt != Integer.MAX_VALUE)
//		{
//			vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));
//
//			//
//			//hit with wall Collision reaction
//			Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
//			Wall w = walls.get(  colBnW.CollideWith);
//
//			//hit with wall coliision reaction
//			vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithWallReaction(bb1, vector2d.Sub(w.P2, w.P1).Normal());
//
//			//draw the predicted cue position at hit time
//			//Draw2DCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, bd[0].Color);
//			Draw2DHollowCircle(gl, cuePredictedPosition.getPointF(), (float)bd.get(0).Radious, Color.WHITE);
//
//			//draw the cue speed after predicted hit
//			Draw2DArrow(gl, bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), Color.WHITE, 0.2, true, Math.PI / 8.0);
//
//		}
//		else if (tt == colBnWT.TTC && tt != Integer.MAX_VALUE)
//		{
//			vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));
//
//			//hit with wall Collision reaction
//			Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
//			Wall w = walls.get(colBnWT.CollideWith);
//			vector2d P1Ct = vector2d.Sub(cuePredictedPosition, w.P1);
//
//			vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(bb1, P1Ct);
//
//			//draw the predicted cue position at hit time
//			//Draw2DCircle(gl, cuePredictedPosition.getPointF(), (float)bb1.Radious, bb1.Color);
//			Draw2DHollowCircle(gl, cuePredictedPosition.getPointF(), (float)bb1.Radious, Color.WHITE);
//
//			//draw the cue speed after predicted hit
//			Draw2DArrow(gl, bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bb1.Radious * 6)), Color.WHITE, 0.2, true, Math.PI / 8.0);
//		}
//
//
//		//restore the original speed of the cue ball.
//		bd.get(0).Speed = new vector2d(cueSpeedTemp);
//	}
//
//}
//

//	private void Draw2DText(GL10 gl, String text, int x, int y) {
//	//mfont.PrintAt(gl, text, x, y);
//}
//

//	public static void Draw2DPoint(GL10 gl, PointF p1, Color color)
//{
//	//	  	GL.glBegin(GLES20.GL_POINTS);
//	//	      GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
//	//	      GL.glVertex2f(p1.x + 0.5f, p1.y + 0.5f);
//	//	      GL.glEnd();
//}
//

//	public static void Draw2DLine(GL10 gl, PointF p1, PointF p2, int color)
//{
//	//      GL.glBegin(GL.GL_LINES);
//	//      GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
//	//      GL.glVertex2f(p1.x, p1.y); GL.glVertex2f(p2.x, p2.y);
//	//      GL.glEnd();
//
//
//	FloatBuffer vertexBuffer;
//	float[] vertices;
//
//	//calc vertices of line
//	List<Float> verticesList = new Vector<Float>(); 
//
//	//vertices = new float[(complexity + 1) * 3];
//
//	verticesList.add(p1.x); 
//	verticesList.add(p1.y); 
//	//verticesList.add(0f);
//
//	verticesList.add(p2.x); 
//	verticesList.add(p2.y); 
//	//verticesList.add(0f);
//
//
//	vertices = new float[verticesList.size()];
//
//	for (Integer i = 0; i < verticesList.size(); i++)
//	{
//		vertices[i] = verticesList.get(i);
//	}
//
//	// a float has 4 bytes so we allocate for each coordinate 4 bytes
//	ByteBuffer vertexByteBuffer = ByteBuffer.allocateDirect(vertices.length * 4);
//	vertexByteBuffer.order(ByteOrder.nativeOrder());
//
//	// allocates the memory from the byte buffer
//	vertexBuffer = vertexByteBuffer.asFloatBuffer();
//
//	// fill the vertexBuffer with the vertices
//	vertexBuffer.put(vertices);
//
//	// set the cursor position to the beginning of the buffer
//	vertexBuffer.position(0);
//
//
//	gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);
//
//	// set the colour for the triangle
//	gl.glColor4f(Color.red(color), Color.green(color), Color.blue(color), 1.0f);
//
//	// Point to our vertex buffer
//	gl.glVertexPointer(2, GL10.GL_FLOAT, 0, vertexBuffer);
//
//	// Draw the vertices as triangle strip
//	gl.glDrawArrays(GL10.GL_LINE_LOOP, 0, vertices.length / 2);
//
//	//Disable the client state before leaving
//	gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
//}
//
//



//	public static void Draw2DArrow(GL10 gl, vector2d p1, vector2d p2, int color, double tipSize, Boolean ratioToLength, double angle)
//{
//	Draw2DLine(gl, p1.getPointF(), p2.getPointF(), color);//draw main line
//	if (ratioToLength)
//	{
//		vector2d tipTemplate = vector2d.Sub(p2, p1).Scale(tipSize).RotateLeft(Math.PI);
//		Draw2DLine(gl, p2.getPointF(), vector2d.Add(p2, vector2d.RotateLeft(tipTemplate, angle)).getPointF(), color);//draw left tip
//		Draw2DLine(gl, p2.getPointF(), vector2d.Add(p2, vector2d.RotateRight(tipTemplate, angle)).getPointF(), color);//draw left tip
//	}
//	else
//	{
//		vector2d tipTemplate = vector2d.Sub(p2, p1).Normal().Scale(tipSize).RotateLeft(Math.PI);
//		Draw2DLine(gl,p2.getPointF(), vector2d.Add(p2, vector2d.RotateLeft(tipTemplate, angle)).getPointF(), color);//draw left tip
//		Draw2DLine(gl, p2.getPointF(), vector2d.Add(p2, vector2d.RotateRight(tipTemplate, angle)).getPointF(), color);//draw left tip
//	}
//}
//

//	public static void Draw2DRectangle(PointF p1, PointF p2, Color color)
//{
//
//	//        GL.glBegin(GL.GL_QUADS);
//	//        GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
//	//        GL.glVertex2f(p1.x, p1.y); GL.glVertex2f(p2.X, p1.Y); GL.glVertex2f(p2.X, p2.Y); GL.glVertex2f(p1.X, p2.Y);
//	//        GL.glEnd();
//
//}
//
//public static void Draw2DHollowRectangle(PointF p1, PointF p2, Color color)
//{
//	//        GL.glBegin(GL.GL_LINE_LOOP);
//	//        GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
//	//        GL.glVertex2f(p1.x, p1.y); GL.glVertex2f(p2.x, p1.y); GL.glVertex2f(p2.x, p2.y); GL.glVertex2f(p1.x, p2.y);
//	//        GL.glEnd();
//}
//

//	public static void Draw2DCircle(GL10 gl, PointF loc, float radious, Integer color)
//{
//	Integer complexity = 16;
//	FloatBuffer vertexBuffer;
//	float[] vertices;
//	//calc vertices of circle
//	List<Float> verticesList = new Vector<Float>(); 
//
//	//vertices = new float[(complexity + 1) * 3];
//
//	verticesList.add(loc.x); 
//	verticesList.add(loc.y); 
//	//verticesList.add(0f);
//
//	for (Integer i = 0; i < complexity + 1 ; i++)
//	{
//		double angle = (double)i / complexity * Math.PI * 2;
//
//		verticesList.add(loc.x + (float)Math.sin(angle) * radious);
//		verticesList.add(loc.y + (float)Math.cos(angle) * radious);
//		//verticesList.add(0f);
//	}
//
//	vertices = new float[verticesList.size()];
//
//	for (Integer i = 0; i < verticesList.size(); i++)
//	{
//		vertices[i] = verticesList.get(i);
//	}
//
//
//	// a float has 4 bytes so we allocate for each coordinate 4 bytes
//	ByteBuffer vertexByteBuffer = ByteBuffer.allocateDirect(vertices.length * 4);
//	vertexByteBuffer.order(ByteOrder.nativeOrder());
//
//	// allocates the memory from the byte buffer
//	vertexBuffer = vertexByteBuffer.asFloatBuffer();
//
//	// fill the vertexBuffer with the vertices
//	vertexBuffer.put(vertices);
//
//	// set the cursor position to the beginning of the buffer
//	vertexBuffer.position(0);
//
//
//	gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);
//
//	// set the colour for the triangle
//	//gl.glColor4f(0.0f, 1.0f, 0.0f, 0.5f);
//	gl.glColor4f((float)Color.red(color) / 255.0f, 
//			(float)Color.green(color) / 255.0f, 
//			(float)Color.blue(color) / 255.0f,
//			0.5f);
//
//	int dimentionCount = 2;
//
//	// Point to our vertex buffer
//	gl.glVertexPointer(dimentionCount, GL10.GL_FLOAT, 0, vertexBuffer);
//
//	// Draw the vertices as triangle strip
//	gl.glDrawArrays(GL10.GL_TRIANGLE_FAN, 0, vertexBuffer.capacity() / dimentionCount);
//
//	//Disable the client state before leaving
//	gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
//}
//

//	public static void Draw2DHollowCircle(GL10 gl, PointF loc, float radious, int color)
//{
//	Integer complexity = 16;
//	FloatBuffer vertexBuffer;
//	float[] vertices;
//	//calc vertices of circle
//	List<Float> verticesList = new Vector<Float>(); 
//
//
//	for (Integer i = 0; i < complexity + 1 ; i++)
//	{
//		double angle = (double)i / complexity * Math.PI * 2;
//
//		verticesList.add(loc.x + (float)Math.sin(angle) * radious);
//		verticesList.add(loc.y + (float)Math.cos(angle) * radious);
//		//verticesList.add(0f);
//	}
//
//	vertices = new float[verticesList.size()];
//
//	for (Integer i = 0; i < verticesList.size(); i++)
//	{
//		vertices[i] = verticesList.get(i);
//	}
//
//
//	// a float has 4 bytes so we allocate for each coordinate 4 bytes
//	ByteBuffer vertexByteBuffer = ByteBuffer.allocateDirect(vertices.length * 4);
//	vertexByteBuffer.order(ByteOrder.nativeOrder());
//
//	// allocates the memory from the byte buffer
//	vertexBuffer = vertexByteBuffer.asFloatBuffer();
//
//	// fill the vertexBuffer with the vertices
//	vertexBuffer.put(vertices);
//
//	// set the cursor position to the beginning of the buffer
//	vertexBuffer.position(0);
//
//
//	gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);
//
//	// set the colour for the triangle
//	//gl.glColor4f(0.0f, 1.0f, 0.0f, 0.5f);
//	gl.glColor4f((float)Color.red(color) / 255.0f, 
//			(float)Color.green(color) / 255.0f, 
//			(float)Color.blue(color) / 255.0f,
//			0.5f);
//
//	// Point to our vertex buffer
//	gl.glVertexPointer(2, GL10.GL_FLOAT, 0, vertexBuffer);
//
//	// Draw the vertices as triangle strip
//	gl.glDrawArrays(GL10.GL_LINE_LOOP, 0, vertices.length / 2);
//
//	//Disable the client state before leaving
//	gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
//	//        GL.glBegin(GL.GL_LINE_LOOP);
//	//        GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
//	//        for (Integer i = 0; i <= 360; i += 5)
//	//        {
//	//            double angle = (double)i / 360.0 * Math.PI * 2;
//	//            GL.glVertex2f(loc.x + (float)Math.sin(angle) * radious, loc.y + (float)Math.cos(angle) * radious);
//	//        }
//	//        GL.glEnd();
//}
