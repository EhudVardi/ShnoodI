package shnoodI.PresentationLogic;

import java.util.List;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Ball;
import shnoodI.Common.CollisionBallToBallReaction;
import shnoodI.Common.CollisionTimeAndIndex;
import shnoodI.Common.Constants;
import shnoodI.Common.GameState;
import shnoodI.Common.IDrawMyself;
import shnoodI.Common.Player;
import shnoodI.Common.Pot;
import shnoodI.Common.ShnoodiOptions;
import shnoodI.Common.Wall;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Logic.ShnoodIPhysics;
import android.content.Context;
import android.graphics.Color;

public 	class ShnoodiRenderer{

	public ShnoodIHandlerGLES GLESHandler;

	int backgroundColor = Color.rgb(8, 130, 55);
	public vector2d SurfaceSize;


	public ShnoodiRenderer(GL10 gl, Context context, float width, float height)
	{
		GLESHandler = new ShnoodIHandlerGLES(gl, context);
		SurfaceSize = new vector2d(width, height);
	}



	public void drawGLMain(GL10 gl, ShnoodIGame game, ShnoodiOptions mOptions, Vector<IDrawMyself> gameControllers) {

		GLESHandler.frameInit(gl, backgroundColor);


		switch (game.gameState)
		{
		case Stop:
		case Menu:
			DrawGameMenu(gl, GLESHandler, game);

			break;
		case Initialize:

			break;
		case Start:
		case WaitForPlayerInput:
		case RunTurn:
		case End:
		{
			DrawGameBackgroundImage(gl, GLESHandler);

			//DrawGamePots(gl, game.pots);
			DrawGameWalls(gl, GLESHandler, game);


			DrawGameBalls(gl, GLESHandler, game);
			if (mOptions.ShowBallPoints) DrawGameBallsPoints(gl, GLESHandler, game);


			DrawGameScoreBoard(gl, GLESHandler, game);
			DrawGameUIControllers(gl, GLESHandler, gameControllers);



			if (game.gameState == GameState.WaitForPlayerInput)  DrawGameUserInteractionResult(gl, GLESHandler, game);

			if (game.gameState == GameState.End) DrawGameEndResultText(gl, GLESHandler, game); 
		}


		break;

		default:
			break;
		}



	}



	protected void DrawGameUIControllers(GL10 gl, ShnoodIHandlerGLES GLESHandler, List<IDrawMyself> gameControllers) {
		//draw game controllers
		for (IDrawMyself gameController : gameControllers) {
			gameController.draw(gl, GLESHandler);
		}
	}

	
	
	protected void DrawGameBackgroundImage(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		GLESHandler.drawGLESQuad(gl, (int)this.SurfaceSize.X / 2f, (int)this.SurfaceSize.Y / 2f, 0f, Color.WHITE, (int)this.SurfaceSize.X, (int)this.SurfaceSize.Y, GLESHandler.texIDGameLayout);
	}


	protected void DrawGameMenu(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) 
	{
		DrawShaniText(gl, GLESHandler, game);
	}

	protected void DrawGameScoreBoard(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw score board old
		Player[] players = game.turnQueue.getPlayersAsArray();

		if (players.length == 2)
		{
			String player1ScoreText = "--<(" + players[0].getPlayerScoreText() + ")>-- ";
			int x1 = (int)this.SurfaceSize.X / 3 - GLESHandler.font.GetTextLength(player1ScoreText);
			int y1 = (int)this.SurfaceSize.Y - GLESHandler.font.GetTextHeight();
			GLESHandler.drawGLESText(gl, player1ScoreText, 1.0f, x1, y1, players[0].Color);

			String player2ScoreText = players[1].getPlayerScoreText();
			int x2 = (int)this.SurfaceSize.X / 3 * 2 - GLESHandler.font.GetTextLength(player2ScoreText);
			int y2 = (int)this.SurfaceSize.Y - GLESHandler.font.GetTextHeight();
			GLESHandler.drawGLESText(gl, player2ScoreText, 1.0f, x2, y2, players[1].Color);
		}
		else if (players.length == 1)
		{
			String player1ScoreText = "--<(" + players[0].getPlayerScoreText() + ")>-- ";
			int x1 = (int)(this.SurfaceSize.X  - GLESHandler.font.GetTextLength(player1ScoreText)) / 2;
			int y1 = (int)this.SurfaceSize.Y - GLESHandler.font.GetTextHeight();
			GLESHandler.drawGLESText(gl, player1ScoreText, 1.0f, x1, y1, players[0].Color);
		}

	}

