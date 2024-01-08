package shnoodI.Common.GameObjects;

import shnoodI.Common.Geometry.Vector2d;


public class Wall
{
    public Vector2d P1 ;
    public Vector2d P2 ;
    public int color ;

    public Wall(Vector2d P1, Vector2d P2, int color)
    {
    	//this.P1 = new vector2d(P1);
        //this.P2 = new vector2d(P2);
        this.P1 = P1;
        this.P2 = P2;
        this.color = color;
    }

    public Wall(Wall w, int color)
    {
        this.P1 = w.P1;
        this.P2 = w.P2;
        this.color = color;
    }

    public static Vector2d WallLinesIntersectionPoint(Wall w1, Wall w2)
    {
    	double x1 = w1.P1.X;
    	double y1 = w1.P1.Y;
    	double x2 = w1.P2.X;
    	double y2 = w1.P2.Y;
		double x3 = w2.P1.X;
    	double y3 = w2.P1.Y;
		double x4 = w2.P2.X;
    	double y4 = w2.P2.Y;

    	double cd = (y4 - y3)*(x2 - x1) - (x4 - x3)*(y2 - y1);

		if (cd == 0)
		{
			
		}

		double Ua = ((x4 - x3)*(y1 - y3) - (y4 - y3)*(x1 - x3)) / cd;
		double Ub = ((x2 - x3)*(y1 - y3) - (y2 - y3)*(x1 - x3)) / cd;
		     
		double x = x1 + Ua*(x2-x1);
		double y = y1 + Ua*(x2-x1);
    	
    	
    	return new Vector2d(x, y);
    }

    public static Vector2d WallSegmentIntersectionPoint(Wall w1, Wall w2)
    {
    	return new Vector2d();
    }
}