package com.shnoodi.game.presentationlogic;

import java.util.EventObject;
import java.util.Vector;

import com.shnoodi.game.common.ShnoodIOptions;
import com.shnoodi.game.common.constants.Values;
import com.shnoodi.game.common.enums.GameMode;
import com.shnoodi.game.common.enums.GameState;
import com.shnoodi.game.common.events.EventClassGameController;
import com.shnoodi.game.common.events.IEventListenerPressButton;
import com.shnoodi.game.common.events.IEventListenerPressingButton;
import com.shnoodi.game.common.events.IEventListenerReleaseButton;
import com.shnoodi.game.common.events.IEventListenerSetAsActiveElement;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.logic.ShnoodIFactory;
import com.shnoodi.game.logic.ShnoodIGame;
import com.shnoodi.game.presentationlogic.gles.ShnoodIHandlerGLES;
import com.shnoodi.game.presentationlogic.uielements.GameController;
import com.shnoodi.game.presentationlogic.uielements.GameControllerButton;
import com.shnoodi.game.presentationlogic.uielements.GameControllerButtonCircle;
import com.shnoodi.game.presentationlogic.uielements.GameControllerButtonRectangleTouchBoard;
import com.shnoodi.game.presentationlogic.uielements.GameControllerButtonSwitch;
import com.shnoodi.game.presentationlogic.uielements.GameControllerButtonText;
import com.shnoodi.game.presentationlogic.uielements.GameControllerRuler;
import com.shnoodi.game.presentationlogic.uielements.GameControllerTree;
import android.graphics.Color;
import android.view.MotionEvent;

public class ShnoodiGameControllerListener implements ITouchController {

	//game input listener
	private GameControllerButton buttonRotateSlowLeft;
	private GameControllerButton buttonRotateMediumLeft;
	private GameControllerButton buttonRotateStrongLeft;
	private GameControllerButton buttonRotateStrongRight;
	private GameControllerButton buttonRotateMediumRight;
	private GameControllerButton buttonRotateSlowRight;

	private GameControllerRuler rulerFireStrength;
	private GameControllerButtonRectangleTouchBoard buttonRectangleTouchBoard;

	private GameControllerButton buttonMainMenuButton;
	private GameControllerTree treeMenu;

	private GameControllerButtonText buttonMenuStartNewGame;
	private GameControllerButtonText buttonMenuResumeGame;
	private GameControllerButtonText buttonMenuSettings;
	private GameControllerButtonText buttonMenuHelp;
	private GameControllerButtonText buttonMenuCredits;

	GameControllerRuler buttonMenuSettingsGameSize;
	private GameControllerRuler buttonMenuSettingsSoundVolume;
	private GameControllerButtonSwitch buttonMenuSettingsGameMode;

	Vector<GameController> controllerLayer_game;
	Vector<GameController> controllerLayer_menu;
	Vector<GameController> controllerLayer_main;

	public ShnoodiGameControllerListener(ShnoodIHandlerGLES GLESHandler, Vector2d surfaceSize, ShnoodIGame game, ShnoodIOptions options) {
		initControllers(GLESHandler, surfaceSize, game, options);
	}

