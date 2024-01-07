package shnoodI.PresentationLogic;

import java.util.List;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Ball;
import shnoodI.Common.CollisionBallToBallReaction;
import shnoodI.Common.CollisionTimeAndIndex;
import shnoodI.Common.Constants;
import shnoodI.Common.GameState;
import shnoodI.Common.IPlaySound;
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

public class ShnoodiAnimator implements IPlaySound{



	public ShnoodIGame game;

	public ShnoodIHandlerSoundPool SoundHandler;

	public ShnoodIHandlerGLES GLESHandler;

	public ShnoodiRenderer gameRenderer;

	private ShnoodiOptions mOptions;


	public void gameSurfaceCreated(GL10 gl, Context context,  AudioManager audioManager, ShnoodiOptions options, int width, int height) {

		mOptions = options;
		
		gameRenderer = new ShnoodiRenderer(width, height);
		
		GLESHandler = new ShnoodIHandlerGLES(gl, context);

		SoundHandler = new ShnoodIHandlerSoundPool(context, audioManager, new int[] { R.raw.pool_ball_hit_light , R.raw.pool_ball_hit_hard , R.raw.sound_poolshot_hifi});


		//init game object
		if (this.game == null)
		{
			this.game = ShnoodIFactory.initGameObject(options.rackSize, options.ballSize, options.P1Name, options.P2Name);
			this.game.soundRequestListener = this;
		}

		//init game ui
		initGameControllers(width, height);
	}

	public void gameSurfaceChanged(GL10 gl, int width, int height) {

		this.GLESHandler.setViewOrthagonal(gl, width, height);

		this.gameRenderer.SurfaceSize = new vector2d(width, height);
	}


	long LastRenderTimeStamp = 0;
	private double fps = 60;

	public void gameMainLoop_syncToOneFrame(GL10 gl) {
		////main loop
		double elapsed = System.nanoTime() - LastRenderTimeStamp;
		double frameTime = 1.0 / (fps * shnoodI.Common.Constants.NANO_EPSILON) ;

		if (elapsed > frameTime)
		{
			game.DoGameLoop(mOptions);

			gameRenderer.drawGLMain(gl, GLESHandler, this.game, mOptions, gameControllers);
			LastRenderTimeStamp = System.nanoTime();

			gameControllersInputRespond(game);
		}
		
	}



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


	Vector<GameController> gameControllers;
	
	vector2d lastTouchRealPoint;
	
	public void initGameControllers(int width, int height) {


		float r = 15;
		vector2d buttonRotateSlowLeftLocation = new vector2d(148,18);
		vector2d buttonRotateMediumLeftLocation =   new vector2d(232,18);
		vector2d buttonRotateStrongLeftLocation = new vector2d(315,18);

		vector2d buttonRotateStrongRightLocation =   new vector2d(484,18);
		vector2d buttonRotateMediumRightLocation =  new vector2d(567,18);
		vector2d buttonRotateSlowRightLocation = new vector2d(652,18);

		vector2d buttonShowMenuLocation =  new vector2d(19,445);

		buttonRotateSlowLeft 	= new GameControllerButton(GLESHandler.texIDButtonArrowPlane, buttonRotateSlowLeftLocation, (float)Math.PI, Color.YELLOW, Color.DKGRAY, 0, r);
		buttonRotateMediumLeft  = new GameControllerButton(GLESHandler.texIDButtonArrowPlane, buttonRotateMediumLeftLocation, (float)Math.PI, Color.YELLOW, Color.DKGRAY, 0, 1.1f * r);
		buttonRotateStrongLeft  = new GameControllerButton(GLESHandler.texIDButtonArrowPlane, buttonRotateStrongLeftLocation, (float)Math.PI, Color.YELLOW, Color.DKGRAY, 0, 1.2f * r);

		buttonRotateStrongRight = new GameControllerButton(GLESHandler.texIDButtonArrowPlane, buttonRotateStrongRightLocation, 0f, Color.YELLOW, Color.DKGRAY, 0, 1.2f *r);
		buttonRotateMediumRight = new GameControllerButton(GLESHandler.texIDButtonArrowPlane, buttonRotateMediumRightLocation, 0f, Color.YELLOW, Color.DKGRAY, 0, 1.1f * r);
		buttonRotateSlowRight   = new GameControllerButton(GLESHandler.texIDButtonArrowPlane, buttonRotateSlowRightLocation, 0f, Color.YELLOW, Color.DKGRAY, 0, r);

		buttonShowMainMenu = new GameControllerButton(GLESHandler.texIDBallPlane, buttonShowMenuLocation, 0f, Color.argb(255, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), Color.argb(64, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), 2, r);
		buttonTableRectanlge = new GameControllerButtonRectangle(GLESHandler.texIDBallPlane, new vector2d(game.gameViewBounds.left, game.gameViewBounds.top), 0f, Color.WHITE, Color.TRANSPARENT, 0, 100f, new vector2d(game.gameViewBounds.width(), game.gameViewBounds.height()));



		vector2d rulerFireStrengthLocation =  new vector2d(784,69);
		float rulerFireStrengthWidth = 14;
		float rulerFireStrengthLength = 344;
		rulerFireStrength = new GameControllerRuler(GLESHandler.texIDBallPlane, rulerFireStrengthLocation, (float)Math.PI / 2.0f, Color.YELLOW, Color.DKGRAY, 0, rulerFireStrengthLength, rulerFireStrengthWidth);
		
		
		
		gameControllers = new Vector<GameController>();
		gameControllers.add(buttonRotateSlowLeft);
		gameControllers.add(buttonRotateMediumLeft);
		gameControllers.add(buttonRotateStrongLeft);
		gameControllers.add(buttonRotateStrongRight);
		gameControllers.add(buttonRotateMediumRight);
		gameControllers.add(buttonRotateSlowRight);
		gameControllers.add(buttonShowMainMenu);
		gameControllers.add(buttonTableRectanlge);
		gameControllers.add(rulerFireStrength);

	}
	
	
	
	public void gameTouchInput(MotionEvent e) {
		
		lastTouchRealPoint = new vector2d(e.getX(), this.gameRenderer.SurfaceSize.Y - e.getY());
		touchInput(e);
	}

	
	private void touchInput(MotionEvent e) {
		
		//releaseAllUIControls();
		
		
		buttonShowMainMenu.touchInput(e, lastTouchRealPoint);


		if (game.gameState == GameState.WaitForPlayerInput)
		{

			if (vector2d.Length(vector2d.Sub(game.pick, game.release)) == 0)
			{
				game.release.X = 80.0f;
				game.release.Y = 0.0f;
			}
			
			buttonRotateSlowLeft.touchInput(e, lastTouchRealPoint);
			buttonRotateMediumLeft.touchInput(e, lastTouchRealPoint);
			buttonRotateStrongLeft.touchInput(e, lastTouchRealPoint);
			buttonRotateStrongRight.touchInput(e, lastTouchRealPoint);
			buttonRotateMediumRight.touchInput(e, lastTouchRealPoint);
			buttonRotateSlowRight.touchInput(e, lastTouchRealPoint);
			
			rulerFireStrength.touchInput(e, lastTouchRealPoint);
			buttonTableRectanlge.touchInput(e, lastTouchRealPoint);
		}
	}

	
	
	public void gameControllersInputRespond(ShnoodIGame game) {
		
		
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
			game.release = vector2d.Sub(lastTouchRealPoint, game.bd.get(0).Location).Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength);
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








	public void playSound(int soundID) {
		SoundHandler.playSound(soundID, 1.0f, (float)mOptions.SoundsVolume / 100f);
	}





}
