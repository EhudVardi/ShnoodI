package shnoodI.PresentationLogic;

import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Geometry.Vector2d;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.UIElements.GameDrawer;
import shnoodI.PresentationLogic.UIElements.GameDrawerBackgroundImage;
import shnoodI.PresentationLogic.UIElements.GameDrawerBackgroundImageMenu;
import shnoodI.PresentationLogic.UIElements.GameDrawerEndGameMessage;
import shnoodI.PresentationLogic.UIElements.GameDrawerInteractionResult;
import shnoodI.PresentationLogic.UIElements.GameDrawerScoreBoard;
import shnoodI.PresentationLogic.UIElements.GameDrawerTableDynamicObjects;
import shnoodI.PresentationLogic.UIElements.GameDrawerTableStaticObjects;
import shnoodI.PresentationLogic.UIElements.UIElementNode;
import shnoodI.PresentationLogic.UIElements.UILayer;
import android.content.Context;

public 	class ShnoodiGameRenderer extends GameDrawer{

	public ShnoodIHandlerGLES GLESHandler;
	public Vector2d SurfaceSize;

	
	private UILayer layerMainButton;
	
	private UILayer layerMenuTree;
	private UILayer layerMenuBackground;
	
	private UILayer layerWaitForPlayerInput;
	private UILayer layerRunTurn;
	private UILayer layerEnd;
	
	
	
	public ShnoodiGameRenderer(GL10 gl, Context context, float width, float height, ShnoodIGame game)
	{
		super(null, null, 0, game, null);
		GLESHandler = new ShnoodIHandlerGLES(gl, context);
		SurfaceSize = new Vector2d(width, height);
		
		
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
		GameDrawerBackgroundImageMenu menuBackground = new GameDrawerBackgroundImageMenu(null, SurfaceSize, Direction, game, SurfaceSize);
		
		
		//drawer layer combinations
		
		layerMenuTree = new UILayer(null,null,0f);

		layerMenuBackground = new UILayer(null,null,0f);
		layerMenuBackground.AddChildElement(menuBackground);
		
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
		//layerEnd.AddChildElement(drawerTableStaticObjects);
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

		GLESHandler.frameInit(gl);

		switch (game.gameState)
		{
		case Stop:
			
			break;
		case Paused:
			layerMenuBackground.draw(gl, GLESHandler);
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