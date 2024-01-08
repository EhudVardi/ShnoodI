package shnoodI.Common.GameObjects;

import java.util.Vector;

import shnoodI.Common.Geometry.Rectangle;
import android.graphics.Color;


public class Table {

	public int color;
	/* A List of the balls */
	public Vector<Ball> balls;
	/* A List Of Pots On Table */
	public Vector<Pot> pots;
	/* A List Of Walls that define the table Limits */
	public Vector<Wall> walls;
	/* Dimension of max rendered screen */
	public Rectangle gameViewBounds;
	
	public Table()
	{
		color = Color.rgb(8, 8, 8);
	}
}
