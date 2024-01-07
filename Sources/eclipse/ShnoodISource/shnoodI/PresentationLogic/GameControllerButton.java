package shnoodI.PresentationLogic;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;


public class GameControllerButton extends GameController{

	public float Radious;
	
	
	public GameControllerButton(ShnoodIHandlerGLES GLESHandler, vector2d Location, float Direction, int PressedColor, int ReleasedColor, long pressMinimunTimeInSeconds, 
			float Radious)
	{
		super(GLESHandler, Location, Direction, PressedColor, ReleasedColor, (long)((double)pressMinimunTimeInSeconds / shnoodI.Common.Constants.NANO_EPSILON));
		
		this.Radious = Radious;
	}
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{
		return GameController.inCircleRange(Ct, this.Location, this.Radious);
	}
	
	
	public void draw(GL10 gl, Texture texture) 
	{ 
		GLESHandler.drawGLESQuad(gl, (float)this.Location.X, (float)this.Location.Y, this.Direction, this.getCurrentButtonColor(), this.Radious * 2, this.Radious * 2, texture);
	}
}
