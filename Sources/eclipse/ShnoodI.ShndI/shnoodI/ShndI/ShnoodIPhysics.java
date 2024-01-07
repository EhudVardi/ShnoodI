package shnoodI.ShndI;

import java.util.Vector;

import shnoodI.Common.Ball;
import shnoodI.Common.Constants;
import shnoodI.Common.Funcs;
import shnoodI.Common.Wall;
import shnoodI.Common.vector2d;
import shnoodI.Common.vector2dStatic;

public class ShnoodIPhysics {

    /// <summary>
    /// Returns the amount of frames untill a collision will occur
    /// </summary>
    /// <returns></returns>
    public static double timeToCollision(Vector<Ball> bd, Vector<Wall> walls, Integer closestHitBallIndex, Integer hitWithBallWallWalltip, Integer targetIndex)
    {

        double tt = Integer.MAX_VALUE;

        closestHitBallIndex = -1;
        hitWithBallWallWalltip = -1; //ball=0|wall=1|walltip=2
        targetIndex = -1;

        for (Integer i = 0; i < bd.size(); i++)
        {
            Integer closestBallIndex = -1;
            Integer closestWallIndex = -1;
            Integer closestWallTipIndex = -1;
            double tttMinWithBall = GetClosestBallIndexAndTTC(bd.get(i),bd, closestBallIndex);
            double tttMinWithWall = GetClosestWallIndexAndTTC(bd.get(i), walls, closestWallIndex);
            double tttMinWithWallTip = GetClosestWallTipIndexAndTTC(bd.get(i), walls, closestWallTipIndex);

            double minTotal = Math.min(Math.min(tttMinWithBall, tttMinWithWall), tttMinWithWallTip);

            if (tt > minTotal)
            {
                tt = minTotal;
                closestHitBallIndex = i;
                if (minTotal == tttMinWithBall)
                {
                    hitWithBallWallWalltip = 0;
                    targetIndex = closestBallIndex;
                }
                else if (minTotal == tttMinWithWall)
                {
                    hitWithBallWallWalltip = 1;
                    targetIndex = closestWallIndex;
                }
                else // (minTotal == tttMinWithWallTip)
                {
                    hitWithBallWallWalltip = 2;
                    targetIndex = closestWallTipIndex;
                }
            }
        }


        return tt;
    }


    /// <summary>
    /// get the ttc and index to the closest walltip, relative to the ball
    /// </summary>
    /// <param name="b">the ball</param>
    /// <param name="walls">the list of walls which has the wall tip</param>
    /// <param name="closestWallTipIndex">returned, the closest walltip index in the given list</param>
    /// <returns></returns>
    public static double GetClosestWallTipIndexAndTTC(Ball b, Vector<Wall> walls, Integer closestWallTipIndex)
    {
        //calculate time to hit with any wall's first point
        closestWallTipIndex = -1;
        double tttMinWithWallTip = Integer.MAX_VALUE;
        for (Integer k = 0; k < walls.size(); k++)
        {
            Wall w = walls.get(k);

            if (MovingToPoint(b, w.P1))
            {
                double xp = w.P1.X;
                double yp = w.P1.Y;
                double x1 = b.Location.X;
                double y1 = b.Location.Y;
                double vx = b.Speed.X; //+(rand.NextDouble() - 0.5) * EPSILON;
                double vy = b.Speed.Y; //+(rand.NextDouble() - 0.5) * EPSILON;
                double r = b.Radious;

                double aa = Funcs.pow2(vx) + Funcs.pow2(vy);
                double bb = 2 * ((x1 - xp) * vx + (y1 - yp) * vy);
                double cc = Funcs.pow2(x1 - xp) + Funcs.pow2(y1 - yp) - Funcs.pow2(r);

                double descriminant = Funcs.pow2(bb) - 4 * aa * cc;

                if (descriminant >= 0.0)
                {
                    descriminant = Math.sqrt(descriminant);
                    double tt1 = (-bb + descriminant) / (2 * aa);
                    double tt2 = (-bb - descriminant) / (2 * aa);

                    double absMin = Integer.MAX_VALUE;
                    if (tt1 > 0F + Constants.EPSILON /*&& tt1 <= 1F*/)
                    {
                        absMin = tt1;
                        //tt = Math.Min(tt1, tt);
                    }
                    if (tt2 > 0F + Constants.EPSILON /*&& tt2 <= 1F*/)
                    {
                        absMin = Math.min(tt2, absMin);
                        //tt = Math.Min(tt2, tt);
                    }

                    if (tttMinWithWallTip > absMin)
                    {
                        //bool movingToWalltip = vector2d.Dot(vector2d.LeftPerp(vector2d.Sub(w.P2, w.P1).Normal()), b.Speed) < 0 ? true : false;

                        tttMinWithWallTip = absMin;
                        closestWallTipIndex = k;
                    }

                }
            }
        }
        return tttMinWithWallTip;
    }

