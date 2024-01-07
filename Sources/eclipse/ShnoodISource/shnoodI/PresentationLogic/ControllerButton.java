package shnoodI.PresentationLogic;

import shnoodI.Common.vector2d;


public class ControllerButton {

	public vector2d Location;
	public float Radious;
	public float Direction;
	public int PressedColor;
	public int ReleasedColor;
	public Boolean IsPressed;
	public String Text;
	public long pressMinimunTime;
	public long MomentTimeStamp;
	
	public ControllerButton(vector2d Location, float Radious, int PressedColor, int ReleasedColor, float Direction, String Text, long pressMinimunTime)
	{
		this.Location = Location;
		this.Radious = Radious;
		this.PressedColor = PressedColor;
		this.ReleasedColor = ReleasedColor;
		this.Direction = Direction;
		this.IsPressed = false;
		this.Text = Text;
		this.pressMinimunTime = pressMinimunTime;
	}
	
	public void PressButton()
	{
		IsPressed = true;
		this.MomentTimeStamp = System.nanoTime();
	}
	
	public void ReleaseButton()
	{
		IsPressed = false;
	}
	
	public int getCurrentButtonColor()
	{
		if (IsPressed) return PressedColor;
		else return ReleasedColor;
	}
}
