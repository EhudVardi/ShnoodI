package shnoodI.PresentationLogic;

import java.util.LinkedList;
import java.util.Vector;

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
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIFactory;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Logic.ShnoodIPhysics;
import shnoodI.Presentation.R;
import shnoodI.Sound.ShnoodIHandlerSoundPool;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.Rect;
import android.media.AudioManager;
import android.view.MotionEvent;

public class ShnoodiGameAnimator {



	public ShnoodIGame game;

	public ShnoodIHandlerSoundPool SoundHandler;

	public ShnoodIHandlerGLES GLESHandler;


	float twtswr = 0.93f; //tableWidthToSurfaceWidthRatio
	float thtshr = 0.90f; //tableHeightToSurfaceHeightRatio


	private Context mContext;
	private ShnoodiOptions mOptions;

	private vector2d SurfaceSize;

	public void gameSurfaceCreated(GL10 gl, Context context, AudioManager audioManager, ShnoodiOptions options, int width, int height) {

		mContext = context;
		mOptions = options;
		SurfaceSize = new vector2d(width, height);




		GLESHandler = new ShnoodIHandlerGLES(gl, context);

		SoundHandler = new ShnoodIHandlerSoundPool(context, audioManager, new int[] { R.raw.pool_ball_hit_light , R.raw.pool_ball_hit_hard , R.raw.sound_poolshot_hifi});

		//init game object and game ui here because we need the surfaceView to be initialized, so width and height will be noted

		//init game object
		if (this.game == null)
		{
			this.game = ShnoodIFactory.initGameObject(
					(int)((float)width * (1 - twtswr)),
					(int)((float)height * (1 -  thtshr)),
					(int)((float)width *  twtswr),
					(int)((float)height *  thtshr),
					options.rackSize,
					options.ballSize,
					options.P1Name,
					options.P2Name
					);
		}

		//init game ui
		initGameControllers(width, height);
	}

	public void gameSurfaceChanged(GL10 gl, int width, int height) {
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




		this.SurfaceSize = new vector2d(width, height);
	}


	long LastRenderTimeStamp = 0;
	private double fps = 60;

	public void gameMainLoop_syncToOneFrame(GL10 gl) {
		////main loop
		double elapsed = System.nanoTime() - LastRenderTimeStamp;
		double frameTime = 1.0 / (fps * shnoodI.Common.Constants.NANO_EPSILON) ;

		if (elapsed > frameTime)
		{
			double frameTimeAcc = 0;
			int loopCounter = 0;
			while (frameTimeAcc < 1f)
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

				frameTimeAcc += currCol.TTC;
				loopCounter++;
			} 
			
			drawGLMain(gl);
			LastRenderTimeStamp = System.nanoTime();

			gameControllersInputRespond();
		}
	}
	public void gameMainLoop_stepByStep(GL10 gl) {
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


	//game input listener

	public GameControllerButton buttonRotateStrongLeft;
	public GameControllerButton buttonRotateStrongRight;
	public GameControllerButton buttonRotateMediumLeft;
	public GameControllerButton buttonRotateMediumRight;
	public GameControllerButton buttonShowMainMenu;
	public GameControllerRuler rulerFireStrength;
	public GameControllerButtonRectangle buttonTableRectanlge;

	public void gameTouchInput(MotionEvent e) {
		releaseAllUIControls();
		vector2d Ct = new vector2d(e.getX(), this.SurfaceSize.Y - e.getY());

		vector2d ditTobuttonShowMenu = buttonShowMainMenu.isPointIncontrollerRange(Ct);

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

			vector2d ditTobuttonRotateStrongLeft = buttonRotateStrongLeft.isPointIncontrollerRange(Ct);
			vector2d ditTobuttonRotateMediumLeft = buttonRotateMediumLeft.isPointIncontrollerRange(Ct);
			vector2d ditTobuttonRotateMediumRight = buttonRotateMediumRight.isPointIncontrollerRange(Ct);
			vector2d ditTobuttonRotateStrongRight = buttonRotateStrongRight.isPointIncontrollerRange(Ct);
			vector2d inRulerRange = rulerFireStrength.isPointIncontrollerRange(Ct);
			vector2d inGameTableRange = buttonTableRectanlge.isPointIncontrollerRange(Ct, new vector2d(game.bd.get(0).Location));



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

				else if (inRulerRange != null)
				{
					rulerFireStrength.Position = (float) (inRulerRange.X / rulerFireStrength.Length);
				}
				else if (inGameTableRange != null)
				{
					buttonTableRectanlge.PressButton();
				}
				else if (inRulerRange == null)
				{
					rulerFireStrength.ReleaseButton();
				}
			}
			else if (e.getAction() == MotionEvent.ACTION_UP)
			{
				if (inRulerRange != null)
				{
					rulerFireStrength.PressButton();
				}
			}

		}
	}

	public void gameControllersInputRespond() {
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
			game.pick = new vector2d();
			game.release = new vector2d(buttonTableRectanlge.LastCueLocToCtLoc).Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength);
		}

	}

	private void releaseAllUIControls() {
		buttonRotateStrongLeft.ReleaseButton();
		buttonRotateMediumLeft.ReleaseButton();
		buttonRotateMediumRight.ReleaseButton();
		buttonRotateStrongRight.ReleaseButton();
		buttonShowMainMenu.ReleaseButton();
		buttonTableRectanlge.ReleaseButton();
	}


	
