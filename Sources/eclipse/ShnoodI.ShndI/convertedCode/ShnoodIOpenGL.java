package convertedCode;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.List;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL;
import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Ball;
import shnoodI.Common.GamePlayerTurn;
import shnoodI.Common.Pot;
import shnoodI.Common.Wall;
import shnoodI.Common.vector2d;
import shnoodI.Logic.ShnoodIGame;

import android.graphics.Color;
import android.graphics.PointF;
import android.opengl.GLES20;
import android.opengl.GLU;
import android.opengl.GLUtils;

public class ShnoodIOpenGL {
	
	public static class OpenGLDraw
    {
        
        public static void Draw2DPoint(PointF p1, Color color)
        {
//        	  GL.glBegin(GLES20.GL_POINTS);
//            GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
//            GL.glVertex2f(p1.x + 0.5f, p1.y + 0.5f);
//            GL.glEnd();
        }

        public static void Draw2DLine(PointF p1, PointF p2, Color color)
        {
//            GL.glBegin(GL.GL_LINES);
//            GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
//            GL.glVertex2f(p1.x, p1.y); GL.glVertex2f(p2.x, p2.y);
//            GL.glEnd();
        }

        public static void Draw2DArrow(vector2d p1, vector2d p2, Color color, double tipSize, Boolean ratioToLength, double angle)
        {
//            Draw2DLine(p1.getPointF(), p2.getPointF(), color);//draw main line
//            if (ratioToLength)
//            {
//                vector2d tipTemplate = vector2d.Sub(p2, p1).Scale(tipSize).RotateLeft(Math.PI);
//                Draw2DLine(p2.getPointF(), vector2d.Add(p2, vector2d.RotateLeft(tipTemplate, angle)).getPointF(), color);//draw left tip
//                Draw2DLine(p2.getPointF(), vector2d.Add(p2, vector2d.RotateRight(tipTemplate, angle)).getPointF(), color);//draw left tip
//            }
//            else
//            {
//                vector2d tipTemplate = vector2d.Sub(p2, p1).Normal().Scale(tipSize).RotateLeft(Math.PI);
//                Draw2DLine(p2.getPointF(), vector2d.Add(p2, vector2d.RotateLeft(tipTemplate, angle)).getPointF(), color);//draw left tip
//                Draw2DLine(p2.getPointF(), vector2d.Add(p2, vector2d.RotateRight(tipTemplate, angle)).getPointF(), color);//draw left tip
//            }
        }

        public static void Draw2DRectangle(PointF p1, PointF p2, Color color)
        {

//            GL.glBegin(GL.GL_QUADS);
//            GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
//            GL.glVertex2f(p1.x, p1.y); GL.glVertex2f(p2.X, p1.Y); GL.glVertex2f(p2.X, p2.Y); GL.glVertex2f(p1.X, p2.Y);
//            GL.glEnd();

        }

        public static void Draw2DHollowRectangle(PointF p1, PointF p2, Color color)
        {
//            GL.glBegin(GL.GL_LINE_LOOP);
//            GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
//            GL.glVertex2f(p1.x, p1.y); GL.glVertex2f(p2.x, p1.y); GL.glVertex2f(p2.x, p2.y); GL.glVertex2f(p1.x, p2.y);
//            GL.glEnd();
        }

