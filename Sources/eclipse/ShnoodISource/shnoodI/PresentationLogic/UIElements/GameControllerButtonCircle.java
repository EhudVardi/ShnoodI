package shnoodI.PresentationLogic.UIElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Geometry.vector2d;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.GLES.Texture;


public class GameControllerButtonCircle extends GameControllerButton{

	public float Radious;
	
	
	public GameControllerButtonCircle(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTimeInSeconds, 
			float Radious)
	{
		super(parentController ,Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, (long)((double)pressMinimunTimeInSeconds / shnoodI.Common.Constants.Constants.NANO_EPSILON));
		
		this.Radious = Radious;
	}
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{
		return inCircleRange(Ct, this.Location, this.Radious);
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) 
	{ 
		GLESHandler.drawGLESQuad(gl, (float)this.Location.X, (float)this.Location.Y, this.Radious * 2, this.Radious * 2, this.Direction, this.getCurrentButtonColor(), this.Texture);
	}
	
	
}