    /// <summary>
    /// get the ttc and index to the closest wall, relative to the ball
    /// </summary>
    /// <param name="b">the ball</param>
    /// <param name="walls">the list of walls</param>
    /// <param name="closestWallIndex">returned, the closest wall index in the given list</param>
    /// <returns></returns>
    public static double GetClosestWallIndexAndTTC(Ball b, Vector<Wall> walls, Integer closestWallIndex)
    {
        //calculate time to hit with any wall
        closestWallIndex = -1;
        double tttMinWithWall = Integer.MAX_VALUE;

        for (Integer k = 0; k < walls.size(); k++)
        {
            Wall w = walls.get(k);
            vector2d P1P2n = vector2d.Sub(w.P2, w.P1).Normal();

            if (MovingToWall(b, w))
            {
                //calculate time to hit with any wall left side method 2
                double xxc = b.Location.X;
                double yyc = b.Location.Y;
                double xxvc = b.Speed.X;
                double yyvc = b.Speed.Y;
                double xx1 = w.P1.X;
                double yy1 = w.P1.Y;
                double xx2 = w.P2.X;
                double yy2 = w.P2.Y;


                double tttt = (-b.Radious * Math.sqrt(Funcs.pow2(yy2 - yy1) + Funcs.pow2(xx2 - xx1)) + (xxc - xx1) * (yy2 - yy1) + (yyc - yy1) * (xx1 - xx2))
                                / (xxvc * (yy1 - yy2) + yyvc * (xx2 - xx1));

                vector2d Ct = vector2d.Add(b.Location, vector2dStatic.Scale(b.Speed, tttt));
                vector2d P1Ct = vector2d.Sub(Ct, w.P1);
                vector2d P2Ct = vector2d.Sub(Ct, w.P2);

                if (tttt > 0.0)
                {
                    Boolean inSegmentRange = vector2d.Dot(P1P2n, P1Ct) > 0.0 && vector2d.Dot(P1P2n, P2Ct) < 0.0;
                    if (inSegmentRange)
                    {
                        if (tttMinWithWall > tttt)
                        {
                            tttMinWithWall = tttt;
                            closestWallIndex = k;
                        }
                    }
                }
            }
        
        }

        return tttMinWithWall;
    }

