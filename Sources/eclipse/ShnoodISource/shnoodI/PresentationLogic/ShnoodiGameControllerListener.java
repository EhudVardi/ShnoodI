package shnoodI.PresentationLogic;

import java.util.EventObject;
import java.util.Vector;

import shnoodI.Common.Constants;
import shnoodI.Common.GameState;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Interfaces.EventClassElementToTree;
import shnoodI.Interfaces.EventClassGameController;
import shnoodI.Interfaces.IEventListenerPressButton;
import shnoodI.Interfaces.IEventListenerPressingButton;
import shnoodI.Interfaces.IEventListenerReleaseButton;
import shnoodI.Logic.ShnoodIFactory;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.PLElements.GameController;
import shnoodI.PLElements.GameControllerButton;
import shnoodI.PLElements.GameControllerButtonRectangle;
import shnoodI.PLElements.GameControllerButtonText;
import shnoodI.PLElements.GameControllerRuler;
import shnoodI.PLElements.GameControllerTree;
import shnoodI.PLElements.UIElementNode;
import shnoodI.Presentation.ShnoodIMenuActivity;
import android.content.Intent;
import android.graphics.Color;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;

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

	public GameControllerTree treeMenuTree;


	public GameControllerButtonText buttonMenuStartNewGame;
	public GameControllerButtonText buttonMenuResumeGame;
	public GameControllerButtonText buttonMenuSettings;
	public GameControllerButtonText buttonMenuHelp;
	public GameControllerButtonText buttonMenuCredits;
	public GameControllerButtonText buttonMenuExit;

	public GameControllerRuler buttonMenuSettingsGameSize;
	public GameControllerRuler buttonMenuSettingsSoundVolume;




	Vector<GameController> gameControllers;
	Vector<GameController> menuControllers;
	Vector<GameController> mainController;



	//vector2d lastTouchRealPoint;


	//ShnoodIGame mGame;

	public ShnoodiGameControllerListener(ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {

		initControllers(GLESHandler, game);
		//mGame = game;
	}


	private void initControllers(ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {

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


		//initialize in-game controllers
		buttonRotateSlowLeft 	= new GameControllerButton(null, GLESHandler.texIDButtonArrowPlane, buttonRotateSlowLeftLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r);
		buttonRotateMediumLeft  = new GameControllerButton(null, GLESHandler.texIDButtonArrowPlane, buttonRotateMediumLeftLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, 1.1f * r);
		buttonRotateStrongLeft  = new GameControllerButton(null, GLESHandler.texIDButtonArrowPlane, buttonRotateStrongLeftLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, 1.2f * r);
		buttonRotateStrongRight = new GameControllerButton(null, GLESHandler.texIDButtonArrowPlane, buttonRotateStrongRightLocation, 0f, true, Color.YELLOW, Color.DKGRAY, 0, 1.2f *r);
		buttonRotateMediumRight = new GameControllerButton(null, GLESHandler.texIDButtonArrowPlane, buttonRotateMediumRightLocation, 0f, true, Color.YELLOW, Color.DKGRAY, 0, 1.1f * r);
		buttonRotateSlowRight   = new GameControllerButton(null, GLESHandler.texIDButtonArrowPlane, buttonRotateSlowRightLocation, 0f, true, Color.YELLOW, Color.DKGRAY, 0, r);

		buttonTableRectanlge = new GameControllerButtonRectangle(null, GLESHandler.texIDBallPlane, new vector2d(game.gameViewBounds.left, game.gameViewBounds.top), 0f, true, Color.WHITE, Color.TRANSPARENT, 0, 100f, new vector2d(game.gameViewBounds.width(), game.gameViewBounds.height()));

		rulerFireStrength = new GameControllerRuler(null, GLESHandler.texIDBallPlane, rulerFireStrengthLocation, (float)Math.PI / 2.0f, true, Color.YELLOW, Color.DKGRAY, 0, rulerFireStrengthLength, rulerFireStrengthWidth);
		//



		//construct menu tree controller

		//menu tree
		treeMenuTree = new GameControllerTree(null, GLESHandler.texIDBallPlane, new vector2d(20, 150), 0f, true, Color.argb(255, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), Color.argb(64, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), 2, r);

		//menu main button
		buttonMainMenuButton = new GameControllerButton(null, GLESHandler.texIDBallPlane, buttonShowMenuLocation, 0f, true, Color.argb(255, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), Color.argb(64, Color.red(Color.RED), Color.green(Color.RED), Color.blue(Color.RED)), 2, r);
		buttonMainMenuButton.addEventListenerReleaseButton(new IEventListener_menuRootButton(game));
		//

		
		//menu level 1
		buttonMenuStartNewGame = new GameControllerButtonText(treeMenuTree, GLESHandler.texIDButtonArrowPlane, buttonMenuStartNewGameLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r, "Start New Game", GLESHandler);
		buttonMenuStartNewGame.addEventListenerReleaseButton(new IEventListener_menuButtonStartNewGame());
		
		buttonMenuResumeGame  = new GameControllerButtonText(treeMenuTree, GLESHandler.texIDButtonArrowPlane, buttonMenuResumeGameLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r, "Resume Game", GLESHandler);
		
		buttonMenuSettings  = new GameControllerButtonText(treeMenuTree, GLESHandler.texIDButtonArrowPlane, buttonMenuSettingsLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r, "Settings", GLESHandler);
		buttonMenuSettings.addEventListenerReleaseButton(new IEventListener_menuButtonStartNewGame());
		
		buttonMenuHelp  = new GameControllerButtonText(treeMenuTree, GLESHandler.texIDButtonArrowPlane, buttonMenuHelpLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r, "Help", GLESHandler);
		
		buttonMenuCredits  = new GameControllerButtonText(treeMenuTree, GLESHandler.texIDButtonArrowPlane, buttonMenuCreditsLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r, "Credits", GLESHandler);
		
		buttonMenuExit  = new GameControllerButtonText(treeMenuTree, GLESHandler.texIDButtonArrowPlane, buttonMenuExitLocation, (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, r, "Exit", GLESHandler);
		
		
		
		buttonMenuStartNewGame.addEventListener_SetAsActiveElement(treeMenuTree);
		buttonMenuResumeGame.addEventListener_SetAsActiveElement(treeMenuTree);
		buttonMenuSettings.addEventListener_SetAsActiveElement(treeMenuTree);
		buttonMenuHelp.addEventListener_SetAsActiveElement(treeMenuTree);
		buttonMenuCredits.addEventListener_SetAsActiveElement(treeMenuTree);
		buttonMenuExit.addEventListener_SetAsActiveElement(treeMenuTree);
		
		
		treeMenuTree.AddChildElement(buttonMenuStartNewGame);
		treeMenuTree.AddChildElement(buttonMenuResumeGame);
		treeMenuTree.AddChildElement(buttonMenuSettings);
		treeMenuTree.AddChildElement(buttonMenuHelp);
		treeMenuTree.AddChildElement(buttonMenuCredits);
		treeMenuTree.AddChildElement(buttonMenuExit);

		
		//


		//menu level 2

		//buttonMenuStartNewGame

		//buttonMenuResumeGame

		//buttonMenuSettings
		buttonMenuSettingsGameSize = new GameControllerRuler(buttonMenuSettings, GLESHandler.texIDButtonArrowPlane,  new vector2d(buttonMenuStartNewGameLocation), (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, 150, r);
		buttonMenuSettingsGameSize.addEventListener_SetAsActiveElement(treeMenuTree);
		
		buttonMenuSettingsSoundVolume = new GameControllerRuler(buttonMenuSettings, GLESHandler.texIDButtonArrowPlane, new vector2d(buttonMenuResumeGameLocation), (float)Math.PI, true, Color.YELLOW, Color.DKGRAY, 0, 150, r);
		buttonMenuSettingsSoundVolume.addEventListener_SetAsActiveElement(treeMenuTree);
		
		
		buttonMenuSettings.AddChildElement(buttonMenuSettingsGameSize);
		buttonMenuSettings.AddChildElement(buttonMenuSettingsSoundVolume);
		
		//buttonMenuHelp

		//buttonMenuCredits

		//buttonMenuExit

		//






		//set controllers event handlers
		rulerFireStrength.addEventListenerReleaseButton(new IEventListener_fireRuler(game));

		buttonTableRectanlge.addEventListenerPressingButton(new IEventListener_buttonTableRectangle(game));

		treeMenuTree.addEventListenerReleaseButton(new IEventListener_mainMenuButton(game));

		//buttonRotateSlowLeft.addEventListenerPressingButton(new IEventListener_buttonRotateSlowLeftButton(game));

		//buttonRotateStrongLeft.addEventListenerPressingButton(new IEventListener_buttonRotateFastLeftButton(game));
		//buttonRotateStrongLeft.addEventListenerPressButton(new IEventListener_buttonRotateFastLeftButton(game));


		//buttonMenuResumeGame.addEventListenerReleaseButton(new IEventListener_menuButttonResumeGame(game));
		//buttonMenuSettings.addEventListenerReleaseButton(new IEventListener_menuButttonSettings(game));
		//buttonMenuHelp.addEventListenerReleaseButton(new IEventListener_menuButttonHelp(game));
		//buttonMenuCredits.addEventListenerReleaseButton(new IEventListener_menuButttonCredits(game));
		buttonMenuExit.addEventListenerReleaseButton(new IEventListener_menuButttonExit(game));

		//



		//create controller group layers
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
		menuControllers.add(treeMenuTree);


		mainController = new Vector<GameController>();
		mainController.add(buttonMainMenuButton);
		

	}


	public void controllerTouchInput(MotionEvent e, vector2d lastTouchRealPoint, ShnoodIGame game) {

		//this.lastTouchRealPoint = lastTouchRealPoint;

		buttonMainMenuButton.touchInput(e, lastTouchRealPoint);
		
		if (game.gameState == GameState.Menu)
		{
			treeMenuTree.touchInput(e, lastTouchRealPoint);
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
		//since no delegate in java thus each control should be respond togather here.

		//respond to ui button presses, given in the activity touch  listener
		if (buttonRotateSlowLeft.IsPressed) game.rotatePickReleaseLeft(Constants.rotateAngleSlow);
		if (buttonRotateMediumLeft.IsPressed) game.rotatePickReleaseLeft(Constants.rotateAngleMedium);
		if (buttonRotateStrongLeft.IsPressed) game.rotatePickReleaseLeft(Constants.rotateAngleFast);
		if (buttonRotateStrongRight.IsPressed)  game.rotatePickReleaseRight(Constants.rotateAngleFast);
		if (buttonRotateMediumRight.IsPressed) game.rotatePickReleaseRight(Constants.rotateAngleMedium);
		if (buttonRotateSlowRight.IsPressed) game.rotatePickReleaseRight(Constants.rotateAngleSlow);

	}



}

class IEventListener_fireRuler implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton
{
	ShnoodIGame gameContextObject;


	public IEventListener_fireRuler(ShnoodIGame gameContextObject)
	{
		this.gameContextObject = gameContextObject;
	}


	public void handlePressButton(EventObject e) {

	}

	public void handlePressingButton(EventObject e) {

	}

	public void handleReleaseButton(EventObject e) 
	{
		GameControllerRuler cont = (GameControllerRuler)((EventClassGameController)e).controller;
		gameContextObject.FireCue(cont.Position);
		cont.resetRuler();
	}

}



class IEventListener_mainMenuButton implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton
{
	ShnoodIGame gameContextObject;

	public IEventListener_mainMenuButton(ShnoodIGame gameContextObject)
	{
		this.gameContextObject = gameContextObject;
	}

	public void handlePressButton(EventObject e) {

	}

	public void handlePressingButton(EventObject e) {

	}

	public void handleReleaseButton(EventObject e) {
		if (gameContextObject.gameState != GameState.Menu) gameContextObject.gameState = GameState.Menu;
		else gameContextObject.gameState = GameState.WaitForPlayerInput;
	}

}



class IEventListener_buttonRotateSlowLeftButton implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton
{
	ShnoodIGame gameContextObject;

	public IEventListener_buttonRotateSlowLeftButton(ShnoodIGame gameContextObject)
	{
		this.gameContextObject = gameContextObject;
	}


	public void handlePressButton(EventObject e) {

	}

	public void handlePressingButton(EventObject e) {
		gameContextObject.rotatePickReleaseLeft(Constants.rotateAngleSlow);
	}

	public void handleReleaseButton(EventObject e) {

	}


}


class IEventListener_buttonRotateFastLeftButton implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton
{
	ShnoodIGame gameContextObject;

	public IEventListener_buttonRotateFastLeftButton(ShnoodIGame gameContextObject)
	{
		this.gameContextObject = gameContextObject;
	}


	public void handlePressButton(EventObject e) {
		gameContextObject.rotatePickReleaseLeft(Constants.rotateAngleFast);
	}

	public void handlePressingButton(EventObject e) {
		gameContextObject.rotatePickReleaseLeft(Constants.rotateAngleFast);
	}

	public void handleReleaseButton(EventObject e) {

	}


}

class IEventListener_buttonTableRectangle implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton
{
	ShnoodIGame gameContextObject;

	public IEventListener_buttonTableRectangle(ShnoodIGame gameContextObject)
	{
		this.gameContextObject = gameContextObject;
	}


	public void handlePressButton(EventObject e) {

	}

	public void handlePressingButton(EventObject e) {
		gameContextObject.pick = new vector2d();
		gameContextObject.release = vector2d.Sub( (((EventClassGameController)e).controller).lastTouchPointAtNormalAxisAlign, gameContextObject.balls.get(0).Location).Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength);
	}

	public void handleReleaseButton(EventObject e) {

	}


}



class IEventListener_menuRootButton implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton          
{                           
	ShnoodIGame gameContextObject;                                                                                                            

	public IEventListener_menuRootButton(ShnoodIGame gameContextObject)                                                                       
	{                                                                                                                                         
		this.gameContextObject = gameContextObject;                                                                     
	}                                                                                                                                         

	public void handlePressButton(EventObject e) {                                                                                            

	}                                                                                                                                         

	public void handlePressingButton(EventObject e) {                                                                                         

	}                                                                                                                                         

	public void handleReleaseButton(EventObject e) {      
		if (gameContextObject.gameState != GameState.Menu)
		{
			gameContextObject.gameState = GameState.Menu;
		}
		else
		{
			gameContextObject.gameState =  GameState.WaitForPlayerInput;
		} 
	}                                                                                                                                         

}                                                                                                                                            



class IEventListener_menuButtonStartNewGame implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton          
{                                                                                                                                            
	public IEventListener_menuButtonStartNewGame()                                                                       
	{                                                                                                                                         

	}                                                                                                                                         

	public void handlePressButton(EventObject e) {                                                                                            

	}                                                                                                                                         

	public void handlePressingButton(EventObject e) {                                                                                         

	}                                                                                                                                         

	public void handleReleaseButton(EventObject e) {      
		((EventClassGameController)e).controller.SetThisAsActive();                                                                                                                           
	}                                                                                                                                         

}                                                                                                                                            




class IEventListener_menuButttonResumeGame implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton          
{                                                                                                                                            
	ShnoodIGame gameContextObject;                                                                                                            

	public IEventListener_menuButttonResumeGame(ShnoodIGame gameContextObject)                                                                       
	{                                                                                                                                         
		this.gameContextObject = gameContextObject;                                                                                           
	}                                                                                                                                         

	public void handlePressButton(EventObject e) {                                                                                            

	}                                                                                                                                         

	public void handlePressingButton(EventObject e) {                                                                                         

	}                                                                                                                                         

	public void handleReleaseButton(EventObject e) {                                                                                          
		gameContextObject.gameState = GameState.WaitForPlayerInput;                                                                                                                    
	}                                                                                                                                         

}                                                                                                                                            


class IEventListener_menuButttonSettings implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton          
{                                                                                                                                            
	ShnoodIGame gameContextObject;                                                                                                            

	public IEventListener_menuButttonSettings(ShnoodIGame gameContextObject)                                                                       
	{                                                                                                                                         
		this.gameContextObject = gameContextObject;                                                                                           
	}                                                                                                                                         

	public void handlePressButton(EventObject e) {                                                                                            

	}                                                                                                                                         

	public void handlePressingButton(EventObject e) {                                                                                         

	}                                                                                                                                         

	public void handleReleaseButton(EventObject e) {                                                                                          
		gameContextObject.gameState = GameState.WaitForPlayerInput;                                                                                                               
	}                                                                                                                                         

}                                                                                                                                            


class IEventListener_menuButttonHelp implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton          
{                                                                                                                                            
	ShnoodIGame gameContextObject;                                                                                                            

	public IEventListener_menuButttonHelp(ShnoodIGame gameContextObject)                                                                       
	{                                                                                                                                         
		this.gameContextObject = gameContextObject;                                                                                           
	}                                                                                                                                         

	public void handlePressButton(EventObject e) {                                                                                            

	}                                                                                                                                         

	public void handlePressingButton(EventObject e) {                                                                                         

	}                                                                                                                                         

	public void handleReleaseButton(EventObject e) {                                                                                          
		gameContextObject.gameState = GameState.WaitForPlayerInput;                                                                                                                                     
	}                                                                                                                                         

}                                                                                                                                            


class IEventListener_menuButttonCredits implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton          
{                                                                                                                                            
	ShnoodIGame gameContextObject;                                                                                                            

	public IEventListener_menuButttonCredits(ShnoodIGame gameContextObject)                                                                       
	{                                                                                                                                         
		this.gameContextObject = gameContextObject;                                                                                           
	}                                                                                                                                         

	public void handlePressButton(EventObject e) {                                                                                            

	}                                                                                                                                         

	public void handlePressingButton(EventObject e) {                                                                                         

	}                                                                                                                                         

	public void handleReleaseButton(EventObject e) {                                                                                          
		gameContextObject.gameState = GameState.WaitForPlayerInput;                                                                                                                                   
	}                                                                                                                                         

}                                                                                                                                            


class IEventListener_menuButttonExit implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton          
{                                                                                                                                            
	ShnoodIGame gameContextObject;                                                                                                            

	public IEventListener_menuButttonExit(ShnoodIGame gameContextObject)                                                                       
	{                                                                                                                                         
		this.gameContextObject = gameContextObject;                                                                                           
	}                                                                                                                                         

	public void handlePressButton(EventObject e) {                                                                                            

	}                                                                                                                                         

	public void handlePressingButton(EventObject e) {                                                                                         

	}                                                                                                                                         

	public void handleReleaseButton(EventObject e) {                                                                                          
		gameContextObject.gameState = GameState.WaitForPlayerInput;                                                                                                                                  
	}                                                                                                                                         

}                                                                                                                                            