	protected void DrawGameEndResultText(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		if (game.turnQueue.Count() == 2)
		{
			//draw winner text
			Player winner = game.turnQueue.GetWinner();
			String text = winner.Name + " wins the game!";
			float scale = 2f;
			GLESHandler.drawGLESText(gl, text, scale, (int)(((int)this.SurfaceSize.X - (int)(GLESHandler.font.GetTextLength(text) * scale)) / 2), (int)(((int)this.SurfaceSize.Y - (int)(GLESHandler.font.GetTextHeight() * scale)) / 2) , Color.YELLOW);
		}
		else if (game.turnQueue.Count() == 1)
		{
			//draw winner text
			int Score =  game.turnQueue.Current().Score;
			
			String text = "Nice! You've earned " + Score + " points.";
			float scale = 1.5f;
			GLESHandler.drawGLESText(gl, text, scale, (int)(((int)this.SurfaceSize.X - (int)(GLESHandler.font.GetTextLength(text) * scale)) / 2), (int)(((int)this.SurfaceSize.Y - (int)(GLESHandler.font.GetTextHeight() * scale)) / 2) , Color.YELLOW);
		
		}
		
	}

	protected void DrawShaniText(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {

		//draw image
		GLESHandler.drawGLESQuad(gl, (int)this.SurfaceSize.X / 2f, (int)this.SurfaceSize.Y / 2f, 0f, Color.WHITE, (int)this.SurfaceSize.X, (int)this.SurfaceSize.Y, GLESHandler.texIDILoveYouShani);

		//draw shani's text
		String text = "<I Love You Shani>";
		GLESHandler.drawGLESText(gl, text, 1.0f, (int)this.SurfaceSize.X - GLESHandler.font.GetTextLength(text),  3 , Color.RED);
	}

	protected void DrawGameUserInteractionResult(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw user interaction result

		float width = 2f;

		vector2d pickRelease = vector2d.Sub(game.release, game.pick);
		if (pickRelease.Length() > Constants.EPSILON)
		{
			int cuePredColor = Color.argb(127, 255, 255, 255);

			//draw user PickRelease vector
			//DrawGLESLine(gl, vector2dStatic.Add(bd.get(0).Location,tableLoc), vector2dStatic.Add(pickRelease, bd.get(0).Location).Add(tableLoc), Color.WHITE);
			GLESHandler.drawGLESArrowUsingLine(gl, game.balls.get(0).Location, new vector2d(pickRelease).Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength).Add(game.balls.get(0).Location), width, cuePredColor, 0.2f, true, Math.PI / 8.0);

			//draw predicting hit
			vector2d cueSpeedTemp = new vector2d(game.balls.get(0).Speed);
			game.balls.get(0).Speed = pickRelease;


			CollisionTimeAndIndex colWithBall = ShnoodIPhysics.GetClosestBallIndexAndTTC(game.balls.get(0), game.balls);
			CollisionTimeAndIndex colBnW = ShnoodIPhysics.GetClosestWallIndexAndTTC(game.balls.get(0), game.walls);
			CollisionTimeAndIndex colBnWT = ShnoodIPhysics.GetClosestWallTipIndexAndTTC(game.balls.get(0), game.walls);

			double tt = Math.min(Math.min(colWithBall.TTC, colBnW.TTC), colBnWT.TTC);


			vector2d cuePredictedPosition = vector2d.Add(game.balls.get(0).Location, vector2d.Scale(pickRelease, tt));

			if (tt == colWithBall.TTC && tt != Integer.MAX_VALUE)
			{

				//creating virtual cue ball for the prediction
				Ball bb1 = new Ball(game.balls.get(0)); bb1.Location = cuePredictedPosition;
				Ball bb2 = game.balls.get(colWithBall.CollideWith);

				//
				//hit with ball Collision reaction
				CollisionBallToBallReaction ColBtBR = ShnoodIPhysics.CollisionWithBallReaction(bb1, bb2);
				//

				//draw the predicted cue position at hit time
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, cuePredictedPosition, (float)bb1.Radious, cuePredColor, GLESHandler.texIDBallPlane);
				//- optional- draw a hollow circle on target ball
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, bb2.Location, (float)bb2.Radious, cuePredColor, GLESHandler.texIDBallPlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, bb1.Location, new vector2d(bb1.Location).Add(ColBtBR.Ball1SpeedAfter.Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength)), width, cuePredColor, 0.2f, true, Math.PI / 8.0);
				//draw the target ball speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, bb2.Location, new vector2d(bb1.Location).Add(ColBtBR.Ball2SpeedAfter.Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength)), width, game.turnQueue.Current().Color, 0.2f, true, Math.PI / 8.0);

			}
			else if (tt == colBnW.TTC && tt != Integer.MAX_VALUE)
			{
				//
				//hit with wall Collision reaction
				Ball bb1 = new Ball(game.balls.get(0)); bb1.Location = cuePredictedPosition;
				Wall w = game.walls.get(  colBnW.CollideWith);

				//hit with wall coliision reaction
				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithWallReaction(bb1, vector2d.Sub(w.P2, w.P1).Normal());

				//draw the predicted cue position at hit time
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, cuePredictedPosition, (float)game.balls.get(0).Radious, cuePredColor, GLESHandler.texIDBallPlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, bb1.Location, new vector2d(bb1.Location).Add(cueSpeedAfter.Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength)), width, cuePredColor, 0.2f, true, Math.PI / 8.0);

			}
			else if (tt == colBnWT.TTC && tt != Integer.MAX_VALUE)
			{
				//hit with wall Collision reaction
				Ball bb1 = new Ball(game.balls.get(0)); bb1.Location = cuePredictedPosition;
				Wall w = game.walls.get(colBnWT.CollideWith);
				vector2d P1Ct = vector2d.Sub(cuePredictedPosition, w.P1);

				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(bb1, P1Ct);

				//draw the predicted cue position at hit time
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, cuePredictedPosition, (float)bb1.Radious, cuePredColor, GLESHandler.texIDBallPlane);

				//draw the cue speed after predicted hit
				GLESHandler.drawGLESArrowUsingLine(gl, bb1.Location, new vector2d(bb1.Location).Add(cueSpeedAfter.Normal().Scale(shnoodI.Common.Constants.cueSpeedHintLength)), width, cuePredColor, 0.2f,  true, Math.PI / 8.0);
			}


			//restore the original speed of the cue ball.
			game.balls.get(0).Speed = new vector2d(cueSpeedTemp);
		}
	}

	protected void DrawGameWalls(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw walls
		for (Integer i = 0; i < game.walls.size(); i++)
		{
			Wall w = game.walls.get(i);
			//GLESHandler.drawGLESLine_UsingQuadTex(gl, w.P1, w.P2, 1f, w.color);
			//GLESHandler.drawGLESArrowUsingLine(gl, w.P1, w.P2,3f, Color.BLUE, 10f, false, 0.5);
		}
	}

	protected void DrawGamePots(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw pots
		for (Integer i = 0; i < game.pots.size(); i++)
		{
			Pot p = game.pots.get(i);
			GLESHandler.drawGLESCircle_UsingQuadTex(gl, p.Location,(float)p.Radious, p.Color, GLESHandler.texIDBallPlane);
		}
	}

	protected void DrawGameBalls(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw balls
		for (Integer i = 0; i < game.balls.size(); i++)
		{
			Ball b = game.balls.get(i);
			GLESHandler.drawGLESCircle_UsingQuadTex(gl, b.Location, (float)b.Radious, b.Color, GLESHandler.texIDBallPlane);
		}
	}

	protected void DrawGameBallsPoints(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw balls
		for (Integer i = 0; i < game.balls.size(); i++)
		{
			Ball b = game.balls.get(i);

			String ballHealth = String.valueOf(b.Health);
			float scale = (float)(1.5 * b.Radious) / (float)GLESHandler.font.GetTextHeight();
			int x = (int)(b.Location.X - (float)GLESHandler.font.GetTextLength(ballHealth)  * scale / 2.f);
			int y = (int)(b.Location.Y - (float)GLESHandler.font.GetTextHeight() * scale / 2.f);

			GLESHandler.drawGLESText(gl, ballHealth, scale, x, y, Color.WHITE);
		}
	}

}