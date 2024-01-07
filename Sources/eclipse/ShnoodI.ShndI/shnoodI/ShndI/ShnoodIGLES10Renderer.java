package shnoodI.ShndI;

import codehead.cbfg.*;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.List;
import java.util.Random;
import java.util.Vector;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import org.xml.sax.helpers.ParserFactory;

import shnoodI.Common.Ball;
import shnoodI.Common.Collision;
import shnoodI.Common.CollisionBallToBallReaction;
import shnoodI.Common.CollisionTimeAndIndex;
import shnoodI.Common.Constants;
import shnoodI.Common.ControllerButton;
import shnoodI.Common.ControllerRuler;
import shnoodI.Common.GamePlayerTurn;
import shnoodI.Common.GameState;
import shnoodI.Common.Player;
import shnoodI.Common.Pot;
import shnoodI.Common.Wall;
import shnoodI.Common.vector2d;
import shnoodI.Common.vector2dStatic;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Logic.ShnoodIPhysics;

//import android.R;
import android.R.color;
import android.R.string;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PointF;
import android.opengl.GLSurfaceView;

public class ShnoodIGLES10Renderer implements GLSurfaceView.Renderer {

	private TexFont2 fnt;
	private Context mContext;
	private Quad qd;

	private int texIDBallPlane;
	private int texIDHollowBallPlane;
	private int texIDQuadPlane;
	private int texIDButtonArrowPlane;


	public ShnoodIGame game;
	private double fps = 40;
	long LastRenderTimeStamp = 0;
	Integer mtableColor = Color.rgb(5, 130, 2);

	public int SurfaceWidth;
	public int SurfaceHeight;

	//	buttonRotateStrongLeft
	//	buttonRotateStrongRight
	//	buttonRotateMediumLeft
	//	buttonRotateMediumRight
	//	buttonFireCue
	//  rulerFireStrength	
	public ControllerButton buttonRotateStrongLeft;
	public ControllerButton buttonRotateStrongRight;
	public ControllerButton buttonRotateMediumLeft;
	public ControllerButton buttonRotateMediumRight;
	public ControllerButton buttonFireCue;
	public ControllerRuler rulerFireStrength;

	public ShnoodIGLES10Renderer(Context context)
	{
		mContext = context;
		qd = new Quad();

		//angle = 180.0f;
	}

	public void onSurfaceCreated(GL10 gl, EGLConfig config) 
	{
		gl.glDisable(GL10.GL_DITHER);
		gl.glHint(GL10.GL_PERSPECTIVE_CORRECTION_HINT, GL10.GL_FASTEST);

		gl.glClearColor(.0f, .0f, .0f, 1);
		gl.glShadeModel(GL10.GL_SMOOTH);
		gl.glDisable(GL10.GL_DEPTH_TEST);
		gl.glEnable(GL10.GL_TEXTURE_2D);

		// Create font
		fnt = new TexFont2(mContext,gl);

		// Init RNG
		//rand = new Random();


		// Load font file from Assets
		try
		{
			// Note, this is an 8bit BFF file and will be used as alpha channel only
			fnt.LoadFont("Arial-alpha.bff",gl); 
		} 
		catch (IOException e) 
		{
			e.printStackTrace();
		}

		// Load texture for backgroud quad
		//tex = TextureLoader.loadTexture(gl, mContext, R.drawable.droid);
		//tex = TextureLoader.loadTexture(gl, mContext, R.drawable.ic_launcher);
		//tex = TextureLoader.loadTexture(gl, mContext, R.drawable.ball_fractal);
		texIDBallPlane = TextureLoader.loadTexture(gl, mContext, R.drawable.ball_white_highres_x10);
		texIDQuadPlane = TextureLoader.loadTexture(gl, mContext, R.drawable.background_white);
		texIDButtonArrowPlane = TextureLoader.loadTexture(gl, mContext, R.drawable.button_arrow);
		texIDHollowBallPlane = TextureLoader.loadTexture(gl, mContext, R.drawable.ball_hollow_white_highres_x10);

	}    

	public void onDrawFrame(GL10 gl) 
	{
		Collision currCol = game.DoGameLoop();
		double ttc = currCol.TTC;

		if (ttc < 0)
		{
			//physics error

		}
		//		while(ttc < shnoodI.Common.Constants.EPSILON)
		//		{
		//			ttc = game.DoGameLoop();
		//		}

		if ( (double)(System.nanoTime() - LastRenderTimeStamp) > ttc * (1000000000.0F / fps))
			//if ( (double)(System.nanoTime() - LastRenderTimeStamp)  >  ttc / (fps * shnoodI.Common.Constants.EPSILON) )
			//if (true)
		{
			drawGLMain(gl);
			LastRenderTimeStamp = System.nanoTime();

			//display turn state
			if (game.gameState == GameState.End)
			{
				//declare winner
				Player winner = game.turnQueue.GetWinner();
				game.gameState = GameState.Stop;
			}

		}
		else
		{
			//error
		}


		double rotateAngleSlow = Math.PI / 20000;
		double rotateAngleMedium = Math.PI / 3000;
		double rotateAngleFast = Math.PI / 180;

		if (buttonRotateStrongLeft.IsPressed) 
			game.rotatePickReleaseRight(rotateAngleFast);
		if (buttonRotateMediumLeft.IsPressed) 
			game.rotatePickReleaseRight(rotateAngleSlow);
		if (buttonRotateMediumRight.IsPressed) 
			game.rotatePickReleaseLeft(rotateAngleSlow);
		if (buttonRotateStrongRight.IsPressed) 
			game.rotatePickReleaseLeft(rotateAngleFast);
		if (buttonFireCue.IsPressed)
		{
			double maxCueHitSpeed = 200f;

			buttonFireCue.ReleaseButton();

			vector2d pickReleasen = vector2dStatic.Sub(game.release, game.pick).Normal();

			vector2d cueNewSpeed = vector2dStatic.Scale(pickReleasen, maxCueHitSpeed * rulerFireStrength.Position);

			game.pick = new vector2d(0,0);
			game.release = new vector2d(cueNewSpeed);

			game.FireCue();
		}

	}


