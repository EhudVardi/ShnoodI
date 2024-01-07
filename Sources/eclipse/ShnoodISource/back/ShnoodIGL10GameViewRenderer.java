
//package back;
//
//import java.io.IOException;
//import java.nio.ByteBuffer;
//import java.nio.ByteOrder;
//import java.nio.FloatBuffer;
//import java.util.List;
//import java.util.Vector;
//
//import javax.microedition.khronos.egl.EGLConfig;
//import javax.microedition.khronos.opengles.GL10;
//
//import shnoodI.Common.Ball;
//import shnoodI.Common.Collision;
//import shnoodI.Common.CollisionBallToBallReaction;
//import shnoodI.Common.CollisionTimeAndIndex;
//import shnoodI.Common.Constants;
//import shnoodI.Common.GameState;
//import shnoodI.Common.GamePlayerTurn;
//import shnoodI.Common.Player;
//import shnoodI.Common.Pot;
//import shnoodI.Common.Wall;
//import shnoodI.Common.vector2d;
//import shnoodI.Common.vector2dStatic;
//import shnoodI.Logic.ShnoodIGame;
//import shnoodI.Logic.ShnoodIPhysics;
//import shnoodI.ShndI.TexFont;
//
//
//import android.content.Context;
//import android.graphics.Color;
//import android.graphics.PointF;
//import android.opengl.GLSurfaceView;
//import android.opengl.GLU;
//import android.util.AttributeSet;
//
//public class ShnoodIGL10GameViewRenderer extends GLSurfaceView implements GLSurfaceView.Renderer{
//
//	// Get handle on assets
//	Context mContext;
//
//	TexFont mfont;
//
//	public ShnoodIGame game;
//
//	private double fps = 40;
//
//	long LastRenderTimeStamp = 0;
//	//private long ticksAtLastRender = 0;
//	//private long timerTicks = 0;
//
//	Integer mtableColor = Color.rgb(5, 130, 2);
//
//
//	public ShnoodIGL10GameViewRenderer(Context context) {
//		super(context);
//		setRenderer(this);
//		mContext = context;
//		setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
//	}
//	
//	public ShnoodIGL10GameViewRenderer(Context context,ShnoodIGame game ) {
//		super(context);
//		setRenderer(this);
//		mContext = context;
//		setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
//		
//	}
//
//	public ShnoodIGL10GameViewRenderer(Context context, AttributeSet attrs) {
//		super(context, attrs);
//		mContext = context;
//	}
//
//
//	public void InitGame()
//	{
//		double ballSize = 9;
//		Integer startHP = 100;
//
//		game = new ShnoodIGame();
//		game.friction = 0.01;
//		game.ballPeakHealth = startHP;
//		game.gameTime = 0;
//
//		game.currentCollision = new Collision();
//		Integer PotSize = (int)((double)ballSize * 1.30);
//
//		ResizeBoxSize();
//		//		Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.maxX / 2, game.maxY - 20 * (int)ballSize), Color.WHITE);
//		//		game.bd.add(cue);
//
//
//
//		for (Integer i = 0; i < game.turnQueue.Count(); i++)
//		{
//			Player p = (Player)game.turnQueue.turn.toArray()[i];
//
//			PointF location = new PointF(game.maxX / (game.turnQueue.Count() + 1) * (i + 1) , 6 * (int)ballSize);
//			Vector<Ball> playerNBalls = game.BallSet_Snooker(4, ballSize, startHP, location, p.Color);
//			p.OwnedBalls = playerNBalls;
//
//			game.bd.addAll(playerNBalls);
//		}
//
//		//Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.maxX / 2, game.maxY - 20 * (int)ballSize), Color.WHITE);
//		//Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.maxX / 2, 20 * (int)ballSize), Color.WHITE);
//		//Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.maxX / 4, 20 * (int)ballSize), Color.WHITE);
//		Ball cue = game.BallSet_Single(ballSize, startHP, new PointF(game.maxX / 2, game.maxY - 30 * (int)ballSize), Color.WHITE);
//		game.bd.add(0, cue);
//
//		game.Table_PoolTable((0.6 * (double)PotSize), PotSize, Color.argb(255, 1, 20, 2));
//
//		//cue.SpeedP = new vector2d(-1,-5);
//		//cue.SpeedP = new vector2d(-10,1);
//	}
//
//
//	/* resize of max gameboard dimention */
//	private void ResizeBoxSize()
//	{
//		game.maxX = this.getWidth();
//		game.maxY = this.getHeight();
//
//	}
//
//
//	public void onSurfaceCreated(GL10 gl, EGLConfig config) {
//		init(gl);
//		InitGame();
//	}
//	
//	public void init(GL10 gl)
//	{
//		mfont = new TexFont(mContext, gl);
//		try {
//			//mfont.LoadFontAlt("Colonna MT.bff", gl);
//			//mfont.LoadFont("Colonna MT.bff", gl);
//			mfont.LoadFont("Arial-alpha.bff",gl); 
//		     
//			//mfont.SetScale(0.7f);
//			//mfont.SetPolyColor(Color.red(mtableColor), Color.green(mtableColor) , Color.blue(mtableColor) );
//		} catch (IOException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//	}
//
//	
//	
//	/*
//	//	long framePrevTime = 0;
//	//	long frameCurrTime = 0;
//	//	//main loop?
//	//	@Override
//	//	public void onDrawFrame(GL10 gl) {
//	//			
//	//		    framePrevTime = frameCurrTime;
//	//			frameCurrTime =  System.nanoTime();
//	//
//	//			long diff = frameCurrTime - framePrevTime
//	//			
//	//			double TimeSpanTicksPerSecond = 100000;
//	//			double TimeSpanTicksPerMilliSecond = 100;
//	//			
//	//		    double elapsed = timerTicks - ticksAtLastRender;
//	//		    //double frameTime = (double)TimeSpan.TicksPerSecond / fps;
//	//		    double frameTime = (double)TimeSpanTicksPerSecond / fps;
//	//
//	//	        game.gameTime += (Integer)elapsed;
//	//
//	//
//	//	        if (elapsed < frameTime)
//	//	        {
//	//	        	
//	//	            //lbl_gameTime.ForeColor = game.turnQueue.Current().Color;
//	//	            if (game.gameState == GameState.End)
//	//	            {
//	//	                Player winner = game.turnQueue.GetWinner();
//	//	                //lbl_gameTime.Text = string.Format("{0} Wins. Score {1}", winner.Name, winner.Score);
//	//	                game.gameState = GameState.Stop;
//	//	            }
//	//	            else
//	//	            {
//	//	                //lbl_gameTime.Text = string.Format("{0}'s Turn. S= {1}", game.turnQueue.Current().Name, game.turnQueue.Current().Score);
//	//	            }
//	//	            ticksAtLastRender = timerTicks;
//	//
//	//	            double ttc = game.DoGameLoop();
//	//
//	//	            drawGLMain(gl);
//	//
//	//
//	//	            
//	//	            //this.view.glDraw();
//	//
//	//	            //Thread.sleep((Integer)((frameTime - elapsed) / (double)TimeSpan.TicksPerMillisecond * ttc));
//	//	            try {
//	//					Thread.sleep((Integer)((frameTime - elapsed) / TimeSpanTicksPerMilliSecond * ttc));
//	//				} catch (InterruptedException e) {
//	//					// TODO Auto-generated catch block
//	//					e.printStackTrace();
//	//				}
//	//		        }
//	//
//	//	        timerTicks++;
//	//		
//	//	        framePrevTime = frameCurrTime;
//	//		
//	//		
//	//
//	//	}
//	 */
//
//
//	//main loop?
//	public void onDrawFrame(GL10 gl) {
//
//		Collision currCol = game.DoGameLoop();
//		double ttc = currCol.TTC;
//
//		if (ttc < 0)
//		{
//			//physics error
//
//		}
//		//		while(ttc < shnoodI.Common.Constants.EPSILON)
//		//		{
//		//			ttc = game.DoGameLoop();
//		//		}
//
//		if ( (double)(System.nanoTime() - LastRenderTimeStamp) > ttc * (1000000000.0F / fps))
//			//if ( (double)(System.nanoTime() - LastRenderTimeStamp)  >  ttc / (fps * shnoodI.Common.Constants.EPSILON) )
//			//if (true)
//		{
//			drawGLMain(gl);
//			LastRenderTimeStamp = System.nanoTime();
//
//			//display turn state
//			if (game.gameState == GameState.End)
//			{
//				//declare winner
//				Player winner = game.turnQueue.GetWinner();
//				game.gameState = GameState.Stop;
//			}
//
//		}
//		else
//		{
//			//error
//		}
//	}
//
//
//	// game.gameTime += (Integer)elapsed;
//
//	//this.view.glDraw();
//
//	//Thread.sleep((Integer)((frameTime - elapsed) / (double)TimeSpan.TicksPerMillisecond * ttc));
//	//	            try {
//	//					Thread.sleep((Integer)((frameTime - elapsed) / TimeSpanTicksPerMilliSecond * ttc));
//	//				} catch (InterruptedException e) {
//	//					// TODO Auto-generated catch block
//	//					e.printStackTrace();
//	//				}
//
//
//	//timerTicks++;
//
//
//
//
//	private void drawGLMain(GL10 gl) {
//
//		//Standard
//		gl.glClear( GL10.GL_COLOR_BUFFER_BIT | GL10.GL_DEPTH_BUFFER_BIT );
//
//		gl.glClearColor((float)Color.red(mtableColor) / 255.0f, 
//				(float)Color.green(mtableColor) / 255.0f, 
//				(float)Color.blue(mtableColor) / 255.0f,
//				1.0f);
//
//		gl.glViewport( 0, 0, getWidth(), getHeight() );
//
//		boolean Dimention2D3DSwitch = false;
//
//		if (Dimention2D3DSwitch)
//		{
//			//	    gl.glDisable( GL10.GL_DITHER );
//			//	    gl.glEnable( GL10.GL_DEPTH_TEST );
//			//	    gl.glEnable( GL10.GL_CULL_FACE );
//			//
//			//	    //Set 3D
//			//	    gl.glMatrixMode( GL10.GL_PROJECTION );
//			//	    gl.glLoadIdentity();
//			//	    gluPerspective( gl);    
//			//
//			//
//			//
//			//	    draw3D(gl);
//
//		}
//		else
//		{
//			//gl.glDisable( GL10.GL_CULL_FACE );
//			//gl.glDisable( GL10.GL_DEPTH_TEST );
//
//			//Set 2D
//			//			gl.glMatrixMode( GL10.GL_PROJECTION );
//			//			gl.glLoadIdentity();
//			gluOrtho2D(gl);
//			gl.glMatrixMode( GL10.GL_MODELVIEW );
//			gl.glLoadIdentity();
//
//			draw2D(gl);
//		}
//	}
//
//	public void onSurfaceChanged(GL10 gl, int width, int height) {
//
//		//		this.ResizeBoxSize();
//		//		InitGame();
//	}
//
//
//	public void draw2D(GL10 gl)
//	{
//		Draw2DScene(gl, game);
//	};
//
//
//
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
//			Draw2DCircle(gl, pots.get(i).Location.getPointF(), (float)pots.get(i).Radious, pots.get(0).PotColor);
//		}
//
//
//		//draw some text
//		String text = "I Love You Shani";
//		mfont.SetCursor(2, 250);
//		mfont.SetPolyColor(1.0f, 0.0f, 0.0f);
//		mfont.Print(gl, text);
//	      
//		
//
////		String[] scoreStrings = this.game.turnQueue.getGamePlayersScore();
////
////		for (int i=0; i< scoreStrings.length ; i++)
////		{
////			int x = (this.getWidth() - mfont.GetTextLength(scoreStrings[i])) / 2;
////			int y = this.getHeight() - mfont.GetTextHeight() * 2 - i * mfont.GetTextHeight();
////
////			Draw2DText(gl, scoreStrings[i], x, y);
////		}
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
//		mfont.PrintAt(gl, text, x, y);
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
//
//
//	//endregion GL shnoodi shapes
//
//
//	public void draw3D(GL10 gl) { };
//
//
//
//
//
//
//	/**
//	 * Sets the projection to the ortho matrix
//	 */
//	public void gluOrtho2D(GL10 gl){
//		gl.glMatrixMode( GL10.GL_PROJECTION );
//		gl.glLoadIdentity();
//		GLU.gluOrtho2D( gl, 0, getWidth(), 0, getHeight() );
//	}
//
//	/**
//	 * Sets the projection to the perspective matrix
//	 */
//	public void gluPerspective(GL10 gl){
//		gl.glMatrixMode( GL10.GL_PROJECTION );
//		gl.glLoadIdentity();
//		float aspectRatio = (float)getWidth() / getHeight();
//		GLU.gluPerspective( gl, 67, aspectRatio, 1, 100 );
//	}
//
//	/**
//	 * Sets the projection to the perspective matrix
//	 */
//	public void gluPerspective(GL10 gl, float near, float far){
//		gl.glMatrixMode( GL10.GL_PROJECTION );
//		gl.glLoadIdentity();
//		float aspectRatio = (float)getWidth() / getHeight();
//		GLU.gluPerspective( gl, 67, aspectRatio, near, far );
//	}
//
//	/**
//	 * Sets the projection to the model view matrix
//	 */
//	public void gluLookAt(GL10 gl, 
//			float positionX, float positionY, float positionZ,
//			float zentrumX, float zentrumY, float zentrumZ,
//			float upX, float upY, float upZ ){
//
//		gl.glMatrixMode( GL10.GL_MODELVIEW );
//		gl.glLoadIdentity();
//		GLU.gluLookAt( gl,positionX, positionY, positionZ, zentrumX, zentrumY, zentrumZ, upX, upY, upZ );
//	}
//
//
//
//
//
//	//	public void afasf(GL10 gl)
//	//	{
//	//		// Create an empty, mutable bitmap
//	//		Bitmap bitmap = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_4444);
//	//		// get a canvas to paint over the bitmap
//	//		Canvas canvas = new Canvas(bitmap);
//	//		bitmap.eraseColor(0);
//	//
//	//		// get a background image from resources
//	//		// note the image format must match the bitmap format
//	//		//Drawable background = context.getResources().getDrawable(R.drawable.background);
//	//		//background.setBounds(0, 0, 256, 256);
//	//		//background.draw(canvas); // draw the background to our bitmap
//	//
//	//		// Draw the text
//	//		Paint textPaint = new Paint();
//	//		textPaint.setTextSize(32);
//	//		textPaint.setAntiAlias(true);
//	//		textPaint.setARGB(0xff, 0x00, 0x00, 0x00);
//	//		// draw the text centered
//	//		canvas.drawText("Hello World", 16,112, textPaint);
//	//
//	//		//Generate one texture pointer...
//	//		gl.glGenTextures(1, textures, 0);
//	//		//...and bind it to our array
//	//		gl.glBindTexture(GL10.GL_TEXTURE_2D, textures[0]);
//	//
//	//		//Create Nearest Filtered Texture
//	//		gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_MIN_FILTER, GL10.GL_NEAREST);
//	//		gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_MAG_FILTER, GL10.GL_LINEAR);
//	//
//	//		//Different possible texture parameters, e.g. GL10.GL_CLAMP_TO_EDGE
//	//		gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_WRAP_S, GL10.GL_REPEAT);
//	//		gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_WRAP_T, GL10.GL_REPEAT);
//	//
//	//		//Use the Android GLUtils to specify a two-dimensional texture image from our bitmap
//	//		GLUtils.texImage2D(GL10.GL_TEXTURE_2D, 0, bitmap, 0);
//	//
//	//		//Clean up
//	//		bitmap.recycle();
//	//	}
//
//
//
//}
//
