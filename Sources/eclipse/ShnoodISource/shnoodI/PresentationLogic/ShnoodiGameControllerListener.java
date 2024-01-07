package shnoodI.PresentationLogic;

import java.lang.annotation.ElementType;
import java.net.Proxy.Type;
import java.util.EventObject;
import java.util.Vector;

import shnoodI.Common.Constants;
import shnoodI.Common.GameMode;
import shnoodI.Common.GameState;
import shnoodI.Common.ShnoodIOptions;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Interfaces.EventClassGameController;
import shnoodI.Interfaces.IEventListenerPressButton;
import shnoodI.Interfaces.IEventListenerPressingButton;
import shnoodI.Interfaces.IEventListenerReleaseButton;
import shnoodI.Interfaces.IEventListenerSetAsActiveElement;
import shnoodI.Logic.ShnoodIFactory;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.PLElements.GameController;
import shnoodI.PLElements.GameControllerButton;
import shnoodI.PLElements.GameControllerButtonRectangle;
import shnoodI.PLElements.GameControllerButtonSwitch;
import shnoodI.PLElements.GameControllerButtonText;
import shnoodI.PLElements.GameControllerRuler;
import shnoodI.PLElements.GameControllerTree;
import android.graphics.Color;
import android.util.Xml.Encoding;
import android.view.MotionEvent;

public class ShnoodiGameControllerListener {

	//game input listener

	public GameControllerButton buttonRotateSlowLeft;
	public GameControllerButton buttonRotateMediumLeft;
	public GameControllerButton buttonRotateStrongLeft;
	public GameControllerButton buttonRotateStrongRight;
	public GameControllerButton buttonRotateMediumRight;
	public GameControllerButton buttonRotateSlowRight;

	public GameControllerRuler rulerFireStrength;
	public GameControllerButtonRectangle buttonTableRectanlge;


	public GameControllerButton buttonMainMenuButton;

	public GameControllerTree treeMenu;


	public GameControllerButtonText buttonMenuStartNewGame;
	public GameControllerButtonText buttonMenuResumeGame;
	public GameControllerButtonText buttonMenuSettings;
	public GameControllerButtonText buttonMenuHelp;
	public GameControllerButtonText buttonMenuCredits;
	public GameControllerButtonText buttonMenuExit;


	
	public GameControllerRuler buttonMenuSettingsGameSize;
	public GameControllerRuler buttonMenuSettingsSoundVolume;
	public GameControllerButtonSwitch buttonMenuSettingsGameMode;



	Vector<GameController> gameControllers;
	Vector<GameController> menuControllers;
	Vector<GameController> mainController;




	public ShnoodiGameControllerListener(ShnoodIHandlerGLES GLESHandler, ShnoodIGame game, ShnoodIOptions options) {

		initControllers(GLESHandler, game, options);
	}