        public static void Draw2DCircle(GL10 gl, PointF loc, float radious, int color)
        {
        	int complexity = 360;
        	FloatBuffer vertexBuffer;
        	float[] vertices;
        	//calc vertices of circle
			List<Float> verticesList = new Vector<Float>(); 
			
			//vertices = new float[(complexity + 1) * 3];
			
			verticesList.add(loc.x); 
			verticesList.add(loc.y); 
			//verticesList.add(0f);
			
            for (int i = 0; i < complexity + 1 ; i++)
            {
                double angle = (double)i / complexity * Math.PI * 2;
                
                verticesList.add(loc.x + (float)Math.sin(angle) * radious);
                verticesList.add(loc.y + (float)Math.cos(angle) * radious);
                //verticesList.add(0f);
            }
            
            vertices = new float[verticesList.size()];
            for (int i = 0; i < verticesList.size(); i++)
            {
            	vertices[i] = verticesList.get(i);
            }
            
            
			// a float has 4 bytes so we allocate for each coordinate 4 bytes
			ByteBuffer vertexByteBuffer = ByteBuffer.allocateDirect(vertices.length * 4);
			vertexByteBuffer.order(ByteOrder.nativeOrder());

			// allocates the memory from the byte buffer
			vertexBuffer = vertexByteBuffer.asFloatBuffer();

			// fill the vertexBuffer with the vertices
			vertexBuffer.put(vertices);

			// set the cursor position to the beginning of the buffer
			vertexBuffer.position(0);
			
			
			gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);

			// set the colour for the triangle
			gl.glColor4f(0.0f, 1.0f, 0.0f, 0.5f);

			// Point to our vertex buffer
			gl.glVertexPointer(2, GL10.GL_FLOAT, 0, vertexBuffer);
			
			// Draw the vertices as triangle strip
			gl.glDrawArrays(GL10.GL_TRIANGLE_FAN, 0, vertices.length / 2);

			//Disable the client state before leaving
			gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
        }

