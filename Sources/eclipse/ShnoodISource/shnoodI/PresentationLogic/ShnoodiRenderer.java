package shnoodI.PresentationLogic;

import java.util.List;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Ball;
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
import shnoodI.Interfaces.IDrawMyself;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Logic.ShnoodIPhysics;
import shnoodI.PLElements.GameDrawerBackgroundImage;
import shnoodI.PLElements.GameDrawerEndGameMessage;
import shnoodI.PLElements.GameDrawerInteractionResult;
import shnoodI.PLElements.GameDrawerMenu;
import shnoodI.PLElements.GameDrawerScoreBoard;
import shnoodI.PLElements.GameDrawerTableDynamicObjects;
import shnoodI.PLElements.GameDrawerTableStaticObjects;
import android.content.Context;
import android.graphics.Color;

public 	class ShnoodiRenderer{

	public ShnoodIHandlerGLES GLESHandler;
	public vector2d SurfaceSize;

	int backgroundColor = Color.rgb(8, 130, 55);
	
	

	GameDrawerBackgroundImage drawerBackgroundImage;
	GameDrawerTableStaticObjects drawerTableStaticObjects;
	GameDrawerTableDynamicObjects drawerTableDynamicObjects;
	
	GameDrawerInteractionResult drawerInteractionResult;
	
	GameDrawerScoreBoard  drawerScoreBoard;
	GameDrawerEndGameMessage drawerEndGameMessage;
	
	
	
	
	
	private Vector<IDrawMyself> layerMainButton;
	
	private Vector<IDrawMyself> layerMenu;
	private Vector<IDrawMyself> layerWaitForPlayerInput;
	private Vector<IDrawMyself> layerRunTurn;
	private Vector<IDrawMyself> layerEnd;
	
	
	
	//Vector<IDrawMyself> allDrawers;
	
	
	
	public ShnoodiRenderer(GL10 gl, Context context, float width, float height, ShnoodIGame game)
	{
		GLESHandler = new ShnoodIHandlerGLES(gl, context);
		SurfaceSize = new vector2d(width, height);
		
		
		//drawers
		drawerBackgroundImage = new GameDrawerBackgroundImage(drawerBackgroundImage, SurfaceSize, height, game, SurfaceSize);
		drawerTableStaticObjects  = new GameDrawerTableStaticObjects(drawerBackgroundImage, SurfaceSize, height, game, SurfaceSize);
		drawerTableDynamicObjects  = new GameDrawerTableDynamicObjects(drawerBackgroundImage, SurfaceSize, height, game, SurfaceSize);
		drawerInteractionResult  = new GameDrawerInteractionResult(drawerBackgroundImage, SurfaceSize, height, game, SurfaceSize);
		drawerScoreBoard  = new GameDrawerScoreBoard(drawerBackgroundImage, SurfaceSize, height, game, SurfaceSize);
		drawerEndGameMessage  = new GameDrawerEndGameMessage(drawerBackgroundImage, SurfaceSize, height, game, SurfaceSize);
		
		
		
		//drawer layer combinations
		
		layerMenu = new Vector<IDrawMyself>();
		
		layerMainButton  = new Vector<IDrawMyself>();
		
		
		layerWaitForPlayerInput = new Vector<IDrawMyself>();
		layerWaitForPlayerInput.add(drawerBackgroundImage);
		layerWaitForPlayerInput.add(drawerBackgroundImage);
		//layerWaitForPlayerInput.add(drawerTableStaticObjects);
		layerWaitForPlayerInput.add(drawerTableDynamicObjects);
		layerWaitForPlayerInput.add(drawerInteractionResult);
		layerWaitForPlayerInput.add(drawerScoreBoard);
		
		layerRunTurn = new Vector<IDrawMyself>();
		layerRunTurn.add(drawerBackgroundImage);
		//layerRunTurn.add(drawerTableStaticObjects);
		layerRunTurn.add(drawerTableDynamicObjects);
		layerRunTurn.add(drawerScoreBoard);
		
		layerEnd = new Vector<IDrawMyself>();
		layerEnd.add(drawerBackgroundImage);
		layerEnd.add(drawerTableStaticObjects);
		layerEnd.add(drawerTableDynamicObjects);
		layerEnd.add(drawerEndGameMessage);
		
	}


	
	public void addControllersToLayers(Vector<IDrawMyself> gameControllers, Vector<IDrawMyself> menuControllers, Vector<IDrawMyself> mainButton)
	{
		layerWaitForPlayerInput.addAll(gameControllers);
		layerRunTurn.addAll(gameControllers);
		layerEnd.addAll(gameControllers);
		
		layerMenu.addAll(menuControllers);
		layerMainButton.addAll(mainButton);
		
		
	}
	
	
	
	

	public void renderScene(GL10 gl, ShnoodIGame game, ShnoodiOptions mOptions) {

		GLESHandler.frameInit(gl, backgroundColor);

		
		
		switch (game.gameState)
		{
		case Stop:
			
			break;
		case Menu:
			drawLayer(gl, layerRunTurn);
			drawLayer(gl, layerMenu);
			
			break;
		case Initialize:

			break;
		case Start:
			
			break;
		case WaitForPlayerInput:
			drawLayer(gl, layerWaitForPlayerInput);
			break;
		case RunTurn:
			drawLayer(gl, layerRunTurn);
			break;
		case End:
			drawLayer(gl, layerEnd);
			
			break;

		default:
			break;
		}
		
		drawLayer(gl, layerMainButton);
		
//		switch (game.gameState)
//		{
//		case Stop:
//		case Menu:
//			DrawGameMenu(gl, GLESHandler, game);
//
//			break;
//		case Initialize:
//
//			break;
//		case Start:
//		case WaitForPlayerInput:
//		case RunTurn:
//		case End:
//		{
//			DrawGameBackgroundImage(gl, GLESHandler);
//
//			//DrawGamePots(gl, game.pots);
//			DrawGameWalls(gl, GLESHandler, game);
//
//
//			DrawGameBalls(gl, GLESHandler, game);
//			if (mOptions.ShowBallPoints) DrawGameBallsPoints(gl, GLESHandler, game);
//
//
//			DrawGameScoreBoard(gl, GLESHandler, game);
//			DrawGameUIControllers(gl, GLESHandler, gameControllers);
//
//
//
//			if (game.gameState == GameState.WaitForPlayerInput)  DrawGameUserInteractionResult(gl, GLESHandler, game);
//
//			if (game.gameState == GameState.End) DrawGameEndResultText(gl, GLESHandler, game); 
//		}
//
//
//		break;
//
//		default:
//			break;
//		}



	}



	private void drawLayer(GL10 gl, Vector<IDrawMyself> drawables) {
		for (IDrawMyself iDrawMyself : drawables) {
			iDrawMyself.draw(gl, GLESHandler);
		}
	}



	protected void DrawGameUIControllers(GL10 gl, ShnoodIHandlerGLES GLESHandler, List<IDrawMyself> gameControllers) {
		//draw game controllers
		for (IDrawMyself gameController : gameControllers) {
			gameController.draw(gl, GLESHandler);
		}
	}


	
}