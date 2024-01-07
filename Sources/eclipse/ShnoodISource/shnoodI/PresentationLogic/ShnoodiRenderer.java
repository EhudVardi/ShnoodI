package shnoodI.PresentationLogic;

import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.PLElements.GameDrawer;
import shnoodI.PLElements.GameDrawerBackgroundImage;
import shnoodI.PLElements.GameDrawerEndGameMessage;
import shnoodI.PLElements.GameDrawerInteractionResult;
import shnoodI.PLElements.GameDrawerScoreBoard;
import shnoodI.PLElements.GameDrawerTableDynamicObjects;
import shnoodI.PLElements.GameDrawerTableStaticObjects;
import shnoodI.PLElements.UIElementNode;
import shnoodI.PLElements.UILayer;
import android.content.Context;

public 	class ShnoodiRenderer extends GameDrawer{

	public ShnoodIHandlerGLES GLESHandler;
	public vector2d SurfaceSize;

	
	private UILayer layerMainButton;
	
	private UILayer layerMenuTree;
	
	private UILayer layerWaitForPlayerInput;
	private UILayer layerRunTurn;
	private UILayer layerEnd;
	
	
	
	public ShnoodiRenderer(GL10 gl, Context context, float width, float height, ShnoodIGame game)
	{
		super(null, null, 0, game, null);
		GLESHandler = new ShnoodIHandlerGLES(gl, context);
		SurfaceSize = new vector2d(width, height);
		
		
		createLayers(game);
	}



	private void createLayers(ShnoodIGame game) {
		//drawers
		GameDrawerBackgroundImage drawerBackgroundImage = new GameDrawerBackgroundImage(null, SurfaceSize, 0, game, SurfaceSize);
		GameDrawerTableStaticObjects drawerTableStaticObjects = new GameDrawerTableStaticObjects(null, SurfaceSize, 0, game, SurfaceSize);
		GameDrawerTableDynamicObjects drawerTableDynamicObjects = new GameDrawerTableDynamicObjects(null, SurfaceSize, 0, game, SurfaceSize);
		GameDrawerInteractionResult drawerInteractionResult = new GameDrawerInteractionResult(null, SurfaceSize, 0, game, SurfaceSize);
		GameDrawerScoreBoard drawerScoreBoard = new GameDrawerScoreBoard(null, SurfaceSize, 0, game, SurfaceSize);
		GameDrawerEndGameMessage drawerEndGameMessage = new GameDrawerEndGameMessage(null, SurfaceSize, 0, game, SurfaceSize);
		
		
		
		//drawer layer combinations
		
		layerMenuTree = new UILayer(null,null,0f);
		
		
		layerMainButton = new UILayer(null,null,0f);
		
		
		layerWaitForPlayerInput = new UILayer(null,null,0f);
		layerWaitForPlayerInput.AddChildElement(drawerBackgroundImage);
		layerWaitForPlayerInput.AddChildElement(drawerTableDynamicObjects);
		layerWaitForPlayerInput.AddChildElement(drawerInteractionResult);
		layerWaitForPlayerInput.AddChildElement(drawerScoreBoard);
		
		layerRunTurn= new UILayer(null,null,0f);
		layerRunTurn.AddChildElement(drawerBackgroundImage);
		layerRunTurn.AddChildElement(drawerTableDynamicObjects);
		layerRunTurn.AddChildElement(drawerScoreBoard);
		
		layerEnd = new UILayer(null,null,0f);
		layerEnd.AddChildElement(drawerBackgroundImage);
		layerEnd.AddChildElement(drawerTableStaticObjects);
		layerEnd.AddChildElement(drawerTableDynamicObjects);
		layerEnd.AddChildElement(drawerEndGameMessage);
	}


	
	public void addControllersToLayers(Vector<UILayer> gameControllers, Vector<UILayer> menuControllers, Vector<UILayer> mainButton)
	{
		layerWaitForPlayerInput.AddAllChildElements(gameControllers);
		layerRunTurn.AddAllChildElements(gameControllers);
		layerEnd.AddAllChildElements(gameControllers);
		
		layerMenuTree.AddAllChildElements(menuControllers);
		
		layerMainButton.AddAllChildElements(mainButton);
	}
	
	
	
	

	public void renderScene(GL10 gl, ShnoodIGame game) {

		GLESHandler.frameInit(gl, game.table.color);

		
		switch (game.gameState)
		{
		case Stop:
			
			break;
		case Menu:
			layerRunTurn.draw(gl, GLESHandler);
			layerMenuTree.draw(gl, GLESHandler);
			
			break;
		case Initialized:

			break;
		case Start:
			
			break;
		case WaitForPlayerInput:
			layerWaitForPlayerInput.draw(gl, GLESHandler);
			break;
		case RunTurn:
			layerRunTurn.draw(gl, GLESHandler);
			break;
		case End:
			layerEnd.draw(gl, GLESHandler);
			
			break;

		default:
			break;
		}
		
		layerMainButton.draw(gl, GLESHandler);

	}


}