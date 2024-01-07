package shnoodI.PresentationLogic;

import shnoodI.Common.vector2d;


public class GameControllerButtonText extends GameControllerButton{

	public String Text;
	
	public GameControllerButtonText(vector2d Location, float Direction, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Radious, String Text)
	{
		super(Location, Direction, PressedColor, ReleasedColor, pressMinimunTime, Radious);
		
		this.Text = Text;
	}
	
	public Boolean isPointIncontrollerRange()
	{
		return false;
	}
	
	
	public void draw() { }
}