//	public void initGameControllers_old(int width, int height) {
//
//		float maxButtonRadious = (1f- thtshr) *  height / 2f;
//
//		vector2d loc = new vector2d((1f - twtswr) * width, 0f);
//		vector2d size = new vector2d(twtswr * width, (1-thtshr) * height);
//
//		float buttonEqualDistDivision = (float)size.X / 6f;
//
//		vector2d buttonFireCueLocation =  new vector2d(loc).Add(new vector2d(size).Scale(0.5));
//		vector2d buttonRotateStrongLeftLocation =  new vector2d(buttonFireCueLocation).Add(new vector2d(- 2 * buttonEqualDistDivision, 0));
//		vector2d buttonRotateMediumLeftLocation =  new vector2d(buttonFireCueLocation).Add(new vector2d(- 1 * buttonEqualDistDivision, 0));
//		vector2d buttonRotateMediumRightLocation =  new vector2d(buttonFireCueLocation).Add(new vector2d( 1 * buttonEqualDistDivision, 0));
//		vector2d buttonRotateStrongRightLocation =  new vector2d(buttonFireCueLocation).Add(new vector2d( 2 * buttonEqualDistDivision, 0));
//		vector2d buttonShowMenuLocation =  new vector2d((1 - twtswr) * width / 2,(1 - thtshr) * height / 2);
//		vector2d rulerFireStrengthLocation =  new vector2d((1-twtswr) * width / 2f, (1-thtshr) * height);
//
//		buttonRotateStrongLeft = new GameControllerButton(GLESHandler, buttonRotateStrongLeftLocation, (float)Math.PI, Color.YELLOW, Color.DKGRAY, 0, maxButtonRadious * 0.8f);
//		buttonRotateMediumLeft = new GameControllerButton(GLESHandler, buttonRotateMediumLeftLocation, (float)Math.PI, Color.YELLOW, Color.DKGRAY, 0, maxButtonRadious* 0.9f);
//		buttonRotateMediumRight = new GameControllerButton(GLESHandler, buttonRotateMediumRightLocation, 0f, Color.YELLOW, Color.DKGRAY, 0, maxButtonRadious* 0.9f);
//		buttonRotateStrongRight = new GameControllerButton(GLESHandler, buttonRotateStrongRightLocation, 0f, Color.YELLOW, Color.DKGRAY, 0, maxButtonRadious* 0.8f);
//		buttonShowMainMenu = new GameControllerButton(GLESHandler, buttonShowMenuLocation, 0f, Color.argb(255, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), Color.argb(64, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), 2000000000, maxButtonRadious* 0.5f);
//		rulerFireStrength = new GameControllerRuler(GLESHandler, rulerFireStrengthLocation, (float)Math.PI / 2.0f, Color.YELLOW, Color.DKGRAY, 0, height * thtshr, (1-twtswr) * width / 2f);
//		buttonTableRectanlge = new GameControllerButtonRectangle(GLESHandler, new vector2d(game.gameViewBounds.left, game.gameViewBounds.top), 0f, Color.WHITE, Color.TRANSPARENT, 0, 100f, new vector2d(game.gameViewBounds.width(), game.gameViewBounds.height()));
//
//	}

	public void initGameControllers(int width, int height) {


		float r = 15;
		vector2d buttonRotateStrongLeftLocation =  new vector2d(232,18);
		vector2d buttonRotateMediumLeftLocation =  new vector2d(315,18);
		vector2d buttonRotateMediumRightLocation =  new vector2d(484,18);
		vector2d buttonRotateStrongRightLocation =  new vector2d(548,18);
		vector2d buttonShowMenuLocation =  new vector2d(19,445);

		buttonRotateStrongLeft = new GameControllerButton(GLESHandler, buttonRotateStrongLeftLocation, (float)Math.PI, Color.YELLOW, Color.DKGRAY, 0, r);
		buttonRotateMediumLeft = new GameControllerButton(GLESHandler, buttonRotateMediumLeftLocation, (float)Math.PI, Color.YELLOW, Color.DKGRAY, 0, r);
		buttonRotateMediumRight = new GameControllerButton(GLESHandler, buttonRotateMediumRightLocation, 0f, Color.YELLOW, Color.DKGRAY, 0, r);
		buttonRotateStrongRight = new GameControllerButton(GLESHandler, buttonRotateStrongRightLocation, 0f, Color.YELLOW, Color.DKGRAY, 0, r);
		buttonShowMainMenu = new GameControllerButton(GLESHandler, buttonShowMenuLocation, 0f, Color.argb(255, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), Color.argb(64, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), 2, r);
		buttonTableRectanlge = new GameControllerButtonRectangle(GLESHandler, new vector2d(game.gameViewBounds.left, game.gameViewBounds.top), 0f, Color.WHITE, Color.TRANSPARENT, 0, 100f, new vector2d(game.gameViewBounds.width(), game.gameViewBounds.height()));
		//buttonTableRectanlge = new GameControllerButtonRectangle(GLESHandler, new vector2d(0,0), 0f, Color.WHITE, Color.TRANSPARENT, 0, 100f, new vector2d(width, height));



		vector2d rulerFireStrengthLocation =  new vector2d(784,158);
		float rulerFireStrengthWidth = 13;
		float rulerFireStrengthLength = 162;
		rulerFireStrength = new GameControllerRuler(GLESHandler, rulerFireStrengthLocation, (float)Math.PI / 2.0f, Color.YELLOW, Color.DKGRAY, 0, rulerFireStrengthLength, rulerFireStrengthWidth);

	}







	Integer backgroundColor = Color.rgb(8, 130, 55);

	private void drawGLMain(GL10 gl) {

		Boolean drawTableWallsAndPots = false;


		gl.glClear(GL10.GL_COLOR_BUFFER_BIT | GL10.GL_DEPTH_BUFFER_BIT);
		gl.glClearColor((float)Color.red(backgroundColor) / 255.0f, 
				(float)Color.green(backgroundColor) / 255.0f, 
				(float)Color.blue(backgroundColor) / 255.0f,
				0.7f);

		gl.glMatrixMode(GL10.GL_MODELVIEW);
		gl.glLoadIdentity();

		//temporary
		vector2d tableLoc = new vector2d(game.gameViewBounds.left, game.gameViewBounds.top);
		tableLoc = new vector2d(0,0);

		switch (game.gameState)
		{
		case Stop:
		case Menu:
			DrawGameMenu(gl);

			break;
		case Initialize:

			break;
		case Start:
		case WaitForPlayerInput:
		case RunTurn:
		case End:
		{
			DrawGameBackgroundImage(gl);

			DrawGameBalls(gl, game.bd, tableLoc);

			if (mOptions.ShowBallPoints) DrawGameBallsPoints(gl, game.bd, tableLoc);

			if (drawTableWallsAndPots)
			{
				DrawGamePots(gl, game.pots, tableLoc);
				DrawGameWalls(gl, game.walls, tableLoc);
				DrawGameTableDivision(gl);
			}


			DrawGameScoreBoard(gl, tableLoc);

			DrawGameUIControllers(gl);


			if (game.gameState == GameState.WaitForPlayerInput)
			{
				DrawGameUserInteractionResult(gl, game, tableLoc);
			}
			
			
			if (game.gameState == GameState.End)
			{
				DrawGameWinnerText(gl);
			}
		}

			
			
			
			
			break;

		default:
			break;
		}



	}


	private void DrawGameUIControllers(GL10 gl) {
		//draw game controllers
		buttonRotateStrongLeft.draw(gl, GLESHandler.texIDButtonArrowPlane);
		buttonRotateStrongRight.draw(gl, GLESHandler.texIDButtonArrowPlane);
		buttonRotateMediumLeft.draw(gl, GLESHandler.texIDButtonArrowPlane);
		buttonRotateMediumRight.draw(gl, GLESHandler.texIDButtonArrowPlane);
		buttonShowMainMenu.draw(gl, GLESHandler.texIDBallPlane);
		rulerFireStrength.draw(gl);
		buttonTableRectanlge.draw(gl, GLESHandler.texIDBallPlane);
	}

	private void DrawGameBackgroundImage(GL10 gl) {
		GLESHandler.drawGLESQuad(gl, (int)this.SurfaceSize.X / 2f, (int)this.SurfaceSize.Y / 2f, 0f, Color.WHITE, (int)this.SurfaceSize.X, (int)this.SurfaceSize.Y, GLESHandler.texIDGameLayout);
	}


	private void DrawGameMenu(GL10 gl) 
	{
		DrawShaniText(gl);
	}

	private void DrawGameScoreBoard(GL10 gl, vector2d tableLoc) {
		//draw score board old
		Player[] players = game.turnQueue.getPlayersAsArray();

		if (players.length == 2)
		{
			String player1ScoreText = "--<(" + players[0].getPlayerScoreText() + ")>-- ";
			int x1 = (int)this.SurfaceSize.X / 3 - GLESHandler.font.GetTextLength(player1ScoreText) + (int)tableLoc.X;
			int y1 = (int)this.SurfaceSize.Y - GLESHandler.font.GetTextHeight();
			GLESHandler.drawGLESText(gl, player1ScoreText, 1.0f, x1, y1, players[0].Color);

			String player2ScoreText = players[1].getPlayerScoreText();
			int x2 = (int)this.SurfaceSize.X / 3 * 2 - GLESHandler.font.GetTextLength(player2ScoreText) + (int)tableLoc.X;
			int y2 = (int)this.SurfaceSize.Y - GLESHandler.font.GetTextHeight();
			GLESHandler.drawGLESText(gl, player2ScoreText, 1.0f, x2, y2, players[1].Color);

		}

	}

	private void DrawGameWinnerText(GL10 gl) {
		//draw winner text
		Player winner = game.turnQueue.GetWinner();
		String text = winner.Name + " wins the game!";
		float scale = 2f;
		GLESHandler.drawGLESText(gl, text, scale, (int)(((int)this.SurfaceSize.X - (int)(GLESHandler.font.GetTextLength(text) * scale)) / 2), (int)(((int)this.SurfaceSize.Y - (int)(GLESHandler.font.GetTextHeight() * scale)) / 2) , Color.YELLOW);
	}

	private void DrawShaniText(GL10 gl) {

		//draw image
		GLESHandler.drawGLESQuad(gl, (int)this.SurfaceSize.X / 2f, (int)this.SurfaceSize.Y / 2f, 0f, Color.WHITE, (int)this.SurfaceSize.X, (int)this.SurfaceSize.Y, GLESHandler.texIDILoveYouShani);

		//draw shani's text
		String text = "<I Love You Shani>";
		GLESHandler.drawGLESText(gl, text, 1.0f, (int)this.SurfaceSize.X - GLESHandler.font.GetTextLength(text),  3 , Color.RED);
	}

	private void DrawGameUserInteractionResult(GL10 gl, ShnoodIGame game, vector2d tableLoc) {
		//draw user interaction result

		float width = 2f;

		vector2d pickRelease = vector2d.Sub(game.release, game.pick);
		if (pickRelease.Length() > Constants.EPSILON)
		{
			int cuePredColor = Color.argb(127, 255, 255, 255);

			//draw user PickRelease vector
			//DrawGLESLine(gl, vector2dStatic.Add(bd.get(0).Location,tableLoc), vector2dStatic.Add(pickRelease, bd.get(0).Location).Add(tableLoc), Color.WHITE);
			GLESHandler.drawGLESArrowUsingLine(gl, vector2d.Add(game.bd.get(0).Location,tableLoc), vector2d.Add(pickRelease, game.bd.get(0).Location).Add(tableLoc), width, cuePredColor, 0.2f, true, Math.PI / 8.0);

			//draw predicting hit
			vector2d cueSpeedTemp = new vector2d(game.bd.get(0).Speed);
			game.bd.get(0).Speed = pickRelease;


			CollisionTimeAndIndex colWithBall = ShnoodIPhysics.GetClosestBallIndexAndTTC(game.bd.get(0), game.bd);
			CollisionTimeAndIndex colBnW = ShnoodIPhysics.GetClosestWallIndexAndTTC(game.bd.get(0), game.walls);
			CollisionTimeAndIndex colBnWT = ShnoodIPhysics.GetClosestWallTipIndexAndTTC(game.bd.get(0), game.walls);

			double tt = Math.min(Math.min(colWithBall.TTC, colBnW.TTC), colBnWT.TTC);


			vector2d cuePredictedPosition = vector2d.Add(game.bd.get(0).Location, vector2d.Scale(pickRelease, tt));

			if (tt == colWithBall.TTC && tt != Integer.MAX_VALUE)
			{

				//creating virtual cue ball for the prediction
				Ball bb1 = new Ball(game.bd.get(0)); bb1.Location = cuePredictedPosition;
				Ball bb2 = game.bd.get(colWithBall.CollideWith);

				//
				//hit with ball Collision reaction
				CollisionBallToBallReaction ColBtBR = ShnoodIPhysics.CollisionWithBallReaction(bb1, bb2);
				//

				//draw the predicted cue position at hit time
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, vector2d.Add(cuePredictedPosition, tableLoc), (float)bb1.Radious, cuePredColor, GLESHandler.texIDBallPlane);
				//- optional- draw a hollow circle on target ball
				//DrawGLESCircle(gl, bb2.Location.getPointF().x + (float)tableLoc.X, bb2.Location.getPointF().y + (float)tableLoc.Y, (float)bb2.Radious, cuePredColor, texIDHollowEvenThickerBallPlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, vector2d.Add(bb1.Location, tableLoc), vector2d.Add(bb1.Location, tableLoc).Add(ColBtBR.Ball1SpeedAfter.Normal().Scale(game.bd.get(0).Radious * 6)), width, cuePredColor, 0.2f, true, Math.PI / 8.0);
				//draw the target ball speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, vector2d.Add(bb2.Location, tableLoc), vector2d.Add(bb2.Location, tableLoc).Add(ColBtBR.Ball2SpeedAfter.Normal().Scale(game.bd.get(0).Radious * 6)), width, game.turnQueue.Current().Color, 0.2f, true, Math.PI / 8.0);

			}
			else if (tt == colBnW.TTC && tt != Integer.MAX_VALUE)
			{
				//
				//hit with wall Collision reaction
				Ball bb1 = new Ball(game.bd.get(0)); bb1.Location = cuePredictedPosition;
				Wall w = game.walls.get(  colBnW.CollideWith);

				//hit with wall coliision reaction
				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithWallReaction(bb1, vector2d.Sub(w.P2, w.P1).Normal());

				//draw the predicted cue position at hit time
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, vector2d.Add(cuePredictedPosition, tableLoc), (float)game.bd.get(0).Radious, cuePredColor, GLESHandler.texIDBallPlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, vector2d.Add(bb1.Location, tableLoc), vector2d.Add(bb1.Location, tableLoc).Add(cueSpeedAfter.Normal().Scale(game.bd.get(0).Radious * 6)), width, cuePredColor, 0.2f, true, Math.PI / 8.0);

			}
			else if (tt == colBnWT.TTC && tt != Integer.MAX_VALUE)
			{
				//hit with wall Collision reaction
				Ball bb1 = new Ball(game.bd.get(0)); bb1.Location = cuePredictedPosition;
				Wall w = game.walls.get(colBnWT.CollideWith);
				vector2d P1Ct = vector2d.Sub(cuePredictedPosition, w.P1);

				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(bb1, P1Ct);

				//draw the predicted cue position at hit time
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, vector2d.Add(cuePredictedPosition, tableLoc), (float)bb1.Radious, cuePredColor, GLESHandler.texIDBallPlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, vector2d.Add(bb1.Location, tableLoc), vector2d.Add(bb1.Location, tableLoc).Add(cueSpeedAfter.Normal().Scale(bb1.Radious * 6)), width, cuePredColor, 0.2f,  true, Math.PI / 8.0);
			}


			//restore the original speed of the cue ball.
			game.bd.get(0).Speed = new vector2d(cueSpeedTemp);
		}
	}

	private void DrawGameWalls(GL10 gl, Vector<Wall> walls, vector2d tableLoc) {
		//draw walls
		for (Integer i = 0; i < walls.size(); i++)
		{
			Wall w = walls.get(i);
			//GLESHandler.drawGLESLine_UsingQuadTex(gl, vector2d.Add(w.P1, tableLoc), vector2d.Add(w.P2, tableLoc), 1f, w.color);
			GLESHandler.drawGLESArrowUsingLine(gl, vector2d.Add(w.P1, tableLoc), vector2d.Add(w.P2, tableLoc),3f, Color.BLUE, 10f, false, 0.5);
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

		GLESHandler.drawGLESLine_UsingQuadTex(gl, new vector2d(0, (1 - thtshr) * (int)this.SurfaceSize.Y), new vector2d((int)this.SurfaceSize.X,  (1 - thtshr) * (int)this.SurfaceSize.Y), 1f, Color.BLACK);
		GLESHandler.drawGLESLine_UsingQuadTex(gl, new vector2d((1-twtswr ) * (int)this.SurfaceSize.X, 0), new vector2d((1-twtswr ) * (int)this.SurfaceSize.X, (int)this.SurfaceSize.Y), 1f, Color.BLACK);
	}





}
