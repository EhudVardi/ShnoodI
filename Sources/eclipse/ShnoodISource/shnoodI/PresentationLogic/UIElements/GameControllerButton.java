package shnoodI.PresentationLogic.UIElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Geometry.vector2d;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.GLES.Texture;


public class GameControllerButton extends GameController{

	
	public GameControllerButton(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTimeInSeconds)
	{
		super(parentController ,Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, (long)((double)pressMinimunTimeInSeconds / shnoodI.Common.Constants.Constants.NANO_EPSILON));
	}
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{
		return null;
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) 
	{ 
		//draw nothing
	}
	
	
}
