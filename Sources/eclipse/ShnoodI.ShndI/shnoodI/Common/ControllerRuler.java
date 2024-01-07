package shnoodI.Common;

import android.R.color;
import android.graphics.Color;

public class ControllerRuler {

	public vector2d Location;
	public float Length;
	public float Width;
	public float Position; //0.0, 1.0
	public double Direction;
	public int MaxPositionColor;
	public int MinPositionColor;

	//public Boolean IsPressed;

	public ControllerRuler(vector2d Location, float Length, float Position, int MaxPositionColor, int MinPositionColor, double Direction, float Width)
	{
		this.Location = Location;
		this.Length = Length;
		this.Width = Width;
		this.Position = Position;
		this.MaxPositionColor = MaxPositionColor;
		this.MinPositionColor = MinPositionColor;
		this.Direction = Direction;
		//this.IsPressed = false;
	}

	public void PressButton()
	{
		//IsPressed = true;
	}

	public void ReleaseButton()
	{
		//IsPressed = false;
	}

	public int getCurrentRulerColor()
	{
		
		return Color.rgb((int)((float)Color.red(MaxPositionColor) * Position + (float)Color.red(MinPositionColor) * (1f- Position)),
						 (int)(((float)Color.green(MaxPositionColor) * Position + (float)Color.green(MinPositionColor) * (1f- Position))),
						 (int)(((float)Color.blue(MaxPositionColor) * Position + (float)Color.blue(MinPositionColor) * (1f- Position)))
						);
		
		//return (int)((MaxPositionColor * Position + MinPositionColor * (1f-Position))/2);
		
		//if (IsPressed) return MaxPositionColor;
		//else return MinPosition;
	}
}
