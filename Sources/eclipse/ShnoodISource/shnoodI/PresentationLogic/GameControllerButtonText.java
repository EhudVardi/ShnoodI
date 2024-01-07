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
	
	public vector2d isPointIncontrollerRange(vector2d Ct, float textNormalScaleHeight, float textNormalScaleLength)
	{
		return new vector2d(inSegmentRange(Ct, new vector2d(this.Location.X, this.Location.Y + textNormalScaleHeight / 2f * this.Radious) , new vector2d(this.Location.X + textNormalScaleLength, this.Location.Y + textNormalScaleHeight / 2f), textNormalScaleHeight / 2f), 0f);
	}
	
	
	public void draw() { }
}
