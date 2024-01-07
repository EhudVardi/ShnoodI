package shnoodI.PresentationLogic;

import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Ball;
import shnoodI.Common.Collision;
import shnoodI.Common.CollisionBallToBallReaction;
import shnoodI.Common.CollisionTimeAndIndex;
import shnoodI.Common.Constants;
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
import android.media.AudioManager;
import android.view.MotionEvent;

public class ShnoodiAnimator {



	public ShnoodIGame game;

	public ShnoodIHandlerSoundPool SoundHandler;

	public ShnoodIHandlerGLES GLESHandler;


	//private Context mContext;
	private ShnoodiOptions mOptions;

	private vector2d SurfaceSize;

	public void gameSurfaceCreated(GL10 gl, Context context,  AudioManager audioManager, ShnoodiOptions options, int width, int height) {

		//mContext = context;
		mOptions = options;
		SurfaceSize = new vector2d(width, height);


		GLESHandler = new ShnoodIHandlerGLES(gl, context);

		SoundHandler = new ShnoodIHandlerSoundPool(context, audioManager, new int[] { R.raw.pool_ball_hit_light , R.raw.pool_ball_hit_hard , R.raw.sound_poolshot_hifi});

		
		//init game object
		if (this.game == null)
		{
			this.game = ShnoodIFactory.initGameObject(options.rackSize, options.ballSize, options.P1Name, options.P2Name);
		}

		//init game ui
		initGameControllers(width, height);
	}

	public void gameSurfaceChanged(GL10 gl, int width, int height) {
		
		this.GLESHandler.setViewOrthagonal(gl, width, height);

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
			game.DoGameLoop(mOptions, SoundHandler);
			
			drawGLMain(gl);
			LastRenderTimeStamp = System.nanoTime();

			gameControllersInputRespond();
		}
	}
	