	public void initControllers(ShnoodIHandlerGLES GLESHandler, Vector2d surfaceSize, ShnoodIGame game, ShnoodIOptions options) {

		//geometrics of controllers
		Vector2d ratio = new Vector2d(surfaceSize.X / Values.referenceSurfaceSize.X, surfaceSize.Y / Values.referenceSurfaceSize.Y);
		
		float r = 15f * ((float)ratio.X + (float)ratio.Y) / 2f;
		
		Vector2d buttonRotateSlowLeftLocation = 			new Vector2d(148,18).MultiplyMatrix(ratio);
		Vector2d buttonRotateMediumLeftLocation =   		new Vector2d(232,18).MultiplyMatrix(ratio);
		Vector2d buttonRotateStrongLeftLocation = 			new Vector2d(315,18).MultiplyMatrix(ratio);
		Vector2d buttonRotateStrongRightLocation =   		new Vector2d(484,18).MultiplyMatrix(ratio);
		Vector2d buttonRotateMediumRightLocation =  		new Vector2d(567,18).MultiplyMatrix(ratio);
		Vector2d buttonRotateSlowRightLocation = 			new Vector2d(652,18).MultiplyMatrix(ratio);
		Vector2d rulerFireStrengthLocation =  				new Vector2d(784,69).MultiplyMatrix(ratio);
		Vector2d rulerFireStrengthSize =  					new Vector2d(14,344).MultiplyMatrix(ratio);
		
		//float rulerFireStrengthWidth = 14;
		//float rulerFireStrengthLength = 344;


		Vector2d buttonMainButtonLocation =  new Vector2d(20,460).MultiplyMatrix(ratio);

		Vector2d buttonMenuRow1Location = new Vector2d(400,335).MultiplyMatrix(ratio);
		Vector2d buttonMenuRow2Location = new Vector2d(400,295).MultiplyMatrix(ratio);
		Vector2d buttonMenuRow3Location = new Vector2d(400,250).MultiplyMatrix(ratio);
		Vector2d buttonMenuRow4Location = new Vector2d(400,205).MultiplyMatrix(ratio);
		Vector2d buttonMenuRow5Location = new Vector2d(400,160).MultiplyMatrix(ratio);
		Vector2d buttonMenuRow6Location = new Vector2d(400,115).MultiplyMatrix(ratio);
		//



		//////initialize in-game controllers

		//no handlers cause their input is taken acount in game main loop
		buttonRotateSlowLeft 	= new GameControllerButtonCircle(null, GLESHandler.texIDButtonArrowPlane, buttonRotateSlowLeftLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0,1.25f * r);
		buttonRotateMediumLeft  = new GameControllerButtonCircle(null, GLESHandler.texIDButtonArrowPlane, buttonRotateMediumLeftLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, 1.275f * r);
		buttonRotateStrongLeft  = new GameControllerButtonCircle(null, GLESHandler.texIDButtonArrowPlane, buttonRotateStrongLeftLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, 1.3f * r);
		buttonRotateStrongRight = new GameControllerButtonCircle(null, GLESHandler.texIDButtonArrowPlane, buttonRotateStrongRightLocation, 0f, true, Color.YELLOW, Color.DKGRAY, 0, 1.3f *r);
		buttonRotateMediumRight = new GameControllerButtonCircle(null, GLESHandler.texIDButtonArrowPlane, buttonRotateMediumRightLocation, 0f, true, Color.YELLOW, Color.DKGRAY, 0, 1.275f * r);
		buttonRotateSlowRight   = new GameControllerButtonCircle(null, GLESHandler.texIDButtonArrowPlane, buttonRotateSlowRightLocation, 0f, true, Color.YELLOW, Color.DKGRAY, 0,1.25f * r);
		//

		buttonRectangleTouchBoard = new GameControllerButtonRectangleTouchBoard(null, GLESHandler.texIDCirclePlane, new Vector2d(game.table.gameViewBounds.left, game.table.gameViewBounds.top), 0f, true, Color.WHITE, Color.TRANSPARENT, 0, new Vector2d(game.table.gameViewBounds.width(), game.table.gameViewBounds.height()), 10);
		buttonRectangleTouchBoard.addEventListenerPressingButton(new IEventListener_gameControllerListener(game)
		{
			public void handlePressingButton(EventObject e) {
				if (gameContextObject.gameState == GameState.WaitForPlayerInput)
				{
					GameControllerButtonRectangleTouchBoard asdasd = (GameControllerButtonRectangleTouchBoard)((EventClassGameController)e).controller;
					Vector2d v1 = Vector2d.Sub(asdasd.pointers.getAt(0).getLocation(), gameContextObject.table.balls.get(0).Location);
					Vector2d v2 = Vector2d.Sub(asdasd.prevPointers.getAt(0).getLocation(), gameContextObject.table.balls.get(0).Location);
					double angle = v2.Angle() - v1.Angle();

					gameContextObject.pick.Set(0,0);
					gameContextObject.release.RotateRight(angle);
				}
				else if (gameContextObject.gameState == GameState.RunTurn)
				{
					//handleRectangleReleaseButton(gameContextObject);
				}
			}

			public void handleReleaseButton(EventObject e) {
				//handleRectangleReleaseButton(gameContextObject);
			}


		});



		rulerFireStrength = new GameControllerRuler(null, GLESHandler.texIDCirclePlane, rulerFireStrengthLocation, (float)Math.PI / 2.0f, true, Color.YELLOW, Color.DKGRAY, 0, (float)rulerFireStrengthSize.Y, (float)rulerFireStrengthSize.X, 100);
		rulerFireStrength.addEventListenerReleaseButton(new IEventListener_gameControllerListener(game)
		{
			public void handleReleaseButton(EventObject e) 
			{
				GameControllerRuler ruler = (GameControllerRuler)((EventClassGameController)e).controller;
				gameContextObject.FireCue(ruler.Position * 0.7f);
				ruler.resetRuler();
			}
		});

		//////



		//////construct menu tree controller

		////menu main button
		buttonMainMenuButton = new GameControllerButtonCircle(null, GLESHandler.texIDCirclePlane, buttonMainButtonLocation, 0f, true, Color.argb(255, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), Color.argb(64, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), 2, r);
		buttonMainMenuButton.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game)
		{
			public void handleReleaseButton(EventObject e) {      
				gameContextObject.SwitchMenuInGame();
			}  
		});
		//



		////menu tree
		treeMenu = new GameControllerTree(null, GLESHandler.texIDCirclePlane, buttonMenuRow6Location, 0f, true, Color.GRAY, Color.GREEN, 2, r, GLESHandler);
		treeMenu.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game)
		{
			public void handleReleaseButton(EventObject e) {
				gameContextObject.SwitchMenuInGame();
			}
		});




		//menu level 1
		buttonMenuStartNewGame = new GameControllerButtonText(treeMenu, GLESHandler.texIDButtonArrowPlane, buttonMenuRow1Location, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, "Start New Game", GLESHandler);
		buttonMenuStartNewGame.addEventListenerReleaseButton(new IEventListener_optionsMenuNodeListener(game, options)
		{
			public void handleReleaseButton(EventObject e) {
				if (optionsContextObject.SelectedGameMode == GameMode.Single)
					gameContextObject = ShnoodIFactory.INSTANCE.initializeGameObjects1Player(optionsContextObject.rackSize, optionsContextObject.ballSize, com.shnoodi.game.common.constants.Values.initialHealthPointsPerBall, optionsContextObject.P1Name, surfaceSize, gameContextObject);
				else if (optionsContextObject.SelectedGameMode == GameMode.Multi)
					gameContextObject = ShnoodIFactory.INSTANCE.initializeGameObjects2Players(optionsContextObject.rackSize, optionsContextObject.ballSize, com.shnoodi.game.common.constants.Values.initialHealthPointsPerBall, optionsContextObject.P1Name, optionsContextObject.P2Name, surfaceSize, gameContextObject);
				else if (optionsContextObject.SelectedGameMode == GameMode.ShnoodI)
					gameContextObject = ShnoodIFactory.INSTANCE.initializeGameObjectsShnoodI(optionsContextObject.rackSize, optionsContextObject.ballSize, com.shnoodi.game.common.constants.Values.initialHealthPointsPerBall, "ShnoodI", surfaceSize, gameContextObject);

			}
		});



		buttonMenuResumeGame  = new GameControllerButtonText(treeMenu, GLESHandler.texIDButtonArrowPlane, buttonMenuRow2Location, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, "Resume Game", GLESHandler);
		buttonMenuResumeGame.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game)
		{
			@Override
			public void handleReleaseButton(EventObject e) {
				gameContextObject.SwitchMenuInGame();
			}
		});

		buttonMenuSettings  = new GameControllerButtonText(treeMenu, GLESHandler.texIDButtonArrowPlane, buttonMenuRow3Location, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, "Settings", GLESHandler);
		buttonMenuSettings.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game));
		buttonMenuSettings.addEventListener_SetAsActiveElement(new IEventListener_optionsMenuNodeListener(game, options)
		{
			@Override
			public void handleSetElementAsActive(EventObject e) {
				optionsContextObject.ReadOptions();

				buttonMenuSettingsGameSize.setIndex(optionsContextObject.rackSize);

				buttonMenuSettingsSoundVolume.setIndex(optionsContextObject.SoundsVolume);

				buttonMenuSettingsGameMode.setIndex(optionsContextObject.SelectedGameMode == GameMode.Single ? 0 : (optionsContextObject.SelectedGameMode == GameMode.Multi ? 1 : (optionsContextObject.SelectedGameMode == GameMode.ShnoodI ? 2 : 2 ) ));
				//buttonMenuSettingsGameMode.setIndex(optionsContextObject.SelectedGameMode.ordinal());

			}
		});

		buttonMenuHelp  = new GameControllerButtonText(treeMenu, GLESHandler.texIDButtonArrowPlane, buttonMenuRow4Location, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, "Help", GLESHandler);
		buttonMenuHelp.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game));

		buttonMenuCredits  = new GameControllerButtonText(treeMenu, GLESHandler.texIDButtonArrowPlane, buttonMenuRow5Location, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, "Credits", GLESHandler);
		buttonMenuCredits.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game));




		treeMenu.AddChildElement(buttonMenuStartNewGame);
		treeMenu.AddChildElement(buttonMenuResumeGame);
		treeMenu.AddChildElement(buttonMenuSettings);
		treeMenu.AddChildElement(buttonMenuHelp);
		treeMenu.AddChildElement(buttonMenuCredits);


		//


		//menu level 2

		//buttonMenuStartNewGame


		//buttonMenuResumeGame


		//buttonMenuSettings
		buttonMenuSettingsGameSize = new GameControllerRuler(buttonMenuSettings, GLESHandler.texIDButtonArrowPlane,  new Vector2d(buttonMenuRow1Location), 0f, true, Color.YELLOW, Color.DKGRAY, 0, 150, r, 8);
		buttonMenuSettings.AddChildElement(buttonMenuSettingsGameSize);
		buttonMenuSettingsGameSize.addEventListenerReleaseButton(new IEventListener_optionsMenuNodeListener(game, options)
		{
			@Override
			public void handleReleaseButton(EventObject e) {
				optionsContextObject.rackSize = ((GameControllerRuler)(((EventClassGameController)e).controller)).getIndex();
				optionsContextObject.ballSize = 11;
				optionsContextObject.WriteOptions();
			}
		});

		buttonMenuSettingsSoundVolume = new GameControllerRuler(buttonMenuSettings, GLESHandler.texIDButtonArrowPlane, new Vector2d(buttonMenuRow2Location), 0f, true, Color.YELLOW, Color.DKGRAY, 0, 150, r, 100);
		buttonMenuSettings.AddChildElement(buttonMenuSettingsSoundVolume);
		buttonMenuSettingsSoundVolume.addEventListenerReleaseButton(new IEventListener_optionsMenuNodeListener(game, options)
		{
			@Override
			public void handleReleaseButton(EventObject e) {
				optionsContextObject.SoundsVolume = ((GameControllerRuler)(((EventClassGameController)e).controller)).getIndex();
				optionsContextObject.WriteOptions();
			}
		});

		Vector<String> States = new Vector<String>(); States.add("SinglePlayer"); States.add("MultiPlayer"); States.add("ShnoodI");
		buttonMenuSettingsGameMode = new GameControllerButtonSwitch(buttonMenuSettings, GLESHandler.texIDCirclePlane, new Vector2d(buttonMenuRow3Location), 0f, true, Color.YELLOW, Color.DKGRAY, 0, r, States);
		buttonMenuSettings.AddChildElement(buttonMenuSettingsGameMode);
		buttonMenuSettingsGameMode.addEventListenerReleaseButton(new IEventListener_optionsMenuNodeListener(game, options)
		{
			//@Override
			public void handleReleaseButton(EventObject e) {
				int index = ((GameControllerButtonSwitch)(((EventClassGameController)e).controller)).getIndex();

				//optionsContextObject.SelectedGameMode = index == 1 ? GameMode.Single : (index == 2 ? GameMode.Multi : index == 3 ? GameMode.ShnoodI : GameMode.ShnoodI);
				optionsContextObject.SelectedGameMode = (index == 0 ? GameMode.Single : (index == 1 ? GameMode.Multi : index == 2 ? GameMode.ShnoodI : GameMode.ShnoodI));

				optionsContextObject.WriteOptions(); 
			}
		});


		//buttonMenuHelp


		//buttonMenuCredits


		//buttonMenuExit

		////

		//////




		//////create controller group layers
		controllerLayer_main = new Vector<GameController>();
		controllerLayer_main.add(buttonMainMenuButton);


		controllerLayer_menu = new Vector<GameController>();
		controllerLayer_menu.add(treeMenu);


		controllerLayer_game = new Vector<GameController>();
		controllerLayer_game.add(buttonRotateSlowLeft);
		controllerLayer_game.add(buttonRotateMediumLeft);
		controllerLayer_game.add(buttonRotateStrongLeft);
		controllerLayer_game.add(buttonRotateStrongRight);
		controllerLayer_game.add(buttonRotateMediumRight);
		controllerLayer_game.add(buttonRotateSlowRight);
		controllerLayer_game.add(buttonRectangleTouchBoard);
		controllerLayer_game.add(rulerFireStrength);





	}

	public void controllerTouchInput(MotionEvent e, Vector2d surfaceSize, ShnoodIGame game) {

		buttonMainMenuButton.touchInput(e, surfaceSize);
		if (game.gameState == GameState.Paused)
		{
			treeMenu.touchInput(e, surfaceSize);
		}
		else if (game.gameState == GameState.WaitForPlayerInput)
		{
			if (Vector2d.Length(Vector2d.Sub(game.pick, game.release)) == 0)
			{
				game.release.X = 80.0f;
				game.release.Y = 0.0f;
			}
			for (GameController controller : controllerLayer_game) {
				controller.touchInput(e, surfaceSize);
			}
		}
		else if (game.gameState == GameState.RunTurn)
		{
//			for (GameController controller : controllerLayer_game) {
//				buttonRectangleTouchBoard.touchInput(e, surfaceSize);
//			}
		}
	}

	public void controllersGameMainLoopResponse(ShnoodIGame game) {
		//regular game loop resposes (rotate game controllers). this is because touch input event doesnt fire regularly (only on down/move/up)
		if (buttonRotateSlowLeft.IsPressed()) game.rotatePickReleaseLeft(Values.rotateAngleSlow);
		if (buttonRotateMediumLeft.IsPressed()) game.rotatePickReleaseLeft(Values.rotateAngleMedium);
		if (buttonRotateStrongLeft.IsPressed()) game.rotatePickReleaseLeft(Values.rotateAngleFast);
		if (buttonRotateStrongRight.IsPressed())  game.rotatePickReleaseRight(Values.rotateAngleFast);
		if (buttonRotateMediumRight.IsPressed()) game.rotatePickReleaseRight(Values.rotateAngleMedium);
		if (buttonRotateSlowRight.IsPressed()) game.rotatePickReleaseRight(Values.rotateAngleSlow);
		if (buttonRotateSlowRight.IsPressed()) game.rotatePickReleaseRight(Values.rotateAngleSlow);

		//handleRectangleReleaseButton(game);
	}