	private void initControllers(ShnoodIHandlerGLES GLESHandler, ShnoodIGame game, ShnoodIOptions options) {

		//geometrics of controllers
		float r = 15;
		vector2d buttonRotateSlowLeftLocation = new vector2d(148,18);
		vector2d buttonRotateMediumLeftLocation =   new vector2d(232,18);
		vector2d buttonRotateStrongLeftLocation = new vector2d(315,18);
		vector2d buttonRotateStrongRightLocation =   new vector2d(484,18);
		vector2d buttonRotateMediumRightLocation =  new vector2d(567,18);
		vector2d buttonRotateSlowRightLocation = new vector2d(652,18);
		vector2d rulerFireStrengthLocation =  new vector2d(784,69);
		float rulerFireStrengthWidth = 14;
		float rulerFireStrengthLength = 344;

		vector2d buttonShowMenuLocation =  new vector2d(20,460);

		vector2d buttonMenuStartNewGameLocation = new vector2d(400,335);
		vector2d buttonMenuResumeGameLocation = new vector2d(400,295);
		vector2d buttonMenuSettingsLocation = new vector2d(400,250);
		vector2d buttonMenuHelpLocation = new vector2d(400,205);
		vector2d buttonMenuCreditsLocation = new vector2d(400,160);
		vector2d buttonMenuExitLocation = new vector2d(400,115);
		//


		
		//////initialize in-game controllers
		
		//no handlers cause their input is taken acount in game main loop
		buttonRotateSlowLeft 	= new GameControllerButton(null, GLESHandler.texIDButtonArrowPlane, buttonRotateSlowLeftLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r);
		buttonRotateMediumLeft  = new GameControllerButton(null, GLESHandler.texIDButtonArrowPlane, buttonRotateMediumLeftLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, 1.1f * r);
		buttonRotateStrongLeft  = new GameControllerButton(null, GLESHandler.texIDButtonArrowPlane, buttonRotateStrongLeftLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, 1.2f * r);
		buttonRotateStrongRight = new GameControllerButton(null, GLESHandler.texIDButtonArrowPlane, buttonRotateStrongRightLocation, 0f, true, Color.YELLOW, Color.DKGRAY, 0, 1.2f *r);
		buttonRotateMediumRight = new GameControllerButton(null, GLESHandler.texIDButtonArrowPlane, buttonRotateMediumRightLocation, 0f, true, Color.YELLOW, Color.DKGRAY, 0, 1.1f * r);
		buttonRotateSlowRight   = new GameControllerButton(null, GLESHandler.texIDButtonArrowPlane, buttonRotateSlowRightLocation, 0f, true, Color.YELLOW, Color.DKGRAY, 0, r);
		//
		
		buttonTableRectanlge = new GameControllerButtonRectangle(null, GLESHandler.texIDCirclePlane, new vector2d(game.table.gameViewBounds.left, game.table.gameViewBounds.top), 0f, true, Color.WHITE, Color.TRANSPARENT, 0, 100f, new vector2d(game.table.gameViewBounds.width(), game.table.gameViewBounds.height()));
		buttonTableRectanlge.addEventListenerPressingButton(new IEventListener_gameControllerListener(game)
		{
			public void handlePressingButton(EventObject e) {
				gameContextObject.pick = new vector2d();
				gameContextObject.release = vector2d.Sub( (((EventClassGameController)e).controller).lastTouchPointAtNormalAxisAlign, gameContextObject.table.balls.get(0).Location).Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength);
			}
		});
		
		
		
		rulerFireStrength = new GameControllerRuler(null, GLESHandler.texIDCirclePlane, rulerFireStrengthLocation, (float)Math.PI / 2.0f, true, Color.YELLOW, Color.DKGRAY, 0, rulerFireStrengthLength, rulerFireStrengthWidth, 100);
		rulerFireStrength.addEventListenerReleaseButton(new IEventListener_gameControllerListener(game)
		{
			public void handleReleaseButton(EventObject e) 
			{
				GameControllerRuler ruler = (GameControllerRuler)((EventClassGameController)e).controller;
				gameContextObject.FireCue(ruler.Position);
				ruler.resetRuler();
			}
		});

		//////



		//////construct menu tree controller

