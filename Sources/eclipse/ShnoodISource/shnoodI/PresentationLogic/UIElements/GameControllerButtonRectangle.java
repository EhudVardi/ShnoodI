package shnoodI.PresentationLogic.UIElements;

import javax.microedition.khronos.opengles.GL10;

import android.view.MotionEvent;

import shnoodI.Common.Geometry.vector2d;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.GLES.Texture;


public class GameControllerButtonRectangle extends GameControllerButton{

	public vector2d Size;
	
	public vector2d lastTouchPoint;
	
	public GameControllerButtonRectangle(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Radious, 
			vector2d Size)
	{
		super(parentController, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime, Radious);
		this.Size = Size;
		lastTouchPoint = new vector2d();
	}
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{	
		vector2d tableButtomLeft = new vector2d(this.Location);
		vector2d tableTopRight = new vector2d(this.Location).Add(this.Size);

		if (GameController.inRectabgleRange(Ct, tableButtomLeft, tableTopRight))
		{
			return new vector2d();
		}
		else
		{
			return null;
		}
		
	}
	
	@Override
	public synchronized vector2d touchInput(MotionEvent e, vector2d surfaceSize) {
		this.lastTouchPoint.Set((double)e.getX(), (double)(surfaceSize.Y - e.getY()));
		return super.touchInput(e, surfaceSize);
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) { 
		//draw nothing
	}
	
}
