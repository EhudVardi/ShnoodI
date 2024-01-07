package shnoodI;

import java.util.List;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL;

import android.graphics.Color;
import android.graphics.PointF;
import android.opengl.GLES20;

import shnoodI.ShnoodICommon;
import shnoodI.ShnoodICommon.BallData;
import shnoodI.ShnoodICommon.GameTurn;
import shnoodI.ShnoodICommon.Pot;
import shnoodI.ShnoodICommon.Wall;
import shnoodI.ShnoodICommon.vector2d;

public class ShnoodIOpenGL {
	
    public static class OpenGLDraw
    {
        
        public static void Draw2DPoint(PointF p1, Color color)
        {
        	GL.glBegin(GL.GL_POINTS);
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
                GL.glVertex2f(loc.X + (float)Math.sin(angle) * radious, loc.Y + (float)Math.cos(angle) * radious);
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
                GL.glVertex2f(loc.X + (float)Math.sin(angle) * radious, loc.Y + (float)Math.cos(angle) * radious);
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
                Draw2DCircle(pots.get(i).Location.getPointF(), (float)pots.get(i).Radious, Pot.PotColor);
            }


            //draw user interaction result
            vector2d pickRelease = vector2d.Sub(pick, release);
            if (pickRelease.Length() > Constants.EPSILON)
            {
                //draw user PickRelease vector
                //Draw2DLine(bd[0].Location.getPointF(), vector2d.Add(pickRelease, bd[0].Location).getPointF(), Color.White);
                Draw2DArrow(bd[0].Location, vector2d.Add(pickRelease, bd[0].Location), Color.YELLOW, 0.2, true, Math.PI / 8.0);

                //draw predicting hit
                vector2d cueSpeedTemp = new vector2d(bd[0].Speed);
                bd[0].Speed = pickRelease;


                int closestBallIndex;
                double tttMinWithBall = Physics.Physics.GetClosestBallIndexAndTTC(bd[0], bd, out closestBallIndex);


                int closestWallIndex;
                double tttMinWithWall = Physics.Physics.GetClosestWallIndexAndTTC(bd[0], walls, out closestWallIndex);


                int closestWallTipIndex;
                double tttMinWithWallTip = Physics.Physics.GetClosestWallTipIndexAndTTC(bd[0], walls, out closestWallTipIndex);

                double tt = Math.Min(Math.Min(tttMinWithBall, tttMinWithWall), tttMinWithWallTip);


                //done calculating min time with each ball, wall, and walltip, conserving their index.

                if (tt == tttMinWithBall && tt != int.MaxValue)
                {
                    vector2d cuePredictedPosition = vector2d.Add(bd[0].Location, vector2d.Scale(pickRelease, tt));

                    //creating virtual cue ball for the prediction
                    BallData bb1 = new BallData(bd[0]); bb1.Location = cuePredictedPosition;
                    BallData bb2 = bd[closestBallIndex];

                    //
                    //hit with ball Collision reaction
                    vector2d cueSpeedAfter;
                    vector2d targetSpeedAfter;
                    Physics.Physics.CollisionWithBallReaction(bb1, bb2, out cueSpeedAfter, out targetSpeedAfter);
                    //

                    //draw the predicted cue position at hit time
                    //Draw2DCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, bd[0].Color);
                    //- optional- draw a hollow circle on predicted cue and target ball
                    Draw2DHollowCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, Color.Snow);
                    Draw2DHollowCircle(bb2.Location.getPointF(), (float)bd[0].Radious, Color.Black);

                    //draw the cue speed after predicted hit
                    Draw2DArrow(bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bd[0].Radious * 6)), Color.Azure, 0.2, true, Math.PI / 8.0);
                    //draw the target ball speed after predicted hit
                    Draw2DArrow(bb2.Location, vector2d.Add(bb2.Location, targetSpeedAfter.Normal().Scale(bd[0].Radious * 6)), game.turnQueue.Current().Color, 0.2, true, Math.PI / 8.0);

                }
                else if (tt == tttMinWithWall && tt != int.MaxValue)
                {
                    vector2d cuePredictedPosition = vector2d.Add(bd[0].Location, vector2d.Scale(pickRelease, tt));

                    //
                    //hit with wall Collision reaction
                    BallData bb1 = new BallData(bd[0]); bb1.Location = cuePredictedPosition;
                    Wall w = walls[closestWallIndex];

                    //hit with wall coliision reaction
                    vector2d cueSpeedAfter;
                    Physics.Physics.CollisionWithWallReaction(bb1, vector2d.Sub(w.P2, w.P1).Normal(), out cueSpeedAfter);

                    //draw the predicted cue position at hit time
                    //Draw2DCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, bd[0].Color);
                    Draw2DHollowCircle(cuePredictedPosition.getPointF(), (float)bd[0].Radious, Color.Snow);

                    //draw the cue speed after predicted hit
                    Draw2DArrow(bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bd[0].Radious * 6)), Color.Azure, 0.2, true, Math.PI / 8.0);

                }
                else if (tt == tttMinWithWallTip && tt != int.MaxValue)
                {
                    vector2d cuePredictedPosition = vector2d.Add(bd[0].Location, vector2d.Scale(pickRelease, tt));

                    //
                    //hit with wall Collision reaction
                    BallData bb1 = new BallData(bd[0]); bb1.Location = cuePredictedPosition;
                    Wall w = walls[closestWallTipIndex];
                    vector2d P1Ct = vector2d.Sub(cuePredictedPosition, w.P1);

                    vector2d cueSpeedAfter = null;
                    Physics.Physics.CollisionWithPointReaction(bb1, P1Ct, out cueSpeedAfter);

                    //draw the predicted cue position at hit time
                    //Draw2DCircle(cuePredictedPosition.getPointF(), (float)bb1.Radious, bb1.Color);
                    Draw2DHollowCircle(cuePredictedPosition.getPointF(), (float)bb1.Radious, Color.Snow);

                    //draw the cue speed after predicted hit
                    Draw2DArrow(bb1.Location, vector2d.Add(bb1.Location, cueSpeedAfter.Normal().Scale(bb1.Radious * 6)), Color.Azure, 0.2, true, Math.PI / 8.0);
                }




                //restore the original speed of the cue ball.
                bd[0].Speed = new vector2d(cueSpeedTemp);
            }

        }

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


}
