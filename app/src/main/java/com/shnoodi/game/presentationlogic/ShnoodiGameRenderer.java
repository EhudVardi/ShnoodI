package com.shnoodi.game.presentationlogic;

import java.util.EventObject;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.common.constants.Values;
import com.shnoodi.game.common.events.IEventListenerDraw;
import com.shnoodi.game.common.gameobjects.Ball;
import com.shnoodi.game.common.gameobjects.Player;
import com.shnoodi.game.common.gameobjects.Pot;
import com.shnoodi.game.common.gameobjects.Wall;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.common.returnobjects.CollisionBallToBallReaction;
import com.shnoodi.game.common.returnobjects.CollisionTimeAndIndex;
import com.shnoodi.game.logic.ShnoodIGame;
import com.shnoodi.game.logic.ShnoodIPhysics;
import com.shnoodi.game.presentationlogic.gles.ShnoodIHandlerGLES;
import com.shnoodi.game.presentationlogic.uielements.GameDrawer;
import com.shnoodi.game.presentationlogic.uielements.UILayer;
import android.content.Context;
import android.graphics.Color;

public class ShnoodiGameRenderer {

	public ShnoodIHandlerGLES GLESHandler;
	public Vector2d SurfaceSize;

	private ShnoodIGame game;
	
	private UILayer layerMainButton;

	private UILayer layerMenuTree;
	private UILayer layerMenuBackground;

	private UILayer layerWaitForPlayerInput;
	private UILayer layerRunTurn;
	private UILayer layerEnd;

	public ShnoodiGameRenderer(GL10 gl, Context context, float width,
			float height, ShnoodIGame game) {
		GLESHandler = new ShnoodIHandlerGLES(gl, context);
		SurfaceSize = new Vector2d(width, height);
		this.game = game;
		createLayers();
	}

