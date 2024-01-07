package shnoodI.PresentationLogic;

import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.ShnoodiOptions;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.PLElements.GameDrawerBackgroundImage;
import shnoodI.PLElements.GameDrawerEndGameMessage;
import shnoodI.PLElements.GameDrawerInteractionResult;
import shnoodI.PLElements.GameDrawerScoreBoard;
import shnoodI.PLElements.GameDrawerTableDynamicObjects;
import shnoodI.PLElements.GameDrawerTableStaticObjects;
import shnoodI.PLElements.UIElementNode;
import shnoodI.PLElements.UILayer;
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
	
	
	 
	private UILayer layerMainButton;
	
	private UILayer layerMenuTree;
	private UILayer layerWaitForPlayerInput;
	private UILayer layerRunTurn;
	private UILayer layerEnd;
	
	
	
	
	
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
		
		layerMenuTree = new UILayer(null,null,0f);
		
		
		layerMainButton = new UILayer(null,null,0f);
		
		
		layerWaitForPlayerInput = new UILayer(null,null,0f);
		layerWaitForPlayerInput.addElementToLayer(drawerBackgroundImage);
		layerWaitForPlayerInput.addElementToLayer(drawerTableDynamicObjects);
		layerWaitForPlayerInput.addElementToLayer(drawerInteractionResult);
		layerWaitForPlayerInput.addElementToLayer(drawerScoreBoard);
		
		layerRunTurn= new UILayer(null,null,0f);
		layerRunTurn.addElementToLayer(drawerBackgroundImage);
		layerRunTurn.addElementToLayer(drawerTableDynamicObjects);
		layerRunTurn.addElementToLayer(drawerScoreBoard);
		
		layerEnd = new UILayer(null,null,0f);
		layerEnd.addElementToLayer(drawerBackgroundImage);
		layerEnd.addElementToLayer(drawerTableStaticObjects);
		layerEnd.addElementToLayer(drawerTableDynamicObjects);
		layerEnd.addElementToLayer(drawerEndGameMessage);
		
		
		
	}


	
	public void addControllersToLayers(Vector<UIElementNode> gameControllers, Vector<UIElementNode> menuControllers, Vector<UIElementNode> mainButton)
	{
		layerWaitForPlayerInput.addAllElementsToLayer(gameControllers);
		layerRunTurn.addAllElementsToLayer(gameControllers);
		layerEnd.addAllElementsToLayer(gameControllers);
		
		layerMenuTree.addAllElementsToLayer(menuControllers);
		layerMainButton.addAllElementsToLayer(mainButton);
	}
	
	
	
	

	public void renderScene(GL10 gl, ShnoodIGame game, ShnoodiOptions mOptions) {

		GLESHandler.frameInit(gl, backgroundColor);

		
		switch (game.gameState)
		{
		case Stop:
			
			break;
		case Menu:
			layerRunTurn.draw(gl, GLESHandler);
			layerMenuTree.draw(gl, GLESHandler);
			
			break;
		case Initialize:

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