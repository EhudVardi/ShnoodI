package shnoodI.PresentationLogic;

import shnoodI.Common.vector2d;


public class GameControllerButtonRectangle extends GameControllerButton{

	public vector2d Size;
	
	public GameControllerButtonRectangle(vector2d Location, float Direction, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Radious, 
			vector2d Size)
	{
		super(Location, Direction, PressedColor, ReleasedColor, pressMinimunTime, Radious);
		this.Size = Size;
		
	}
	
	public vector2d isPointIncontrollerRange(vector2d Ct, vector2d cueLocation)
	{	
		vector2d tableButtomLeft = new vector2d(this.Location);
		vector2d tableTopRight = new vector2d(this.Location).Add(this.Size);

		if (GameController.inRectabgleRange(Ct, cueLocation, tableButtomLeft, tableTopRight))
		{
			return vector2d.Sub(Ct, cueLocation.Add(tableButtomLeft));
		}
		else
		{
			return null;
		}
	}
	
	
	public void draw() { }
}
