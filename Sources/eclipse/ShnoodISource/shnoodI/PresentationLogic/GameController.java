package shnoodI.PresentationLogic;

import shnoodI.Common.vector2d;

public class GameController {
	
	public vector2d Location;
	public float Direction;
	public Boolean IsPressed;
	public int PressedColor;
	public int ReleasedColor;
	public long pressMinimunTime;
	public long MomentTimeStamp;
	
	public GameController(vector2d Location, float Direction, int PressedColor, int ReleasedColor, long pressMinimunTime)
	{
		this.Location = Location;
		this.Direction = Direction;
		this.PressedColor = PressedColor;
		this.ReleasedColor = ReleasedColor;
		this.pressMinimunTime = pressMinimunTime;
		
		this.IsPressed = false;
		this.MomentTimeStamp = 0;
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
	
	public Boolean isButtonPressTimeOverMinimum()
	{
		//if pressed the button for "pressMinimunTime" nano seconds
		return (System.nanoTime() - this.MomentTimeStamp > this.pressMinimunTime);
	}
	
	public int getCurrentButtonColor()
	{
		if (IsPressed) return PressedColor;
		else return ReleasedColor;
	}
	
	
	public void draw() { }
	
	
	
	
}