//	public void handleRectangleReleaseButton(ShnoodIGame game) {
//		int count = buttonRectangleTouchBoard.pointers.countActivePointers();
//		if (game.gameState == GameState.RunTurn)
//		{
//			PointerSet pointers = buttonRectangleTouchBoard.pointers;
//			if (count == 2)
//			{
//				Vector<Ball> balls = game.table.balls;
//				int ball1I = -1;
//				int ball2I = -1;
//				for (int i = 0; i < balls.size(); i++) {
//					if (Vector2d.Sub(pointers.getAt(0).getLocation(), balls.get(i).Location).Length() < 30) ball1I = i;
//					if (Vector2d.Sub(pointers.getAt(1).getLocation(), balls.get(i).Location).Length() < 30) ball2I = i;
//				}
//
//				if ((ball1I != -1 && ball2I != -1) && (ball1I != ball2I) && (balls.get(ball1I).Color == balls.get(ball2I).Color ))
//				{
//					balls.get(ball1I).State = BallState.Dead;
//					balls.get(ball2I).State = BallState.Dead;
//				}
//			}
//		}
//		else
//		{
//
//		}
//	}
}


class IEventListener_controllerListerer implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton, IEventListenerSetAsActiveElement
{
	ShnoodIGame gameContextObject;