	private void drawGLMain(GL10 gl) {
		gl.glClear(GL10.GL_COLOR_BUFFER_BIT | GL10.GL_DEPTH_BUFFER_BIT);
		gl.glClearColor((float)Color.red(mtableColor) / 255.0f, 
				(float)Color.green(mtableColor) / 255.0f, 
				(float)Color.blue(mtableColor) / 255.0f,
				0.7f);

		gl.glMatrixMode(GL10.GL_MODELVIEW);
		gl.glLoadIdentity();


		//Quad q = new Quad();


		Vector<Ball> bd = game.bd;
		Vector<Wall> walls = game.walls;
		Vector<Pot> pots = game.pots;
		vector2d pick = game.pick;
		vector2d release = game.release;
		GamePlayerTurn turn = game.turnQueue;


		//draw balls
		for (Integer i = 0; i < bd.size(); i++)
		{
			Ball b = bd.get(i);
			DrawGLESCircle(gl, (float)b.Location.X, (float)b.Location.Y,(float)b.Radious, b.Color);
		}

		//draw pots
		for (Integer i = 0; i < pots.size(); i++)
		{
			Pot p = pots.get(i);
			int pColor = color.black;

			DrawGLESCircle(gl, (float)p.Location.X, (float)p.Location.Y,(float)p.Radious, p.Color);
		}

		//draw walls
		for (Integer i = 0; i < walls.size(); i++)
		{
			Wall w = walls.get(i);
			int wColor = w.color;

			DrawGLESLine(gl, w.P1.getPointF(), w.P2.getPointF(), wColor);
			//DrawGLESArrow(gl, w.P1, w.P2, 10, w.color, false, 0.5);
		}



		//draw user interaction result

		if (game.gameState == GameState.WaitForPlayerInput)
		{
			//save the initial state, to restore after drawing predicted hits
			Vector<Ball> initialState = game.getGameCurrentPhysicalState();


			vector2d pickRelease = vector2d.Sub(release, pick);
			bd.get(0).Speed = pickRelease;			


			Collision col1 = shnoodI.Logic.ShnoodIPhysics.timeToCollision(bd, walls);
			game.currentCollision = col1;
			game.UpdateBallPhysicsByTTC();

			Collision col2 = shnoodI.Logic.ShnoodIPhysics.timeToCollision(bd, walls);
			game.currentCollision = col2;
			game.UpdateBallPhysicsByTTC();

			Collision col3 = shnoodI.Logic.ShnoodIPhysics.timeToCollision(bd, walls);
			game.currentCollision = col3;
			game.UpdateBallPhysicsByTTC();


			Vector<Collision> predictedCollisions = new Vector<Collision>();
			predictedCollisions.add(col1);
			predictedCollisions.add(col2);
			//predictedCollisions.add(col3);

			for (int i=0;i<predictedCollisions.size();i++)
			{
				Collision col = predictedCollisions.get(i);

				if (col.hitWithBallWallWalltip == 0)
				{
					//creating virtual cue ball for the prediction
					Ball bb1 = bd.get(col.closestHitBallIndex);
					Ball bb2 = bd.get(col.targetIndex);

					vector2d cuePredictedPosition = vector2dStatic.Add(bb1.Location, vector2dStatic.Scale(bb1.Speed, col.TTC));

					//
					//hit with ball Collision reaction
					CollisionBallToBallReaction ColBtBR = ShnoodIPhysics.CollisionWithBallReaction(bb1, bb2);
					//

					//draw the predicted cue position at hit time
					DrawGLESCircle(gl, cuePredictedPosition.getPointF().x, cuePredictedPosition.getPointF().y, (float)bb1.Radious, Color.WHITE);
					//- optional- draw a hollow circle on predicted cue and target ball
					//DrawGLESCircle(gl, bb2.Location.getPointF().x, bb2.Location.getPointF().y, (float)bd.get(0).Radious, Color.BLACK);
					DrawGLESHollowCircle(gl, bb2.Location.getPointF().x, bb2.Location.getPointF().y, (float)bb1.Radious, Color.BLACK);
					//			//- optional - draw the points that's in the target ball
					//			fnt.SetCursor((int)bb2.Location.X, (int)bb2.Location.Y);
					//			fnt.SetPolyColor(0.0f, 0.0f, 0.0f);
					//			fnt.Print(gl, String.format("{0}", bb2.Health));


					//draw the cue speed after predicted hit
					DrawGLESArrow(gl, bb1.Location, vector2dStatic.Add(bb1.Location, ColBtBR.Ball1SpeedAfter.Normal().Scale(bb1.Radious * 6)), 0.2f, Color.YELLOW, true, Math.PI / 8.0);
					//draw the target ball speed after predicted hit
					DrawGLESArrow(gl, bb2.Location, vector2dStatic.Add(bb2.Location, ColBtBR.Ball2SpeedAfter.Normal().Scale(bb2.Radious * 6)), 0.2f, game.turnQueue.Current().Color, true, Math.PI / 8.0);

				}
				else if (col1.hitWithBallWallWalltip == 1)
				{


				}
				else if (col1.hitWithBallWallWalltip == 2)
				{


				}

			}

			game.setGameCurrentPhysicalState(initialState);

		}


		//		vector2d pickRelease = vector2d.Sub(release, pick);
		//		if (pickRelease.Length() > Constants.EPSILON)
		//		{
		//			//draw user PickRelease vector
		//			//Draw2DLine(bd[0].Location.getPointF(), vector2d.Add(pickRelease, bd[0].Location).getPointF(), Color.White);
		//			DrawGLESArrow(gl, bd.get(0).Location, vector2dStatic.Add(pickRelease, bd.get(0).Location), 0.2f, Color.YELLOW, true, Math.PI / 8.0);
		//
		//			//draw predicting hit
		//			vector2d cueSpeedTemp = new vector2d(bd.get(0).Speed);
		//			bd.get(0).Speed = pickRelease;			
		//
		//
		//			CollisionTimeAndIndex colBnB = ShnoodIPhysics.GetClosestBallIndexAndTTC(bd.get(0), bd);
		//
		//			CollisionTimeAndIndex colBnW = ShnoodIPhysics.GetClosestWallIndexAndTTC(bd.get(0), walls);
		//
		//			CollisionTimeAndIndex colBnWT = ShnoodIPhysics.GetClosestWallTipIndexAndTTC(bd.get(0), walls);
		//
		//
		//			double tt = Math.min(Math.min(colBnB.TTC, colBnW.TTC), colBnWT.TTC);
		//
		//
		//			if (tt == colBnB.TTC && tt != Integer.MAX_VALUE)
		//			{
		//				vector2d cuePredictedPosition = vector2dStatic.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));
		//
		//				//creating virtual cue ball for the prediction
		//				Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
		//				Ball bb2 = bd.get(colBnB.CollideWith);
		//
		//				//
		//				//hit with ball Collision reaction
		//				CollisionBallToBallReaction ColBtBR = ShnoodIPhysics.CollisionWithBallReaction(bb1, bb2);
		//				//
		//
		//				//draw the predicted cue position at hit time
		//				DrawGLESCircle(gl, cuePredictedPosition.getPointF().x, cuePredictedPosition.getPointF().y, (float)bd.get(0).Radious, Color.WHITE);
		//				//- optional- draw a hollow circle on predicted cue and target ball
		//				//DrawGLESCircle(gl, bb2.Location.getPointF().x, bb2.Location.getPointF().y, (float)bd.get(0).Radious, Color.BLACK);
		//				DrawGLESHollowCircle(gl, bb2.Location.getPointF().x, bb2.Location.getPointF().y, (float)bd.get(0).Radious, Color.BLACK);
		////				//- optional - draw the points that's in the target ball
		////				fnt.SetCursor((int)bb2.Location.X, (int)bb2.Location.Y);
		////				fnt.SetPolyColor(0.0f, 0.0f, 0.0f);
		////				fnt.Print(gl, String.format("{0}", bb2.Health));
		//				
		//				
		//				//draw the cue speed after predicted hit
		//				DrawGLESArrow(gl, bb1.Location, vector2dStatic.Add(bb1.Location, ColBtBR.Ball1SpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), 0.2f, Color.YELLOW, true, Math.PI / 8.0);
		//				//draw the target ball speed after predicted hit
		//				DrawGLESArrow(gl, bb2.Location, vector2dStatic.Add(bb2.Location, ColBtBR.Ball2SpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), 0.2f, game.turnQueue.Current().Color, true, Math.PI / 8.0);
		//
		//			}
		//			else if (tt == colBnW.TTC && tt != Integer.MAX_VALUE)
		//			{
		//				vector2d cuePredictedPosition = vector2dStatic.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));
		//
		//				//
		//				//hit with wall Collision reaction
		//				Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
		//				Wall w = walls.get(  colBnW.CollideWith);
		//
		//				//hit with wall coliision reaction
		//				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithWallReaction(bb1, vector2d.Sub(w.P2, w.P1).Normal());
		//
		//				//draw the predicted cue position at hit time
		//				//Draw2DCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, bd[0].Color);
		//				DrawGLESCircle(gl, cuePredictedPosition.getPointF().x, cuePredictedPosition.getPointF().y, (float)bd.get(0).Radious, Color.WHITE);
		//
		//				//draw the cue speed after predicted hit
		//				DrawGLESArrow(gl, bb1.Location, vector2dStatic.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), 0.2f, Color.WHITE, true, Math.PI / 8.0);
		//
		//			}
		//			else if (tt == colBnWT.TTC && tt != Integer.MAX_VALUE)
		//			{
		//				vector2d cuePredictedPosition = vector2dStatic.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));
		//
		//				//hit with wall Collision reaction
		//				Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
		//				Wall w = walls.get(colBnWT.CollideWith);
		//				vector2d P1Ct = vector2d.Sub(cuePredictedPosition, w.P1);
		//
		//				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(bb1, P1Ct);
		//
		//				//draw the predicted cue position at hit time
		//				//Draw2DCircle(gl, cuePredictedPosition.getPointF(), (float)bb1.Radious, bb1.Color);
		//				DrawGLESCircle(gl, cuePredictedPosition.getPointF().x, cuePredictedPosition.getPointF().y, (float)bb1.Radious, Color.WHITE);
		//
		//				//draw the cue speed after predicted hit
		//				DrawGLESArrow(gl, bb1.Location, vector2dStatic.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bb1.Radious * 6)), 0.2f, Color.WHITE,  true, Math.PI / 8.0);
		//			}
		//
		//
		//			//restore the original speed of the cue ball.
		//			bd.get(0).Speed = new vector2d(cueSpeedTemp);
		//		}



		//draw game text
		fnt.SetScale(1.0f);
		String text = "I Love You Shani";
		//fnt.SetCursor((int)bd.get(0).Location.X, game.maxY - (int)bd.get(0).Location.Y);
		fnt.SetCursor((game.maxX - fnt.GetTextLength(text)) / 2, game.maxY );
		fnt.SetPolyColor(1.0f, 0.0f, 0.0f);
		fnt.Print(gl, text);

		//draw score board
		Player[] players = game.turnQueue.getPlayersAsArray();
		for (int i=0;i<players.length; i++)
		{
			String gameScoreText = players[i].getPlayerScoreText();
			int color = players[i].Color;
			//fnt.SetCursor((game.maxX - fnt.GetTextLength(gameScoreText)) / 2 , game.maxY - (int)((float)fnt.GetTextHeight() * ((float)i+1.5f)));
			fnt.SetCursor((game.maxX - fnt.GetTextLength(gameScoreText)) / 2 , game.maxY / 2 + fnt.GetTextHeight() * i);
			fnt.SetPolyColor((float)Color.red(color) / 255.0f, 
					(float)Color.green(color) / 255.0f, 
					(float)Color.blue(color) / 255.0f);
			fnt.Print(gl, gameScoreText);
		}




		//draw game controllers
		DrawGLESButton(gl, buttonRotateStrongLeft);
		DrawGLESButton(gl, buttonRotateStrongRight);
		DrawGLESButton(gl, buttonRotateMediumLeft);
		DrawGLESButton(gl, buttonRotateMediumRight);
		DrawGLESButton(gl, buttonFireCue);
		DrawGLESRuler(gl, rulerFireStrength);


		//		//draw UI seperatingLines
		//		DrawGLESLine(gl, new PointF(game.maxX , 0), new PointF(game.maxX , this.SurfaceHeight), Color.DKGRAY); //horizontal
		//		DrawGLESLine(gl, new PointF(0 , game.maxY), new PointF(this.SurfaceWidth, game.maxY), Color.DKGRAY); //vertical



		//		gl.glLoadIdentity();
		//		gl.glBindTexture(GL10.GL_TEXTURE_2D, texIDQuadPlane);
		//		gl.glTranslatef((float)game.maxX / 2f, (float)game.maxY / 2f, -0.6f);
		//		gl.glScalef(this.SurfaceWidth / 2f * 0.1f,  this.SurfaceHeight / 2f * 0.1f,1.0f);
		//		int color2 = Color.GREEN;
		//		gl.glColor4f((float)Color.red(color2) / 255.0f, 
		//					 (float)Color.green(color2) / 255.0f, 
		//					 (float)Color.blue(color2) / 255.0f,
		//					 (float)Color.alpha(color2) / 255.0f);
		//		qd.draw(gl);

		//		String s1 = "<<";
		//		fnt.SetCursor((int)buttonRotateStrongLeft.Location.X, (int)buttonRotateStrongLeft.Location.Y);
		//		fnt.SetPolyColor(1.0f, 0.0f, 1.0f);
		//		fnt.SetScale(buttonRotateStrongLeft.Radious * 0.1f);
		//		fnt.Print(gl, s1);
		//		String s2 = "<";
		//		fnt.SetCursor((int)buttonRotateMediumLeft.Location.X, (int)buttonRotateMediumLeft.Location.Y);
		//		fnt.SetPolyColor(1.0f, 0.0f, 1.0f);
		//		fnt.SetScale(buttonRotateMediumLeft.Radious * 0.1f);
		//		fnt.Print(gl, s2);
		//		String s3 = ">";
		//		fnt.SetCursor((int)buttonRotateMediumRight.Location.X, (int)buttonRotateMediumRight.Location.Y);
		//		fnt.SetPolyColor(1.0f, 0.0f, 1.0f);
		//		fnt.SetScale(buttonRotateMediumRight.Radious * 0.1f);
		//		fnt.Print(gl, s3);
		//		String s4 = ">>";
		//		fnt.SetCursor((int)buttonRotateStrongRight.Location.X, (int)buttonRotateStrongRight.Location.Y);
		//		fnt.SetPolyColor(1.0f, 0.0f, 1.0f);
		//		fnt.SetScale(buttonRotateStrongRight.Radious * 0.1f);
		//		fnt.Print(gl, s4);
		//		String s5 = "O";
		//		fnt.SetCursor((int)buttonFireCue.Location.X, (int)buttonFireCue.Location.Y);
		//		fnt.SetPolyColor(1.0f, 0.0f, 1.0f);
		//		fnt.SetScale(buttonFireCue.Radious * 0.1f);
		//		fnt.Print(gl, s5);






		//		float x1 = 0.0f;
		//		float y1 = 0.0f;
		//		gl.glLoadIdentity();
		//		gl.glBindTexture(GL10.GL_TEXTURE_2D, tex);
		//		gl.glTranslatef(x1, y1, 0.0f);
		//		//gl.glScalef(10.0f,10.0f,10.0f);
		//		gl.glColor4f(0.25f, 0.25f, 0.25f, 1.0f);
		//		//gl.glRotatef(angle,0.0f,0.0f,1.f);
		//		qd.draw(gl);
		//		
		//		float x2 = this.SurfaceWidth / 3;
		//		float y2 = this.SurfaceHeight / 3;
		//		gl.glLoadIdentity();
		//		gl.glBindTexture(GL10.GL_TEXTURE_2D, tex);
		//		gl.glTranslatef(x2, y2, 0.0f);
		//		//gl.glScalef(10.0f,10.0f,10.0f);
		//		gl.glColor4f(0.25f, 0.25f, 0.25f, 1.0f);
		//		//gl.glRotatef(angle,0.0f,0.0f,1.f);
		//		qd.draw(gl);
		//		
		//		float x3 = this.SurfaceWidth;
		//		float y3 = this.SurfaceHeight;
		//		gl.glLoadIdentity();
		//		gl.glBindTexture(GL10.GL_TEXTURE_2D, tex);
		//		gl.glTranslatef(x3, y3, 0.0f);
		//		//gl.glScalef(10.0f,10.0f,10.0f);
		//		gl.glColor4f(0.25f, 0.25f, 0.25f, 1.0f);
		//		//gl.glRotatef(angle,0.0f,0.0f,1.f);
		//		qd.draw(gl);

		//	      gl.glBindTexture(GL10.GL_TEXTURE_2D, tex);
		//	        
		//	      gl.glTranslatef(0.0f, 0.0f, 0.0f);
		//	      gl.glScalef(10.0f,10.0f,10.0f);
		//	      gl.glColor4f(0.25f, 0.25f, 0.25f, 1.0f);
		//	      gl.glRotatef(angle,0.0f,0.0f,1.f);
		//	        
		//	      qd.draw(gl);
		//	       
		//	      
		//	      gl.glLoadIdentity();
		//	      gl.glTranslatef(200.0f, 200.0f, 0.0f);
		//	      gl.glScalef(10.0f,10.0f,10.0f);
		//	      gl.glColor4f(0.25f, 0.25f, 0.25f, 1.0f);
		//	      gl.glRotatef(angle,0.0f,0.0f,1.f);
		//	      
		//	      qd.draw(gl);
		//	      
		//	      angle+=0.2f;
		//	      
		//	      
		//	      // Multi-coloured fonts on the fly are achieved by using the cursor to maintain the text position
		//	      // and changing the polygon colour for each new block of text.   
		//	      fnt.SetCursor(2, 250);
		//	      fnt.SetPolyColor(1.0f, 0.0f, 0.0f);
		//	      fnt.Print(gl, "Red and ");
		//	      fnt.SetPolyColor(1.0f, 1.0f, 0.0f);
		//	      fnt.Print(gl, "Yellow and ");
		//	      fnt.SetPolyColor(1.0f, 0.5f, 0.5f);
		//	      fnt.Print(gl, "Pink and ");
		//	      fnt.SetPolyColor(0.0f, 1.0f, 0.0f);
		//	      fnt.Print(gl, "Green");
		//	      
		//	      fnt.SetCursor(40,200);
		//	      fnt.SetPolyColor(0.75f, 0.0f, 0.75f);
		//	      fnt.Print(gl, "Purple and ");
		//	      fnt.SetPolyColor(1.0f, 0.5f, 0.0f);
		//	      fnt.Print(gl, "Orange and ");
		//	      fnt.SetPolyColor(0.0f, 0.0f, 1.0f);
		//	      fnt.Print(gl, "Blue");
		//	      
		//	      fnt.SetCursor(40,150);
		//	      fnt.SetPolyColor(1.0f, 1.0f, 1.0f);
		//	      fnt.Print(gl, "CBFG can sing a ");
		//	      
		//	      // This may induce vomiting or nausea.
		//	      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
		//	      fnt.Print(gl, "R");
		//	      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
		//	      fnt.Print(gl, "A");
		//	      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
		//	      fnt.Print(gl, "I");
		//	      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
		//	      fnt.Print(gl, "N");
		//	      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
		//	      fnt.Print(gl, "B");
		//	      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
		//	      fnt.Print(gl, "O");
		//	      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
		//	      fnt.Print(gl, "W");

	}