		//menu tree
		treeMenu = new GameControllerTree(null, GLESHandler.texIDCirclePlane, new vector2d(20, 150), 0f, true, Color.argb(255, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), Color.argb(64, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), 2, r);
		treeMenu.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game)
		{
			public void handleReleaseButton(EventObject e) {
				if (gameContextObject.gameState != GameState.Menu) gameContextObject.gameState = GameState.Menu;
				else gameContextObject.gameState = GameState.WaitForPlayerInput;
			}
		});
		
		
		//menu main button
		buttonMainMenuButton = new GameControllerButton(null, GLESHandler.texIDCirclePlane, buttonShowMenuLocation, 0f, true, Color.argb(255, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), Color.argb(64, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), 2, r);
		buttonMainMenuButton.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game)
		{
			public void handleReleaseButton(EventObject e) {      
				gameContextObject.SwitchMenuInGame();
			}  
		});
		//

		
		//menu level 1
		buttonMenuStartNewGame = new GameControllerButtonText(treeMenu, GLESHandler.texIDButtonArrowPlane, buttonMenuStartNewGameLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r, "Start New Game", GLESHandler);
		buttonMenuStartNewGame.addEventListenerReleaseButton(new IEventListener_optionsControllerListener(game, options)
		{
			public void handleReleaseButton(EventObject e) {      
				if (optionsContextObject.SelectedGameMode == GameMode.Single)
					gameContextObject = ShnoodIFactory.initializeGameObjects1Player(optionsContextObject.rackSize, optionsContextObject.ballSize, 99, optionsContextObject.P1Name, gameContextObject, optionsContextObject.SelectedGameMode);
				else if (optionsContextObject.SelectedGameMode == GameMode.Multi)
					gameContextObject = ShnoodIFactory.initializeGameObjects2Players(optionsContextObject.rackSize, optionsContextObject.ballSize, 99, optionsContextObject.P1Name, optionsContextObject.P2Name, gameContextObject, optionsContextObject.SelectedGameMode);
				
			}  
		}
		);
		
		
		
		buttonMenuResumeGame  = new GameControllerButtonText(treeMenu, GLESHandler.texIDButtonArrowPlane, buttonMenuResumeGameLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r, "Resume Game", GLESHandler);
		buttonMenuResumeGame.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game)
		{
			@Override
			public void handleReleaseButton(EventObject e) {
				gameContextObject.gameState =  GameState.WaitForPlayerInput;
			}
		});
		
		buttonMenuSettings  = new GameControllerButtonText(treeMenu, GLESHandler.texIDButtonArrowPlane, buttonMenuSettingsLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r, "Settings", GLESHandler);
		buttonMenuSettings.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game));
		buttonMenuSettings.addEventListener_SetAsActiveElement(new IEventListener_optionsControllerListener(game, options)
		{
			@Override
			public void handleSetElementAsActive(EventObject e) {
				optionsContextObject.ReadOptions();
				
				buttonMenuSettingsGameSize.setIndex(optionsContextObject.rackSize);
				
				buttonMenuSettingsSoundVolume.setIndex(optionsContextObject.SoundsVolume);
				
				buttonMenuSettingsGameMode.setIndex(optionsContextObject.SelectedGameMode == GameMode.Single ? 1 : 2);
			}
		});
		
		buttonMenuHelp  = new GameControllerButtonText(treeMenu, GLESHandler.texIDButtonArrowPlane, buttonMenuHelpLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r, "Help", GLESHandler);
		buttonMenuHelp.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game));
		
		buttonMenuCredits  = new GameControllerButtonText(treeMenu, GLESHandler.texIDButtonArrowPlane, buttonMenuCreditsLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r, "Credits", GLESHandler);
		buttonMenuCredits.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game));
		
		buttonMenuExit  = new GameControllerButtonText(treeMenu, GLESHandler.texIDButtonArrowPlane, buttonMenuExitLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r, "Exit", GLESHandler);
		buttonMenuExit.addEventListenerReleaseButton(new IEventListener_menuNodeListener(game));
		
		
		
		
		treeMenu.AddChildElement(buttonMenuStartNewGame);
		treeMenu.AddChildElement(buttonMenuResumeGame);
		treeMenu.AddChildElement(buttonMenuSettings);
		treeMenu.AddChildElement(buttonMenuHelp);
		treeMenu.AddChildElement(buttonMenuCredits);
		treeMenu.AddChildElement(buttonMenuExit);

		
		//


		//menu level 2

		//buttonMenuStartNewGame

		
		//buttonMenuResumeGame

		
		//buttonMenuSettings
		buttonMenuSettingsGameSize = new GameControllerRuler(buttonMenuSettings, GLESHandler.texIDButtonArrowPlane,  new vector2d(buttonMenuStartNewGameLocation), 0f, true, Color.YELLOW, Color.DKGRAY, 0, 150, r, 8);
		buttonMenuSettings.AddChildElement(buttonMenuSettingsGameSize);
		buttonMenuSettingsGameSize.addEventListenerReleaseButton(new IEventListener_optionsControllerListener(game, options)
		{
			@Override
			public void handleReleaseButton(EventObject e) {
				optionsContextObject.rackSize = ((GameControllerRuler)(((EventClassGameController)e).controller)).getIndex();
				optionsContextObject.ballSize = 9;
				optionsContextObject.WriteOptions();
			}
		});
		
		buttonMenuSettingsSoundVolume = new GameControllerRuler(buttonMenuSettings, GLESHandler.texIDButtonArrowPlane, new vector2d(buttonMenuResumeGameLocation), 0f, true, Color.YELLOW, Color.DKGRAY, 0, 150, r, 100);
		buttonMenuSettings.AddChildElement(buttonMenuSettingsSoundVolume);
		buttonMenuSettingsSoundVolume.addEventListenerReleaseButton(new IEventListener_optionsControllerListener(game, options)
		{
			@Override
			public void handleReleaseButton(EventObject e) {
				optionsContextObject.SoundsVolume = ((GameControllerRuler)(((EventClassGameController)e).controller)).getIndex();
				optionsContextObject.WriteOptions();
			}
		});
		
		Vector<String> States = new Vector<String>(); States.add("SinglePlayer"); States.add("MultiPlayer");
		buttonMenuSettingsGameMode = new GameControllerButtonSwitch(buttonMenuSettings, GLESHandler.texIDCirclePlane, new vector2d(buttonMenuSettingsLocation), 0f, true, Color.YELLOW, Color.DKGRAY, 0, r, States);
		buttonMenuSettings.AddChildElement(buttonMenuSettingsGameMode);
		buttonMenuSettingsGameMode.addEventListenerReleaseButton(new IEventListener_optionsControllerListener(game, options)
		{
			//@Override
			public void handleReleaseButton(EventObject e) {
				int index = ((GameControllerButtonSwitch)(((EventClassGameController)e).controller)).getIndex();
				optionsContextObject.SelectedGameMode = index == 1 ? GameMode.Single : GameMode.Multi;
				optionsContextObject.WriteOptions();
			}
		});
		
		
		//buttonMenuHelp

		
		//buttonMenuCredits

		
		//buttonMenuExit

		
		
		//////




		//////create controller group layers
		mainController = new Vector<GameController>();
		mainController.add(buttonMainMenuButton);
		
		
		menuControllers = new Vector<GameController>();
		menuControllers.add(treeMenu);


		gameControllers = new Vector<GameController>();
		gameControllers.add(buttonRotateSlowLeft);
		gameControllers.add(buttonRotateMediumLeft);
		gameControllers.add(buttonRotateStrongLeft);
		gameControllers.add(buttonRotateStrongRight);
		gameControllers.add(buttonRotateMediumRight);
		gameControllers.add(buttonRotateSlowRight);
		gameControllers.add(buttonTableRectanlge);
		gameControllers.add(rulerFireStrength);


		
		

	}


	public void controllerTouchInput(MotionEvent e, vector2d lastTouchRealPoint, ShnoodIGame game) {

		buttonMainMenuButton.touchInput(e, lastTouchRealPoint);
		
		if (game.gameState == GameState.Menu)
		{
			treeMenu.touchInput(e, lastTouchRealPoint);
		}
		else if (game.gameState == GameState.WaitForPlayerInput)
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



	public void controllersGameMainLoopResponse(ShnoodIGame game) {

		//regular game loop respons (rotate game controllers). this is because touch input event doesnt fire regularly (only on down/move/up)
		if (buttonRotateSlowLeft.IsPressed) game.rotatePickReleaseLeft(Constants.rotateAngleSlow);
		if (buttonRotateMediumLeft.IsPressed) game.rotatePickReleaseLeft(Constants.rotateAngleMedium);
		if (buttonRotateStrongLeft.IsPressed) game.rotatePickReleaseLeft(Constants.rotateAngleFast);
		if (buttonRotateStrongRight.IsPressed)  game.rotatePickReleaseRight(Constants.rotateAngleFast);
		if (buttonRotateMediumRight.IsPressed) game.rotatePickReleaseRight(Constants.rotateAngleMedium);
		if (buttonRotateSlowRight.IsPressed) game.rotatePickReleaseRight(Constants.rotateAngleSlow);

	}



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



class IEventListener_optionsControllerListener extends IEventListener_menuNodeListener
{
	public ShnoodIOptions optionsContextObject;
	
	public IEventListener_optionsControllerListener(ShnoodIGame gameContextObject, ShnoodIOptions optionsContextObject)
	{
		super(gameContextObject);
		this.optionsContextObject = optionsContextObject;
	}
	
	public void handleReleaseButton(EventObject e) 
	{ 
	}
}


class IEventListener_gameControllerListener extends IEventListener_controllerListerer
{
	public IEventListener_gameControllerListener(ShnoodIGame gameContextObject)
	{
		super(gameContextObject);
	}
	
}