	public IEventListener_controllerListerer(ShnoodIGame gameContextObject)
	{
		this.gameContextObject = gameContextObject;
	}

	public void handlePressButton(EventObject e) { }
	public void handlePressingButton(EventObject e) { }
	public void handleReleaseButton(EventObject e) { }
	public void handleSetElementAsActive(EventObject e) { }
}

class IEventListener_menuNodeListener extends IEventListener_controllerListerer 
{
	public IEventListener_menuNodeListener(ShnoodIGame gameContextObject)
	{
		super(gameContextObject);
	}

	public void handleReleaseButton(EventObject e) 
	{ 
		((EventClassGameController)e).controller.SetThisAsActive();
	}
}

class IEventListener_optionsMenuNodeListener extends IEventListener_menuNodeListener
{
	public ShnoodIOptions optionsContextObject;

	public IEventListener_optionsMenuNodeListener(ShnoodIGame gameContextObject, ShnoodIOptions optionsContextObject)
	{
		super(gameContextObject);
		this.optionsContextObject = optionsContextObject;
	}

	public void handleReleaseButton(EventObject e)	{}
}

class IEventListener_gameControllerListener extends IEventListener_controllerListerer
{
	public IEventListener_gameControllerListener(ShnoodIGame gameContextObject)
	{
		super(gameContextObject);
	}
}