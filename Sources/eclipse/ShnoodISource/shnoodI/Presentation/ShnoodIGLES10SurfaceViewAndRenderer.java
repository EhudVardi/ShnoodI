package shnoodI.Presentation;

import java.io.IOException;
import java.util.LinkedList;
import java.util.Vector;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Ball;
import shnoodI.Common.Collision;
import shnoodI.Common.CollisionBallToBallReaction;
import shnoodI.Common.CollisionTimeAndIndex;
import shnoodI.Common.Constants;
import shnoodI.Common.GamePlayerQueue;
import shnoodI.Common.GameState;
import shnoodI.Common.Player;
import shnoodI.Common.Pot;
import shnoodI.Common.ShnoodiOptions;
import shnoodI.Common.Wall;
import shnoodI.Common.vector2d;
import shnoodI.GLES.Quad;
import shnoodI.GLES.TexFont;
import shnoodI.GLES.Texture;
import shnoodI.GLES.TextureLoader;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Logic.ShnoodIPhysics;
import shnoodI.Presentation.R;
import shnoodI.PresentationLogic.GameController;
import shnoodI.PresentationLogic.GameControllerButton;
import shnoodI.PresentationLogic.GameControllerButton;
import shnoodI.PresentationLogic.GameControllerButtonRectangle;
import shnoodI.PresentationLogic.GameControllerButtonText;
import shnoodI.PresentationLogic.GameControllerRuler;
import shnoodI.PresentationLogic.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.ShnoodIHandlerSoundPool;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.Rect;
import android.media.AudioManager;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

public class ShnoodIGLES10SurfaceViewAndRenderer extends GLSurfaceView implements GLSurfaceView.Renderer {

	public ShnoodIHandlerGLES GLESHandler;


	
	
	private Context mContext;
	private ShnoodiOptions mOptions;

	public ShnoodIGame game;

	
	Integer mtableColor = Color.rgb(8, 130, 55);


	public GameControllerButton buttonRotateStrongLeft;
	public GameControllerButton buttonRotateStrongRight;
	public GameControllerButton buttonRotateMediumLeft;
	public GameControllerButton buttonRotateMediumRight;
	public GameControllerButton buttonShowMainMenu;
	public GameControllerRuler rulerFireStrength;
	public GameControllerButtonRectangle buttonTableRectanlge;


	float twtswr = 0.93f; //tableWidthToSurfaceWidthRatio
	float thtshr = 0.90f; //tableHeightToSurfaceHeightRatio

	ShnoodIHandlerSoundPool SoundHandler;
	
	
	long LastRenderTimeStamp = 0;
	private double fps = 60;
	

