package shnoodI.PLElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;
import shnoodI.Interfaces.IDrawMyself;
import shnoodI.Interfaces.ITouchInput;
import android.view.MotionEvent;


public class GameControllerButton extends GameController implements IDrawMyself, ITouchInput{

	public float Radious;
	
	
	public GameControllerButton(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTimeInSeconds, 
			float Radious)
	{
		super(parentController ,Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, (long)((double)pressMinimunTimeInSeconds / shnoodI.Common.Constants.NANO_EPSILON));
		
		this.Radious = Radious;
	}
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{
		return inCircleRange(Ct, this.Location, this.Radious);
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) 
	{ 
		GLESHandler.drawGLESQuad(gl, (float)this.Location.X, (float)this.Location.Y, this.Direction, this.getCurrentButtonColor(), this.Radious * 2, this.Radious * 2, this.Texture);
	}
	
	
}