    /// <summary>
    /// get the ttc and index to the closest ball, relative to the ball.
    /// the method considers that the ball may be contained in the given ball list.
    /// </summary>
    /// <param name="b">the ball</param>
    /// <param name="bd">the list of balls</param>
    /// <param name="closestBallIndex">returned, the closest ball index in the given list</param>
    /// <returns></returns>
    public static double GetClosestBallIndexAndTTC(Ball b, Vector<Ball> bd, Integer closestBallIndex)
    {
        double A, B, C, D, DISC;
        closestBallIndex = -1;
        double tttMinWithBall = Integer.MAX_VALUE;

        Integer i = bd.indexOf(b);
        for (Integer j = i + 1; j < bd.size(); j++)
        {
            if (j != i)
            {
                if (MovingToBall(b, bd.get(j)))
                {
                    double x1 = b.Location.X;
                    double y1 = b.Location.Y;
                    double x2 = bd.get(j).Location.X;
                    double y2 = bd.get(j).Location.Y;
                    double vx1 = b.Speed.X;
                    double vy1 = b.Speed.Y;
                    double vx2 = bd.get(j).Speed.X;
                    double vy2 = bd.get(j).Speed.Y;
                    double r1 = b.Radious;
                    double r2 = bd.get(j).Radious;

                    /* Breaking down the formula for t */
                    A = Funcs.pow2(vx1) + Funcs.pow2(vy1) - 2 * vx1 * vx2 + Funcs.pow2(vx2) - 2 * vy1 * vy2 + Funcs.pow2(vy2);
                    B = -x1 * vx1 - y1 * vy1 + vx1 * x2 + vy1 * y2 + x1 * vx2 - x2 * vx2 + y1 * vy2 - y2 * vy2;
                    C = Funcs.pow2(vx1) + Funcs.pow2(vy1) - 2 * vx1 * vx2 + Funcs.pow2(vx2) - 2 * vy1 * vy2 + Funcs.pow2(vy2);
                    D = Funcs.pow2(x1) + Funcs.pow2(y1) - Funcs.pow2(r1) - 2 * x1 * x2 + Funcs.pow2(x2) - 2 * y1 * y2 + Funcs.pow2(y2) - 2 * r1 * r2 - Funcs.pow2(r2);
                    DISC = Funcs.pow2(-2 * B) - 4 * C * D;


                    /* If the discriminent if non negative, a collision will occur and *
                     * we must compare the time to our current time of collision. We   *
                     * udate the time if we find a collision that has occurd earlier   *
                     * than the previous one.                                          */
                    if (DISC >= 0)
                    {
                        double minTemp = Math.min((2 * B - Math.sqrt(DISC)) / (2 * A), (2 * B + Math.sqrt(DISC)) / (2 * A));
                        if (tttMinWithBall > minTemp)
                        {
                            tttMinWithBall = minTemp;
                            closestBallIndex = j;
                        }

                    }
                }
            }
        }

        return tttMinWithBall;
    }


    /// <summary>
    /// returns true, if a ball is moving towards a point (walltip can be considered as a point)
    /// </summary>
    /// <param name="b">the ball</param>
    /// <param name="p">the point</param>
    /// <returns></returns>
    public static Boolean MovingToPoint(Ball b, vector2d p)
    {
        return vector2d.Dot(vector2d.Sub(b.Location, p), b.Speed) < 0.0;
    }

    /// <summary>
    /// returns true, if a ball is moving towards a wall
    /// </summary>
    /// <param name="b">the ball</param>
    /// <param name="w">the wall</param>
    /// <returns></returns>
    public static Boolean MovingToWall(Ball b, Wall w)
    {
        return vector2d.Dot(vector2dStatic.LeftPerp(vector2d.Sub(w.P2, w.P1).Normal()), b.Speed) < 0;
    }

    /// <summary>
    /// returns true if a ball is moving towards another ball
    /// </summary>
    /// <param name="b1">the first ball</param>
    /// <param name="b2">the other ball</param>
    /// <returns></returns>
    public static Boolean MovingToBall(Ball b1, Ball b2)
    {
        return vector2d.Dot(vector2d.Sub(b2.Location, b1.Location), vector2d.Sub(b1.Speed, b2.Speed)) > 0;
    }