	public ShnoodIGLES10SurfaceViewAndRenderer(Context context, AudioManager audioManager, ShnoodiOptions options)
	{
		super(context);

		this.mContext = context;
		this.mOptions = options;

		setRenderer(this);
		setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);


		
		this.SoundHandler = new ShnoodIHandlerSoundPool(context, audioManager, new int[] { R.raw.pool_ball_hit_light , R.raw.pool_ball_hit_hard , R.raw.sound_poolshot_hifi});
	}

	public void onSurfaceCreated(GL10 gl, EGLConfig config) 
	{
		gameSurfaceCreated(gl);
	}

	public void onSurfaceChanged(GL10 gl, int width, int height) 
	{
		gameSurfaceChanged(gl, width, height);
	}

	public void onDrawFrame(GL10 gl) 
	{
		gameMainLoop_syncToOneFrame(gl);
		//gameMainLoop_stepByStep(gl); 
	}

	@Override
	public boolean onTouchEvent(MotionEvent e) {
		gameTouchInput(e);
		return true;
	}


	
	private void gameSurfaceCreated(GL10 gl) {
		
		GLESHandler = new ShnoodIHandlerGLES(gl, mContext);
		

		//init game object and game ui here because we need the surfaceView to be initialized, so width and height will be noted

		//init game object
		if (this.game == null)
		{
			initGameObject(
					(int)((float)this.getWidth() * (1 - twtswr)),
					(int)((float)this.getHeight() * (1 -  thtshr)),
					(int)((float)this.getWidth() *  twtswr),
					(int)((float)this.getHeight() *  thtshr),
					mOptions.rackSize,
					mOptions.ballSize,
					mOptions.P1Name,
					mOptions.P2Name
					);
		}

		//init game ui
		initGameControllers(this.getWidth(), this.getHeight());
	}

	private void gameSurfaceChanged(GL10 gl, int width, int height) {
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
	}
	
	private void gameMainLoop_syncToOneFrame(GL10 gl) {
		////main loop
		double elapsed = System.nanoTime() - LastRenderTimeStamp;
		double frameTime = 1.0 / (fps * shnoodI.Common.Constants.NANO_EPSILON) ;

		if (elapsed > frameTime)
		{
			double timeCounter = 0;

			do 
			{
				//run a step in the game
				game.DoGameLoop();
				Collision currCol = game.currentCollision;

				//playPoolHitSound
				if (mOptions.SoundsVolume > 0)
				{
					if (currCol.closestHitBallIndex != -1)
					{
						if (currCol.hitWithBallWallWalltip == 0)
						{
							SoundHandler.playSound(0, 1.0f, (float)mOptions.SoundsVolume / 100f);
						}
						else if (currCol.hitWithBallWallWalltip == 1)
						{
							SoundHandler.playSound(1, 1.0f, (float)mOptions.SoundsVolume / 100f);
						}
						else if (currCol.hitWithBallWallWalltip == 2)
						{
							SoundHandler.playSound(2, 1.0f, (float)mOptions.SoundsVolume / 100f);
						}//
					}
				}

				timeCounter += currCol.TTC;
			} 
			while (timeCounter < 1f);

			drawGLMain(gl);
			LastRenderTimeStamp = System.nanoTime();

			gameControllersInputRespond();
		}
	}
	private void gameMainLoop_stepByStep(GL10 gl) {
		////main loop

		//run a step in the game
		game.DoGameLoop();
		Collision currCol = game.currentCollision;

		//playPoolHitSound
		if (mOptions.SoundsVolume > 0)
		{
			if (currCol.closestHitBallIndex != -1)
			{
				if (currCol.hitWithBallWallWalltip == 0)
				{
					SoundHandler.playSound(0, 1.0f, (float)mOptions.SoundsVolume / 100f);
				}
				else
				{
					SoundHandler.playSound(1, 1.0f, (float)mOptions.SoundsVolume / 100f);
				}
			}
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

		gameControllersInputRespond();
	}

	private void gameTouchInput(MotionEvent e) {
		releaseAllUIControls();
		vector2d Ct = new vector2d(e.getX(), this.getHeight() - e.getY());

		vector2d ditTobuttonShowMenu = inCircleButtonRange(Ct, buttonShowMainMenu);

		if (ditTobuttonShowMenu != null)
		{
			buttonShowMainMenu.PressButton();
		}

		
		if (game.gameState == GameState.WaitForPlayerInput)
		{

			if (vector2d.Length(vector2d.Sub(game.pick, game.release)) == 0)
			{
				game.release.X = 0.0f;
				game.release.Y = 80.0f;
			}


			vector2d ditTobuttonRotateStrongLeft = inCircleButtonRange(Ct, buttonRotateStrongLeft);
			vector2d ditTobuttonRotateMediumLeft = inCircleButtonRange(Ct, buttonRotateMediumLeft);
			vector2d ditTobuttonRotateMediumRight = inCircleButtonRange(Ct, buttonRotateMediumRight);
			vector2d ditTobuttonRotateStrongRight = inCircleButtonRange(Ct, buttonRotateStrongRight);

			double inRulerRange = InRulerRange(Ct, rulerFireStrength).X;

			
			//vector2d location = new vector2d(game.gameViewBounds.left, game.gameViewBounds.top);
			//vector2d size = new vector2d(game.gameViewBounds.width(), game.gameViewBounds.height());
			
			vector2d inGameTableRange = inRectangleButtonRange(Ct, new vector2d(game.bd.get(0).Location), buttonTableRectanlge);


			if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE)
			{
				if (ditTobuttonRotateStrongLeft != null)
				{
					buttonRotateStrongLeft.PressButton();
				}
				else if (ditTobuttonRotateMediumLeft != null)
				{
					buttonRotateMediumLeft.PressButton();
				}
				else if (ditTobuttonRotateMediumRight != null)
				{
					buttonRotateMediumRight.PressButton();
				}
				else if (ditTobuttonRotateStrongRight != null)
				{
					buttonRotateStrongRight.PressButton();
				}

				else if (inRulerRange != -1f)
				{
					rulerFireStrength.Position = (float) (inRulerRange / rulerFireStrength.Length);
				}
				else if (inGameTableRange != null)
				{
					game.pick = new vector2d();
					game.release = inGameTableRange.Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength);
				}
			}
			else if (e.getAction() == MotionEvent.ACTION_UP)
			{
				if (inRulerRange != -1f)
				{
					rulerFireStrength.PressButton();
				}
			}

		}
	}

	
	
	private void gameControllersInputRespond() {
		//respond to ui button presses, given in the activity touch  listener
		if (buttonRotateStrongLeft.IsPressed) 
			game.rotatePickReleaseLeft(Constants.rotateAngleMedium);
		if (buttonRotateMediumLeft.IsPressed) 
			game.rotatePickReleaseLeft(Constants.rotateAngleSlow);
		if (buttonRotateMediumRight.IsPressed) 
			game.rotatePickReleaseRight(Constants.rotateAngleSlow);
		if (buttonRotateStrongRight.IsPressed) 
			game.rotatePickReleaseRight(Constants.rotateAngleMedium);
		if (rulerFireStrength.IsPressed)
		{
			game.FireCue(rulerFireStrength.Position);
			rulerFireStrength.ReleaseButton();
		}
		if (buttonShowMainMenu.IsPressed)
		{
			if (buttonShowMainMenu.isButtonPressTimeOverMinimum())
			{
				if (game.gameState != GameState.Menu)
					game.gameState = GameState.Menu;
				else
				{
					game.gameState = GameState.WaitForPlayerInput;
				}
				buttonShowMainMenu.ReleaseButton();
			}
		}
		if (buttonTableRectanlge.IsPressed) 
		{
			
		}
		
	}
	
	
	

	public void initGameObject(int x, int y, int width, int height, int rackSize, int ballSize, String P1Name, String P2Name)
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


		double PotSize = (double)ballSize * 1.5f;
		double friction = 0.025f;
		Integer startHP = 99;


		Vector<Player> players = new Vector<Player>();
		players.add(new Player(P1Name, 0 , Color.BLUE, null));
		players.add(new Player(P2Name, 0 , Color.RED, null));

		java.util.Queue<Player> playerQueue = new LinkedList<Player>(players);
		game.turnQueue = new GamePlayerQueue(playerQueue);

		game.friction = friction;
		game.ballPeakHealth = startHP;
		game.gameTime = 0;

		game.gameViewBounds = new Rect(x, y, x + width, y + height);

		game.currentCollision = new Collision();


		for (Integer i = 0; i < game.turnQueue.Count(); i++)
		{
			Player p = (Player)game.turnQueue.turn.toArray()[i];

			PointF location = new PointF(game.gameViewBounds.width() / (game.turnQueue.Count() + 1) * (i + 1) , game.gameViewBounds.height() - 6 * (int)ballSize);
			Vector<Ball> playerNBalls = game.BallSet_Snooker(rackSize, ballSize, startHP, location, p.Color);
			p.OwnedBalls = playerNBalls;

			game.bd.addAll(playerNBalls);
		}

		Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.gameViewBounds.width() / 2, 6 * (int)ballSize), Color.WHITE);
		game.bd.add(0, cue);

		//game.Table_PoolTable(PotSize * 0.6f, PotSize, Color.argb(255, 1, 20, 2), Color.BLACK);
		game.Table_PoolTable(PotSize, PotSize, Color.argb(255, 1, 20, 2), Color.BLACK);

		game.gameState = GameState.Initialize;
	}
	public void initGameControllers(int width, int height) {


		float maxButtonRadious = (1f- thtshr) *  height / 2f;


		vector2d loc = new vector2d((1f - twtswr) * width, 0f);
		vector2d size = new vector2d(twtswr * width, (1-thtshr) * height);

		float buttonEqualDistDivision = (float)size.X / 6f;

		vector2d buttonFireCueLocation =  new vector2d(loc).Add(new vector2d(size).Scale(0.5));
		vector2d buttonRotateStrongLeftLocation =  new vector2d(buttonFireCueLocation).Add(new vector2d(- 2 * buttonEqualDistDivision, 0));
		vector2d buttonRotateMediumLeftLocation =  new vector2d(buttonFireCueLocation).Add(new vector2d(- 1 * buttonEqualDistDivision, 0));
		vector2d buttonRotateMediumRightLocation =  new vector2d(buttonFireCueLocation).Add(new vector2d( 1 * buttonEqualDistDivision, 0));
		vector2d buttonRotateStrongRightLocation =  new vector2d(buttonFireCueLocation).Add(new vector2d( 2 * buttonEqualDistDivision, 0));
		vector2d buttonShowMenuLocation =  new vector2d((1 - twtswr) * width / 2,(1 - thtshr) * height / 2);
		vector2d rulerFireStrengthLocation =  new vector2d((1-twtswr) * width / 2f, (1-thtshr) * height);

		buttonRotateStrongLeft = new GameControllerButton(buttonRotateStrongLeftLocation, (float)Math.PI, Color.YELLOW, Color.DKGRAY, 0, maxButtonRadious * 0.8f);
		buttonRotateMediumLeft = new GameControllerButton(buttonRotateMediumLeftLocation, (float)Math.PI, Color.YELLOW, Color.DKGRAY, 0, maxButtonRadious* 0.9f);
		buttonRotateMediumRight = new GameControllerButton(buttonRotateMediumRightLocation, 0f, Color.YELLOW, Color.DKGRAY, 0, maxButtonRadious* 0.9f);
		buttonRotateStrongRight = new GameControllerButton(buttonRotateStrongRightLocation, 0f, Color.YELLOW, Color.DKGRAY, 0, maxButtonRadious* 0.8f);
		buttonShowMainMenu = new GameControllerButton(buttonShowMenuLocation, 0f, Color.argb(255, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), Color.argb(64, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), 2000000000, maxButtonRadious* 0.5f);
		rulerFireStrength = new GameControllerRuler(rulerFireStrengthLocation, (float)Math.PI / 2.0f, Color.YELLOW, Color.DKGRAY, 0, height * thtshr, (1-twtswr) * width / 2f);
		buttonTableRectanlge = new GameControllerButtonRectangle(new vector2d(game.gameViewBounds.left, game.gameViewBounds.top), 0f, Color.WHITE, Color.TRANSPARENT, 0, 100f, new vector2d(game.gameViewBounds.width(), game.gameViewBounds.height()));
	}
	

	
	
	private void drawGLMain(GL10 gl) {

		gl.glClear(GL10.GL_COLOR_BUFFER_BIT | GL10.GL_DEPTH_BUFFER_BIT);
		gl.glClearColor((float)Color.red(mtableColor) / 255.0f, 
				(float)Color.green(mtableColor) / 255.0f, 
				(float)Color.blue(mtableColor) / 255.0f,
				0.7f);

		gl.glMatrixMode(GL10.GL_MODELVIEW);
		gl.glLoadIdentity();

		//temporary
		vector2d tableLoc = new vector2d(game.gameViewBounds.left, game.gameViewBounds.top);
		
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

			DrawGameUserInteractionResult(gl, game.bd, game.walls, game.pick, game.release, tableLoc);

		case RunTurn:

			DrawGameBalls(gl, game.bd, tableLoc);
			
			if (mOptions.ShowBallPoints) DrawGameBallsPoints(gl, game.bd, tableLoc);
			
			DrawGamePots(gl, game.pots, tableLoc);
			
			DrawGameWalls(gl, game.walls, tableLoc);
			
			DrawGameScoreBoard(gl, tableLoc);

			DrawGameUIControllers(gl);

			DrawGameTableDivision(gl);

			break;

		case End:
			DrawGameWinnerText(gl);
			DrawGameScoreBoard(gl, tableLoc);
			break;

		default:
			break;
		}

		

	}

	
	private void DrawGameMenu(GL10 gl, Vector<Ball> bd) 
	{
		DrawShaniText(gl);
	}
	
	private void DrawGameUIControllers(GL10 gl) {
		//draw game controllers
		DrawControllerButton(gl, buttonRotateStrongLeft, GLESHandler.texIDButtonArrowPlane);
		DrawControllerButton(gl, buttonRotateStrongRight, GLESHandler.texIDButtonArrowPlane);
		DrawControllerButton(gl, buttonRotateMediumLeft, GLESHandler.texIDButtonArrowPlane);
		DrawControllerButton(gl, buttonRotateMediumRight, GLESHandler.texIDButtonArrowPlane);
		DrawControllerRuler(gl, rulerFireStrength);
		DrawControllerButton(gl, buttonShowMainMenu, GLESHandler.texIDBallPlane);
		DrawControllerButton(gl, buttonTableRectanlge, GLESHandler.texIDBallPlane);
	}

	private void DrawGameScoreBoard(GL10 gl, vector2d tableLoc) {
		//draw score board old
		Player[] players = game.turnQueue.getPlayersAsArray();

		if (players.length == 2)
		{
			String player1ScoreText = "--<(" + players[0].getPlayerScoreText() + ")>-- ";
			int x1 = this.getWidth() / 3 - GLESHandler.font.GetTextLength(player1ScoreText) + (int)tableLoc.X;
			int y1 = this.getHeight() - GLESHandler.font.GetTextHeight();
			GLESHandler.drawGLESText(gl, player1ScoreText, 1.0f, x1, y1, players[0].Color);

			String player2ScoreText = players[1].getPlayerScoreText();
			int x2 = this.getWidth() / 3 * 2 - GLESHandler.font.GetTextLength(player2ScoreText) + (int)tableLoc.X;
			int y2 = this.getHeight() - GLESHandler.font.GetTextHeight();
			GLESHandler.drawGLESText(gl, player2ScoreText, 1.0f, x2, y2, players[1].Color);

		}

	}

	private void DrawGameWinnerText(GL10 gl) {
		//draw winner text
		Player winner = game.turnQueue.GetWinner();
		String text = winner.Name + " wins the game!";
		GLESHandler.drawGLESText(gl, text, 1.0f, (game.gameViewBounds.width() - GLESHandler.font.GetTextLength(text) )/ 2, (game.gameViewBounds.height() - GLESHandler.font.GetTextHeight() )/ 2 , Color.YELLOW);
	}

	private void DrawShaniText(GL10 gl) {

		//draw shani's text
		String text = "<I Love You Shani>";
		GLESHandler.drawGLESText(gl, text, 1.0f, this.getWidth() - GLESHandler.font.GetTextLength(text),  3 , Color.RED);

		//draw image
		GLESHandler.drawGLESQuad(gl, this.getWidth() / 2f, this.getHeight() / 2f, 0f, Color.WHITE, this.getWidth(), this.getHeight(), GLESHandler.texIDILoveYouShani);
	}

	private void DrawGameUserInteractionResult(GL10 gl, Vector<Ball> bd, Vector<Wall> walls, vector2d pick, vector2d release, vector2d tableLoc) {
		//draw user interaction result
		vector2d pickRelease = vector2d.Sub(release, pick);
		if (pickRelease.Length() > Constants.EPSILON)
		{
			int cuePredColor = Color.argb(127, 255, 255, 255);

			//draw user PickRelease vector
			//DrawGLESLine(gl, vector2dStatic.Add(bd.get(0).Location,tableLoc), vector2dStatic.Add(pickRelease, bd.get(0).Location).Add(tableLoc), Color.WHITE);
			GLESHandler.drawGLESArrowUsingLine(gl, vector2d.Add(bd.get(0).Location,tableLoc), vector2d.Add(pickRelease, bd.get(0).Location).Add(tableLoc), 0.2f, cuePredColor, true, Math.PI / 8.0);

			//draw predicting hit
			vector2d cueSpeedTemp = new vector2d(bd.get(0).Speed);
			bd.get(0).Speed = pickRelease;


			CollisionTimeAndIndex colWithBall = ShnoodIPhysics.GetClosestBallIndexAndTTC(bd.get(0), bd);
			CollisionTimeAndIndex colBnW = ShnoodIPhysics.GetClosestWallIndexAndTTC(bd.get(0), walls);
			CollisionTimeAndIndex colBnWT = ShnoodIPhysics.GetClosestWallTipIndexAndTTC(bd.get(0), walls);

			double tt = Math.min(Math.min(colWithBall.TTC, colBnW.TTC), colBnWT.TTC);


			vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2d.Scale(pickRelease, tt));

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
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, vector2d.Add(cuePredictedPosition, tableLoc), (float)bb1.Radious, cuePredColor, GLESHandler.texIDBallPlane);
				//- optional- draw a hollow circle on target ball
				//DrawGLESCircle(gl, bb2.Location.getPointF().x + (float)tableLoc.X, bb2.Location.getPointF().y + (float)tableLoc.Y, (float)bb2.Radious, cuePredColor, texIDHollowEvenThickerBallPlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, vector2d.Add(bb1.Location, tableLoc), vector2d.Add(bb1.Location, tableLoc).Add(ColBtBR.Ball1SpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), 0.2f, cuePredColor, true, Math.PI / 8.0);
				//draw the target ball speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, vector2d.Add(bb2.Location, tableLoc), vector2d.Add(bb2.Location, tableLoc).Add(ColBtBR.Ball2SpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), 0.2f, game.turnQueue.Current().Color, true, Math.PI / 8.0);

			}
			else if (tt == colBnW.TTC && tt != Integer.MAX_VALUE)
			{
				//
				//hit with wall Collision reaction
				Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
				Wall w = walls.get(  colBnW.CollideWith);

				//hit with wall coliision reaction
				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithWallReaction(bb1, vector2d.Sub(w.P2, w.P1).Normal());

				//draw the predicted cue position at hit time
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, vector2d.Add(cuePredictedPosition, tableLoc), (float)bd.get(0).Radious, cuePredColor, GLESHandler.texIDBallPlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, vector2d.Add(bb1.Location, tableLoc), vector2d.Add(bb1.Location, tableLoc).Add(cueSpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), 0.2f, cuePredColor, true, Math.PI / 8.0);

			}
			else if (tt == colBnWT.TTC && tt != Integer.MAX_VALUE)
			{
				//hit with wall Collision reaction
				Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
				Wall w = walls.get(colBnWT.CollideWith);
				vector2d P1Ct = vector2d.Sub(cuePredictedPosition, w.P1);

				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(bb1, P1Ct);

				//draw the predicted cue position at hit time
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, vector2d.Add(cuePredictedPosition, tableLoc), (float)bb1.Radious, cuePredColor, GLESHandler.texIDBallPlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, vector2d.Add(bb1.Location, tableLoc), vector2d.Add(bb1.Location, tableLoc).Add(cueSpeedAfter.Normal().Scale(bb1.Radious * 6)), 0.2f, cuePredColor,  true, Math.PI / 8.0);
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
			GLESHandler.drawGLESLine_UsingQuadTex(gl, vector2d.Add(w.P1, tableLoc), vector2d.Add(w.P2, tableLoc), 1f, w.color);
			//GLESHandler.DrawGLESArrow(gl, vector2d.Add(w.P1, tableLoc), vector2d.Add(w.P2, tableLoc), 10f, Color.BLUE, false, 0.5);
		}
	}

	private void DrawGamePots(GL10 gl, Vector<Pot> pots, vector2d tableLoc) {
		//draw pots
		for (Integer i = 0; i < pots.size(); i++)
		{
			Pot p = pots.get(i);
			GLESHandler.drawGLESCircle_UsingQuadTex(gl, vector2d.Add(p.Location, tableLoc),(float)p.Radious, p.Color, GLESHandler.texIDBallPlane);
		}
	}

	private void DrawGameBalls(GL10 gl, Vector<Ball> bd, vector2d tableLoc) {
		//draw balls
		for (Integer i = 0; i < bd.size(); i++)
		{
			Ball b = bd.get(i);

			vector2d v = vector2d.Add(b.Location, tableLoc);
			GLESHandler.drawGLESCircle_UsingQuadTex(gl, v, (float)b.Radious, b.Color, GLESHandler.texIDBallPlane);
		}
	}

	private void DrawGameBallsPoints(GL10 gl, Vector<Ball> bd, vector2d tableLoc) {
		//draw balls
		for (Integer i = 0; i < bd.size(); i++)
		{
			Ball b = bd.get(i);

			vector2d v = vector2d.Add(b.Location, tableLoc);
			String ballHealth = String.valueOf(b.Health);
			float scale = (float)(1.5 * b.Radious) / (float)GLESHandler.font.GetTextHeight();
			int x = (int)(v.X - (float)GLESHandler.font.GetTextLength(ballHealth)  * scale / 2.f);
			int y = (int)(v.Y - (float)GLESHandler.font.GetTextHeight() * scale / 2.f);

			GLESHandler.drawGLESText(gl, ballHealth, scale, x, y, Color.WHITE);
		}
	}

	private void DrawGameTableDivision(GL10 gl) {

		GLESHandler.drawGLESLine_UsingQuadTex(gl, new vector2d(0, (1 - thtshr) * this.getHeight()), new vector2d(this.getWidth(),  (1 - thtshr) * this.getHeight()), 1f, Color.BLACK);
		GLESHandler.drawGLESLine_UsingQuadTex(gl, new vector2d((1-twtswr ) * this.getWidth(), 0), new vector2d((1-twtswr ) * this.getWidth(), this.getHeight()), 1f, Color.BLACK);
	}


	
	private void DrawControllerButton(GL10 gl, GameControllerButton button, Texture texture) {
		
		GLESHandler.drawGLESQuad(gl, (float)button.Location.X, (float)button.Location.Y, button.Direction, button.getCurrentButtonColor(), button.Radious * 2, button.Radious * 2, texture);
	}

	private void DrawControllerButtonText(GL10 gl, GameControllerButtonText button) {

		GLESHandler.drawGLESText(gl, button.Text, button.Radious, (int)button.Location.X, (int)button.Location.Y, button.getCurrentButtonColor());
	}

	private void DrawControllerRuler(GL10 gl, GameControllerRuler ruler) {
		
		vector2d rv1 = ruler.Location;
		vector2d rv2 = (new vector2d(1,0)).RotateLeft(ruler.Direction).Scale(ruler.Length * ruler.Position).Add(rv1);

		GLESHandler.drawGLESArrowUsingLine(gl, rv1, rv2, ruler.Width, ruler.getCurrentRulerColor(), false, 0.5f);
	}

	
	
	
	









	

	
	
	
	private void releaseAllUIControls() {
		buttonRotateStrongLeft.ReleaseButton();
		buttonRotateMediumLeft.ReleaseButton();
		buttonRotateMediumRight.ReleaseButton();
		buttonRotateStrongRight.ReleaseButton();
		buttonShowMainMenu.ReleaseButton();
		buttonTableRectanlge.ReleaseButton();
	}

	
	private vector2d inCircleButtonRange(vector2d Ct, GameControllerButton button) {
		return GameController.inCircleRange(Ct, button.Location, button.Radious);
	}

	private vector2d InRulerRange(vector2d Ct, GameControllerRuler ruler) {
		vector2d P1 = ruler.Location; 
		vector2d P2 = new vector2d(ruler.Location.X +  ruler.Length * Math.cos(ruler.Direction), ruler.Location.Y +  ruler.Length * Math.sin(ruler.Direction));
		return new vector2d(GameController.inSegmentRange(Ct, P1, P2, ruler.Width), 0f);
	}

	private vector2d inTextButtonRange(vector2d Ct, GameControllerButton button, float textNormalScaleHeight, float textNormalScaleLength) {

		return new vector2d(GameController.inSegmentRange(Ct, new vector2d(button.Location.X, button.Location.Y + textNormalScaleHeight / 2f * button.Radious) , new vector2d(button.Location.X + textNormalScaleLength, button.Location.Y + textNormalScaleHeight / 2f), textNormalScaleHeight / 2f), 0f);

	}

	
	private vector2d inRectangleButtonRange(vector2d Ct, vector2d cueLocation, GameControllerButtonRectangle button) {
		
		vector2d tableButtomLeft = new vector2d(button.Location);
		vector2d tableTopRight = new vector2d(button.Location).Add(button.Size);

		if (GameController.inRectabgleRange(Ct, cueLocation, tableButtomLeft, tableTopRight))
		{
			return vector2d.Sub(Ct, cueLocation.Add(tableButtomLeft));
		}
		else
		{
			return null;
		}
	}

	

	

	
}