	private void DrawGLESButton(GL10 gl, ControllerButton button) {
		gl.glLoadIdentity();
		gl.glBindTexture(GL10.GL_TEXTURE_2D, texIDButtonArrowPlane);
		float x = (float)button.Location.X;
		float y = (float)button.Location.Y;
		float r = (float)button.Radious;
		gl.glTranslatef(x, y, 0.0f);

		//gl.glScalef((float)p.Radious * 0.1f,(float)p.Radious * 0.1f,1.0f);
		gl.glScalef(r * 0.1f,r * 0.1f,1.0f);

		int color = button.getCurrentButtonColor();
		gl.glColor4f((float)Color.red(color) / 255.0f, 
				(float)Color.green(color) / 255.0f, 
				(float)Color.blue(color) / 255.0f,
				(float)Color.alpha(color) / 255.0f);

		gl.glRotatef(button.Direction / (float)Math.PI * 180f,0.0f,0.0f,1.f);

		qd.draw(gl);

	}
	private void DrawGLESRuler(GL10 gl, ControllerRuler ruler) {

		//		gl.glLoadIdentity();
		//		gl.glBindTexture(GL10.GL_TEXTURE_2D, texIDButtonArrowPlane);
		//		float r = (float)ruler.Position * (float)ruler.Length / 2f;
		//		float x = (float)(ruler.Location.X + Math.cos(ruler.Direction) * r);
		//		float y = (float)(ruler.Location.Y + Math.sin(ruler.Direction) * r);
		//		gl.glTranslatef(x, y, 0.0f);
		//		
		//		gl.glScalef(ruler.Width * 0.1f,r * 0.1f,1.0f);
		//		
		//		int color = ruler.getCurrentRulerColor();
		//		gl.glColor4f((float)Color.red(color) / 255.0f, 
		//					 (float)Color.green(color) / 255.0f, 
		//					 (float)Color.blue(color) / 255.0f,
		//					 (float)Color.alpha(color) / 255.0f);
		//		
		//		gl.glRotatef((float)(ruler.Direction / Math.PI * 180f),0.0f,0.0f,1.f);
		//		
		//		qd.draw(gl);


		vector2d rv1 = ruler.Location;
		vector2d rv2 = (new vector2d(1,0)).Scale(ruler.Length * ruler.Position).RotateLeft(ruler.Direction);
		vector2d rvt = vector2dStatic.Add(rv1, rv2);

		DrawGLESArrow(gl, rv1, rvt, ruler.Width, ruler.getCurrentRulerColor(), false, 0.5f);

	}

