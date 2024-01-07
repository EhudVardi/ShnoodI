package shnoodI.PresentationLogic;

import shnoodI.Common.vector2d;


public class GameControllerButton extends GameController{

	public float Radious;
	public String Text;
	
	public GameControllerButton(vector2d Location, float Direction, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Radious, String Text)
	{
		super(Location, Direction, PressedColor, ReleasedColor, pressMinimunTime);
		
		this.Radious = Radious;
		this.Text = Text;
	}
	
	
	
	
}
