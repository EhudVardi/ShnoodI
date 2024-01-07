package shnoodI.PresentationLogic;

import java.util.Vector;

import shnoodI.Common.Constants;
import shnoodI.Common.GameState;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIGame;
import android.graphics.Color;
import android.view.MotionEvent;

public class ShnoodiGameControllerListener {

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
	Vector<GameController> menuControllers;
	Vector<GameController> allControllers;
	
	
	vector2d lastTouchRealPoint;
	
	
	
	public ShnoodiGameControllerListener(ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {

		initControllers(GLESHandler, game);
	}


	private void initControllers(ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		float r = 15;
		vector2d buttonRotateSlowLeftLocation = new vector2d(148,18);
		vector2d buttonRotateMediumLeftLocation =   new vector2d(232,18);
		vector2d buttonRotateStrongLeftLocation = new vector2d(315,18);

		vector2d buttonRotateStrongRightLocation =   new vector2d(484,18);
		vector2d buttonRotateMediumRightLocation =  new vector2d(567,18);
		vector2d buttonRotateSlowRightLocation = new vector2d(652,18);

		vector2d buttonShowMenuLocation =  new vector2d(20,460);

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
		gameControllers.add(buttonTableRectanlge);
		gameControllers.add(rulerFireStrength);
		
		menuControllers = new Vector<GameController>();
		menuControllers.add(buttonShowMainMenu);

		
		allControllers = new Vector<GameController>();
		allControllers.addAll(gameControllers);
		allControllers.addAll(menuControllers);
	}
	
	
	public void controllerTouchInput(MotionEvent e, vector2d lastTouchRealPoint, ShnoodIGame game) {
		
		this.lastTouchRealPoint = lastTouchRealPoint;
		
		releaseAllUIControls();
		
		for (GameController controller : menuControllers) {
			controller.touchInput(e, lastTouchRealPoint);
		}
		

		if (game.gameState == GameState.WaitForPlayerInput)
		{
			if (vector2d.Length(vector2d.Sub(game.pick, game.release)) == 0)
			{
				game.release.X = 80.0f;
				game.release.Y = 0.0f;
			}
			
			for (GameController controller : gameControllers) {
				controller.touchInput(e, lastTouchRealPoint);
			}
		}
	}

	
	
	public void controllersInputRespond(ShnoodIGame game) {
		
		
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
			game.release = vector2d.Sub(lastTouchRealPoint, game.balls.get(0).Location).Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength);
		}

	}

	
	private void releaseAllUIControls() {
		buttonRotateSlowLeft.ReleaseButton();
		buttonRotateMediumLeft.ReleaseButton();
		buttonRotateStrongLeft.ReleaseButton();
		buttonRotateStrongRight.ReleaseButton();
		buttonRotateMediumRight.ReleaseButton();
		buttonRotateSlowRight.ReleaseButton();
		//rulerFireStrength.ReleaseButton();
		buttonShowMainMenu.ReleaseButton();
		buttonTableRectanlge.ReleaseButton();
	}



}