	private void DrawGLESLine(GL10 gl, PointF wP1, PointF wP2, int wColor) {

		gl.glLoadIdentity();
		gl.glBindTexture(GL10.GL_TEXTURE_2D, texIDQuadPlane);

		float x = (float) ((wP1.x + wP2.x) /  2f);
		float y = (float) ((wP1.y + wP2.y) /  2f);
		gl.glTranslatef(x, y, 0.0f);

		float angle = (float)Math.atan2(wP1.y - wP2.y, wP1.x - wP2.x) * 180.0f / (float)Math.PI; //angle is in degree ?!  i expected it to be in radians;
		gl.glRotatef(angle,0.0f,0.0f,1.0f);

		double lineLength = Math.sqrt(Math.pow(wP1.x - wP2.x, 2) + Math.pow(wP1.y - wP2.y, 2));
		gl.glScalef((float)lineLength / 20.f, 0.1f, 1.0f);
		//gl.glScalef(1.0f, 0.5f, 1.0f);

		gl.glColor4f((float)Color.red(wColor) / 255.0f, 
				(float)Color.green(wColor) / 255.0f, 
				(float)Color.blue(wColor) / 255.0f,
				0.9f);

		qd.draw(gl);
	}
	private void DrawGLESCircle(GL10 gl, float x, float y, float r, int color) {
		gl.glLoadIdentity();
		gl.glBindTexture(GL10.GL_TEXTURE_2D, texIDBallPlane);
		//float x = (float)p.Location.X;
		//float y = (float)p.Location.Y;
		gl.glTranslatef(x, y, 0.0f);
		//gl.glScalef((float)p.Radious * 0.1f,(float)p.Radious * 0.1f,1.0f);
		gl.glScalef(r * 0.1f,r * 0.1f,1.0f);
		gl.glColor4f((float)Color.red(color) / 255.0f, 
				(float)Color.green(color) / 255.0f, 
				(float)Color.blue(color) / 255.0f,
				(float)Color.alpha(color) / 255.0f);
		//gl.glRotatef(angle,0.0f,0.0f,1.f);
		qd.draw(gl);
	}
	private void DrawGLESHollowCircle(GL10 gl, float x, float y, float r, int color) {
		gl.glLoadIdentity();
		gl.glBindTexture(GL10.GL_TEXTURE_2D, texIDHollowBallPlane);
		//float x = (float)p.Location.X;
		//float y = (float)p.Location.Y;
		gl.glTranslatef(x, y, 0.0f);
		//gl.glScalef((float)p.Radious * 0.1f,(float)p.Radious * 0.1f,1.0f);
		gl.glScalef(r * 0.1f,r * 0.1f,1.0f);
		gl.glColor4f((float)Color.red(color) / 255.0f, 
				(float)Color.green(color) / 255.0f, 
				(float)Color.blue(color) / 255.0f,
				(float)Color.alpha(color) / 255.0f);
		//gl.glRotatef(angle,0.0f,0.0f,1.f);
		qd.draw(gl);
	}
	private void DrawGLESArrow(GL10 gl, vector2d p1, vector2d p2, float tipSize, int color, Boolean ratioToLength, double arrowTipOpenAngle) {
		DrawGLESLine(gl, p1.getPointF(), p2.getPointF(), color);//draw main line
		if (ratioToLength)
		{
			vector2d tipTemplate = vector2d.Sub(p2, p1).Scale(tipSize).RotateLeft(Math.PI);
			DrawGLESLine(gl, p2.getPointF(), vector2d.Add(p2, vector2d.RotateLeft(tipTemplate, arrowTipOpenAngle)).getPointF(), color);//draw left tip
			DrawGLESLine(gl, p2.getPointF(), vector2d.Add(p2, vector2d.RotateRight(tipTemplate, arrowTipOpenAngle)).getPointF(), color);//draw left tip
		}
		else
		{
			vector2d tipTemplate = vector2d.Sub(p2, p1).Normal().Scale(tipSize).RotateLeft(Math.PI);
			DrawGLESLine(gl,p2.getPointF(), vector2d.Add(p2, vector2d.RotateLeft(tipTemplate, arrowTipOpenAngle)).getPointF(), color);//draw left tip
			DrawGLESLine(gl, p2.getPointF(), vector2d.Add(p2, vector2d.RotateRight(tipTemplate, arrowTipOpenAngle)).getPointF(), color);//draw left tip
		}
	}



