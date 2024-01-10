package shnoodI.PresentationLogic.UIElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Constants.Variables;
import shnoodI.Common.GameObjects.Ball;
import shnoodI.Common.GameObjects.Player;
import shnoodI.Common.GameObjects.Pot;
import shnoodI.Common.GameObjects.Wall;
import shnoodI.Common.Geometry.Vector2d;
import shnoodI.Common.ReturnObjects.CollisionBallToBallReaction;
import shnoodI.Common.ReturnObjects.CollisionTimeAndIndex;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Logic.ShnoodIPhysics;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import android.graphics.Color;

public class GameDrawer extends UILayer{

	public ShnoodIGame gameContextObject;
	public Vector2d surfaceSizeContextObject;

	public GameDrawer(UILayer parentController, Vector2d Location, float Direction, ShnoodIGame game, Vector2d surfaceSize)
	{
		super(parentController, Location, Direction);
		this.gameContextObject = game;
		this.surfaceSizeContextObject = surfaceSize;
	}


	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler)  { }






	// common drawing functions

	protected void DrawGameBackgroundImage(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		GLESHandler.drawGLESQuad(gl, (int)this.surfaceSizeContextObject.X / 2f, (int)this.surfaceSizeContextObject.Y / 2f, (int)this.surfaceSizeContextObject.X, (int)this.surfaceSizeContextObject.Y, 0f, Color.WHITE, GLESHandler.texIDGameLayout);		
	}


	protected void DrawGameMenu(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) 
	{
		GLESHandler.drawGLESQuad(gl, (int)this.surfaceSizeContextObject.X / 2f, (int)this.surfaceSizeContextObject.Y / 2f, (int)this.surfaceSizeContextObject.X, (int)this.surfaceSizeContextObject.Y, 0f, Color.WHITE, GLESHandler.texIDILoveYouShani);		
	}

	protected void DrawGameScoreBoard(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw score board old
		Player[] players = game.turnQueue.getPlayersAsArray();


		for (int i = 0; i < players.length; i++) {

			String scoreText = players[i].getPlayerScoreText();
			int x = (int)(this.surfaceSizeContextObject.X / (players.length + 1) * ( i+1 )) - GLESHandler.font.GetTextLength(scoreText) / 2;
			int y = (int)this.surfaceSizeContextObject.Y - GLESHandler.font.GetTextHeight();
			GLESHandler.drawGLESText(gl, x, y, scoreText, 1.0f, players[i].Color);
		}


		//		if (players.length == 2)
		//		{
		//			String player1ScoreText = "--<(" + players[0].getPlayerScoreText() + ")>-- ";
		//			int x1 = (int)this.surfaceSizeContextObject.X / 3 - GLESHandler.font.GetTextLength(player1ScoreText) / 2;
		//			int y1 = (int)this.surfaceSizeContextObject.Y - GLESHandler.font.GetTextHeight();
		//			GLESHandler.drawGLESText(gl, x1, y1, player1ScoreText, 1.0f, players[0].Color);
		//
		//			String player2ScoreText = players[1].getPlayerScoreText();
		//			int x2 = (int)this.surfaceSizeContextObject.X / 3 * 2 - GLESHandler.font.GetTextLength(player2ScoreText) / 2;
		//			int y2 = (int)this.surfaceSizeContextObject.Y - GLESHandler.font.GetTextHeight();
		//			GLESHandler.drawGLESText(gl, x2, y2, player2ScoreText, 1.0f, players[1].Color);
		//		}
		//		else if (players.length == 1)
		//		{
		//			String player1ScoreText = "--<(" + players[0].getPlayerScoreText() + ")>-- ";
		//			int x1 = (int)(this.surfaceSizeContextObject.X - GLESHandler.font.GetTextLength(player1ScoreText)) / 2;
		//			int y1 = (int)this.surfaceSizeContextObject.Y - GLESHandler.font.GetTextHeight();
		//			GLESHandler.drawGLESText(gl, x1, y1, player1ScoreText, 1.0f, players[0].Color);
		//		}

	}

	protected void DrawGameEndResultText(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		if (game.turnQueue.Count() == 2)
		{
			//draw winner text
			Player winner = game.turnQueue.GetWinner();
			String text = winner.Name + " wins the game!";
			float scale = 2f;
			GLESHandler.drawGLESText(gl, (int)(((int)this.surfaceSizeContextObject.X - (int)(GLESHandler.font.GetTextLength(text) * scale)) / 2), (int)(((int)this.surfaceSizeContextObject.Y - (int)(GLESHandler.font.GetTextHeight() * scale)) / 2), text, scale , Color.YELLOW);
		}
		else if (game.turnQueue.Count() == 1)
		{
			//draw winner text
			int Score =  game.turnQueue.Current().Score;

			String text = "Nice! You've earned " + Score + " points.";
			float scale = 1.5f;
			GLESHandler.drawGLESText(gl, (int)(((int)this.surfaceSizeContextObject.X - (int)(GLESHandler.font.GetTextLength(text) * scale)) / 2), (int)(((int)this.surfaceSizeContextObject.Y - (int)(GLESHandler.font.GetTextHeight() * scale)) / 2) , text, scale, Color.YELLOW);

		}

	}

	protected void DrawShaniText(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {

		//draw image
		GLESHandler.drawGLESQuad(gl, (int)this.surfaceSizeContextObject.X / 2f, (int)this.surfaceSizeContextObject.Y / 2f, 0f, Color.WHITE, (int)this.surfaceSizeContextObject.X, (int)this.surfaceSizeContextObject.Y, GLESHandler.texIDILoveYouShani);

		//draw shani's text
		String text = "<I Love You Shani>";
		GLESHandler.drawGLESText(gl, (int)this.surfaceSizeContextObject.X - GLESHandler.font.GetTextLength(text), 3, text, 1.0f, Color.RED);
	}

	protected void DrawGameUserInteractionResult(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw user interaction result

		float width = 2f;

		Vector2d pickRelease = Vector2d.Sub(game.release, game.pick);
		if (pickRelease.Length() > Variables.EPSILON)
		{
			int cuePredColor = Color.argb(127, 255, 255, 255);

			//draw user PickRelease vector
			//DrawGLESLine(gl, vector2dStatic.Add(bd.get(0).Location,tableLoc), vector2dStatic.Add(pickRelease, bd.get(0).Location).Add(tableLoc), Color.WHITE);
			GLESHandler.drawGLESArrowUsingLine(gl, game.table.balls.get(0).Location, new Vector2d(pickRelease).Normal().Scale(shnoodI.Common.Constants.Variables.cueSpeedHintLength).Add(game.table.balls.get(0).Location), width, cuePredColor, 0.2f, true, Math.PI / 8.0);

			//draw predicting hit
			Vector2d cueSpeedTemp = new Vector2d(game.table.balls.get(0).Speed);
			game.table.balls.get(0).Speed = pickRelease;


			CollisionTimeAndIndex colWithBall = ShnoodIPhysics.GetClosestBallIndexAndTTC(game.table.balls.get(0), game.table.balls);
			CollisionTimeAndIndex colBnW = ShnoodIPhysics.GetClosestWallIndexAndTTC(game.table.balls.get(0), game.table.walls);
			CollisionTimeAndIndex colBnWT = ShnoodIPhysics.GetClosestWallTipIndexAndTTC(game.table.balls.get(0), game.table.walls);

			double tt = Math.min(Math.min(colWithBall.TTC, colBnW.TTC), colBnWT.TTC);


			Vector2d cuePredictedPosition = Vector2d.Add(game.table.balls.get(0).Location, Vector2d.Scale(pickRelease, tt));

			if (tt == colWithBall.TTC && tt != Integer.MAX_VALUE)
			{

				//creating virtual cue ball for the prediction
				Ball bb1 = new Ball(game.table.balls.get(0)); bb1.Location = cuePredictedPosition;
				Ball bb2 = game.table.balls.get(colWithBall.CollideWith);

				//
				//hit with ball Collision reaction
				CollisionBallToBallReaction ColBtBR = ShnoodIPhysics.CollisionWithBallReaction(bb1, bb2);
				//

				//draw the predicted cue position at hit time
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, cuePredictedPosition, (float)bb1.Radious, cuePredColor, GLESHandler.texIDCirclePlane);
				//- optional- draw a hollow circle on target ball
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, bb2.Location, (float)bb2.Radious, cuePredColor, GLESHandler.texIDCirclePlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, bb1.Location, new Vector2d(bb1.Location).Add(ColBtBR.Ball1SpeedAfter.Normal().Scale(shnoodI.Common.Constants.Variables.cueSpeedHintLength)), width, cuePredColor, 0.2f, true, Math.PI / 8.0);
				//draw the target ball speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, bb2.Location, new Vector2d(bb1.Location).Add(ColBtBR.Ball2SpeedAfter.Normal().Scale(shnoodI.Common.Constants.Variables.cueSpeedHintLength)), width, game.turnQueue.Current().Color, 0.2f, true, Math.PI / 8.0);

			}
			else if (tt == colBnW.TTC && tt != Integer.MAX_VALUE)
			{
				//
				//hit with wall Collision reaction
				Ball bb1 = new Ball(game.table.balls.get(0)); bb1.Location = cuePredictedPosition;
				Wall w = game.table.walls.get(  colBnW.CollideWith);

				//hit with wall coliision reaction
				Vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithWallReaction(bb1, Vector2d.Sub(w.P2, w.P1).Normal());

				//draw the predicted cue position at hit time
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, cuePredictedPosition, (float)game.table.balls.get(0).Radious, cuePredColor, GLESHandler.texIDCirclePlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, bb1.Location, new Vector2d(bb1.Location).Add(cueSpeedAfter.Normal().Scale(shnoodI.Common.Constants.Variables.cueSpeedHintLength)), width, cuePredColor, 0.2f, true, Math.PI / 8.0);

			}
			else if (tt == colBnWT.TTC && tt != Integer.MAX_VALUE)
			{
				//hit with wall Collision reaction
				Ball bb1 = new Ball(game.table.balls.get(0)); bb1.Location = cuePredictedPosition;
				Wall w = game.table.walls.get(colBnWT.CollideWith);
				Vector2d P1Ct = Vector2d.Sub(cuePredictedPosition, w.P1);

				Vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(bb1, P1Ct);

				//draw the predicted cue position at hit time
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, cuePredictedPosition, (float)bb1.Radious, cuePredColor, GLESHandler.texIDCirclePlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, bb1.Location, new Vector2d(bb1.Location).Add(cueSpeedAfter.Normal().Scale(shnoodI.Common.Constants.Variables.cueSpeedHintLength)), width, cuePredColor, 0.2f,  true, Math.PI / 8.0);
			}


			//restore the original speed of the cue ball.
			game.table.balls.get(0).Speed = new Vector2d(cueSpeedTemp);
		}
	}


	//
	protected void DrawGameWalls(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw walls
		for (Integer i = 0; i < game.table.walls.size(); i++)
		{
			Wall w = game.table.walls.get(i);
			//GLESHandler.drawGLESLine_UsingQuadTex(gl, w.P1, w.P2, 1f, w.color);
			GLESHandler.drawGLESArrowUsingLine(gl, w.P1, w.P2,3f, Color.BLUE, 10f, false, 0.5);
		}
	}

	protected void DrawGamePots(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw pots
		for (Integer i = 0; i < game.table.pots.size(); i++)
		{
			Pot p = game.table.pots.get(i);
			GLESHandler.drawGLESCircle_UsingQuadTex(gl, p.Location,(float)p.Radious, p.Color, GLESHandler.texIDCirclePlane);
		}
	}

	protected void DrawGameBalls(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw balls
		for (Integer i = 0; i < game.table.balls.size(); i++)
		{
			Ball b = game.table.balls.get(i);
			GLESHandler.drawGLESCircle_UsingQuadTex(gl, b.Location, (float)b.Radious, b.Color, GLESHandler.texIDCirclePlane);
		}
	}

	protected void DrawGameBallsPoints(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw balls
		for (Integer i = 0; i < game.table.balls.size(); i++)
		{
			Ball b = game.table.balls.get(i);

			String ballHealth = String.valueOf(b.Health);
			float scale = (float)(1.5 * b.Radious) / (float)GLESHandler.font.GetTextHeight();
			int x = (int)(b.Location.X - (float)GLESHandler.font.GetTextLength(ballHealth)  * scale / 2.f);
			int y = (int)(b.Location.Y - (float)GLESHandler.font.GetTextHeight() * scale / 2.f);

			GLESHandler.drawGLESText(gl, x, y, ballHealth, scale, Color.WHITE);
		}
	}
	//

}
