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
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{
		return GameController.inCircleRange(Ct, this.Location, this.Radious);
	}
	
	
	public void draw() { }
}
