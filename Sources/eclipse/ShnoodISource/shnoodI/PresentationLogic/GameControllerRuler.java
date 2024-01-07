package shnoodI.PresentationLogic;

import shnoodI.Common.vector2d;
import android.graphics.Color;

public class GameControllerRuler extends GameController{

	public float Length;
	public float Width;
	public float Position; //0.0-1.0
	
	
	public GameControllerRuler(vector2d Location, float Direction, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Length, float Width)
	{
		super(Location, Direction, PressedColor, ReleasedColor, pressMinimunTime);
		
		this.Length = Length;
		this.Width = Width;
		this.Position = (float)shnoodI.Common.Constants.NANO_EPSILON;
		
	}

	public void ReleaseButton()
	{
		super.ReleaseButton();
		this.Position = (float)shnoodI.Common.Constants.NANO_EPSILON;
	}
	
	public int getCurrentRulerColor()
	{
		//get average color
		return Color.rgb((int)((float)Color.red(PressedColor) * Position + (float)Color.red(ReleasedColor) * (1f- Position)),
						 (int)(((float)Color.green(PressedColor) * Position + (float)Color.green(ReleasedColor) * (1f- Position))),
						 (int)(((float)Color.blue(PressedColor) * Position + (float)Color.blue(ReleasedColor) * (1f- Position)))
						);
	}
	
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{
		vector2d P1 = this.Location; 
		vector2d P2 = new vector2d(this.Location.X +  this.Length * Math.cos(this.Direction), this.Location.Y +  this.Length * Math.sin(this.Direction));
		
		double asd = inSegmentRange(Ct, P1, P2, this.Width);
		if (asd != -1)
		{
			return new vector2d(asd, 0f);
		}
		else
		{
			return null;
		}
	}
	
	
}