	public void onSurfaceChanged(GL10 gl, int width, int height) 
	{
		gl.glViewport(0, 0, width, height);

		// Select and reset the projection matrix
		gl.glMatrixMode(GL10.GL_PROJECTION);
		gl.glLoadIdentity();

		// We're using an ortho view for now
		//gl.glOrthof(0.0f, (float)width, 0.0f, (float)height, -1.0f, 100.0f); //normal axis
		gl.glOrthof(0.0f, (float)width, (float)height, 0.0f, -1.0f, 100.0f); //reversed y axis

		// Select and reset the modelview matrix
		gl.glMatrixMode(GL10.GL_MODELVIEW);
		gl.glLoadIdentity();

		this.SurfaceWidth = width;
		this.SurfaceHeight = height;


		SetGameUI(width, height);


	}

	private void SetGameUI(int width, int height) {

		float tableWidthToSurfaceWidthRatio = 0.92f; //tableWidthToSurfaceWidthRatio
		float tableHeightToSurfaceHeightRatio = 0.93f; //tableHeightToSurfaceHeightRatio

		float maxButtonRadious = (1f- tableHeightToSurfaceHeightRatio) *  height / 2f;

		vector2d buttonFireCueLocation =  new vector2d(tableWidthToSurfaceWidthRatio * width / 2 ,height - maxButtonRadious);
		vector2d buttonRotateStrongLeftLocation =  new vector2d(tableWidthToSurfaceWidthRatio * width / 2 - maxButtonRadious * 7,height - maxButtonRadious);
		vector2d buttonRotateMediumLeftLocation =  new vector2d(tableWidthToSurfaceWidthRatio * width / 2 - maxButtonRadious * 4.5,height - maxButtonRadious);
		vector2d buttonRotateMediumRightLocation =  new vector2d(tableWidthToSurfaceWidthRatio * width / 2 + maxButtonRadious * 4.5,height - maxButtonRadious);
		vector2d buttonRotateStrongRightLocation =  new vector2d(tableWidthToSurfaceWidthRatio * width / 2 + maxButtonRadious * 7,height - maxButtonRadious);

		buttonRotateStrongLeft = new ControllerButton(buttonRotateStrongLeftLocation, maxButtonRadious * 0.8f, Color.YELLOW, Color.DKGRAY, 0f);
		buttonRotateMediumLeft = new ControllerButton(buttonRotateMediumLeftLocation, maxButtonRadious* 0.9f, Color.YELLOW, Color.DKGRAY, 0f);
		buttonFireCue = new ControllerButton(buttonFireCueLocation, maxButtonRadious, Color.YELLOW, Color.DKGRAY, (float)Math.PI / 2f);
		buttonRotateMediumRight = new ControllerButton(buttonRotateMediumRightLocation, maxButtonRadious* 0.9f, Color.YELLOW, Color.DKGRAY, (float)Math.PI);
		buttonRotateStrongRight = new ControllerButton(buttonRotateStrongRightLocation, maxButtonRadious* 0.8f, Color.YELLOW, Color.DKGRAY, (float)Math.PI);


		rulerFireStrength = new ControllerRuler(new vector2d(tableWidthToSurfaceWidthRatio * width + (1-tableWidthToSurfaceWidthRatio) * width / 2f, tableHeightToSurfaceHeightRatio * height - (1-tableHeightToSurfaceHeightRatio) * height),
				height * tableHeightToSurfaceHeightRatio,
				0.5f,
				Color.YELLOW,
				Color.DKGRAY,
				-Math.PI / 2.0f,
				(1-tableWidthToSurfaceWidthRatio) * width / 2f);


		InitGame((int)((float)width * tableWidthToSurfaceWidthRatio), (int)((float)height * tableHeightToSurfaceHeightRatio));


	}