//	public void gameMainLoop_stepByStep(GL10 gl) {
//		////main loop
//
//		//run a step in the game
//		game.DoGameLoop();
//		Collision currCol = game.currentCollision;
//
//		//playPoolHitSound
//		if (mOptions.SoundsVolume > 0)
//		{
//			if (currCol.closestHitBallIndex != -1)
//			{
//				if (currCol.hitWithBallWallWalltip == 0)
//				{
//					SoundHandler.playSound(0, 1.0f, (float)mOptions.SoundsVolume / 100f);
//				}
//				else
//				{
//					SoundHandler.playSound(1, 1.0f, (float)mOptions.SoundsVolume / 100f);
//				}
//			}
//		}
//
//		double elapsed = System.nanoTime() - LastRenderTimeStamp;
//		double frameTime = 1.0 / (fps * shnoodI.Common.Constants.NANO_EPSILON) ;
//
//		drawGLMain(gl);
//		LastRenderTimeStamp = System.nanoTime();
//
//		if (elapsed < frameTime || ((currCol.TTC > 0f && currCol.TTC <1.0) && elapsed < frameTime * currCol.TTC))
//		{
//			try {
//				Thread.sleep((int)((frameTime - elapsed) * shnoodI.Common.Constants.NANO_EPSILON * currCol.TTC));
//			} catch (InterruptedException e) {
//				// TODO Auto-generated catch block
//				e.printStackTrace();
//			}
//		}
//
//		gameControllersInputRespond();
//	}


	
	
	//game input listener

	public GameControllerButton buttonRotateSlowLeft;
	public GameControllerButton buttonRotateMediumLeft;
	public GameControllerButton buttonRotateStrongLeft;
	public GameControllerButton buttonRotateStrongRight;
	public GameControllerButton buttonRotateMediumRight;
	public GameControllerButton buttonRotateSlowRight;
	
	public GameControllerButton buttonShowMainMenu;
	public GameControllerRuler rulerFireStrength;
	public GameControllerButtonRectangle buttonTableRectanlge;
	
	
	public void initGameControllers(int width, int height) {


		float r = 15;
		vector2d buttonRotateSlowLeftLocation = new vector2d(148,18);
		vector2d buttonRotateMediumLeftLocation =   new vector2d(232,18);
		vector2d buttonRotateStrongLeftLocation = new vector2d(315,18);
		
		vector2d buttonRotateStrongRightLocation =   new vector2d(484,18);
		vector2d buttonRotateMediumRightLocation =  new vector2d(567,18);
		vector2d buttonRotateSlowRightLocation = new vector2d(652,18);
		
		vector2d buttonShowMenuLocation =  new vector2d(19,445);

		buttonRotateSlowLeft 	= new GameControllerButton(GLESHandler, buttonRotateSlowLeftLocation, (float)Math.PI, Color.YELLOW, Color.DKGRAY, 0, r);
		buttonRotateMediumLeft  = new GameControllerButton(GLESHandler, buttonRotateMediumLeftLocation, (float)Math.PI, Color.YELLOW, Color.DKGRAY, 0, 1.1f * r);
		buttonRotateStrongLeft  = new GameControllerButton(GLESHandler, buttonRotateStrongLeftLocation, (float)Math.PI, Color.YELLOW, Color.DKGRAY, 0, 1.2f * r);
		
		buttonRotateStrongRight = new GameControllerButton(GLESHandler, buttonRotateStrongRightLocation, 0f, Color.YELLOW, Color.DKGRAY, 0, 1.2f *r);
		buttonRotateMediumRight = new GameControllerButton(GLESHandler, buttonRotateMediumRightLocation, 0f, Color.YELLOW, Color.DKGRAY, 0, 1.1f * r);
		buttonRotateSlowRight   = new GameControllerButton(GLESHandler, buttonRotateSlowRightLocation, 0f, Color.YELLOW, Color.DKGRAY, 0, r);
		
		buttonShowMainMenu = new GameControllerButton(GLESHandler, buttonShowMenuLocation, 0f, Color.argb(255, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), Color.argb(64, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), 2, r);
		buttonTableRectanlge = new GameControllerButtonRectangle(GLESHandler, new vector2d(game.gameViewBounds.left, game.gameViewBounds.top), 0f, Color.WHITE, Color.TRANSPARENT, 0, 100f, new vector2d(game.gameViewBounds.width(), game.gameViewBounds.height()));



		vector2d rulerFireStrengthLocation =  new vector2d(784,69);
		float rulerFireStrengthWidth = 14;
		float rulerFireStrengthLength = 344;
		rulerFireStrength = new GameControllerRuler(GLESHandler, rulerFireStrengthLocation, (float)Math.PI / 2.0f, Color.YELLOW, Color.DKGRAY, 0, rulerFireStrengthLength, rulerFireStrengthWidth);

	}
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
				game.release.X = 80.0f;
				game.release.Y = 0.0f;
			}

			vector2d ditTobuttonRotateSlowLeft = buttonRotateSlowLeft.isPointIncontrollerRange(Ct);
			vector2d ditTobuttonRotateMediumLeft = buttonRotateMediumLeft.isPointIncontrollerRange(Ct);
			vector2d ditTobuttonRotateStrongLeft = buttonRotateStrongLeft.isPointIncontrollerRange(Ct);
			vector2d ditTobuttonRotateStrongRight = buttonRotateStrongRight.isPointIncontrollerRange(Ct);
			vector2d ditTobuttonRotateMediumRight = buttonRotateMediumRight.isPointIncontrollerRange(Ct);
			vector2d ditTobuttonRotateSlowRight = buttonRotateSlowRight.isPointIncontrollerRange(Ct);
			
			vector2d inRulerRange = rulerFireStrength.isPointIncontrollerRange(Ct);
			vector2d inGameTableRange = buttonTableRectanlge.isPointIncontrollerRange(Ct, new vector2d(game.bd.get(0).Location));



			if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE)
			{
				if (ditTobuttonRotateSlowLeft != null)
				{
					buttonRotateSlowLeft.PressButton();
				}
				else if (ditTobuttonRotateMediumLeft != null)
				{
					buttonRotateMediumLeft.PressButton();
				}
				else if (ditTobuttonRotateStrongLeft != null)
				{
					buttonRotateStrongLeft.PressButton();
				}
				else if (ditTobuttonRotateStrongRight != null)
				{
					buttonRotateStrongRight.PressButton();
				}
				else if (ditTobuttonRotateMediumRight != null)
				{
					buttonRotateMediumRight.PressButton();
				}
				else if (ditTobuttonRotateSlowRight != null)
				{
					buttonRotateSlowRight.PressButton();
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
		if (buttonRotateSlowLeft.IsPressed) game.rotatePickReleaseLeft(Constants.rotateAngleSlow);
		if (buttonRotateMediumLeft.IsPressed) game.rotatePickReleaseLeft(Constants.rotateAngleMedium);
		if (buttonRotateStrongLeft.IsPressed) game.rotatePickReleaseLeft(Constants.rotateAngleFast);
		if (buttonRotateStrongRight.IsPressed)  game.rotatePickReleaseRight(Constants.rotateAngleFast);
		if (buttonRotateMediumRight.IsPressed) game.rotatePickReleaseRight(Constants.rotateAngleMedium);
		if (buttonRotateSlowRight.IsPressed) game.rotatePickReleaseRight(Constants.rotateAngleSlow);
		
		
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
		buttonRotateSlowLeft.ReleaseButton();
		buttonRotateMediumLeft.ReleaseButton();
		buttonRotateStrongLeft.ReleaseButton();
		buttonRotateStrongRight.ReleaseButton();
		buttonRotateMediumRight.ReleaseButton();
		buttonRotateSlowRight.ReleaseButton();
		
		buttonShowMainMenu.ReleaseButton();
		buttonTableRectanlge.ReleaseButton();
	}





	////
	
	
	
	
	
	
	//game renderer
	
	int backgroundColor = Color.rgb(8, 130, 55);

	private void drawGLMain(GL10 gl) {

		GLESHandler.frameInit(gl, backgroundColor);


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
			
			//DrawGamePots(gl, game.pots);
			DrawGameWalls(gl, game.walls);

			
			DrawGameBalls(gl, game.bd);
			if (mOptions.ShowBallPoints) DrawGameBallsPoints(gl, game.bd);

			
			DrawGameScoreBoard(gl);
			DrawGameUIControllers(gl);

			

			if (game.gameState == GameState.WaitForPlayerInput)  DrawGameUserInteractionResult(gl, game);

			if (game.gameState == GameState.End) DrawGameWinnerText(gl); 
		}


		break;

		default:
			break;
		}



	}

	

	private void DrawGameUIControllers(GL10 gl) {
		//draw game controllers
		
		buttonRotateSlowLeft.draw(gl, GLESHandler.texIDButtonArrowPlane);
		buttonRotateMediumLeft.draw(gl, GLESHandler.texIDButtonArrowPlane);
		buttonRotateStrongLeft.draw(gl, GLESHandler.texIDButtonArrowPlane);
		buttonRotateStrongRight.draw(gl, GLESHandler.texIDButtonArrowPlane);
		buttonRotateMediumRight.draw(gl, GLESHandler.texIDButtonArrowPlane);
		buttonRotateSlowRight.draw(gl, GLESHandler.texIDButtonArrowPlane);
		
		buttonShowMainMenu.draw(gl, GLESHandler.texIDBallPlane);
		rulerFireStrength.draw(gl);
		//buttonTableRectanlge.draw(gl, GLESHandler.texIDBallPlane);
	}

	private void DrawGameBackgroundImage(GL10 gl) {
		GLESHandler.drawGLESQuad(gl, (int)this.SurfaceSize.X / 2f, (int)this.SurfaceSize.Y / 2f, 0f, Color.WHITE, (int)this.SurfaceSize.X, (int)this.SurfaceSize.Y, GLESHandler.texIDGameLayout);
	}


	private void DrawGameMenu(GL10 gl) 
	{
		DrawShaniText(gl);
	}

	private void DrawGameScoreBoard(GL10 gl) {
		//draw score board old
		Player[] players = game.turnQueue.getPlayersAsArray();

		if (players.length == 2)
		{
			String player1ScoreText = "--<(" + players[0].getPlayerScoreText() + ")>-- ";
			int x1 = (int)this.SurfaceSize.X / 3 - GLESHandler.font.GetTextLength(player1ScoreText);
			int y1 = (int)this.SurfaceSize.Y - GLESHandler.font.GetTextHeight();
			GLESHandler.drawGLESText(gl, player1ScoreText, 1.0f, x1, y1, players[0].Color);

			String player2ScoreText = players[1].getPlayerScoreText();
			int x2 = (int)this.SurfaceSize.X / 3 * 2 - GLESHandler.font.GetTextLength(player2ScoreText);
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

	private void DrawGameUserInteractionResult(GL10 gl, ShnoodIGame game) {
		//draw user interaction result

		float width = 2f;

		vector2d pickRelease = vector2d.Sub(game.release, game.pick);
		if (pickRelease.Length() > Constants.EPSILON)
		{
			int cuePredColor = Color.argb(127, 255, 255, 255);

			//draw user PickRelease vector
			//DrawGLESLine(gl, vector2dStatic.Add(bd.get(0).Location,tableLoc), vector2dStatic.Add(pickRelease, bd.get(0).Location).Add(tableLoc), Color.WHITE);
			GLESHandler.drawGLESArrowUsingLine(gl, game.bd.get(0).Location, new vector2d(pickRelease).Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength).Add(game.bd.get(0).Location), width, cuePredColor, 0.2f, true, Math.PI / 8.0);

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
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, cuePredictedPosition, (float)bb1.Radious, cuePredColor, GLESHandler.texIDBallPlane);
				//- optional- draw a hollow circle on target ball
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, bb2.Location, (float)bb2.Radious, cuePredColor, GLESHandler.texIDBallPlane);
				
				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, bb1.Location, new vector2d(bb1.Location).Add(ColBtBR.Ball1SpeedAfter.Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength)), width, cuePredColor, 0.2f, true, Math.PI / 8.0);
				//draw the target ball speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, bb2.Location, new vector2d(bb1.Location).Add(ColBtBR.Ball2SpeedAfter.Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength)), width, game.turnQueue.Current().Color, 0.2f, true, Math.PI / 8.0);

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
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, cuePredictedPosition, (float)game.bd.get(0).Radious, cuePredColor, GLESHandler.texIDBallPlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, bb1.Location, new vector2d(bb1.Location).Add(cueSpeedAfter.Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength)), width, cuePredColor, 0.2f, true, Math.PI / 8.0);

			}
			else if (tt == colBnWT.TTC && tt != Integer.MAX_VALUE)
			{
				//hit with wall Collision reaction
				Ball bb1 = new Ball(game.bd.get(0)); bb1.Location = cuePredictedPosition;
				Wall w = game.walls.get(colBnWT.CollideWith);
				vector2d P1Ct = vector2d.Sub(cuePredictedPosition, w.P1);

				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(bb1, P1Ct);

				//draw the predicted cue position at hit time
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, cuePredictedPosition, (float)bb1.Radious, cuePredColor, GLESHandler.texIDBallPlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, bb1.Location, new vector2d(bb1.Location).Add(cueSpeedAfter.Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength)), width, cuePredColor, 0.2f,  true, Math.PI / 8.0);
			}


			//restore the original speed of the cue ball.
			game.bd.get(0).Speed = new vector2d(cueSpeedTemp);
		}
	}

	private void DrawGameWalls(GL10 gl, Vector<Wall> walls) {
		//draw walls
		for (Integer i = 0; i < walls.size(); i++)
		{
			Wall w = walls.get(i);
			//GLESHandler.drawGLESLine_UsingQuadTex(gl, w.P1, w.P2, 1f, w.color);
			//GLESHandler.drawGLESArrowUsingLine(gl, w.P1, w.P2,3f, Color.BLUE, 10f, false, 0.5);
		}
	}

	private void DrawGamePots(GL10 gl, Vector<Pot> pots) {
		//draw pots
		for (Integer i = 0; i < pots.size(); i++)
		{
			Pot p = pots.get(i);
			GLESHandler.drawGLESCircle_UsingQuadTex(gl, p.Location,(float)p.Radious, p.Color, GLESHandler.texIDBallPlane);
		}
	}

	private void DrawGameBalls(GL10 gl, Vector<Ball> bd) {
		//draw balls
		for (Integer i = 0; i < bd.size(); i++)
		{
			Ball b = bd.get(i);
			GLESHandler.drawGLESCircle_UsingQuadTex(gl, b.Location, (float)b.Radious, b.Color, GLESHandler.texIDBallPlane);
		}
	}

	private void DrawGameBallsPoints(GL10 gl, Vector<Ball> bd) {
		//draw balls
		for (Integer i = 0; i < bd.size(); i++)
		{
			Ball b = bd.get(i);

			String ballHealth = String.valueOf(b.Health);
			float scale = (float)(1.5 * b.Radious) / (float)GLESHandler.font.GetTextHeight();
			int x = (int)(b.Location.X - (float)GLESHandler.font.GetTextLength(ballHealth)  * scale / 2.f);
			int y = (int)(b.Location.Y - (float)GLESHandler.font.GetTextHeight() * scale / 2.f);

			GLESHandler.drawGLESText(gl, ballHealth, scale, x, y, Color.WHITE);
		}
	}



	///


}
