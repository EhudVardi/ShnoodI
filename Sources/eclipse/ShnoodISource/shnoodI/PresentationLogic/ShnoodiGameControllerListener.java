package shnoodI.PresentationLogic;

import java.util.EventObject;
import java.util.Vector;

import shnoodI.Common.ShnoodIOptions;
import shnoodI.Common.Constants.Values;
import shnoodI.Common.Enums.BallState;
import shnoodI.Common.Enums.GameMode;
import shnoodI.Common.Enums.GameState;
import shnoodI.Common.Events.EventClassGameController;
import shnoodI.Common.Events.IEventListenerPressButton;
import shnoodI.Common.Events.IEventListenerPressingButton;
import shnoodI.Common.Events.IEventListenerReleaseButton;
import shnoodI.Common.Events.IEventListenerSetAsActiveElement;
import shnoodI.Common.GameObjects.Ball;
import shnoodI.Common.Geometry.Vector2d;
import shnoodI.Logic.ShnoodIFactory;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.UIElements.GameController;
import shnoodI.PresentationLogic.UIElements.GameControllerButton;
import shnoodI.PresentationLogic.UIElements.GameControllerButtonCircle;
import shnoodI.PresentationLogic.UIElements.GameControllerButtonRectangleTouchBoard;
import shnoodI.PresentationLogic.UIElements.GameControllerButtonRectangleTouchBoard.PointerSet;
import shnoodI.PresentationLogic.UIElements.GameControllerButtonSwitch;
import shnoodI.PresentationLogic.UIElements.GameControllerButtonText;
import shnoodI.PresentationLogic.UIElements.GameControllerRuler;
import shnoodI.PresentationLogic.UIElements.GameControllerTree;
import android.graphics.Color;
import android.view.MotionEvent;

public class ShnoodiGameControllerListener {

	// game input listener
	public GameControllerButton buttonRotateSlowLeft;
	public GameControllerButton buttonRotateMediumLeft;
	public GameControllerButton buttonRotateStrongLeft;
	public GameControllerButton buttonRotateStrongRight;
	public GameControllerButton buttonRotateMediumRight;
	public GameControllerButton buttonRotateSlowRight;

	public GameControllerRuler rulerFireStrength;
	public GameControllerButtonRectangleTouchBoard buttonRectangleTouchBoard;

	public GameControllerButton buttonMainMenuButton;
	public GameControllerTree treeMenu;

	public GameControllerButtonText buttonMenuStartNewGame;
	public GameControllerButtonText buttonMenuResumeGame;
	public GameControllerButtonText buttonMenuSettings;
	public GameControllerButtonText buttonMenuHelp;
	public GameControllerButtonText buttonMenuCredits;

	public GameControllerRuler buttonMenuSettingsGameSize;
	public GameControllerRuler buttonMenuSettingsSoundVolume;
	public GameControllerButtonSwitch buttonMenuSettingsGameMode;

	Vector<GameController> controllerLayer_game;
	Vector<GameController> controllerLayer_menu;
	Vector<GameController> controllerLayer_main;

	public ShnoodiGameControllerListener(ShnoodIHandlerGLES GLESHandler,
			Vector2d surfaceSize, ShnoodIGame game, ShnoodIOptions options) {
		initControllers(GLESHandler, surfaceSize, game, options);
	}