	public void InitGame(int width, int height)
	{
		double ballSize = 12;
		Integer startHP = 100;
		int playerBallRackWidth = 3;

		game = new ShnoodIGame();
		game.friction = 0.01;
		game.ballPeakHealth = startHP;
		game.gameTime = 0;
		game.maxX = width;
		game.maxY = height;

		game.currentCollision = new Collision();
		double PotSize = (double)ballSize * 1.45f;


		for (Integer i = 0; i < game.turnQueue.Count(); i++)
		{
			Player p = (Player)game.turnQueue.turn.toArray()[i];

			PointF location = new PointF(game.maxX / (game.turnQueue.Count() + 1) * (i + 1) , 6 * (int)ballSize);
			Vector<Ball> playerNBalls = game.BallSet_Snooker(playerBallRackWidth, ballSize, startHP, location, p.Color);
			p.OwnedBalls = playerNBalls;

			game.bd.addAll(playerNBalls);
		}

		//Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.maxX / 2, game.maxY - 20 * (int)ballSize), Color.WHITE);
		//Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.maxX / 2, 20 * (int)ballSize), Color.WHITE);
		//Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.maxX / 4, 20 * (int)ballSize), Color.WHITE);
		//Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.maxX / 2, game.maxY - 30 * (int)ballSize), Color.WHITE);
		Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.maxX / 2, game.maxY - 20 * (int)ballSize), Color.WHITE);
		game.bd.add(0, cue);

		game.Table_PoolTable(PotSize * 0.6f, PotSize, Color.argb(255, 1, 20, 2), color.black);

		//cue.SpeedP = new vector2d(-1,-10);
		//cue.SpeedP = new vector2d(-10,1);
	}








	//	public void Draw2DScene(GL10 gl, ShnoodIGame game)
	//	{
	//		Vector<Ball> bd = game.bd;
	//		Vector<Wall> walls = game.walls;
	//		Vector<Pot> pots = game.pots;
	//		vector2d pick = game.pick;
	//		vector2d release = game.release;
	//		GamePlayerTurn turn = game.turnQueue;
	//
	//		//draw balls
	//		for (Integer i = 0; i < bd.size(); i++)
	//		{
	//			Draw2DCircle(gl, bd.get(i).Location.getPointF(), (float)bd.get(i).Radious, bd.get(i).Color);
	//		}
	//
	//		//draw walls
	//		for (Integer i = 0; i < walls.size(); i++)
	//		{
	//			Draw2DLine(gl, walls.get(i).P1.getPointF(), walls.get(i).P2.getPointF(), Color.BLACK);
	//			//Draw2DArrow(walls[i].P1, walls[i].P2, Color.WhiteSmoke, 10, false, Math.PI / 8.0);
	//		}
	//
	//		//draw pots
	//		for (Integer i = 0; i < pots.size(); i++)
	//		{
	//			Draw2DCircle(gl, pots.get(i).Location.getPointF(), (float)pots.get(i).Radious, pots.get(0).Color);
	//		}
	//
	//
	//		//draw some text
	//		String text = "I Love You Shani";
	//		//mfont.SetCursor(2, 250);
	//		//mfont.SetPolyColor(1.0f, 0.0f, 0.0f);
	//		//mfont.Print(gl, text);
	//
	//
	//
	//		//		String[] scoreStrings = this.game.turnQueue.getGamePlayersScore();
	//		//
	//		//		for (int i=0; i< scoreStrings.length ; i++)
	//		//		{
	//		//			int x = (this.getWidth() - mfont.GetTextLength(scoreStrings[i])) / 2;
	//		//			int y = this.getHeight() - mfont.GetTextHeight() * 2 - i * mfont.GetTextHeight();
	//		//
	//		//			Draw2DText(gl, scoreStrings[i], x, y);
	//		//		}
	//
	//
	//		//draw user interaction result
	//		vector2d pickRelease = vector2d.Sub(release, pick);
	//		if (pickRelease.Length() > Constants.EPSILON)
	//		{
	//			//draw user PickRelease vector
	//			//Draw2DLine(bd[0].Location.getPointF(), vector2d.Add(pickRelease, bd[0].Location).getPointF(), Color.White);
	//			Draw2DArrow(gl, bd.get(0).Location, vector2d.Add(pickRelease, bd.get(0).Location), Color.YELLOW, 0.2, true, Math.PI / 8.0);
	//
	//			//draw predicting hit
	//			vector2d cueSpeedTemp = new vector2d(bd.get(0).Speed);
	//			bd.get(0).Speed = pickRelease;			
	//
	//
	//			CollisionTimeAndIndex colWithBall = ShnoodIPhysics.GetClosestBallIndexAndTTC(bd.get(0), bd);
	//
	//			CollisionTimeAndIndex colBnW = ShnoodIPhysics.GetClosestWallIndexAndTTC(bd.get(0), walls);
	//
	//			CollisionTimeAndIndex colBnWT = ShnoodIPhysics.GetClosestWallTipIndexAndTTC(bd.get(0), walls);
	//
	//
	//			double tt = Math.min(Math.min(colWithBall.TTC, colBnW.TTC), colBnWT.TTC);
	//
	//
	//			if (tt == colWithBall.TTC && tt != Integer.MAX_VALUE)
	//			{
	//				vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));
	//
	//				//creating virtual cue ball for the prediction
	//				Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
	//				Ball bb2 = bd.get(colWithBall.CollideWith);
	//
	//				//
	//				//hit with ball Collision reaction
	//				CollisionBallToBallReaction ColBtBR = ShnoodIPhysics.CollisionWithBallReaction(bb1, bb2);
	//				//
	//
	//				//draw the predicted cue position at hit time
	//				//Draw2DCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, bd[0].Color);
	//				//- optional- draw a hollow circle on predicted cue and target ball
	//				Draw2DHollowCircle(gl, cuePredictedPosition.getPointF(), (float)bd.get(0).Radious, Color.WHITE);
	//				Draw2DHollowCircle(gl, bb2.Location.getPointF(), (float)bd.get(0).Radious, Color.BLACK);
	//
	//				//draw the cue speed after predicted hit
	//				Draw2DArrow(gl, bb1.Location, vector2d.Add(bb1.Location, ColBtBR.Ball1SpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), Color.YELLOW, 0.2, true, Math.PI / 8.0);
	//				//draw the target ball speed after predicted hit
	//				Draw2DArrow(gl, bb2.Location, vector2d.Add(bb2.Location, ColBtBR.Ball2SpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), game.turnQueue.Current().Color, 0.2, true, Math.PI / 8.0);
	//
	//			}
	//			else if (tt == colBnW.TTC && tt != Integer.MAX_VALUE)
	//			{
	//				vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));
	//
	//				//
	//				//hit with wall Collision reaction
	//				Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
	//				Wall w = walls.get(  colBnW.CollideWith);
	//
	//				//hit with wall coliision reaction
	//				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithWallReaction(bb1, vector2d.Sub(w.P2, w.P1).Normal());
	//
	//				//draw the predicted cue position at hit time
	//				//Draw2DCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, bd[0].Color);
	//				Draw2DHollowCircle(gl, cuePredictedPosition.getPointF(), (float)bd.get(0).Radious, Color.WHITE);
	//
	//				//draw the cue speed after predicted hit
	//				Draw2DArrow(gl, bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), Color.WHITE, 0.2, true, Math.PI / 8.0);
	//
	//			}
	//			else if (tt == colBnWT.TTC && tt != Integer.MAX_VALUE)
	//			{
	//				vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));
	//
	//				//hit with wall Collision reaction
	//				Ball bb1 = new Ball(bd.get(0)); bb1.Location = cuePredictedPosition;
	//				Wall w = walls.get(colBnWT.CollideWith);
	//				vector2d P1Ct = vector2d.Sub(cuePredictedPosition, w.P1);
	//
	//				vector2d cueSpeedAfter = ShnoodIPhysics.CollisionWithPointReaction(bb1, P1Ct);
	//
	//				//draw the predicted cue position at hit time
	//				//Draw2DCircle(gl, cuePredictedPosition.getPointF(), (float)bb1.Radious, bb1.Color);
	//				Draw2DHollowCircle(gl, cuePredictedPosition.getPointF(), (float)bb1.Radious, Color.WHITE);
	//
	//				//draw the cue speed after predicted hit
	//				Draw2DArrow(gl, bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bb1.Radious * 6)), Color.WHITE, 0.2, true, Math.PI / 8.0);
	//			}
	//
	//
	//			//restore the original speed of the cue ball.
	//			bd.get(0).Speed = new vector2d(cueSpeedTemp);
	//		}
	//
	//	}
	//

	//	private void Draw2DText(GL10 gl, String text, int x, int y) {
	//		//mfont.PrintAt(gl, text, x, y);
	//	}
	//

	//	public static void Draw2DPoint(GL10 gl, PointF p1, Color color)
	//	{
	//		//	  	GL.glBegin(GLES20.GL_POINTS);
	//		//	      GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
	//		//	      GL.glVertex2f(p1.x + 0.5f, p1.y + 0.5f);
	//		//	      GL.glEnd();
	//	}
	//

	//	public static void Draw2DLine(GL10 gl, PointF p1, PointF p2, int color)
	//	{
	//		//      GL.glBegin(GL.GL_LINES);
	//		//      GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
	//		//      GL.glVertex2f(p1.x, p1.y); GL.glVertex2f(p2.x, p2.y);
	//		//      GL.glEnd();
	//
	//
	//		FloatBuffer vertexBuffer;
	//		float[] vertices;
	//
	//		//calc vertices of line
	//		List<Float> verticesList = new Vector<Float>(); 
	//
	//		//vertices = new float[(complexity + 1) * 3];
	//
	//		verticesList.add(p1.x); 
	//		verticesList.add(p1.y); 
	//		//verticesList.add(0f);
	//
	//		verticesList.add(p2.x); 
	//		verticesList.add(p2.y); 
	//		//verticesList.add(0f);
	//
	//
	//		vertices = new float[verticesList.size()];
	//
	//		for (Integer i = 0; i < verticesList.size(); i++)
	//		{
	//			vertices[i] = verticesList.get(i);
	//		}
	//
	//		// a float has 4 bytes so we allocate for each coordinate 4 bytes
	//		ByteBuffer vertexByteBuffer = ByteBuffer.allocateDirect(vertices.length * 4);
	//		vertexByteBuffer.order(ByteOrder.nativeOrder());
	//
	//		// allocates the memory from the byte buffer
	//		vertexBuffer = vertexByteBuffer.asFloatBuffer();
	//
	//		// fill the vertexBuffer with the vertices
	//		vertexBuffer.put(vertices);
	//
	//		// set the cursor position to the beginning of the buffer
	//		vertexBuffer.position(0);
	//
	//
	//		gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);
	//
	//		// set the colour for the triangle
	//		gl.glColor4f(Color.red(color), Color.green(color), Color.blue(color), 1.0f);
	//
	//		// Point to our vertex buffer
	//		gl.glVertexPointer(2, GL10.GL_FLOAT, 0, vertexBuffer);
	//
	//		// Draw the vertices as triangle strip
	//		gl.glDrawArrays(GL10.GL_LINE_LOOP, 0, vertices.length / 2);
	//
	//		//Disable the client state before leaving
	//		gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
	//	}
	//
	//	



	//	public static void Draw2DArrow(GL10 gl, vector2d p1, vector2d p2, int color, double tipSize, Boolean ratioToLength, double angle)
	//	{
	//		Draw2DLine(gl, p1.getPointF(), p2.getPointF(), color);//draw main line
	//		if (ratioToLength)
	//		{
	//			vector2d tipTemplate = vector2d.Sub(p2, p1).Scale(tipSize).RotateLeft(Math.PI);
	//			Draw2DLine(gl, p2.getPointF(), vector2d.Add(p2, vector2d.RotateLeft(tipTemplate, angle)).getPointF(), color);//draw left tip
	//			Draw2DLine(gl, p2.getPointF(), vector2d.Add(p2, vector2d.RotateRight(tipTemplate, angle)).getPointF(), color);//draw left tip
	//		}
	//		else
	//		{
	//			vector2d tipTemplate = vector2d.Sub(p2, p1).Normal().Scale(tipSize).RotateLeft(Math.PI);
	//			Draw2DLine(gl,p2.getPointF(), vector2d.Add(p2, vector2d.RotateLeft(tipTemplate, angle)).getPointF(), color);//draw left tip
	//			Draw2DLine(gl, p2.getPointF(), vector2d.Add(p2, vector2d.RotateRight(tipTemplate, angle)).getPointF(), color);//draw left tip
	//		}
	//	}
	//

	//	public static void Draw2DRectangle(PointF p1, PointF p2, Color color)
	//	{
	//
	//		//        GL.glBegin(GL.GL_QUADS);
	//		//        GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
	//		//        GL.glVertex2f(p1.x, p1.y); GL.glVertex2f(p2.X, p1.Y); GL.glVertex2f(p2.X, p2.Y); GL.glVertex2f(p1.X, p2.Y);
	//		//        GL.glEnd();
	//
	//	}
	//
	//	public static void Draw2DHollowRectangle(PointF p1, PointF p2, Color color)
	//	{
	//		//        GL.glBegin(GL.GL_LINE_LOOP);
	//		//        GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
	//		//        GL.glVertex2f(p1.x, p1.y); GL.glVertex2f(p2.x, p1.y); GL.glVertex2f(p2.x, p2.y); GL.glVertex2f(p1.x, p2.y);
	//		//        GL.glEnd();
	//	}
	//

	//	public static void Draw2DCircle(GL10 gl, PointF loc, float radious, Integer color)
	//	{
	//		Integer complexity = 16;
	//		FloatBuffer vertexBuffer;
	//		float[] vertices;
	//		//calc vertices of circle
	//		List<Float> verticesList = new Vector<Float>(); 
	//
	//		//vertices = new float[(complexity + 1) * 3];
	//
	//		verticesList.add(loc.x); 
	//		verticesList.add(loc.y); 
	//		//verticesList.add(0f);
	//
	//		for (Integer i = 0; i < complexity + 1 ; i++)
	//		{
	//			double angle = (double)i / complexity * Math.PI * 2;
	//
	//			verticesList.add(loc.x + (float)Math.sin(angle) * radious);
	//			verticesList.add(loc.y + (float)Math.cos(angle) * radious);
	//			//verticesList.add(0f);
	//		}
	//
	//		vertices = new float[verticesList.size()];
	//
	//		for (Integer i = 0; i < verticesList.size(); i++)
	//		{
	//			vertices[i] = verticesList.get(i);
	//		}
	//
	//
	//		// a float has 4 bytes so we allocate for each coordinate 4 bytes
	//		ByteBuffer vertexByteBuffer = ByteBuffer.allocateDirect(vertices.length * 4);
	//		vertexByteBuffer.order(ByteOrder.nativeOrder());
	//
	//		// allocates the memory from the byte buffer
	//		vertexBuffer = vertexByteBuffer.asFloatBuffer();
	//
	//		// fill the vertexBuffer with the vertices
	//		vertexBuffer.put(vertices);
	//
	//		// set the cursor position to the beginning of the buffer
	//		vertexBuffer.position(0);
	//
	//
	//		gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);
	//
	//		// set the colour for the triangle
	//		//gl.glColor4f(0.0f, 1.0f, 0.0f, 0.5f);
	//		gl.glColor4f((float)Color.red(color) / 255.0f, 
	//				(float)Color.green(color) / 255.0f, 
	//				(float)Color.blue(color) / 255.0f,
	//				0.5f);
	//
	//		int dimentionCount = 2;
	//
	//		// Point to our vertex buffer
	//		gl.glVertexPointer(dimentionCount, GL10.GL_FLOAT, 0, vertexBuffer);
	//
	//		// Draw the vertices as triangle strip
	//		gl.glDrawArrays(GL10.GL_TRIANGLE_FAN, 0, vertexBuffer.capacity() / dimentionCount);
	//
	//		//Disable the client state before leaving
	//		gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
	//	}
	//

	//	public static void Draw2DHollowCircle(GL10 gl, PointF loc, float radious, int color)
	//	{
	//		Integer complexity = 16;
	//		FloatBuffer vertexBuffer;
	//		float[] vertices;
	//		//calc vertices of circle
	//		List<Float> verticesList = new Vector<Float>(); 
	//
	//
	//		for (Integer i = 0; i < complexity + 1 ; i++)
	//		{
	//			double angle = (double)i / complexity * Math.PI * 2;
	//
	//			verticesList.add(loc.x + (float)Math.sin(angle) * radious);
	//			verticesList.add(loc.y + (float)Math.cos(angle) * radious);
	//			//verticesList.add(0f);
	//		}
	//
	//		vertices = new float[verticesList.size()];
	//
	//		for (Integer i = 0; i < verticesList.size(); i++)
	//		{
	//			vertices[i] = verticesList.get(i);
	//		}
	//
	//
	//		// a float has 4 bytes so we allocate for each coordinate 4 bytes
	//		ByteBuffer vertexByteBuffer = ByteBuffer.allocateDirect(vertices.length * 4);
	//		vertexByteBuffer.order(ByteOrder.nativeOrder());
	//
	//		// allocates the memory from the byte buffer
	//		vertexBuffer = vertexByteBuffer.asFloatBuffer();
	//
	//		// fill the vertexBuffer with the vertices
	//		vertexBuffer.put(vertices);
	//
	//		// set the cursor position to the beginning of the buffer
	//		vertexBuffer.position(0);
	//
	//
	//		gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);
	//
	//		// set the colour for the triangle
	//		//gl.glColor4f(0.0f, 1.0f, 0.0f, 0.5f);
	//		gl.glColor4f((float)Color.red(color) / 255.0f, 
	//				(float)Color.green(color) / 255.0f, 
	//				(float)Color.blue(color) / 255.0f,
	//				0.5f);
	//
	//		// Point to our vertex buffer
	//		gl.glVertexPointer(2, GL10.GL_FLOAT, 0, vertexBuffer);
	//
	//		// Draw the vertices as triangle strip
	//		gl.glDrawArrays(GL10.GL_LINE_LOOP, 0, vertices.length / 2);
	//
	//		//Disable the client state before leaving
	//		gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
	//		//        GL.glBegin(GL.GL_LINE_LOOP);
	//		//        GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
	//		//        for (Integer i = 0; i <= 360; i += 5)
	//		//        {
	//		//            double angle = (double)i / 360.0 * Math.PI * 2;
	//		//            GL.glVertex2f(loc.x + (float)Math.sin(angle) * radious, loc.y + (float)Math.cos(angle) * radious);
	//		//        }
	//		//        GL.glEnd();
	//	}


}