	private void createLayers() {

		// drawers
		GameDrawer drawerBackgroundImage = new GameDrawer(null, SurfaceSize, 0);
		drawerBackgroundImage.addEventListenerDraw(new IEventListenerDraw() {
			public void handleDraw(EventObject e, GL10 gl) {
				GLESHandler.drawGLESQuad(gl, (int)SurfaceSize.X / 2f, (int)SurfaceSize.Y / 2f, (int)SurfaceSize.X, (int)SurfaceSize.Y, 0f, Color.WHITE, GLESHandler.texIDGameLayout);
			}
		});
		GameDrawer drawerTableStaticObjects = new GameDrawer(null, SurfaceSize, 0);
		drawerTableStaticObjects.addEventListenerDraw(new IEventListenerDraw() {
			public void handleDraw(EventObject e, GL10 gl) {

				//draw walls
				for (Integer i = 0; i < game.table.walls.size(); i++)
				{
					Wall w = game.table.walls.get(i);
					GLESHandler.drawGLESArrow_UsingLine(gl, w.P1, w.P2,3f, Color.BLUE, 10f, false, 0.5);
				}
				//draw pots
				for (Integer i = 0; i < game.table.pots.size(); i++)
				{
					Pot p = game.table.pots.get(i);
					GLESHandler.drawGLESCircle_UsingQuadTex(gl, p.Location,(float)p.Radious, p.Color, GLESHandler.texIDCirclePlane);
				}
			}
		});
		GameDrawer drawerTableDynamicObjects = new GameDrawer(null, SurfaceSize, 0);
		drawerTableDynamicObjects.addEventListenerDraw(new IEventListenerDraw() {
			public void handleDraw(EventObject e, GL10 gl) {
				//draw balls
				for (Integer i = 0; i < game.table.balls.size(); i++)
				{
					Ball b = game.table.balls.get(i);
					GLESHandler.drawGLESCircle_UsingQuadTex(gl, b.Location, (float)b.Radious, b.Color, GLESHandler.texIDCirclePlane);
				}
				//draw balls
				for (Integer i = 0; i < game.table.balls.size(); i++)
				{
					Ball b = game.table.balls.get(i);
					GLESHandler.drawGLESCircle_UsingQuadTex(gl, b.Location,  (float)b.Radious * Math.min((float)Values.initialHealthPointsPerBall * 0.7f, Math.max((float)Values.initialHealthPointsPerBall * 0.1f, (float)b.Health)) / (float)com.shnoodi.game.common.constants.Values.initialHealthPointsPerBall, Color.WHITE, GLESHandler.texIDCirclePlane);
				}
			}
		});
		GameDrawer drawerInteractionResult = new GameDrawer(null, SurfaceSize, 0);
		drawerInteractionResult.addEventListenerDraw(new IEventListenerDraw() {
			public void handleDraw(EventObject e, GL10 gl) {
				//draw user interaction result
				Vector2d pickRelease = Vector2d.Sub(game.release, game.pick);
				if (pickRelease.Length() > Values.EPSILON)
				{
					Ball cue = game.table.balls.get(0);
					float width = 2f;
					int cuePredColor = Color.argb(127, 255, 255, 255);

					//draw user PickRelease vector
					//GLESHandler.drawGLESArrow_UsingLine(gl, 
					//		cue.Location, 
					//		new Vector2d(pickRelease).Normal().Scale(com.shnoodi.game.common.constants.Values.cueSpeedHintLength).Add(cue.Location), 
					//		width, cuePredColor, 0.2f, true, Math.PI / 8.0);
					GLESHandler.drawGLESLine_UsingQuadTex(gl, 
							cue.Location, 
							new Vector2d(pickRelease).Normal().Scale(com.shnoodi.game.common.constants.Values.cueSpeedHintLength).Add(cue.Location), 
							width, cuePredColor);
					//draw the stick direction
					float stickLength = 2;
					Vector2d p1 = Vector2d.Sub(cue.Location, new Vector2d(pickRelease).Normal().Scale(com.shnoodi.game.common.constants.Values.cueSpeedHintLength * stickLength)); 
					Vector2d p2 = Vector2d.Add(p1, new Vector2d(pickRelease).Normal().Scale(com.shnoodi.game.common.constants.Values.cueSpeedHintLength * stickLength - cue.Radious - 1.0f));
					//GLESHandler.drawGLESLine_UsingQuadTex(gl, p1, p2, width*2, Color.WHITE);
					GLESHandler.drawGLESArrow_UsingLine(gl, p1, p2, width*2, cuePredColor, 0.3f, true, Math.PI / 32.0);

					//draw predicting hit
					Vector2d cueSpeedTemp = new Vector2d(cue.Speed);
					cue.Speed = pickRelease;

					CollisionTimeAndIndex colWithBall = ShnoodIPhysics.GetClosestBallIndexAndTTC(cue, game.table.balls);
					CollisionTimeAndIndex colBnW = ShnoodIPhysics.GetClosestWallIndexAndTTC(cue, game.table.walls);
					CollisionTimeAndIndex colBnWT = ShnoodIPhysics.GetClosestWallTipIndexAndTTC(cue, game.table.walls);
					double tt = Math.min(Math.min(colWithBall.TTC, colBnW.TTC), colBnWT.TTC);

					Vector2d cuePredictedPosition = Vector2d.Add(cue.Location, Vector2d.Scale(pickRelease, tt));

					if (tt == colWithBall.TTC && tt != Integer.MAX_VALUE)
					{
						//creating virtual cue ball for the prediction
						Ball bb1 = new Ball(cue); bb1.Location = cuePredictedPosition;
						Ball bb2 = game.table.balls.get(colWithBall.CollideWith);

						//hit with ball Collision reaction
						CollisionBallToBallReaction ColBtBR = ShnoodIPhysics.CollisionWithBallReaction(bb1, bb2);

						//draw the predicted cue position at hit time
						GLESHandler.drawGLESCircle_UsingQuadTex(gl, cuePredictedPosition, (float)bb1.Radious, cuePredColor, GLESHandler.texIDCirclePlane);
						//- optional- draw a hollow circle on target ball
						GLESHandler.drawGLESCircle_UsingQuadTex(gl, bb2.Location, (float)bb2.Radious, cuePredColor, GLESHandler.texIDCirclePlane);

						//draw the cue speed after predicted hit
						GLESHandler.drawGLESArrow_UsingLine(gl, bb1.Location, new Vector2d(bb1.Location).Add(ColBtBR.Ball1SpeedAfter.Normal().Scale(com.shnoodi.game.common.constants.Values.cueSpeedHintLength)), width, cuePredColor, 0.2f, true, Math.PI / 8.0);
						//draw the target ball speed after predicted hit
						GLESHandler.drawGLESArrow_UsingLine(gl, bb2.Location, new Vector2d(bb1.Location).Add(ColBtBR.Ball2SpeedAfter.Normal().Scale(com.shnoodi.game.common.constants.Values.cueSpeedHintLength)), width, game.turnQueue.Current().Color, 0.2f, true, Math.PI / 8.0);
					}
					else if (tt == colBnW.TTC && tt != Integer.MAX_VALUE)
					{
						//hit with wall Collision reaction
						Ball bb1 = new Ball(cue); bb1.Location = cuePredictedPosition;
						Wall w = game.table.walls.get(  colBnW.CollideWith);

						//hit with wall coliision reaction
						Vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithWallReaction(bb1, Vector2d.Sub(w.P2, w.P1).Normal());

						//draw the predicted cue position at hit time
						GLESHandler.drawGLESCircle_UsingQuadTex(gl, cuePredictedPosition, (float)bb1.Radious, cuePredColor, GLESHandler.texIDCirclePlane);
						//draw the cue speed after predicted hit
						GLESHandler.drawGLESArrow_UsingLine(gl, bb1.Location, new Vector2d(bb1.Location).Add(cueSpeedAfter.Normal().Scale(com.shnoodi.game.common.constants.Values.cueSpeedHintLength)), width, cuePredColor, 0.2f, true, Math.PI / 8.0);
					}
					else if (tt == colBnWT.TTC && tt != Integer.MAX_VALUE)
					{
						//hit with wall Collision reaction
						Ball bb1 = new Ball(cue); bb1.Location = cuePredictedPosition;
						Wall w = game.table.walls.get(colBnWT.CollideWith);
						Vector2d P1Ct = Vector2d.Sub(cuePredictedPosition, w.P1);

						Vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(bb1, P1Ct);

						//draw the predicted cue position at hit time
						GLESHandler.drawGLESCircle_UsingQuadTex(gl, cuePredictedPosition, (float)bb1.Radious, cuePredColor, GLESHandler.texIDCirclePlane);
						//draw the cue speed after predicted hit
						GLESHandler.drawGLESArrow_UsingLine(gl, bb1.Location, new Vector2d(bb1.Location).Add(cueSpeedAfter.Normal().Scale(com.shnoodi.game.common.constants.Values.cueSpeedHintLength)), width, cuePredColor, 0.2f,  true, Math.PI / 8.0);
					}

					//restore the original speed of the cue ball.
					cue.Speed = new Vector2d(cueSpeedTemp);
				}
			}
		});
		GameDrawer drawerScoreBoard = new GameDrawer(null, SurfaceSize, 0);
		drawerScoreBoard.addEventListenerDraw(new IEventListenerDraw() {
			public void handleDraw(EventObject e, GL10 gl) {
				//draw score board old
				Player[] players = game.turnQueue.getPlayersAsArray();

				float ratio = 1.2f;
				for (int i = 0; i < players.length; i++) {
					String scoreText = players[i].getPlayerScoreText();
					int x = (int)(SurfaceSize.X / (players.length + 1) * ( i+1 )) - GLESHandler.font.GetTextLength(scoreText) / 2;
					int y = (int)SurfaceSize.Y - (int)((float)GLESHandler.font.GetTextHeight() * ratio);
					GLESHandler.drawGLESText(gl, x, y, scoreText, ratio, players[i].Color);
				}
			}
		});
		GameDrawer drawerEndGameMessage = new GameDrawer(null, SurfaceSize, 0);
		drawerEndGameMessage.addEventListenerDraw(new IEventListenerDraw() {
			public void handleDraw(EventObject e, GL10 gl) {
				if (game.turnQueue.Count() == 2)
				{
					//draw two players mode winner text
					Player winner = game.turnQueue.GetWinner();
					String text = winner.Name + " wins the game!";
					float scale = 2f;
					GLESHandler.drawGLESText(gl, (int)(((int)SurfaceSize.X - (int)(GLESHandler.font.GetTextLength(text) * scale)) / 2), (int)(((int)SurfaceSize.Y - (int)(GLESHandler.font.GetTextHeight() * scale)) / 2), text, scale , Color.YELLOW);
				}
				else if (game.turnQueue.Count() == 1)
				{
					//draw single player mode winner text
					int Score =  game.turnQueue.Current().Score;
					String text = "Nice! You've earned " + Score + " points.";
					float scale = 1.5f;
					GLESHandler.drawGLESText(gl, (int)(((int)SurfaceSize.X - (int)(GLESHandler.font.GetTextLength(text) * scale)) / 2), (int)(((int)SurfaceSize.Y - (int)(GLESHandler.font.GetTextHeight() * scale)) / 2) , text, scale, Color.YELLOW);
				}
			}
		});
		GameDrawer menuBackground = new GameDrawer(null, SurfaceSize, 0);
		menuBackground.addEventListenerDraw(new IEventListenerDraw() {
			public void handleDraw(EventObject e, GL10 gl) {
				GLESHandler.drawGLESQuad(gl, (int)SurfaceSize.X / 2f, (int)SurfaceSize.Y / 2f, (int)SurfaceSize.X, (int)SurfaceSize.Y, 0f, Color.WHITE, GLESHandler.texIDILoveYouShani);
			}
		});


		// drawer layer combinations

		layerMenuTree = new UILayer(null, null, 0f);

		layerMenuBackground = new UILayer(null, null, 0f);
		layerMenuBackground.AddChildElement(menuBackground);

		layerMainButton = new UILayer(null, null, 0f);

		layerWaitForPlayerInput = new UILayer(null, null, 0f);
		layerWaitForPlayerInput.AddChildElement(drawerBackgroundImage);
		layerWaitForPlayerInput.AddChildElement(drawerTableDynamicObjects);
		layerWaitForPlayerInput.AddChildElement(drawerInteractionResult);
		layerWaitForPlayerInput.AddChildElement(drawerScoreBoard);

		layerRunTurn = new UILayer(null, null, 0f);
		layerRunTurn.AddChildElement(drawerBackgroundImage);
		layerRunTurn.AddChildElement(drawerTableDynamicObjects);
		layerRunTurn.AddChildElement(drawerScoreBoard);

		layerEnd = new UILayer(null, null, 0f);
		layerEnd.AddChildElement(drawerBackgroundImage);
		// layerEnd.AddChildElement(drawerTableStaticObjects);
		layerEnd.AddChildElement(drawerTableDynamicObjects);
		layerEnd.AddChildElement(drawerEndGameMessage);
	}

	public void addControllersToLayers(Vector<UILayer> gameControllers, Vector<UILayer> menuControllers, Vector<UILayer> mainButton) {
		layerWaitForPlayerInput.AddAllChildElements(gameControllers);
		layerRunTurn.AddAllChildElements(gameControllers);
		layerEnd.AddAllChildElements(gameControllers);

		layerMenuTree.AddAllChildElements(menuControllers);

		layerMainButton.AddAllChildElements(mainButton);
	}

	public void renderScene(GL10 gl, ShnoodIGame game) {

		GLESHandler.frameInit(gl);

		switch (game.gameState) {
		case Stop:
			break;

		case Paused:
			layerMenuBackground.draw(gl, GLESHandler);
			layerMenuTree.draw(gl, GLESHandler);
			break;

		case Initialized:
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