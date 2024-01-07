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
	
	public Boolean isPointIncontrollerRange()
	{
		return false;
	}
	
	
	public void draw() { }
}