	public void initControllers(ShnoodIHandlerGLES GLESHandler,
			Vector2d surfaceSize, ShnoodIGame game, ShnoodIOptions options) {

		// geometrics of controllers
		float r = 15;
		Vector2d buttonRotateSlowLeftLocation = new Vector2d(148, 18);
		Vector2d buttonRotateMediumLeftLocation = new Vector2d(232, 18);
		Vector2d buttonRotateStrongLeftLocation = new Vector2d(315, 18);
		Vector2d buttonRotateStrongRightLocation = new Vector2d(484, 18);
		Vector2d buttonRotateMediumRightLocation = new Vector2d(567, 18);
		Vector2d buttonRotateSlowRightLocation = new Vector2d(652, 18);
		Vector2d rulerFireStrengthLocation = new Vector2d(784, 69);
		float rulerFireStrengthWidth = 14;
		float rulerFireStrengthLength = 344;

		Vector2d buttonMainButtonLocation = new Vector2d(20, 460);

		Vector2d buttonMenuRow1Location = new Vector2d(400, 335);
		Vector2d buttonMenuRow2Location = new Vector2d(400, 295);
		Vector2d buttonMenuRow3Location = new Vector2d(400, 250);
		Vector2d buttonMenuRow4Location = new Vector2d(400, 205);
		Vector2d buttonMenuRow5Location = new Vector2d(400, 160);
		Vector2d buttonMenuRow6Location = new Vector2d(400, 115);
		//

		// ////initialize in-game controllers

		// no handlers cause their input is taken acount in game main loop
		buttonRotateSlowLeft = new GameControllerButtonCircle(null,
				GLESHandler.texIDButtonArrowPlane,
				buttonRotateSlowLeftLocation, (float) Math.PI, true,
				Color.YELLOW, Color.DKGRAY, 0, 1.25f * r);
		buttonRotateMediumLeft = new GameControllerButtonCircle(null,
				GLESHandler.texIDButtonArrowPlane,
				buttonRotateMediumLeftLocation, (float) Math.PI, true,
				Color.YELLOW, Color.DKGRAY, 0, 1.275f * r);
		buttonRotateStrongLeft = new GameControllerButtonCircle(null,
				GLESHandler.texIDButtonArrowPlane,
				buttonRotateStrongLeftLocation, (float) Math.PI, true,
				Color.YELLOW, Color.DKGRAY, 0, 1.3f * r);
		buttonRotateStrongRight = new GameControllerButtonCircle(null,
				GLESHandler.texIDButtonArrowPlane,
				buttonRotateStrongRightLocation, 0f, true, Color.YELLOW,
				Color.DKGRAY, 0, 1.3f * r);
		buttonRotateMediumRight = new GameControllerButtonCircle(null,
				GLESHandler.texIDButtonArrowPlane,
				buttonRotateMediumRightLocation, 0f, true, Color.YELLOW,
				Color.DKGRAY, 0, 1.275f * r);
		buttonRotateSlowRight = new GameControllerButtonCircle(null,
				GLESHandler.texIDButtonArrowPlane,
				buttonRotateSlowRightLocation, 0f, true, Color.YELLOW,
				Color.DKGRAY, 0, 1.25f * r);
		//

		buttonRectangleTouchBoard = new GameControllerButtonRectangleTouchBoard(
				null, GLESHandler.texIDCirclePlane, new Vector2d(
						game.table.gameViewBounds.left,
						game.table.gameViewBounds.top), 0f, true, Color.WHITE,
				Color.TRANSPARENT, 0, new Vector2d(
						game.table.gameViewBounds.width(),
						game.table.gameViewBounds.height()));
		buttonRectangleTouchBoard
				.addEventListenerPressingButton(new IEventListener_gameControllerListener(
						game) {
					public void handlePressingButton(EventObject e) {
						if (gameContextObject.gameState == GameState.WaitForPlayerInput) {
							gameContextObject.pick = new Vector2d();
							gameContextObject.release = Vector2d
									.Sub(((GameControllerButtonRectangleTouchBoard) ((EventClassGameController) e).controller).lastTouchPoint,
											gameContextObject.table.balls
													.get(0).Location)
									.Normal()
									.Scale(shnoodI.Common.Constants.Values.cueSpeedHintLength);
						} else if (gameContextObject.gameState == GameState.RunTurn) {
							handleRectangleReleaseButton(gameContextObject);
						}
					}

					public void handleReleaseButton(EventObject e) {
						// handleRectangleReleaseButton(gameContextObject);
					}

				});

		rulerFireStrength = new GameControllerRuler(null,
				GLESHandler.texIDCirclePlane, rulerFireStrengthLocation,
				(float) Math.PI / 2.0f, true, Color.YELLOW, Color.DKGRAY, 0,
				rulerFireStrengthLength, rulerFireStrengthWidth, 100);
		rulerFireStrength
				.addEventListenerReleaseButton(new IEventListener_gameControllerListener(
						game) {
					public void handleReleaseButton(EventObject e) {
						GameControllerRuler ruler = (GameControllerRuler) ((EventClassGameController) e).controller;
						gameContextObject.FireCue(ruler.Position * 0.7f);
						ruler.resetRuler();
					}
				});

		// ////

		// ////construct menu tree controller

		// //menu main button
		buttonMainMenuButton = new GameControllerButtonCircle(null,
				GLESHandler.texIDCirclePlane, buttonMainButtonLocation, 0f,
				true, Color.argb(255, Color.red(Color.RED),
						Color.green(Color.RED), Color.blue(Color.RED)),
				Color.argb(64, Color.red(Color.RED), Color.green(Color.RED),
						Color.blue(Color.RED)), 2, r);
		buttonMainMenuButton
				.addEventListenerReleaseButton(new IEventListener_menuNodeListener(
						game) {
					public void handleReleaseButton(EventObject e) {
						gameContextObject.SwitchMenuInGame();
					}
				});
		//

		// //menu tree
		treeMenu = new GameControllerTree(null, GLESHandler.texIDCirclePlane,
				buttonMenuRow6Location, 0f, true, Color.GRAY, Color.GREEN, 2,
				r, GLESHandler);
		treeMenu.addEventListenerReleaseButton(new IEventListener_menuNodeListener(
				game) {
			public void handleReleaseButton(EventObject e) {
				gameContextObject.SwitchMenuInGame();
			}
		});

		// menu level 1
		buttonMenuStartNewGame = new GameControllerButtonText(treeMenu,
				GLESHandler.texIDButtonArrowPlane, buttonMenuRow1Location,
				(float) Math.PI, true, Color.YELLOW, Color.DKGRAY, 0,
				"Start New Game", GLESHandler);
		buttonMenuStartNewGame
				.addEventListenerReleaseButton(new IEventListener_optionsMenuNodeListener(
						game, options) {
					public void handleReleaseButton(EventObject e) {
						if (optionsContextObject.SelectedGameMode == GameMode.Single)
							gameContextObject = ShnoodIFactory
									.initializeGameObjects1Player(
											optionsContextObject.rackSize,
											optionsContextObject.ballSize,
											99,
											optionsContextObject.P1Name,
											gameContextObject,
											optionsContextObject.SelectedGameMode);
						else if (optionsContextObject.SelectedGameMode == GameMode.Multi)
							gameContextObject = ShnoodIFactory
									.initializeGameObjects2Players(
											optionsContextObject.rackSize,
											optionsContextObject.ballSize,
											99,
											optionsContextObject.P1Name,
											optionsContextObject.P2Name,
											gameContextObject,
											optionsContextObject.SelectedGameMode);
						else if (optionsContextObject.SelectedGameMode == GameMode.ShnoodI)
							gameContextObject = ShnoodIFactory
									.initializeGameObjectsShnoodI(
											optionsContextObject.rackSize,
											optionsContextObject.ballSize,
											20,
											"ShnoodI",
											gameContextObject,
											optionsContextObject.SelectedGameMode);

					}
				});

		buttonMenuResumeGame = new GameControllerButtonText(treeMenu,
				GLESHandler.texIDButtonArrowPlane, buttonMenuRow2Location,
				(float) Math.PI, true, Color.YELLOW, Color.DKGRAY, 0,
				"Resume Game", GLESHandler);
		buttonMenuResumeGame
				.addEventListenerReleaseButton(new IEventListener_menuNodeListener(
						game) {
					@Override
					public void handleReleaseButton(EventObject e) {
						gameContextObject.SwitchMenuInGame();
					}
				});

		buttonMenuSettings = new GameControllerButtonText(treeMenu,
				GLESHandler.texIDButtonArrowPlane, buttonMenuRow3Location,
				(float) Math.PI, true, Color.YELLOW, Color.DKGRAY, 0,
				"Settings", GLESHandler);
		buttonMenuSettings
				.addEventListenerReleaseButton(new IEventListener_menuNodeListener(
						game));
		buttonMenuSettings
				.addEventListener_SetAsActiveElement(new IEventListener_optionsMenuNodeListener(
						game, options) {
					@Override
					public void handleSetElementAsActive(EventObject e) {
						optionsContextObject.ReadOptions();

						buttonMenuSettingsGameSize
								.setIndex(optionsContextObject.rackSize);

						buttonMenuSettingsSoundVolume
								.setIndex(optionsContextObject.SoundsVolume);

						buttonMenuSettingsGameMode
								.setIndex(optionsContextObject.SelectedGameMode == GameMode.Single ? 0
										: (optionsContextObject.SelectedGameMode == GameMode.Multi ? 1
												: (optionsContextObject.SelectedGameMode == GameMode.ShnoodI ? 2
														: 2)));
						// buttonMenuSettingsGameMode.setIndex(optionsContextObject.SelectedGameMode.ordinal());

					}
				});

		buttonMenuHelp = new GameControllerButtonText(treeMenu,
				GLESHandler.texIDButtonArrowPlane, buttonMenuRow4Location,
				(float) Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, "Help",
				GLESHandler);
		buttonMenuHelp
				.addEventListenerReleaseButton(new IEventListener_menuNodeListener(
						game));

		buttonMenuCredits = new GameControllerButtonText(treeMenu,
				GLESHandler.texIDButtonArrowPlane, buttonMenuRow5Location,
				(float) Math.PI, true, Color.YELLOW, Color.DKGRAY, 0,
				"Credits", GLESHandler);
		buttonMenuCredits
				.addEventListenerReleaseButton(new IEventListener_menuNodeListener(
						game));

		treeMenu.AddChildElement(buttonMenuStartNewGame);
		treeMenu.AddChildElement(buttonMenuResumeGame);
		treeMenu.AddChildElement(buttonMenuSettings);
		treeMenu.AddChildElement(buttonMenuHelp);
		treeMenu.AddChildElement(buttonMenuCredits);

		//

		// menu level 2

		// buttonMenuStartNewGame

		// buttonMenuResumeGame

		// buttonMenuSettings
		buttonMenuSettingsGameSize = new GameControllerRuler(
				buttonMenuSettings, GLESHandler.texIDButtonArrowPlane,
				new Vector2d(buttonMenuRow1Location), 0f, true, Color.YELLOW,
				Color.DKGRAY, 0, 150, r, 8);
		buttonMenuSettings.AddChildElement(buttonMenuSettingsGameSize);
		buttonMenuSettingsGameSize
				.addEventListenerReleaseButton(new IEventListener_optionsMenuNodeListener(
						game, options) {
					@Override
					public void handleReleaseButton(EventObject e) {
						optionsContextObject.rackSize = ((GameControllerRuler) (((EventClassGameController) e).controller))
								.getIndex();
						optionsContextObject.ballSize = 11;
						optionsContextObject.WriteOptions();
					}
				});

		buttonMenuSettingsSoundVolume = new GameControllerRuler(
				buttonMenuSettings, GLESHandler.texIDButtonArrowPlane,
				new Vector2d(buttonMenuRow2Location), 0f, true, Color.YELLOW,
				Color.DKGRAY, 0, 150, r, 100);
		buttonMenuSettings.AddChildElement(buttonMenuSettingsSoundVolume);
		buttonMenuSettingsSoundVolume
				.addEventListenerReleaseButton(new IEventListener_optionsMenuNodeListener(
						game, options) {
					@Override
					public void handleReleaseButton(EventObject e) {
						optionsContextObject.SoundsVolume = ((GameControllerRuler) (((EventClassGameController) e).controller))
								.getIndex();
						optionsContextObject.WriteOptions();
					}
				});

		Vector<String> States = new Vector<String>();
		States.add("SinglePlayer");
		States.add("MultiPlayer");
		States.add("ShnoodI");
		buttonMenuSettingsGameMode = new GameControllerButtonSwitch(
				buttonMenuSettings, GLESHandler.texIDCirclePlane, new Vector2d(
						buttonMenuRow3Location), 0f, true, Color.YELLOW,
				Color.DKGRAY, 0, r, States);
		buttonMenuSettings.AddChildElement(buttonMenuSettingsGameMode);
		buttonMenuSettingsGameMode
				.addEventListenerReleaseButton(new IEventListener_optionsMenuNodeListener(
						game, options) {
					// @Override
					public void handleReleaseButton(EventObject e) {
						int index = ((GameControllerButtonSwitch) (((EventClassGameController) e).controller))
								.getIndex();

						// optionsContextObject.SelectedGameMode = index == 1 ?
						// GameMode.Single : (index == 2 ? GameMode.Multi :
						// index == 3 ? GameMode.ShnoodI : GameMode.ShnoodI);
						optionsContextObject.SelectedGameMode = (index == 0 ? GameMode.Single
								: (index == 1 ? GameMode.Multi
										: index == 2 ? GameMode.ShnoodI
												: GameMode.ShnoodI));

						optionsContextObject.WriteOptions();
					}
				});

		// buttonMenuHelp

		// buttonMenuCredits

		// buttonMenuExit

		// //

		// ////

		// ////create controller group layers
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

	public void controllerTouchInput(MotionEvent e, Vector2d surfaceSize,
			ShnoodIGame game) {

		buttonMainMenuButton.touchInput(e, surfaceSize);
		if (game.gameState == GameState.Paused) {
			treeMenu.touchInput(e, surfaceSize);
		} else if (game.gameState == GameState.WaitForPlayerInput) {
			if (Vector2d.Length(Vector2d.Sub(game.pick, game.release)) == 0) {
				game.release.X = 80.0f;
				game.release.Y = 0.0f;
			}
			for (GameController controller : controllerLayer_game) {
				controller.touchInput(e, surfaceSize);
			}
		} else if (game.gameState == GameState.RunTurn) {
			for (GameController controller : controllerLayer_game) {
				buttonRectangleTouchBoard.touchInput(e, surfaceSize);
			}
		}
	}

	public void controllersGameMainLoopResponse(ShnoodIGame game) {
		// regular game loop resposes (rotate game controllers). this is because
		// touch input event doesnt fire regularly (only on down/move/up)
		if (buttonRotateSlowLeft.IsPressed)
			game.rotatePickReleaseLeft(Values.rotateAngleSlow);
		if (buttonRotateMediumLeft.IsPressed)
			game.rotatePickReleaseLeft(Values.rotateAngleMedium);
		if (buttonRotateStrongLeft.IsPressed)
			game.rotatePickReleaseLeft(Values.rotateAngleFast);
		if (buttonRotateStrongRight.IsPressed)
			game.rotatePickReleaseRight(Values.rotateAngleFast);
		if (buttonRotateMediumRight.IsPressed)
			game.rotatePickReleaseRight(Values.rotateAngleMedium);
		if (buttonRotateSlowRight.IsPressed)
			game.rotatePickReleaseRight(Values.rotateAngleSlow);
		if (buttonRotateSlowRight.IsPressed)
			game.rotatePickReleaseRight(Values.rotateAngleSlow);

		handleRectangleReleaseButton(game);
	}

	public void handleRectangleReleaseButton(ShnoodIGame game) {
		int count = buttonRectangleTouchBoard.pointers.countActivePointers();
		if (game.gameState == GameState.RunTurn) {
			PointerSet pointers = buttonRectangleTouchBoard.pointers;
			if (count == 2) {
				Vector<Ball> balls = game.table.balls;
				int ball1I = -1;
				int ball2I = -1;
				for (int i = 0; i < balls.size(); i++) {
					if (Vector2d.Sub(pointers.getAt(0).getLocation(),
							balls.get(i).Location).Length() < 30)
						ball1I = i;
					if (Vector2d.Sub(pointers.getAt(1).getLocation(),
							balls.get(i).Location).Length() < 30)
						ball2I = i;
				}

				if ((ball1I != -1 && ball2I != -1) && (ball1I != ball2I)
						&& (balls.get(ball1I).Color == balls.get(ball2I).Color)) {
					balls.get(ball1I).State = BallState.Dead;
					balls.get(ball2I).State = BallState.Dead;
				}
			}
		} else {

		}
	}
}

class IEventListener_controllerListerer implements IEventListenerPressButton,
		IEventListenerPressingButton, IEventListenerReleaseButton,
		IEventListenerSetAsActiveElement {
	ShnoodIGame gameContextObject;

	public IEventListener_controllerListerer(ShnoodIGame gameContextObject) {
		this.gameContextObject = gameContextObject;
	}

	public void handlePressButton(EventObject e) {
	}

	public void handlePressingButton(EventObject e) {
	}

	public void handleReleaseButton(EventObject e) {
	}

	public void handleSetElementAsActive(EventObject e) {
	}
}

class IEventListener_menuNodeListener extends IEventListener_controllerListerer {
	public IEventListener_menuNodeListener(ShnoodIGame gameContextObject) {
		super(gameContextObject);
	}

	public void handleReleaseButton(EventObject e) {
		((EventClassGameController) e).controller.SetThisAsActive();
	}
}

class IEventListener_optionsMenuNodeListener extends
		IEventListener_menuNodeListener {
	public ShnoodIOptions optionsContextObject;

	public IEventListener_optionsMenuNodeListener(
			ShnoodIGame gameContextObject, ShnoodIOptions optionsContextObject) {
		super(gameContextObject);
		this.optionsContextObject = optionsContextObject;
	}

	public void handleReleaseButton(EventObject e) {
	}
}

class IEventListener_gameControllerListener extends
		IEventListener_controllerListerer {
	public IEventListener_gameControllerListener(ShnoodIGame gameContextObject) {
		super(gameContextObject);
	}
}