    /// <summary>
    /// returns a vector that represents the new direction of a ball, after colliding with a point
    /// </summary>
    /// <param name="b1">the ball</param>
    /// <param name="P1C1">a vector from the point to the center of the ball</param>
    /// <param name="ballSpeedAfter">the new vector that represents the new speed</param>
    public static void CollisionWithPointReaction(Ball b1, vector2d P1C1, vector2d ballSpeedAfter)
    {
        //collision with tip reaction
        vector2d hitFictionalWall = vector2dStatic.LeftPerp(P1C1).Normal();
        double aaa = Funcs.pow2(hitFictionalWall.X) - Funcs.pow2(hitFictionalWall.Y);
        double bbb = 2 * hitFictionalWall.X * hitFictionalWall.Y;
        double ccc = Funcs.pow2(hitFictionalWall.X) + Funcs.pow2(hitFictionalWall.Y);

        double xx = (aaa * b1.Speed.X + bbb * b1.Speed.Y) / ccc;
        double yy = (bbb * b1.Speed.X - aaa * b1.Speed.Y) / ccc;

        ballSpeedAfter = new vector2d(xx, yy);
    }

    /// <summary>
    /// returns a vector that represents the new direction of a ball, after colliding with a wall
    /// </summary>
    /// <param name="b1">the ball</param>
    /// <param name="P1P2n">the walls normal vector (not the perpendicular)</param>
    /// <param name="BallSpeedAfter">the new vector that represents the new speed</param>
    public static void CollisionWithWallReaction(Ball b1, vector2d P1P2n, vector2d BallSpeedAfter)
    {
        //collision with wall reaction
        double aaa = Funcs.pow2(P1P2n.X) - Funcs.pow2(P1P2n.Y);
        double bbb = 2 * P1P2n.X * P1P2n.Y;
        double ccc = Funcs.pow2(P1P2n.X) + Funcs.pow2(P1P2n.Y);

        double xx = (aaa * b1.Speed.X + bbb * b1.Speed.Y) / ccc;
        double yy = (bbb * b1.Speed.X - aaa * b1.Speed.Y) / ccc;

        BallSpeedAfter = new vector2d(xx, yy);
    }

    /// <summary>
    /// returns two vectors represents the new directions of two balls, after collision
    /// </summary>
    /// <param name="b1">the first ball</param>
    /// <param name="b2">the second ball</param>
    /// <param name="cueSpeedAfter">the first ball new speed vector</param>
    /// <param name="targetSpeedAfter">the second ball new speed vector</param>
    public static void CollisionWithBallReaction(Ball b1, Ball b2, vector2d cueSpeedAfter, vector2d targetSpeedAfter)
    {
        //vector2d n = new vector2d((b1.Location.X - b2.Location.X) / (b1.Radious + b2.Radious), (b1.Location.Y - b2.Location.Y) / (b1.Radious + b2.Radious));

        //double a1 = bb1.Speed.X * n.X + bb1.Speed.Y * n.Y;
        //double a2 = bb2.Speed.X * n.X + bb2.Speed.Y * n.Y;
        //double p = 2 * (a1 - a2) / (b1.Mass + b2.Mass);

        //cueSpeedAfter =   new vector2d();
        //targetSpeedAfter = new vector2d();
        //cueSpeedAfter.X = bb1.Speed.X - p * n.X * bb2.Mass;
        //cueSpeedAfter.Y = bb1.Speed.Y - p * n.Y * bb2.Mass;
        //targetSpeedAfter.X = bb2.Speed.X + p * n.X * bb1.Mass;
        //targetSpeedAfter.Y = bb2.Speed.Y + p * n.Y * bb1.Mass;

        vector2d n = vector2d.Sub(b1.Location, b2.Location).Scale(1.0 / (b1.Radious + b2.Radious));

        double a1 = vector2d.Dot(b1.Speed, n);
        double a2 = vector2d.Dot(b2.Speed, n);
        double p = 2 * (a1 - a2) / (b1.Mass + b2.Mass);

        cueSpeedAfter = (new vector2d(b1.Speed)).Sub(vector2dStatic.Scale(n, p * b2.Mass));
        targetSpeedAfter = (new vector2d(b2.Speed)).Add(vector2dStatic.Scale(n, p * b1.Mass));
    }

}
