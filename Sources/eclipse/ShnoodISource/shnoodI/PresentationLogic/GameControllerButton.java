package shnoodI.PresentationLogic;

import shnoodI.Common.vector2d;


public class GameControllerButton extends GameController{

	public float Radious;
	
	
	public GameControllerButton(vector2d Location, float Direction, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Radious)
	{
		super(Location, Direction, PressedColor, ReleasedColor, pressMinimunTime);
		
		this.Radious = Radious;
	}
	
	public Boolean isPointIncontrollerRange()
	{
		return false;
	}
	
	
	public void draw() { }
}