        public static void Draw2DHollowCircle(PointF loc, float radious, Color color)
        {
//            GL.glBegin(GL.GL_LINE_LOOP);
//            GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
//            for (int i = 0; i <= 360; i += 5)
//            {
//                double angle = (double)i / 360.0 * Math.PI * 2;
//                GL.glVertex2f(loc.x + (float)Math.sin(angle) * radious, loc.y + (float)Math.cos(angle) * radious);
//            }
//            GL.glEnd();
        }
        

        
        public static void Draw2DScene(GL10 gl, ShnoodIGame game)
        {
            Vector<Ball> bd = game.bd;
            Vector<Wall> walls = game.walls;
            Vector<Pot> pots = game.pots;
            vector2d pick = game.pick;
            vector2d release = game.release;
            GamePlayerTurn turn = game.turnQueue;

            //draw balls
            for (int i = 0; i < bd.size(); i++)
            {
                Draw2DCircle(gl, bd.get(i).Location.getPointF(), (float)bd.get(i).Radious, bd.get(i).Color);
            }

//            //draw walls
//            for (int i = 0; i < walls.size(); i++)
//            {
//                Draw2DLine(walls.get(i).P1.getPointF(), walls.get(i).P2.getPointF(), Color.WHITE);
//                //Draw2DArrow(walls[i].P1, walls[i].P2, Color.WhiteSmoke, 10, false, Math.PI / 8.0);
//            }

            //draw pots
            for (int i = 0; i < pots.size(); i++)
            {
                Draw2DCircle(gl, pots.get(i).Location.getPointF(), (float)pots.get(i).Radious, pots.get(0).PotColor);
            }


//            //draw user interaction result
//            vector2d pickRelease = vector2d.Sub(pick, release);
//            if (pickRelease.Length() > Constants.EPSILON)
//            {
//                //draw user PickRelease vector
//                //Draw2DLine(bd[0].Location.getPointF(), vector2d.Add(pickRelease, bd[0].Location).getPointF(), Color.White);
//                Draw2DArrow(bd.get(0).Location, vector2d.Add(pickRelease, bd.get(0).Location), Color.YELLOW, 0.2, true, Math.PI / 8.0);
//
//                //draw predicting hit
//                vector2d cueSpeedTemp = new vector2d(bd.get(0).Speed);
//                bd.get(0).Speed = pickRelease;
//
//
//                Integer closestBallIndex;
//                double tttMinWithBall = ShnoodIPhysics.GetClosestBallIndexAndTTC(bd.get(0), bd, closestBallIndex);
//
//
//                Integer closestWallIndex;
//                double tttMinWithWall = ShnoodIPhysics.GetClosestWallIndexAndTTC(bd.get(0), walls, closestWallIndex);
//
//
//                Integer closestWallTipIndex;
//                double tttMinWithWallTip = ShnoodIPhysics.GetClosestWallTipIndexAndTTC(bd.get(0), walls, closestWallTipIndex);
//
//                double tt = Math.min(Math.min(tttMinWithBall, tttMinWithWall), tttMinWithWallTip);
//
//
//                //done calculating min time with each ball, wall, and walltip, conserving their index.
//
//                if (tt == tttMinWithBall && tt != Integer.MAX_VALUE)
//                {
//                    vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));
//
//                    //creating virtual cue ball for the prediction
//                    BallData bb1 = new BallData(bd.get(0)); bb1.Location = cuePredictedPosition;
//                    BallData bb2 = bd.get(closestBallIndex);
//
//                    //
//                    //hit with ball Collision reaction
//                    vector2d cueSpeedAfter;
//                    vector2d targetSpeedAfter;
//                    ShnoodIPhysics.CollisionWithBallReaction(bb1, bb2, cueSpeedAfter, targetSpeedAfter);
//                    //
//
//                    //draw the predicted cue position at hit time
//                    //Draw2DCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, bd[0].Color);
//                    //- optional- draw a hollow circle on predicted cue and target ball
//                    Draw2DHollowCircle(cuePredictedPosition.getPointF(), (float)bd.get(0).Radious, Color.WHITE);
//                    Draw2DHollowCircle(bb2.Location.getPointF(), (float)bd.get(0).Radious, Color.BLACK);
//
//                    //draw the cue speed after predicted hit
//                    Draw2DArrow(bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), Color.YELLOW, 0.2, true, Math.PI / 8.0);
//                    //draw the target ball speed after predicted hit
//                    Draw2DArrow(bb2.Location, vector2d.Add(bb2.Location, targetSpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), game.turnQueue.Current().Color, 0.2, true, Math.PI / 8.0);
//
//                }
//                else if (tt == tttMinWithWall && tt != Integer.MAX_VALUE)
//                {
//                    vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));
//
//                    //
//                    //hit with wall Collision reaction
//                    BallData bb1 = new BallData(bd.get(0)); bb1.Location = cuePredictedPosition;
//                    Wall w = walls.get(closestWallIndex);
//
//                    //hit with wall coliision reaction
//                    vector2d cueSpeedAfter;
//                    ShnoodIPhysics.CollisionWithWallReaction(bb1, vector2d.Sub(w.P2, w.P1).Normal(), cueSpeedAfter);
//
//                    //draw the predicted cue position at hit time
//                    //Draw2DCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, bd[0].Color);
//                    Draw2DHollowCircle(cuePredictedPosition.getPointF(), (float)bd.get(0).Radious, Color.WHITE);
//
//                    //draw the cue speed after predicted hit
//                    Draw2DArrow(bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), Color.WHITE, 0.2, true, Math.PI / 8.0);
//
//                }
//                else if (tt == tttMinWithWallTip && tt != Integer.MAX_VALUE)
//                {
//                    vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));
//
//                    //
//                    //hit with wall Collision reaction
//                    BallData bb1 = new BallData(bd.get(0)); bb1.Location = cuePredictedPosition;
//                    Wall w = walls.get(closestWallTipIndex);
//                    vector2d P1Ct = vector2d.Sub(cuePredictedPosition, w.P1);
//
//                    vector2d cueSpeedAfter = null;
//                    ShnoodIPhysics.CollisionWithPointReaction(bb1, P1Ct, cueSpeedAfter);
//
//                    //draw the predicted cue position at hit time
//                    //Draw2DCircle(cuePredictedPosition.getPointF(), (float)bb1.Radious, bb1.Color);
//                    Draw2DHollowCircle(cuePredictedPosition.getPointF(), (float)bb1.Radious, Color.WHITE);
//
//                    //draw the cue speed after predicted hit
//                    Draw2DArrow(bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bb1.Radious * 6)), Color.WHITE, 0.2, true, Math.PI / 8.0);
//                }
//
//
//
//
//                //restore the original speed of the cue ball.
//                bd.get(0).Speed = new vector2d(cueSpeedTemp);
//            }

        }

    }
	
	
	
	/*public static class OpenGLDraw
    {
        
        public static void Draw2DPoint(PointF p1, Color color)
        {
        	GL.glBegin(GLES20.GL_POINTS);
            GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
            GL.glVertex2f(p1.x + 0.5f, p1.y + 0.5f);
            GL.glEnd();
        }

        public static void Draw2DLine(PointF p1, PointF p2, Color color)
        {
            GL.glBegin(GL.GL_LINES);
            GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
            GL.glVertex2f(p1.x, p1.y); GL.glVertex2f(p2.x, p2.y);
            GL.glEnd();
        }

        public static void Draw2DArrow(vector2d p1, vector2d p2, Color color, double tipSize, Boolean ratioToLength, double angle)
        {
            Draw2DLine(p1.getPointF(), p2.getPointF(), color);//draw main line
            if (ratioToLength)
            {
                vector2d tipTemplate = vector2d.Sub(p2, p1).Scale(tipSize).RotateLeft(Math.PI);
                Draw2DLine(p2.getPointF(), vector2d.Add(p2, vector2d.RotateLeft(tipTemplate, angle)).getPointF(), color);//draw left tip
                Draw2DLine(p2.getPointF(), vector2d.Add(p2, vector2d.RotateRight(tipTemplate, angle)).getPointF(), color);//draw left tip
            }
            else
            {
                vector2d tipTemplate = vector2d.Sub(p2, p1).Normal().Scale(tipSize).RotateLeft(Math.PI);
                Draw2DLine(p2.getPointF(), vector2d.Add(p2, vector2d.RotateLeft(tipTemplate, angle)).getPointF(), color);//draw left tip
                Draw2DLine(p2.getPointF(), vector2d.Add(p2, vector2d.RotateRight(tipTemplate, angle)).getPointF(), color);//draw left tip
            }
        }

        public static void Draw2DRectangle(PointF p1, PointF p2, Color color)
        {

            GL.glBegin(GL.GL_QUADS);
            GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
            GL.glVertex2f(p1.x, p1.y); GL.glVertex2f(p2.X, p1.Y); GL.glVertex2f(p2.X, p2.Y); GL.glVertex2f(p1.X, p2.Y);
            GL.glEnd();

        }

        public static void Draw2DHollowRectangle(PointF p1, PointF p2, Color color)
        {
            GL.glBegin(GL.GL_LINE_LOOP);
            GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
            GL.glVertex2f(p1.x, p1.y); GL.glVertex2f(p2.x, p1.y); GL.glVertex2f(p2.x, p2.y); GL.glVertex2f(p1.x, p2.y);
            GL.glEnd();
        }

        public static void Draw2DCircle(PointF loc, float radious, Color color)
        {
            GL.glBegin(GL.GL_TRIANGLE_FAN);
            GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
            GL.glVertex2f(loc.x, loc.y);
            for (int i = 0; i <= 360; i += 5)
            {
                double angle = (double)i / 360.0 * Math.PI * 2;
                GL.glVertex2f(loc.x + (float)Math.sin(angle) * radious, loc.y + (float)Math.cos(angle) * radious);
            }

            GL.glEnd();
        }

        public static void Draw2DHollowCircle(PointF loc, float radious, Color color)
        {
            GL.glBegin(GL.GL_LINE_LOOP);
            GL.glColor3ub(color.RED, color.GREEN, color.BLUE);
            for (int i = 0; i <= 360; i += 5)
            {
                double angle = (double)i / 360.0 * Math.PI * 2;
                GL.glVertex2f(loc.x + (float)Math.sin(angle) * radious, loc.y + (float)Math.cos(angle) * radious);
            }
            GL.glEnd();
        }
        

        
        public static void Draw2DScene(ShnoodIGame game)
        {
            Vector<BallData> bd = game.bd;
            Vector<Wall> walls = game.walls;
            Vector<Pot> pots = game.pots;
            vector2d pick = game.pick;
            vector2d release = game.release;
            GameTurn turn = game.turnQueue;


            GL.glClearColor(0.0f, 0.65f, 0.0f, 0.0f);
            GL.glClear(GL.GL_COLOR_BUFFER_BIT);

            //draw balls
            for (int i = 0; i < bd.size(); i++)
            {
                Draw2DCircle(bd.get(i).Location.getPointF(), (float)bd.get(i).Radious, bd.get(i).Color);
            }

            //draw walls
            for (int i = 0; i < walls.size(); i++)
            {
                Draw2DLine(walls.get(i).P1.getPointF(), walls.get(i).P2.getPointF(), Color.WHITE);
                //Draw2DArrow(walls[i].P1, walls[i].P2, Color.WhiteSmoke, 10, false, Math.PI / 8.0);
            }

            //draw pots
            for (int i = 0; i < pots.size(); i++)
            {
                Draw2DCircle(pots.get(i).Location.getPointF(), (float)pots.get(i).Radious, pots.get(0).PotColor);
            }


            //draw user interaction result
            vector2d pickRelease = vector2d.Sub(pick, release);
            if (pickRelease.Length() > Constants.EPSILON)
            {
                //draw user PickRelease vector
                //Draw2DLine(bd[0].Location.getPointF(), vector2d.Add(pickRelease, bd[0].Location).getPointF(), Color.White);
                Draw2DArrow(bd.get(0).Location, vector2d.Add(pickRelease, bd.get(0).Location), Color.YELLOW, 0.2, true, Math.PI / 8.0);

                //draw predicting hit
                vector2d cueSpeedTemp = new vector2d(bd.get(0).Speed);
                bd.get(0).Speed = pickRelease;


                Integer closestBallIndex;
                double tttMinWithBall = ShnoodIPhysics.GetClosestBallIndexAndTTC(bd.get(0), bd, closestBallIndex);


                Integer closestWallIndex;
                double tttMinWithWall = ShnoodIPhysics.GetClosestWallIndexAndTTC(bd.get(0), walls, closestWallIndex);


                Integer closestWallTipIndex;
                double tttMinWithWallTip = ShnoodIPhysics.GetClosestWallTipIndexAndTTC(bd.get(0), walls, closestWallTipIndex);

                double tt = Math.min(Math.min(tttMinWithBall, tttMinWithWall), tttMinWithWallTip);


                //done calculating min time with each ball, wall, and walltip, conserving their index.

                if (tt == tttMinWithBall && tt != Integer.MAX_VALUE)
                {
                    vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));

                    //creating virtual cue ball for the prediction
                    BallData bb1 = new BallData(bd.get(0)); bb1.Location = cuePredictedPosition;
                    BallData bb2 = bd.get(closestBallIndex);

                    //
                    //hit with ball Collision reaction
                    vector2d cueSpeedAfter;
                    vector2d targetSpeedAfter;
                    ShnoodIPhysics.CollisionWithBallReaction(bb1, bb2, cueSpeedAfter, targetSpeedAfter);
                    //

                    //draw the predicted cue position at hit time
                    //Draw2DCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, bd[0].Color);
                    //- optional- draw a hollow circle on predicted cue and target ball
                    Draw2DHollowCircle(cuePredictedPosition.getPointF(), (float)bd.get(0).Radious, Color.WHITE);
                    Draw2DHollowCircle(bb2.Location.getPointF(), (float)bd.get(0).Radious, Color.BLACK);

                    //draw the cue speed after predicted hit
                    Draw2DArrow(bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), Color.YELLOW, 0.2, true, Math.PI / 8.0);
                    //draw the target ball speed after predicted hit
                    Draw2DArrow(bb2.Location, vector2d.Add(bb2.Location, targetSpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), game.turnQueue.Current().Color, 0.2, true, Math.PI / 8.0);

                }
                else if (tt == tttMinWithWall && tt != Integer.MAX_VALUE)
                {
                    vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));

                    //
                    //hit with wall Collision reaction
                    BallData bb1 = new BallData(bd.get(0)); bb1.Location = cuePredictedPosition;
                    Wall w = walls.get(closestWallIndex);

                    //hit with wall coliision reaction
                    vector2d cueSpeedAfter;
                    ShnoodIPhysics.CollisionWithWallReaction(bb1, vector2d.Sub(w.P2, w.P1).Normal(), cueSpeedAfter);

                    //draw the predicted cue position at hit time
                    //Draw2DCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, bd[0].Color);
                    Draw2DHollowCircle(cuePredictedPosition.getPointF(), (float)bd.get(0).Radious, Color.WHITE);

                    //draw the cue speed after predicted hit
                    Draw2DArrow(bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bd.get(0).Radious * 6)), Color.WHITE, 0.2, true, Math.PI / 8.0);

                }
                else if (tt == tttMinWithWallTip && tt != Integer.MAX_VALUE)
                {
                    vector2d cuePredictedPosition = vector2d.Add(bd.get(0).Location, vector2dStatic.Scale(pickRelease, tt));

                    //
                    //hit with wall Collision reaction
                    BallData bb1 = new BallData(bd.get(0)); bb1.Location = cuePredictedPosition;
                    Wall w = walls.get(closestWallTipIndex);
                    vector2d P1Ct = vector2d.Sub(cuePredictedPosition, w.P1);

                    vector2d cueSpeedAfter = null;
                    ShnoodIPhysics.CollisionWithPointReaction(bb1, P1Ct, cueSpeedAfter);

                    //draw the predicted cue position at hit time
                    //Draw2DCircle(cuePredictedPosition.getPointF(), (float)bb1.Radious, bb1.Color);
                    Draw2DHollowCircle(cuePredictedPosition.getPointF(), (float)bb1.Radious, Color.WHITE);

                    //draw the cue speed after predicted hit
                    Draw2DArrow(bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bb1.Radious * 6)), Color.WHITE, 0.2, true, Math.PI / 8.0);
                }




                //restore the original speed of the cue ball.
                bd.get(0).Speed = new vector2d(cueSpeedTemp);
            }

        }

    }

*/
}
//	
//    public static class OpenGLShapes
//    {
//        public static Triangle[] getCircle(int Complexity, float Radious)
//        {
//            Triangle[] circle = new Triangle[Complexity];
//            double angleDiff = Math.PI * 2 / Complexity;
//            for (int i = 0; i < Complexity; i++)
//            {
//                double angle = i * angleDiff;
//                double angleN = (i+1) *angleDiff;
//                circle[i] = new Triangle();
//                circle[i].vert1 = new Vertics(0.0f, 0.0f, 0.0f);
//                circle[i].vert2 = new Vertics((float)Math.Cos(angle) * Radious, (float)Math.Sin(angle) * Radious, 0.0f);
//                circle[i].vert3 = new Vertics((float)Math.Cos(angleN) * Radious, (float)Math.Sin(angleN) * Radious, 0.0f);
//            }
//
//            return circle;
//        }
//
//    }
//
//
//
//
//    public class Vertics
//    {
//        public float x 
//        public float y 
//        public float z 
//
//        public Vertics(float x, float y, float z)
//        {
//            this.x = x;
//            this.y = y;
//            this.z = z;
//        }
//
//        public Vertics()
//        {
//        }
//    }
//
//    public class Triangle
//    {
//        public Vertics vert1 
//        public Vertics vert2 
//        public Vertics vert3 
//
//        public Triangle(Vertics vert1, Vertics vert2, Vertics vert3)
//        {
//            this.vert1 = vert1;
//            this.vert2 = vert2;
//            this.vert3 = vert3;
//        }
//
//        public Triangle()
//        {
//
//        }
//    }


