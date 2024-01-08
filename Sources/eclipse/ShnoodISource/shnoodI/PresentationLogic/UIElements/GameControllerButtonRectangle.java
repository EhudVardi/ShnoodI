package shnoodI.PresentationLogic.UIElements;

import javax.microedition.khronos.opengles.GL10;

import android.view.MotionEvent;

import shnoodI.Common.Geometry.Vector2d;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.GLES.Texture;
import shnoodI.Common.Geometry.Surface2D;


public class GameControllerButtonRectangle extends GameControllerButton{

	public Vector2d Size;
	
	public Vector2d lastTouchPoint;
	
	public GameControllerButtonRectangle(GameController parentController, Texture Texture, Vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			Vector2d Size)
	{
		super(parentController, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime);
		this.Size = Size;
		lastTouchPoint = new Vector2d();
	}
	
	public Vector2d isPointIncontrollerRange(Vector2d Ct)
	{	
		Vector2d tableButtomLeft = new Vector2d(this.Location);
		Vector2d tableTopRight = new Vector2d(this.Location).Add(this.Size);

		if (Surface2D.inRectabgleRange(Ct, tableButtomLeft, tableTopRight))
		{
			return new Vector2d();
		}
		else
		{
			return null;
		}
		
	}
	
	@Override
	public synchronized Vector2d touchInput(MotionEvent e, Vector2d surfaceSize) {
		this.lastTouchPoint.Set((double)e.getX(), (double)(surfaceSize.Y - e.getY()));
		return super.touchInput(e, surfaceSize);
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) { 
		//draw nothing
	}
	
}
